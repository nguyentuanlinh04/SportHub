package fpoly.duan1.sporthub_new;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import java.util.List;

import fpoly.duan1.sporthub_new.helper.FacilityDialogHelper;
import fpoly.duan1.sporthub_new.helper.StaffDataStore;
import fpoly.duan1.sporthub_new.model.BookingOrder;

public class StaffScheduleFragment extends Fragment {

    private LinearLayout layoutBookingCardsContainer;
    private TextView tvEmptySchedule;
    private TextView tvScheduleFacility;
    private TextView tvFilterCourt;
    private TextView tvFilterStatus;
    private TextView tvStatTotal;
    private TextView tvStatPlaying;
    private TextView tvStatWaiting;

    private String selectedCourtFilter = "Tất cả sân";
    private String selectedStatusFilter = "Tất cả trạng thái";
    private String searchQuery = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_staff_schedule, container, false);

        layoutBookingCardsContainer = view.findViewById(R.id.layout_booking_cards_container);
        tvEmptySchedule = view.findViewById(R.id.tv_empty_schedule);

        tvStatTotal = view.findViewById(R.id.tv_stat_total);
        tvStatPlaying = view.findViewById(R.id.tv_stat_playing);
        tvStatWaiting = view.findViewById(R.id.tv_stat_waiting);

        tvScheduleFacility = view.findViewById(R.id.tv_schedule_facility);
        if (tvScheduleFacility != null) {
            tvScheduleFacility.setText(StaffDataStore.getCurrentFacility());
        }

        View layoutFacilitySelector = view.findViewById(R.id.layout_facility_selector);
        if (layoutFacilitySelector != null) {
            layoutFacilitySelector.setOnClickListener(v -> showFacilitySelectorDialog());
        }

        tvFilterCourt = view.findViewById(R.id.tv_filter_court);
        View layoutFilterCourt = view.findViewById(R.id.layout_filter_court);
        if (layoutFilterCourt != null) {
            layoutFilterCourt.setOnClickListener(v -> {
                String[] courts = {"Tất cả sân", "Sân 5-A", "Sân 5-B", "Sân 7-1", "Sân 11"};
                new AlertDialog.Builder(requireContext())
                        .setTitle("Lọc theo sân")
                        .setItems(courts, (dialog, which) -> {
                            selectedCourtFilter = courts[which];
                            if (tvFilterCourt != null) tvFilterCourt.setText(selectedCourtFilter);
                            renderBookings();
                        })
                        .show();
            });
        }

        tvFilterStatus = view.findViewById(R.id.tv_filter_status);
        View layoutFilterStatus = view.findViewById(R.id.layout_filter_status);
        if (layoutFilterStatus != null) {
            layoutFilterStatus.setOnClickListener(v -> {
                String[] statuses = {"Tất cả trạng thái", "Đang đá", "Chờ check-in", "Sắp tới", "Hoàn thành"};
                new AlertDialog.Builder(requireContext())
                        .setTitle("Lọc theo trạng thái")
                        .setItems(statuses, (dialog, which) -> {
                            selectedStatusFilter = statuses[which];
                            if (tvFilterStatus != null) tvFilterStatus.setText(selectedStatusFilter);
                            renderBookings();
                        })
                        .show();
            });
        }

        Button btnCreateOrder = view.findViewById(R.id.btn_create_order);
        if (btnCreateOrder != null) {
            btnCreateOrder.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), CreateOrderActivity.class);
                startActivity(intent);
            });
        }

        EditText edtSearchBooking = view.findViewById(R.id.edtSearchBooking);
        if (edtSearchBooking != null) {
            edtSearchBooking.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    searchQuery = s.toString().trim();
                    renderBookings();
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        updateStats();
        renderBookings();
        return view;
    }

    private void updateStats() {
        if (tvStatTotal != null) {
            tvStatTotal.setText(String.valueOf(StaffDataStore.getTotalOrders()));
        }
        if (tvStatPlaying != null) {
            tvStatPlaying.setText(String.valueOf(StaffDataStore.getActiveOrders()));
        }
        if (tvStatWaiting != null) {
            tvStatWaiting.setText(String.valueOf(StaffDataStore.getPendingCheckIns()));
        }
    }

    private void renderBookings() {
        if (layoutBookingCardsContainer == null || getContext() == null) return;
        layoutBookingCardsContainer.removeAllViews();

        List<BookingOrder> allOrders = StaffDataStore.getBookingList();
        int matchedCount = 0;

        for (BookingOrder order : allOrders) {
            // Check court filter
            if (!"Tất cả sân".equals(selectedCourtFilter) && !order.getCourt().equalsIgnoreCase(selectedCourtFilter)) {
                continue;
            }

            // Check status filter
            if (!"Tất cả trạng thái".equals(selectedStatusFilter) && !order.getStatus().equalsIgnoreCase(selectedStatusFilter)) {
                continue;
            }

            // Check search query
            if (!searchQuery.isEmpty()) {
                String q = searchQuery.toLowerCase();
                boolean matches = (order.getCustomerName() != null && order.getCustomerName().toLowerCase().contains(q))
                        || (order.getCustomerPhone() != null && order.getCustomerPhone().contains(q))
                        || (order.getOrderCode() != null && order.getOrderCode().toLowerCase().contains(q))
                        || (order.getCourt() != null && order.getCourt().toLowerCase().contains(q));
                if (!matches) continue;
            }

            matchedCount++;
            View cardView = LayoutInflater.from(getContext()).inflate(R.layout.item_schedule_booking, layoutBookingCardsContainer, false);

            TextView tvStartTime = cardView.findViewById(R.id.tv_item_start_time);
            TextView tvEndTime = cardView.findViewById(R.id.tv_item_end_time);
            TextView tvCourtCustomer = cardView.findViewById(R.id.tv_item_court_customer);
            TextView tvStatus = cardView.findViewById(R.id.tv_item_status);
            TextView tvSubtitle = cardView.findViewById(R.id.tv_item_subtitle);
            TextView tvPaymentBadge = cardView.findViewById(R.id.tv_item_payment_badge);

            if (tvStartTime != null) tvStartTime.setText(order.getStartTime());
            if (tvEndTime != null) tvEndTime.setText("đến " + order.getEndTime());
            if (tvCourtCustomer != null) tvCourtCustomer.setText(order.getCourt() + " · " + order.getCustomerName());

            if (tvStatus != null) {
                tvStatus.setText(order.getStatus());
                if ("Hoàn thành".equalsIgnoreCase(order.getStatus())) {
                    tvStatus.setBackgroundResource(R.drawable.bg_squircle_gray_soft);
                    tvStatus.setTextColor(0xFF4B5563);
                } else if ("Đang đá".equalsIgnoreCase(order.getStatus())) {
                    tvStatus.setBackgroundResource(R.drawable.bg_badge_lime_pill);
                    tvStatus.setTextColor(0xFF1A2E05);
                } else if ("Chờ check-in".equalsIgnoreCase(order.getStatus())) {
                    tvStatus.setBackgroundResource(R.drawable.bg_squircle_amber_soft);
                    tvStatus.setTextColor(0xFFC2410C);
                } else { // Sắp tới
                    tvStatus.setBackgroundResource(R.drawable.bg_squircle_gray_soft);
                    tvStatus.setTextColor(0xFF4B5563);
                }
            }

            if (tvSubtitle != null) {
                String sub = order.getOrderCode();
                if (order.isManual()) {
                    sub += " · Tạo thủ công · Trả sau tại sân";
                } else if ("Hoàn thành".equalsIgnoreCase(order.getStatus())) {
                    sub += " · Đã thanh toán";
                } else if ("Đang đá".equalsIgnoreCase(order.getStatus())) {
                    sub += " · Trả sau tiền mặt";
                } else if ("SH-1108-0152".equals(order.getOrderCode())) {
                    sub += " · Trước phát sinh 850.000đ";
                } else if ("Lịch cố định".equalsIgnoreCase(order.getSource())) {
                    sub = "Lịch cố định hằng tuần";
                }
                tvSubtitle.setText(sub);
            }

            if (tvPaymentBadge != null) {
                tvPaymentBadge.setText(order.getPaymentStatus());
                if ("Đã thanh toán".equalsIgnoreCase(order.getPaymentStatus())) {
                    tvPaymentBadge.setBackgroundResource(R.drawable.bg_badge_employee);
                    tvPaymentBadge.setTextColor(0xFF065F46);
                } else {
                    tvPaymentBadge.setBackgroundResource(R.drawable.bg_squircle_amber_soft);
                    tvPaymentBadge.setTextColor(0xFFB45309);
                }
            }

            cardView.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), OrderDetailsActivity.class);
                intent.putExtra("EXTRA_ORDER_CODE", order.getOrderCode());
                startActivity(intent);
            });

            layoutBookingCardsContainer.addView(cardView);
        }

        if (tvEmptySchedule != null) {
            tvEmptySchedule.setVisibility(matchedCount == 0 ? View.VISIBLE : View.GONE);
        }
    }

    private void loadLiveBookings() {
        String facility = tvScheduleFacility != null ? tvScheduleFacility.getText().toString().trim() : StaffDataStore.getCurrentFacility();
        fpoly.duan1.sporthub_new.helper.FirebaseBookingHelper.getLiveBookingsForStaff(facility, bookings -> {
            if (!isAdded() || getContext() == null) return;
            StaffDataStore.updateFromFirebaseBookings(bookings);
            updateStats();
            renderBookings();
        });
    }

    private void showFacilitySelectorDialog() {
        FacilityDialogHelper.show(getContext(), facilityName -> {
            if (tvScheduleFacility != null) {
                tvScheduleFacility.setText(facilityName);
            }
            loadLiveBookings();
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadLiveBookings();
    }
}
