package fpoly.duan1.sporthub_new;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;

import fpoly.duan1.sporthub_new.helper.FirebaseUserHelper;
import fpoly.duan1.sporthub_new.model.User;

public class AdminOwnerAuditActivity extends AppCompatActivity {

    private TextView tvAuditOwnerName;
    private TextView tvAuditSubmissionDate;
    private TextView tvAuditStatusBadge;
    private TextView tvAuditRoleBadge;

    private TextView tvAuditFullName;
    private TextView tvAuditPhone;
    private TextView tvAuditCccd;
    private TextView tvAuditAddress;

    private TextView tvAuditBusinessName;
    private TextView tvAuditTaxCode;

    private Button btnApproveAndActivate;
    private Button btnRejectAccount;

    private User targetUser;
    private String userId;
    private String phone;
    private String ownerName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_owner_audit);

        initViews();
        extractIntentData();
        setupListeners();
    }

    private void initViews() {
        View btnBackHeader = findViewById(R.id.btnBackAuditHeader);
        if (btnBackHeader != null) {
            btnBackHeader.setOnClickListener(v -> finish());
        }

        tvAuditOwnerName = findViewById(R.id.tvAuditOwnerName);
        tvAuditSubmissionDate = findViewById(R.id.tvAuditSubmissionDate);
        tvAuditStatusBadge = findViewById(R.id.tvAuditStatusBadge);
        tvAuditRoleBadge = findViewById(R.id.tvAuditRoleBadge);

        tvAuditFullName = findViewById(R.id.tvAuditFullName);
        tvAuditPhone = findViewById(R.id.tvAuditPhone);
        tvAuditCccd = findViewById(R.id.tvAuditCccd);
        tvAuditAddress = findViewById(R.id.tvAuditAddress);

        tvAuditBusinessName = findViewById(R.id.tvAuditBusinessName);
        tvAuditTaxCode = findViewById(R.id.tvAuditTaxCode);

        btnApproveAndActivate = findViewById(R.id.btnApproveAndActivate);
        btnRejectAccount = findViewById(R.id.btnRejectAccount);
    }

    private void extractIntentData() {
        Intent intent = getIntent();
        if (intent != null) {
            if (intent.hasExtra("AUDIT_USER_DATA")) {
                targetUser = (User) intent.getSerializableExtra("AUDIT_USER_DATA");
            }
            ownerName = intent.getStringExtra("OWNER_NAME");
            userId = intent.getStringExtra("OWNER_ID");
            phone = intent.getStringExtra("OWNER_PHONE");
        }

        if (targetUser != null) {
            bindUserData(targetUser);
        } else if (ownerName != null && !ownerName.isEmpty()) {
            bindFallbackName(ownerName, userId, phone);
        } else {
            bindFallbackName("Nguyễn Văn An", "user_1", "0888888888");
        }
    }

    private void bindUserData(User user) {
        this.userId = user.getUserId();
        this.phone = user.getPhoneNumber();
        this.ownerName = user.getFullName();

        if (tvAuditOwnerName != null) tvAuditOwnerName.setText(user.getFullName());

        String dateStr = "Gửi 08/11/2026";
        if (user.getCreatedAt() > 0) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault());
                dateStr = "Gửi " + sdf.format(new java.util.Date(user.getCreatedAt()));
            } catch (Exception ignored) {}
        }
        if (tvAuditSubmissionDate != null) tvAuditSubmissionDate.setText(dateStr);

        updateStatusBadge(user.getStatus());

        if (tvAuditFullName != null) {
            tvAuditFullName.setText(user.getFullName() != null && !user.getFullName().isEmpty() ? user.getFullName() : "Chưa có dữ liệu mẫu");
        }
        if (tvAuditPhone != null) {
            tvAuditPhone.setText(user.getPhoneNumber() != null && !user.getPhoneNumber().isEmpty() ? user.getPhoneNumber() : "Chưa có dữ liệu mẫu");
        }
        if (tvAuditCccd != null) {
            tvAuditCccd.setText(user.getCccd() != null && !user.getCccd().isEmpty() ? user.getCccd() : "Chưa có dữ liệu mẫu");
        }
        if (tvAuditAddress != null) {
            tvAuditAddress.setText(user.getAddress() != null && !user.getAddress().isEmpty() ? user.getAddress() : "Chưa có dữ liệu mẫu");
        }
        if (tvAuditBusinessName != null) {
            tvAuditBusinessName.setText(user.getBusinessName() != null && !user.getBusinessName().isEmpty() ? user.getBusinessName() : "Chưa có dữ liệu mẫu");
        }
        if (tvAuditTaxCode != null) {
            tvAuditTaxCode.setText(user.getTaxCode() != null && !user.getTaxCode().isEmpty() ? user.getTaxCode() : "0101234567");
        }
    }

    private void bindFallbackName(String name, String id, String phoneNum) {
        if (tvAuditOwnerName != null) tvAuditOwnerName.setText(name);
        if (tvAuditFullName != null) tvAuditFullName.setText(name);
        if (tvAuditPhone != null) tvAuditPhone.setText(phoneNum != null && !phoneNum.isEmpty() ? phoneNum : "0888888888");
        if (tvAuditCccd != null) tvAuditCccd.setText("001202009999");
        if (tvAuditAddress != null) tvAuditAddress.setText("152 Hoàng Quốc Việt, Cầu Giấy, Hà Nội");
        if (tvAuditBusinessName != null) tvAuditBusinessName.setText("Hệ thống Sân bóng SportHub");
        if (tvAuditTaxCode != null) tvAuditTaxCode.setText("0101234567");
        updateStatusBadge(User.STATUS_PENDING);
    }

    private void updateStatusBadge(String status) {
        if (tvAuditStatusBadge == null) return;

        if (User.STATUS_ACTIVE.equalsIgnoreCase(status)) {
            tvAuditStatusBadge.setText("Đã duyệt");
            tvAuditStatusBadge.setTextColor(Color.parseColor("#15803D"));
            tvAuditStatusBadge.setBackgroundResource(R.drawable.bg_badge_lime_pill);
        } else if ("REJECTED".equalsIgnoreCase(status)) {
            tvAuditStatusBadge.setText("Từ chối");
            tvAuditStatusBadge.setTextColor(Color.parseColor("#B91C1C"));
            tvAuditStatusBadge.setBackgroundResource(R.drawable.bg_badge_busy);
        } else {
            tvAuditStatusBadge.setText("Chờ duyệt");
            tvAuditStatusBadge.setTextColor(Color.parseColor("#B45309"));
            tvAuditStatusBadge.setBackgroundResource(R.drawable.bg_btn_duyet);
        }
    }

    private void setupListeners() {
        if (btnApproveAndActivate != null) {
            btnApproveAndActivate.setOnClickListener(v -> {
                String targetId = userId != null && !userId.isEmpty() ? userId : "chusan_default";
                FirebaseUserHelper.updateUserStatus(this, targetId, phone, User.STATUS_ACTIVE, new FirebaseUserHelper.OnUserActionListener() {
                    @Override
                    public void onSuccess(String message) {
                        Toast.makeText(AdminOwnerAuditActivity.this, "Đã duyệt và kích hoạt tài khoản \"" + (ownerName != null ? ownerName : "Chủ sân") + "\" thành công! 🎉", Toast.LENGTH_LONG).show();
                        finish();
                    }

                    @Override
                    public void onError(String error) {
                        Toast.makeText(AdminOwnerAuditActivity.this, "Lỗi: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
            });
        }

        if (btnRejectAccount != null) {
            btnRejectAccount.setOnClickListener(v -> {
                String targetId = userId != null && !userId.isEmpty() ? userId : "chusan_default";
                FirebaseUserHelper.updateUserStatus(this, targetId, phone, "REJECTED", new FirebaseUserHelper.OnUserActionListener() {
                    @Override
                    public void onSuccess(String message) {
                        Toast.makeText(AdminOwnerAuditActivity.this, "Đã từ chối tài khoản \"" + (ownerName != null ? ownerName : "Chủ sân") + "\"!", Toast.LENGTH_LONG).show();
                        finish();
                    }

                    @Override
                    public void onError(String error) {
                        Toast.makeText(AdminOwnerAuditActivity.this, "Lỗi: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
            });
        }
    }
}
