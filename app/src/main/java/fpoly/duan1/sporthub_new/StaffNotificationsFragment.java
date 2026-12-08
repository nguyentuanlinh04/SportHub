package fpoly.duan1.sporthub_new;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import java.util.List;

import fpoly.duan1.sporthub_new.helper.StaffDataStore;
import fpoly.duan1.sporthub_new.model.StaffNotification;

public class StaffNotificationsFragment extends Fragment {

    private LinearLayout layoutNotificationsContainer;
    private LinearLayout layoutEmptyNotifications;
    private TextView tvEmptyMessage;
    private TextView tabAllNotifications;
    private TextView tabUnreadNotifications;
    private TextView btnMarkAllRead;
    private boolean isShowingUnreadOnly = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_staff_notifications, container, false);

        layoutNotificationsContainer = view.findViewById(R.id.layout_notifications_container);
        layoutEmptyNotifications = view.findViewById(R.id.layout_empty_notifications);
        tvEmptyMessage = view.findViewById(R.id.tv_empty_message);
        tabAllNotifications = view.findViewById(R.id.tab_all_notifications);
        tabUnreadNotifications = view.findViewById(R.id.tab_unread_notifications);
        btnMarkAllRead = view.findViewById(R.id.btn_mark_all_read);

        View btnBack = view.findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                if (getActivity() instanceof StaffMainActivity) {
                    ((StaffMainActivity) getActivity()).loadFragment(new StaffHomeFragment());
                } else if (getActivity() != null) {
                    getActivity().onBackPressed();
                }
            });
        }

        if (tabAllNotifications != null && tabUnreadNotifications != null) {
            tabAllNotifications.setOnClickListener(v -> {
                isShowingUnreadOnly = false;
                updateTabStyles();
                renderNotifications();
            });

            tabUnreadNotifications.setOnClickListener(v -> {
                isShowingUnreadOnly = true;
                updateTabStyles();
                renderNotifications();
            });
        }

        if (btnMarkAllRead != null) {
            btnMarkAllRead.setOnClickListener(v -> {
                StaffDataStore.markAllNotificationsAsRead();
                updateTabStyles();
                renderNotifications();
                Toast.makeText(getContext(), "Đã đánh dấu tất cả là đã đọc", Toast.LENGTH_SHORT).show();
            });
        }

        updateTabStyles();
        renderNotifications();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        updateTabStyles();
        renderNotifications();
    }

    private void updateTabStyles() {
        int unreadCount = StaffDataStore.getUnreadNotificationCount();
        if (tabUnreadNotifications != null) {
            tabUnreadNotifications.setText("Chưa đọc · " + unreadCount);
        }

        if (!isShowingUnreadOnly) {
            if (tabAllNotifications != null) {
                tabAllNotifications.setBackgroundResource(R.drawable.bg_chip_active);
                tabAllNotifications.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF0C4A2B));
                tabAllNotifications.setTextColor(0xFFFFFFFF);
            }
            if (tabUnreadNotifications != null) {
                tabUnreadNotifications.setBackground(null);
                tabUnreadNotifications.setTextColor(0xFF111827);
            }
        } else {
            if (tabUnreadNotifications != null) {
                tabUnreadNotifications.setBackgroundResource(R.drawable.bg_chip_active);
                tabUnreadNotifications.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF0C4A2B));
                tabUnreadNotifications.setTextColor(0xFFFFFFFF);
            }
            if (tabAllNotifications != null) {
                tabAllNotifications.setBackground(null);
                tabAllNotifications.setTextColor(0xFF111827);
            }
        }
    }

    private void renderNotifications() {
        if (layoutNotificationsContainer == null || getContext() == null) return;

        layoutNotificationsContainer.removeAllViews();
        List<StaffNotification> notifs = StaffDataStore.getNotificationList();

        int renderedCount = 0;
        LayoutInflater inflater = LayoutInflater.from(getContext());

        for (StaffNotification notif : notifs) {
            if (isShowingUnreadOnly && notif.isRead()) {
                continue;
            }

            View itemView = inflater.inflate(R.layout.item_staff_notification, layoutNotificationsContainer, false);
            CardView cardView = itemView.findViewById(R.id.card_notification);
            FrameLayout layoutIconContainer = itemView.findViewById(R.id.layout_icon_container);
            ImageView ivIcon = itemView.findViewById(R.id.iv_notification_icon);
            TextView tvTitle = itemView.findViewById(R.id.tv_notification_title);
            TextView tvContent = itemView.findViewById(R.id.tv_notification_content);
            TextView tvTime = itemView.findViewById(R.id.tv_notification_time);
            View viewUnreadDot = itemView.findViewById(R.id.view_unread_dot);

            tvTitle.setText(notif.getTitle());
            tvContent.setText(notif.getContent());
            tvTime.setText(notif.getTime());

            if (notif.getIconRes() != 0 && ivIcon != null) {
                ivIcon.setImageResource(notif.getIconRes());
            }
            if (notif.getIconBgRes() != 0 && layoutIconContainer != null) {
                layoutIconContainer.setBackgroundResource(notif.getIconBgRes());
            }

            if (viewUnreadDot != null) {
                viewUnreadDot.setVisibility(notif.isRead() ? View.GONE : View.VISIBLE);
            }

            // Click listener
            if (cardView != null) {
                cardView.setOnClickListener(v -> {
                    if (!notif.isRead()) {
                        StaffDataStore.markNotificationAsRead(notif.getId());
                        if (viewUnreadDot != null) {
                            viewUnreadDot.setVisibility(View.GONE);
                        }
                        updateTabStyles();
                    }

                    // Route to appropriate activity or screen
                    if (notif.getRelatedOrderCode() != null) {
                        Intent intent = new Intent(getActivity(), OrderDetailsActivity.class);
                        intent.putExtra("order_code", notif.getRelatedOrderCode());
                        startActivity(intent);
                    } else if ("HANDOVER_RECEIVE".equalsIgnoreCase(notif.getType())) {
                        Intent intent = new Intent(getActivity(), ReceiveHandoverConfirmActivity.class);
                        startActivity(intent);
                    } else if ("HANDOVER_SEND".equalsIgnoreCase(notif.getType())) {
                        Intent intent = new Intent(getActivity(), ShiftHandoverConfirmActivity.class);
                        startActivity(intent);
                    } else if ("SHIFT".equalsIgnoreCase(notif.getType())) {
                        Intent intent = new Intent(getActivity(), ShiftReportActivity.class);
                        startActivity(intent);
                    } else if ("SCHEDULE".equalsIgnoreCase(notif.getType())) {
                        if (getActivity() instanceof StaffMainActivity) {
                            ((StaffMainActivity) getActivity()).loadFragment(new StaffScheduleFragment());
                            ((StaffMainActivity) getActivity()).updateBottomNavSelection(R.id.nav_schedule);
                        }
                    } else if ("SYSTEM".equalsIgnoreCase(notif.getType())) {
                        Intent intent = new Intent(getActivity(), StaffEditProfileActivity.class);
                        startActivity(intent);
                    }
                });
            }

            layoutNotificationsContainer.addView(itemView);
            renderedCount++;
        }

        if (layoutEmptyNotifications != null) {
            if (renderedCount == 0) {
                layoutEmptyNotifications.setVisibility(View.VISIBLE);
                if (tvEmptyMessage != null) {
                    tvEmptyMessage.setText(isShowingUnreadOnly ? "Bạn không có thông báo chưa đọc nào" : "Không có thông báo mới nào");
                }
            } else {
                layoutEmptyNotifications.setVisibility(View.GONE);
            }
        }
    }
}
