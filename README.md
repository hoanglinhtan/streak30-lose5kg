# Streak30 -5kg

Ứng dụng Android (Kotlin + Jetpack Compose + Material 3) đồng hành thử thách **30 ngày giảm 5kg** theo cơ chế giữ chuỗi (streak) mỗi ngày.

## Tính năng chính

- **Check-in nhiệm vụ hằng ngày để giữ streak 30 ngày**:
  - 4 thói quen cốt lõi: Ăn đúng mức calo, Tập luyện / Vận động, Uống đủ nước, Ngủ đủ giấc.
  - Tự động tính chuỗi hiện tại (current streak), chuỗi kỷ lục (best streak) và tổng số ngày hoàn thành.
- **Theo dõi cân nặng & Biểu đồ tiến độ -5kg**:
  - Nhập cân nặng hằng ngày, so sánh trực quan bằng biểu đồ đường giữa cân nặng thực tế và lộ trình mục tiêu từ ngày 1 đến ngày 30.
- **Lịch 30 ngày & Huy hiệu thành tích**:
  - Lưới 30 ngày phân màu rõ ràng theo trạng thái (Đạt 4/4, Chưa đủ, Bỏ lỡ, Hôm nay, Sắp tới), chạm từng ngày để xem/cập nhật chi tiết.
  - 8 huy hiệu mở khóa tự động theo mốc streak (1, 3, 7, 14, 30 ngày) và mốc cân nặng (-1 kg, nửa chặng đường, đạt mục tiêu).
- **Tính lượng calo đề xuất (BMR / TDEE)**:
  - Công thức Mifflin-St Jeor theo cân nặng, chiều cao, tuổi, giới tính và mức vận động.
  - Tích hợp ngưỡng sàn calo an toàn (`1.500 kcal` nam / `1.200 kcal` nữ) cùng khuyến nghị tăng vận động nếu mức thâm hụt lý thuyết vượt ngưỡng an toàn.
- **Nhắc nhở mỗi ngày bằng Notification**:
  - Lên lịch bằng `WorkManager` vào khung giờ tùy chọn (`19:00` – `21:30`), tự động bỏ qua nhắc nhở nếu hôm nay đã hoàn thành đủ 4/4 nhiệm vụ và tự khôi phục sau khi khởi động lại máy (`BootReceiver`).

## Build & Kiểm thử

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```
