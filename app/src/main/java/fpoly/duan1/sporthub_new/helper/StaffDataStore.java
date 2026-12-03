package fpoly.duan1.sporthub_new.helper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import fpoly.duan1.sporthub_new.R;
import fpoly.duan1.sporthub_new.model.BookingOrder;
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
    private static String currentFacility = "Cụm sân Thăng Long";

    private static int orderCodeCounter = 171;
    private static final List<BookingOrder> bookingList = new ArrayList<>();
    private static final List<StaffNotification> notificationList = new ArrayList<>();
    private static BookingOrder latestCreatedOrder = null;

    static {
        initDefaultBookings();
        initDefaultNotifications();
    }

    private static void initDefaultBookings() {
        if (!bookingList.isEmpty()) return;

        bookingList.add(new BookingOrder(
                "SH-1108-0127", "Chị Hoa", "0912 111 222", "Sân 5-B",
                "15:00 – 16:00", "15:00", "16:00", "08/11/2026",
                250000, 0, 0,
                "Hoàn thành", "Đã thanh toán", "Chuyển khoản",
                "Trực tuyến", "", "Cụm sân Thăng Long", false
        ));

        bookingList.add(new BookingOrder(
                "SH-1108-0141", "Anh Tuấn", "0903 456 789", "Sân 7-1",
                "17:00 – 18:00", "17:00", "18:00", "08/11/2026",
                400000, 0, 400000,
                "Đang đá", "Chưa thanh toán", "Trả sau tiền mặt",
                "Trực tuyến", "", "Cụm sân Thăng Long", false
        ));

        bookingList.add(new BookingOrder(
                "SH-1108-0152", "Minh", "0912 345 678", "Sân 5-A",
                "18:00 – 20:00", "18:00", "20:00", "08/11/2026",
                850000, 255000, 595000,
                "Chờ check-in", "Đã cọc 255.000đ · Còn thu 595.000đ", "Tiền mặt",
                "Trực tuyến", "Thuê thêm 4 nước suối, 1 bóng", "Cụm sân Thăng Long", false
        ));

        bookingList.add(new BookingOrder(
                "SH-1108-0160", "FC Mai Dịch", "0988 888 999", "Sân 11",
                "19:00 – 20:00", "19:00", "20:00", "08/11/2026",
                600000, 600000, 0,
                "Sắp tới", "Đã thanh toán", "Chuyển khoản",
                "Lịch cố định", "Lịch cố định hằng tuần", "Cụm sân Thăng Long", false
        ));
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
}
