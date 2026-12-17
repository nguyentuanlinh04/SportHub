package fpoly.duan1.sporthub_new;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.List;

import fpoly.duan1.sporthub_new.helper.FirebaseMatchHelper;
import fpoly.duan1.sporthub_new.model.MatchTeam;

public class AdminCommunityFragment extends Fragment {

    private TextView tabPendingPosts;
    private TextView tabApprovedPosts;
    private TextView tabRemovedPosts;
    private TextView tvPendingPostCount;
    private LinearLayout containerAdminMatchPosts;

    private int activeTab = 0; // 0 = Pending, 1 = Approved, 2 = Removed
    private final List<MatchTeam> liveMatchesList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin_community, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupTabListeners();
        loadLiveMatches();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadLiveMatches();
    }

    private void initViews(View view) {
        tabPendingPosts = view.findViewById(R.id.tabPendingPosts);
        tabApprovedPosts = view.findViewById(R.id.tabApprovedPosts);
        tabRemovedPosts = view.findViewById(R.id.tabRemovedPosts);
        tvPendingPostCount = view.findViewById(R.id.tvPendingPostCount);
        containerAdminMatchPosts = view.findViewById(R.id.containerAdminMatchPosts);
    }

    private void setupTabListeners() {
        if (tabPendingPosts != null) tabPendingPosts.setOnClickListener(v -> filterPosts(0));
        if (tabApprovedPosts != null) tabApprovedPosts.setOnClickListener(v -> filterPosts(1));
        if (tabRemovedPosts != null) tabRemovedPosts.setOnClickListener(v -> filterPosts(2));
    }

    private void loadLiveMatches() {
        FirebaseMatchHelper.getLiveMatches(matches -> {
            if (isDetached() || getContext() == null) return;
            liveMatchesList.clear();
            if (matches != null) {
                liveMatchesList.addAll(matches);
            }
            filterPosts(activeTab);
        });
    }

    private void filterPosts(int tab) {
        activeTab = tab;

        if (tabPendingPosts != null) {
            tabPendingPosts.setBackgroundResource(0);
            tabPendingPosts.setTextColor(Color.parseColor("#6B7280"));
        }
        if (tabApprovedPosts != null) {
            tabApprovedPosts.setBackgroundResource(0);
            tabApprovedPosts.setTextColor(Color.parseColor("#6B7280"));
        }
        if (tabRemovedPosts != null) {
            tabRemovedPosts.setBackgroundResource(0);
            tabRemovedPosts.setTextColor(Color.parseColor("#6B7280"));
        }

        String targetStatus = "PENDING";
        if (tab == 0) {
            targetStatus = "PENDING";
            if (tabPendingPosts != null) {
                tabPendingPosts.setBackgroundResource(R.drawable.bg_btn_duyet);
                tabPendingPosts.setTextColor(Color.parseColor("#046A38"));
            }
        } else if (tab == 1) {
            targetStatus = "APPROVED";
            if (tabApprovedPosts != null) {
                tabApprovedPosts.setBackgroundResource(R.drawable.bg_btn_duyet);
                tabApprovedPosts.setTextColor(Color.parseColor("#046A38"));
            }
        } else if (tab == 2) {
            targetStatus = "REJECTED";
            if (tabRemovedPosts != null) {
                tabRemovedPosts.setBackgroundResource(R.drawable.bg_btn_duyet);
                tabRemovedPosts.setTextColor(Color.parseColor("#046A38"));
            }
        }

        int pendingCount = 0;
        for (MatchTeam m : liveMatchesList) {
            if ("PENDING".equalsIgnoreCase(m.getStatus())) {
                pendingCount++;
            }
        }

        if (tabPendingPosts != null) tabPendingPosts.setText("Chờ duyệt " + pendingCount);
        if (tvPendingPostCount != null) {
            tvPendingPostCount.setText(pendingCount + " bài đăng chờ duyệt");
        }

        renderMatchCards(targetStatus);
    }

    private void renderMatchCards(String targetStatus) {
        if (containerAdminMatchPosts == null || getContext() == null) return;
        containerAdminMatchPosts.removeAllViews();

        boolean hasPost = false;
        for (MatchTeam m : liveMatchesList) {
            String mStatus = m.getStatus() != null ? m.getStatus() : "APPROVED";
            if (targetStatus.equalsIgnoreCase(mStatus)) {
                hasPost = true;
                View cardView = getLayoutInflater().inflate(R.layout.item_admin_match_card, containerAdminMatchPosts, false);

                TextView tvTeamName = cardView.findViewById(R.id.tvAdminMatchTeamName);
                TextView tvLevel = cardView.findViewById(R.id.tvAdminMatchLevel);
                TextView tvSubInfo = cardView.findViewById(R.id.tvAdminMatchSubInfo);
                Button btnApprove = cardView.findViewById(R.id.btnAdminApprovePost);
                Button btnRemove = cardView.findViewById(R.id.btnAdminRemovePost);
                LinearLayout layoutActions = cardView.findViewById(R.id.layoutAdminMatchActions);

                if (tvTeamName != null) tvTeamName.setText(m.getTeamName());
                if (tvLevel != null) tvLevel.setText(m.getLevelText());
                if (tvSubInfo != null) {
                    tvSubInfo.setText(m.getTimeText() + " · " + m.getPitchType() + " · Chia " + m.getSplitFee() + " · Đội trưởng " + m.getCaptainName());
                }

                if ("PENDING".equalsIgnoreCase(targetStatus)) {
                    if (layoutActions != null) layoutActions.setVisibility(View.VISIBLE);
                    if (btnApprove != null) {
                        btnApprove.setVisibility(View.VISIBLE);
                        btnApprove.setText("Duyệt");
                        btnApprove.setOnClickListener(v -> {
                            FirebaseMatchHelper.updateMatchStatus(m.getId(), "APPROVED", null);
                            Toast.makeText(getContext(), "Đã duyệt bài đăng \"" + m.getTeamName() + "\" thành công! 🎉", Toast.LENGTH_SHORT).show();
                        });
                    }
                    if (btnRemove != null) {
                        btnRemove.setText("Gỡ bài");
                        btnRemove.setOnClickListener(v -> {
                            FirebaseMatchHelper.updateMatchStatus(m.getId(), "REJECTED", null);
                            Toast.makeText(getContext(), "Đã từ chối/gỡ bài đăng \"" + m.getTeamName() + "\"!", Toast.LENGTH_SHORT).show();
                        });
                    }
                } else if ("APPROVED".equalsIgnoreCase(targetStatus)) {
                    if (layoutActions != null) layoutActions.setVisibility(View.VISIBLE);
                    if (btnApprove != null) btnApprove.setVisibility(View.GONE);
                    if (btnRemove != null) {
                        btnRemove.setText("Gỡ bài");
                        btnRemove.setOnClickListener(v -> {
                            FirebaseMatchHelper.updateMatchStatus(m.getId(), "REJECTED", null);
                            Toast.makeText(getContext(), "Đã gỡ bài đăng \"" + m.getTeamName() + "\" khỏi ứng dụng!", Toast.LENGTH_SHORT).show();
                        });
                    }
                } else {
                    if (layoutActions != null) layoutActions.setVisibility(View.GONE);
                }

                containerAdminMatchPosts.addView(cardView);
            }
        }

        if (!hasPost) {
            TextView tvEmpty = new TextView(getContext());
            tvEmpty.setText("Không có bài đăng nào trong mục này.");
            tvEmpty.setTextColor(Color.parseColor("#6B7280"));
            tvEmpty.setTextSize(13);
            tvEmpty.setPadding(0, 32, 0, 32);
            containerAdminMatchPosts.addView(tvEmpty);
        }
    }
}
