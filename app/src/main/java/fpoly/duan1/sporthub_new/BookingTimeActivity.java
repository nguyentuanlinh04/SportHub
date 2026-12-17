package fpoly.duan1.sporthub_new;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import fpoly.duan1.sporthub_new.adapter.AddonServiceAdapter;
import fpoly.duan1.sporthub_new.adapter.DateAdapter;
import fpoly.duan1.sporthub_new.adapter.FilterChipAdapter;
import fpoly.duan1.sporthub_new.adapter.TimeSlotAdapter;
import fpoly.duan1.sporthub_new.helper.FirebaseBookingHelper;
import fpoly.duan1.sporthub_new.helper.FirebaseComplexHelper;
import fpoly.duan1.sporthub_new.model.AddonServiceItem;
import fpoly.duan1.sporthub_new.model.BookingItem;
import fpoly.duan1.sporthub_new.model.DateItem;
import fpoly.duan1.sporthub_new.model.FilterChip;
import fpoly.duan1.sporthub_new.model.SubPitch;
import fpoly.duan1.sporthub_new.model.TimeSlotItem;

public class BookingTimeActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private TextView tvSubTitle, tvSummaryText, tvTotalPrice, btnContinue;
    private ImageButton btnPrevMonth, btnNextMonth;
    private TextView tvMonthYear;
    private View btnOpenCalendar;

    private RecyclerView rvDates, rvSubPitches, rvTimeSlots, rvAddons;

    private DateAdapter dateAdapter;
    private FilterChipAdapter pitchChipAdapter;
    private TimeSlotAdapter timeSlotAdapter;
    private AddonServiceAdapter addonAdapter;

    private final List<DateItem> dateList = new ArrayList<>();
    private final List<FilterChip> pitchChips = new ArrayList<>();
    private final List<TimeSlotItem> timeSlotList = new ArrayList<>();
    private final List<AddonServiceItem> addonList = new ArrayList<>();

    private final Calendar currentCalendar = Calendar.getInstance();
    private String pitchName = "Cụm sân Thăng Long";
    private String complexId = "thang_long";
    private String selectedSubPitch = "Sân 5-A";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_booking_time);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainBookingTime), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        extractIntentData();
        updateMonthYearHeader();
        setupDates();
        setupSubPitches();
        setupTimeSlots();
        setupAddons();
        setupListeners();
        calculateTotalPrice();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        tvSubTitle = findViewById(R.id.tvSubTitle);

        btnPrevMonth = findViewById(R.id.btnPrevMonth);
        btnNextMonth = findViewById(R.id.btnNextMonth);
        tvMonthYear = findViewById(R.id.tvMonthYear);
        btnOpenCalendar = findViewById(R.id.btnOpenCalendar);

        rvDates = findViewById(R.id.rvDates);
        rvSubPitches = findViewById(R.id.rvSubPitches);
        rvTimeSlots = findViewById(R.id.rvTimeSlots);
        rvAddons = findViewById(R.id.rvAddons);

        tvSummaryText = findViewById(R.id.tvSummaryText);
        tvTotalPrice = findViewById(R.id.tvTotalPrice);
        btnContinue = findViewById(R.id.btnContinue);
    }

    private void extractIntentData() {
        Intent intent = getIntent();
        if (intent != null) {
            String pId = intent.getStringExtra("pitch_id");
            if (pId != null && !pId.isEmpty()) {
                complexId = pId;
            }

            String name = intent.getStringExtra("pitch_name");
            if (name != null && !name.isEmpty()) {
                pitchName = name;
                tvSubTitle.setText(pitchName);
            }
        }
    }

    private void updateMonthYearHeader() {
        int month = currentCalendar.get(Calendar.MONTH) + 1;
        int year = currentCalendar.get(Calendar.YEAR);
        tvMonthYear.setText(String.format(Locale.getDefault(), "Tháng %d, %d", month, year));
    }

    private void setupDates() {
        dateAdapter = new DateAdapter(this, dateList, (item, position) -> {
            try {
                int day = Integer.parseInt(item.getDayOfMonth());
                currentCalendar.set(Calendar.DAY_OF_MONTH, day);
                updateMonthYearHeader();
                rebuildDateListForCalendar(currentCalendar);
                loadBookedSlotsForCurrentSelection();
            } catch (Exception ignored) {}
        });

        rvDates.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvDates.setAdapter(dateAdapter);

        rebuildDateListForCalendar(currentCalendar);
    }

    private void rebuildDateListForCalendar(Calendar targetCal) {
        dateList.clear();

        Calendar cal = (Calendar) targetCal.clone();

        int targetYear = targetCal.get(Calendar.YEAR);
        int targetMonth = targetCal.get(Calendar.MONTH);
        int targetDay = targetCal.get(Calendar.DAY_OF_MONTH);

        int dayOfWeek = cal.get(Calendar.DAY_OF_WEEK);
        int daysFromMonday = (dayOfWeek == Calendar.SUNDAY) ? 6 : (dayOfWeek - Calendar.MONDAY);
        cal.add(Calendar.DAY_OF_MONTH, -daysFromMonday);

        String[] vietnameseDays = {"CN", "T2", "T3", "T4", "T5", "T6", "T7"};

        for (int i = 0; i < 7; i++) {
            int dow = cal.get(Calendar.DAY_OF_WEEK);
            String dayLabel = vietnameseDays[dow - 1];
            int dayNum = cal.get(Calendar.DAY_OF_MONTH);
            String dayNumStr = String.format(Locale.getDefault(), "%02d", dayNum);

            boolean isSelected = (cal.get(Calendar.YEAR) == targetYear)
                    && (cal.get(Calendar.MONTH) == targetMonth)
                    && (dayNum == targetDay);

            dateList.add(new DateItem(dayLabel, dayNumStr, isSelected));

            cal.add(Calendar.DAY_OF_MONTH, 1);
        }

        if (dateAdapter != null) {
            dateAdapter.notifyDataSetChanged();
        }
    }

    private void setupSubPitches() {
        pitchChips.clear();

        FirebaseComplexHelper.getLiveSubPitches(complexId, subPitches -> {
            if (isFinishing() || isDestroyed()) return;
            pitchChips.clear();
            if (subPitches != null && !subPitches.isEmpty()) {
                for (int i = 0; i < subPitches.size(); i++) {
                    SubPitch sp = subPitches.get(i);
                    pitchChips.add(new FilterChip(sp.getName(), i == 0, true));
                }
                if (!pitchChips.isEmpty()) {
                    selectedSubPitch = pitchChips.get(0).getTitle();
                }
            } else {
                pitchChips.add(new FilterChip("Sân chính", true, true));
                selectedSubPitch = "Sân chính";
            }

            pitchChipAdapter = new FilterChipAdapter(this, pitchChips, (chip, position) -> {
                selectedSubPitch = chip.getTitle();
                loadBookedSlotsForCurrentSelection();
                calculateTotalPrice();
            });

            rvSubPitches.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
            rvSubPitches.setAdapter(pitchChipAdapter);

            loadBookedSlotsForCurrentSelection();
        });
    }

    private void loadBookedSlotsForCurrentSelection() {
        int day = currentCalendar.get(Calendar.DAY_OF_MONTH);
        int month = currentCalendar.get(Calendar.MONTH) + 1;
        int year = currentCalendar.get(Calendar.YEAR);
        String dateStr = String.format(Locale.getDefault(), "%02d/%02d/%d", day, month, year);

        FirebaseBookingHelper.getLiveBookedSlots(complexId, selectedSubPitch, dateStr, bookedSlots -> {
            if (isFinishing() || isDestroyed()) return;
            setupTimeSlotsWithBooked(bookedSlots);
        });
    }

    private void setupTimeSlots() {
        loadBookedSlotsForCurrentSelection();
    }

    private boolean isSlotBooked(String timeStr, Set<String> bookedSlots) {
        if (bookedSlots == null || bookedSlots.isEmpty()) return false;
        String cleanSlotTime = timeStr.replace(" (Giờ vàng)", "").trim();
        String startHour = cleanSlotTime.split(" - | – ")[0].trim();

        for (String booked : bookedSlots) {
            if (booked == null || booked.isEmpty()) continue;
            String cleanBooked = booked.replace(" (Giờ vàng)", "").trim();
            if (cleanBooked.contains(cleanSlotTime) || cleanSlotTime.contains(cleanBooked) || cleanBooked.contains(startHour)) {
                return true;
            }
        }
        return false;
    }

    private void setupTimeSlotsWithBooked(Set<String> bookedSlots) {
        timeSlotList.clear();
        String[] slots = {
                "06:00 - 07:30",
                "07:30 - 09:00",
                "15:00 - 16:30",
                "16:30 - 18:00",
                "18:00 - 19:30 (Giờ vàng)",
                "19:30 - 21:00 (Giờ vàng)",
                "21:00 - 22:30"
        };

        for (int i = 0; i < slots.length; i++) {
            String timeStr = slots[i];
            boolean isPrime = timeStr.contains("Giờ vàng") || timeStr.contains("18:00") || timeStr.contains("19:30");

            long price;
            if (selectedSubPitch != null && selectedSubPitch.contains("11")) {
                price = isPrime ? 1200000L : 700000L;
            } else if (selectedSubPitch != null && selectedSubPitch.contains("7")) {
                price = isPrime ? 490000L : 320000L;
            } else {
                price = isPrime ? 310000L : 250000L;
            }

            String priceLabel = (price / 1000) + "k";

            int status = isSlotBooked(timeStr, bookedSlots) ? TimeSlotItem.STATUS_BOOKED : TimeSlotItem.STATUS_AVAILABLE;

            timeSlotList.add(new TimeSlotItem("s" + (i + 1), timeStr, status == TimeSlotItem.STATUS_BOOKED ? "Đã đặt" : priceLabel, price, status));
        }

        if (timeSlotAdapter == null) {
            timeSlotAdapter = new TimeSlotAdapter(this, timeSlotList, (item, position) ->
                    calculateTotalPrice()
            );
            rvTimeSlots.setAdapter(timeSlotAdapter);
        } else {
            timeSlotAdapter.notifyDataSetChanged();
        }
        calculateTotalPrice();
    }

    private void setupAddons() {
        addonList.clear();
        addonList.add(new AddonServiceItem("a1", "Áo bib phân đội", "30.000đ / bộ", 30000, 0));
        addonList.add(new AddonServiceItem("a2", "Bóng tiêu chuẩn", "20.000đ / trận", 20000, 0));
        addonList.add(new AddonServiceItem("a3", "Thùng nước giải khát", "120.000đ / thùng", 120000, 0));
        addonList.add(new AddonServiceItem("a4", "Trọng tài điều hành", "150.000đ / trận", 150000, 0));

        addonAdapter = new AddonServiceAdapter(this, addonList, (item, position) ->
                calculateTotalPrice()
        );

        rvAddons.setLayoutManager(new LinearLayoutManager(this));
        rvAddons.setAdapter(addonAdapter);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnPrevMonth.setOnClickListener(v -> {
            currentCalendar.add(Calendar.MONTH, -1);
            updateMonthYearHeader();
            rebuildDateListForCalendar(currentCalendar);
            loadBookedSlotsForCurrentSelection();
        });

        btnNextMonth.setOnClickListener(v -> {
            currentCalendar.add(Calendar.MONTH, 1);
            updateMonthYearHeader();
            rebuildDateListForCalendar(currentCalendar);
            loadBookedSlotsForCurrentSelection();
        });

        btnOpenCalendar.setOnClickListener(v -> showDatePickerDialog());

        btnContinue.setOnClickListener(v -> {
            long pitchTotal = 0;
            String firstTime = "";
            String lastTime = "";
            boolean hasSelectedSlot = false;

            for (TimeSlotItem slot : timeSlotList) {
                if (slot.getStatus() == TimeSlotItem.STATUS_SELECTED) {
                    hasSelectedSlot = true;
                    pitchTotal += slot.getPriceValue();
                    if (firstTime.isEmpty()) {
                        firstTime = slot.getTimeStr();
                    }
                    lastTime = slot.getTimeStr();
                }
            }

            if (!hasSelectedSlot) {
                Toast.makeText(this, "Vui lòng chọn ít nhất 1 khung giờ đặt sân!", Toast.LENGTH_SHORT).show();
                return;
            }

            long addonsTotal = 0;
            StringBuilder addonsSb = new StringBuilder();
            for (AddonServiceItem addon : addonList) {
                if (addon.getQuantity() > 0) {
                    addonsTotal += addon.getUnitPrice() * addon.getQuantity();
                    if (addonsSb.length() > 0) addonsSb.append(", ");
                    addonsSb.append(addon.getTitle()).append(" × ").append(addon.getQuantity());
                }
            }
            String addonsText = addonsSb.length() > 0 ? addonsSb.toString() : "Không có";

            long grandTotal = pitchTotal + addonsTotal;
            long depositAmount = Math.round(grandTotal * 0.3);
            long remainingAmount = grandTotal - depositAmount;

            int day = currentCalendar.get(Calendar.DAY_OF_MONTH);
            int month = currentCalendar.get(Calendar.MONTH) + 1;
            int year = currentCalendar.get(Calendar.YEAR);
            int dayOfWeek = currentCalendar.get(Calendar.DAY_OF_WEEK);
            String dayOfWeekStr = (dayOfWeek == Calendar.SUNDAY) ? "Chủ nhật" : "Thứ " + dayOfWeek;

            String dateStr = dayOfWeekStr + ", " + String.format(Locale.getDefault(), "%02d/%02d/%d", day, month, year);
            String timeStr = firstTime.equals(lastTime) ? firstTime : firstTime + " – " + lastTime;
            String orderCode = fpoly.duan1.sporthub_new.utils.BookingCodeGenerator.generateUniqueBookingCode();

            Intent intent = new Intent(BookingTimeActivity.this, PaymentConfirmationActivity.class);
            intent.putExtra("order_code", orderCode);
            intent.putExtra("pitch_name", pitchName);
            intent.putExtra("sub_pitch", selectedSubPitch);
            intent.putExtra("date_text", dateStr);
            intent.putExtra("time_text", timeStr);
            intent.putExtra("pitch_total", pitchTotal);
            intent.putExtra("addons_total", addonsTotal);
            intent.putExtra("total_price", grandTotal);
            intent.putExtra("deposit_amount", depositAmount);
            intent.putExtra("remaining_amount", remainingAmount);
            intent.putExtra("addons_text", addonsText);
            intent.putExtra("complex_id", complexId);
            startActivity(intent);
        });
    }

    private void showDatePickerDialog() {
        int year = currentCalendar.get(Calendar.YEAR);
        int month = currentCalendar.get(Calendar.MONTH);
        int day = currentCalendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    currentCalendar.set(selectedYear, selectedMonth, selectedDay);
                    updateMonthYearHeader();
                    rebuildDateListForCalendar(currentCalendar);
                    loadBookedSlotsForCurrentSelection();
                },
                year,
                month,
                day
        );
        dialog.show();
    }

    private void calculateTotalPrice() {
        long pitchTotal = 0;
        String firstTime = "";
        String lastTime = "";

        for (TimeSlotItem slot : timeSlotList) {
            if (slot.getStatus() == TimeSlotItem.STATUS_SELECTED) {
                pitchTotal += slot.getPriceValue();
                if (firstTime.isEmpty()) {
                    firstTime = slot.getTimeStr();
                }
                lastTime = slot.getTimeStr();
            }
        }

        long addonsTotal = 0;
        for (AddonServiceItem addon : addonList) {
            addonsTotal += addon.getUnitPrice() * addon.getQuantity();
        }

        long grandTotal = pitchTotal + addonsTotal;

        if (!firstTime.isEmpty()) {
            tvSummaryText.setText(selectedSubPitch + " · " + firstTime + " – " + lastTime);
        } else {
            tvSummaryText.setText(selectedSubPitch + " · Chưa chọn giờ");
        }

        DecimalFormat formatter = new DecimalFormat("#,###");
        tvTotalPrice.setText(formatter.format(grandTotal).replace(",", ".") + "đ");
    }
}
