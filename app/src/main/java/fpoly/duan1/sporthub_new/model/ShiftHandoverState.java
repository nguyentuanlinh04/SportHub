package fpoly.duan1.sporthub_new.model;

import java.util.Locale;

public class ShiftHandoverState {
    public static final String STATUS_DRAFT = "DRAFT";
    public static final String STATUS_SENT = "SENT";
    public static final String STATUS_CONFIRMED = "CONFIRMED";
    public static final String STATUS_DISCREPANCY = "DISCREPANCY";

    private String status = STATUS_DRAFT;
    private String shiftName = "Ca chiều";
    private String shiftTime = "14:00 – 22:00";
    private String shiftDate = "08/11/2026";
    private String deadlineTime = "22:15";

    private long totalRevenue = 1575000;
    private long cashExpected = 1325000;
    private long transferAmount = 250000;
    private long cashActual = 1325000;

    private String receiverDisplayName = "Lan (minh họa)";
    private String pendingTask = "1 bóng cho thuê";
    private String note = "Nhờ Lan kiểm tra thu hồi 1 bóng cho thuê còn tại sân. Tiền mặt khớp sổ, không có khoản nợ tiền mới.";

    private String draftTime = "22:05";
    private String sentTime = "22:08";
    private String confirmedTime = "";

    private long receiverActualCash = 1325000;
    private String discrepancyReason = "";

    private String senderPhone = "";
    private String receiverPhone = "";

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getShiftName() {
        return shiftName;
    }

    public void setShiftName(String shiftName) {
        this.shiftName = shiftName;
    }

    public String getShiftTime() {
        return shiftTime;
    }

    public void setShiftTime(String shiftTime) {
        this.shiftTime = shiftTime;
    }

    public String getShiftDate() {
        return shiftDate;
    }

    public void setShiftDate(String shiftDate) {
        this.shiftDate = shiftDate;
    }

    public String getDeadlineTime() {
        return deadlineTime;
    }

    public void setDeadlineTime(String deadlineTime) {
        this.deadlineTime = deadlineTime;
    }

    public long getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(long totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public long getCashExpected() {
        return cashExpected;
    }

    public void setCashExpected(long cashExpected) {
        this.cashExpected = cashExpected;
    }

    public long getTransferAmount() {
        return transferAmount;
    }

    public void setTransferAmount(long transferAmount) {
        this.transferAmount = transferAmount;
    }

    public long getCashActual() {
        return cashActual;
    }

    public void setCashActual(long cashActual) {
        this.cashActual = cashActual;
    }

    public long getDiscrepancy() {
        return cashActual - cashExpected;
    }

    public String getReceiverDisplayName() {
        return receiverDisplayName;
    }

    public void setReceiverDisplayName(String receiverDisplayName) {
        if (receiverDisplayName != null && !receiverDisplayName.trim().isEmpty()) {
            this.receiverDisplayName = receiverDisplayName.trim();
        }
    }

    public String getReceiverShortName() {
        if (receiverDisplayName == null || receiverDisplayName.trim().isEmpty()) {
            return "Lan";
        }
        int idx = receiverDisplayName.indexOf('(');
        if (idx > 0) {
            return receiverDisplayName.substring(0, idx).trim();
        }
        return receiverDisplayName.trim();
    }

    public String getPendingTask() {
        return pendingTask;
    }

    public void setPendingTask(String pendingTask) {
        if (pendingTask != null) {
            this.pendingTask = pendingTask.trim();
        }
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        if (note != null) {
            this.note = note.trim();
        }
    }

    public String getDraftTime() {
        return draftTime;
    }

    public void setDraftTime(String draftTime) {
        this.draftTime = draftTime;
    }

    public String getSentTime() {
        return sentTime;
    }

    public void setSentTime(String sentTime) {
        this.sentTime = sentTime;
    }

    public String getConfirmedTime() {
        return confirmedTime;
    }

    public void setConfirmedTime(String confirmedTime) {
        this.confirmedTime = confirmedTime;
    }

    public long getReceiverActualCash() {
        return receiverActualCash;
    }

    public void setReceiverActualCash(long receiverActualCash) {
        this.receiverActualCash = receiverActualCash;
    }

    public long getReceiverDiscrepancy() {
        return receiverActualCash - cashActual;
    }

    public String getDiscrepancyReason() {
        return discrepancyReason;
    }

    public void setDiscrepancyReason(String discrepancyReason) {
        this.discrepancyReason = discrepancyReason != null ? discrepancyReason.trim() : "";
    }

    public String getSenderPhone() {
        return senderPhone;
    }

    public void setSenderPhone(String senderPhone) {
        this.senderPhone = senderPhone;
    }

    public String getReceiverPhone() {
        return receiverPhone;
    }

    public void setReceiverPhone(String receiverPhone) {
        this.receiverPhone = receiverPhone;
    }

    public static String formatMoney(long amount) {
        return String.format(Locale.GERMANY, "%,dđ", amount);
    }

    public static String formatSignedMoney(long diff) {
        if (diff == 0) return "0đ";
        String prefix = diff > 0 ? "+" : "-";
        return prefix + String.format(Locale.GERMANY, "%,dđ", Math.abs(diff));
    }
}
