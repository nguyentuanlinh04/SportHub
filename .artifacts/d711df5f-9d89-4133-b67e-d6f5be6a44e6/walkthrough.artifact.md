# Walkthrough - Staff Role Routing for Account 0918234567

I have successfully updated the authentication and routing logic so that logging in with the phone number `0918234567` connects directly to the staff flow (`StaffMainActivity`).

## Changes

### Helpers & Activities

#### [FirebaseUserHelper.java](file:///C:/DuAn1/SportHub/app/src/main/java/fpoly/duan1/sporthub_new/helper/FirebaseUserHelper.java)
- Configured automatic role assignment for phone number `0918234567` to be `User.ROLE_NHAN_VIEN` (`"NHAN_VIEN"`).

#### [LoginActivity.java](file:///C:/DuAn1/SportHub/app/src/main/java/fpoly/duan1/sporthub_new/LoginActivity.java)
- Added explicit routing for `ROLE_NHAN_VIEN` to launch `StaffMainActivity.class` upon successful login.

---

## Verification Results

### Automated Tests
- Gradle build (`app:assembleDebug`) completed successfully without errors (`success = true`).
- Unit tests passed successfully (`1 passed, 0 skipped, 0 failed`).
