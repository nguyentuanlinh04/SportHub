package fpoly.duan1.sporthub_new;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.DecimalFormat;

public class PaymentConfirmationActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private TextView tvPitchSubPitch, tvDateTime, tvTotalPrice;
    private TextView tvPitchFee, tvAddonsTitle, tvAddonsFee;
    private View layoutAddonsRow;

    private RelativeLayout llOptionDeposit, llOptionFull, llOptionCash;
    private ImageView ivRadioDeposit, ivRadioFull, ivRadioCash;
    private TextView tvDepositAmount, tvRemainingDepositNote, tvFullAmount, tvCashAmount;
    private TextView btnPayNow;

    private int selectedPaymentOption = 0; // 0: Đặt cọc 30%, 1: Thanh toán toàn phần, 2: Trả sau tiền mặt

    private String orderCode = fpoly.duan1.sporthub_new.utils.BookingCodeGenerator.generateUniqueBookingCode();
    private String pitchName = "Thắng Long";
    private String subPitch = "Sân 5-A";
    private String dateText = "Thứ 2, 09/11/2026";
    private String timeText = "18:00 – 20:00";
    private String addonsText = "Áo bib × 1, nước × 1";
    private String complexId = "thang_long";

    private long pitchTotal = 700000;
    private long addonsTotal = 150000;
    private long totalPrice = 850000;
    private long depositAmount = 255000;
    private long remainingAmount = 595000;

    private final DecimalFormat currencyFormatter = new DecimalFormat("#,###");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_payment_confirmation);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainPaymentConfirmation), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        extractIntentData();
        setupPaymentOptions();
        setupListeners();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        tvPitchSubPitch = findViewById(R.id.tvPitchSubPitch);
        tvDateTime = findViewById(R.id.tvDateTime);
        tvTotalPrice = findViewById(R.id.tvTotalPrice);

        tvPitchFee = findViewById(R.id.tvPitchFee);
        tvAddonsTitle = findViewById(R.id.tvAddonsTitle);
        tvAddonsFee = findViewById(R.id.tvAddonsFee);
        layoutAddonsRow = findViewById(R.id.layoutAddonsRow);

        llOptionDeposit = findViewById(R.id.llOptionDeposit);
        llOptionFull = findViewById(R.id.llOptionFull);
        llOptionCash = findViewById(R.id.llOptionCash);

        ivRadioDeposit = findViewById(R.id.ivRadioDeposit);
        ivRadioFull = findViewById(R.id.ivRadioFull);
        ivRadioCash = findViewById(R.id.ivRadioCash);

        tvDepositAmount = findViewById(R.id.tvDepositAmount);
        tvRemainingDepositNote = findViewById(R.id.tvRemainingDepositNote);
        tvFullAmount = findViewById(R.id.tvFullAmount);
        tvCashAmount = findViewById(R.id.tvCashAmount);

        btnPayNow = findViewById(R.id.btnPayNow);
    }

    private void extractIntentData() {
        Intent intent = getIntent();
        if (intent != null) {
            String oCode = intent.getStringExtra("order_code");
            if (oCode != null && !oCode.isEmpty()) orderCode = oCode;

            String pName = intent.getStringExtra("pitch_name");
            if (pName != null && !pName.isEmpty()) pitchName = pName;

            String sPitch = intent.getStringExtra("sub_pitch");
            if (sPitch != null && !sPitch.isEmpty()) subPitch = sPitch;

            String dText = intent.getStringExtra("date_text");
            if (dText != null && !dText.isEmpty()) dateText = dText;

            String tText = intent.getStringExtra("time_text");
            if (tText != null && !tText.isEmpty()) timeText = tText;

            String aText = intent.getStringExtra("addons_text");
            if (aText != null && !aText.isEmpty()) addonsText = aText;

            String cId = intent.getStringExtra("complex_id");
            if (cId != null && !cId.isEmpty()) complexId = cId;

            long pTotal = intent.getLongExtra("pitch_total", -1);
            if (pTotal > 0) pitchTotal = pTotal;

            long aTotal = intent.getLongExtra("addons_total", -1);
            if (aTotal >= 0) addonsTotal = aTotal;

            long tPrice = intent.getLongExtra("total_price", -1);
            if (tPrice > 0) {
                totalPrice = tPrice;
            } else {
                totalPrice = pitchTotal + addonsTotal;
            }

            long dAmount = intent.getLongExtra("deposit_amount", -1);
            if (dAmount > 0) depositAmount = dAmount;
            else depositAmount = Math.round(totalPrice * 0.3);

            long rAmount = intent.getLongExtra("remaining_amount", -1);
            if (rAmount >= 0) remainingAmount = rAmount;
            else remainingAmount = totalPrice - depositAmount;
        }

        // Cập nhật thông tin tiêu đề sân & thời gian
        tvPitchSubPitch.setText("Cụm sân " + pitchName + " · " + subPitch);
        tvDateTime.setText(dateText + " · " + timeText);

        // Cập nhật bảng chi tiết hóa đơn
        tvPitchFee.setText(formatMoney(pitchTotal) + "đ");

        if (addonsTotal > 0) {
            if (layoutAddonsRow != null) layoutAddonsRow.setVisibility(View.VISIBLE);
            if (tvAddonsTitle != null) tvAddonsTitle.setText("Dịch vụ đi kèm (" + addonsText + ")");
            if (tvAddonsFee != null) tvAddonsFee.setText(formatMoney(addonsTotal) + "đ");
        } else {
            if (layoutAddonsRow != null) layoutAddonsRow.setVisibility(View.GONE);
        }

        // Tổng cộng thực tế
        tvTotalPrice.setText(formatMoney(totalPrice) + "đ");

        // Cập nhật thông số giá hiển thị trên các Thẻ Lựa Chọn Thanh Toán
        if (tvDepositAmount != null) tvDepositAmount.setText(formatMoney(depositAmount) + "đ");
        if (tvRemainingDepositNote != null) tvRemainingDepositNote.setText("Còn lại " + formatMoney(remainingAmount) + "đ trả tại sân");
        if (tvFullAmount != null) tvFullAmount.setText(formatMoney(totalPrice) + "đ");
        if (tvCashAmount != null) tvCashAmount.setText("0đ");

        selectPaymentOption(0);
    }

    private String formatMoney(long amount) {
        return currencyFormatter.format(amount).replace(",", ".");
    }

    private void setupPaymentOptions() {
        llOptionDeposit.setOnClickListener(v -> selectPaymentOption(0));
        llOptionFull.setOnClickListener(v -> selectPaymentOption(1));
        llOptionCash.setOnClickListener(v -> selectPaymentOption(2));
    }

    private void selectPaymentOption(int index) {
        selectedPaymentOption = index;

        updateOptionUI(llOptionDeposit, ivRadioDeposit, index == 0);
        updateOptionUI(llOptionFull, ivRadioFull, index == 1);
        updateOptionUI(llOptionCash, ivRadioCash, index == 2);

        switch (index) {
            case 0:
                btnPayNow.setText("Thanh toán cọc " + formatMoney(depositAmount) + "đ");
                break;
            case 1:
                btnPayNow.setText("Thanh toán " + formatMoney(totalPrice) + "đ");
                break;
            case 2:
                btnPayNow.setText("Xác nhận đặt sân (0đ)");
                break;
        }
    }

    private void updateOptionUI(RelativeLayout container, ImageView radioIcon, boolean isSelected) {
        container.setBackgroundResource(isSelected ? R.drawable.bg_checkbox_checked : R.drawable.bg_checkbox_unchecked);
        radioIcon.setImageResource(isSelected ? R.drawable.ic_radio_checked : R.drawable.ic_radio_unchecked);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnPayNow.setOnClickListener(v -> {
            if (selectedPaymentOption == 0) {
                Intent intent = new Intent(PaymentConfirmationActivity.this, PaymentDepositActivity.class);
                intent.putExtra("IS_FULL_PAYMENT", false);
                passCommonBookingData(intent);
                startActivity(intent);
            } else if (selectedPaymentOption == 1) {
                Intent intent = new Intent(PaymentConfirmationActivity.this, PaymentDepositActivity.class);
                intent.putExtra("IS_FULL_PAYMENT", true);
                passCommonBookingData(intent);
                startActivity(intent);
            } else {
                Intent intent = new Intent(PaymentConfirmationActivity.this, CashPaymentActivity.class);
                passCommonBookingData(intent);
                startActivity(intent);
            }
        });
    }

    private void passCommonBookingData(Intent intent) {
        intent.putExtra("order_code", orderCode);
        intent.putExtra("pitch_name", pitchName);
        intent.putExtra("sub_pitch", subPitch);
        intent.putExtra("date_text", dateText);
        intent.putExtra("time_text", timeText);
        intent.putExtra("addons_text", addonsText);
        intent.putExtra("complex_id", complexId);
        intent.putExtra("pitch_total", pitchTotal);
        intent.putExtra("addons_total", addonsTotal);
        intent.putExtra("total_price", totalPrice);
        intent.putExtra("deposit_amount", depositAmount);
        intent.putExtra("remaining_amount", remainingAmount);
    }

    private void showSuccessDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Đặt sân thành công! 🎉")
                .setMessage("Đơn đặt sân của bạn đã được ghi nhận hệ thống.\nBạn có thể kiểm tra chi tiết trong mục Lịch đặt sân.")
                .setCancelable(false)
                .setPositiveButton("Đã hiểu", (dialog, which) -> {
                    Intent intent = new Intent(PaymentConfirmationActivity.this, MenuActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                })
                .show();
    }
}
