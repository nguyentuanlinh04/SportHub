package fpoly.duan1.sporthub_new;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import fpoly.duan1.sporthub_new.model.BookingItem;
import fpoly.duan1.sporthub_new.utils.QRCodeGenerator;

public class BookingTicketActivity extends AppCompatActivity {

    public static final String EXTRA_BOOKING_ITEM = "BOOKING_ITEM";

    private ImageButton btnClose;
    private ImageView ivTicketQR;
    private View layoutCheckedInStamp;
    private TextView tvCheckedInStamp;
    private TextView tvTicketCode, tvTicketPitch, tvTicketTime, tvTicketAddons;
    private TextView tvDepositBadge, tvTicketRemainingAmount;
    private TextView btnDirections, btnViewSchedule;

    private BookingItem bookingItem;
    private String pitchAddress = "12 Trần Thái Tông, Cầu Giấy, Hà Nội";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_booking_ticket);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainBookingTicket), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        displayTicketData();
        setupListeners();
    }

    private void initViews() {
        btnClose = findViewById(R.id.btnClose);
        ivTicketQR = findViewById(R.id.ivTicketQR);
        layoutCheckedInStamp = findViewById(R.id.layoutCheckedInStamp);
        tvCheckedInStamp = findViewById(R.id.tvCheckedInStamp);

        tvTicketCode = findViewById(R.id.tvTicketCode);
        tvTicketPitch = findViewById(R.id.tvTicketPitch);
        tvTicketTime = findViewById(R.id.tvTicketTime);
        tvTicketAddons = findViewById(R.id.tvTicketAddons);

        tvDepositBadge = findViewById(R.id.tvDepositBadge);
        tvTicketRemainingAmount = findViewById(R.id.tvTicketRemainingAmount);

        btnDirections = findViewById(R.id.btnDirections);
        btnViewSchedule = findViewById(R.id.btnViewSchedule);
    }

    private void displayTicketData() {
        Intent intent = getIntent();
        if (intent != null) {
            if (intent.hasExtra(EXTRA_BOOKING_ITEM)) {
                bookingItem = (BookingItem) intent.getSerializableExtra(EXTRA_BOOKING_ITEM);
            } else if (intent.hasExtra("booking_item")) {
                bookingItem = (BookingItem) intent.getSerializableExtra("booking_item");
            }
        }

        String ticketCode;
        String pitchName;
        String timeStr;
        String addonsStr;
        String depositStr;
        String remainingStr;
        int statusCode = 0;
        String statusText = "";
        String qrDataPayload;

        if (bookingItem != null) {
            ticketCode = (bookingItem.getId() != null && !bookingItem.getId().isEmpty())
                    ? bookingItem.getId()
                    : fpoly.duan1.sporthub_new.utils.BookingCodeGenerator.generateUniqueBookingCode();
            pitchName = (bookingItem.getPitchName() != null ? bookingItem.getPitchName() : "Thắng Long")
                    + (bookingItem.getSubPitchName() != null && !bookingItem.getSubPitchName().isEmpty() ? " · " + bookingItem.getSubPitchName() : "");
            timeStr = (bookingItem.getDateText() != null ? bookingItem.getDateText() : "Thứ 2, 09/11")
                    + (bookingItem.getTimeText() != null ? " · " + bookingItem.getTimeText() : " · 18:00 – 20:00");
            addonsStr = "Áo bib × 1, nước × 1";
            depositStr = bookingItem.getDepositText() != null ? bookingItem.getDepositText() : "Đã cọc 255.000đ";
            remainingStr = bookingItem.getRemainingFee() != null ? bookingItem.getRemainingFee() : "595.000đ";
            statusCode = bookingItem.getStatusCode();
            statusText = bookingItem.getStatusText() != null ? bookingItem.getStatusText() : "";

            qrDataPayload = ticketCode;
        } else {
            ticketCode = getIntent().getStringExtra("booking_code");
            if (ticketCode == null || ticketCode.isEmpty()) {
                ticketCode = getIntent().getStringExtra("booking_id");
            }
            if (ticketCode == null || ticketCode.isEmpty()) {
                ticketCode = fpoly.duan1.sporthub_new.utils.BookingCodeGenerator.generateUniqueBookingCode();
            }

            pitchName = getIntent().getStringExtra("pitch_name");
            if (pitchName == null || pitchName.isEmpty()) {
                pitchName = "Thắng Long · Sân 5-A";
            }

            timeStr = getIntent().getStringExtra("time_text");
            if (timeStr == null || timeStr.isEmpty()) {
                timeStr = "Thứ 2, 09/11 · 18:00 – 20:00";
            }

            addonsStr = getIntent().getStringExtra("addons_text");
            if (addonsStr == null || addonsStr.isEmpty()) {
                addonsStr = "Áo bib × 1, nước × 1";
            }

            depositStr = getIntent().getStringExtra("deposit_text");
            if (depositStr == null || depositStr.isEmpty()) {
                depositStr = "Đã cọc 255.000đ";
            }

            remainingStr = getIntent().getStringExtra("remaining_fee");
            if (remainingStr == null || remainingStr.isEmpty()) {
                remainingStr = "595.000đ";
            }

            statusCode = getIntent().getIntExtra("status_code", 0);
            statusText = getIntent().getStringExtra("status_text");
            if (statusText == null) statusText = "";

            qrDataPayload = ticketCode;
        }

        tvTicketCode.setText(ticketCode);
        tvTicketPitch.setText(pitchName);
        tvTicketTime.setText(timeStr);
        tvTicketAddons.setText(addonsStr);
        tvDepositBadge.setText(depositStr);
        tvTicketRemainingAmount.setText(remainingStr);

        // Sinh mã QR động cho vé dựa trên mã đơn đặt sân duy nhất
        Bitmap qrBitmap = QRCodeGenerator.generateQRCode(qrDataPayload, 400);
        if (qrBitmap != null) {
            ivTicketQR.setImageBitmap(qrBitmap);
        }

        // Kiểm tra đơn đã check-in / sử dụng chưa
        boolean isCheckedIn = (statusCode == 1) ||
                statusText.toLowerCase().contains("đã nhận sân") ||
                statusText.toLowerCase().contains("đã check-in") ||
                statusText.toLowerCase().contains("hoàn thành");

        if (isCheckedIn && layoutCheckedInStamp != null) {
            // Hiển thị dấu "ĐÃ CHECK-IN" làm mờ mã QR đè lên trên
            layoutCheckedInStamp.setVisibility(View.VISIBLE);
            ivTicketQR.setAlpha(0.25f);
        } else if (layoutCheckedInStamp != null) {
            layoutCheckedInStamp.setVisibility(View.GONE);
            ivTicketQR.setAlpha(1.0f);
        }
    }

    private void setupListeners() {
        btnClose.setOnClickListener(v -> finish());

        btnDirections.setOnClickListener(v -> {
            try {
                Uri gmmIntentUri = Uri.parse("geo:0,0?q=" + Uri.encode(pitchAddress));
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                mapIntent.setPackage("com.google.android.apps.maps");
                startActivity(mapIntent);
            } catch (Exception e) {
                Toast.makeText(this, "Chỉ đường tới: " + pitchAddress, Toast.LENGTH_SHORT).show();
            }
        });

        btnViewSchedule.setOnClickListener(v -> {
            Intent intent = new Intent(BookingTicketActivity.this, MenuActivity.class);
            intent.putExtra("OPEN_TAB", 2);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }
}
