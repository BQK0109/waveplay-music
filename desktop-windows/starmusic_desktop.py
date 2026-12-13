import ctypes
import html
import http.cookiejar
import json
import os
import re
import subprocess
import sys
import tempfile
import threading
import urllib.parse
import urllib.request
import xml.etree.ElementTree as ET
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
import webview

APP_VERSION = "5.0.4"
GITHUB_REPO = "BQK0109/waveplay-music"

AUDIO_EXTS = {"mp3", "m4a", "wav", "flac", "ogg", "aac", "opus", "wma"}
MIME_BY_EXT = {
    "mp3": "audio/mpeg",
    "m4a": "audio/mp4",
    "mp4": "audio/mp4",
    "wav": "audio/wav",
    "flac": "audio/flac",
    "ogg": "audio/ogg",
    "aac": "audio/aac",
    "opus": "audio/opus",
    "wma": "audio/x-ms-wma",
}

FOLDER_RE = re.compile(r"drive\.google\.com/(?:drive/(?:u/\d+/)?(?:mobile/)?)?folders/([a-zA-Z0-9_-]+)")
RES_KEY_RE = re.compile(r"[?&]resourcekey=([a-zA-Z0-9_-]+)")
ENTRY_RE = re.compile(r'id="entry-([a-zA-Z0-9_-]+)".*?class="flip-entry-title">([^<]+)<', re.S)
LINK_FALLBACK_RE = re.compile(r'drive\.google\.com/file/d/([a-zA-Z0-9_-]+)/view.*?class="flip-entry-title">([^<]+)<', re.S)

CACHE_DIR = os.path.join(tempfile.gettempdir(), "starmusic_drive_cache")
os.makedirs(CACHE_DIR, exist_ok=True)
APP_DATA_DIR = os.path.join(os.environ.get("APPDATA") or os.path.expanduser("~"), "MoonTune")
WEBVIEW_DATA_DIR = os.path.join(APP_DATA_DIR, "webview_data")
SETTINGS_FILE = os.path.join(APP_DATA_DIR, "settings.json")
os.makedirs(WEBVIEW_DATA_DIR, exist_ok=True)
DOWNLOAD_LOCKS = {}
LOCKS_GUARD = threading.Lock()
PROXY_PORT = 0
INDEX_HTML_BYTES = b""


def clean_pyinstaller_env() -> dict:
    return {k: v for k, v in os.environ.items() if not k.startswith(("_MEI", "_PYI"))}


def resource_path(relative_path: str) -> str:
    base_path = getattr(sys, "_MEIPASS", os.path.dirname(os.path.abspath(__file__)))
    return os.path.join(base_path, relative_path)


def sniff_mime(data_prefix: bytes, ext_hint: str) -> str:
    if len(data_prefix) >= 12 and data_prefix[4:8] == b"ftyp":
        return "audio/mp4"
    if data_prefix.startswith(b"ID3") or (len(data_prefix) >= 2 and data_prefix[0] == 0xFF and (data_prefix[1] & 0xE0) == 0xE0):
        return "audio/mpeg"
    if data_prefix.startswith(b"fLaC"):
        return "audio/flac"
    if data_prefix.startswith(b"RIFF") and data_prefix[8:12] == b"WAVE":
        return "audio/wav"
    if data_prefix.startswith(b"OggS"):
        return "audio/ogg"
    return MIME_BY_EXT.get(ext_hint.lower(), "audio/mpeg")


def download_drive_file_to_cache(file_id: str) -> str:
    cache_path = os.path.join(CACHE_DIR, f"{file_id}.bin")
    with LOCKS_GUARD:
        lock = DOWNLOAD_LOCKS.setdefault(file_id, threading.Lock())

    with lock:
        if os.path.exists(cache_path) and os.path.getsize(cache_path) > 4096:
            return cache_path

        cj = http.cookiejar.CookieJar()
        opener = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(cj))
        opener.addheaders = [
            ("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Starmusic/2.2"),
            ("Accept", "*/*"),
        ]

        candidate_urls = [
            f"https://drive.usercontent.google.com/download?id={file_id}&export=download&confirm=t",
            f"https://drive.google.com/uc?export=download&id={file_id}&confirm=t",
        ]

        last_err = None
        for url in candidate_urls:
            try:
                resp = opener.open(url, timeout=25)
                ctype = (resp.headers.get("Content-Type") or "").lower()
                if "text/html" in ctype:
                    body = resp.read().decode("utf-8", errors="ignore")
                    confirm_m = re.search(r'name="confirm"\s+value="([^"]+)"', body)
                    uuid_m = re.search(r'name="uuid"\s+value="([^"]+)"', body)
                    if confirm_m:
                        next_url = f"https://drive.usercontent.google.com/download?id={file_id}&export=download&confirm={confirm_m.group(1)}"
                        if uuid_m:
                            next_url += f"&uuid={uuid_m.group(1)}"
                        resp = opener.open(next_url, timeout=25)
                        ctype = (resp.headers.get("Content-Type") or "").lower()
                        if "text/html" in ctype:
                            continue
                    else:
                        continue

                tmp_path = cache_path + ".part"
                with open(tmp_path, "wb") as out:
                    while True:
                        chunk = resp.read(65536)
                        if not chunk:
                            break
                        out.write(chunk)
                if os.path.getsize(tmp_path) > 4096:
                    os.replace(tmp_path, cache_path)
                    return cache_path
            except Exception as exc:
                last_err = exc

        raise RuntimeError(f"Drive download failed: {last_err}")


class AudioProxyHandler(BaseHTTPRequestHandler):
    def log_message(self, format, *args):
        pass

    def _stream_file(self, file_path: str, ext_hint: str):
        file_size = os.path.getsize(file_path)
        with open(file_path, "rb") as f:
            prefix = f.read(32)
        mime = sniff_mime(prefix, ext_hint)

        range_header = self.headers.get("Range")
        if range_header and range_header.startswith("bytes="):
            spec = range_header.replace("bytes=", "").split(",")[0].strip()
            start_s, end_s = spec.split("-", 1)
            start = int(start_s) if start_s else 0
            end = int(end_s) if end_s else file_size - 1
            end = min(end, file_size - 1)
            length = max(0, end - start + 1)

            self.send_response(206)
            self.send_header("Content-Type", mime)
            self.send_header("Accept-Ranges", "bytes")
            self.send_header("Content-Range", f"bytes {start}-{end}/{file_size}")
            self.send_header("Content-Length", str(length))
            self.send_header("Access-Control-Allow-Origin", "*")
            self.end_headers()

            with open(file_path, "rb") as f:
                f.seek(start)
                remaining = length
                while remaining > 0:
                    chunk = f.read(min(65536, remaining))
                    if not chunk:
                        break
                    self.wfile.write(chunk)
                    remaining -= len(chunk)
        else:
            self.send_response(200)
            self.send_header("Content-Type", mime)
            self.send_header("Accept-Ranges", "bytes")
            self.send_header("Content-Length", str(file_size))
            self.send_header("Access-Control-Allow-Origin", "*")
            self.end_headers()

            with open(file_path, "rb") as f:
                while True:
                    chunk = f.read(65536)
                    if not chunk:
                        break
                    self.wfile.write(chunk)

    def do_GET(self):
        parsed = urllib.parse.urlparse(self.path)
        params = urllib.parse.parse_qs(parsed.query)

        if parsed.path in ("/", "/index.html"):
            try:
                data = INDEX_HTML_BYTES
                if not data:
                    with open(resource_path("index.html"), "rb") as f:
                        data = f.read()
                self.send_response(200)
                self.send_header("Content-Type", "text/html; charset=utf-8")
                self.send_header("Content-Length", str(len(data)))
                self.send_header("Cache-Control", "no-store")
                self.end_headers()
                self.wfile.write(data)
            except Exception as exc:
                self.send_response(500)
                self.send_header("Content-Type", "text/plain")
                self.end_headers()
                self.wfile.write(str(exc).encode("utf-8", errors="ignore"))
            return

        if parsed.path == "/local-stream":
            raw_path = (params.get("path") or [""])[0].strip()
            if not raw_path or not os.path.isfile(raw_path):
                self.send_response(404)
                self.end_headers()
                return
            ext_hint = raw_path.rsplit(".", 1)[-1].lower() if "." in raw_path else "mp3"
            if ext_hint not in AUDIO_EXTS:
                self.send_response(403)
                self.end_headers()
                return
            try:
                self._stream_file(raw_path, ext_hint)
            except Exception as exc:
                self.send_response(500)
                self.send_header("Content-Type", "text/plain")
                self.end_headers()
                self.wfile.write(str(exc).encode("utf-8", errors="ignore"))
            return

        if parsed.path != "/drive-stream":
            self.send_response(404)
            self.end_headers()
            return

        file_id = (params.get("id") or [""])[0].strip()
        ext_hint = (params.get("ext") or ["mp3"])[0].strip()
        if not file_id:
            self.send_response(400)
            self.end_headers()
            return

        try:
            file_path = download_drive_file_to_cache(file_id)
            self._stream_file(file_path, ext_hint)
        except Exception as exc:
            self.send_response(502)
            self.send_header("Content-Type", "text/plain")
            self.end_headers()
            self.wfile.write(str(exc).encode("utf-8", errors="ignore"))


def start_proxy_server() -> int:
    for preferred_port in (17845, 17846, 0):
        try:
            server = ThreadingHTTPServer(("127.0.0.1", preferred_port), AudioProxyHandler)
            port = server.server_address[1]
            thread = threading.Thread(target=server.serve_forever, daemon=True)
            thread.start()
            return port
        except OSError:
            continue
    raise RuntimeError("Could not start local server")


def _hex_to_colorref(hex_color: str) -> int:
    s = (hex_color or "").strip().lstrip("#")
    if len(s) != 6:
        return 0x0020110B
    r = int(s[0:2], 16)
    g = int(s[2:4], 16)
    b = int(s[4:6], 16)
    return (b << 16) | (g << 8) | r


def apply_windows_titlebar_color(bg_hex: str, text_hex: str, is_light: bool, title: str = "Moon Tune") -> None:
    if sys.platform != "win32":
        return
    try:
        hwnd = ctypes.windll.user32.FindWindowW(None, title)
        if not hwnd:
            hwnd = ctypes.windll.user32.GetForegroundWindow()
        if not hwnd:
            return
        dwmapi = ctypes.windll.dwmapi
        dark_val = ctypes.c_int(0 if is_light else 1)
        dwmapi.DwmSetWindowAttribute(hwnd, 20, ctypes.byref(dark_val), ctypes.sizeof(dark_val))
        caption_val = ctypes.c_int(_hex_to_colorref(bg_hex))
        dwmapi.DwmSetWindowAttribute(hwnd, 35, ctypes.byref(caption_val), ctypes.sizeof(caption_val))
        text_val = ctypes.c_int(_hex_to_colorref(text_hex))
        dwmapi.DwmSetWindowAttribute(hwnd, 36, ctypes.byref(text_val), ctypes.sizeof(text_val))
    except Exception:
        pass


class DesktopApi:
    def __init__(self):
        self.window = None

    def set_titlebar_theme(self, bg_hex: str, text_hex: str, is_light: bool = False) -> dict:
        apply_windows_titlebar_color(bg_hex, text_hex, bool(is_light), "Moon Tune")
        return {"ok": True}

    def load_settings(self) -> dict:
        try:
            if os.path.isfile(SETTINGS_FILE):
                with open(SETTINGS_FILE, "r", encoding="utf-8") as f:
                    data = json.load(f)
                if isinstance(data, dict):
                    return {"ok": True, "data": data}
        except Exception:
            pass
        return {"ok": True, "data": {}}

    def save_settings(self, data: dict) -> dict:
        try:
            os.makedirs(APP_DATA_DIR, exist_ok=True)
            tmp_path = SETTINGS_FILE + ".tmp"
            with open(tmp_path, "w", encoding="utf-8") as f:
                json.dump(data or {}, f, ensure_ascii=False)
            os.replace(tmp_path, SETTINGS_FILE)
            return {"ok": True}
        except Exception as exc:
            return {"ok": False, "error": str(exc)}

    def get_proxy_port(self) -> int:
        return PROXY_PORT

    def pick_and_scan_local_folder(self) -> dict:
        if not self.window:
            return {"ok": False, "error": "Window not ready"}
        chosen = self.window.create_file_dialog(webview.FOLDER_DIALOG)
        if not chosen or len(chosen) == 0:
            return {"ok": False, "cancelled": True}
        return self.scan_local_folder(chosen[0])

    def scan_local_folder(self, folder_path: str) -> dict:
        folder_path = (folder_path or "").strip()
        if not folder_path or not os.path.isdir(folder_path):
            return {"ok": False, "error": "Thư mục không tồn tại."}
        tracks = []
        for root_dir, _, files in os.walk(folder_path):
            for fname in files:
                if "." not in fname:
                    continue
                ext = fname.rsplit(".", 1)[-1].lower()
                if ext not in AUDIO_EXTS:
                    continue
                full_path = os.path.join(root_dir, fname)
                base = fname.rsplit(".", 1)[0].strip()
                if " - " in base:
                    title, artist = [p.strip() for p in base.split(" - ", 1)]
                else:
                    title, artist = base or fname, os.path.basename(root_dir) or "Windows PC"
                encoded = urllib.parse.quote(full_path, safe="")
                tracks.append(
                    {
                        "id": f"pc_{abs(hash(full_path))}",
                        "title": title,
                        "artist": artist,
                        "uri": f"http://127.0.0.1:{PROXY_PORT}/local-stream?path={encoded}",
                        "ext": ext,
                        "artwork": None,
                        "sourceLabel": "PC",
                    }
                )
        tracks.sort(key=lambda x: x["title"].lower())
        return {"ok": True, "folder": folder_path, "tracks": tracks}

    def get_app_version(self) -> str:
        return APP_VERSION

    def check_for_update(self) -> dict:
        try:
            url = f"https://api.github.com/repos/{GITHUB_REPO}/releases/latest"
            req = urllib.request.Request(
                url,
                headers={
                    "Accept": "application/vnd.github+json",
                    "User-Agent": f"MoonTune/{APP_VERSION} (Windows)",
                },
            )
            with urllib.request.urlopen(req, timeout=10) as resp:
                data = json.loads(resp.read().decode("utf-8", errors="ignore"))
            tag = (data.get("tag_name") or "").lstrip("vV").strip()
            if not tag:
                return {"ok": True, "hasUpdate": False, "currentVersion": APP_VERSION}

            def parse_v(s: str):
                return [int(re.sub(r"\D", "", p) or 0) for p in s.split(".")]

            l_parts, c_parts = parse_v(tag), parse_v(APP_VERSION)
            max_len = max(len(l_parts), len(c_parts))
            l_parts += [0] * (max_len - len(l_parts))
            c_parts += [0] * (max_len - len(c_parts))
            if l_parts <= c_parts:
                return {"ok": True, "hasUpdate": False, "currentVersion": APP_VERSION}

            exe_url = ""
            for asset in data.get("assets") or []:
                name = asset.get("name") or ""
                if name.lower().endswith(".exe") and "setup" not in name.lower():
                    exe_url = asset.get("browser_download_url") or ""
                    break
            if not exe_url:
                return {"ok": True, "hasUpdate": False, "currentVersion": APP_VERSION}

            return {
                "ok": True,
                "hasUpdate": True,
                "currentVersion": APP_VERSION,
                "latestVersion": tag,
                "notes": (data.get("body") or "").strip(),
                "exeUrl": exe_url,
            }
        except Exception as exc:
            return {"ok": False, "error": str(exc), "currentVersion": APP_VERSION}

    def install_windows_update(self, exe_url: str) -> dict:
        if not getattr(sys, "frozen", False):
            return {"ok": False, "error": "Chỉ hỗ trợ tự thay thế khi chạy từ file MoonTune.exe!"}
        try:
            current_exe = sys.executable
            exe_dir = os.path.dirname(current_exe)
            new_exe = os.path.join(exe_dir, "MoonTune_update_new.exe")
            req = urllib.request.Request(exe_url, headers={"User-Agent": "MoonTune-Updater/Windows"})
            with urllib.request.urlopen(req, timeout=60) as resp, open(new_exe, "wb") as out:
                while True:
                    chunk = resp.read(65536)
                    if not chunk:
                        break
                    out.write(chunk)

            bat_path = os.path.join(tempfile.gettempdir(), "moontune_self_update.bat")
            bat_content = (
                "@echo off\r\n"
                "set _MEIPASS2=\r\n"
                "set _PYI_APPLICATION_HOME_DIR=\r\n"
                "set _PYI_ARCHIVE_FILE=\r\n"
                "set _PYI_PARENT_PROCESS_LEVEL=\r\n"
                "timeout /t 2 /nobreak >nul\r\n"
                f'move /y "{new_exe}" "{current_exe}" >nul\r\n'
                f'start "" "{current_exe}"\r\n'
                'del "%~f0"\r\n'
            )
            with open(bat_path, "w", encoding="utf-8") as bf:
                bf.write(bat_content)

            subprocess.Popen(
                ["cmd", "/c", bat_path],
                env=clean_pyinstaller_env(),
                creationflags=subprocess.CREATE_NO_WINDOW if hasattr(subprocess, "CREATE_NO_WINDOW") else 0,
            )
            threading.Timer(0.4, lambda: os._exit(0)).start()
            return {"ok": True}
        except Exception as exc:
            return {"ok": False, "error": str(exc)}

    def scan_drive_folder(self, folder_url: str) -> dict:
        m = FOLDER_RE.search((folder_url or "").strip())
        if not m:
            return {"ok": False, "error": "Link không phải thư mục Google Drive hợp lệ."}

        folder_id = m.group(1)
        rk = RES_KEY_RE.search(folder_url)
        embed_url = f"https://drive.google.com/embeddedfolderview?id={folder_id}"
        if rk:
            embed_url += f"&resourcekey={rk.group(1)}"
        embed_url += "#list"

        try:
            req = urllib.request.Request(
                embed_url,
                headers={"User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) Starmusic/2.2"},
            )
            with urllib.request.urlopen(req, timeout=15) as resp:
                page = resp.read().decode("utf-8", errors="ignore")
        except Exception as exc:
            return {"ok": False, "error": f"Không tải được thư mục Drive: {exc}"}

        if "accounts.google.com" in page.lower() and "flip-entry" not in page:
            return {
                "ok": False,
                "error": "Thư mục đang để riêng tư. Hãy bật chia sẻ 'Bất kỳ ai có đường liên kết'!",
            }

        matches = ENTRY_RE.findall(page) or LINK_FALLBACK_RE.findall(page)
        tracks = []
        seen = set()

        for file_id, raw_name in matches:
            if not file_id or file_id in seen:
                continue
            seen.add(file_id)
            name = html.unescape(raw_name.strip())
            if "." not in name:
                continue
            ext = name.rsplit(".", 1)[-1].lower()
            if ext not in AUDIO_EXTS:
                continue
            base = name.rsplit(".", 1)[0].strip()
            if " - " in base:
                title, artist = [p.strip() for p in base.split(" - ", 1)]
            else:
                title, artist = base or "Google Drive Song", "Google Drive"

            tracks.append(
                {
                    "id": f"drive_{file_id}",
                    "title": title,
                    "artist": artist,
                    "uri": f"https://drive.usercontent.google.com/download?id={file_id}&export=download&confirm=t",
                    "ext": ext,
                    "artwork": None,
                    "sourceLabel": "Drive",
                }
            )

        if not tracks:
            return {
                "ok": False,
                "error": "Không tìm thấy file nhạc (.mp3, .m4a, .flac, .wav) nào trong thư mục.",
            }

        tracks.sort(key=lambda x: x["title"].lower())
        return {"ok": True, "tracks": tracks}

    def load_podcast_episodes(self, feed_url: str, show_title: str, author: str, artwork: str = "") -> dict:
        try:
            req = urllib.request.Request(
                feed_url,
                headers={"User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) Starmusic/3.0"},
            )
            with urllib.request.urlopen(req, timeout=15) as resp:
                xml_bytes = resp.read()
            root = ET.fromstring(xml_bytes)
            episodes = []
            for idx, item in enumerate(root.findall(".//item")[:25]):
                enclosure = item.find("enclosure")
                if enclosure is None:
                    continue
                url = (enclosure.attrib.get("url") or "").strip()
                if not url.startswith("http"):
                    continue
                title_el = item.find("title")
                title = (title_el.text or "").strip() if title_el is not None else f"{show_title} #{idx + 1}"
                episodes.append(
                    {
                        "id": f"pod_{abs(hash(url))}_{idx}",
                        "title": title,
                        "artist": author or show_title,
                        "uri": url,
                        "artwork": artwork or None,
                        "sourceLabel": "Podcast",
                    }
                )
            return {"ok": True, "episodes": episodes}
        except Exception as exc:
            return {"ok": False, "error": str(exc)}


def main() -> None:
    global PROXY_PORT, INDEX_HTML_BYTES
    with open(resource_path("index.html"), "rb") as f:
        INDEX_HTML_BYTES = f.read()
    PROXY_PORT = start_proxy_server()
    api = DesktopApi()
    win = webview.create_window(
        title="Moon Tune",
        url=f"http://127.0.0.1:{PROXY_PORT}/index.html",
        js_api=api,
        width=1240,
        height=800,
        min_size=(820, 580),
        background_color="#0F172A",
    )
    api.window = win
    webview.start(
        func=lambda: apply_windows_titlebar_color("#0B1120", "#F8FAFC", False, "Moon Tune"),
        private_mode=False,
        storage_path=WEBVIEW_DATA_DIR,
    )


if __name__ == "__main__":
    main()
