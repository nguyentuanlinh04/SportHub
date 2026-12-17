package fpoly.duan1.sporthub_new;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

import fpoly.duan1.sporthub_new.helper.StaffDataStore;
import fpoly.duan1.sporthub_new.model.ShiftHandoverState;

public class ReceiveHandoverConfirmActivity extends AppCompatActivity {

    private boolean isCheckCash = true;
    private boolean isCheckEquipment = true;
    private boolean isCheckPendingTask = true;
    private long currentCountedCash;

    private TextView tvReceiveSubtitle;
    private TextView tvReceiveFacilityBadge;
    private TextView tvReceiveStatusBadge;
    private TextView tvReceiveCashExpected;
    private TextView tvReceiveHeroFooter;
    private EditText etReceiveActualCash;
    private LinearLayout boxReceiveDifference;
    private TextView tvReceiveDiffLabel;
    private TextView tvReceiveDiffValue;
    private TextView tvReceiveCheck1Sub;
    private TextView tvReceiveCheck2Sub;
    private TextView tvReceiveCheck3Sub;
    private TextView tvReceiveNoteHeader;
    private TextView tvReceiveNoteBody;
    private TextView tvReceiveBottomCaption;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_receive_handover_confirm);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainReceiveHandoverConfirm), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bindViews();

        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        populateData();
        setupCheckboxes();
        setupCashWatcher();
        setupActions();
    }

    private void bindViews() {
        tvReceiveSubtitle = findViewById(R.id.tvReceiveSubtitle);
        tvReceiveFacilityBadge = findViewById(R.id.tvReceiveFacilityBadge);
        tvReceiveStatusBadge = findViewById(R.id.tvReceiveStatusBadge);
        tvReceiveCashExpected = findViewById(R.id.tvReceiveCashExpected);
        tvReceiveHeroFooter = findViewById(R.id.tvReceiveHeroFooter);
        etReceiveActualCash = findViewById(R.id.etReceiveActualCash);
        boxReceiveDifference = findViewById(R.id.boxReceiveDifference);
        tvReceiveDiffLabel = findViewById(R.id.tvReceiveDiffLabel);
        tvReceiveDiffValue = findViewById(R.id.tvReceiveDiffValue);
        tvReceiveCheck1Sub = findViewById(R.id.tvReceiveCheck1Sub);
        tvReceiveCheck2Sub = findViewById(R.id.tvReceiveCheck2Sub);
        tvReceiveCheck3Sub = findViewById(R.id.tvReceiveCheck3Sub);
        tvReceiveNoteHeader = findViewById(R.id.tvReceiveNoteHeader);
        tvReceiveNoteBody = findViewById(R.id.tvReceiveNoteBody);
        tvReceiveBottomCaption = findViewById(R.id.tvReceiveBottomCaption);
    }

    private void populateData() {
        ShiftHandoverState state = StaffDataStore.getShiftHandover();
        String sender = StaffDataStore.getStaffName();
        String receiverShort = state.getReceiverShortName();
        String facilityShort = StaffDataStore.getShortFacilityName();
        int collectedOrders = StaffDataStore.getCollectedOrders();

        long expectedCash = state.getCashActual();
        currentCountedCash = state.getReceiverActualCash();

        tvReceiveSubtitle.setText(receiverShort + " nhận từ " + sender + " · " + state.getShiftName() + " · " + state.getShiftDate());
        tvReceiveFacilityBadge.setText(facilityShort);

        if (ShiftHandoverState.STATUS_CONFIRMED.equals(state.getStatus())) {
            tvReceiveStatusBadge.setText("Đã xác nhận");
            tvReceiveStatusBadge.setBackgroundResource(R.drawable.bg_badge_green_pill);
            tvReceiveStatusBadge.setTextColor(0xFF065F46);
        } else if (ShiftHandoverState.STATUS_DISCREPANCY.equals(state.getStatus())) {
            tvReceiveStatusBadge.setText("Đã báo chênh lệch");
            tvReceiveStatusBadge.setBackgroundResource(R.drawable.bg_badge_red_pill);
            tvReceiveStatusBadge.setTextColor(0xFFDC2626);
        } else {
            tvReceiveStatusBadge.setText("Chờ bạn xác nhận");
            tvReceiveStatusBadge.setBackgroundResource(R.drawable.bg_badge_orange_pill);
            tvReceiveStatusBadge.setTextColor(0xFFB45309);
        }

        tvReceiveCashExpected.setText(ShiftHandoverState.formatMoney(expectedCash));
        tvReceiveHeroFooter.setText(sender + " gửi lúc " + state.getSentTime() + " · " + collectedOrders + " đơn đã thu");

        etReceiveActualCash.setText(ShiftHandoverState.formatMoney(currentCountedCash));
        updateDifferenceBanner(currentCountedCash, expectedCash, sender);

        tvReceiveCheck2Sub.setText("Đối chiếu theo ghi chú của " + sender + ".");
        tvReceiveCheck3Sub.setText(state.getPendingTask() + " cần thu hồi tại sân.");

        tvReceiveNoteHeader.setText("GHI CHÚ CỦA " + sender.toUpperCase(Locale.getDefault()));
        String noteText = state.getNote();
        if (noteText == null || noteText.isEmpty()) {
            noteText = "Không có ghi chú bổ sung từ " + sender + ".";
        }
        tvReceiveNoteBody.setText(noteText);
        tvReceiveBottomCaption.setText("Xác nhận để " + sender + " kết thúc ca và gửi báo cáo cho Chủ sân.");
    }

    private void setupCheckboxes() {
        View rowCheck1 = findViewById(R.id.rowReceiveCheck1);
        ImageView ivCheck1 = findViewById(R.id.ivReceiveCheck1);
        if (rowCheck1 != null && ivCheck1 != null) {
            rowCheck1.setOnClickListener(v -> {
                isCheckCash = !isCheckCash;
                ivCheck1.setImageResource(isCheckCash ? R.drawable.ic_check_box_checked : R.drawable.ic_staff_checkbox_unchecked);
            });
        }

        View rowCheck2 = findViewById(R.id.rowReceiveCheck2);
        ImageView ivCheck2 = findViewById(R.id.ivReceiveCheck2);
        if (rowCheck2 != null && ivCheck2 != null) {
            rowCheck2.setOnClickListener(v -> {
                isCheckEquipment = !isCheckEquipment;
                ivCheck2.setImageResource(isCheckEquipment ? R.drawable.ic_check_box_checked : R.drawable.ic_staff_checkbox_unchecked);
            });
        }

        View rowCheck3 = findViewById(R.id.rowReceiveCheck3);
        ImageView ivCheck3 = findViewById(R.id.ivReceiveCheck3);
        if (rowCheck3 != null && ivCheck3 != null) {
            rowCheck3.setOnClickListener(v -> {
                isCheckPendingTask = !isCheckPendingTask;
                ivCheck3.setImageResource(isCheckPendingTask ? R.drawable.ic_check_box_checked : R.drawable.ic_staff_checkbox_unchecked);
            });
        }
    }

    private void setupCashWatcher() {
        ShiftHandoverState state = StaffDataStore.getShiftHandover();
        String sender = StaffDataStore.getStaffName();
        long expectedCash = state.getCashActual();

        etReceiveActualCash.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String clean = s.toString().replaceAll("[^0-9]", "");
                if (!clean.isEmpty()) {
                    try {
                        currentCountedCash = Long.parseLong(clean);
                        updateDifferenceBanner(currentCountedCash, expectedCash, sender);
                    } catch (NumberFormatException ignored) {}
                }
            }
        });
    }

    private void updateDifferenceBanner(long counted, long expected, String sender) {
        long diff = counted - expected;
        if (diff == 0) {
            boxReceiveDifference.setBackgroundResource(R.drawable.bg_badge_green_pill);
            tvReceiveDiffLabel.setTextColor(0xFF065F46);
            tvReceiveDiffValue.setTextColor(0xFF065F46);
            tvReceiveDiffValue.setText("0đ · Khớp");
            tvReceiveCheck1Sub.setText(ShiftHandoverState.formatMoney(counted) + " khớp với số " + sender + " bàn giao.");
        } else {
            boxReceiveDifference.setBackgroundResource(R.drawable.bg_box_peach_soft);
            tvReceiveDiffLabel.setTextColor(0xFFDC2626);
            tvReceiveDiffValue.setTextColor(0xFFDC2626);
            tvReceiveDiffValue.setText(ShiftHandoverState.formatSignedMoney(diff) + " · Chênh lệch");
            tvReceiveCheck1Sub.setText("Thực đếm " + ShiftHandoverState.formatMoney(counted)
                    + " (lệch " + ShiftHandoverState.formatSignedMoney(diff) + " so với " + sender + ").");
        }
    }

    private void setupActions() {
        Button btnReportDiscrepancy = findViewById(R.id.btnReportDiscrepancy);
        Button btnConfirmReceived = findViewById(R.id.btnConfirmReceived);

        if (btnReportDiscrepancy != null) {
            btnReportDiscrepancy.setOnClickListener(v -> showDiscrepancyDialog());
        }

        if (btnConfirmReceived != null) {
            btnConfirmReceived.setOnClickListener(v -> {
                if (!isCheckCash || !isCheckEquipment || !isCheckPendingTask) {
                    Toast.makeText(this, "Vui lòng tích đủ cả 3 mục kiểm tra trước khi xác nhận.", Toast.LENGTH_SHORT).show();
                    return;
                }

                ShiftHandoverState state = StaffDataStore.getShiftHandover();
                long diff = currentCountedCash - state.getCashActual();
                if (diff != 0) {
                    new AlertDialog.Builder(this)
                            .setTitle("Phát hiện chênh lệch tiền mặt")
                            .setMessage("Tiền mặt thực đếm lệch " + ShiftHandoverState.formatSignedMoney(diff)
                                    + " so với số bàn giao. Bạn muốn báo chênh lệch thay vì xác nhận đủ?")
                            .setPositiveButton("Báo chênh lệch", (d, w) -> showDiscrepancyDialog())
                            .setNegativeButton("Quay lại", null)
                            .show();
                    return;
                }

                StaffDataStore.confirmReceiveHandover(currentCountedCash);

                // Chuyển tài khoản nhân viên ca sau sang trạng thái Đang trong ca
                android.content.SharedPreferences pref = getSharedPreferences("staff_shift_prefs", MODE_PRIVATE);
                pref.edit()
                        .putBoolean("key_is_in_shift", true)
                        .putLong("key_shift_start_time", System.currentTimeMillis())
                        .apply();

                Toast.makeText(this, "Đã xác nhận nhận bàn giao và vào ca làm thành công! 🎉", Toast.LENGTH_LONG).show();
                finish();
            });
        }
    }

    private void showDiscrepancyDialog() {
        EditText etReason = new EditText(this);
        etReason.setHint("Nhập lý do chênh lệch (VD: Thiếu tiền lẻ, ghi nhầm đơn...)");
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        etReason.setPadding(pad, pad, pad, pad);

        ShiftHandoverState state = StaffDataStore.getShiftHandover();
        long diff = currentCountedCash - state.getCashActual();

        new AlertDialog.Builder(this)
                .setTitle("Báo chênh lệch bàn giao")
                .setMessage("Số bàn giao: " + ShiftHandoverState.formatMoney(state.getCashActual())
                        + "\nThực đếm: " + ShiftHandoverState.formatMoney(currentCountedCash)
                        + "\nChênh lệch: " + ShiftHandoverState.formatSignedMoney(diff))
                .setView(etReason)
                .setPositiveButton("Gửi báo cáo chênh lệch", (dialog, which) -> {
                    String reason = etReason.getText().toString().trim();
                    if (reason.isEmpty()) {
                        reason = "Chênh lệch tiền mặt khi kiểm đếm bàn giao.";
                    }
                    StaffDataStore.reportHandoverDiscrepancy(currentCountedCash, reason);
                    Toast.makeText(this, "Đã gửi báo cáo chênh lệch tới người bàn giao & Chủ sân!", Toast.LENGTH_LONG).show();
                    finish();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
