package fpoly.duan1.sporthub_new.helper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import fpoly.duan1.sporthub_new.R;
import fpoly.duan1.sporthub_new.model.BookingOrder;
import fpoly.duan1.sporthub_new.model.ShiftHandoverState;
import fpoly.duan1.sporthub_new.model.StaffNotification;

public class StaffDataStore {
    // Staff Profile info
    private static String staffName = "Minh";
    private static String staffPhone = "+84 912 345 678";
    private static String staffEmail = "minh.staff@sporthub.vn";
    private static String staffRole = "Nhân viên";
    private static String staffCode = "NV-014";

    // Operational statistics
    private static int totalOrders = 14;
    private static int activeOrders = 2;
    private static int pendingCheckIns = 3;
    private static int checkInCount = 5;
    private static int collectedOrders = 4;
    private static int manualOrders = 1;
    private static final long baseDebt = 995000;
    private static long extraDebt = 0;
    private static int debtOrdersCount = 2;
    private static long incidentalServiceAdded = 0;
    private static boolean isCheckedIn = false;
    private static String currentFacility = "Sân Kiều Mai";

    private static int orderCodeCounter = 171;
    private static final List<BookingOrder> bookingList = new ArrayList<>();
    private static final List<StaffNotification> notificationList = new ArrayList<>();
    private static BookingOrder latestCreatedOrder = null;
    private static final ShiftHandoverState currentHandover = new ShiftHandoverState();

    static {
        initDefaultBookings();
        initDefaultNotifications();
    }

    private static void initDefaultBookings() {
        if (!bookingList.isEmpty()) return;
    }

    public static synchronized void updateFromFirebaseBookings(List<fpoly.duan1.sporthub_new.model.BookingItem> firebaseBookings) {
        if (firebaseBookings == null) return;
        bookingList.clear();

        for (fpoly.duan1.sporthub_new.model.BookingItem bk : firebaseBookings) {
            if (bk.getStatusCode() == 2) continue;

            String orderCode = bk.getId() != null && !bk.getId().isEmpty() ? bk.getId() : "SH-1000";
            String custName = bk.getCustomerName() != null && !bk.getCustomerName().isEmpty() 
                    ? bk.getCustomerName() 
                    : (bk.getSubTitle() != null && !bk.getSubTitle().isEmpty() ? bk.getSubTitle() : "Khách vãng lai");
            String custPhone = bk.getCustomerPhone() != null && !bk.getCustomerPhone().isEmpty() ? bk.getCustomerPhone() : "0900 000 000";
            String court = bk.getSubPitchName() != null && !bk.getSubPitchName().isEmpty() ? bk.getSubPitchName() : "Sân con";

            String timeSlot = bk.getTimeSlotStr() != null && !bk.getTimeSlotStr().isEmpty() 
                    ? bk.getTimeSlotStr() 
                    : (bk.getTimeText() != null ? bk.getTimeText() : "18:00 – 19:30");

            String[] times = timeSlot.split("–|-");
            String startTime = times.length > 0 ? times[0].trim() : "18:00";
            String endTime = times.length > 1 ? times[1].trim() : "19:30";

            String date = bk.getDateStr() != null ? bk.getDateStr() : (bk.getDateText() != null ? bk.getDateText() : "Hôm nay");

            long price = 850000;
            try {
                if (bk.getTotalPrice() != null && !bk.getTotalPrice().isEmpty()) {
                    price = Long.parseLong(bk.getTotalPrice().replaceAll("[^0-9]", ""));
                }
            } catch (Exception ignored) {}

            long deposit = 0;
            try {
                if (bk.getDepositText() != null && !bk.getDepositText().isEmpty()) {
                    deposit = Long.parseLong(bk.getDepositText().replaceAll("[^0-9]", ""));
                }
            } catch (Exception ignored) {}

            long remainingAmount = 0;
            try {
                if (bk.getRemainingFee() != null && !bk.getRemainingFee().isEmpty()) {
                    remainingAmount = Long.parseLong(bk.getRemainingFee().replaceAll("[^0-9]", ""));
                } else {
                    remainingAmount = price - deposit;
                }
            } catch (Exception ignored) {
                remainingAmount = price - deposit;
            }
            if (remainingAmount < 0) remainingAmount = 0;
            if (bk.getStatusCode() == 1) remainingAmount = 0;

            String status = "Chờ check-in";
            if (bk.getStatusCode() == 1) status = "Hoàn thành";
            else if (bk.getStatusText() != null && !bk.getStatusText().isEmpty()) status = bk.getStatusText();

            String paymentStatus = "Đã thanh toán";
            if (remainingAmount == 0 || bk.getStatusCode() == 1) {
                paymentStatus = "Đã thanh toán";
            } else if (deposit > 0) {
                paymentStatus = "Đã cọc " + String.format(Locale.GERMANY, "%,dđ", deposit);
            } else {
                paymentStatus = "Trả sau tiền mặt";
            }

            String source = bk.getSource() != null ? bk.getSource() : (orderCode.startsWith("VL") ? "Tạo thủ công · Khách vãng lai" : "Trực tuyến");
            boolean isManual = orderCode.startsWith("VL") || "Tạo thủ công · Khách vãng lai".equals(source);

            BookingOrder order = new BookingOrder(
                    orderCode,
                    custName,
                    custPhone,
                    court,
                    timeSlot,
                    startTime,
                    endTime,
                    date,
                    price,
                    deposit,
                    remainingAmount,
                    status,
                    paymentStatus,
                    "Chuyển khoản / Tiền mặt",
                    source,
                    bk.getAddonsText() != null ? bk.getAddonsText() : "",
                    currentFacility,
                    isManual
            );

            bookingList.add(order);
        }

        totalOrders = bookingList.size();
        int active = 0;
        int pending = 0;
        long totalDebtSum = 0;
        int debtCount = 0;

        for (BookingOrder order : bookingList) {
            if ("Đang đá".equalsIgnoreCase(order.getStatus())) active++;
            if ("Chờ check-in".equalsIgnoreCase(order.getStatus()) || "Sắp tới".equalsIgnoreCase(order.getStatus())) pending++;
            if (!"Hoàn thành".equalsIgnoreCase(order.getStatus()) && order.getRemainingAmount() > 0) {
                totalDebtSum += order.getRemainingAmount();
                debtCount++;
            }
        }
        activeOrders = active;
        pendingCheckIns = pending;
        extraDebt = totalDebtSum;
        debtOrdersCount = debtCount;
    }

    private static void initDefaultNotifications() {
        if (!notificationList.isEmpty()) return;

        notificationList.add(new StaffNotification(
                "notif_1",
                "Sắp đến giờ: 18:00 hôm nay",
                "Sân 5-A · Minh · SH-1108-0152 · 18–20h · Cọc 255.000đ · Còn thu 595.000đ",
                "17:45",
                "ORDER",
                false,
                R.drawable.ic_clock_amber,
                R.drawable.bg_circle_orange,
                "SH-1108-0152"
        ));

        notificationList.add(new StaffNotification(
                "notif_2",
                "Chủ sân nhắc nộp báo cáo ca",
                "Gửi báo cáo bàn giao ca chiều trước 22:15 · CN 08/11/2026",
                "17:30",
                "SHIFT",
                false,
                R.drawable.ic_report_blue,
                R.drawable.bg_squircle_blue_soft,
                null
        ));

        notificationList.add(new StaffNotification(
                "notif_3",
                "Đơn mới đặt online",
                "Sân 7-1 · Thứ 4, 11/11 · 19:00 – 20:00 · Đã cọc 30% · Trong ca 14–22h",
                "16:20",
                "ORDER",
                true,
                R.drawable.ic_staff_calendar_green,
                R.drawable.bg_circle_green,
                "SH-1108-0160"
        ));

        notificationList.add(new StaffNotification(
                "notif_4",
                "Lịch cố định hôm nay",
                "FC Mai Dịch · Sân 11 · 19:00 – 20:00 · Trong ca 14–22h",
                "15:00",
                "SCHEDULE",
                true,
                R.drawable.ic_schedule_filter,
                R.drawable.bg_chip_inactive,
                null
        ));

        notificationList.add(new StaffNotification(
                "notif_5",
                "Bạn được phân ca chiều hôm nay",
                "14:00 – 22:00 · Cụm sân Thăng Long · Phân bởi Chủ sân",
                "08:00",
                "SHIFT",
                true,
                R.drawable.ic_user_blue,
                R.drawable.bg_squircle_blue_soft,
                null
        ));
    }

    // --- Profile Management ---
    public static void syncFromUser(fpoly.duan1.sporthub_new.model.User user) {
        if (user != null) {
            if (user.getFullName() != null && !user.getFullName().trim().isEmpty()) {
                staffName = user.getFullName().trim();
            }
            if (user.getPhoneNumber() != null && !user.getPhoneNumber().trim().isEmpty()) {
                staffPhone = user.getPhoneNumber().trim();
            }
            if (user.getAssignedFacility() != null && !user.getAssignedFacility().trim().isEmpty()) {
                currentFacility = user.getAssignedFacility().trim();
            }
        }
    }

    public static String getStaffName() {
        return staffName != null && !staffName.trim().isEmpty() ? staffName : "Minh";
    }

    public static void setStaffName(String name) {
        if (name != null && !name.trim().isEmpty()) {
            staffName = name.trim();
        }
    }

    public static String getStaffPhone() {
        return staffPhone != null ? staffPhone : "+84 912 345 678";
    }

    public static void setStaffPhone(String phone) {
        if (phone != null && !phone.trim().isEmpty()) {
            staffPhone = phone.trim();
        }
    }

    public static String getStaffEmail() {
        return staffEmail != null ? staffEmail : "";
    }

    public static void setStaffEmail(String email) {
        staffEmail = email != null ? email.trim() : "";
    }

    public static String getStaffRole() {
        return staffRole;
    }

    public static void setStaffRole(String role) {
        staffRole = role;
    }

    public static String getStaffCode() {
        return staffCode;
    }

    public static void setStaffCode(String code) {
        staffCode = code;
    }

    public static String getStaffAvatarInitial() {
        String name = getStaffName();
        if (name.length() > 0) {
            String[] parts = name.split(" ");
            String lastWord = parts[parts.length - 1];
            if (!lastWord.isEmpty()) {
                return lastWord.substring(0, 1).toUpperCase();
            }
        }
        return "M";
    }

    public static void updateStaffProfile(String name, String phone, String email) {
        if (name != null && !name.trim().isEmpty()) {
            staffName = name.trim();
        }
        if (phone != null && !phone.trim().isEmpty()) {
            staffPhone = phone.trim();
        }
        if (email != null) {
            staffEmail = email.trim();
        }

        // Add synchronization notification
        addNotification(new StaffNotification(
                "notif_profile_" + System.currentTimeMillis(),
                "Hồ sơ nhân viên đã được cập nhật",
                "Thông tin của " + getStaffName() + " (" + getStaffPhone() + ") đã được lưu thành công vào hệ thống.",
                "Vừa xong",
                "SYSTEM",
                false,
                R.drawable.ic_user_blue,
                R.drawable.bg_squircle_blue_soft,
                null
        ));
    }

    // --- Notification Management ---
    public static List<StaffNotification> getNotificationList() {
        return new ArrayList<>(notificationList);
    }

    public static int getUnreadNotificationCount() {
        int count = 0;
        for (StaffNotification notif : notificationList) {
            if (!notif.isRead()) {
                count++;
            }
        }
        return count;
    }

    public static void markAllNotificationsAsRead() {
        for (StaffNotification notif : notificationList) {
            notif.setRead(true);
        }
    }

    public static void markNotificationAsRead(String id) {
        if (id == null) return;
        for (StaffNotification notif : notificationList) {
            if (id.equals(notif.getId())) {
                notif.setRead(true);
                break;
            }
        }
    }

    public static void addNotification(StaffNotification notif) {
        if (notif != null) {
            notificationList.add(0, notif);
        }
    }

    // --- Facility & Booking Operations ---
    public static String getCurrentFacility() {
        return currentFacility;
    }

    public static void setCurrentFacility(String facility) {
        currentFacility = facility;
    }

    public static int getTotalOrders() {
        return totalOrders;
    }

    public static int getActiveOrders() {
        return activeOrders;
    }

    public static int getPendingCheckIns() {
        return pendingCheckIns;
    }

    public static int getCheckInCount() {
        return checkInCount;
    }

    public static int getCollectedOrders() {
        return collectedOrders;
    }

    public static int getManualOrders() {
        return manualOrders;
    }

    public static long getDebtAmount() {
        return baseDebt + incidentalServiceAdded + extraDebt;
    }

    public static int getDebtOrdersCount() {
        return debtOrdersCount;
    }

    public static long getIncidentalServiceAdded() {
        return incidentalServiceAdded;
    }

    public static boolean isCheckedIn() {
        return isCheckedIn;
    }

    public static void checkInOrder() {
        if (!isCheckedIn) {
            isCheckedIn = true;
            if (pendingCheckIns > 0) pendingCheckIns--;
            activeOrders++;
            checkInCount++;
        }
    }

    public static String generateOrderCode() {
        return "SH-1108-0" + (orderCodeCounter++);
    }

    public static void addNewOrder(BookingOrder order) {
        totalOrders++;
        manualOrders++;
        if ("Chờ check-in".equalsIgnoreCase(order.getStatus())) {
            pendingCheckIns++;
        } else if ("Đang đá".equalsIgnoreCase(order.getStatus())) {
            activeOrders++;
        }

        if (order.getRemainingAmount() > 0) {
            extraDebt += order.getRemainingAmount();
            debtOrdersCount++;
        }

        latestCreatedOrder = order;
        bookingList.add(order);

        // Synchronize notification for the newly created order
        String depositInfo = order.getDepositAmount() > 0
                ? "Đã cọc " + String.format(Locale.GERMANY, "%,dđ", order.getDepositAmount())
                : order.getPaymentStatus();
        addNotification(new StaffNotification(
                "notif_order_" + order.getOrderCode(),
                "Đơn tạo thành công · " + order.getOrderCode(),
                order.getCourt() + " · " + order.getCustomerName() + " · " + order.getTimeSlot() + " · " + depositInfo,
                "Vừa xong",
                "ORDER",
                false,
                R.drawable.ic_staff_calendar_green,
                R.drawable.bg_circle_green,
                order.getOrderCode()
        ));
    }

    public static void addNewOrder() {
        totalOrders++;
        manualOrders++;
        pendingCheckIns++;
    }

    public static List<BookingOrder> getBookingList() {
        return new ArrayList<>(bookingList);
    }

    public static BookingOrder getLatestCreatedOrder() {
        return latestCreatedOrder;
    }

    public static BookingOrder getOrderByCode(String code) {
        if (code == null) return null;
        for (BookingOrder order : bookingList) {
            if (code.equalsIgnoreCase(order.getOrderCode())) {
                return order;
            }
        }
        return null;
    }

    public static void addIncidentalService() {
        collectedOrders++;
    }

    public static void setIncidentalServiceAdded(long amount) {
        incidentalServiceAdded = amount;
    }

    public static synchronized void addRecentScan(String code, String name, String details, boolean isValid) {
        initDefaultRecentScans();
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
        String timeNow = sdf.format(new Date());

        for (int i = 0; i < recentScanList.size(); i++) {
            if (recentScanList.get(i).orderCode.equalsIgnoreCase(code)) {
                recentScanList.remove(i);
                break;
            }
        }

        recentScanList.add(0, new RecentScanItem(code, name, details, timeNow, isValid));

        if (recentScanList.size() > 10) {
            recentScanList.remove(recentScanList.size() - 1);
        }
    }

    public static synchronized List<RecentScanItem> getRecentScans() {
        initDefaultRecentScans();
        return new ArrayList<>(recentScanList);
    }

    public static class RecentScanItem {
        public String orderCode;
        public String customerName;
        public String details;
        public String scanTime;
        public boolean isValid;

        public RecentScanItem(String orderCode, String customerName, String details, String scanTime, boolean isValid) {
            this.orderCode = orderCode;
            this.customerName = customerName;
            this.details = details;
            this.scanTime = scanTime;
            this.isValid = isValid;
        }
    }

    private static final List<RecentScanItem> recentScanList = new ArrayList<>();

    private static void initDefaultRecentScans() {
        if (!recentScanList.isEmpty()) return;
        recentScanList.add(new RecentScanItem("SH-1108-0141", "Anh Tuấn", "Sân 1-7 · 17:00 · Check-in thành công", "16:52", true));
        recentScanList.add(new RecentScanItem("SH-1108-0127", "Chị Hoa", "Sân 5-B · 15:00 · Check-in thành công", "14:57", true));
        recentScanList.add(new RecentScanItem("Mã không hợp lệ", "Lỗi mã", "Thuộc Sân bóng Mai Dịch", "17:41", false));
    }

    // --- Shift Handover Synchronization ---
    public static String getShortFacilityName() {
        if (currentFacility == null || currentFacility.trim().isEmpty()) {
            return "Thăng Long";
        }
        String trimmed = currentFacility.trim();
        if (trimmed.startsWith("Cụm sân ")) {
            return trimmed.substring("Cụm sân ".length()).trim();
        }
        return trimmed;
    }

    public static ShiftHandoverState getShiftHandover() {
        return currentHandover;
    }

    public static void saveHandoverDraft(long actualCash, String receiverDisplay, String pendingTask, String note) {
        currentHandover.setCashActual(actualCash);
        currentHandover.setReceiverActualCash(actualCash);
        if (receiverDisplay != null && !receiverDisplay.trim().isEmpty()) {
            currentHandover.setReceiverDisplayName(receiverDisplay);
        }
        if (pendingTask != null && !pendingTask.trim().isEmpty()) {
            currentHandover.setPendingTask(pendingTask);
        }
        if (note != null) {
            currentHandover.setNote(note);
        }
        if (!ShiftHandoverState.STATUS_CONFIRMED.equals(currentHandover.getStatus())) {
            currentHandover.setStatus(ShiftHandoverState.STATUS_DRAFT);
        }
    }

    public static void sendShiftHandover() {
        currentHandover.setStatus(ShiftHandoverState.STATUS_SENT);
        currentHandover.setSenderPhone(getStaffPhone());
        currentHandover.setReceiverActualCash(currentHandover.getCashActual());
        if (currentHandover.getSentTime() == null || currentHandover.getSentTime().isEmpty()) {
            currentHandover.setSentTime("22:08");
        }

        String sender = getStaffName();
        String receiverShort = currentHandover.getReceiverShortName();
        String cashFormatted = ShiftHandoverState.formatMoney(currentHandover.getCashActual());

        addNotification(new StaffNotification(
                "notif_handover_send_" + System.currentTimeMillis(),
                "Đã gửi bàn giao ca cho " + receiverShort,
                sender + " gửi lúc " + currentHandover.getSentTime() + " · Tiền mặt " + cashFormatted + " · Chờ " + receiverShort + " xác nhận",
                currentHandover.getSentTime(),
                "HANDOVER_SEND",
                false,
                R.drawable.ic_staff_calendar_green,
                R.drawable.bg_circle_green,
                null
        ));

        addNotification(new StaffNotification(
                "notif_handover_receive_" + System.currentTimeMillis(),
                "Yêu cầu xác nhận nhận bàn giao",
                receiverShort + " nhận từ " + sender + " · " + cashFormatted + " · " + currentHandover.getPendingTask(),
                "Vừa xong",
                "HANDOVER_RECEIVE",
                false,
                R.drawable.ic_report_blue,
                R.drawable.bg_squircle_blue_soft,
                null
        ));
    }

    public static void remindHandoverReceiver() {
        String sender = getStaffName();
        String receiverShort = currentHandover.getReceiverShortName();
        String now = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
        addNotification(new StaffNotification(
                "notif_handover_remind_" + System.currentTimeMillis(),
                "Đã gửi lời nhắc tới " + receiverShort,
                sender + " nhắc " + receiverShort + " mở yêu cầu xác nhận nhận bàn giao (" + ShiftHandoverState.formatMoney(currentHandover.getCashActual()) + ")",
                now,
                "HANDOVER_RECEIVE",
                false,
                R.drawable.ic_clock_amber,
                R.drawable.bg_circle_orange,
                null
        ));
    }

    public static void confirmReceiveHandover(long receiverCountedCash) {
        currentHandover.setReceiverActualCash(receiverCountedCash);
        currentHandover.setStatus(ShiftHandoverState.STATUS_CONFIRMED);
        String now = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
        currentHandover.setConfirmedTime(now);

        String sender = getStaffName();
        String receiverShort = currentHandover.getReceiverShortName();
        String cashFormatted = ShiftHandoverState.formatMoney(receiverCountedCash);

        addNotification(new StaffNotification(
                "notif_handover_confirmed_" + System.currentTimeMillis(),
                receiverShort + " đã xác nhận nhận bàn giao",
                "Hoàn tất bàn giao ca chiều từ " + sender + " · Tiền mặt " + cashFormatted + " · Đã gửi báo cáo cho Chủ sân.",
                "Vừa xong",
                "HANDOVER_SEND",
                false,
                R.drawable.ic_staff_calendar_green,
                R.drawable.bg_circle_green,
                null
        ));
    }

    public static void reportHandoverDiscrepancy(long receiverCountedCash, String reason) {
        currentHandover.setReceiverActualCash(receiverCountedCash);
        currentHandover.setDiscrepancyReason(reason);
        currentHandover.setStatus(ShiftHandoverState.STATUS_DISCREPANCY);

        String sender = getStaffName();
        String receiverShort = currentHandover.getReceiverShortName();
        long diff = currentHandover.getReceiverDiscrepancy();
        String diffText = ShiftHandoverState.formatSignedMoney(diff);
        String notePart = (reason != null && !reason.trim().isEmpty()) ? " · Lý do: " + reason.trim() : "";

        addNotification(new StaffNotification(
                "notif_handover_discrepancy_" + System.currentTimeMillis(),
                receiverShort + " báo chênh lệch bàn giao (" + diffText + ")",
                "Bàn giao từ " + sender + " có chênh lệch tiền mặt" + notePart,
                "Vừa xong",
                "HANDOVER_SEND",
                false,
                R.drawable.ic_clock_amber,
                R.drawable.bg_circle_orange,
                null
        ));
    }
}
