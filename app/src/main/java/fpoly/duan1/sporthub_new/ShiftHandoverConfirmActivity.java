package fpoly.duan1.sporthub_new;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomsheet.BottomSheetDialog;

import fpoly.duan1.sporthub_new.helper.StaffDataStore;
import fpoly.duan1.sporthub_new.model.ShiftHandoverState;

public class ShiftHandoverConfirmActivity extends AppCompatActivity {

    private TextView tvStepperHeader;
    private TextView tvStep3Circle;
    private TextView tvStep3Status;

    private TextView tvConfirmSubtitle;
    private TextView tvBadgeFacility;
    private TextView tvBadgeStatus;

    private LinearLayout layoutDraftContent;
    private LinearLayout layoutSentContent;

    // Draft views
    private TextView tvDraftOrdersCount;
    private TextView tvDraftTotalRevenue;
    private TextView tvDraftBreakdown;
    private TextView tvDraftCashAmount;
    private TextView tvDraftDiscrepancyPill;
    private TextView tvDraftReceiver;
    private TextView tvDraftLogTitle;
    private TextView tvDraftLogSub;
    private TextView tvDraftReceiverLogTitle;
    private TextView tvDraftNotice;

    // Sent views
    private ImageView ivSentSuccessIcon;
    private TextView tvSentCardTitle;
    private TextView tvSentCardSubtitle;
    private TextView tvTimeline1Title;
    private TextView tvTimeline1Sub;
    private TextView tvTimeline2Title;
    private TextView tvTimeline2Sub;
    private LinearLayout rowTimelineReceiverOpen;
    private ImageView ivTimeline3Dot;
    private TextView tvTimeline3Title;
    private TextView tvTimeline3Sub;
    private View viewTimeline4Dot;
    private TextView tvTimeline4Title;
    private TextView tvTimeline4Sub;
    private TextView tvSentNotice;

    // Bottom bar views
    private TextView tvBottomCaption;
    private Button btnBottomSecondary;
    private Button btnBottomPrimary;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_shift_handover_confirm);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainShiftHandoverConfirm), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bindViews();
        styleStepperHeader();

        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (rowTimelineReceiverOpen != null) {
            rowTimelineReceiverOpen.setOnClickListener(v -> {
                Intent intent = new Intent(ShiftHandoverConfirmActivity.this, ReceiveHandoverConfirmActivity.class);
                startActivity(intent);
            });
        }

        renderState();
    }

    @Override
    protected void onResume() {
        super.onResume();
        renderState();
    }

    private void bindViews() {
        tvStepperHeader = findViewById(R.id.tvStepperHeader);
        tvStep3Circle = findViewById(R.id.tvStep3Circle);
        tvStep3Status = findViewById(R.id.tvStep3Status);

        tvConfirmSubtitle = findViewById(R.id.tvConfirmSubtitle);
        tvBadgeFacility = findViewById(R.id.tvBadgeFacility);
        tvBadgeStatus = findViewById(R.id.tvBadgeStatus);

        layoutDraftContent = findViewById(R.id.layoutDraftContent);
        layoutSentContent = findViewById(R.id.layoutSentContent);

        tvDraftOrdersCount = findViewById(R.id.tvDraftOrdersCount);
        tvDraftTotalRevenue = findViewById(R.id.tvDraftTotalRevenue);
        tvDraftBreakdown = findViewById(R.id.tvDraftBreakdown);
        tvDraftCashAmount = findViewById(R.id.tvDraftCashAmount);
        tvDraftDiscrepancyPill = findViewById(R.id.tvDraftDiscrepancyPill);
        tvDraftReceiver = findViewById(R.id.tvDraftReceiver);
        tvDraftLogTitle = findViewById(R.id.tvDraftLogTitle);
        tvDraftLogSub = findViewById(R.id.tvDraftLogSub);
        tvDraftReceiverLogTitle = findViewById(R.id.tvDraftReceiverLogTitle);
        tvDraftNotice = findViewById(R.id.tvDraftNotice);

        ivSentSuccessIcon = findViewById(R.id.ivSentSuccessIcon);
        tvSentCardTitle = findViewById(R.id.tvSentCardTitle);
        tvSentCardSubtitle = findViewById(R.id.tvSentCardSubtitle);
        tvTimeline1Title = findViewById(R.id.tvTimeline1Title);
        tvTimeline1Sub = findViewById(R.id.tvTimeline1Sub);
        tvTimeline2Title = findViewById(R.id.tvTimeline2Title);
        tvTimeline2Sub = findViewById(R.id.tvTimeline2Sub);
        rowTimelineReceiverOpen = findViewById(R.id.rowTimelineReceiverOpen);
        ivTimeline3Dot = findViewById(R.id.ivTimeline3Dot);
        tvTimeline3Title = findViewById(R.id.tvTimeline3Title);
        tvTimeline3Sub = findViewById(R.id.tvTimeline3Sub);
        viewTimeline4Dot = findViewById(R.id.viewTimeline4Dot);
        tvTimeline4Title = findViewById(R.id.tvTimeline4Title);
        tvTimeline4Sub = findViewById(R.id.tvTimeline4Sub);
        tvSentNotice = findViewById(R.id.tvSentNotice);

        tvBottomCaption = findViewById(R.id.tvBottomCaption);
        btnBottomSecondary = findViewById(R.id.btnBottomSecondary);
        btnBottomPrimary = findViewById(R.id.btnBottomPrimary);
    }

    private void styleStepperHeader() {
        if (tvStepperHeader == null) return;
        String title = "Các bước bàn giao ";
        String sub = "Hoàn tất từng bước trước khi gửi cho người nhận.";
        SpannableStringBuilder ssb = new SpannableStringBuilder(title + sub);
        ssb.setSpan(new StyleSpan(Typeface.BOLD), 0, title.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ssb.setSpan(new ForegroundColorSpan(0xFF111827), 0, title.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ssb.setSpan(new AbsoluteSizeSpan(16, true), 0, title.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        tvStepperHeader.setText(ssb);
    }

    private void renderState() {
        ShiftHandoverState state = StaffDataStore.getShiftHandover();
        String sender = StaffDataStore.getStaffName();
        String receiverShort = state.getReceiverShortName();
        String facilityShort = StaffDataStore.getShortFacilityName();
        int collectedOrders = StaffDataStore.getCollectedOrders();

        tvConfirmSubtitle.setText(sender + " · " + state.getShiftTime() + " · " + state.getShiftDate());
        tvBadgeFacility.setText(facilityShort);

        String status = state.getStatus();
        if (ShiftHandoverState.STATUS_DRAFT.equals(status)) {
            renderDraftUi(state, sender, receiverShort, collectedOrders);
        } else {
            renderSentOrFinishedUi(state, sender, receiverShort, status);
        }
    }

    private void renderDraftUi(ShiftHandoverState state, String sender, String receiverShort, int collectedOrders) {
        layoutDraftContent.setVisibility(View.VISIBLE);
        layoutSentContent.setVisibility(View.GONE);

        // Stepper step 3
        tvStep3Circle.setBackgroundResource(R.drawable.bg_staff_stepper_green_outline);
        tvStep3Circle.setTextColor(0xFF0F764A);
        tvStep3Status.setText("Chưa hoàn\ntất");
        tvStep3Status.setTextColor(0xFFB45309);

        // Status badge
        tvBadgeStatus.setText("Bản nháp · Chưa gửi");
        tvBadgeStatus.setBackgroundResource(R.drawable.bg_badge_orange_pill);
        tvBadgeStatus.setTextColor(0xFFB45309);

        // Hero & summary
        tvDraftOrdersCount.setText(collectedOrders + " đơn đã thu");
        tvDraftTotalRevenue.setText(ShiftHandoverState.formatMoney(state.getTotalRevenue()));
        tvDraftBreakdown.setText("Tiền mặt " + ShiftHandoverState.formatMoney(state.getCashActual())
                + " · Chuyển khoản " + ShiftHandoverState.formatMoney(state.getTransferAmount()));

        tvDraftCashAmount.setText(ShiftHandoverState.formatMoney(state.getCashActual()));
        bindDiscrepancyPill(tvDraftDiscrepancyPill, state.getDiscrepancy());
        tvDraftReceiver.setText(state.getReceiverDisplayName());

        // History card
        tvDraftLogTitle.setText(state.getDraftTime() + " · " + sender + " lập bản nháp");
        tvDraftLogSub.setText("Người gửi: " + sender + " · Chưa gửi bàn giao.");
        tvDraftReceiverLogTitle.setText("Người nhận: " + receiverShort);
        tvDraftNotice.setText("Sau khi gửi: Chờ " + receiverShort + " xác nhận. Chỉ kết thúc bàn giao khi người nhận xác nhận đủ tiền, thiết bị và công việc tồn.");

        // Bottom bar
        tvBottomCaption.setText("Ca chưa kết thúc bàn giao · Chờ xác nhận từ người nhận sau khi gửi.");
        btnBottomSecondary.setText("Lưu nháp");
        btnBottomPrimary.setText("Gửi bàn giao");

        btnBottomSecondary.setOnClickListener(v -> {
            Toast.makeText(this, "Đã lưu bản nháp bàn giao ca!", Toast.LENGTH_SHORT).show();
            finish();
        });

        btnBottomPrimary.setOnClickListener(v -> showConfirmSendBottomSheet());
    }

    private void renderSentOrFinishedUi(ShiftHandoverState state, String sender, String receiverShort, String status) {
        layoutDraftContent.setVisibility(View.GONE);
        layoutSentContent.setVisibility(View.VISIBLE);

        boolean isConfirmed = ShiftHandoverState.STATUS_CONFIRMED.equals(status);
        boolean isDiscrepancy = ShiftHandoverState.STATUS_DISCREPANCY.equals(status);

        // Timeline 1 & 2 (always completed)
        tvTimeline1Title.setText(state.getDraftTime() + " · " + sender + " lập bản nháp");
        tvTimeline1Sub.setText("Người gửi: " + sender);

        tvTimeline2Title.setText(state.getSentTime() + " · " + sender + " gửi bàn giao");
        tvTimeline2Sub.setText("Tiền mặt " + ShiftHandoverState.formatMoney(state.getCashActual()) + " · 1 việc tồn");

        if (isConfirmed) {
            // Stepper step 3 completed
            tvStep3Circle.setBackgroundResource(R.drawable.bg_staff_stepper_green_filled);
            tvStep3Circle.setTextColor(Color.WHITE);
            tvStep3Status.setText("Hoàn tất");
            tvStep3Status.setTextColor(0xFF0F764A);

            tvBadgeStatus.setText("Đã xác nhận");
            tvBadgeStatus.setBackgroundResource(R.drawable.bg_badge_green_pill);
            tvBadgeStatus.setTextColor(0xFF065F46);

            ivSentSuccessIcon.setImageResource(R.drawable.ic_success_check_lime);
            tvSentCardTitle.setText(receiverShort + " đã xác nhận bàn giao");
            String timeLabel = state.getConfirmedTime().isEmpty() ? state.getSentTime() : state.getConfirmedTime();
            tvSentCardSubtitle.setText("Hoàn tất lúc " + timeLabel + " · Đã gửi báo cáo cho Chủ sân");

            ivTimeline3Dot.setImageResource(R.drawable.bg_staff_dot_green);
            tvTimeline3Title.setText(receiverShort + " đã mở yêu cầu");
            tvTimeline3Sub.setText("Đã kiểm đếm tiền mặt " + ShiftHandoverState.formatMoney(state.getReceiverActualCash()));

            viewTimeline4Dot.setBackgroundResource(R.drawable.bg_staff_dot_green);
            tvTimeline4Title.setText(timeLabel + " · " + receiverShort + " xác nhận");
            tvTimeline4Sub.setText("Đã xác nhận đủ tiền, thiết bị và công việc tồn.");

            tvSentNotice.setText("Bàn giao ca đã hoàn tất. Báo cáo ca của " + sender + " đã được gửi cho Chủ sân.");

            tvBottomCaption.setText("Ca đã kết thúc bàn giao · Hoàn tất đối chiếu giữa " + sender + " và " + receiverShort + ".");
            btnBottomSecondary.setText("Lịch sử");
            btnBottomPrimary.setText("Về trang chủ");

            btnBottomSecondary.setOnClickListener(v -> {
                startActivity(new Intent(this, HandoverHistoryActivity.class));
            });
            btnBottomPrimary.setOnClickListener(v -> navigateToStaffHome());
        } else if (isDiscrepancy) {
            tvStep3Circle.setBackgroundResource(R.drawable.bg_staff_stepper_green_outline);
            tvStep3Circle.setTextColor(0xFFDC2626);
            tvStep3Status.setText("Chênh lệch");
            tvStep3Status.setTextColor(0xFFDC2626);

            tvBadgeStatus.setText("Báo chênh lệch");
            tvBadgeStatus.setBackgroundResource(R.drawable.bg_badge_red_pill);
            tvBadgeStatus.setTextColor(0xFFDC2626);

            ivSentSuccessIcon.setImageResource(R.drawable.ic_warning_circle);
            tvSentCardTitle.setText(receiverShort + " báo chênh lệch bàn giao");
            String diffText = ShiftHandoverState.formatSignedMoney(state.getReceiverDiscrepancy());
            tvSentCardSubtitle.setText("Chênh lệch thực đếm: " + diffText + " · Cần kiểm tra lại");

            ivTimeline3Dot.setImageResource(R.drawable.bg_staff_dot_green);
            tvTimeline3Title.setText(receiverShort + " đã mở yêu cầu");
            tvTimeline3Sub.setText("Thực đếm: " + ShiftHandoverState.formatMoney(state.getReceiverActualCash()));

            viewTimeline4Dot.setBackgroundResource(R.drawable.ic_circle_amber_outline);
            tvTimeline4Title.setText(receiverShort + " báo chênh lệch (" + diffText + ")");
            String reason = state.getDiscrepancyReason().isEmpty()
                    ? "Cần đối chiếu lại tiền mặt trước khi xác nhận."
                    : state.getDiscrepancyReason();
            tvTimeline4Sub.setText(reason);

            tvSentNotice.setText("Có chênh lệch khi bàn giao. Nhấn \"Kiểm tra nhận\" để đối chiếu lại hoặc liên hệ Chủ sân.");

            tvBottomCaption.setText("Ca chưa kết thúc bàn giao · Cần xử lý chênh lệch tiền mặt.");
            btnBottomSecondary.setText("Kiểm tra nhận");
            btnBottomPrimary.setText("Về trang chủ");

            btnBottomSecondary.setOnClickListener(v -> {
                startActivity(new Intent(this, ReceiveHandoverConfirmActivity.class));
            });
            btnBottomPrimary.setOnClickListener(v -> navigateToStaffHome());
        } else {
            // STATUS_SENT (Exact match of Image 3)
            tvStep3Circle.setBackgroundResource(R.drawable.bg_staff_stepper_green_outline);
            tvStep3Circle.setTextColor(0xFF0F764A);
            tvStep3Status.setText("Chờ " + receiverShort + " xác\nnhận");
            tvStep3Status.setTextColor(0xFFB45309);

            tvBadgeStatus.setText("Đã gửi · Chờ xác nhận");
            tvBadgeStatus.setBackgroundResource(R.drawable.bg_badge_blue_soft_pill);
            tvBadgeStatus.setTextColor(0xFF1D4ED8);

            ivSentSuccessIcon.setImageResource(R.drawable.ic_success_check_lime);
            tvSentCardTitle.setText("Đã gửi bàn giao cho " + receiverShort);
            tvSentCardSubtitle.setText("Gửi lúc " + state.getSentTime() + ", trước hạn nộp báo cáo " + state.getDeadlineTime());

            ivTimeline3Dot.setImageResource(R.drawable.ic_circle_amber_outline);
            tvTimeline3Title.setText(receiverShort + " nhận yêu cầu");
            tvTimeline3Sub.setText("Chờ " + receiverShort + " mở yêu cầu");

            viewTimeline4Dot.setBackgroundResource(R.drawable.bg_staff_dot_gray_outline);
            tvTimeline4Title.setText(receiverShort + " xác nhận");
            tvTimeline4Sub.setText("Chưa xác nhận đủ tiền, thiết bị, công việc tồn");

            tvSentNotice.setText("Bàn giao chỉ hoàn tất khi " + receiverShort + " xác nhận. Bạn vẫn đang trong ca cho đến lúc đó.");

            tvBottomCaption.setText("Ca chưa kết thúc bàn giao · Chờ xác nhận từ người nhận.");
            btnBottomSecondary.setText("Nhắc " + receiverShort);
            btnBottomPrimary.setText("Về trang chủ");

            btnBottomSecondary.setOnClickListener(v -> {
                StaffDataStore.remindHandoverReceiver();
                new AlertDialog.Builder(this)
                        .setTitle("Đã gửi lời nhắc cho " + receiverShort)
                        .setMessage("Đã gửi thông báo nhắc " + receiverShort + " mở yêu cầu xác nhận nhận bàn giao.\n\nBạn có muốn mở màn hình xác nhận nhận bàn giao của " + receiverShort + " để kiểm tra ngay?")
                        .setPositiveButton("Mở màn hình " + receiverShort, (dialog, which) -> {
                            startActivity(new Intent(this, ReceiveHandoverConfirmActivity.class));
                        })
                        .setNegativeButton("Đóng", null)
                        .show();
            });

            btnBottomPrimary.setOnClickListener(v -> navigateToStaffHome());
        }
    }

    private void showConfirmSendBottomSheet() {
        ShiftHandoverState state = StaffDataStore.getShiftHandover();
        String receiverShort = state.getReceiverShortName();

        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View sheetView = LayoutInflater.from(this).inflate(R.layout.dialog_confirm_send_handover, null);
        dialog.setContentView(sheetView);

        // Transparent parent so rounded top corners render cleanly
        View parent = (View) sheetView.getParent();
        if (parent != null) {
            parent.setBackgroundColor(Color.TRANSPARENT);
        }

        TextView tvDialogTitle = sheetView.findViewById(R.id.tvDialogTitle);
        TextView tvDialogSubtitle = sheetView.findViewById(R.id.tvDialogSubtitle);
        TextView tvDialogCash = sheetView.findViewById(R.id.tvDialogCash);
        TextView tvDialogDiscrepancy = sheetView.findViewById(R.id.tvDialogDiscrepancy);
        TextView tvDialogPendingTask = sheetView.findViewById(R.id.tvDialogPendingTask);
        TextView tvDialogReceiver = sheetView.findViewById(R.id.tvDialogReceiver);
        TextView tvDialogLockHint = sheetView.findViewById(R.id.tvDialogLockHint);
        View rowDialogConfirmCheck = sheetView.findViewById(R.id.rowDialogConfirmCheck);
        ImageView ivDialogConfirmCheck = sheetView.findViewById(R.id.ivDialogConfirmCheck);
        Button btnDialogReview = sheetView.findViewById(R.id.btnDialogReview);
        Button btnDialogSend = sheetView.findViewById(R.id.btnDialogSend);

        tvDialogTitle.setText("Gửi bàn giao cho " + receiverShort + "?");
        tvDialogSubtitle.setText(receiverShort + " sẽ nhận yêu cầu và cần xác nhận đủ tiền, thiết bị và công việc tồn.");
        tvDialogCash.setText(ShiftHandoverState.formatMoney(state.getCashActual()));
        bindDiscrepancyPill(tvDialogDiscrepancy, state.getDiscrepancy());
        tvDialogPendingTask.setText(state.getPendingTask());
        tvDialogReceiver.setText(state.getReceiverDisplayName());
        tvDialogLockHint.setText("Sau khi gửi, số liệu bị khóa cho đến khi " + receiverShort + " xác nhận.");
        btnDialogSend.setText("Gửi cho " + receiverShort);

        final boolean[] isConfirmedChecked = {true};
        rowDialogConfirmCheck.setOnClickListener(v -> {
            isConfirmedChecked[0] = !isConfirmedChecked[0];
            ivDialogConfirmCheck.setImageResource(
                    isConfirmedChecked[0] ? R.drawable.ic_check_box_checked : R.drawable.ic_staff_checkbox_unchecked
            );
            btnDialogSend.setAlpha(isConfirmedChecked[0] ? 1.0f : 0.5f);
        });

        btnDialogReview.setOnClickListener(v -> dialog.dismiss());

        btnDialogSend.setOnClickListener(v -> {
            if (!isConfirmedChecked[0]) {
                Toast.makeText(this, "Vui lòng xác nhận số liệu và ghi chú là đúng trước khi gửi.", Toast.LENGTH_SHORT).show();
                return;
            }
            StaffDataStore.sendShiftHandover();
            dialog.dismiss();
            renderState();
            Toast.makeText(this, "Đã gửi bàn giao cho " + receiverShort + "!", Toast.LENGTH_SHORT).show();
        });

        dialog.show();
    }

    private void bindDiscrepancyPill(TextView pill, long diff) {
        if (diff == 0) {
            pill.setText("0đ · Khớp");
            pill.setBackgroundResource(R.drawable.bg_badge_green_pill);
            pill.setTextColor(0xFF065F46);
        } else {
            pill.setText(ShiftHandoverState.formatSignedMoney(diff) + " · Lệch");
            pill.setBackgroundResource(R.drawable.bg_badge_red_pill);
            pill.setTextColor(0xFFDC2626);
        }
    }

    private void navigateToStaffHome() {
        Intent intent = new Intent(this, StaffMainActivity.class);
        intent.putExtra("TARGET_TAB", R.id.nav_home);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}
