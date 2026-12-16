package fpoly.duan1.sporthub_new.model;

import java.io.Serializable;

public class BookingOrder implements Serializable {
    private String orderCode;
    private String customerName;
    private String customerPhone;
    private String court;
    private String timeSlot;
    private String startTime;
    private String endTime;
    private String date;
    private long price;
    private long deposit;
    private long remainingAmount;
    private String status; // "Hoàn thành", "Đang đá", "Chờ check-in", "Sắp tới"
    private String paymentStatus; // "Đã thanh toán", "Chưa thanh toán", "Đã cọc 255.000đ · Còn thu 595.000đ"
    private String paymentMethod; // "Chuyển khoản", "Trả sau tiền mặt", "Tiền mặt"
    private String source; // "Tạo thủ công · Khách vãng lai", "Trực tuyến", "Lịch cố định"
    private String note;
    private String facility;
    private boolean isManual;

    public BookingOrder() {
    }

    public BookingOrder(String orderCode, String customerName, String customerPhone, String court,
                        String timeSlot, String startTime, String endTime, String date,
                        long price, long deposit, long remainingAmount,
                        String status, String paymentStatus, String paymentMethod,
                        String source, String note, String facility, boolean isManual) {
        this.orderCode = orderCode;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.court = court;
        this.timeSlot = timeSlot;
        this.startTime = startTime;
        this.endTime = endTime;
        this.date = date;
        this.price = price;
        this.deposit = deposit;
        this.remainingAmount = remainingAmount;
        this.status = status;
        this.paymentStatus = paymentStatus;
        this.paymentMethod = paymentMethod;
        this.source = source;
        this.note = note;
        this.facility = facility;
        this.isManual = isManual;
    }

    public String getOrderCode() {
        return orderCode;
    }

    public void setOrderCode(String orderCode) {
        this.orderCode = orderCode;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public String getCourt() {
        return court;
    }

    public void setCourt(String court) {
        this.court = court;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public long getPrice() {
        return price;
    }

    public void setPrice(long price) {
        this.price = price;
    }

    public long getDeposit() {
        return deposit;
    }

    public long getDepositAmount() {
        return deposit;
    }

    public void setDeposit(long deposit) {
        this.deposit = deposit;
    }

    public long getRemainingAmount() {
        return remainingAmount;
    }

    public void setRemainingAmount(long remainingAmount) {
        this.remainingAmount = remainingAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getFacility() {
        return facility;
    }

    public void setFacility(String facility) {
        this.facility = facility;
    }

    public boolean isManual() {
        return isManual;
    }

    public void setManual(boolean manual) {
        isManual = manual;
    }
}
