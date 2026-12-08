package fpoly.duan1.sporthub_new;

import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import fpoly.duan1.sporthub_new.helper.StaffDataStore;

public class ReceiveShiftFundActivity extends AppCompatActivity {

    private TextView chipExchangeSmall;
    private TextView chipSubmitToOwner;
    private TextView chipSupplementFund;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_receive_shift_fund);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainReceiveShiftFund), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        TextView tvFundShiftSubtitle = findViewById(R.id.tvFundShiftSubtitle);
        if (tvFundShiftSubtitle != null) {
            tvFundShiftSubtitle.setText("Ca chiều 14:00 – 22:00 · " + StaffDataStore.getCurrentFacility());
        }

        chipExchangeSmall = findViewById(R.id.chipExchangeSmall);
        chipSubmitToOwner = findViewById(R.id.chipSubmitToOwner);
        chipSupplementFund = findViewById(R.id.chipSupplementFund);

        if (chipExchangeSmall != null) {
            chipExchangeSmall.setOnClickListener(v -> selectFundOption(1));
        }
        if (chipSubmitToOwner != null) {
            chipSubmitToOwner.setOnClickListener(v -> selectFundOption(2));
        }
        if (chipSupplementFund != null) {
            chipSupplementFund.setOnClickListener(v -> selectFundOption(3));
        }

        Button btnSaveDraftFund = findViewById(R.id.btnSaveDraftFund);
        if (btnSaveDraftFund != null) {
            btnSaveDraftFund.setOnClickListener(v -> {
                Toast.makeText(this, "Đã lưu bản nháp đếm quỹ thành công!", Toast.LENGTH_SHORT).show();
                finish();
            });
        }

        Button btnConfirmReceiveShift = findViewById(R.id.btnConfirmReceiveShift);
        if (btnConfirmReceiveShift != null) {
            btnConfirmReceiveShift.setOnClickListener(v -> {
                new AlertDialog.Builder(this)
                        .setTitle("Xác nhận nhận ca")
                        .setMessage("Tổng tiền mặt đếm đầu ca: 500.000đ\nChênh lệch: 0đ (Khớp sổ sách)\n\nBạn có chắc chắn muốn xác nhận nhận ca?")
                        .setPositiveButton("Xác nhận", (dialog, which) -> {
                            Toast.makeText(this, "Xác nhận nhận ca thành công! Quỹ đầu ca: 500.000đ.", Toast.LENGTH_LONG).show();
                            finish();
                        })
                        .setNegativeButton("Hủy", null)
                        .show();
            });
        }
    }

    private void selectFundOption(int option) {
        resetChip(chipExchangeSmall);
        resetChip(chipSubmitToOwner);
        resetChip(chipSupplementFund);

        if (option == 1) {
            activateChip(chipExchangeSmall);
        } else if (option == 2) {
            activateChip(chipSubmitToOwner);
        } else if (option == 3) {
            activateChip(chipSupplementFund);
        }
    }

    private void resetChip(TextView chip) {
        if (chip != null) {
            chip.setBackgroundResource(R.drawable.bg_btn_option_unselected);
            chip.setTextColor(Color.parseColor("#374151"));
        }
    }

    private void activateChip(TextView chip) {
        if (chip != null) {
            chip.setBackgroundResource(R.drawable.bg_btn_option_selected);
            chip.setTextColor(Color.WHITE);
        }
    }
}
