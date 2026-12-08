package fpoly.duan1.sporthub_new;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import fpoly.duan1.sporthub_new.helper.StaffDataStore;
import fpoly.duan1.sporthub_new.model.ShiftHandoverState;

public class StaffShiftFragment extends Fragment {

    private TextView tvShiftCheckins;
    private TextView tvShiftCollected;
    private TextView tvShiftManual;
    private Button btnEndShiftReport;
    private Button btnConfirmReceiveHandover;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_staff_shift, container, false);

        tvShiftCheckins = view.findViewById(R.id.tv_shift_checkins);
        tvShiftCollected = view.findViewById(R.id.tv_shift_collected);
        tvShiftManual = view.findViewById(R.id.tv_shift_manual);

        btnEndShiftReport = view.findViewById(R.id.btn_end_shift_report);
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

        Button btnReceiveShift = view.findViewById(R.id.btn_receive_shift);
        if (btnReceiveShift != null) {
            btnReceiveShift.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), ReceiveShiftFundActivity.class);
                startActivity(intent);
            });
        }

        btnConfirmReceiveHandover = view.findViewById(R.id.btn_confirm_receive_handover);
        if (btnConfirmReceiveHandover != null) {
            btnConfirmReceiveHandover.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), ReceiveHandoverConfirmActivity.class);
                startActivity(intent);
            });
        }

        Button btnViewHandoverHistory = view.findViewById(R.id.btn_view_handover_history);
        if (btnViewHandoverHistory != null) {
            btnViewHandoverHistory.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), HandoverHistoryActivity.class);
                startActivity(intent);
            });
        }

        updateUI();
        return view;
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

        ShiftHandoverState handover = StaffDataStore.getShiftHandover();
        String status = handover.getStatus();
        String receiverShort = handover.getReceiverShortName();

        if (btnEndShiftReport != null) {
            if (ShiftHandoverState.STATUS_SENT.equals(status)) {
                btnEndShiftReport.setText("Đã gửi bàn giao · Chờ " + receiverShort + " xác nhận");
            } else if (ShiftHandoverState.STATUS_CONFIRMED.equals(status)) {
                btnEndShiftReport.setText("Đã hoàn tất bàn giao ca");
            } else if (ShiftHandoverState.STATUS_DISCREPANCY.equals(status)) {
                btnEndShiftReport.setText("Bàn giao có chênh lệch · Xem chi tiết");
            } else {
                btnEndShiftReport.setText("Kết thúc ca & lập báo cáo");
            }
        }

        if (btnConfirmReceiveHandover != null) {
            if (ShiftHandoverState.STATUS_SENT.equals(status)) {
                btnConfirmReceiveHandover.setText("Xác nhận nhận bàn giao (Chờ " + receiverShort + ")");
            } else if (ShiftHandoverState.STATUS_CONFIRMED.equals(status)) {
                btnConfirmReceiveHandover.setText("Xem xác nhận nhận bàn giao (Đã nhận)");
            } else {
                btnConfirmReceiveHandover.setText("Xác nhận nhận bàn giao");
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        updateUI();
    }
}
