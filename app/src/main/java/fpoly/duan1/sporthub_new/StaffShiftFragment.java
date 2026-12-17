package fpoly.duan1.sporthub_new;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import fpoly.duan1.sporthub_new.helper.FirebaseUserHelper;
import fpoly.duan1.sporthub_new.helper.StaffDataStore;
import fpoly.duan1.sporthub_new.model.ShiftHandoverState;
import fpoly.duan1.sporthub_new.model.User;

public class StaffShiftFragment extends Fragment {

    private static final String PREF_SHIFT = "staff_shift_prefs";
    private static final String KEY_IN_SHIFT = "key_is_in_shift";
    private static final String KEY_START_TIME = "key_shift_start_time";

    private TextView tvRealtimeHeaderDate;
    private CardView cardActiveShift;
    private TextView tvShiftStatusBadge;
    private TextView tvShiftPillBadge;
    private TextView tvShiftTitle;
    private TextView tvShiftSubtitleWorked;
    private TextView tvStartTimeVal;
    private TextView tvStartDateVal;
    private TextView tvWorkedDurationVal;
    private TextView tvWorkedNoteVal;

    private TextView tvShiftCheckins;
    private TextView tvShiftCollected;
    private TextView tvShiftManual;

    private Button btnEndShiftReport;
    private Button btnReceiveShift;
    private Button btnConfirmReceiveHandover;
    private Button btnViewHandoverHistory;

    private final Handler timeHandler = new Handler(Looper.getMainLooper());
    private Runnable clockRunnable;

    private boolean isInShift = false;
    private long shiftStartTimeMillis = 0;

    private String shiftName = "Ca chiều 14:00 – 22:00";
    private String shiftPillText = "Ca 14–22h";
    private String defaultStartTimeStr = "14:00";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_staff_shift, container, false);

        initViews(view);
        loadShiftStateFromPrefs();
        detectStaffShift();
        setupListeners();

        startRealtimeClock();
        updateUI();

        return view;
    }

    private void initViews(View view) {
        tvRealtimeHeaderDate = view.findViewById(R.id.tvRealtimeHeaderDate);
        cardActiveShift = view.findViewById(R.id.cardActiveShift);
        tvShiftStatusBadge = view.findViewById(R.id.tvShiftStatusBadge);
        tvShiftPillBadge = view.findViewById(R.id.tvShiftPillBadge);
        tvShiftTitle = view.findViewById(R.id.tvShiftTitle);
        tvShiftSubtitleWorked = view.findViewById(R.id.tvShiftSubtitleWorked);

        tvStartTimeVal = view.findViewById(R.id.tvStartTimeVal);
        tvStartDateVal = view.findViewById(R.id.tvStartDateVal);
        tvWorkedDurationVal = view.findViewById(R.id.tvWorkedDurationVal);
        tvWorkedNoteVal = view.findViewById(R.id.tvWorkedNoteVal);

        tvShiftCheckins = view.findViewById(R.id.tv_shift_checkins);
        tvShiftCollected = view.findViewById(R.id.tv_shift_collected);
        tvShiftManual = view.findViewById(R.id.tv_shift_manual);

        btnEndShiftReport = view.findViewById(R.id.btn_end_shift_report);
        btnReceiveShift = view.findViewById(R.id.btn_receive_shift);
        btnConfirmReceiveHandover = view.findViewById(R.id.btn_confirm_receive_handover);
        btnViewHandoverHistory = view.findViewById(R.id.btn_view_handover_history);
    }

    private String getStaffShiftKey(String suffix) {
        if (getContext() == null) return suffix;
        User user = FirebaseUserHelper.getLoggedInUser(getContext());
        String phone = user != null && user.getPhoneNumber() != null ? user.getPhoneNumber() : "guest";
        return suffix + "_" + phone;
    }

    private void loadShiftStateFromPrefs() {
        if (getContext() == null) return;
        SharedPreferences pref = getContext().getSharedPreferences(PREF_SHIFT, Context.MODE_PRIVATE);

        String userKey = getStaffShiftKey(KEY_IN_SHIFT);
        String timeKey = getStaffShiftKey(KEY_START_TIME);

        User user = FirebaseUserHelper.getLoggedInUser(getContext());
        String currentPhone = user != null && user.getPhoneNumber() != null ? user.getPhoneNumber() : "";

        // Tạm thời khởi tạo tài khoản demo 0933333333 (Lê Hoàng Tối) ở trạng thái Đang trong ca
        if ("0933333333".equals(currentPhone) && !pref.contains(userKey)) {
            pref.edit().putBoolean(userKey, true).putLong(timeKey, System.currentTimeMillis() - (1000 * 60 * 45)).apply();
        }

        ShiftHandoverState handover = StaffDataStore.getShiftHandover();
        if (ShiftHandoverState.STATUS_CONFIRMED.equals(handover.getStatus())) {
            String senderPhone = handover.getSenderPhone();

            if (senderPhone != null && !senderPhone.isEmpty() && senderPhone.equalsIgnoreCase(currentPhone)) {
                pref.edit().putBoolean(userKey, false).putLong(timeKey, 0).apply();
            }
        }

        isInShift = pref.getBoolean(userKey, false);
        shiftStartTimeMillis = pref.getLong(timeKey, 0);
    }

    private void saveShiftStateToPrefs(boolean inShift, long startTime) {
        if (getContext() == null) return;
        SharedPreferences pref = getContext().getSharedPreferences(PREF_SHIFT, Context.MODE_PRIVATE);
        String userKey = getStaffShiftKey(KEY_IN_SHIFT);
        String timeKey = getStaffShiftKey(KEY_START_TIME);
        pref.edit()
                .putBoolean(userKey, inShift)
                .putLong(timeKey, startTime)
                .apply();
        isInShift = inShift;
        shiftStartTimeMillis = startTime;
    }

    private void detectStaffShift() {
        if (getContext() == null) return;
        User user = FirebaseUserHelper.getLoggedInUser(requireContext());
        String phone = user != null ? user.getPhoneNumber() : "";
        String name = user != null ? user.getFullName() : "";

        if ("0911111111".equals(phone) || name.contains("Sáng")) {
            shiftName = "Ca sáng 06:00 – 14:00";
            shiftPillText = "Ca 06–14h";
            defaultStartTimeStr = "06:00";
        } else if ("0922222222".equals(phone) || name.contains("Chiều")) {
            shiftName = "Ca chiều 14:00 – 22:00";
            shiftPillText = "Ca 14–22h";
            defaultStartTimeStr = "14:00";
        } else if ("0933333333".equals(phone) || name.contains("Tối")) {
            shiftName = "Ca tối 22:00 – 06:00";
            shiftPillText = "Ca 22–06h";
            defaultStartTimeStr = "22:00";
        } else {
            // Theo giờ hệ thống thực tế
            int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
            if (hour >= 6 && hour < 14) {
                shiftName = "Ca sáng 06:00 – 14:00";
                shiftPillText = "Ca 06–14h";
                defaultStartTimeStr = "06:00";
            } else if (hour >= 14 && hour < 22) {
                shiftName = "Ca chiều 14:00 – 22:00";
                shiftPillText = "Ca 14–22h";
                defaultStartTimeStr = "14:00";
            } else {
                shiftName = "Ca tối 22:00 – 06:00";
                shiftPillText = "Ca 22–06h";
                defaultStartTimeStr = "22:00";
            }
        }
    }

    private void startRealtimeClock() {
        clockRunnable = new Runnable() {
            @Override
            public void run() {
                updateRealtimeClockUI();
                timeHandler.postDelayed(this, 1000);
            }
        };
        timeHandler.post(clockRunnable);
    }

    private void updateRealtimeClockUI() {
        if (isDetached() || getContext() == null) return;

        long now = System.currentTimeMillis();
        SimpleDateFormat sdfHeader = new SimpleDateFormat("EEE, dd/MM/yyyy - HH:mm", new Locale("vi", "VN"));
        String headerDateStr = "Cụm sân Thăng Long · " + sdfHeader.format(new Date(now));
        if (tvRealtimeHeaderDate != null) {
            tvRealtimeHeaderDate.setText(headerDateStr);
        }

        SimpleDateFormat sdfDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        SimpleDateFormat sdfTime = new SimpleDateFormat("HH:mm", Locale.getDefault());

        if (isInShift) {
            long startTime = shiftStartTimeMillis > 0 ? shiftStartTimeMillis : now;
            long diffMs = Math.max(0, now - startTime);

            long hours = diffMs / (1000 * 60 * 60);
            long minutes = (diffMs % (1000 * 60 * 60)) / (1000 * 60);

            String workedDurationStr = hours + "g " + String.format(Locale.getDefault(), "%02dp", minutes);
            String timeWorkedFull = "Đã làm " + workedDurationStr + " - " + sdfTime.format(new Date(now));

            if (tvShiftSubtitleWorked != null) tvShiftSubtitleWorked.setText(timeWorkedFull);
            if (tvStartTimeVal != null) tvStartTimeVal.setText(sdfTime.format(new Date(startTime)));
            if (tvStartDateVal != null) tvStartDateVal.setText(sdfDate.format(new Date(startTime)));
            if (tvWorkedDurationVal != null) tvWorkedDurationVal.setText(workedDurationStr);
            if (tvWorkedNoteVal != null) tvWorkedNoteVal.setText("Đủ 8h");
        } else {
            if (tvShiftSubtitleWorked != null) tvShiftSubtitleWorked.setText("Chưa nhận ca · Bấm 'Nhận ca & đối soát quỹ' để bắt đầu");
            if (tvStartTimeVal != null) tvStartTimeVal.setText("--:--");
            if (tvStartDateVal != null) tvStartDateVal.setText(sdfDate.format(new Date(now)));
            if (tvWorkedDurationVal != null) tvWorkedDurationVal.setText("0g 00p");
            if (tvWorkedNoteVal != null) tvWorkedNoteVal.setText("Chưa vào ca");
        }
    }

    private boolean isCurrentTimeWithinShiftWindow() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        int minute = Calendar.getInstance().get(Calendar.MINUTE);
        double totalHours = hour + (minute / 60.0);

        if (shiftName.contains("Ca sáng") || "06:00".equals(defaultStartTimeStr)) {
            return totalHours >= 5.5 && totalHours <= 14.5;
        } else if (shiftName.contains("Ca chiều") || "14:00".equals(defaultStartTimeStr)) {
            return totalHours >= 13.5 && totalHours <= 22.5;
        } else if (shiftName.contains("Ca tối") || "22:00".equals(defaultStartTimeStr)) {
            return totalHours >= 21.5 || totalHours <= 6.5;
        }
        return true;
    }

    private boolean checkHandoverReceiverAuthorization() {
        ShiftHandoverState handover = StaffDataStore.getShiftHandover();
        String status = handover.getStatus();

        // Ca sáng (ca đầu tiên trong ngày): Không bắt buộc phải có phiếu bàn giao từ ca trước
        if (shiftName.contains("Ca sáng") || "06:00".equals(defaultStartTimeStr)) {
            return true;
        }

        // Ca chiều & Ca tối: Bắt buộc nhân viên ca trước phải gửi phiếu bàn giao ca
        if (status == null || ShiftHandoverState.STATUS_DRAFT.equals(status)) {
            Toast.makeText(getContext(), "Chưa có phiếu bàn giao ca từ nhân viên ca trước. Vui lòng chờ nhân viên ca trước gửi phiếu bàn giao!", Toast.LENGTH_LONG).show();
            return false;
        }

        if (ShiftHandoverState.STATUS_SENT.equals(status) || ShiftHandoverState.STATUS_DISCREPANCY.equals(status)) {
            if (getContext() == null) return true;
            User currentUser = FirebaseUserHelper.getLoggedInUser(getContext());
            String loggedInName = currentUser != null && currentUser.getFullName() != null ? currentUser.getFullName() : "";
            String receiverName = handover.getReceiverDisplayName() != null ? handover.getReceiverDisplayName() : "";

            if (!loggedInName.isEmpty() && !receiverName.isEmpty()) {
                String cleanLogged = loggedInName.toLowerCase().replaceAll("[^a-z0-9]", "");
                String cleanReceiver = receiverName.toLowerCase().replaceAll("[^a-z0-9]", "");

                if (!cleanLogged.contains(cleanReceiver) && !cleanReceiver.contains(cleanLogged)) {
                    Toast.makeText(getContext(), "Phiếu bàn giao ca này được gửi cho " + handover.getReceiverDisplayName() + ". Bạn không có quyền nhận ca này!", Toast.LENGTH_LONG).show();
                    return false;
                }
            }
        }
        return true;
    }

    private void setupListeners() {
        // NÚT NHẬN CA / ĐỐI SOÁT QUỸ
        if (btnReceiveShift != null) {
            btnReceiveShift.setOnClickListener(v -> {
                if (!isInShift) {
                    if (!isCurrentTimeWithinShiftWindow()) {
                        Toast.makeText(getContext(), "Hiện tại chưa đến giờ ca làm (" + shiftName + ") của bạn! Bạn chỉ được phép nhận ca đúng khung giờ phân công.", Toast.LENGTH_LONG).show();
                        return;
                    }
                    if (!checkHandoverReceiverAuthorization()) {
                        return;
                    }
                    saveShiftStateToPrefs(true, System.currentTimeMillis());
                    Toast.makeText(getContext(), "Đã nhận ca thành công! Bắt đầu tính giờ ca làm.", Toast.LENGTH_SHORT).show();
                    updateUI();
                } else {
                    Intent intent = new Intent(getActivity(), ReceiveShiftFundActivity.class);
                    startActivity(intent);
                }
            });
        }

        // NÚT BÀN GIAO CA (KHI ĐANG TRONG CA)
        if (btnEndShiftReport != null) {
            btnEndShiftReport.setOnClickListener(v -> {
                String status = StaffDataStore.getShiftHandover().getStatus();
                if (ShiftHandoverState.STATUS_DRAFT.equals(status)) {
                    startActivity(new Intent(getActivity(), ShiftHandoverActivity.class));
                } else {
                    startActivity(new Intent(getActivity(), ShiftHandoverConfirmActivity.class));
                }
            });
        }

        if (btnConfirmReceiveHandover != null) {
            btnConfirmReceiveHandover.setOnClickListener(v -> {
                if (!checkHandoverReceiverAuthorization()) {
                    return;
                }
                Intent intent = new Intent(getActivity(), ReceiveHandoverConfirmActivity.class);
                startActivity(intent);
            });
        }

        if (btnViewHandoverHistory != null) {
            btnViewHandoverHistory.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), HandoverHistoryActivity.class);
                startActivity(intent);
            });
        }
    }

    private void updateUI() {
        if (tvShiftCheckins != null) {
            tvShiftCheckins.setText(String.valueOf(StaffDataStore.getCheckInCount()));
        }
        if (tvShiftCollected != null) {
            tvShiftCollected.setText(String.valueOf(StaffDataStore.getCollectedOrders()));
        }
        if (tvShiftManual != null) {
            tvShiftManual.setText(String.valueOf(StaffDataStore.getManualOrders()));
        }

        if (tvShiftTitle != null) {
            tvShiftTitle.setText(shiftName);
        }

        if (isInShift) {
            // TRẠNG THÁI: ĐANG TRONG CA
            if (cardActiveShift != null) {
                cardActiveShift.setCardBackgroundColor(Color.parseColor("#0C4A2B"));
            }
            if (tvShiftStatusBadge != null) {
                tvShiftStatusBadge.setText("● Đang trong ca");
                tvShiftStatusBadge.setTextColor(Color.parseColor("#A3E635"));
            }
            if (tvShiftPillBadge != null) {
                tvShiftPillBadge.setText(shiftPillText);
                tvShiftPillBadge.setTextColor(Color.parseColor("#0C4A2B"));
                tvShiftPillBadge.setBackgroundResource(R.drawable.bg_badge_white_pill);
            }

            // Nút "Bàn giao ca cho nhân viên ca sau" hiển thị Primary nổi bật
            if (btnEndShiftReport != null) {
                btnEndShiftReport.setVisibility(View.VISIBLE);
                btnEndShiftReport.setText("Bàn giao ca cho nhân viên ca sau");
                btnEndShiftReport.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#0C4A2B")));
            }
            if (btnReceiveShift != null) {
                btnReceiveShift.setVisibility(View.VISIBLE);
                btnReceiveShift.setText("Đối soát quỹ ca làm");
            }
        } else {
            // TRẠNG THÁI: CHƯA NHẬN CA
            if (cardActiveShift != null) {
                cardActiveShift.setCardBackgroundColor(Color.parseColor("#374151"));
            }
            if (tvShiftStatusBadge != null) {
                tvShiftStatusBadge.setText("Chưa nhận ca");
                tvShiftStatusBadge.setTextColor(Color.parseColor("#E5E7EB"));
            }
            if (tvShiftPillBadge != null) {
                tvShiftPillBadge.setText("Chưa vào ca");
                tvShiftPillBadge.setTextColor(Color.parseColor("#374151"));
                tvShiftPillBadge.setBackgroundResource(R.drawable.bg_badge_white_pill);
            }

            // Nút "Nhận ca & đối soát quỹ" hiển thị Primary nổi bật
            if (btnReceiveShift != null) {
                btnReceiveShift.setVisibility(View.VISIBLE);
                btnReceiveShift.setText("Nhận ca & đối soát quỹ");
            }
            if (btnEndShiftReport != null) {
                btnEndShiftReport.setVisibility(View.GONE);
            }
        }

        updateRealtimeClockUI();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadShiftStateFromPrefs();
        detectStaffShift();
        updateUI();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (clockRunnable != null) {
            timeHandler.removeCallbacks(clockRunnable);
        }
    }
}
