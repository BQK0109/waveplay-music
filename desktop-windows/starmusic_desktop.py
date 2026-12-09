import html
import os
import re
import sys
import urllib.request
import webview

AUDIO_EXTS = {"mp3", "m4a", "wav", "flac", "ogg", "aac", "opus", "wma"}
FOLDER_RE = re.compile(r"drive\.google\.com/(?:drive/(?:u/\d+/)?(?:mobile/)?)?folders/([a-zA-Z0-9_-]+)")
RES_KEY_RE = re.compile(r"[?&]resourcekey=([a-zA-Z0-9_-]+)")
ENTRY_RE = re.compile(r'id="entry-([a-zA-Z0-9_-]+)".*?class="flip-entry-title">([^<]+)<', re.S)
LINK_FALLBACK_RE = re.compile(r'drive\.google\.com/file/d/([a-zA-Z0-9_-]+)/view.*?class="flip-entry-title">([^<]+)<', re.S)


def resource_path(relative_path: str) -> str:
    base_path = getattr(sys, "_MEIPASS", os.path.dirname(os.path.abspath(__file__)))
    return os.path.join(base_path, relative_path)


class DesktopApi:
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
                headers={"User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) Starmusic/2.1"},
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


def main() -> None:
    html_file = resource_path("index.html")
    webview.create_window(
        title="Starmusic",
        url=html_file,
        js_api=DesktopApi(),
        width=1100,
        height=740,
        min_size=(420, 620),
        background_color="#0A0A0A",
    )
    webview.start()


if __name__ == "__main__":
    main()
