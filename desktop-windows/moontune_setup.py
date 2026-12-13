import ctypes
import os
import shutil
import subprocess
import sys
import winreg
import webview

APP_NAME = "Moon Tune"
APP_VERSION = "5.0.4"
PUBLISHER = "Moon Tune"
UNINSTALL_KEY = r"Software\Microsoft\Windows\CurrentVersion\Uninstall\MoonTune"
RUN_KEY = r"Software\Microsoft\Windows\CurrentVersion\Run"


def resource_path(relative_path: str) -> str:
    base_path = getattr(sys, "_MEIPASS", os.path.dirname(os.path.abspath(__file__)))
    return os.path.join(base_path, relative_path)


def get_free_gb(path: str) -> float:
    try:
        probe = path
        while probe and not os.path.exists(probe):
            parent = os.path.dirname(probe)
            if parent == probe:
                break
            probe = parent
        usage = shutil.disk_usage(probe or os.path.expanduser("~"))
        return round(usage.free / (1024 ** 3), 1)
    except Exception:
        return 100.0


def create_windows_shortcut(lnk_path: str, target_exe: str, working_dir: str, icon_path: str, description: str):
    os.makedirs(os.path.dirname(lnk_path), exist_ok=True)
    ps_script = (
        f'$ws = New-Object -ComObject WScript.Shell; '
        f'$s = $ws.CreateShortcut("{lnk_path}"); '
        f'$s.TargetPath = "{target_exe}"; '
        f'$s.WorkingDirectory = "{working_dir}"; '
        f'$s.IconLocation = "{icon_path},0"; '
        f'$s.Description = "{description}"; '
        f'$s.Save()'
    )
    subprocess.run(
        ["powershell", "-NoProfile", "-ExecutionPolicy", "Bypass", "-Command", ps_script],
        check=True,
        creationflags=getattr(subprocess, "CREATE_NO_WINDOW", 0),
    )


def get_desktop_dir() -> str:
    try:
        out = subprocess.check_output(
            ["powershell", "-NoProfile", "-Command", "[Environment]::GetFolderPath('Desktop')"],
            text=True,
            creationflags=getattr(subprocess, "CREATE_NO_WINDOW", 0),
        ).strip()
        if out and os.path.isdir(out):
            return out
    except Exception:
        pass
    return os.path.join(os.path.expanduser("~"), "Desktop")


class SetupApi:
    def __init__(self):
        self.window = None

    def get_init_info(self):
        local_app_data = os.environ.get("LOCALAPPDATA") or os.path.join(os.path.expanduser("~"), "AppData", "Local")
        default_dir = os.path.join(local_app_data, "Programs", "MoonTune")
        payload_exe = resource_path("MoonTune-Windows.exe")
        size_mb = 15.0
        if os.path.exists(payload_exe):
            size_mb = round(os.path.getsize(payload_exe) / (1024 * 1024), 1)
        return {
            "version": APP_VERSION,
            "defaultDir": default_dir,
            "sizeMb": size_mb,
            "freeGb": get_free_gb(default_dir),
        }

    def browse_folder(self):
        if not self.window:
            return {"path": ""}
        chosen = self.window.create_file_dialog(webview.FOLDER_DIALOG)
        if chosen and len(chosen) > 0:
            base = chosen[0]
            target = base if base.lower().endswith("moontune") else os.path.join(base, "MoonTune")
            return {"path": target, "freeGb": get_free_gb(target)}
        return {"path": ""}

    def close_setup(self):
        if self.window:
            self.window.destroy()

    def install(self, install_dir: str, start_menu: bool, desktop_shortcut: bool, start_with_windows: bool, open_when_done: bool):
        try:
            install_dir = os.path.abspath(install_dir.strip())
            os.makedirs(install_dir, exist_ok=True)

            payload_exe = resource_path("MoonTune-Windows.exe")
            payload_ico = resource_path("moontune.ico")
            if not os.path.exists(payload_exe):
                return {"ok": False, "error": "Không tìm thấy file MoonTune-Windows.exe trong bộ cài."}

            target_exe = os.path.join(install_dir, "MoonTune.exe")
            target_ico = os.path.join(install_dir, "moontune.ico")

            # Stop running MoonTune.exe if upgrading in-place
            subprocess.run(
                ["taskkill", "/F", "/IM", "MoonTune.exe"],
                stdout=subprocess.DEVNULL,
                stderr=subprocess.DEVNULL,
                creationflags=getattr(subprocess, "CREATE_NO_WINDOW", 0),
            )

            shutil.copy2(payload_exe, target_exe)
            if os.path.exists(payload_ico):
                shutil.copy2(payload_ico, target_ico)
            icon_for_lnk = target_ico if os.path.exists(target_ico) else target_exe

            # Create uninstall script
            app_data = os.environ.get("APPDATA") or os.path.join(os.path.expanduser("~"), "AppData", "Roaming")
            start_menu_lnk = os.path.join(app_data, "Microsoft", "Windows", "Start Menu", "Programs", "Moon Tune.lnk")
            desktop_lnk = os.path.join(get_desktop_dir(), "Moon Tune.lnk")

            uninstall_bat = os.path.join(install_dir, "uninstall.bat")
            with open(uninstall_bat, "w", encoding="utf-8") as f:
                f.write(
                    "@echo off\n"
                    "taskkill /F /IM MoonTune.exe >nul 2>&1\n"
                    f'del /F /Q "{start_menu_lnk}" >nul 2>&1\n'
                    f'del /F /Q "{desktop_lnk}" >nul 2>&1\n'
                    f'reg delete "HKCU\\{RUN_KEY}" /v MoonTune /f >nul 2>&1\n'
                    f'reg delete "HKCU\\{UNINSTALL_KEY}" /f >nul 2>&1\n'
                    'timeout /t 1 /nobreak >nul\n'
                    f'rmdir /S /Q "{install_dir}" >nul 2>&1\n'
                )

            if start_menu:
                create_windows_shortcut(start_menu_lnk, target_exe, install_dir, icon_for_lnk, "Moon Tune Music Player")

            if desktop_shortcut:
                create_windows_shortcut(desktop_lnk, target_exe, install_dir, icon_for_lnk, "Moon Tune Music Player")

            # Start with Windows (HKCU Run)
            with winreg.CreateKey(winreg.HKEY_CURRENT_USER, RUN_KEY) as rk:
                if start_with_windows:
                    winreg.SetValueEx(rk, "MoonTune", 0, winreg.REG_SZ, f'"{target_exe}"')
                else:
                    try:
                        winreg.DeleteValue(rk, "MoonTune")
                    except FileNotFoundError:
                        pass

            # Register in Windows Installed Apps / Control Panel (no admin needed)
            size_kb = max(1024, int(os.path.getsize(target_exe) / 1024))
            with winreg.CreateKey(winreg.HKEY_CURRENT_USER, UNINSTALL_KEY) as uk:
                winreg.SetValueEx(uk, "DisplayName", 0, winreg.REG_SZ, APP_NAME)
                winreg.SetValueEx(uk, "DisplayVersion", 0, winreg.REG_SZ, APP_VERSION)
                winreg.SetValueEx(uk, "Publisher", 0, winreg.REG_SZ, PUBLISHER)
                winreg.SetValueEx(uk, "InstallLocation", 0, winreg.REG_SZ, install_dir)
                winreg.SetValueEx(uk, "DisplayIcon", 0, winreg.REG_SZ, icon_for_lnk)
                winreg.SetValueEx(uk, "UninstallString", 0, winreg.REG_SZ, f'cmd.exe /c "{uninstall_bat}"')
                winreg.SetValueEx(uk, "EstimatedSize", 0, winreg.REG_DWORD, size_kb)
                winreg.SetValueEx(uk, "NoModify", 0, winreg.REG_DWORD, 1)
                winreg.SetValueEx(uk, "NoRepair", 0, winreg.REG_DWORD, 1)

            launched = False
            if open_when_done:
                clean_env = {k: v for k, v in os.environ.items() if not k.startswith(("_MEI", "_PYI"))}
                subprocess.Popen([target_exe], cwd=install_dir, env=clean_env, close_fds=True)
                launched = True

            return {"ok": True, "launched": launched}
        except Exception as exc:
            return {"ok": False, "error": str(exc)}


def main():
    api = SetupApi()
    html_file = resource_path("setup_ui.html")
    window = webview.create_window(
        title=f"{APP_NAME} Setup",
        url=f"file:///{html_file.replace(os.sep, '/')}",
        width=820,
        height=560,
        resizable=False,
        background_color="#0b0d0e",
        js_api=api,
    )
    api.window = window
    def _style_setup_bar():
        try:
            hwnd = ctypes.windll.user32.FindWindowW(None, f"{APP_NAME} Setup")
            if hwnd:
                dark = ctypes.c_int(1)
                ctypes.windll.dwmapi.DwmSetWindowAttribute(hwnd, 20, ctypes.byref(dark), ctypes.sizeof(dark))
                cap = ctypes.c_int(0x000B0A08)
                ctypes.windll.dwmapi.DwmSetWindowAttribute(hwnd, 35, ctypes.byref(cap), ctypes.sizeof(cap))
        except Exception:
            pass
    webview.start(func=_style_setup_bar, debug=False)


if __name__ == "__main__":
    main()
