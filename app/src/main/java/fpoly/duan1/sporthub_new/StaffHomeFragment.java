package fpoly.duan1.sporthub_new;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import fpoly.duan1.sporthub_new.helper.FirebaseUserHelper;
import fpoly.duan1.sporthub_new.helper.StaffDataStore;
import fpoly.duan1.sporthub_new.model.User;

public class StaffHomeFragment extends Fragment {

    private TextView tvStatTotalCount;
    private TextView tvStatPlayingCount;
    private TextView tvStatWaitingCount;
    private TextView tvDebtAmount;
    private TextView tvDebtSubtitle;
    private TextView tvUpcomingBadge;
    private Button btnCheckInNow;
    private TextView tvFacilityName;
    private TextView tvGreeting;
    private View viewNotificationBadge;

    private TextView tvShiftCurrentTime;
    private TextView tvShiftNameTime;
    private TextView tvShiftElapsedRemaining;
    private ProgressBar progressShift;

    private final Handler clockHandler = new Handler(Looper.getMainLooper());
    private Runnable clockRunnable;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_staff_home, container, false);

        tvGreeting = view.findViewById(R.id.tv_greeting);
        viewNotificationBadge = view.findViewById(R.id.view_notification_badge);
        tvStatTotalCount = view.findViewById(R.id.tv_stat_total_count);
        tvStatPlayingCount = view.findViewById(R.id.tv_stat_playing_count);
        tvStatWaitingCount = view.findViewById(R.id.tv_stat_waiting_count);
        tvDebtAmount = view.findViewById(R.id.tv_debt_amount);
        tvDebtSubtitle = view.findViewById(R.id.tv_debt_subtitle);
        tvUpcomingBadge = view.findViewById(R.id.tv_upcoming_badge);
        btnCheckInNow = view.findViewById(R.id.btn_check_in_now);
        tvFacilityName = view.findViewById(R.id.tv_facility_name);

        tvShiftCurrentTime = view.findViewById(R.id.tv_shift_current_time);
        tvShiftNameTime = view.findViewById(R.id.tv_shift_name_time);
        tvShiftElapsedRemaining = view.findViewById(R.id.tv_shift_elapsed_remaining);
        progressShift = view.findViewById(R.id.progress_shift);

        if (tvFacilityName != null) {
            tvFacilityName.setText(StaffDataStore.getCurrentFacility());
        }

        // Facility selector dropdown
        View layoutFacility = view.findViewById(R.id.layout_facility_selector);
        if (layoutFacility != null && tvFacilityName != null) {
            layoutFacility.setOnClickListener(v -> {
                fpoly.duan1.sporthub_new.helper.FacilityDialogHelper.show(getContext(), facilityName -> {
                    tvFacilityName.setText(facilityName);
                });
            });
        }

        // Notification Bell
        FrameLayout btnNotification = view.findViewById(R.id.btn_notification);
        if (btnNotification != null) {
            btnNotification.setOnClickListener(v -> {
                if (getActivity() instanceof StaffMainActivity) {
                    ((StaffMainActivity) getActivity()).loadFragment(new StaffNotificationsFragment());
                }
            });
        }

        // Active Shift Card buttons: Bàn giao ca & Xem báo cáo
        View btnHandover = view.findViewById(R.id.btn_handover_shift);
        if (btnHandover != null) {
            btnHandover.setOnClickListener(v -> {
                startActivity(new Intent(getActivity(), ShiftHandoverActivity.class));
            });
        }

        View btnViewReport = view.findViewById(R.id.btn_view_report);
        if (btnViewReport != null) {
            btnViewReport.setOnClickListener(v -> {
                startActivity(new Intent(getActivity(), ShiftReportActivity.class));
            });
        }

        // Quick action: Quét QR
        View actionQr = view.findViewById(R.id.action_qr);
        if (actionQr != null) {
            actionQr.setOnClickListener(v -> {
                if (getActivity() instanceof StaffMainActivity) {
                    ((StaffMainActivity) getActivity()).loadFragment(new StaffQrFragment());
                    ((StaffMainActivity) getActivity()).updateBottomNavSelection(R.id.nav_qr);
                }
            });
        }

        // Quick action: Tạo đơn
        View actionCreateOrder = view.findViewById(R.id.action_create_order);
        if (actionCreateOrder != null) {
            actionCreateOrder.setOnClickListener(v -> {
                startActivity(new Intent(getActivity(), CreateOrderActivity.class));
            });
        }

        // Quick action: Đổi giờ
        View actionChangeTime = view.findViewById(R.id.action_change_time);
        if (actionChangeTime != null) {
            actionChangeTime.setOnClickListener(v -> {
                startActivity(new Intent(getActivity(), ChangeTimeCourtActivity.class));
            });
        }

        // Quick action: Dịch vụ
        View layoutService = view.findViewById(R.id.layout_service);
        if (layoutService != null) {
            layoutService.setOnClickListener(v -> {
                startActivity(new Intent(getActivity(), IncidentalServicesActivity.class));
            });
        }

        // Upcoming Booking: Check-in ngay button
        if (btnCheckInNow != null) {
            btnCheckInNow.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), CheckInScannerActivity.class);
                startActivity(intent);
            });
        }

        View cardUpcoming = view.findViewById(R.id.card_upcoming_booking);
        if (cardUpcoming != null) {
            cardUpcoming.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), CustomerLateActivity.class);
                startActivity(intent);
            });
        }

        // Click stat cards to open schedule
        View.OnClickListener goToSchedule = v -> {
            if (getActivity() instanceof StaffMainActivity) {
                ((StaffMainActivity) getActivity()).loadFragment(new StaffScheduleFragment());
                ((StaffMainActivity) getActivity()).updateBottomNavSelection(R.id.nav_schedule);
            }
        };
        View cardTotal = view.findViewById(R.id.card_stat_total);
        if (cardTotal != null) cardTotal.setOnClickListener(goToSchedule);
        View cardPlaying = view.findViewById(R.id.card_stat_playing);
        if (cardPlaying != null) cardPlaying.setOnClickListener(goToSchedule);
        View cardWaiting = view.findViewById(R.id.card_stat_waiting);
        if (cardWaiting != null) cardWaiting.setOnClickListener(goToSchedule);

        // Debt card: Xem đơn
        View btnViewDebtOrders = view.findViewById(R.id.btn_view_debt_orders);
        if (btnViewDebtOrders != null) {
            btnViewDebtOrders.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), OrderDetailsActivity.class);
                startActivity(intent);
            });
        }

        startRealtimeClock();
        updateUI();
        return view;
    }

    private void startRealtimeClock() {
        clockRunnable = new Runnable() {
            @Override
            public void run() {
                updateRealtimeShiftTime();
                clockHandler.postDelayed(this, 1000);
            }
        };
        clockHandler.post(clockRunnable);
    }

    private void updateRealtimeShiftTime() {
        if (isDetached() || getContext() == null) return;

        long now = System.currentTimeMillis();
        SimpleDateFormat sdfHeader = new SimpleDateFormat("EEE, dd/MM - HH:mm", new Locale("vi", "VN"));
        if (tvShiftCurrentTime != null) {
            tvShiftCurrentTime.setText(sdfHeader.format(new Date(now)));
        }

        User user = FirebaseUserHelper.getLoggedInUser(getContext());
        String phone = user != null ? user.getPhoneNumber() : "";
        String name = user != null ? user.getFullName() : "";

        String shiftName = "Ca chiều 14:00 – 22:00";
        int startHour = 14;
        int endHour = 22;

        if ("0911111111".equals(phone) || name.contains("Sáng")) {
            shiftName = "Ca sáng 06:00 – 14:00";
            startHour = 6;
            endHour = 14;
        } else if ("0922222222".equals(phone) || name.contains("Chiều")) {
            shiftName = "Ca chiều 14:00 – 22:00";
            startHour = 14;
            endHour = 22;
        } else if ("0933333333".equals(phone) || name.contains("Tối")) {
            shiftName = "Ca tối 22:00 – 06:00";
            startHour = 22;
            endHour = 6;
        }

        if (tvShiftNameTime != null) {
            tvShiftNameTime.setText(shiftName);
        }

        Calendar calNow = Calendar.getInstance();
        int currentHour = calNow.get(Calendar.HOUR_OF_DAY);
        int currentMinute = calNow.get(Calendar.MINUTE);
        int currentTotalMinutes = currentHour * 60 + currentMinute;

        int startTotalMinutes = startHour * 60;
        int totalShiftMinutes = 8 * 60; // 8 hours

        int workedMinutes = currentTotalMinutes - startTotalMinutes;
        if (workedMinutes < 0) workedMinutes += 24 * 60; // Overnight shift
        if (workedMinutes > totalShiftMinutes) workedMinutes = totalShiftMinutes;

        int remainingMinutes = totalShiftMinutes - workedMinutes;

        int workedH = workedMinutes / 60;
        int workedM = workedMinutes % 60;

        int remH = remainingMinutes / 60;
        int remM = remainingMinutes % 60;

        String elapsedStr = workedH + "g " + String.format(Locale.getDefault(), "%02dp", workedM);
        String remainingStr = remH + "g " + String.format(Locale.getDefault(), "%02dp", remM);

        if (tvShiftElapsedRemaining != null) {
            tvShiftElapsedRemaining.setText("Đã làm " + elapsedStr + " · còn " + remainingStr);
        }

        if (progressShift != null) {
            int progressPercent = (int) Math.round((workedMinutes * 100.0) / totalShiftMinutes);
            progressShift.setProgress(Math.min(100, Math.max(0, progressPercent)));
        }
    }

    private void updateUI() {
        if (getContext() != null) {
            User user = FirebaseUserHelper.getLoggedInUser(getContext());
            if (user != null) {
                StaffDataStore.syncFromUser(user);
            }
        }

        if (tvGreeting != null) {
            tvGreeting.setText("Xin chào, " + StaffDataStore.getStaffName());
        }
        if (viewNotificationBadge != null) {
            viewNotificationBadge.setVisibility(StaffDataStore.getUnreadNotificationCount() > 0 ? View.VISIBLE : View.GONE);
        }
        if (tvStatTotalCount != null) {
            tvStatTotalCount.setText(String.valueOf(StaffDataStore.getTotalOrders()));
        }
        if (tvStatPlayingCount != null) {
            tvStatPlayingCount.setText(String.valueOf(StaffDataStore.getActiveOrders()));
        }
        if (tvStatWaitingCount != null) {
            tvStatWaitingCount.setText(String.valueOf(StaffDataStore.getPendingCheckIns()));
        }
        if (tvDebtAmount != null) {
            tvDebtAmount.setText(String.format(Locale.GERMANY, "%,dđ", StaffDataStore.getDebtAmount()));
        }
        if (tvDebtSubtitle != null) {
            tvDebtSubtitle.setText("Công nợ cần thu tại sân · " + StaffDataStore.getDebtOrdersCount() + " đơn");
        }

        if (StaffDataStore.isCheckedIn()) {
            if (tvUpcomingBadge != null) {
                tvUpcomingBadge.setText("Đang đá");
                tvUpcomingBadge.setTextColor(0xFF15803D);
                tvUpcomingBadge.setBackgroundTintList(ColorStateList.valueOf(0xFFDCFCE7));
            }
            if (btnCheckInNow != null) {
                btnCheckInNow.setText("Đã check-in");
                btnCheckInNow.setEnabled(false);
                btnCheckInNow.setBackgroundTintList(ColorStateList.valueOf(0xFF9CA3AF));
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        updateUI();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (clockRunnable != null) {
            clockHandler.removeCallbacks(clockRunnable);
        }
    }
}
