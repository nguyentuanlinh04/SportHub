package fpoly.duan1.sporthub_new;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.List;

import fpoly.duan1.sporthub_new.helper.FirebaseUserHelper;
import fpoly.duan1.sporthub_new.model.User;

public class AdminAccountFragment extends Fragment {

    private TextView tabRoleCustomer, tabRoleOwner, tabRoleStaff;
    private TextView chipStatusAll, chipStatusActive, chipStatusLocked;
    private EditText edtSearchUser;
    private LinearLayout containerAdminUserCards;

    private int activeRoleTab = 0; // 0 = Khách hàng, 1 = Chủ sân, 2 = Nhân viên
    private int activeStatusChip = 0; // 0 = Tất cả, 1 = Hoạt động, 2 = Đã khóa
    private String searchQuery = "";

    private final List<User> allUsersList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin_account, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupTabListeners();
        setupSearchListener();
        loadLiveUsers();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadLiveUsers();
    }

    private void initViews(View view) {
        tabRoleCustomer = view.findViewById(R.id.tabRoleCustomer);
        tabRoleOwner = view.findViewById(R.id.tabRoleOwner);
        tabRoleStaff = view.findViewById(R.id.tabRoleStaff);

        chipStatusAll = view.findViewById(R.id.chipStatusAll);
        chipStatusActive = view.findViewById(R.id.chipStatusActive);
        chipStatusLocked = view.findViewById(R.id.chipStatusLocked);

        edtSearchUser = view.findViewById(R.id.edtSearchUser);
        containerAdminUserCards = view.findViewById(R.id.containerAdminUserCards);
    }

    private void setupTabListeners() {
        if (tabRoleCustomer != null) tabRoleCustomer.setOnClickListener(v -> selectRoleTab(0));
        if (tabRoleOwner != null) tabRoleOwner.setOnClickListener(v -> selectRoleTab(1));
        if (tabRoleStaff != null) tabRoleStaff.setOnClickListener(v -> selectRoleTab(2));

        if (chipStatusAll != null) chipStatusAll.setOnClickListener(v -> selectStatusChip(0));
        if (chipStatusActive != null) chipStatusActive.setOnClickListener(v -> selectStatusChip(1));
        if (chipStatusLocked != null) chipStatusLocked.setOnClickListener(v -> selectStatusChip(2));
    }

    private void setupSearchListener() {
        if (edtSearchUser != null) {
            edtSearchUser.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    searchQuery = s != null ? s.toString().trim().toLowerCase() : "";
                    filterAndRenderUsers();
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }
    }

    private void loadLiveUsers() {
        FirebaseUserHelper.getLiveAllUsers(new FirebaseUserHelper.OnUsersLoadedListener() {
            @Override
            public void onLoaded(List<User> users) {
                if (isDetached() || getContext() == null) return;
                allUsersList.clear();
                if (users != null && !users.isEmpty()) {
                    allUsersList.addAll(users);
                } else {
                    initSampleUsers();
                }
                filterAndRenderUsers();
            }
        });
    }

    private void initSampleUsers() {
        allUsersList.add(new User("u1", "0903456789", "Anh Tuấn", "123456", User.ROLE_KHACH_HANG, User.STATUS_ACTIVE, System.currentTimeMillis()));
        allUsersList.add(new User("u2", "0977222333", "Chị Hoa", "123456", User.ROLE_KHACH_HANG, User.STATUS_ACTIVE, System.currentTimeMillis()));
        allUsersList.add(new User("u3", "0911223344", "Quân", "123456", User.ROLE_KHACH_HANG, "LOCKED", System.currentTimeMillis()));
        allUsersList.add(new User("u4", "0988776655", "Khang", "123456", User.ROLE_KHACH_HANG, "REJECTED", System.currentTimeMillis()));
        allUsersList.add(new User("u5", "0888888888", "Nguyễn Văn An", "Chusan@123", User.ROLE_CHU_SAN, User.STATUS_ACTIVE, System.currentTimeMillis()));
        allUsersList.add(new User("u6", "0918234567", "Lê Hoàng Nam", "Staff@123", User.ROLE_NHAN_VIEN, User.STATUS_ACTIVE, System.currentTimeMillis()));
    }

    private void selectRoleTab(int index) {
        activeRoleTab = index;

        updateRoleTabUI(tabRoleCustomer, index == 0);
        updateRoleTabUI(tabRoleOwner, index == 1);
        updateRoleTabUI(tabRoleStaff, index == 2);

        filterAndRenderUsers();
    }

    private void updateRoleTabUI(TextView tabView, boolean isSelected) {
        if (tabView == null) return;
        if (isSelected) {
            tabView.setBackgroundResource(R.drawable.bg_card_white);
            tabView.setTextColor(Color.parseColor("#111827"));
            tabView.setTypeface(null, android.graphics.Typeface.BOLD);
            tabView.setElevation(1.0f);
        } else {
            tabView.setBackgroundResource(0);
            tabView.setTextColor(Color.parseColor("#6B7280"));
            tabView.setTypeface(null, android.graphics.Typeface.NORMAL);
            tabView.setElevation(0.0f);
        }
    }

    private void selectStatusChip(int index) {
        activeStatusChip = index;

        updateChipUI(chipStatusAll, index == 0);
        updateChipUI(chipStatusActive, index == 1);
        updateChipUI(chipStatusLocked, index == 2);

        filterAndRenderUsers();
    }

    private void updateChipUI(TextView chipView, boolean isSelected) {
        if (chipView == null) return;
        if (isSelected) {
            chipView.setBackgroundResource(R.drawable.bg_stat_icon_4);
            chipView.setTextColor(Color.WHITE);
            chipView.setTypeface(null, android.graphics.Typeface.BOLD);
        } else {
            chipView.setBackgroundResource(R.drawable.bg_card_white);
            chipView.setTextColor(Color.parseColor("#374151"));
            chipView.setTypeface(null, android.graphics.Typeface.NORMAL);
        }
    }

    private void filterAndRenderUsers() {
        if (containerAdminUserCards == null || getContext() == null) return;
        containerAdminUserCards.removeAllViews();

        String targetRole = User.ROLE_KHACH_HANG;
        if (activeRoleTab == 1) targetRole = User.ROLE_CHU_SAN;
        else if (activeRoleTab == 2) targetRole = User.ROLE_NHAN_VIEN;

        boolean hasItem = false;

        for (User u : allUsersList) {
            String uRole = u.getRole() != null ? u.getRole() : User.ROLE_KHACH_HANG;
            if (!targetRole.equalsIgnoreCase(uRole)) continue;

            String uStatus = u.getStatus() != null ? u.getStatus() : User.STATUS_ACTIVE;
            boolean isActive = User.STATUS_ACTIVE.equalsIgnoreCase(uStatus);

            if (activeStatusChip == 1 && !isActive) continue;
            if (activeStatusChip == 2 && isActive) continue;

            String name = u.getFullName() != null ? u.getFullName() : "";
            String phone = u.getPhoneNumber() != null ? u.getPhoneNumber() : "";

            if (!searchQuery.isEmpty()) {
                if (!name.toLowerCase().contains(searchQuery) && !phone.toLowerCase().contains(searchQuery)) {
                    continue;
                }
            }

            hasItem = true;
            View cardView = getLayoutInflater().inflate(R.layout.item_admin_user_card, containerAdminUserCards, false);

            TextView tvAvatar = cardView.findViewById(R.id.tvUserAvatarCircle);
            TextView tvName = cardView.findViewById(R.id.tvUserName);
            TextView tvSubInfo = cardView.findViewById(R.id.tvUserSubInfo);
            TextView tvStatusBadge = cardView.findViewById(R.id.tvUserStatusBadge);

            if (tvName != null) tvName.setText(name.isEmpty() ? "Người dùng" : name);
            if (tvAvatar != null) {
                String initial = !name.isEmpty() ? String.valueOf(name.charAt(0)).toUpperCase() : "U";
                tvAvatar.setText(initial);
            }

            if (tvSubInfo != null) {
                if (u.getAssignedFacility() != null && !u.getAssignedFacility().isEmpty()) {
                    tvSubInfo.setText(phone + " · " + u.getAssignedFacility());
                } else {
                    tvSubInfo.setText(phone.isEmpty() ? "+84 903 456 789 · Hoạt động" : phone);
                }
            }

            if (tvStatusBadge != null) {
                if (isActive) {
                    tvStatusBadge.setText("Hoạt động");
                    tvStatusBadge.setTextColor(Color.parseColor("#059669"));
                    tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_green);
                } else if (User.STATUS_PENDING.equalsIgnoreCase(uStatus)) {
                    tvStatusBadge.setText("Tạm khóa");
                    tvStatusBadge.setTextColor(Color.parseColor("#B45309"));
                    tvStatusBadge.setBackgroundResource(R.drawable.bg_btn_duyet);
                } else {
                    tvStatusBadge.setText("Đã khóa");
                    tvStatusBadge.setTextColor(Color.parseColor("#DC2626"));
                    tvStatusBadge.setBackgroundResource(R.drawable.bg_btn_xuly);
                }
            }

            cardView.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), AdminUserDetailActivity.class);
                intent.putExtra("USER_NAME", name);
                intent.putExtra("USER_PHONE", phone);
                intent.putExtra("USER_ROLE", uRole);
                intent.putExtra("USER_STATUS", uStatus);
                startActivity(intent);
            });

            containerAdminUserCards.addView(cardView);
        }

        if (!hasItem) {
            TextView tvEmpty = new TextView(getContext());
            tvEmpty.setText("Không tìm thấy tài khoản nào trong mục này.");
            tvEmpty.setTextColor(Color.parseColor("#6B7280"));
            tvEmpty.setTextSize(13);
            tvEmpty.setPadding(0, 32, 0, 32);
            containerAdminUserCards.addView(tvEmpty);
        }
    }
}
