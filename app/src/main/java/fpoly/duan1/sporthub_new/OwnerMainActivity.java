package fpoly.duan1.sporthub_new;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import fpoly.duan1.sporthub_new.helper.OwnerBottomNavHelper;
import fpoly.duan1.sporthub_new.helper.OwnerComplexManager;
import fpoly.duan1.sporthub_new.helper.OwnerImageHelper;
import fpoly.duan1.sporthub_new.helper.FirebaseComplexHelper;
import fpoly.duan1.sporthub_new.model.OwnerComplex;

public class OwnerMainActivity extends AppCompatActivity {

    private TextView chipFilterAll;
    private TextView chipFilterActive;
    private TextView chipFilterPaused;

    private TextView tvTotalComplexes;
    private TextView tvActiveComplexes;
    private TextView tvSubPitchesCount;
    private TextView tvComplexCountHeader;
    private LinearLayout containerComplexCards;

    private String currentFilter = "ALL"; // ALL, ACTIVE, PAUSED
    private final List<OwnerComplex> liveComplexList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_owner_main);

        OwnerBottomNavHelper.applyInsetsAndDisableTransitions(this, R.id.mainOwner);

        initViews();
        setupFilters();
        setupActionButtons();
        setupBottomNav();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadLiveComplexes();
    }

    private void loadLiveComplexes() {
        fpoly.duan1.sporthub_new.model.User loggedInUser = fpoly.duan1.sporthub_new.helper.FirebaseUserHelper.getLoggedInUser(this);
        if (loggedInUser == null && getIntent() != null) {
            loggedInUser = (fpoly.duan1.sporthub_new.model.User) getIntent().getSerializableExtra("LOGGED_IN_USER");
        }
        String ownerPhone = (loggedInUser != null && loggedInUser.getPhoneNumber() != null && !loggedInUser.getPhoneNumber().isEmpty())
                ? loggedInUser.getPhoneNumber()
                : "0888888888";

        FirebaseComplexHelper.getLiveOwnerComplexes(ownerPhone, list -> {
            if (isFinishing() || isDestroyed()) return;
            liveComplexList.clear();
            if (list != null) {
                liveComplexList.addAll(list);
            }
            renderComplexCards();
        });
    }

    private void initViews() {
        chipFilterAll = findViewById(R.id.chipFilterAll);
        chipFilterActive = findViewById(R.id.chipFilterActive);
        chipFilterPaused = findViewById(R.id.chipFilterPaused);

        tvTotalComplexes = findViewById(R.id.tvTotalComplexes);
        tvActiveComplexes = findViewById(R.id.tvActiveComplexes);
        tvSubPitchesCount = findViewById(R.id.tvSubPitchesCount);
        tvComplexCountHeader = findViewById(R.id.tvComplexCountHeader);
        containerComplexCards = findViewById(R.id.containerComplexCards);
    }

    private void setupFilters() {
        chipFilterAll.setOnClickListener(v -> setFilter("ALL"));
        chipFilterActive.setOnClickListener(v -> setFilter("ACTIVE"));
        chipFilterPaused.setOnClickListener(v -> setFilter("PAUSED"));
    }

    private void setFilter(String filter) {
        currentFilter = filter;
        int unselectedColor = ContextCompat.getColor(this, R.color.owner_chip_unselected_text);

        // Reset All Chips
        chipFilterAll.setBackgroundResource(R.drawable.bg_owner_chip_unselected);
        chipFilterAll.setTextColor(unselectedColor);
        chipFilterAll.setTypeface(null, Typeface.NORMAL);

        chipFilterActive.setBackgroundResource(R.drawable.bg_owner_chip_unselected);
        chipFilterActive.setTextColor(unselectedColor);
        chipFilterActive.setTypeface(null, Typeface.NORMAL);

        chipFilterPaused.setBackgroundResource(R.drawable.bg_owner_chip_unselected);
        chipFilterPaused.setTextColor(unselectedColor);
        chipFilterPaused.setTypeface(null, Typeface.NORMAL);

        // Highlight Selected Chip
        switch (filter) {
            case "ALL":
                chipFilterAll.setBackgroundResource(R.drawable.bg_owner_chip_selected);
                chipFilterAll.setTextColor(Color.WHITE);
                chipFilterAll.setTypeface(null, Typeface.BOLD);
                break;
            case "ACTIVE":
                chipFilterActive.setBackgroundResource(R.drawable.bg_owner_chip_selected);
                chipFilterActive.setTextColor(Color.WHITE);
                chipFilterActive.setTypeface(null, Typeface.BOLD);
                break;
            case "PAUSED":
                chipFilterPaused.setBackgroundResource(R.drawable.bg_owner_chip_selected);
                chipFilterPaused.setTextColor(Color.WHITE);
                chipFilterPaused.setTypeface(null, Typeface.BOLD);
                break;
        }

        renderComplexCards();
    }

    private void renderComplexCards() {
        if (containerComplexCards == null) return;
        containerComplexCards.removeAllViews();

        int countShown = 0;
        int totalCount = liveComplexList.size();
        int activeCount = 0;
        int totalSubPitches = 0;
        int pausedCount = 0;

        for (OwnerComplex c : liveComplexList) {
            boolean isActive = "ACTIVE".equalsIgnoreCase(c.getStatus());
            if (isActive) activeCount++;
            else pausedCount++;
            totalSubPitches += c.getSubPitchesCount();

            boolean shouldShow = true;
            if ("ACTIVE".equals(currentFilter) && !isActive) {
                shouldShow = false;
            } else if ("PAUSED".equals(currentFilter) && isActive) {
                shouldShow = false;
            }

            if (!shouldShow) continue;
            countShown++;

            View cardView = getLayoutInflater().inflate(R.layout.item_owner_complex_card, containerComplexCards, false);

            ImageView imgThumb = cardView.findViewById(R.id.imgComplexThumb);
            TextView tvName = cardView.findViewById(R.id.tvItemComplexName);
            TextView tvStatusBadge = cardView.findViewById(R.id.tvItemComplexStatusBadge);
            TextView tvSubBadge = cardView.findViewById(R.id.tvItemComplexSubBadge);
            TextView tvAddress = cardView.findViewById(R.id.tvItemComplexAddress);
            TextView tvHours = cardView.findViewById(R.id.tvItemComplexHours);
            TextView tvSubPitches = cardView.findViewById(R.id.tvItemComplexSubPitches);
            View btnEdit = cardView.findViewById(R.id.btnItemEditComplex);
            View btnManage = cardView.findViewById(R.id.btnItemManageComplex);
            View btnDelete = cardView.findViewById(R.id.btnItemDeleteComplex);

            if (imgThumb != null) {
                String thumbUri = c.getAvatarUri();
                if ((thumbUri == null || thumbUri.isEmpty())
                        && c.getFacilityPhotoUris() != null
                        && !c.getFacilityPhotoUris().isEmpty()) {
                    thumbUri = c.getFacilityPhotoUris().get(0);
                }
                OwnerImageHelper.loadUriIntoImageView(
                        imgThumb,
                        thumbUri,
                        R.drawable.bg_turf_pitch_thumbnail,
                        ImageView.ScaleType.CENTER_CROP
                );
            }

            if (tvName != null) tvName.setText(c.getName());
            if (tvAddress != null) tvAddress.setText(c.getAddress());
            if (tvHours != null) tvHours.setText(c.getHours());

            if (tvStatusBadge != null) {
                if (isActive) {
                    tvStatusBadge.setText("Hoạt động");
                    tvStatusBadge.setBackgroundResource(R.drawable.bg_owner_status_active);
                    tvStatusBadge.setTextColor(Color.parseColor("#166534"));
                } else {
                    tvStatusBadge.setText("Tạm ngưng");
                    tvStatusBadge.setBackgroundResource(R.drawable.bg_owner_status_paused);
                    tvStatusBadge.setTextColor(Color.parseColor("#991B1B"));
                }
            }

            if (tvSubBadge != null) {
                if (c.isCustom()) {
                    tvSubBadge.setVisibility(View.VISIBLE);
                    tvSubBadge.setText("Mới thêm");
                    tvSubBadge.setBackgroundResource(R.drawable.bg_owner_status_active);
                    tvSubBadge.setTextColor(Color.parseColor("#166534"));
                } else if ("rs".equals(c.getId())) {
                    tvSubBadge.setVisibility(View.VISIBLE);
                    tvSubBadge.setText("Mẫu minh họa");
                    tvSubBadge.setBackground(null);
                    tvSubBadge.setTextColor(Color.parseColor("#64748B"));
                } else {
                    tvSubBadge.setVisibility(View.GONE);
                }
            }

            if (tvSubPitches != null) {
                if (c.getSubPitchesCount() > 0) {
                    tvSubPitches.setText(String.format(Locale.getDefault(), "%d sân con", c.getSubPitchesCount()));
                } else {
                    tvSubPitches.setText("0 sân con · Chưa thiết lập");
                }
            }

            // Click vào thẻ hoặc nút Quản lý
            View.OnClickListener clickListener = v -> openComplexDetail(c.getName());
            cardView.setOnClickListener(clickListener);
            if (btnManage != null) {
                btnManage.setOnClickListener(clickListener);
            }

            // Sửa cụm sân
            if (btnEdit != null) {
                btnEdit.setOnClickListener(v -> {
                    Intent intent = new Intent(OwnerMainActivity.this, AddComplexActivity.class);
                    intent.putExtra("EDIT_COMPLEX_ID", c.getId());
                    OwnerBottomNavHelper.startActivityNoAnim(OwnerMainActivity.this, intent);
                });
            }

            // Xóa cụm sân
            if (btnDelete != null) {
                btnDelete.setOnClickListener(v -> confirmDeleteComplex(c));
            }

            containerComplexCards.addView(cardView);
        }

        if (countShown == 0) {
            TextView tvEmpty = new TextView(this);
            tvEmpty.setText("Bạn chưa có cụm sân nào trong danh mục này.\nBấm '+ Thêm cụm sân' bên trên để khởi tạo cơ sở đầu tiên!");
            tvEmpty.setTextColor(Color.parseColor("#6B7280"));
            tvEmpty.setTextSize(13);
            tvEmpty.setPadding(0, 48, 0, 48);
            tvEmpty.setGravity(android.view.Gravity.CENTER);
            containerComplexCards.addView(tvEmpty);
        }

        // Cập nhật số liệu thống kê
        if (tvTotalComplexes != null) {
            tvTotalComplexes.setText(String.valueOf(totalCount));
        }
        if (tvActiveComplexes != null) {
            tvActiveComplexes.setText(String.valueOf(activeCount));
        }
        if (tvSubPitchesCount != null) {
            tvSubPitchesCount.setText(String.valueOf(totalSubPitches));
        }

        if (chipFilterAll != null) {
            chipFilterAll.setText(String.format(Locale.getDefault(), "Tất cả (%d)", totalCount));
        }
        if (chipFilterActive != null) {
            chipFilterActive.setText(String.format(Locale.getDefault(), "Hoạt động (%d)", activeCount));
        }
        if (chipFilterPaused != null) {
            chipFilterPaused.setText(String.format(Locale.getDefault(), "Tạm ngưng (%d)", pausedCount));
        }

        if (tvComplexCountHeader != null) {
            tvComplexCountHeader.setText(String.format(Locale.getDefault(), "%d cơ sở", countShown));
        }
    }

    private void setupActionButtons() {
        // + Thêm cụm sân
        View btnAddNewComplex = findViewById(R.id.btnAddNewComplex);
        if (btnAddNewComplex != null) {
            btnAddNewComplex.setOnClickListener(v -> {
                Intent intent = new Intent(OwnerMainActivity.this, AddComplexActivity.class);
                OwnerBottomNavHelper.startActivityNoAnim(OwnerMainActivity.this, intent);
            });
        }

        // Badge "Chủ sân" trên Top Bar -> Mở OwnerProfileActivity
        View badgeRoleOwner = findViewById(R.id.badgeRoleOwner);
        if (badgeRoleOwner != null) {
            badgeRoleOwner.setOnClickListener(v -> {
                Intent intent = new Intent(OwnerMainActivity.this, OwnerProfileActivity.class);
                OwnerBottomNavHelper.startActivityNoAnim(OwnerMainActivity.this, intent);
            });
        }
    }

    private void openComplexDetail(String complexName) {
        Intent intent = new Intent(OwnerMainActivity.this, OwnerComplexDetailActivity.class);
        intent.putExtra("COMPLEX_NAME", complexName);
        OwnerBottomNavHelper.startActivityNoAnim(OwnerMainActivity.this, intent);
    }

    private void confirmDeleteComplex(OwnerComplex c) {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa cụm sân")
                .setMessage("Bạn có chắc chắn muốn xóa cụm sân \"" + c.getName() + "\" không?\n\nToàn bộ thông tin cơ sở và các sân con thuộc cụm này sẽ bị xóa khỏi Firebase.")
                .setPositiveButton("Xóa cụm sân", (dialog, which) -> {
                    FirebaseComplexHelper.deleteComplex(c.getId(), new FirebaseComplexHelper.OnActionListener() {
                        @Override
                        public void onSuccess(String message) {
                            Toast.makeText(OwnerMainActivity.this, "Đã xóa cụm sân \"" + c.getName() + "\" thành công!", Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onError(String error) {
                            Toast.makeText(OwnerMainActivity.this, "Lỗi xóa: " + error, Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void setupBottomNav() {
        OwnerBottomNavHelper.setup(this, OwnerBottomNavHelper.TAB_FACILITIES, "Tất cả các sân");
    }
}
