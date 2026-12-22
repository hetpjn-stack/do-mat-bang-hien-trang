# Đo Mặt Bằng Hiện Trạng

Ứng dụng Android Kotlin + Jetpack Compose, nhập kích thước mm, tạo sơ đồ 2D, chia đoạn quanh ô cửa, lưu offline và xuất PNG.

## Chạy/build
- Android Studio Ladybug hoặc mới hơn, JDK 17, Android SDK 35.
- Mở thư mục dự án, chờ Gradle Sync.
- Chọn thiết bị/emulator Android 8.0+ rồi Run.
- Build APK: `gradle assembleDebug` (hoặc Android Studio > Build > Build APK(s)).
- APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Build tự động trên GitHub
1. Tạo repository GitHub mới.
2. Giải nén toàn bộ ZIP và đưa toàn bộ nội dung dự án lên repository, ở thư mục gốc.
3. Commit/push lên nhánh `main` (hoặc `master`). Workflow `.github/workflows/build-apk.yml` tự chạy.
4. Vào tab **Actions** > chọn workflow **Build Android APK** > chọn lần chạy mới nhất.
5. Ở cuối trang, mục **Artifacts**, tải `app-debug` (ZIP), giải nén để lấy `app-debug.apk`.
6. Gửi APK sang điện thoại, mở file bằng My Files và cho phép **Install unknown apps** đối với ứng dụng dùng để mở file; xác nhận cài đặt.

## Ghi chú kỹ thuật
- Nhập tường theo thứ tự A, B, C, D…; góc rẽ là góc quay có dấu dương theo quy ước toán học trong hệ tọa độ màn hình-mô hình. Mặc định 90°.
- Độ lệch cuối tường được cộng vào chiều dài: dương kéo dài, âm rút ngắn. Chiều dài hiệu dụng phải > 0.
- Ô cửa nằm trên một tường, đo từ đầu tường; đoạn tường còn lại được đặt nhãn A1/A2…; cửa đi ký hiệu D, cửa sổ ký hiệu W.
- Phiên bản này vẽ tim tuyến tường và dim dạng nhãn chữ, chưa phải bản vẽ CAD có offset hai mép tường/đường dim tiêu chuẩn. Góc tùy chỉnh hỗ trợ theo từng cạnh.
- Dữ liệu lưu bằng SharedPreferences cục bộ. UI có thao tác lưu, chưa có màn hình duyệt/nạp danh sách bản vẽ đã lưu.
- Với mặt bằng không khép kín, hình học vẫn hiển thị theo chuỗi tọa độ; phần mềm không tự ép khép kín hay tự cân sai số.
