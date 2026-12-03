# Magic Tower Auto — Android prototype 0.1.0

## Mục tiêu
Ứng dụng Android native thử nghiệm vòng lặp tự động cho game Tháp Phép Thuật:
- OCR màn hình bằng ML Kit.
- Thao tác qua Android Accessibility Service.
- Nhận diện một số nhãn thắng/thua/khiêu chiến.
- Khi thua, chuyển sang kiểu đội hình kế tiếp trong 6 kiểu.
- Ghi nhật ký thao tác trong SharedPreferences.

## Quan trọng: giới hạn bản 0.1
Đây là **bản nền thử nghiệm**, chưa phải bot hoàn chỉnh:
1. OCR chỉ dò một số từ khóa; chưa nhận diện chính xác tầng và đội hình địch.
2. Chưa có dữ liệu chiến thắng/thất bại để khẳng định kiểu đội hình nào khắc chế đội hình nào. Cơ chế hiện tại chỉ thử xoay vòng 6 kiểu sau khi nhận diện màn hình thua.
3. Tọa độ nút bấm và hàng chọn đội hình phải hiệu chỉnh theo điện thoại, độ phân giải, tỷ lệ hiển thị và phiên bản game.
4. Điều kiện màn hình thắng/thua có thể cần tinh chỉnh theo giao diện thực tế.
5. Một số game có thể hạn chế chụp màn hình hoặc thao tác Trợ năng; không có cam kết tương thích tuyệt đối.

## Mở project
- Cài Android Studio (bản hỗ trợ Android Gradle Plugin 8.7.x).
- Mở thư mục `MagicTowerAuto`.
- Chờ Gradle Sync.
- Build > Build APK(s), cài APK debug lên điện thoại.

## Cách thử
1. Mở app, vào `BẬT QUYỀN TRỢ NĂNG`, bật Magic Tower Auto.
2. Mở game và vào đúng màn hình Tháp Phép Thuật.
3. Hiệu chỉnh tọa độ nút Khiêu chiến và hàng 6 biểu tượng đội hình theo màn hình điện thoại.
4. Bấm Bắt đầu tự động.
5. Theo dõi lần chạy đầu tiên; sẵn sàng tạm dừng nếu tọa độ chưa chuẩn.

## An toàn
- Chỉ dùng quyền Trợ năng và chụp màn hình do Android cung cấp.
- Không yêu cầu root, không đọc bộ nhớ riêng của game, không sửa gói game, không gửi yêu cầu giả lập tới máy chủ.
- Tự động hóa có thể vi phạm điều khoản của trò chơi hoặc dẫn đến giới hạn tài khoản; người dùng cần tự kiểm tra quy định game.
