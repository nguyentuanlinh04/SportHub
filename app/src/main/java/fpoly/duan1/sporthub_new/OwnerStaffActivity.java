package fpoly.duan1.sporthub_new;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import fpoly.duan1.sporthub_new.helper.OwnerBottomNavHelper;

public class OwnerStaffActivity extends AppCompatActivity {

    private String currentComplexName = "Cụm Sân Thăng Long";
    private boolean isHungLocked = false;
    private boolean isThaoLocked = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_owner_staff);

        OwnerBottomNavHelper.applyInsetsAndDisableTransitions(this, R.id.mainOwnerStaff);

        initViews();
        setupStaffActions();
        setupBottomNav();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadLiveStaffFromFirebase();
    }

    private final java.util.Set<String> addedPhoneSet = new java.util.HashSet<>();

    private void loadLiveStaffFromFirebase() {
        fpoly.duan1.sporthub_new.helper.FirebaseUserHelper.getLiveAllUsers(users -> {
            if (isFinishing() || isDestroyed()) return;
            if (users != null && !users.isEmpty()) {
                for (fpoly.duan1.sporthub_new.model.User u : users) {
                    if (fpoly.duan1.sporthub_new.model.User.ROLE_NHAN_VIEN.equalsIgnoreCase(u.getRole())) {
                        String phone = u.getPhoneNumber() != null ? u.getPhoneNumber() : "";
                        if (!phone.equals("0911111111") && !phone.equals("0922222222") && !phone.equals("0933333333")) {
                            String name = u.getFullName() != null && !u.getFullName().isEmpty() ? u.getFullName() : "Nhân viên";
                            String facility = u.getAssignedFacility() != null && !u.getAssignedFacility().isEmpty() ? u.getAssignedFacility() : "Toàn hệ thống";
                            addNewStaffCardIfNotExist(name, phone, facility);
                        }
                    }
                }
            }
        });
    }

    private void addNewStaffCardIfNotExist(String name, String phone, String role) {
        if (addedPhoneSet.contains(phone)) return;
        addedPhoneSet.add(phone);
        addNewStaffCard(name, phone, role);
    }

    private void initViews() {
        String passedComplex = getIntent().getStringExtra("COMPLEX_NAME");
        if (passedComplex != null && !passedComplex.isEmpty()) {
            currentComplexName = passedComplex;
        }

        updateStaffHeaderSubtitle();

        TextView tvSub = findViewById(R.id.tvStaffHeaderSubtitle);
        if (tvSub != null) {
            tvSub.setOnClickListener(v -> showComplexSwitcherDialog());
        }

        View btnBack = findViewById(R.id.btnBackStaff);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        View badgeRoleStaff = findViewById(R.id.badgeRoleStaff);
        if (badgeRoleStaff != null) {
            badgeRoleStaff.setOnClickListener(v -> {
                Intent intent = new Intent(OwnerStaffActivity.this, OwnerProfileActivity.class);
                OwnerBottomNavHelper.startActivityNoAnim(OwnerStaffActivity.this, intent);
            });
        }
    }

    private void updateStaffHeaderSubtitle() {
        TextView tvSub = findViewById(R.id.tvStaffHeaderSubtitle);
        if (tvSub != null) {
            if (currentComplexName.contains("Tất cả") || currentComplexName.contains("Toàn hệ thống")) {
                tvSub.setText("Tất cả các sân · Toàn hệ thống (3 cơ sở) ▾");
            } else if (currentComplexName.contains("Mai Dịch")) {
                tvSub.setText("Cụm sân Mai Dịch · 4 sân ▾");
            } else if (currentComplexName.contains("Riverside")) {
                tvSub.setText("Cụm sân Riverside · 0 sân ▾");
            } else {
                tvSub.setText("Cụm sân Thăng Long · 5 sân ▾");
            }
        }
    }

    private void showComplexSwitcherDialog() {
        java.util.List<String> optionsList = fpoly.duan1.sporthub_new.helper.OwnerComplexManager.getInstance().getAllComplexOptionsForSwitcher();
        String[] options = optionsList.toArray(new String[0]);
        new AlertDialog.Builder(this)
                .setTitle("Chọn cụm sân xem nhân sự")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        currentComplexName = "Tất cả các sân";
                    } else {
                        String selected = options[which];
                        currentComplexName = selected.replace("⚽ ", "").replaceAll(" \\(.*\\)", "").trim();
                    }
                    updateStaffHeaderSubtitle();
                    Toast.makeText(this, "Đã chuyển sang nhân sự: " + currentComplexName, Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void setupStaffActions() {
        View btnAdd = findViewById(R.id.btnAddStaff);
        if (btnAdd != null) {
            btnAdd.setOnClickListener(v -> showAddStaffDialog());
        }

        // --- CA SÁNG: NGUYỄN VĂN SÁNG ---
        setupStaffCardListeners(R.id.btnPermSang, R.id.tvRoleSang, R.id.tvRevenueSang, R.id.btnLockSang, R.id.tvStatusSang, R.id.btnDeleteSang, R.id.cardStaffSang, R.id.btnChangePassSang, "Nguyễn Văn Sáng", "0911 111 111", "Quản lý ca sáng (06:00 - 14:00)");

        // --- CA CHIỀU: TRẦN THỊ CHIỀU ---
        setupStaffCardListeners(R.id.btnPermChieu, R.id.tvRoleChieu, R.id.tvRevenueChieu, R.id.btnLockChieu, R.id.tvStatusChieu, R.id.btnDeleteChieu, R.id.cardStaffChieu, R.id.btnChangePassChieu, "Trần Thị Chiều", "0922 222 222", "Quản lý ca chiều (14:00 - 22:00)");

        // --- CA TỐI: LÊ HOÀNG TỐI ---
        setupStaffCardListeners(R.id.btnPermToi, R.id.tvRoleToi, R.id.tvRevenueToi, R.id.btnLockToi, R.id.tvStatusToi, R.id.btnDeleteToi, R.id.cardStaffToi, R.id.btnChangePassToi, "Lê Hoàng Tối", "0933 333 333", "Quản lý ca tối (22:00 - 06:00)");
    }

    private void setupStaffCardListeners(int btnPermId, int tvRoleId, int tvRevId, int btnLockId, int tvStatusId, int btnDelId, int cardId, int btnPassId, String name, String phone, String defaultRole) {
        View btnPerm = findViewById(btnPermId);
        TextView tvRole = findViewById(tvRoleId);
        TextView tvRevenue = findViewById(tvRevId);
        if (btnPerm != null) {
            btnPerm.setOnClickListener(v ->
                    showPermissionDialog(name, tvRole != null ? tvRole.getText().toString() : defaultRole, tvRevenue)
            );
        }

        TextView btnLock = findViewById(btnLockId);
        TextView tvStatus = findViewById(tvStatusId);
        final boolean[] isLocked = {false};
        if (btnLock != null) {
            btnLock.setOnClickListener(v -> {
                isLocked[0] = !isLocked[0];
                if (isLocked[0]) {
                    if (tvStatus != null) {
                        tvStatus.setText("Đã khóa");
                        tvStatus.setBackgroundResource(R.drawable.bg_owner_status_paused);
                        tvStatus.setTextColor(Color.parseColor("#991B1B"));
                    }
                    btnLock.setText("Mở khóa");
                    Toast.makeText(this, "Đã khóa tài khoản nhân viên " + name + "!", Toast.LENGTH_SHORT).show();
                } else {
                    if (tvStatus != null) {
                        tvStatus.setText("Hoạt động");
                        tvStatus.setBackgroundResource(R.drawable.bg_owner_status_active);
                        tvStatus.setTextColor(Color.parseColor("#166534"));
                    }
                    btnLock.setText("Khóa");
                    Toast.makeText(this, "Đã mở khóa tài khoản nhân viên " + name + "!", Toast.LENGTH_SHORT).show();
                }
            });
        }

        View btnDelete = findViewById(btnDelId);
        if (btnDelete != null) {
            btnDelete.setOnClickListener(v -> confirmDeleteStaff(name, findViewById(cardId)));
        }

        View btnChangePass = findViewById(btnPassId);
        if (btnChangePass != null) {
            btnChangePass.setOnClickListener(v -> showChangePasswordDialog(name, phone));
        }
    }

    private void confirmDeleteStaff(String staffName, View cardView) {
        new AlertDialog.Builder(this)
                .setTitle("Thu hồi tài khoản")
                .setMessage("Bạn có chắc chắn muốn thu hồi tài khoản của \"" + staffName + "\" không?\n\nNhân viên sẽ mất toàn bộ quyền truy cập vào hệ thống.")
                .setPositiveButton("Thu hồi ngay", (dialog, which) -> {
                    if (cardView != null) {
                        cardView.setVisibility(View.GONE);
                    }
                    Toast.makeText(this, "Đã thu hồi tài khoản \"" + staffName + "\" thành công!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void showChangePasswordDialog(String staffName, String phone) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_change_staff_password, null);
        dialog.setContentView(dialogView);

        TextView tvTitle = dialogView.findViewById(R.id.tvDialogChangePassTitle);
        TextView tvSub = dialogView.findViewById(R.id.tvDialogChangePassSubtitle);
        if (tvTitle != null) {
            tvTitle.setText("Đổi mật khẩu: " + staffName);
        }
        if (tvSub != null && phone != null && !phone.isEmpty()) {
            tvSub.setText("Tài khoản: " + phone + " · Nhập mật khẩu mới");
        }

        EditText edtNewPass = dialogView.findViewById(R.id.edtNewStaffPassword);
        EditText edtConfirmPass = dialogView.findViewById(R.id.edtConfirmStaffPassword);

        dialogView.findViewById(R.id.btnCloseChangePass).setOnClickListener(v -> dialog.dismiss());
        dialogView.findViewById(R.id.btnSubmitChangePass).setOnClickListener(v -> {
            String newPass = edtNewPass != null ? edtNewPass.getText().toString().trim() : "";
            String confirmPass = edtConfirmPass != null ? edtConfirmPass.getText().toString().trim() : "";

            if (newPass.isEmpty()) {
                if (edtNewPass != null) edtNewPass.setError("Vui lòng nhập mật khẩu mới");
                return;
            }
            if (newPass.length() < 6) {
                if (edtNewPass != null) edtNewPass.setError("Mật khẩu phải có ít nhất 6 ký tự");
                return;
            }
            if (!newPass.equals(confirmPass)) {
                if (edtConfirmPass != null) edtConfirmPass.setError("Mật khẩu xác nhận không trùng khớp");
                return;
            }

            Toast.makeText(this, "Đã đổi mật khẩu thành công cho nhân viên " + staffName + "!", Toast.LENGTH_LONG).show();
            dialog.dismiss();
        });

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setGravity(Gravity.BOTTOM);
        }
        dialog.show();
    }

    private void showAddStaffDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_staff, null);
        dialog.setContentView(dialogView);

        EditText edtName = dialogView.findViewById(R.id.edtAddStaffName);
        EditText edtPhone = dialogView.findViewById(R.id.edtAddStaffPhone);
        EditText edtPassword = dialogView.findViewById(R.id.edtAddStaffPassword);
        TextView tvBranch = dialogView.findViewById(R.id.tvAddStaffBranch);

        if (tvBranch != null) {
            tvBranch.setText(currentComplexName);
            View layoutBranch = dialogView.findViewById(R.id.layoutAddStaffBranch);
            if (layoutBranch != null) {
                layoutBranch.setOnClickListener(v -> {
                    fpoly.duan1.sporthub_new.helper.FirebaseComplexHelper.getLiveOwnerComplexes("0888888888", complexes -> {
                        if (isFinishing() || isDestroyed()) return;
                        java.util.List<String> branchesList = new java.util.ArrayList<>();
                        if (complexes != null && !complexes.isEmpty()) {
                            for (fpoly.duan1.sporthub_new.model.OwnerComplex c : complexes) {
                                if (c.getName() != null && !branchesList.contains(c.getName())) {
                                    branchesList.add(c.getName());
                                }
                            }
                        }
                        if (!branchesList.contains("Toàn hệ thống")) {
                            branchesList.add("Toàn hệ thống");
                        }
                        String[] branches = branchesList.toArray(new String[0]);
                        new AlertDialog.Builder(OwnerStaffActivity.this)
                                .setTitle("Chọn nhánh hoạt động (Realtime)")
                                .setItems(branches, (d, which) -> tvBranch.setText(branches[which]))
                                .show();
                    });
                });
            }
        }

        dialogView.findViewById(R.id.btnCloseAddStaff).setOnClickListener(v -> dialog.dismiss());
        dialogView.findViewById(R.id.btnSubmitAddStaff).setOnClickListener(v -> {
            String name = edtName != null ? edtName.getText().toString().trim() : "";
            String phone = edtPhone != null ? edtPhone.getText().toString().trim() : "";
            String password = edtPassword != null ? edtPassword.getText().toString().trim() : "";
            String branch = tvBranch != null ? tvBranch.getText().toString().trim() : currentComplexName;

            if (name.isEmpty()) {
                if (edtName != null) edtName.setError("Vui lòng nhập họ và tên nhân viên");
                return;
            }
            if (phone.isEmpty()) {
                if (edtPhone != null) edtPhone.setError("Vui lòng nhập số điện thoại đăng nhập");
                return;
            }
            if (password.isEmpty()) {
                if (edtPassword != null) edtPassword.setError("Vui lòng nhập mật khẩu");
                return;
            }
            if (password.length() < 6) {
                if (edtPassword != null) edtPassword.setError("Mật khẩu phải có tối thiểu 6 ký tự");
                return;
            }

            // Tạo tài khoản Nhân Viên chuẩn với Role = ROLE_NHAN_VIEN
            String userId = "user_staff_" + System.currentTimeMillis();
            fpoly.duan1.sporthub_new.model.User staffUser = new fpoly.duan1.sporthub_new.model.User(
                    userId,
                    phone,
                    name,
                    password,
                    fpoly.duan1.sporthub_new.model.User.ROLE_NHAN_VIEN,
                    fpoly.duan1.sporthub_new.model.User.STATUS_ACTIVE,
                    System.currentTimeMillis()
            );
            staffUser.setAssignedFacility(branch);

            // Đẩy tài khoản lên Firebase Realtime Database & Firestore
            fpoly.duan1.sporthub_new.helper.FirebaseUserHelper.registerUser(OwnerStaffActivity.this, staffUser, new fpoly.duan1.sporthub_new.helper.FirebaseUserHelper.OnUserActionListener() {
                @Override
                public void onSuccess(String message) {
                    Toast.makeText(OwnerStaffActivity.this, "Đã gán role Nhân viên & đẩy tài khoản \"" + name + "\" lên Firebase!", Toast.LENGTH_LONG).show();
                    addNewStaffCard(name, phone, branch);
                    dialog.dismiss();
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(OwnerStaffActivity.this, "Lỗi tạo tài khoản: " + error, Toast.LENGTH_SHORT).show();
                }
            });
        });

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setGravity(Gravity.BOTTOM);
        }
        dialog.show();
    }

    private void addNewStaffCard(String name, String phone, String role) {
        android.widget.LinearLayout container = findViewById(R.id.layoutStaffListContainer);
        if (container == null) return;

        View newCard = getLayoutInflater().inflate(R.layout.item_staff_card, container, false);

        TextView tvAvatar = newCard.findViewById(R.id.tvStaffAvatar);
        TextView tvName = newCard.findViewById(R.id.tvStaffName);
        TextView tvRole = newCard.findViewById(R.id.tvStaffRole);
        TextView tvStatus = newCard.findViewById(R.id.tvStaffStatus);
        TextView tvPhone = newCard.findViewById(R.id.tvStaffPhone);
        TextView tvRevenue = newCard.findViewById(R.id.tvStaffRevenueStatus);

        TextView btnPerm = newCard.findViewById(R.id.btnStaffPerm);
        TextView btnLock = newCard.findViewById(R.id.btnStaffLock);
        TextView btnDelete = newCard.findViewById(R.id.btnStaffDelete);
        TextView btnChangePass = newCard.findViewById(R.id.btnStaffChangePass);

        if (tvName != null) tvName.setText(name);
        if (tvRole != null) tvRole.setText(role);
        if (tvPhone != null) tvPhone.setText(phone);
        if (tvAvatar != null) {
            String[] parts = name.trim().split("\\s+");
            String initials = parts.length > 1 ? ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)) : name.substring(0, Math.min(2, name.length()));
            tvAvatar.setText(initials.toUpperCase());
        }

        final boolean[] isLocked = {false};
        if (btnLock != null) {
            btnLock.setOnClickListener(v -> {
                isLocked[0] = !isLocked[0];
                if (isLocked[0]) {
                    if (tvStatus != null) {
                        tvStatus.setText("Đã khóa");
                        tvStatus.setBackgroundResource(R.drawable.bg_owner_status_paused);
                        tvStatus.setTextColor(Color.parseColor("#991B1B"));
                    }
                    btnLock.setText("Mở khóa");
                    Toast.makeText(this, "Đã khóa tài khoản nhân viên " + name + "!", Toast.LENGTH_SHORT).show();
                } else {
                    if (tvStatus != null) {
                        tvStatus.setText("Hoạt động");
                        tvStatus.setBackgroundResource(R.drawable.bg_owner_status_active);
                        tvStatus.setTextColor(Color.parseColor("#166534"));
                    }
                    btnLock.setText("Khóa");
                    Toast.makeText(this, "Đã mở khóa tài khoản nhân viên " + name + "!", Toast.LENGTH_SHORT).show();
                }
            });
        }

        if (btnDelete != null) {
            btnDelete.setOnClickListener(v -> confirmDeleteStaff(name, newCard));
        }

        if (btnPerm != null) {
            btnPerm.setOnClickListener(v -> showPermissionDialog(name, role, tvRevenue));
        }

        if (btnChangePass != null) {
            btnChangePass.setOnClickListener(v -> showChangePasswordDialog(name, phone));
        }

        container.addView(newCard);
    }

    private void showPermissionDialog(String staffName, String role, TextView tvRevenueStatus) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_permission_staff, null);
        dialog.setContentView(dialogView);

        TextView tvName = dialogView.findViewById(R.id.tvStaffPermName);
        if (tvName != null) {
            tvName.setText("Phân quyền: " + staffName);
        }
        TextView tvRole = dialogView.findViewById(R.id.tvStaffPermRole);
        if (tvRole != null) {
            tvRole.setText(role);
        }

        com.google.android.material.materialswitch.MaterialSwitch swRevenue = dialogView.findViewById(R.id.swPermRevenue);
        if (swRevenue != null && tvRevenueStatus != null) {
            swRevenue.setChecked("Cho phép".equals(tvRevenueStatus.getText().toString()));
        }

        View btnPermResetPassword = dialogView.findViewById(R.id.btnPermResetPassword);
        if (btnPermResetPassword != null) {
            btnPermResetPassword.setOnClickListener(v -> showChangePasswordDialog(staffName, ""));
        }

        dialogView.findViewById(R.id.btnCloseStaffPerm).setOnClickListener(v -> dialog.dismiss());
        dialogView.findViewById(R.id.btnSaveStaffPerm).setOnClickListener(v -> {
            if (swRevenue != null && tvRevenueStatus != null) {
                if (swRevenue.isChecked()) {
                    tvRevenueStatus.setText("Cho phép");
                    tvRevenueStatus.setTextColor(Color.parseColor("#166534"));
                } else {
                    tvRevenueStatus.setText("Đã ẩn");
                    tvRevenueStatus.setTextColor(Color.parseColor("#DC2626"));
                }
            }
            Toast.makeText(this, "Đã cập nhật phân quyền cho " + staffName + " thành công!", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setGravity(Gravity.BOTTOM);
        }
        dialog.show();
    }

    private void setupBottomNav() {
        OwnerBottomNavHelper.setup(this, OwnerBottomNavHelper.TAB_STAFF, () -> currentComplexName);
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(0, 0);
    }
}
