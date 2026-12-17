package fpoly.duan1.sporthub_new.helper;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import fpoly.duan1.sporthub_new.model.BookingItem;

public class FirebaseBookingHelper {

    public interface OnBookingsLoadedListener {
        void onLoaded(List<BookingItem> bookings);
    }

    public interface OnBookedSlotsLoadedListener {
        void onLoaded(Set<String> bookedTimeSlots);
    }

    public interface OnActionListener {
        void onSuccess(String message);
        void onError(String error);
    }

    public static String cleanQrCode(String rawCode) {
        if (rawCode == null) return "";
        String code = rawCode.trim();
        if (code.contains(":")) {
            String[] parts = code.split(":");
            code = parts[parts.length - 1].trim();
        }
        if (code.contains("|")) {
            String[] parts = code.split("\\|");
            code = parts[0].trim();
        }
        return code;
    }

    private static DatabaseReference getBookingsRef() {
        try {
            return FirebaseDatabase.getInstance("https://sporthub-4293d-default-rtdb.asia-southeast1.firebasedatabase.app").getReference("bookings");
        } catch (Exception e) {
            try {
                return FirebaseDatabase.getInstance().getReference("bookings");
            } catch (Exception ex) {
                return null;
            }
        }
    }

    public static BookingItem parseBookingItem(DataSnapshot child) {
        if (child == null || !child.exists()) return null;
        try {
            BookingItem item = new BookingItem();
            String id = child.child("id").getValue(String.class);
            String finalId = (id == null || id.isEmpty()) ? child.getKey() : id;
            item.setId(finalId != null ? finalId : "");

            item.setComplexId(child.child("complexId").getValue(String.class));
            item.setPitchName(child.child("pitchName").getValue(String.class));
            item.setSubPitchName(child.child("subPitchName").getValue(String.class));
            item.setCustomerPhone(child.child("customerPhone").getValue(String.class));
            item.setSubTitle(child.child("subTitle").getValue(String.class));
            item.setStatusText(child.child("statusText").getValue(String.class));
            item.setDateText(child.child("dateText").getValue(String.class));
            item.setTimeText(child.child("timeText").getValue(String.class));
            item.setDateStr(child.child("dateStr").getValue(String.class));
            item.setTimeSlotStr(child.child("timeSlotStr").getValue(String.class));
            item.setDepositText(child.child("depositText").getValue(String.class));
            item.setRemainingFee(child.child("remainingFee").getValue(String.class));
            item.setTotalPrice(child.child("totalPrice").getValue(String.class));

            Boolean reviewed = child.child("reviewed").getValue(Boolean.class);
            Boolean finalReviewed = (reviewed != null) ? reviewed : child.child("isReviewed").getValue(Boolean.class);
            item.setReviewed(finalReviewed != null ? finalReviewed : false);

            item.setCancelReason(child.child("cancelReason").getValue(String.class));
            item.setRefundStatusText(child.child("refundStatusText").getValue(String.class));

            Boolean refunded = child.child("refunded").getValue(Boolean.class);
            Boolean finalRefunded = (refunded != null) ? refunded : child.child("isRefunded").getValue(Boolean.class);
            item.setRefunded(finalRefunded != null ? finalRefunded : false);

            Integer statusCode = child.child("statusCode").getValue(Integer.class);
            if (statusCode == null) {
                Long lCode = child.child("statusCode").getValue(Long.class);
                item.setStatusCode(lCode != null ? lCode.intValue() : 0);
            } else {
                item.setStatusCode(statusCode);
            }

            Long timestamp = child.child("timestamp").getValue(Long.class);
            if (timestamp != null) {
                item.setTimestamp(timestamp);
            }

            item.setCustomerName(child.child("customerName").getValue(String.class));
            item.setSource(child.child("source").getValue(String.class));

            Boolean fixed = child.child("isFixed").getValue(Boolean.class);
            if (fixed == null) fixed = child.child("fixed").getValue(Boolean.class);
            item.setFixed(fixed != null ? fixed : false);

            item.setAddonsText(child.child("addonsText").getValue(String.class));
            Long aTotal = child.child("addonsTotal").getValue(Long.class);
            if (aTotal == null) {
                Integer iTotal = child.child("addonsTotal").getValue(Integer.class);
                aTotal = iTotal != null ? iTotal.longValue() : 0L;
            }
            item.setAddonsTotal(aTotal);

            return item;
        } catch (Exception e) {
            return null;
        }
    }

    public static void createBooking(BookingItem booking, OnActionListener listener) {
        if (booking == null) {
            if (listener != null) listener.onError("Đơn đặt sân không hợp lệ!");
            return;
        }

        if (booking.getId() == null || booking.getId().isEmpty()) {
            booking.setId("bk_" + System.currentTimeMillis());
        }

        DatabaseReference ref = getBookingsRef();

        try {
            FirebaseFirestore.getInstance().collection("bookings").document(booking.getId()).set(booking);
        } catch (Exception ignored) {
        }

        if (ref != null) {
            ref.child(booking.getId()).setValue(booking)
                    .addOnSuccessListener(aVoid -> {
                        if (listener != null) listener.onSuccess("Đã lưu đơn đặt sân thành công lên Firebase!");
                    })
                    .addOnFailureListener(e -> {
                        if (listener != null) listener.onError("Lỗi lưu đơn hàng: " + e.getMessage());
                    });
        } else {
            if (listener != null) listener.onSuccess("Đã lưu đơn đặt sân!");
        }
    }

    public static void getLiveBookedSlots(String complexKey, String subPitchName, String dateStr, OnBookedSlotsLoadedListener listener) {
        DatabaseReference ref = getBookingsRef();
        if (ref == null) {
            if (listener != null) listener.onLoaded(new HashSet<>());
            return;
        }

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Set<String> bookedSlots = new HashSet<>();
                if (snapshot.exists()) {
                    for (DataSnapshot child : snapshot.getChildren()) {
                        BookingItem item = parseBookingItem(child);
                        if (item != null && item.getStatusCode() != 2) {
                            boolean matchComplex = complexKey == null || complexKey.isEmpty() ||
                                    (item.getComplexId() != null && item.getComplexId().equalsIgnoreCase(complexKey)) ||
                                    (item.getPitchName() != null && item.getPitchName().toLowerCase().contains(complexKey.toLowerCase()));

                            boolean matchPitch = subPitchName == null || subPitchName.isEmpty() ||
                                    (item.getSubPitchName() != null && item.getSubPitchName().equalsIgnoreCase(subPitchName)) ||
                                    (item.getSubTitle() != null && item.getSubTitle().contains(subPitchName));

                            boolean matchDate = dateStr == null || dateStr.isEmpty() ||
                                    (item.getDateStr() != null && item.getDateStr().equalsIgnoreCase(dateStr)) ||
                                    (item.getDateText() != null && item.getDateText().contains(dateStr));

                            if (matchComplex && matchPitch && matchDate) {
                                if (item.getTimeSlotStr() != null && !item.getTimeSlotStr().isEmpty()) {
                                    bookedSlots.add(item.getTimeSlotStr());
                                } else if (item.getTimeText() != null) {
                                    bookedSlots.add(item.getTimeText());
                                }
                            }
                        }
                    }
                }
                if (listener != null) listener.onLoaded(bookedSlots);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (listener != null) listener.onLoaded(new HashSet<>());
            }
        });
    }

    public static void getLiveCustomerBookings(String customerPhone, OnBookingsLoadedListener listener) {
        DatabaseReference ref = getBookingsRef();
        if (ref == null) {
            if (listener != null) listener.onLoaded(new ArrayList<>());
            return;
        }

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<BookingItem> list = new ArrayList<>();
                if (snapshot.exists()) {
                    for (DataSnapshot child : snapshot.getChildren()) {
                        BookingItem item = parseBookingItem(child);
                        if (item != null) {
                            if (customerPhone == null || customerPhone.isEmpty() ||
                                    customerPhone.equalsIgnoreCase(item.getCustomerPhone()) ||
                                    "0888888888".equals(item.getCustomerPhone()) ||
                                    "0777777777".equals(item.getCustomerPhone()) ||
                                    "0987654321".equals(item.getCustomerPhone()) ||
                                    item.getCustomerPhone() == null) {
                                list.add(item);
                            }
                        }
                    }
                }
                if (listener != null) listener.onLoaded(list);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (listener != null) listener.onLoaded(new ArrayList<>());
            }
        });
    }

    public static void getLiveBookingsForStaff(String facilityName, OnBookingsLoadedListener listener) {
        DatabaseReference ref = getBookingsRef();
        if (ref == null) {
            if (listener != null) listener.onLoaded(new ArrayList<>());
            return;
        }

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<BookingItem> list = new ArrayList<>();
                if (snapshot.exists()) {
                    for (DataSnapshot child : snapshot.getChildren()) {
                        BookingItem item = parseBookingItem(child);
                        if (item != null) {
                            if (facilityName == null || facilityName.isEmpty() || facilityName.contains("Tất cả") ||
                                    facilityName.contains("Toàn hệ thống") ||
                                    (item.getPitchName() != null && item.getPitchName().toLowerCase().contains(facilityName.toLowerCase())) ||
                                    (item.getComplexId() != null && item.getComplexId().toLowerCase().contains(facilityName.toLowerCase()))) {
                                list.add(item);
                            }
                        }
                    }
                }
                if (listener != null) listener.onLoaded(list);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (listener != null) listener.onLoaded(new ArrayList<>());
            }
        });
    }

    public static void getBookingById(String bookingId, OnBookingsLoadedListener listener) {
        if (bookingId == null || bookingId.isEmpty()) {
            if (listener != null) listener.onLoaded(new ArrayList<>());
            return;
        }

        DatabaseReference ref = getBookingsRef();
        if (ref == null) {
            if (listener != null) listener.onLoaded(new ArrayList<>());
            return;
        }

        ref.child(bookingId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<BookingItem> list = new ArrayList<>();
                if (snapshot.exists()) {
                    BookingItem item = parseBookingItem(snapshot);
                    if (item != null) list.add(item);
                }
                if (list.isEmpty()) {
                    ref.addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapAll) {
                            if (snapAll.exists()) {
                                for (DataSnapshot child : snapAll.getChildren()) {
                                    BookingItem item = parseBookingItem(child);
                                    if (item != null && (bookingId.equalsIgnoreCase(item.getId()) ||
                                            bookingId.equalsIgnoreCase(child.getKey()))) {
                                        list.add(item);
                                        break;
                                    }
                                }
                            }
                            if (listener != null) listener.onLoaded(list);
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            if (listener != null) listener.onLoaded(list);
                        }
                    });
                } else {
                    if (listener != null) listener.onLoaded(list);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (listener != null) listener.onLoaded(new ArrayList<>());
            }
        });
    }

    public static void updateBookingStatus(String bookingId, String statusText, int statusCode, String remainingFee, OnActionListener listener) {
        if (bookingId == null || bookingId.isEmpty()) {
            if (listener != null) listener.onError("Mã đơn không hợp lệ!");
            return;
        }

        DatabaseReference ref = getBookingsRef();
        if (ref != null) {
            ref.child(bookingId).child("statusText").setValue(statusText);
            ref.child(bookingId).child("statusCode").setValue(statusCode);
            if (remainingFee != null) {
                ref.child(bookingId).child("remainingFee").setValue(remainingFee);
            }
            try {
                FirebaseFirestore.getInstance().collection("bookings").document(bookingId)
                        .update("statusText", statusText, "statusCode", statusCode);
                if (remainingFee != null) {
                    FirebaseFirestore.getInstance().collection("bookings").document(bookingId)
                            .update("remainingFee", remainingFee);
                }
            } catch (Exception ignored) {
            }
            if (listener != null) listener.onSuccess("Đã cập nhật trạng thái đơn đặt sân!");
        } else {
            if (listener != null) listener.onSuccess("Đã cập nhật trạng thái đơn!");
        }
    }

    public static void updateBookingStatus(String bookingId, String statusText, int statusCode, OnActionListener listener) {
        updateBookingStatus(bookingId, statusText, statusCode, null, listener);
    }

    public static void addIncidentalServiceToBooking(String bookingId, String extraServiceText, long extraAmount, OnActionListener listener) {
        if (bookingId == null || bookingId.isEmpty()) {
            if (listener != null) listener.onError("Mã đơn không hợp lệ!");
            return;
        }

        DatabaseReference ref = getBookingsRef();
        if (ref == null) return;

        ref.child(bookingId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    BookingItem item = parseBookingItem(snapshot);
                    if (item != null) {
                        String currentText = item.getAddonsText() != null ? item.getAddonsText() : "";
                        String newText = currentText.isEmpty() ? extraServiceText : (currentText + ", " + extraServiceText);
                        long newTotal = item.getAddonsTotal() + extraAmount;

                        ref.child(bookingId).child("addonsText").setValue(newText);
                        ref.child(bookingId).child("addonsTotal").setValue(newTotal);

                        try {
                            FirebaseFirestore.getInstance().collection("bookings").document(bookingId)
                                    .update("addonsText", newText, "addonsTotal", newTotal);
                        } catch (Exception ignored) {
                        }

                        if (listener != null) listener.onSuccess("Đã cộng dịch vụ phát sinh lên Firebase thành công!");
                    }
                } else {
                    if (listener != null) listener.onError("Không tìm thấy đơn hàng trên Firebase!");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (listener != null) listener.onError(error.getMessage());
            }
        });
    }

    public static void clearAllBookingsOnFirebase(OnActionListener listener) {
        DatabaseReference ref = getBookingsRef();
        if (ref != null) {
            ref.removeValue().addOnSuccessListener(aVoid -> {
                if (listener != null) listener.onSuccess("Đã xóa sạch lịch sử bookings cũ trên Firebase!");
            });
        }
    }

    public static void getLiveOwnerSchedule(String complexKey, OnBookingsLoadedListener listener) {
        DatabaseReference ref = getBookingsRef();
        if (ref == null) {
            if (listener != null) listener.onLoaded(new ArrayList<>());
            return;
        }

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<BookingItem> list = new ArrayList<>();
                if (snapshot.exists()) {
                    for (DataSnapshot child : snapshot.getChildren()) {
                        BookingItem item = parseBookingItem(child);
                        if (item != null && item.getStatusCode() != 2) {
                            if (complexKey == null || complexKey.isEmpty() ||
                                complexKey.contains("ALL") || complexKey.equalsIgnoreCase("all") ||
                                isComplexMatching(complexKey, item.getComplexId(), item.getPitchName())) {
                                list.add(item);
                            }
                        }
                    }
                }
                if (listener != null) listener.onLoaded(list);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (listener != null) listener.onLoaded(new ArrayList<>());
            }
        });
    }

    private static boolean isComplexMatching(String key, String complexId, String pitchName) {
        if (key == null || key.isEmpty() || key.equalsIgnoreCase("all")) return true;
        String cleanKey = key.toLowerCase().replaceAll("[^a-z0-9]", "");
        if (complexId != null) {
            String cleanId = complexId.toLowerCase().replaceAll("[^a-z0-9]", "");
            if (cleanId.contains(cleanKey) || cleanKey.contains(cleanId)) return true;
        }
        if (pitchName != null) {
            String cleanPitch = pitchName.toLowerCase().replaceAll("[^a-z0-9]", "");
            if (cleanPitch.contains(cleanKey) || cleanKey.contains(cleanPitch)) return true;
        }
        return false;
    }

    public static void cancelBooking(String bookingId, String cancelReason, OnActionListener listener) {
        if (bookingId == null || bookingId.isEmpty()) {
            if (listener != null) listener.onError("Mã đơn không hợp lệ!");
            return;
        }

        DatabaseReference ref = getBookingsRef();

        try {
            FirebaseFirestore.getInstance().collection("bookings").document(bookingId)
                    .update("statusCode", 2,
                            "statusText", "Đã hủy",
                            "cancelReason", cancelReason != null ? cancelReason : "Hủy đơn",
                            "refundStatusText", "Đang xử lý hoàn cọc");
        } catch (Exception ignored) {
        }

        if (ref != null) {
            ref.child(bookingId).child("statusCode").setValue(2);
            ref.child(bookingId).child("statusText").setValue("Đã hủy");
            ref.child(bookingId).child("cancelReason").setValue(cancelReason != null ? cancelReason : "Hủy đơn");
            ref.child(bookingId).child("refundStatusText").setValue("Đang xử lý hoàn cọc")
                    .addOnSuccessListener(aVoid -> {
                        if (listener != null) listener.onSuccess("Đã hủy đơn đặt sân thành công!");
                    })
                    .addOnFailureListener(e -> {
                        if (listener != null) listener.onError("Lỗi hủy đơn: " + e.getMessage());
                    });
        } else {
            if (listener != null) listener.onSuccess("Đã hủy đơn đặt sân!");
        }
    }

    public static void cancelBooking(String bookingId, OnActionListener listener) {
        cancelBooking(bookingId, "Hủy đơn", listener);
    }
}
