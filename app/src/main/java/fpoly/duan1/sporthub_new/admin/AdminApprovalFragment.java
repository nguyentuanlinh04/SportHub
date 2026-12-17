package fpoly.duan1.sporthub_new.admin;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.List;

import fpoly.duan1.sporthub_new.R;

public class AdminApprovalFragment extends Fragment {

    public static class OwnerAccountItem {
        public String id;
        public String name;
        public String subInfo;
        public String initial;
        public int status; // 0 = Chờ duyệt, 1 = Đã duyệt, 2 = Từ chối

        public OwnerAccountItem(String id, String name, String subInfo, String initial, int status) {
            this.id = id;
            this.name = name;
            this.subInfo = subInfo;
            this.initial = initial;
            this.status = status;
        }
    }

    private TextView tabPendingOwners;
    private TextView tabApprovedOwners;
    private TextView tabRejectedOwners;
    private TextView tvPendingCountSubtitle;
    private LinearLayout containerAdminOwnerCards;

    private int activeTab = 0; // 0 = Chờ duyệt, 1 = Đã duyệt, 2 = Từ chối
    private final List<OwnerAccountItem> ownerList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin_approval, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initSampleData();
        initViews(view);
        setupTabListeners();
        filterOwners(0);
    }

    @Override
    public void onResume() {
        super.onResume();
        filterOwners(activeTab);
    }

    private void initSampleData() {
        if (!ownerList.isEmpty()) return;
        ownerList.add(new OwnerAccountItem("1", "Nguyễn Văn An", "Chủ sân · Gửi 08/11/2026", "A", 0));
        ownerList.add(new OwnerAccountItem("2", "Trần Quốc Bảo", "Chủ sân · Gửi 07/11/2026", "B", 0));
        ownerList.add(new OwnerAccountItem("3", "Lê Thu Hà", "Chủ sân · Gửi 06/11/2026", "H", 0));
    }

    private void initViews(View view) {
        tabPendingOwners = view.findViewById(R.id.tabPendingOwners);
        tabApprovedOwners = view.findViewById(R.id.tabApprovedOwners);
        tabRejectedOwners = view.findViewById(R.id.tabRejectedOwners);
        tvPendingCountSubtitle = view.findViewById(R.id.tvPendingCountSubtitle);
        containerAdminOwnerCards = view.findViewById(R.id.containerAdminOwnerCards);
    }

    private void setupTabListeners() {
        if (tabPendingOwners != null) tabPendingOwners.setOnClickListener(v -> filterOwners(0));
        if (tabApprovedOwners != null) tabApprovedOwners.setOnClickListener(v -> filterOwners(1));
        if (tabRejectedOwners != null) tabRejectedOwners.setOnClickListener(v -> filterOwners(2));
    }

    private void filterOwners(int tab) {
        activeTab = tab;

        // Reset tab styling
        if (tabPendingOwners != null) {
            tabPendingOwners.setBackgroundResource(0);
            tabPendingOwners.setTextColor(Color.parseColor("#E0E7FF"));
        }
        if (tabApprovedOwners != null) {
            tabApprovedOwners.setBackgroundResource(0);
            tabApprovedOwners.setTextColor(Color.parseColor("#E0E7FF"));
        }
        if (tabRejectedOwners != null) {
            tabRejectedOwners.setBackgroundResource(0);
            tabRejectedOwners.setTextColor(Color.parseColor("#E0E7FF"));
        }

        if (tab == 0) {
            if (tabPendingOwners != null) {
                tabPendingOwners.setBackgroundResource(R.drawable.bg_btn_duyet);
                tabPendingOwners.setTextColor(Color.parseColor("#046A38"));
            }
        } else if (tab == 1) {
            if (tabApprovedOwners != null) {
                tabApprovedOwners.setBackgroundResource(R.drawable.bg_btn_duyet);
                tabApprovedOwners.setTextColor(Color.parseColor("#046A38"));
            }
        } else if (tab == 2) {
            if (tabRejectedOwners != null) {
                tabRejectedOwners.setBackgroundResource(R.drawable.bg_btn_duyet);
                tabRejectedOwners.setTextColor(Color.parseColor("#046A38"));
            }
        }

        int pendingCount = 0;
        for (OwnerAccountItem item : ownerList) {
            if (item.status == 0) pendingCount++;
        }

        if (tvPendingCountSubtitle != null) {
            tvPendingCountSubtitle.setText(pendingCount + " tài khoản Chủ sân đang chờ duyệt");
        }

        renderOwnerCards(tab);
    }

    private void renderOwnerCards(int tab) {
        if (containerAdminOwnerCards == null || getContext() == null) return;
        containerAdminOwnerCards.removeAllViews();

        boolean hasItem = false;
        for (OwnerAccountItem item : ownerList) {
            if (item.status == tab) {
                hasItem = true;
                View cardView = getLayoutInflater().inflate(R.layout.item_admin_owner_card, containerAdminOwnerCards, false);

                TextView tvAvatar = cardView.findViewById(R.id.tvOwnerAvatar);
                TextView tvName = cardView.findViewById(R.id.tvOwnerName);
                TextView tvSubInfo = cardView.findViewById(R.id.tvOwnerSubInfo);
                TextView tvBadge = cardView.findViewById(R.id.tvOwnerStatusBadge);
                Button btnViewAudit = cardView.findViewById(R.id.btnViewAudit);

                if (tvAvatar != null) tvAvatar.setText(item.initial);
                if (tvName != null) tvName.setText(item.name);
                if (tvSubInfo != null) tvSubInfo.setText(item.subInfo);

                if (tvBadge != null) {
                    if (item.status == 0) {
                        tvBadge.setText("Chờ duyệt");
                        tvBadge.setTextColor(Color.parseColor("#B45309"));
                        tvBadge.setBackgroundResource(R.drawable.bg_btn_duyet);
                    } else if (item.status == 1) {
                        tvBadge.setText("Đã duyệt");
                        tvBadge.setTextColor(Color.parseColor("#15803D"));
                        tvBadge.setBackgroundResource(R.drawable.bg_badge_lime_pill);
                    } else {
                        tvBadge.setText("Từ chối");
                        tvBadge.setTextColor(Color.parseColor("#B91C1C"));
                        tvBadge.setBackgroundResource(R.drawable.bg_badge_busy);
                    }
                }

                if (btnViewAudit != null) {
                    btnViewAudit.setOnClickListener(v -> {
                        Intent intent = new Intent(getActivity(), AdminOwnerAuditActivity.class);
                        intent.putExtra("OWNER_NAME", item.name);
                        intent.putExtra("OWNER_ID", item.id);
                        startActivity(intent);
                    });
                }

                containerAdminOwnerCards.addView(cardView);
            }
        }

        if (!hasItem) {
            TextView tvEmpty = new TextView(getContext());
            tvEmpty.setText("Không có tài khoản nào trong mục này.");
            tvEmpty.setTextColor(Color.parseColor("#6B7280"));
            tvEmpty.setTextSize(13);
            tvEmpty.setPadding(0, 32, 0, 32);
            containerAdminOwnerCards.addView(tvEmpty);
        }
    }
}
