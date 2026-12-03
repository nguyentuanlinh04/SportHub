# Task List - Real Firebase Complex ID (`pitch_id`) Sub-Pitches Sync

- [x] Update `PitchDetailActivity.java` to extract `pitch_id` from Intent and query `FirebaseComplexHelper.getLiveSubPitches(complexId, ...)` and pass `pitch_id` to `BookingTimeActivity`.
- [x] Update `BookingTimeActivity.java` to extract `pitch_id` from Intent and query `FirebaseComplexHelper.getLiveSubPitches(complexId, ...)` and `FirebaseBookingHelper.getLiveBookedSlots(complexId, ...)`.
- [x] Build and verify project compilation (`app:assembleDebug`).
- [x] Create walkthrough artifact (`walkthrough.artifact.md`).
