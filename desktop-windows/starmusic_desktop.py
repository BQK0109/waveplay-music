import os
import sys
import webview


def resource_path(relative_path: str) -> str:
    base_path = getattr(sys, "_MEIPASS", os.path.dirname(os.path.abspath(__file__)))
    return os.path.join(base_path, relative_path)


def main() -> None:
    html_file = resource_path("index.html")
    webview.create_window(
        title="Starmusic",
        url=html_file,
        width=1100,
        height=740,
        min_size=(420, 620),
        background_color="#0A0A0A",
    )
    webview.start()


if __name__ == "__main__":
    main()
