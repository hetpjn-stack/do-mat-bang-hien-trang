# Đo Mặt Bằng Hiện Trạng v2.0

Bản làm lại theo video 4072.mp4: giao diện tiêu đề xanh đậm, sơ đồ ở đầu, thẻ nhập riêng từng tường, số đo từng đoạn và ô cửa xen kẽ, tự cộng tổng cạnh.

## Build
- Android Studio mới, JDK 17, Android SDK 35.
- Mở project và Sync Gradle.
- Build > Build Bundle(s) / APK(s) > Build APK(s).
- APK: `app/build/outputs/apk/debug/app-debug.apk`.

## GitHub Actions
1. Upload toàn bộ nội dung project vào repository GitHub ở nhánh main.
2. Mở Actions > Build Android APK.
3. Mở lần chạy mới nhất, tải artifact `app-debug`.
4. Giải nén ZIP, lấy `app-debug.apk`, gửi sang Android và cài đặt.

## Cách nhập số đo
Trên từng tường, nhập lần lượt chiều dài các đoạn tường và chiều rộng ô cửa nằm giữa các đoạn. Ví dụ A1=2900, cửa đi=900, A2=400 thì tổng A=4200 mm. Dữ liệu được lưu cục bộ và có thể mở lại từ nút Mở bản vẽ.

## Giới hạn cần lưu ý
Bản này triển khai lại luồng nhập theo đoạn, sơ đồ động, lưu/mở offline và PNG. Hình học hiện dùng đường tim tường và nét dày trực quan; chưa phải bộ dựng CAD hoàn chỉnh với polygon offset/miter chính xác ở góc tường, dimension extension lines chuẩn CAD, cũng chưa hoàn tất tương tác đặt ổ điện/công tắc/đèn trên tọa độ tường. Góc tùy chỉnh là góc quay giữa hai tường liên tiếp. Cần kiểm thử build trên Android Studio trước khi cài.
