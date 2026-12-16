# Kế Hoạch Đồng Bộ Ảnh Đại Diện & Ảnh Cơ Sở Giữa Luồng Chủ Sân Và Khách Hàng

## 1. Mục Tiêu & Tổng Quan

1. **Đồng Bộ Nạp/Lưu Ảnh Trên Firebase (`FirebaseComplexHelper.java`)**:
   - Bổ sung logic đọc `avatarUri` và danh sách `facilityPhotoUris` từ Firebase DataSnapshot trong hàm `parseOwnerComplex`.
   - Đảm bảo khi Chủ sân tạo/sửa cụm sân, đường dẫn `avatarUri` và danh sách `facilityPhotoUris` được lưu vĩnh viễn trên Firebase Realtime Database & Firestore.

2. **Cập Nhật Giao Diện Luồng Chủ Sân (`OwnerComplexDetailActivity` & `ItemOwnerComplexCardAdapter`)**:
   - **Ảnh đại diện (`avatarUri`)**: Hiển thị làm Banner trên cùng của trang Chi tiết cụm sân (`OwnerComplexDetailActivity`) và làm Avatar hiển thị ở Danh sách cơ sở menu chính (`OwnerMainActivity` / Card cụm sân).
   - **Ảnh cơ sở (`facilityPhotoUris`)**: Hiển thị trực tiếp dưới dạng danh sách ảnh mô tả/thư viện trong trang Chi tiết cụm sân (`OwnerComplexDetailActivity`).

3. **Đồng Bộ Sang Luồng Khách Hàng (`PitchDetailActivity` & `PitchComplexAdapter` / `HomeFragment`)**:
   - **Trang Chi tiết sân (`PitchDetailActivity`)**:
     - Nạp `avatarUri` của cụm sân làm Hero Banner trên cùng.
     - Nạp danh sách `facilityPhotoUris` hiển thị mục Hình ảnh cơ sở và cập nhật số lượng ảnh (`tvPhotoCount`).
   - **Menu chính Khách hàng (`HomeFragment` / Card sân bóng)**:
     - Nạp `avatarUri` làm ảnh đại diện sân bóng trên danh sách cơ sở.

---

## 2. Đề Xuất Thay Đổi Chi Tiết

### [FirebaseComplexHelper.java](file:///C:/DuAn1/SportHub/app/src/main/java/fpoly/duan1/sporthub_new/helper/FirebaseComplexHelper.java)
#### [MODIFY] [FirebaseComplexHelper.java](file:///C:/DuAn1/SportHub/app/src/main/java/fpoly/duan1/sporthub_new/helper/FirebaseComplexHelper.java)
- Cập nhật `parseOwnerComplex`: Đọc `avatarUri` và `facilityPhotoUris` từ DataSnapshot.
- Cập nhật `getLiveActiveComplexes`: Truyền `avatarUri` và `facilityPhotoUris` sang mô hình `PitchComplex` cho Khách hàng.

---

### [PitchComplex.java](file:///C:/DuAn1/SportHub/app/src/main/java/fpoly/duan1/sporthub_new/model/PitchComplex.java)
#### [MODIFY] [PitchComplex.java](file:///C:/DuAn1/SportHub/app/src/main/java/fpoly/duan1/sporthub_new/model/PitchComplex.java)
- Bổ sung trường `avatarUri` và `facilityPhotoUris` vào model `PitchComplex`.

---

### [OwnerComplexDetailActivity.java](file:///C:/DuAn1/SportHub/app/src/main/java/fpoly/duan1/sporthub_new/OwnerComplexDetailActivity.java)
#### [MODIFY] [OwnerComplexDetailActivity.java](file:///C:/DuAn1/SportHub/app/src/main/java/fpoly/duan1/sporthub_new/OwnerComplexDetailActivity.java)
- Nạp `avatarUri` lên banner `imgDetailBanner`.
- Nạp danh sách `facilityPhotoUris` lên danh sách hình ảnh cơ sở `containerFacilityPhotos`.

---

### [PitchDetailActivity.java](file:///C:/DuAn1/SportHub/app/src/main/java/fpoly/duan1/sporthub_new/PitchDetailActivity.java)
#### [MODIFY] [PitchDetailActivity.java](file:///C:/DuAn1/SportHub/app/src/main/java/fpoly/duan1/sporthub_new/PitchDetailActivity.java)
- Nạp `avatarUri` lên `imgHeroBannerPitch` / Banner trên cùng.
- Nạp `facilityPhotoUris` hiển thị phần Hình ảnh cơ sở và đếm số ảnh (`tvPhotoCount`).

---

## 3. Kế Hoạch Kiểm Thử (Verification Plan)

### Biên Dịch Mã Nguồn (Automated Build)
- Chạy `gradle_build("app:assembleDebug")` xác nhận dự án biên dịch thành công 100%.

### Kiểm Thử Thực Tế (Manual Verification)
1. **Thử nghiệm Tạo Cụm Sân Với Ảnh Từ Thư Viện**:
   - Vào màn hình Thêm cụm sân $\rightarrow$ Chọn Ảnh đại diện & 3 Ảnh cơ sở từ Thư viện $\rightarrow$ Nhấp "Tạo cụm sân".
2. **Kiểm thử Luồng Chủ Sân**:
   - Mở màn hình Chi tiết cụm sân vừa tạo $\rightarrow$ Kiểm tra Banner trên cùng hiển thị đúng Ảnh đại diện, mục Hình ảnh cơ sở hiển thị đủ 3 ảnh đã tải.
3. **Kiểm thử Luồng Khách Hàng**:
   - Mở app Khách hàng $\rightarrow$ Kiểm tra Card cụm sân ở trang chủ hiển thị đúng Ảnh đại diện.
   - Nhấp vào xem Chi tiết sân $\rightarrow$ Banner trên cùng & mục Hình ảnh cơ sở hiển thị chính xác các ảnh vừa tải.
