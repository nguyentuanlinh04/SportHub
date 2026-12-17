package fpoly.duan1.sporthub_new.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import fpoly.duan1.sporthub_new.BookingTicketActivity;
import fpoly.duan1.sporthub_new.CancelBookingActivity;
import fpoly.duan1.sporthub_new.R;
import fpoly.duan1.sporthub_new.ReviewPitchActivity;
import fpoly.duan1.sporthub_new.adapter.BookingAdapter;
import fpoly.duan1.sporthub_new.model.BookingItem;

public class BookingScheduleFragment extends Fragment {

    private TextView tvTabUpcoming, tvTabCompleted, tvTabCancelled;
    private RecyclerView rvBookings;
    private RelativeLayout rlReviewBanner;
    private TextView tvPolicyFooterNote;

    private BookingAdapter adapter;
    private final List<BookingItem> fullList = new ArrayList<>();
    private final List<BookingItem> displayList = new ArrayList<>();

    private int selectedTab = 0; // 0: Sắp tới, 1: Đã hoàn thành, 2: Đã hủy

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_booking_schedule, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupSampleData();
        setupAdapter();
        setupTabs();
    }

    @Override
    public void onResume() {
        super.onResume();
        setupSampleData();
    }

    private void initViews(View view) {
        tvTabUpcoming = view.findViewById(R.id.tvTabUpcoming);
        tvTabCompleted = view.findViewById(R.id.tvTabCompleted);
        tvTabCancelled = view.findViewById(R.id.tvTabCancelled);
        rvBookings = view.findViewById(R.id.rvBookings);
        rlReviewBanner = view.findViewById(R.id.rlReviewBanner);
        tvPolicyFooterNote = view.findViewById(R.id.tvPolicyFooterNote);

        TextView btnReview = view.findViewById(R.id.btnReview);
        if (btnReview != null) {
            btnReview.setOnClickListener(v ->
                    startActivity(new Intent(requireContext(), ReviewPitchActivity.class))
            );
        }
    }

    private void setupSampleData() {
        fpoly.duan1.sporthub_new.model.User currentUser = fpoly.duan1.sporthub_new.helper.FirebaseUserHelper.getLoggedInUser(requireContext());
        String phone = currentUser != null && currentUser.getPhoneNumber() != null ? currentUser.getPhoneNumber() : "0888888888";

        fpoly.duan1.sporthub_new.helper.FirebaseBookingHelper.getLiveCustomerBookings(phone, bookings -> {
            if (!isAdded() || getContext() == null) return;
            fullList.clear();
            if (bookings != null && !bookings.isEmpty()) {
                fullList.addAll(bookings);
            } else {
                fullList.add(new BookingItem(
                        "b1",
                        "Cụm sân Thắng Long",
                        "Sân 5-A · SH-1109-0187",
                        "Sắp tới",
                        "Thứ 2, 09/11",
                        "18:00 – 20:00",
                        "Đã cọc 255.000đ",
                        "595.000đ",
                        0
                ));
            }
            filterDisplayList();
        });
    }

    private void setupAdapter() {
        adapter = new BookingAdapter(requireContext(), displayList, new BookingAdapter.OnBookingActionListener() {
            @Override
            public void onViewQRClick(BookingItem item) {
                Intent intent = new Intent(requireContext(), BookingTicketActivity.class);
                intent.putExtra(BookingTicketActivity.EXTRA_BOOKING_ITEM, item);
                intent.putExtra("pitch_name", item.getPitchName());
                intent.putExtra("booking_code", item.getSubTitle());
                startActivity(intent);
            }

            @Override
            public void onCancelClick(BookingItem item) {
                Intent intent = new Intent(requireContext(), CancelBookingActivity.class);
                intent.putExtra(BookingTicketActivity.EXTRA_BOOKING_ITEM, item);
                intent.putExtra("booking_id", item.getId());
                intent.putExtra("pitch_name", item.getPitchName());
                intent.putExtra("booking_code", item.getSubTitle());
                startActivity(intent);
            }

            @Override
            public void onReviewClick(BookingItem item) {
                Intent intent = new Intent(requireContext(), ReviewPitchActivity.class);
                intent.putExtra("pitch_name", item.getPitchName());
                intent.putExtra("booking_code", item.getSubTitle());
                startActivity(intent);
            }

            @Override
            public void onRebookClick(BookingItem item) {
                Toast.makeText(requireContext(), "Đặt lại sân " + item.getPitchName(), Toast.LENGTH_SHORT).show();
            }
        });
        rvBookings.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvBookings.setAdapter(adapter);
    }

    private void setupTabs() {
        tvTabUpcoming.setOnClickListener(v -> selectTab(0));
        tvTabCompleted.setOnClickListener(v -> selectTab(1));
        tvTabCancelled.setOnClickListener(v -> selectTab(2));
    }

    private void selectTab(int index) {
        selectedTab = index;
        updateTabUI(tvTabUpcoming, index == 0);
        updateTabUI(tvTabCompleted, index == 1);
        updateTabUI(tvTabCancelled, index == 2);

        // Hiển thị/Ẩn banner nhắc đánh giá chỉ ở Tab Sắp tới (0)
        if (rlReviewBanner != null) {
            rlReviewBanner.setVisibility(selectedTab == 0 ? View.VISIBLE : View.GONE);
        }

        // Hiển thị/Ẩn câu ghi chú chính sách cọc ở Tab Đã hủy (2)
        if (tvPolicyFooterNote != null) {
            tvPolicyFooterNote.setVisibility(selectedTab == 2 ? View.VISIBLE : View.GONE);
        }

        filterDisplayList();
    }

    private void updateTabUI(TextView tabView, boolean isSelected) {
        if (isSelected) {
            tabView.setBackgroundResource(R.drawable.bg_tab_selected);
            tabView.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_title));
            tabView.setTypeface(null, android.graphics.Typeface.BOLD);
        } else {
            tabView.setBackgroundColor(ContextCompat.getColor(requireContext(), android.R.color.transparent));
            tabView.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_sub));
            tabView.setTypeface(null, android.graphics.Typeface.NORMAL);
        }
    }

    private void filterDisplayList() {
        displayList.clear();
        for (BookingItem item : fullList) {
            if (item.getStatusCode() == selectedTab) {
                displayList.add(item);
            }
        }

        // Sắp xếp các đơn đặt sân mới nhất lên TRÊN CÙNG (Position 0)
        java.util.Collections.sort(displayList, (b1, b2) -> {
            long t1 = b1.getTimestamp();
            long t2 = b2.getTimestamp();
            if (t1 != t2) {
                return Long.compare(t2, t1);
            }
            if (b1.getId() != null && b2.getId() != null) {
                return b2.getId().compareTo(b1.getId());
            }
            return 0;
        });

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }
}
