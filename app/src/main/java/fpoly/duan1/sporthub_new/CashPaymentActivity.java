package fpoly.duan1.sporthub_new;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.DecimalFormat;

import fpoly.duan1.sporthub_new.helper.FirebaseBookingHelper;
import fpoly.duan1.sporthub_new.model.BookingItem;

public class CashPaymentActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private TextView btnConfirmCashBooking, btnChangeMethod;

    private BookingItem bookingItem;
    private String orderCode = fpoly.duan1.sporthub_new.utils.BookingCodeGenerator.generateUniqueBookingCode();
    private String pitchName = "Thắng Long";
    private String subPitch = "Sân 5-A";
    private String dateText = "Thứ 2, 09/11/2026";
    private String timeText = "18:00 – 20:00";
    private String complexId = "thang_long";
    private long totalPrice = 850000;

    private final DecimalFormat currencyFormatter = new DecimalFormat("#,###");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_cash_payment);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainCashPayment), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        extractIntentData();
        setupListeners();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        btnConfirmCashBooking = findViewById(R.id.btnConfirmCashBooking);
        btnChangeMethod = findViewById(R.id.btnChangeMethod);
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

            String cId = intent.getStringExtra("complex_id");
            if (cId != null && !cId.isEmpty()) complexId = cId;

            long tPrice = intent.getLongExtra("total_price", -1);
            if (tPrice > 0) totalPrice = tPrice;
        }

        String formattedTotal = currencyFormatter.format(totalPrice).replace(",", ".") + "đ";

        bookingItem = new BookingItem();
        bookingItem.setId(orderCode);
        bookingItem.setPitchName(pitchName);
        bookingItem.setSubPitchName(subPitch);
        bookingItem.setSubTitle(subPitch);
        bookingItem.setDateText(dateText);
        bookingItem.setTimeText(timeText);
        bookingItem.setDateStr(dateText);
        bookingItem.setTimeSlotStr(timeText);
        bookingItem.setComplexId(complexId);
        fpoly.duan1.sporthub_new.model.User currentUser = fpoly.duan1.sporthub_new.helper.FirebaseUserHelper.getLoggedInUser(this);
        String phone = (currentUser != null && currentUser.getPhoneNumber() != null && !currentUser.getPhoneNumber().isEmpty())
                ? currentUser.getPhoneNumber()
                : "0888888888";
        String name = (currentUser != null && currentUser.getFullName() != null && !currentUser.getFullName().isEmpty())
                ? currentUser.getFullName()
                : "Khách hàng " + phone;

        bookingItem.setCustomerPhone(phone);
        bookingItem.setCustomerName(name);
        bookingItem.setTotalPrice(formattedTotal);
        bookingItem.setStatusText("Trả sau tiền mặt");
        bookingItem.setDepositText("Trả sau tại sân");
        bookingItem.setRemainingFee(formattedTotal);
        bookingItem.setStatusCode(0);

        String addonsText = intent != null ? intent.getStringExtra("addons_text") : null;
        long addonsTotal = intent != null ? intent.getLongExtra("addons_total", 0) : 0;
        if (addonsText != null) bookingItem.setAddonsText(addonsText);
        bookingItem.setAddonsTotal(addonsTotal);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnChangeMethod.setOnClickListener(v -> finish());

        btnConfirmCashBooking.setOnClickListener(v -> {
            // Lưu đơn đặt sân vào Firebase
            FirebaseBookingHelper.createBooking(bookingItem, null);
            showSuccessDialog();
        });
    }

    private void showSuccessDialog() {
        com.google.android.material.bottomsheet.BottomSheetDialog dialog =
                new com.google.android.material.bottomsheet.BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_booking_success, null);
        dialog.setContentView(view);
        dialog.setCancelable(false);

        TextView tvSuccessPitch = view.findViewById(R.id.tvSuccessPitch);
        TextView tvSuccessTime = view.findViewById(R.id.tvSuccessTime);
        TextView tvSuccessPayAmount = view.findViewById(R.id.tvSuccessPayAmount);
        TextView btnDialogViewTicket = view.findViewById(R.id.btnDialogViewTicket);
        TextView btnDialogGoHome = view.findViewById(R.id.btnDialogGoHome);

        if (bookingItem != null) {
            tvSuccessPitch.setText("Cụm sân " + bookingItem.getPitchName() + " · " + bookingItem.getSubPitchName());
            tvSuccessTime.setText(bookingItem.getDateText() + " · " + bookingItem.getTimeText());
            tvSuccessPayAmount.setText(bookingItem.getTotalPrice());
        }

        btnDialogViewTicket.setOnClickListener(v -> {
            dialog.dismiss();
            Intent intent = new Intent(CashPaymentActivity.this, BookingTicketActivity.class);
            intent.putExtra(BookingTicketActivity.EXTRA_BOOKING_ITEM, bookingItem);
            startActivity(intent);
            finish();
        });

        btnDialogGoHome.setOnClickListener(v -> {
            dialog.dismiss();
            Intent intent = new Intent(CashPaymentActivity.this, MenuActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        dialog.show();
    }
}
