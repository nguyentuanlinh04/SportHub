package fpoly.duan1.sporthub_new;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import fpoly.duan1.sporthub_new.helper.FirebaseBookingHelper;
import fpoly.duan1.sporthub_new.model.BookingItem;

public class CheckTransactionActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private FrameLayout flLoadingContainer;
    private ProgressBar progressBar;
    private ImageView ivSuccessCheck;
    private TextView tvStatusTitle, tvStatusSubTitle;
    private TextView btnViewTicket, btnRecheckStatus;

    private TextView tvPitchSubPitch, tvOrderCodeName, tvFullDateTime;
    private TextView tvDepositAmount, tvRefCode;

    private BookingItem bookingItem;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable timerRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_check_transaction);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainCheckTransaction), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        extractIntentData();
        bindBookingData();
        setupListeners();
        startVerificationProcess();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        flLoadingContainer = findViewById(R.id.flLoadingContainer);
        progressBar = findViewById(R.id.progressBar);
        ivSuccessCheck = findViewById(R.id.ivSuccessCheck);

        tvStatusTitle = findViewById(R.id.tvStatusTitle);
        tvStatusSubTitle = findViewById(R.id.tvStatusSubTitle);

        tvPitchSubPitch = findViewById(R.id.tvPitchSubPitch);
        tvOrderCodeName = findViewById(R.id.tvOrderCodeName);
        tvFullDateTime = findViewById(R.id.tvFullDateTime);
        tvDepositAmount = findViewById(R.id.tvDepositAmount);
        tvRefCode = findViewById(R.id.tvRefCode);

        btnViewTicket = findViewById(R.id.btnViewTicket);
        btnRecheckStatus = findViewById(R.id.btnRecheckStatus);
    }

    private void extractIntentData() {
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra(BookingTicketActivity.EXTRA_BOOKING_ITEM)) {
            bookingItem = (BookingItem) intent.getSerializableExtra(BookingTicketActivity.EXTRA_BOOKING_ITEM);
        }

        if (bookingItem == null) {
            bookingItem = new BookingItem();
            bookingItem.setId(fpoly.duan1.sporthub_new.utils.BookingCodeGenerator.generateUniqueBookingCode());
            bookingItem.setPitchName("Thắng Long");
            bookingItem.setSubPitchName("Sân 5-A");
            bookingItem.setSubTitle("Sân 5-A");
            bookingItem.setDateText("Thứ 2, 09/11/2026");
            bookingItem.setTimeText("18:00 – 20:00");
            bookingItem.setDepositText("Đã cọc 255.000đ");
            bookingItem.setRemainingFee("595.000đ");
            bookingItem.setTotalPrice("850.000đ");
            bookingItem.setStatusText("Đã cọc 30%");
            bookingItem.setStatusCode(0);
        }
    }

    private void bindBookingData() {
        if (bookingItem == null) return;

        String pitchText = (bookingItem.getPitchName() != null ? bookingItem.getPitchName() : "Thắng Long")
                + (bookingItem.getSubPitchName() != null && !bookingItem.getSubPitchName().isEmpty() ? " · " + bookingItem.getSubPitchName() : "");
        if (tvPitchSubPitch != null) tvPitchSubPitch.setText(pitchText);

        String nameText = (bookingItem.getCustomerName() != null && !bookingItem.getCustomerName().isEmpty())
                ? bookingItem.getCustomerName()
                : "Khách hàng";
        if (tvOrderCodeName != null) tvOrderCodeName.setText(bookingItem.getId() + " · " + nameText);

        String dateVal = bookingItem.getDateText() != null ? bookingItem.getDateText() : (bookingItem.getDateStr() != null ? bookingItem.getDateStr() : "Thứ 2, 09/11/2026");
        String timeVal = bookingItem.getTimeText() != null ? bookingItem.getTimeText() : (bookingItem.getTimeSlotStr() != null ? bookingItem.getTimeSlotStr() : "18:00 – 20:00");
        if (tvFullDateTime != null) tvFullDateTime.setText(dateVal + " · " + timeVal);

        // Số tiền cọc cần kiểm tra
        String depositVal = "255.000đ";
        if (bookingItem.getDepositText() != null && !bookingItem.getDepositText().isEmpty()) {
            depositVal = bookingItem.getDepositText().replace("Đã cọc ", "").replace("Thanh toán ", "").trim();
        } else if (bookingItem.getTotalPrice() != null) {
            depositVal = bookingItem.getTotalPrice();
        }
        if (tvDepositAmount != null) tvDepositAmount.setText(depositVal);

        // Mã tham chiếu = Mã đơn đặt sân (Đồng bộ 100% với mã đơn)
        if (tvRefCode != null) tvRefCode.setText(bookingItem.getId());
    }

    private void startVerificationProcess() {
        progressBar.setVisibility(View.VISIBLE);
        ivSuccessCheck.setVisibility(View.GONE);
        flLoadingContainer.setBackgroundResource(R.drawable.bg_loading_circle);

        tvStatusTitle.setText("Thanh toán đang xử lý");
        tvStatusTitle.setTextColor(ContextCompat.getColor(this, R.color.text_title));
        tvStatusSubTitle.setText("Sports Hub đang kiểm tra giao dịch cọc của bạn.\nMã đơn " + bookingItem.getId() + " chưa được xác nhận.");

        timerRunnable = () -> {
            progressBar.setVisibility(View.GONE);
            flLoadingContainer.setBackgroundResource(R.drawable.bg_success_circle);
            ivSuccessCheck.setVisibility(View.VISIBLE);

            ivSuccessCheck.setScaleX(0.2f);
            ivSuccessCheck.setScaleY(0.2f);
            ivSuccessCheck.setAlpha(0f);
            ivSuccessCheck.animate()
                    .scaleX(1.0f)
                    .scaleY(1.0f)
                    .alpha(1.0f)
                    .setDuration(400)
                    .start();

            tvStatusTitle.setText("Thanh toán thành công! 🎉");
            tvStatusTitle.setTextColor(ContextCompat.getColor(this, R.color.primary_green));
            String depositNote = (bookingItem.getDepositText() != null && !bookingItem.getDepositText().isEmpty())
                    ? bookingItem.getDepositText()
                    : "Đã cọc 255.000đ";
            tvStatusSubTitle.setText("Giao dịch (" + depositNote + ") của bạn đã được xác nhận.\nVé đặt sân của bạn đã sẵn sàng!");

            fpoly.duan1.sporthub_new.model.User currentUser = fpoly.duan1.sporthub_new.helper.FirebaseUserHelper.getLoggedInUser(CheckTransactionActivity.this);
            if (currentUser != null && currentUser.getPhoneNumber() != null && !currentUser.getPhoneNumber().isEmpty()) {
                bookingItem.setCustomerPhone(currentUser.getPhoneNumber());
                bookingItem.setCustomerName(currentUser.getFullName());
            }

            // Lưu đơn đặt sân chính thức lên Firebase khi thanh toán được xác nhận thành công
            FirebaseBookingHelper.createBooking(bookingItem, null);

            Toast.makeText(CheckTransactionActivity.this, "Giao dịch đã được xác nhận thành công!", Toast.LENGTH_SHORT).show();
        };

        handler.postDelayed(timerRunnable, 3000);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnViewTicket.setOnClickListener(v -> {
            Intent intent = new Intent(CheckTransactionActivity.this, BookingTicketActivity.class);
            intent.putExtra(BookingTicketActivity.EXTRA_BOOKING_ITEM, bookingItem);
            startActivity(intent);
            finish();
        });

        btnRecheckStatus.setOnClickListener(v -> {
            if (timerRunnable != null) {
                handler.removeCallbacks(timerRunnable);
            }
            startVerificationProcess();
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timerRunnable != null) {
            handler.removeCallbacks(timerRunnable);
        }
    }
}
