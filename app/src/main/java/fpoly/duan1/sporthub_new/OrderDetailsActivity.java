package fpoly.duan1.sporthub_new;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

import fpoly.duan1.sporthub_new.helper.StaffDataStore;
import fpoly.duan1.sporthub_new.model.BookingOrder;

public class OrderDetailsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_order_details);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainOrderDetails), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        String rawOrderCode = getIntent().getStringExtra("EXTRA_ORDER_CODE");
        String orderCode = fpoly.duan1.sporthub_new.helper.FirebaseBookingHelper.cleanQrCode(rawOrderCode);
        if (orderCode.isEmpty()) {
            orderCode = "SH-1108-0152";
        }

        final String finalOrderCode = orderCode;

        TextView tvOrderDetailsCode = findViewById(R.id.tvOrderDetailsCode);
        TextView tvOrderDetailsSubtitle = findViewById(R.id.tvOrderDetailsSubtitle);
        if (tvOrderDetailsCode != null) {
            tvOrderDetailsCode.setText(finalOrderCode);
        }
        if (tvOrderDetailsSubtitle != null) {
            tvOrderDetailsSubtitle.setText("Đang tra cứu thông tin mã " + finalOrderCode + "...");
        }

        BookingOrder order = StaffDataStore.getOrderByCode(finalOrderCode);

        if (order != null) {
            bindOrderDetails(order);
        } else {
            fpoly.duan1.sporthub_new.helper.FirebaseBookingHelper.getBookingById(finalOrderCode, bookings -> {
                if (isFinishing() || isDestroyed()) return;
                if (bookings != null && !bookings.isEmpty()) {
                    fpoly.duan1.sporthub_new.model.BookingItem bk = bookings.get(0);
                    String custName = bk.getCustomerName() != null && !bk.getCustomerName().isEmpty()
                            ? bk.getCustomerName()
                            : (bk.getSubTitle() != null && !bk.getSubTitle().isEmpty() ? bk.getSubTitle() : "Khách hàng");
                    String court = bk.getSubPitchName() != null && !bk.getSubPitchName().isEmpty() ? bk.getSubPitchName() : "Sân con";
                    String timeSlot = bk.getTimeSlotStr() != null && !bk.getTimeSlotStr().isEmpty() ? bk.getTimeSlotStr() : (bk.getTimeText() != null ? bk.getTimeText() : "18:00 – 20:00");
                    String date = bk.getDateStr() != null && !bk.getDateStr().isEmpty() ? bk.getDateStr() : (bk.getDateText() != null ? bk.getDateText() : "Hôm nay");

                    long pitchPrice = 850000;
                    try {
                        if (bk.getTotalPrice() != null && !bk.getTotalPrice().isEmpty()) {
                            pitchPrice = Long.parseLong(bk.getTotalPrice().replaceAll("[^0-9]", ""));
                        }
                    } catch (Exception ignored) {}

                    long addonsTotal = bk.getAddonsTotal();
                    String addonsText = bk.getAddonsText() != null ? bk.getAddonsText() : "";

                    long deposit = 0;
                    try {
                        if (bk.getDepositText() != null && !bk.getDepositText().isEmpty()) {
                            deposit = Long.parseLong(bk.getDepositText().replaceAll("[^0-9]", ""));
                        }
                    } catch (Exception ignored) {}

                    long remaining = 0;
                    try {
                        if (bk.getRemainingFee() != null && !bk.getRemainingFee().isEmpty()) {
                            remaining = Long.parseLong(bk.getRemainingFee().replaceAll("[^0-9]", ""));
                        } else {
                            remaining = pitchPrice + addonsTotal - deposit;
                        }
                    } catch (Exception ignored) {
                        remaining = pitchPrice + addonsTotal - deposit;
                    }
                    if (remaining < 0) remaining = 0;
                    if (bk.getStatusCode() == 1) remaining = 0;

                    String statusText = bk.getStatusText() != null && !bk.getStatusText().isEmpty() ? bk.getStatusText() : "Chờ check-in";
                    if (bk.getStatusCode() == 1) statusText = "Hoàn thành";

                    String paymentStatusText = "Đã cọc " + String.format(Locale.GERMANY, "%,dđ", deposit);
                    if (remaining == 0 || bk.getStatusCode() == 1) {
                        paymentStatusText = "Đã thanh toán";
                    } else if (deposit == 0) {
                        paymentStatusText = "Trả sau tiền mặt";
                    }

                    BookingOrder remoteOrder = new BookingOrder(
                            finalOrderCode, custName, bk.getCustomerPhone() != null ? bk.getCustomerPhone() : "0987 654 321",
                            court, timeSlot, "18:00", "20:00", date, pitchPrice, deposit, remaining,
                            statusText, paymentStatusText, "Chuyển khoản", "Trực tuyến", addonsText, StaffDataStore.getCurrentFacility(), false
                    );
                    bindOrderDetails(remoteOrder);
                } else {
                    BookingOrder fallbackOrder = new BookingOrder(
                            finalOrderCode,
                            "Khách hàng " + finalOrderCode,
                            "0912 345 678",
                            "Sân 5-A",
                            "18:00 – 20:00",
                            "18:00",
                            "20:00",
                            "Hôm nay",
                            250000,
                            0,
                            250000,
                            "Chờ check-in",
                            "Chưa thanh toán",
                            "Trả sau tiền mặt",
                            "Quét mã QR",
                            "",
                            StaffDataStore.getCurrentFacility(),
                            false
                    );
                    bindOrderDetails(fallbackOrder);
                }
            });
        }

        TextView btnAddServiceInvoice = findViewById(R.id.btnAddServiceInvoice);
        if (btnAddServiceInvoice != null) {
            btnAddServiceInvoice.setOnClickListener(v -> {
                Intent intent = new Intent(OrderDetailsActivity.this, IncidentalServicesActivity.class);
                intent.putExtra("EXTRA_ORDER_CODE", finalOrderCode);
                startActivity(intent);
            });
        }

        LinearLayout btnMethodCash = findViewById(R.id.btnMethodCash);
        LinearLayout btnMethodTransfer = findViewById(R.id.btnMethodTransfer);

        if (btnMethodCash != null && btnMethodTransfer != null) {
            btnMethodCash.setOnClickListener(v -> {
                btnMethodCash.setBackgroundResource(R.drawable.bg_btn_cash_active);
                btnMethodTransfer.setBackgroundResource(R.drawable.bg_btn_transfer_inactive);
            });

            btnMethodTransfer.setOnClickListener(v -> {
                btnMethodTransfer.setBackgroundResource(R.drawable.bg_btn_cash_active);
                btnMethodCash.setBackgroundResource(R.drawable.bg_btn_transfer_inactive);
            });
        }

        Button btnConfirmCollected = findViewById(R.id.btnConfirmCollected);
        if (btnConfirmCollected != null) {
            btnConfirmCollected.setOnClickListener(v -> {
                String amountStr = (currentOrder != null) ? String.format(Locale.GERMANY, "%,dđ", currentOrder.getRemainingAmount()) : "0đ";
                if (currentOrder != null) {
                    currentOrder.setRemainingAmount(0);
                    currentOrder.setStatus("Hoàn thành");
                    currentOrder.setPaymentStatus("Đã thanh toán");
                    bindOrderDetails(currentOrder);
                }
                fpoly.duan1.sporthub_new.helper.FirebaseBookingHelper.updateBookingStatus(finalOrderCode, "Hoàn thành", 1, "0đ", null);
                Toast.makeText(this, "Đã xác nhận thu thành công " + amountStr + " tại sân!", Toast.LENGTH_LONG).show();
                finish();
            });
        }
    }

    private BookingOrder currentOrder;

    private void bindOrderDetails(BookingOrder order) {
        if (order == null) return;
        this.currentOrder = order;
        TextView tvOrderDetailsCode = findViewById(R.id.tvOrderDetailsCode);
        TextView tvOrderDetailsSubtitle = findViewById(R.id.tvOrderDetailsSubtitle);
        TextView tvBadgeStatus = findViewById(R.id.tvOrderBadgeStatus);

        View boxStatusPlaying = findViewById(R.id.box_status_playing);
        View boxStatusWaiting = findViewById(R.id.box_status_waiting);
        View boxStatusCompleted = findViewById(R.id.box_status_completed);

        View boxPayDeposit = findViewById(R.id.box_pay_deposit);
        View boxPayRemaining = findViewById(R.id.box_pay_remaining);
        View boxPayCompleted = findViewById(R.id.box_pay_completed);

        TextView tvPayDepositDetail = findViewById(R.id.tvPayDepositDetail);
        TextView tvPayRemainingDetail = findViewById(R.id.tvPayRemainingDetail);

        TextView tvInvoicePitchPrice = findViewById(R.id.tvInvoicePitchPrice);
        TextView tvInvoiceTotalPrice = findViewById(R.id.tvInvoiceTotalPrice);
        TextView tvInvoiceDepositPrice = findViewById(R.id.tvInvoiceDepositPrice);
        TextView tvInvoiceRemainingPrice = findViewById(R.id.tvInvoiceRemainingPrice);
        TextView tvRemainingBottom = findViewById(R.id.tvRemainingCollectedBottom);

        if (tvOrderDetailsCode != null) {
            tvOrderDetailsCode.setText(order.getOrderCode());
        }
        if (tvOrderDetailsSubtitle != null) {
            tvOrderDetailsSubtitle.setText(order.getCustomerName() + " · " + order.getCourt() + " · " + order.getTimeSlot() + " · " + order.getDate());
        }

        String status = order.getStatus() != null ? order.getStatus() : "Chờ check-in";
        if (tvBadgeStatus != null) {
            tvBadgeStatus.setText(status);
        }

        // Highlight Trạng thái trận
        if (boxStatusPlaying != null && boxStatusWaiting != null && boxStatusCompleted != null) {
            boxStatusPlaying.setBackgroundResource(R.drawable.bg_chip_inactive);
            boxStatusWaiting.setBackgroundResource(R.drawable.bg_chip_inactive);
            boxStatusCompleted.setBackgroundResource(R.drawable.bg_chip_inactive);

            if ("Đang đá".equalsIgnoreCase(status)) {
                boxStatusPlaying.setBackgroundResource(R.drawable.bg_badge_lime_pill);
            } else if ("Hoàn thành".equalsIgnoreCase(status) || "Đã thu".equalsIgnoreCase(status)) {
                boxStatusCompleted.setBackgroundResource(R.drawable.bg_badge_employee);
            } else {
                boxStatusWaiting.setBackgroundResource(R.drawable.bg_badge_waiting);
            }
        }

        long deposit = order.getDeposit();
        long remaining = order.getRemainingAmount();
        long pitchPrice = order.getPrice();
        long grandTotal = pitchPrice;

        if (deposit > 0 && remaining > 0) {
            grandTotal = deposit + remaining;
        } else if (deposit > 0 && remaining == 0) {
            grandTotal = pitchPrice > deposit ? pitchPrice : deposit;
        }

        String depositStr = String.format(Locale.GERMANY, "%,dđ", deposit);
        String remainingStr = String.format(Locale.GERMANY, "%,dđ", remaining);
        String pitchPriceStr = String.format(Locale.GERMANY, "%,dđ", pitchPrice);
        String grandTotalStr = String.format(Locale.GERMANY, "%,dđ", grandTotal);

        if (tvPayDepositDetail != null) {
            tvPayDepositDetail.setText("Đã nhận\n" + depositStr);
        }
        if (tvPayRemainingDetail != null) {
            tvPayRemainingDetail.setText("Cần thu thêm\n" + remainingStr);
        }

        // Highlight Trạng thái thu tiền
        if (boxPayDeposit != null && boxPayRemaining != null && boxPayCompleted != null) {
            boxPayDeposit.setBackgroundResource(R.drawable.bg_chip_inactive);
            boxPayRemaining.setBackgroundResource(R.drawable.bg_chip_inactive);
            boxPayCompleted.setBackgroundResource(R.drawable.bg_chip_inactive);

            if (remaining == 0 || "Hoàn thành".equalsIgnoreCase(status) || "Đã thu".equalsIgnoreCase(status)) {
                boxPayCompleted.setBackgroundResource(R.drawable.bg_badge_employee);
            } else {
                if (deposit > 0) {
                    boxPayDeposit.setBackgroundResource(R.drawable.bg_badge_lime_pill);
                }
                boxPayRemaining.setBackgroundResource(R.drawable.bg_badge_waiting);
            }
        }

        View layoutAddonsInvoiceRow = findViewById(R.id.layoutAddonsInvoiceRow);
        TextView tvInvoiceAddonsText = findViewById(R.id.tvInvoiceAddonsText);
        TextView tvInvoiceAddonsPrice = findViewById(R.id.tvInvoiceAddonsPrice);

        if (order.getNote() != null && !order.getNote().isEmpty()) {
            if (layoutAddonsInvoiceRow != null) layoutAddonsInvoiceRow.setVisibility(View.VISIBLE);
            if (tvInvoiceAddonsText != null) tvInvoiceAddonsText.setText("Dịch vụ: " + order.getNote());
        } else {
            if (layoutAddonsInvoiceRow != null) layoutAddonsInvoiceRow.setVisibility(View.GONE);
        }

        if (tvInvoicePitchPrice != null) tvInvoicePitchPrice.setText(pitchPriceStr);
        if (tvInvoiceTotalPrice != null) tvInvoiceTotalPrice.setText(grandTotalStr);
        if (tvInvoiceDepositPrice != null) tvInvoiceDepositPrice.setText("–" + depositStr);
        if (tvInvoiceRemainingPrice != null) tvInvoiceRemainingPrice.setText(remainingStr);
        if (tvRemainingBottom != null) tvRemainingBottom.setText(remainingStr);
    }
}
