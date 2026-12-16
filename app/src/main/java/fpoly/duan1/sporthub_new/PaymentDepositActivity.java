package fpoly.duan1.sporthub_new;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.InputStream;
import java.net.URL;
import java.text.DecimalFormat;
import java.util.Locale;
import java.util.concurrent.Executors;

import fpoly.duan1.sporthub_new.model.BookingItem;
import fpoly.duan1.sporthub_new.utils.QRCodeGenerator;

public class PaymentDepositActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private TextView tvHeaderTitle;
    private TextView tvPitchSubPitch, tvOrderCodeName, tvFullDateTime;
    private TextView tvDepositNoteLabel, tvDepositAmount, tvRemainingAmount;
    private TextView tvTabBank, tvTabEWallet;
    private TextView tvTimer;
    private TextView tvQrCardTitle, tvRefCode, tvQrHintText;
    private TextView tvAccountNo, tvAccountName;
    private View btnCopyRefCode, btnCopyAccountNo;
    private ImageView ivQRCode;
    private ProgressBar pbQrLoading;
    private TextView btnIHavePaid, btnCancelPayment;

    private CountDownTimer countDownTimer;
    private int selectedTab = 0; // 0: Ngân hàng (default), 1: Ví điện tử
    private boolean isFullPayment = false;

    // VietQR Configuration - Tài khoản Vietcombank thực tế
    private String bankId = "VCB"; // Vietcombank
    private String accountNo = "9866711902";
    private String accountName = "LE VAN TUAN ANH";

    private String orderCode = fpoly.duan1.sporthub_new.utils.BookingCodeGenerator.generateUniqueBookingCode();
    private String pitchName = "Thắng Long";
    private String subPitch = "Sân 5-A";
    private String dateText = "Thứ 2, 09/11/2026";
    private String timeText = "18:00 – 20:00";
    private String addonsText = "Áo bib × 1, nước × 1";
    private long addonsTotal = 150000;
    private String complexId = "thang_long";
    private long totalPrice = 850000;
    private long depositAmount = 255000;
    private long remainingAmount = 595000;

    private String transferContent = "SPORTHUB SH11090187";
    private int paymentAmount = 255000;
    private final DecimalFormat currencyFormatter = new DecimalFormat("#,###");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_payment_deposit);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainPaymentDeposit), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        extractIntentData();
        setupMethodTabs();
        loadVietQRCode();
        startCountdownTimer();
        setupListeners();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        tvHeaderTitle = findViewById(R.id.tvHeaderTitle);

        tvPitchSubPitch = findViewById(R.id.tvPitchSubPitch);
        tvOrderCodeName = findViewById(R.id.tvOrderCodeName);
        tvFullDateTime = findViewById(R.id.tvFullDateTime);

        tvDepositNoteLabel = findViewById(R.id.tvDepositNoteLabel);
        tvDepositAmount = findViewById(R.id.tvDepositAmount);
        tvRemainingAmount = findViewById(R.id.tvRemainingAmount);

        tvTabBank = findViewById(R.id.tvTabBank);
        tvTabEWallet = findViewById(R.id.tvTabEWallet);

        tvQrCardTitle = findViewById(R.id.tvQrCardTitle);
        tvRefCode = findViewById(R.id.tvRefCode);
        tvQrHintText = findViewById(R.id.tvQrHintText);
        tvAccountNo = findViewById(R.id.tvAccountNo);
        tvAccountName = findViewById(R.id.tvAccountName);

        btnCopyRefCode = findViewById(R.id.btnCopyRefCode);
        btnCopyAccountNo = findViewById(R.id.btnCopyAccountNo);
        ivQRCode = findViewById(R.id.ivQRCode);
        pbQrLoading = findViewById(R.id.pbQrLoading);

        tvTimer = findViewById(R.id.tvTimer);
        btnIHavePaid = findViewById(R.id.btnIHavePaid);
        btnCancelPayment = findViewById(R.id.btnCancelPayment);
    }

    private void extractIntentData() {
        Intent intent = getIntent();
        if (intent != null) {
            isFullPayment = intent.getBooleanExtra("IS_FULL_PAYMENT", false);

            String extraOrderCode = intent.getStringExtra("order_code");
            if (extraOrderCode != null && !extraOrderCode.isEmpty()) {
                orderCode = extraOrderCode;
            }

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

            long aTotal = intent.getLongExtra("addons_total", -1);
            if (aTotal >= 0) addonsTotal = aTotal;

            String cId = intent.getStringExtra("complex_id");
            if (cId != null && !cId.isEmpty()) complexId = cId;

            long tPrice = intent.getLongExtra("total_price", -1);
            if (tPrice > 0) totalPrice = tPrice;

            long dAmount = intent.getLongExtra("deposit_amount", -1);
            if (dAmount > 0) depositAmount = dAmount;
            else depositAmount = Math.round(totalPrice * 0.3);

            long rAmount = intent.getLongExtra("remaining_amount", -1);
            if (rAmount >= 0) remainingAmount = rAmount;
            else remainingAmount = totalPrice - depositAmount;
        }

        paymentAmount = isFullPayment ? (int) totalPrice : (int) depositAmount;
        long currentRemaining = isFullPayment ? 0 : remainingAmount;

        String cleanCode = orderCode.replaceAll("[^a-zA-Z0-9]", "");
        transferContent = "SPORTHUB " + cleanCode;
        if (tvRefCode != null) tvRefCode.setText(transferContent);
        if (tvAccountNo != null) tvAccountNo.setText("VCB · " + accountNo);
        if (tvAccountName != null) tvAccountName.setText(accountName);

        if (tvPitchSubPitch != null) tvPitchSubPitch.setText("Cụm sân " + pitchName + " · " + subPitch);
        if (tvOrderCodeName != null) tvOrderCodeName.setText(orderCode + " · Khách hàng");
        if (tvFullDateTime != null) tvFullDateTime.setText(dateText + " · " + timeText);

        String formattedTotal = formatMoney(totalPrice) + "đ";
        String formattedPaid = formatMoney(paymentAmount) + "đ";
        String formattedRemaining = formatMoney(currentRemaining) + "đ";

        if (isFullPayment) {
            tvHeaderTitle.setText("Thanh toán toàn phần");
            tvDepositNoteLabel.setText("Thanh toán 100% · Tổng " + formattedTotal);
            tvDepositAmount.setText(formattedPaid);
            tvRemainingAmount.setText("0đ");
        } else {
            tvHeaderTitle.setText("Thanh toán cọc");
            tvDepositNoteLabel.setText("Cọc 30% · Tổng " + formattedTotal);
            tvDepositAmount.setText(formattedPaid);
            tvRemainingAmount.setText(formattedRemaining);
        }
    }

    private String formatMoney(long amount) {
        return currencyFormatter.format(amount).replace(",", ".");
    }

    private void loadVietQRCode() {
        if (pbQrLoading != null) pbQrLoading.setVisibility(View.VISIBLE);

        // Tạo URL VietQR theo chuẩn Napas 24/7 của Ngân hàng Vietcombank (VCB)
        String vietQrUrl = String.format(Locale.US,
                "https://img.vietqr.io/image/%s-%s-compact2.png?amount=%d&addInfo=%s&accountName=%s",
                bankId,
                accountNo,
                paymentAmount,
                Uri.encode(transferContent),
                Uri.encode(accountName)
        );

        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                InputStream inputStream = new URL(vietQrUrl).openStream();
                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                runOnUiThread(() -> {
                    if (pbQrLoading != null) pbQrLoading.setVisibility(View.GONE);
                    if (bitmap != null && !isFinishing()) {
                        ivQRCode.setImageBitmap(bitmap);
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                // Dự phòng khi không có mạng: Sinh mã QR chuẩn từ QRCodeGenerator
                Bitmap fallbackBitmap = QRCodeGenerator.generateQRCode(vietQrUrl, 400);
                runOnUiThread(() -> {
                    if (pbQrLoading != null) pbQrLoading.setVisibility(View.GONE);
                    if (fallbackBitmap != null && !isFinishing()) {
                        ivQRCode.setImageBitmap(fallbackBitmap);
                    }
                });
            }
        });
    }

    private void setupMethodTabs() {
        tvTabBank.setOnClickListener(v -> selectMethodTab(0));
        tvTabEWallet.setOnClickListener(v -> selectMethodTab(1));
    }

    private void selectMethodTab(int index) {
        selectedTab = index;
        updateTabUI(tvTabBank, index == 0);
        updateTabUI(tvTabEWallet, index == 1);

        if (index == 0) {
            tvQrCardTitle.setText("Mã VietQR thanh toán Napas 24/7");
            tvQrHintText.setText("Quét bằng App Ngân hàng (VCB, MB, Techcombank...) để tự động điền Số tiền & Nội dung chuyển khoản.");
        } else {
            tvQrCardTitle.setText("Thanh toán Ví MoMo / ZaloPay");
            tvQrHintText.setText("Mở App MoMo / ZaloPay -> Chọn Quét mã QR -> Quét mã hình bên trên để thanh toán tự động.");
        }
    }

    private void updateTabUI(TextView tabView, boolean isSelected) {
        if (isSelected) {
            tabView.setBackgroundResource(R.drawable.bg_tab_selected);
            tabView.setTextColor(ContextCompat.getColor(this, R.color.text_title));
            tabView.setTypeface(null, android.graphics.Typeface.BOLD);
        } else {
            tabView.setBackgroundColor(ContextCompat.getColor(this, android.R.color.transparent));
            tabView.setTextColor(ContextCompat.getColor(this, R.color.text_sub));
            tabView.setTypeface(null, android.graphics.Typeface.NORMAL);
        }
    }

    private void startCountdownTimer() {
        // 2 phút (120,000 ms)
        countDownTimer = new CountDownTimer(120000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                int minutes = (int) (millisUntilFinished / 1000) / 60;
                int seconds = (int) (millisUntilFinished / 1000) % 60;
                tvTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds));
            }

            @Override
            public void onFinish() {
                tvTimer.setText("00:00");
                Intent intent = new Intent(PaymentDepositActivity.this, PaymentExpiredActivity.class);
                startActivity(intent);
                finish();
            }
        }.start();
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnCancelPayment.setOnClickListener(v -> finish());

        if (btnCopyAccountNo != null) {
            btnCopyAccountNo.setOnClickListener(v -> copyToClipboard(accountNo, "Đã sao chép số tài khoản: " + accountNo));
        }

        if (btnCopyRefCode != null) {
            btnCopyRefCode.setOnClickListener(v -> copyToClipboard(transferContent, "Đã sao chép nội dung chuyển khoản!"));
        }

        btnIHavePaid.setOnClickListener(v -> {
            BookingItem booking = new BookingItem();
            booking.setId(orderCode);
            booking.setPitchName(pitchName);
            booking.setSubPitchName(subPitch);
            booking.setSubTitle(subPitch);
            booking.setDateText(dateText);
            booking.setTimeText(timeText);
            booking.setDateStr(dateText);
            booking.setTimeSlotStr(timeText);
            booking.setComplexId(complexId);
            fpoly.duan1.sporthub_new.model.User currentUser = fpoly.duan1.sporthub_new.helper.FirebaseUserHelper.getLoggedInUser(PaymentDepositActivity.this);
            String phone = (currentUser != null && currentUser.getPhoneNumber() != null && !currentUser.getPhoneNumber().isEmpty())
                    ? currentUser.getPhoneNumber()
                    : "0888888888";
            String name = (currentUser != null && currentUser.getFullName() != null && !currentUser.getFullName().isEmpty())
                    ? currentUser.getFullName()
                    : "Khách hàng " + phone;

            booking.setCustomerPhone(phone);
            booking.setCustomerName(name);
            booking.setTotalPrice(formatMoney(totalPrice) + "đ");
            booking.setAddonsText(addonsText);
            booking.setAddonsTotal(addonsTotal);

            if (isFullPayment) {
                booking.setStatusText("Đã thanh toán");
                booking.setDepositText("Thanh toán 100%");
                booking.setRemainingFee("0đ");
            } else {
                booking.setStatusText("Đã cọc 30%");
                booking.setDepositText("Đã cọc " + formatMoney(depositAmount) + "đ");
                booking.setRemainingFee(formatMoney(remainingAmount) + "đ");
            }
            booking.setStatusCode(0);

            Intent intent = new Intent(PaymentDepositActivity.this, CheckTransactionActivity.class);
            intent.putExtra(BookingTicketActivity.EXTRA_BOOKING_ITEM, booking);
            startActivity(intent);
        });
    }

    private void copyToClipboard(String text, String successMessage) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            ClipData clip = ClipData.newPlainText("PaymentInfo", text);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, successMessage, Toast.LENGTH_SHORT).show();
        }
    }

    private void showSuccessDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Thanh toán thành công! 🎉")
                .setMessage("Cảm ơn bạn! Hệ thống đã ghi nhận khoản thanh toán.\nĐơn đặt sân của bạn đã được xác nhận giữ chỗ thành công.")
                .setCancelable(false)
                .setPositiveButton("Về trang chủ", (dialog, which) -> {
                    Intent intent = new Intent(PaymentDepositActivity.this, MenuActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                })
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}
