package fpoly.duan1.sporthub_new;

import android.content.Intent;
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

public class StaffSupportActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_staff_support);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainStaffSupport), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        TextView tvSupportFacility = findViewById(R.id.tvSupportFacility);
        if (tvSupportFacility != null) {
            tvSupportFacility.setText(StaffDataStore.getCurrentFacility() + " · Nhân viên");
        }

        Button btnCallOwner = findViewById(R.id.btnCallOwner);
        if (btnCallOwner != null) {
            btnCallOwner.setOnClickListener(v -> {
                Toast.makeText(this, "Đang kết nối cuộc gọi tới Chủ sân (+84 988 888 999)...", Toast.LENGTH_SHORT).show();
            });
        }

        Button btnMessageAdmin = findViewById(R.id.btnMessageAdmin);
        if (btnMessageAdmin != null) {
            btnMessageAdmin.setOnClickListener(v -> {
                Toast.makeText(this, "Đang kết nối tới Trung tâm hỗ trợ Admin SportHub...", Toast.LENGTH_SHORT).show();
            });
        }

        // Quick guides links
        View rowGuideCheckIn = findViewById(R.id.rowGuideCheckIn);
        if (rowGuideCheckIn != null) {
            rowGuideCheckIn.setOnClickListener(v -> {
                startActivity(new Intent(this, CheckInScannerActivity.class));
            });
        }

        View rowGuideChangeTime = findViewById(R.id.rowGuideChangeTime);
        if (rowGuideChangeTime != null) {
            rowGuideChangeTime.setOnClickListener(v -> {
                startActivity(new Intent(this, ChangeTimeCourtActivity.class));
            });
        }

        View rowGuideService = findViewById(R.id.rowGuideService);
        if (rowGuideService != null) {
            rowGuideService.setOnClickListener(v -> {
                startActivity(new Intent(this, OrderDetailsActivity.class));
            });
        }

        View rowGuideReceiveShift = findViewById(R.id.rowGuideReceiveShift);
        if (rowGuideReceiveShift != null) {
            rowGuideReceiveShift.setOnClickListener(v -> {
                startActivity(new Intent(this, ReceiveShiftFundActivity.class));
            });
        }

        View rowGuideHandover = findViewById(R.id.rowGuideHandover);
        if (rowGuideHandover != null) {
            rowGuideHandover.setOnClickListener(v -> {
                startActivity(new Intent(this, ShiftHandoverActivity.class));
            });
        }

        View rowGuideLateIncident = findViewById(R.id.rowGuideLateIncident);
        if (rowGuideLateIncident != null) {
            rowGuideLateIncident.setOnClickListener(v -> {
                startActivity(new Intent(this, CustomerLateActivity.class));
            });
        }
    }
}
