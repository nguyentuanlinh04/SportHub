# Bảng Kế Hoạch: Truy Vấn Chính Xác Sân Con Dựa Trên `pitch_id` Thực Tế Của Firebase

## 1. Mục Tiêu
- **Khắc phục lỗi không hiển thị sân con trên `PitchDetailActivity` & `BookingTimeActivity`:**
  - Trước đây, ứng dụng chuyển đổi `pitchName` thành slug bằng `.replaceAll("[^a-zA-Z0-9]", "_")`, gây sai lệch với ID thật trên Firebase (như `thang_long`, `cx_...`).
  - Chuyển sang truyền và sử dụng trực tiếp `pitch_id` (Firebase complex ID) qua Intent từ `HomeFragment` -> `PitchDetailActivity` -> `BookingTimeActivity`.
- **Hiển thị danh sách sân con động khi chọn giờ đặt (`BookingTimeActivity`):**
  - Render đúng các sân con thực tế (Sân 5, Sân 7, Sân 11,...) vào thanh chọn chip ngang trên màn hình chọn giờ đặt sân.

## 2. Các Bước Thực Hiện

### Bước 1: Cập nhật `PitchDetailActivity.java`
- Đọc `pitch_id` từ Intent (`intent.getStringExtra("pitch_id")`).
- Sử dụng `pitch_id` khi gọi `FirebaseComplexHelper.getLiveSubPitches(complexId, ...)`.
- Truyền tiếp `pitch_id` sang `BookingTimeActivity` qua Intent (`intent.putExtra("pitch_id", complexId)`).

### Bước 2: Cập nhật `BookingTimeActivity.java`
- Đọc `pitch_id` từ Intent (`intent.getStringExtra("pitch_id")`).
- Sử dụng `pitch_id` khi gọi `FirebaseComplexHelper.getLiveSubPitches(complexId, ...)` và `FirebaseBookingHelper.getLiveBookedSlots(complexId, ...)`.

### Bước 3: Kiểm Thử & Xác Thực
- Biên dịch ứng dụng (`app:assembleDebug`) thành công.
- Kiểm tra danh sách sân con hiển thị chính xác ở màn hình chi tiết cụm sân và màn hình chọn giờ đặt sân.
