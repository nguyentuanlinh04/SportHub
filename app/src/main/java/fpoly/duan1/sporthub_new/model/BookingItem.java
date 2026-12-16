package fpoly.duan1.sporthub_new.model;

import java.io.Serializable;

public class BookingItem implements Serializable {
    private String id;
    private String complexId;
    private String pitchName;
    private String subPitchName;
    private String customerPhone;
    private String subTitle;
    private String statusText;
    private String dateText;
    private String timeText;
    private String dateStr;
    private String timeSlotStr;
    private String depositText;
    private String remainingFee;
    private String totalPrice;
    private boolean isReviewed;
    private String cancelReason;
    private String refundStatusText;
    private boolean isRefunded;
    private int statusCode; // 0: Sắp tới, 1: Đã hoàn thành, 2: Đã hủy
    private long timestamp;
    private String customerName;
    private String source;
    private boolean isFixed;
    private String addonsText;
    private long addonsTotal;

    public BookingItem() {
    }

    public BookingItem(String id, String pitchName, String subTitle, String statusText,
                       String dateText, String timeText, String depositText, String remainingFee, int statusCode) {
        this(id, pitchName, subTitle, statusText, dateText, timeText, depositText, remainingFee, remainingFee, false, "", "", false, statusCode);
    }

    public BookingItem(String id, String pitchName, String subTitle, String statusText,
                       String dateText, String timeText, String depositText, String remainingFee,
                       String totalPrice, boolean isReviewed, int statusCode) {
        this(id, pitchName, subTitle, statusText, dateText, timeText, depositText, remainingFee, totalPrice, isReviewed, "", "", false, statusCode);
    }

    public BookingItem(String id, String pitchName, String subTitle, String statusText,
                       String dateText, String timeText, String cancelReason, String refundStatusText,
                       boolean isRefunded, int statusCode) {
        this(id, pitchName, subTitle, statusText, dateText, timeText, "", "", "", false, cancelReason, refundStatusText, isRefunded, statusCode);
    }

    public BookingItem(String id, String pitchName, String subTitle, String statusText,
                       String dateText, String timeText, String depositText, String remainingFee,
                       String totalPrice, boolean isReviewed, String cancelReason, String refundStatusText,
                       boolean isRefunded, int statusCode) {
        this.id = id;
        this.pitchName = pitchName;
        this.subTitle = subTitle;
        this.statusText = statusText;
        this.dateText = dateText;
        this.timeText = timeText;
        this.depositText = depositText;
        this.remainingFee = remainingFee;
        this.totalPrice = totalPrice;
        this.isReviewed = isReviewed;
        this.cancelReason = cancelReason;
        this.refundStatusText = refundStatusText;
        this.isRefunded = isRefunded;
        this.statusCode = statusCode;
        this.timestamp = System.currentTimeMillis();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getComplexId() {
        return complexId;
    }

    public void setComplexId(String complexId) {
        this.complexId = complexId;
    }

    public String getPitchName() {
        return pitchName;
    }

    public void setPitchName(String pitchName) {
        this.pitchName = pitchName;
    }

    public String getSubPitchName() {
        return subPitchName;
    }

    public void setSubPitchName(String subPitchName) {
        this.subPitchName = subPitchName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public String getSubTitle() {
        return subTitle;
    }

    public void setSubTitle(String subTitle) {
        this.subTitle = subTitle;
    }

    public String getStatusText() {
        return statusText;
    }

    public void setStatusText(String statusText) {
        this.statusText = statusText;
    }

    public String getDateText() {
        return dateText;
    }

    public void setDateText(String dateText) {
        this.dateText = dateText;
    }

    public String getTimeText() {
        return timeText;
    }

    public void setTimeText(String timeText) {
        this.timeText = timeText;
    }

    public String getDateStr() {
        return dateStr;
    }

    public void setDateStr(String dateStr) {
        this.dateStr = dateStr;
    }

    public String getTimeSlotStr() {
        return timeSlotStr;
    }

    public void setTimeSlotStr(String timeSlotStr) {
        this.timeSlotStr = timeSlotStr;
    }

    public String getDepositText() {
        return depositText;
    }

    public void setDepositText(String depositText) {
        this.depositText = depositText;
    }

    public String getRemainingFee() {
        return remainingFee;
    }

    public void setRemainingFee(String remainingFee) {
        this.remainingFee = remainingFee;
    }

    public String getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(String totalPrice) {
        this.totalPrice = totalPrice;
    }

    public boolean isReviewed() {
        return isReviewed;
    }

    public void setReviewed(boolean reviewed) {
        isReviewed = reviewed;
    }

    public String getCancelReason() {
        return cancelReason;
    }

    public void setCancelReason(String cancelReason) {
        this.cancelReason = cancelReason;
    }

    public String getRefundStatusText() {
        return refundStatusText;
    }

    public void setRefundStatusText(String refundStatusText) {
        this.refundStatusText = refundStatusText;
    }

    public boolean isRefunded() {
        return isRefunded;
    }

    public void setRefunded(boolean refunded) {
        isRefunded = refunded;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public boolean isFixed() {
        return isFixed;
    }

    public void setFixed(boolean fixed) {
        isFixed = fixed;
    }

    public String getAddonsText() {
        return addonsText;
    }

    public void setAddonsText(String addonsText) {
        this.addonsText = addonsText;
    }

    public long getAddonsTotal() {
        return addonsTotal;
    }

    public void setAddonsTotal(long addonsTotal) {
        this.addonsTotal = addonsTotal;
    }
}
