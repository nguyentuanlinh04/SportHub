# Bảng Công Việc (Task List) - Cập Nhật Tức Thời Khi Thêm/Sửa Sân Con Cho Chủ Sân

- [x] Cập nhật `OwnerComplexDetailActivity.java`:
  - Trong callback `onSuccess` của `saveSubPitch`: Thêm sân mới vào `currentComplex.addSubPitch(subPitch)` và gọi lại `loadLiveOwnerSubPitches(currentComplexId)` ngay lập tức.
  - Khi sửa sân con: Gọi `saveSubPitch` đồng bộ Firebase và làm mới danh sách `loadLiveOwnerSubPitches` tức thời.
- [x] Biên dịch ứng dụng bằng `gradle_build("app:assembleDebug")` xác nhận thành công 100%.
- [x] Báo cáo kết quả tại `walkthrough.artifact.md`.
