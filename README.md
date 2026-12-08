# WavePlay — App Nghe Nhạc Android (Offline + Online)

Ứng dụng nghe nhạc thuần Android viết bằng **Kotlin**, **Jetpack Compose** và **Media3 (ExoPlayer)**.

## Tính năng chính
- **Nghe nhạc Offline**: Tự động quét file nhạc (`.mp3`, `.flac`, `.wav`, `.m4a`...) có sẵn trong điện thoại.
- **Nghe nhạc Online**: Hỗ trợ thêm và lưu danh sách link âm thanh trực tiếp (`http://` / `https://`) kèm 3 bài demo sẵn để test ngay.
- **Phát nhạc chạy nền & Điều khiển màn hình khóa**: Dùng `MediaSessionService` chuẩn Android — tắt màn hình vẫn phát mượt, tự tạm dừng khi rút tai nghe, điều khiển Play/Pause/Next/Prev ngay ngoài màn hình khóa và thanh thông báo.
- **Trình phát đầy đủ**: Mini-Player ở cạnh dưới, bấm vào để mở màn hình phát nhạc lớn (thanh tua, trộn bài Shuffle, lặp bài Repeat).

---

## Cách tạo file APK tự động qua GitHub Actions (không cần cài gì lên máy)

### Bước 1: Tạo repository trên GitHub
1. Đăng nhập vào [github.com](https://github.com) và tạo một repository mới (ví dụ: `waveplay-music`, để Public hoặc Private đều được).

### Bước 2: Đẩy mã nguồn này lên GitHub
Mở PowerShell tại thư mục dự án và chạy:

```powershell
git init
git add .
git commit -m "Initial WavePlay music player app"
git branch -M main
git remote add origin https://github.com/<ten-tai-khoan-cua-ban>/waveplay-music.git
git push -u origin main
```

### Bước 3: Tải file APK về điện thoại
1. Trên trang repository GitHub, mở tab **Actions**.
2. Bấm vào lượt chạy **Build WavePlay APK** mới nhất (đợi khoảng 2–3 phút để hiện dấu tích xanh).
3. Kéo xuống mục **Artifacts** ở cuối trang và bấm tải **WavePlay-debug-apk**.
4. Giải nén file `.zip` vừa tải sẽ thấy file **`app-debug.apk`**.

### Bước 4: Cài đặt lên điện thoại Android
1. Chuyển file `app-debug.apk` sang điện thoại (qua Zalo, Telegram, Google Drive hoặc cáp USB).
2. Bấm vào file `.apk` trên điện thoại → chọn **Cài đặt** (nếu máy hỏi quyền cài ứng dụng từ nguồn không xác định thì bật **Cho phép**).
3. Mở **WavePlay**, cấp quyền đọc âm thanh & thông báo và thưởng thức!

test1