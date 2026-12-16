package fpoly.duan1.sporthub_new;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import fpoly.duan1.sporthub_new.helper.StaffDataStore;

public class StaffEditProfileActivity extends AppCompatActivity {

    private TextView tvAvatarLetter;
    private TextView tvProfileCardName;
    private TextView tvProfileCardPhone;
    private TextView tvStaffCode;
    private EditText etDisplayName;
    private EditText etEmail;
    private EditText etPhone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_staff_edit_profile);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainEditProfile), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Views
        tvAvatarLetter = findViewById(R.id.tvAvatarLetter);
        tvProfileCardName = findViewById(R.id.tvProfileCardName);
        tvProfileCardPhone = findViewById(R.id.tvProfileCardPhone);
        tvStaffCode = findViewById(R.id.tvStaffCode);
        etDisplayName = findViewById(R.id.etDisplayName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);

        // Populate current profile data from StaffDataStore
        loadProfileData();

        // Live preview when typing name
        if (etDisplayName != null) {
            etDisplayName.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    String name = s.toString().trim();
                    if (tvProfileCardName != null) {
                        tvProfileCardName.setText(!name.isEmpty() ? name : "Tên nhân viên");
                    }
                    if (tvAvatarLetter != null) {
                        if (!name.isEmpty()) {
                            String[] parts = name.split(" ");
                            String lastWord = parts[parts.length - 1];
                            tvAvatarLetter.setText(!lastWord.isEmpty() ? lastWord.substring(0, 1).toUpperCase() : "M");
                        } else {
                            tvAvatarLetter.setText("M");
                        }
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        Button btnCancel = findViewById(R.id.btnCancel);
        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> finish());
        }

        Button btnSave = findViewById(R.id.btnSave);
        if (btnSave != null) {
            btnSave.setOnClickListener(v -> {
                String newName = etDisplayName != null ? etDisplayName.getText().toString().trim() : "";
                if (newName.isEmpty()) {
                    Toast.makeText(this, "Vui lòng nhập tên hiển thị", Toast.LENGTH_SHORT).show();
                    return;
                }
                String newPhone = etPhone != null ? etPhone.getText().toString().trim() : StaffDataStore.getStaffPhone();
                String newEmail = etEmail != null ? etEmail.getText().toString().trim() : "";

                // Synchronize profile updates to StaffDataStore
                StaffDataStore.updateStaffProfile(newName, newPhone, newEmail);

                Toast.makeText(this, "Đã lưu thay đổi hồ sơ thành công!", Toast.LENGTH_SHORT).show();
                finish();
            });
        }

        View tvChangePhone = findViewById(R.id.tvChangePhone);
        if (tvChangePhone != null) {
            tvChangePhone.setOnClickListener(v -> {
                EditText input = new EditText(this);
                input.setHint("Nhập số điện thoại mới (VD: 0987654321)");
                input.setPadding(40, 30, 40, 30);

                new AlertDialog.Builder(this)
                        .setTitle("Đổi số điện thoại")
                        .setMessage("Hệ thống sẽ gửi mã xác minh OTP đến số điện thoại mới.")
                        .setView(input)
                        .setPositiveButton("Cập nhật", (dialog, which) -> {
                            String newPhone = input.getText().toString().trim();
                            if (!newPhone.isEmpty()) {
                                if (etPhone != null) etPhone.setText(newPhone);
                                if (tvProfileCardPhone != null) tvProfileCardPhone.setText(newPhone);
                                Toast.makeText(this, "Đã cập nhật số điện thoại mới", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(this, "Vui lòng nhập số điện thoại hợp lệ", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("Hủy", null)
                        .show();
            });
        }

        View cardSecurity = findViewById(R.id.cardSecurity);
        if (cardSecurity != null) {
            cardSecurity.setOnClickListener(v -> {
                Intent intent = new Intent(this, ResetPasswordActivity.class);
                startActivity(intent);
            });
        }
    }

    private void loadProfileData() {
        if (etDisplayName != null) {
            etDisplayName.setText(StaffDataStore.getStaffName());
        }
        if (etPhone != null) {
            etPhone.setText(StaffDataStore.getStaffPhone());
        }
        if (etEmail != null) {
            etEmail.setText(StaffDataStore.getStaffEmail());
        }
        if (tvProfileCardName != null) {
            tvProfileCardName.setText(StaffDataStore.getStaffName());
        }
        if (tvProfileCardPhone != null) {
            tvProfileCardPhone.setText(StaffDataStore.getStaffPhone());
        }
        if (tvAvatarLetter != null) {
            tvAvatarLetter.setText(StaffDataStore.getStaffAvatarInitial());
        }
        if (tvStaffCode != null) {
            tvStaffCode.setText(StaffDataStore.getStaffCode() + " · Mã minh họa");
        }
    }
}
