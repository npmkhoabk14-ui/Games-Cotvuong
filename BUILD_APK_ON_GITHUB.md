# Build APK bằng GitHub Actions

1. Tạo repository GitHub mới và upload toàn bộ nội dung thư mục `MagicTowerAuto` (bao gồm thư mục `.github`).
2. Mở tab **Actions** của repository.
3. Chọn workflow **Build Magic Tower Auto APK**.
4. Nhấn **Run workflow** và chờ job hoàn tất.
5. Mở lần chạy thành công, kéo xuống **Artifacts**, tải `MagicTowerAuto-debug-apk`.
6. Giải nén artifact, lấy `app-debug.apk` và gửi sang điện thoại để cài.

APK debug được ký bằng debug key tự sinh của CI, phù hợp cài thử nghiệm; không phải bản phát hành Play Store.
