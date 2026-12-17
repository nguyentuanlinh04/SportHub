package fpoly.duan1.sporthub_new;

import android.app.AlertDialog;
import android.content.Intent;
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
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import fpoly.duan1.sporthub_new.helper.StaffDataStore;
import fpoly.duan1.sporthub_new.model.ShiftHandoverState;

public class ShiftHandoverActivity extends AppCompatActivity {

    private boolean isCheck1 = true;
    private boolean isCheck2 = true;
    private boolean isCheck3 = true;
    private long actualCashValue = 1325000;

    private TextView tvReceiverName;
    private EditText etActualCash;
    private EditText etNote;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_shift_handover);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainShiftHandover), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ShiftHandoverState state = StaffDataStore.getShiftHandover();
        actualCashValue = state.getCashActual();

        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Receiver selection
        View btnSelectReceiver = findViewById(R.id.btnSelectReceiver);
        tvReceiverName = findViewById(R.id.tvReceiverName);
        if (tvReceiverName != null) {
            tvReceiverName.setText(state.getReceiverDisplayName());
        }
        if (btnSelectReceiver != null && tvReceiverName != null) {
            btnSelectReceiver.setOnClickListener(v -> {
                fpoly.duan1.sporthub_new.helper.FirebaseUserHelper.getLiveAllUsers(users -> {
                    if (isFinishing() || isDestroyed()) return;
                    java.util.List<String> receiverList = new java.util.ArrayList<>();
                    if (users != null && !users.isEmpty()) {
                        for (fpoly.duan1.sporthub_new.model.User u : users) {
                            if (fpoly.duan1.sporthub_new.model.User.ROLE_NHAN_VIEN.equalsIgnoreCase(u.getRole())) {
                                String name = u.getFullName() != null && !u.getFullName().isEmpty() ? u.getFullName() : "Nhân viên " + u.getPhoneNumber();
                                if (!receiverList.contains(name)) {
                                    receiverList.add(name);
                                }
                            }
                        }
                    }
                    if (receiverList.isEmpty()) {
                        receiverList.add("Nguyễn Văn Sáng (Ca sáng)");
                        receiverList.add("Trần Thị Chiều (Ca chiều)");
                        receiverList.add("Lê Hoàng Tối (Ca tối)");
                    }
                    String[] receivers = receiverList.toArray(new String[0]);
                    new AlertDialog.Builder(ShiftHandoverActivity.this)
                            .setTitle("Chọn người nhận ca")
                            .setItems(receivers, (dialog, which) -> tvReceiverName.setText(receivers[which]))
                            .show();
                });
            });
        }

        // Note field synced with StaffDataStore
        etNote = findViewById(R.id.etNote);
        if (etNote != null && state.getNote() != null && !state.getNote().isEmpty()) {
            etNote.setText(state.getNote());
        }

        // Checkboxes toggling
        View rowCheck1 = findViewById(R.id.rowCheck1);
        ImageView ivCheck1 = findViewById(R.id.ivCheck1);
        if (rowCheck1 != null && ivCheck1 != null) {
            rowCheck1.setOnClickListener(v -> {
                isCheck1 = !isCheck1;
                ivCheck1.setImageResource(isCheck1 ? R.drawable.ic_check_box_checked : R.drawable.ic_staff_checkbox_unchecked);
            });
        }

        View rowCheck2 = findViewById(R.id.rowCheck2);
        ImageView ivCheck2 = findViewById(R.id.ivCheck2);
        if (rowCheck2 != null && ivCheck2 != null) {
            rowCheck2.setOnClickListener(v -> {
                isCheck2 = !isCheck2;
                ivCheck2.setImageResource(isCheck2 ? R.drawable.ic_check_box_checked : R.drawable.ic_staff_checkbox_unchecked);
            });
        }

        View rowCheck3 = findViewById(R.id.rowCheck3);
        ImageView ivCheck3 = findViewById(R.id.ivCheck3);
        if (rowCheck3 != null && ivCheck3 != null) {
            rowCheck3.setOnClickListener(v -> {
                isCheck3 = !isCheck3;
                ivCheck3.setImageResource(isCheck3 ? R.drawable.ic_check_box_checked : R.drawable.ic_staff_checkbox_unchecked);
            });
        }

        // Cash counting dynamic calculation
        etActualCash = findViewById(R.id.etActualCash);
        TextView tvDifferenceValue = findViewById(R.id.tvDifferenceValue);
        LinearLayout boxDifference = findViewById(R.id.boxDifference);
        if (etActualCash != null && tvDifferenceValue != null && boxDifference != null) {
            etActualCash.setText(ShiftHandoverState.formatMoney(actualCashValue));
            updateDifferenceUi(actualCashValue, state.getCashExpected(), tvDifferenceValue, boxDifference);

            etActualCash.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {}

                @Override
                public void afterTextChanged(Editable s) {
                    String clean = s.toString().replaceAll("[^0-9]", "");
                    if (!clean.isEmpty()) {
                        try {
                            actualCashValue = Long.parseLong(clean);
                            updateDifferenceUi(actualCashValue, state.getCashExpected(), tvDifferenceValue, boxDifference);
                        } catch (Exception ignored) {}
                    }
                }
            });
        }

        // Save draft button
        Button btnSaveDraft = findViewById(R.id.btnSaveDraft);
        if (btnSaveDraft != null) {
            btnSaveDraft.setOnClickListener(v -> {
                syncDraftToStore();
                Toast.makeText(this, "Đã lưu bản nháp bàn giao ca!", Toast.LENGTH_SHORT).show();
                finish();
            });
        }

        // Send handover button -> Proceeds to Step 3: ShiftHandoverConfirmActivity
        Button btnSendHandover = findViewById(R.id.btnSendHandover);
        if (btnSendHandover != null) {
            btnSendHandover.setOnClickListener(v -> {
                if (!isCheck1 || !isCheck2 || !isCheck3) {
                    Toast.makeText(this, "Vui lòng hoàn tất các mục kiểm tra trước khi chuyển sang bước xác nhận.", Toast.LENGTH_SHORT).show();
                    return;
                }
                syncDraftToStore();
                Intent intent = new Intent(ShiftHandoverActivity.this, ShiftHandoverConfirmActivity.class);
                startActivity(intent);
            });
        }
    }

    private void updateDifferenceUi(long actual, long expected, TextView tvDifferenceValue, LinearLayout boxDifference) {
        long diff = actual - expected;
        if (diff == 0) {
            tvDifferenceValue.setText("0đ · Khớp");
            tvDifferenceValue.setTextColor(0xFF047857);
            boxDifference.setBackgroundResource(R.drawable.bg_badge_green_pill);
        } else {
            tvDifferenceValue.setText(ShiftHandoverState.formatSignedMoney(diff) + " · Lệch");
            tvDifferenceValue.setTextColor(0xFFDC2626);
            boxDifference.setBackgroundResource(R.drawable.bg_box_peach_soft);
        }
    }

    private void syncDraftToStore() {
        String receiver = tvReceiverName != null ? tvReceiverName.getText().toString().trim() : "Lan (minh họa)";
        String note = etNote != null ? etNote.getText().toString().trim() : "";
        StaffDataStore.saveHandoverDraft(actualCashValue, receiver, "1 bóng cho thuê", note);
    }
}
