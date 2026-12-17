# Kế Hoạch Đồng Bộ Realtime Cụm Sân & Sân Con Lên Luồng Đặt Sân Của Khách Hàng

## 1. Mục Tiêu & Tổng Quan

1. **Hiển Thị Tức Thời Cụm Sân Mới Hoạt Động Lên Trang Chủ Khách Hàng (`HomeFragment.java` & `FirebaseComplexHelper.java`)**:
   - Khi Chủ sân tạo mới hoặc bật trạng thái **Hoạt động (`ACTIVE`)** cho một cụm sân, cụm sân đó lập tức được đẩy theo thời gian thực (Realtime) lên màn hình Trang chủ của Khách hàng (`HomeFragment` / `rvPitches` / `PitchAdapter`).

2. **Đồng Bộ Danh Sách Sân Con Realtime Lên Màn Hình Đặt Sân (`BookingTimeActivity.java` & `PitchDetailActivity.java`)**:
   - Khi Chủ sân thêm mới các sân con (Sân 5-A, Sân 5-B, Sân 7-1, Sân 11...), danh sách sân con lập tức hiển thị trên thanh chọn sân con (`rvSubPitches`) trong luồng Khách hàng chọn giờ đặt sân.
   - Giá thuê của từng sân con (giá giờ thường & giá giờ vàng) tự động tính toán chính xác theo mức giá mà Chủ sân đã thiết lập.

3. **Kết Nối Hoàn Chỉnh Dữ Liệu Đặt Sân & Thanh Toán VietQR Tự Động**:
   - Khách hàng chọn ngày $\rightarrow$ Chọn sân con thực tế $\rightarrow$ Chọn khung giờ $\rightarrow$ Thanh toán cọc qua mã QR VietQR tự động.
   - Ngay khi đặt sân thành công:
     - Khung giờ được đánh dấu **Đã đặt** trên luồng Khách hàng.
     - Đơn hiển thị trên **Lịch sân Chủ sân** (`OwnerScheduleActivity`) và **Lịch làm việc Nhân viên** (`StaffHomeFragment`).
     - Số tiền cọc/toàn phần cộng dồn trực tiếp vào **Doanh thu Chủ sân** (`OwnerFinanceActivity`) & **Tổng quan Admin** (`AdminDashboardFragment`).

---

## 2. Đề Xuất Thay Đổi Chi Tiết

### [BookingTimeActivity.java](file:///C:/DuAn1/SportHub/app/src/main/java/fpoly/duan1/sporthub_new/BookingTimeActivity.java)
#### [MODIFY] [BookingTimeActivity.java](file:///C:/DuAn1/SportHub/app/src/main/java/fpoly/duan1/sporthub_new/BookingTimeActivity.java)
- Cập nhật hàm `setupSubPitches()`: Lắng nghe danh sách sân con Realtime từ Firebase theo `complexId` / tên cụm sân.
- Cập nhật hàm `setupTimeSlotsWithBooked()`: Áp dụng giá thuê thực tế `sp.getPricePerHour()` của từng sân con do Chủ sân cài đặt.

---

### [PitchDetailActivity.java](file:///C:/DuAn1/SportHub/app/src/main/java/fpoly/duan1/sporthub_new/PitchDetailActivity.java)
#### [MODIFY] [PitchDetailActivity.java](file:///C:/DuAn1/SportHub/app/src/main/java/fpoly/duan1/sporthub_new/PitchDetailActivity.java)
- Truyền chính xác mã `pitch_id` (hoặc tên cụm sân) sang `BookingTimeActivity` để hiển thị đúng toàn bộ danh sách sân con thực tế.

---

### [FirebaseComplexHelper.java](file:///C:/DuAn1/SportHub/app/src/main/java/fpoly/duan1/sporthub_new/helper/FirebaseComplexHelper.java)
#### [MODIFY] [FirebaseComplexHelper.java](file:///C:/DuAn1/SportHub/app/src/main/java/fpoly/duan1/sporthub_new/helper/FirebaseComplexHelper.java)
- Đảm bảo hàm `getLiveActiveComplexes` phát sóng Realtime tất cả các cụm sân mới tạo sang giao diện Khách hàng.

---

## 3. Kế Hoạch Kiểm Thử (Verification Plan)

### Biên Dịch Mã Nguồn (Automated Build)
- Chạy `gradle_build("app:assembleDebug")` xác nhận dự án biên dịch thành công 100%.

### Kiểm Thử Thực Tế (Manual Verification)
1. **Chủ Sân Tạo Cụm Sân & Sân Con Mới**:
   - Chủ sân thêm cụm sân mới (VD: *Sân Cầu Giấy Arena*) với trạng thái **Hoạt động**.
   - Chủ sân thêm 2 sân con: *Sân 5-VIP* (250k/h) và *Sân 7-VIP* (450k/h).
2. **Kiểm Tra Luồng Khách Hàng**:
   - Mở ứng dụng với tài khoản Khách hàng $\rightarrow$ Trang chủ xuất hiện ngay cụm sân *Sân Cầu Giấy Arena*.
   - Nhấp vào xem chi tiết $\rightarrow$ Chọn **Đặt sân ngay** $\rightarrow$ Thanh chọn sân con xuất hiện *Sân 5-VIP* và *Sân 7-VIP*.
   - Chọn giờ & thanh toán QR $\rightarrow$ Đơn đặt được lưu thành công lên Firebase.
