package fpoly.duan1.sporthub_new;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import fpoly.duan1.sporthub_new.helper.StaffDataStore;
import fpoly.duan1.sporthub_new.model.ShiftHandoverState;

public class HandoverHistoryActivity extends AppCompatActivity {

    private TextView tvHistory1Status;
    private TextView tvHistory1Sub;
    private TextView tvHistory1Detail;
    private TextView tvHistory1Amount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_handover_history);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainHandoverHistory), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvHistory1Status = findViewById(R.id.tv_history_1_status);
        tvHistory1Sub = findViewById(R.id.tv_history_1_sub);
        tvHistory1Detail = findViewById(R.id.tv_history_1_detail);
        tvHistory1Amount = findViewById(R.id.tv_history_1_amount);

        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Filter chips
        TextView chipThisWeek = findViewById(R.id.chip_this_week);
        TextView chipThisMonth = findViewById(R.id.chip_this_month);
        TextView chipCustom = findViewById(R.id.chip_custom);

        if (chipThisWeek != null && chipThisMonth != null && chipCustom != null) {
            View.OnClickListener filterListener = v -> {
                chipThisWeek.setBackgroundResource(R.drawable.bg_chip_inactive);
                chipThisWeek.setTextColor(0xFF374151);
                chipThisMonth.setBackgroundResource(R.drawable.bg_chip_inactive);
                chipThisMonth.setTextColor(0xFF374151);
                chipCustom.setBackgroundResource(R.drawable.bg_chip_inactive);
                chipCustom.setTextColor(0xFF374151);

                TextView clicked = (TextView) v;
                clicked.setBackgroundResource(R.drawable.bg_chip_active);
                clicked.setTextColor(0xFFFFFFFF);
                Toast.makeText(this, "Đang lọc dữ liệu: " + clicked.getText(), Toast.LENGTH_SHORT).show();
            };

            chipThisWeek.setOnClickListener(filterListener);
            chipThisMonth.setOnClickListener(filterListener);
            chipCustom.setOnClickListener(filterListener);
        }

        // Card 1: Current shift handover (synced with StaffDataStore)
        View card1 = findViewById(R.id.card_history_1);
        if (card1 != null) {
            card1.setOnClickListener(v -> {
                startActivity(new Intent(this, ShiftHandoverConfirmActivity.class));
            });
        }

        // Card 3: Discrepancy explanation
        View card3 = findViewById(R.id.card_history_3);
        if (card3 != null) {
            card3.setOnClickListener(v -> {
                new AlertDialog.Builder(this)
                        .setTitle("Yêu cầu giải trình ca T6 06/11")
                        .setMessage("Ca sáng 06:00 - 14:00 ngày 06/11/2026\nChênh lệch tiền mặt: -20.000đ\n\nGhi chú chủ sân: Vui lòng kiểm tra lại hóa đơn nước đóng chai và biên lai hoàn cọc.")
                        .setPositiveButton("Gửi giải trình", (dialog, which) -> {
                            Toast.makeText(this, "Đã gửi phản hồi giải trình tới chủ sân", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Đóng", null)
                        .show();
            });
        }

        syncLatestHandoverCard();
    }

    @Override
    protected void onResume() {
        super.onResume();
        syncLatestHandoverCard();
    }

    private void syncLatestHandoverCard() {
        ShiftHandoverState state = StaffDataStore.getShiftHandover();
        String sender = StaffDataStore.getStaffName();
        String receiverShort = state.getReceiverShortName();

        if (tvHistory1Sub != null) {
            tvHistory1Sub.setText(state.getShiftTime() + " · " + sender + " → " + receiverShort);
        }
        if (tvHistory1Detail != null) {
            tvHistory1Detail.setText("Tiền mặt " + ShiftHandoverState.formatMoney(state.getCashActual())
                    + " · CK " + ShiftHandoverState.formatMoney(state.getTransferAmount()));
        }
        if (tvHistory1Amount != null) {
            tvHistory1Amount.setText(ShiftHandoverState.formatMoney(state.getTotalRevenue()));
        }

        if (tvHistory1Status != null) {
            String status = state.getStatus();
            if (ShiftHandoverState.STATUS_CONFIRMED.equals(status)) {
                tvHistory1Status.setText("Đã xác nhận");
                tvHistory1Status.setBackgroundResource(R.drawable.bg_badge_upcoming_pill);
                tvHistory1Status.setTextColor(0xFF15803D);
            } else if (ShiftHandoverState.STATUS_SENT.equals(status)) {
                tvHistory1Status.setText("Chờ " + receiverShort + " xác nhận");
                tvHistory1Status.setBackgroundResource(R.drawable.bg_badge_blue_soft_pill);
                tvHistory1Status.setTextColor(0xFF1D4ED8);
            } else if (ShiftHandoverState.STATUS_DISCREPANCY.equals(status)) {
                tvHistory1Status.setText("Lệch " + ShiftHandoverState.formatSignedMoney(state.getReceiverDiscrepancy()));
                tvHistory1Status.setBackgroundResource(R.drawable.bg_badge_red_pill);
                tvHistory1Status.setTextColor(0xFFDC2626);
            } else {
                tvHistory1Status.setText("Bản nháp · Chưa gửi");
                tvHistory1Status.setBackgroundResource(R.drawable.bg_badge_waiting);
                tvHistory1Status.setTextColor(0xFFB45309);
            }
        }
    }
}
