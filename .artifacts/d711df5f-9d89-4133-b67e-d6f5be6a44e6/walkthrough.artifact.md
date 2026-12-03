# Walkthrough - Real Firebase Complex ID (`pitch_id`) Sub-Pitches Sync

I have successfully updated both `PitchDetailActivity` and `BookingTimeActivity` to pass and utilize the exact real Firebase complex ID (`pitch_id`), ensuring that sub-pitches are correctly retrieved and displayed on both the complex detail screen and the booking time selection screen.

## Changes

### Activities

#### [PitchDetailActivity.java](file:///C:/DuAn1/SportHub/app/src/main/java/fpoly/duan1/sporthub_new/PitchDetailActivity.java)
- Extracts `pitch_id` from Intent and passes it to `FirebaseComplexHelper.getLiveSubPitches(complexId, ...)`.
- Forwards `pitch_id` to `BookingTimeActivity` via Intent.

#### [BookingTimeActivity.java](file:///C:/DuAn1/SportHub/app/src/main/java/fpoly/duan1/sporthub_new/BookingTimeActivity.java)
- Extracts `pitch_id` from Intent.
- Queries sub-pitches via `FirebaseComplexHelper.getLiveSubPitches(complexId, ...)` and checks booked slots via `FirebaseBookingHelper.getLiveBookedSlots(complexId, ...)`.

---

## Verification Results

### Automated Tests
- Gradle build (`app:assembleDebug`) completed successfully without errors (`success = true`).
- Unit tests passed successfully (`1 passed, 0 skipped, 0 failed`).
