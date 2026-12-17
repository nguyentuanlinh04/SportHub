package fpoly.duan1.sporthub_new;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import fpoly.duan1.sporthub_new.helper.OwnerBottomNavHelper;
import fpoly.duan1.sporthub_new.helper.FirebaseBookingHelper;
import fpoly.duan1.sporthub_new.model.BookingItem;

public class OwnerScheduleActivity extends AppCompatActivity {

    public static class SlotData {
        public String type; // "AVAILABLE", "MAINTENANCE", "BOOKED_SINGLE", "BOOKED_FIXED", "BOOKED_LIVE"
        public String team;
        public String statusLabel; // e.g. "Đặt lẻ", "Cố định", "● LIVE · Đang đá", "Bảo trì"
        public String sub; // e.g. "S7", "V-Bank", "FC Tân Thuận"
        public String phone;
        public String fee;
        public String date;

        public SlotData(String type, String team, String statusLabel, String sub, String phone, String fee) {
            this(type, team, statusLabel, sub, phone, fee, "");
        }

        public SlotData(String type, String team, String statusLabel, String sub, String phone, String fee, String date) {
            this.type = type;
            this.team = team;
            this.statusLabel = statusLabel;
            this.sub = sub;
            this.phone = phone;
            this.fee = fee;
            this.date = date;
        }
    }

    private String currentComplexName = "Cụm Sân Thăng Long";
    private final Calendar currentScheduleCalendar = Calendar.getInstance();

    // Column header TextViews
    private TextView tvScheduleHeaderDate;
    private TextView tvColPitch1, tvColPitch2, tvColPitch3, tvColPitch4;

    // Grid slots: 7 rows x 4 columns
    private final int[][] gridSlotIds = {
            {R.id.slot_0600_5A, R.id.slot_0600_5B, R.id.slot_0600_71, R.id.slot_0600_72},
            {R.id.slot_0730_5A, R.id.slot_0730_5B, R.id.slot_0730_71, R.id.slot_0730_72},
            {R.id.slot_1500_5A, R.id.slot_1500_5B, R.id.slot_1500_71, R.id.slot_1500_72},
            {R.id.slot_1630_5A, R.id.slot_1630_5B, R.id.slot_1630_71, R.id.slot_1630_72},
            {R.id.slot_1800_5A, R.id.slot_1800_5B, R.id.slot_1800_71, R.id.slot_1800_72},
            {R.id.slot_1930_5A, R.id.slot_1930_5B, R.id.slot_1930_71, R.id.slot_1930_72},
            {R.id.slot_2100_5A, R.id.slot_2100_5B, R.id.slot_2100_71, R.id.slot_2100_72}
    };

    private final String[] timeSlots = {
            "06:00 - 07:30",
            "07:30 - 09:00",
            "15:00 - 16:30",
            "16:30 - 18:00",
            "18:00 - 19:30 (Giờ vàng)",
            "19:30 - 21:00 (Giờ vàng)",
            "21:00 - 22:30"
    };

    // Store schedule state for each complex independently
    private final Map<String, Map<Integer, SlotData>> complexSchedules = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_owner_schedule);

        OwnerBottomNavHelper.applyInsetsAndDisableTransitions(this, R.id.mainOwnerSchedule);

        initScheduleData();
        initViews();
        updateDateHeader();
        loadScheduleForComplex(currentComplexName);
        setupBottomNav();
    }

    private void initScheduleData() {
        String todayKey = formatDateKey(currentScheduleCalendar);
        String todayLabel = formatVietnameseDate(currentScheduleCalendar);

        // --- 1. CỤM SÂN THĂNG LONG ---
        Map<Integer, SlotData> tlMap = createDefaultScheduleMap("THANG_LONG");
        // Thăng Long: Matches
        tlMap.put(R.id.slot_1630_5A, new SlotData("BOOKED_SINGLE", "FC Bán Trà", "Đặt lẻ", "S7", "0912 345 678 (Anh Trà)", "240.000đ · Đã cọc 100k", todayLabel));
        tlMap.put(R.id.slot_1800_5A, new SlotData("BOOKED_LIVE", "Ngân hàng", "● LIVE · Đang đá", "V-Bank", "0978 111 222 (Anh Tùng)", "310.000đ · Đã thanh toán QR", todayLabel));
        tlMap.put(R.id.slot_1800_5B, new SlotData("BOOKED_LIVE", "FC Tân Thuận", "● LIVE · Đang đá", "", "0933 445 566 (Anh Thuận)", "310.000đ · Đã thanh toán tiền mặt", todayLabel));
        tlMap.put(R.id.slot_1930_5A, new SlotData("BOOKED_FIXED", "BĐS Khang Điền", "Cố định", "", "0903 888 999 (Anh Điền)", "310.000đ · Hợp đồng tháng", todayLabel));
        tlMap.put(R.id.slot_1930_71, new SlotData("BOOKED_SINGLE", "Liên doanh Nhật Việt", "Đặt lẻ", "", "0966 777 888 (Anh Kenji)", "580.000đ · Đã cọc 300k", todayLabel));
        complexSchedules.put(makeScheduleKey("THANG_LONG", todayKey), tlMap);

        // --- 2. CỤM SÂN MAI DỊCH (Lịch khác biệt hoàn toàn, Sân 7-2 hoạt động bình thường) ---
        Map<Integer, SlotData> mdMap = createDefaultScheduleMap("MAI_DICH");
        // Mai Dịch: Matches
        mdMap.put(R.id.slot_0730_5A, new SlotData("BOOKED_SINGLE", "FC Sinh Viên", "Đặt lẻ", "ĐHQG", "0988 234 567 (Anh Nam)", "200.000đ · Đã cọc 100k", todayLabel));
        mdMap.put(R.id.slot_1500_5B, new SlotData("BOOKED_SINGLE", "FC Giao Hữu", "Đặt lẻ", "FPoly", "0945 112 233 (Anh Thắng)", "220.000đ · Đã thanh toán", todayLabel));
        mdMap.put(R.id.slot_1630_71, new SlotData("BOOKED_FIXED", "FC Văn Phòng", "Cố định", "FPT", "0909 333 444 (Anh Hoàng)", "450.000đ · Hợp đồng cố định", todayLabel));
        mdMap.put(R.id.slot_1800_5B, new SlotData("BOOKED_SINGLE", "FC Kiến Trúc", "Đặt lẻ", "Sân 5", "0918 888 777 (Anh Duy)", "310.000đ · Đã thanh toán QR", todayLabel));
        mdMap.put(R.id.slot_1800_71, new SlotData("BOOKED_FIXED", "FC Cựu Cầu Thủ", "Cố định", "Sân 7", "0977 665 544 (Anh Bảo)", "490.000đ · Hợp đồng tháng", todayLabel));
        mdMap.put(R.id.slot_1930_72, new SlotData("BOOKED_LIVE", "FC Cầu Giấy", "● LIVE · Đang đá", "Sân 7-2", "0972 123 456 (Anh Quân)", "580.000đ · Đã thanh toán", todayLabel));
        mdMap.put(R.id.slot_2100_5A, new SlotData("BOOKED_SINGLE", "CLB Đêm Muộn", "Đặt lẻ", "Sân 5-1", "0936 999 888 (Anh Tuấn)", "240.000đ · Đã cọc 100k", todayLabel));
        complexSchedules.put(makeScheduleKey("MAI_DICH", todayKey), mdMap);

        // --- 3. TẤT CẢ CÁC SÂN (Tổng hợp các trận tiêu biểu của toàn hệ thống) ---
        Map<Integer, SlotData> allMap = createDefaultScheduleMap("ALL");
        allMap.put(R.id.slot_0730_71, new SlotData("BOOKED_SINGLE", "FC Sinh Viên", "Đặt lẻ", "MD 5-1", "0988 234 567", "200.000đ", todayLabel));
        allMap.put(R.id.slot_1630_5A, new SlotData("BOOKED_SINGLE", "FC Bán Trà", "Đặt lẻ", "TL 5-A", "0912 345 678", "240.000đ", todayLabel));
        allMap.put(R.id.slot_1800_5A, new SlotData("BOOKED_LIVE", "Ngân hàng", "● LIVE", "TL 5-A", "0978 111 222", "310.000đ", todayLabel));
        allMap.put(R.id.slot_1930_5A, new SlotData("BOOKED_FIXED", "BĐS Khang Điền", "Cố định", "TL 5-A", "0903 888 999", "310.000đ", todayLabel));
        allMap.put(R.id.slot_1930_5B, new SlotData("BOOKED_SINGLE", "Nhật Việt", "Đặt lẻ", "TL 7-1", "0966 777 888", "580.000đ", todayLabel));
        allMap.put(R.id.slot_1930_72, new SlotData("BOOKED_LIVE", "FC Cầu Giấy", "● LIVE", "MD 7-2", "0972 123 456", "580.000đ", todayLabel));
        allMap.put(R.id.slot_2100_71, new SlotData("BOOKED_SINGLE", "Đêm Muộn", "Đặt lẻ", "MD 5-1", "0936 999 888", "240.000đ", todayLabel));
        complexSchedules.put(makeScheduleKey("ALL", todayKey), allMap);

        // --- 4. CỤM SÂN RIVERSIDE (Đang tạm ngưng nâng cấp) ---
        Map<Integer, SlotData> rsMap = createDefaultScheduleMap("RIVERSIDE");
        complexSchedules.put(makeScheduleKey("RIVERSIDE", todayKey), rsMap);
    }

    private Map<Integer, SlotData> createDefaultScheduleMap(String complexKey) {
        Map<Integer, SlotData> map = new HashMap<>();
        for (int r = 0; r < 7; r++) {
            for (int c = 0; c < 4; c++) {
                if ("RIVERSIDE".equals(complexKey)) {
                    map.put(gridSlotIds[r][c], new SlotData("MAINTENANCE", "", "Tạm ngưng", "", "", ""));
                } else if ("THANG_LONG".equals(complexKey) && c == 3) {
                    map.put(gridSlotIds[r][c], new SlotData("MAINTENANCE", "", "Bảo trì", "", "", ""));
                } else {
                    map.put(gridSlotIds[r][c], new SlotData("AVAILABLE", "", "+", "", "", ""));
                }
            }
        }
        return map;
    }

    private Map<Integer, SlotData> getOrCreateScheduleMap(String complexKey, String dateKey) {
        String fullKey = makeScheduleKey(complexKey, dateKey);
        Map<Integer, SlotData> map = complexSchedules.get(fullKey);
        if (map == null) {
            map = createDefaultScheduleMap(complexKey);
            complexSchedules.put(fullKey, map);
        }
        return map;
    }

    private String makeScheduleKey(String complexKey, String dateKey) {
        return complexKey + "_" + dateKey;
    }

    private String formatDateKey(Calendar cal) {
        return String.format(Locale.US, "%04d-%02d-%02d",
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH));
    }

    private String formatVietnameseDate(Calendar cal) {
        String dayOfWeek;
        switch (cal.get(Calendar.DAY_OF_WEEK)) {
            case Calendar.SUNDAY:
                dayOfWeek = "Chủ Nhật";
                break;
            case Calendar.MONDAY:
                dayOfWeek = "Thứ Hai";
                break;
            case Calendar.TUESDAY:
                dayOfWeek = "Thứ Ba";
                break;
            case Calendar.WEDNESDAY:
                dayOfWeek = "Thứ Tư";
                break;
            case Calendar.THURSDAY:
                dayOfWeek = "Thứ Năm";
                break;
            case Calendar.FRIDAY:
                dayOfWeek = "Thứ Sáu";
                break;
            default:
                dayOfWeek = "Thứ Bảy";
                break;
        }
        return String.format(Locale.US, "%s, %02d/%02d/%04d",
                dayOfWeek,
                cal.get(Calendar.DAY_OF_MONTH),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.YEAR));
    }

    private void updateScheduleDateHeader() {
        if (tvScheduleHeaderDate != null) {
            tvScheduleHeaderDate.setText(formatVietnameseDate(currentScheduleCalendar));
        }
    }

    private void selectRandomActiveComplex() {
        String passedComplex = getIntent().getStringExtra("COMPLEX_NAME");
        if (passedComplex != null && !passedComplex.isEmpty()) {
            currentComplexName = passedComplex;
            updateHeaderSubtitle();
            loadScheduleForComplex(currentComplexName);
            return;
        }

        fpoly.duan1.sporthub_new.helper.FirebaseComplexHelper.getLiveOwnerComplexes("0888888888", complexes -> {
            if (isFinishing() || isDestroyed()) return;
            java.util.List<fpoly.duan1.sporthub_new.model.OwnerComplex> activeList = new java.util.ArrayList<>();
            if (complexes != null) {
                for (fpoly.duan1.sporthub_new.model.OwnerComplex c : complexes) {
                    if ("ACTIVE".equalsIgnoreCase(c.getStatus()) && c.getName() != null && !c.getName().isEmpty()) {
                        activeList.add(c);
                    }
                }
            }

            if (!activeList.isEmpty()) {
                int randomIndex = new java.util.Random().nextInt(activeList.size());
                currentComplexName = activeList.get(randomIndex).getName();
            } else {
                currentComplexName = "Cụm Sân Thăng Long";
            }

            updateHeaderSubtitle();
            loadScheduleForComplex(currentComplexName);
        });
    }

    private void initViews() {
        tvScheduleHeaderDate = findViewById(R.id.tvScheduleHeaderDate);
        tvColPitch1 = findViewById(R.id.tvColPitch1);
        tvColPitch2 = findViewById(R.id.tvColPitch2);
        tvColPitch3 = findViewById(R.id.tvColPitch3);
        tvColPitch4 = findViewById(R.id.tvColPitch4);

        updateScheduleDateHeader();
        selectRandomActiveComplex();

        View layoutDateFilter = findViewById(R.id.layoutScheduleDateFilter);
        if (layoutDateFilter != null) {
            layoutDateFilter.setOnClickListener(v -> {
                DatePickerDialog datePicker = new DatePickerDialog(
                        OwnerScheduleActivity.this,
                        (view, year, month, dayOfMonth) -> {
                            currentScheduleCalendar.set(year, month, dayOfMonth);
                            updateScheduleDateHeader();
                            loadScheduleForComplex(currentComplexName);
                        },
                        currentScheduleCalendar.get(Calendar.YEAR),
                        currentScheduleCalendar.get(Calendar.MONTH),
                        currentScheduleCalendar.get(Calendar.DAY_OF_MONTH)
                );
                datePicker.show();
            });
        }

        TextView tvSub = findViewById(R.id.tvScheduleHeaderSubtitle);
        if (tvSub != null) {
            tvSub.setOnClickListener(v -> showComplexSwitcherDialog());
        }

        View btnBack = findViewById(R.id.btnBackSchedule);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        View btnCreateNew = findViewById(R.id.btnCreateNewBooking);
        if (btnCreateNew != null) {
            btnCreateNew.setOnClickListener(v -> {
                String[] pitches = getPitchNamesForComplex(currentComplexName);
                showCreateScheduleDialog(pitches[0], "18:00 - 19:30 (Giờ vàng)", null);
            });
        }

        View badgeRoleSchedule = findViewById(R.id.badgeRoleSchedule);
        if (badgeRoleSchedule != null) {
            badgeRoleSchedule.setOnClickListener(v -> {
                Intent intent = new Intent(OwnerScheduleActivity.this, OwnerProfileActivity.class);
                OwnerBottomNavHelper.startActivityNoAnim(OwnerScheduleActivity.this, intent);
            });
        }
    }

    private String normalizeComplexKey(String name) {
        if (name.contains("Mai Dịch")) return "MAI_DICH";
        if (name.contains("Tất cả") || name.contains("Toàn hệ thống")) return "ALL";
        if (name.contains("Riverside")) return "RIVERSIDE";
        return "THANG_LONG";
    }

    private String[] getPitchNamesForComplex(String complexName) {
        fpoly.duan1.sporthub_new.model.OwnerComplex complex = fpoly.duan1.sporthub_new.helper.OwnerComplexManager.getInstance().getComplexByName(complexName);
        if (complex != null && complex.getSubPitches() != null && !complex.getSubPitches().isEmpty()) {
            java.util.List<fpoly.duan1.sporthub_new.model.SubPitch> spList = complex.getSubPitches();
            String[] names = new String[4];
            for (int i = 0; i < 4; i++) {
                if (i < spList.size()) {
                    names[i] = spList.get(i).getName();
                } else {
                    names[i] = "";
                }
            }
            return names;
        }

        if (complexName.contains("Mai Dịch")) {
            return new String[]{"Sân 5-1", "Sân 5-2", "Sân 7-1", "Sân 7-2"};
        } else if (complexName.contains("Tất cả") || complexName.contains("Toàn hệ thống")) {
            return new String[]{"TL 5-A", "TL 7-1", "MD 5-1", "MD 7-2"};
        } else if (complexName.contains("Riverside")) {
            return new String[]{"", "", "", ""};
        } else {
            return new String[]{"Sân 5-A", "Sân 5-B", "Sân 7-1", "Sân 7-2"};
        }
    }

    private void updateHeaderSubtitle() {
        TextView tvSub = findViewById(R.id.tvScheduleHeaderSubtitle);
        if (tvSub != null) {
            fpoly.duan1.sporthub_new.model.OwnerComplex complex = fpoly.duan1.sporthub_new.helper.OwnerComplexManager.getInstance().getComplexByName(currentComplexName);
            if (complex != null) {
                tvSub.setText(complex.getName() + " · " + complex.getSubPitchesCount() + " sân ▾");
            } else if (currentComplexName.contains("Tất cả") || currentComplexName.contains("Toàn hệ thống")) {
                int totalPitches = fpoly.duan1.sporthub_new.helper.OwnerComplexManager.getInstance().getTotalSubPitches();
                int totalCount = fpoly.duan1.sporthub_new.helper.OwnerComplexManager.getInstance().getTotalCount();
                tvSub.setText("Tất cả các sân · " + totalPitches + " sân (" + totalCount + " cơ sở) ▾");
            } else {
                tvSub.setText(currentComplexName + " ▾");
            }
        }
    }

    private void showComplexSwitcherDialog() {
        fpoly.duan1.sporthub_new.helper.FirebaseComplexHelper.getLiveOwnerComplexes("0888888888", complexes -> {
            if (isFinishing() || isDestroyed()) return;
            java.util.List<String> optionsList = new java.util.ArrayList<>();
            optionsList.add("🌐 Tất cả các sân (Toàn hệ thống)");

            if (complexes != null) {
                for (fpoly.duan1.sporthub_new.model.OwnerComplex c : complexes) {
                    if (c.getName() != null && !c.getName().isEmpty()) {
                        int count = c.getSubPitchesCount();
                        optionsList.add("⚽ " + c.getName() + " (" + count + " sân)");
                    }
                }
            }

            String[] options = optionsList.toArray(new String[0]);
            new AlertDialog.Builder(OwnerScheduleActivity.this)
                    .setTitle("Chọn cụm sân xem lịch")
                    .setItems(options, (dialog, which) -> {
                        if (which == 0) {
                            currentComplexName = "Tất cả các sân";
                        } else {
                            String selected = options[which];
                            currentComplexName = selected.replace("⚽ ", "").replaceAll(" \\(.*\\)", "").trim();
                        }
                        updateHeaderSubtitle();
                        loadScheduleForComplex(currentComplexName);
                        Toast.makeText(OwnerScheduleActivity.this, "Đã chuyển sang lịch: " + currentComplexName, Toast.LENGTH_SHORT).show();
                    })
                    .show();
        });
    }

    private final java.util.Calendar scheduleCalendar = java.util.Calendar.getInstance();

    private void updateDateHeader() {
        TextView tvDate = findViewById(R.id.tvScheduleHeaderDate);
        if (tvDate != null) {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("EEEE, dd/MM/yyyy", Locale.forLanguageTag("vi-VN"));
            String formatted = sdf.format(currentScheduleCalendar.getTime());
            if (!formatted.isEmpty()) {
                formatted = formatted.substring(0, 1).toUpperCase() + formatted.substring(1);
            }
            tvDate.setText(formatted);
        }
    }

    private void showScheduleDatePicker() {
        int year = scheduleCalendar.get(java.util.Calendar.YEAR);
        int month = scheduleCalendar.get(java.util.Calendar.MONTH);
        int day = scheduleCalendar.get(java.util.Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    scheduleCalendar.set(selectedYear, selectedMonth, selectedDay);
                    updateDateHeader();
                    loadScheduleForComplex(currentComplexName);
                },
                year, month, day
        );
        dialog.show();
    }

    private String getSelectedDateStr() {
        int day = scheduleCalendar.get(java.util.Calendar.DAY_OF_MONTH);
        int month = scheduleCalendar.get(java.util.Calendar.MONTH) + 1;
        int year = scheduleCalendar.get(java.util.Calendar.YEAR);
        return String.format(Locale.getDefault(), "%02d/%02d/%d", day, month, year);
    }

    @Override
    protected void onResume() {
        super.onResume();
        fpoly.duan1.sporthub_new.helper.FirebaseComplexHelper.getLiveOwnerComplexes("0888888888", list -> {
            if (isFinishing() || isDestroyed()) return;
            updateHeaderSubtitle();
            loadScheduleForComplex(currentComplexName);
        });
    }

    private void loadScheduleForComplex(String complexName) {
        String key = normalizeComplexKey(complexName);
        Map<Integer, SlotData> map = getOrCreateScheduleMap(key, formatDateKey(currentScheduleCalendar));
        currentComplexName = complexName;
        updateHeaderSubtitle();

        String[] pitchNames = getPitchNamesForComplex(complexName);
        if (tvColPitch1 != null) tvColPitch1.setText(pitchNames[0]);
        if (tvColPitch2 != null) tvColPitch2.setText(pitchNames[1]);
        if (tvColPitch3 != null) tvColPitch3.setText(pitchNames[2]);
        if (tvColPitch4 != null) tvColPitch4.setText(pitchNames[3]);

        String baseKey = normalizeComplexKey(complexName);
        Map<Integer, SlotData> defaultMap = complexSchedules.get(baseKey);

        String complexKey = complexName.toLowerCase().replaceAll("[^a-zA-Z0-9]", "_");
        if (complexName.contains("Tất cả") || complexName.contains("Toàn hệ thống")) {
            complexKey = "all";
        }

        FirebaseBookingHelper.getLiveOwnerSchedule(complexKey, bookings -> {
            if (isFinishing() || isDestroyed()) return;

            Map<Integer, SlotData> slotMap = new HashMap<>();
            for (int r = 0; r < 7; r++) {
                for (int c = 0; c < 4; c++) {
                    int slotId = gridSlotIds[r][c];
                    if (defaultMap != null && defaultMap.containsKey(slotId)) {
                        SlotData d = defaultMap.get(slotId);
                        slotMap.put(slotId, new SlotData(d.type, d.team, d.statusLabel, d.sub, d.phone, d.fee));
                    } else {
                        slotMap.put(slotId, new SlotData("AVAILABLE", "", "+", "", "", ""));
                    }
                }
            }

            if (bookings != null) {
                String selectedDateStr = getSelectedDateStr();
                for (BookingItem bk : bookings) {
                    String bkDate = bk.getDateStr() != null ? bk.getDateStr() : bk.getDateText();
                    if (bkDate != null && !bkDate.isEmpty() && !isDateMatching(bkDate, selectedDateStr)) {
                        continue;
                    }
                    int row = getRowIndexForTime(bk.getTimeSlotStr() != null ? bk.getTimeSlotStr() : bk.getTimeText());
                    int col = getColIndexForSubPitch(bk.getSubPitchName(), pitchNames);
                    if (row >= 0 && row < 7 && col >= 0 && col < 4) {
                        String teamName = bk.getSubTitle() != null ? bk.getSubTitle() : (bk.getPitchName() != null ? bk.getPitchName() : "Đặt lịch");
                        slotMap.put(gridSlotIds[row][col], new SlotData(
                                "BOOKED_SINGLE",
                                teamName,
                                "Đặt lẻ",
                                bk.getSubPitchName() != null ? bk.getSubPitchName() : "",
                                bk.getCustomerPhone() != null ? bk.getCustomerPhone() : "0777777777",
                                bk.getTotalPrice() != null ? bk.getTotalPrice() : "200.000đ"
                        ));
                    }
                }
            }

            for (int r = 0; r < 7; r++) {
                String timeStr = timeSlots[r];
                for (int c = 0; c < 4; c++) {
                    int slotId = gridSlotIds[r][c];
                    ViewGroup slot = findViewById(slotId);
                    if (slot != null) {
                        SlotData data = slotMap.get(slotId);
                        String pitch = pitchNames[c];
                        renderSlot(slot, data, pitch, timeStr);
                    }
                }
            }
        });
    }

    private boolean isDateMatching(String bkDate, String selectedDateStr) {
        if (bkDate == null || selectedDateStr == null) return false;
        String d1Num = extractDateDigits(bkDate);
        String d2Num = extractDateDigits(selectedDateStr);
        if (!d1Num.isEmpty() && !d2Num.isEmpty()) {
            return d1Num.equals(d2Num);
        }
        String cleanBk = bkDate.replaceAll(".*,\\s*", "").trim();
        String cleanSelected = selectedDateStr.replaceAll(".*,\\s*", "").trim();
        return cleanBk.equalsIgnoreCase(cleanSelected) || bkDate.contains(cleanSelected) || selectedDateStr.contains(cleanBk);
    }

    private String extractDateDigits(String text) {
        if (text == null) return "";
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d{1,2}/\\d{1,2}/\\d{4})").matcher(text);
        if (m.find()) {
            return m.group(1);
        }
        return text.replaceAll("[^0-9/]", "").trim();
    }

    private int getRowIndexForTime(String timeStr) {
        if (timeStr == null) return 0;
        String clean = timeStr.trim();
        if (clean.contains("06:00") || clean.contains("08:00")) return 0;
        if (clean.contains("07:30")) return 1;
        if (clean.contains("15:00")) return 2;
        if (clean.contains("16:30")) return 3;
        if (clean.startsWith("18:00") || (clean.contains("18:00") && !clean.contains("16:30"))) return 4;
        if (clean.startsWith("19:30") || (clean.contains("19:30") && !clean.contains("18:00"))) return 5;
        if (clean.startsWith("21:00") || (clean.contains("21:00") && !clean.contains("19:30"))) return 6;
        return 0;
    }

    private int getColIndexForSubPitch(String subPitchName, String[] pitchNames) {
        if (subPitchName == null || pitchNames == null) return 0;
        String cleanSub = subPitchName.toLowerCase().replaceAll("[^a-z0-9]", "");
        for (int i = 0; i < pitchNames.length; i++) {
            if (pitchNames[i] != null && !pitchNames[i].trim().isEmpty()) {
                String cleanCol = pitchNames[i].toLowerCase().replaceAll("[^a-z0-9]", "");
                if (cleanSub.equals(cleanCol) || cleanSub.contains(cleanCol) || cleanCol.contains(cleanSub)) {
                    return i;
                }
            }
        }
        return 0;
    }

    /**
     * Render trạng thái trực quan cho từng ô lịch trên bảng
     */
    private void renderSlot(ViewGroup slot, SlotData data, String pitchName, String timeStr) {
        slot.removeAllViews();
        slot.setPadding(0, 0, 0, 0);

        if (pitchName == null || pitchName.trim().isEmpty()) {
            slot.setBackgroundColor(Color.TRANSPARENT);
            slot.setOnClickListener(null);
            slot.setClickable(false);
            return;
        }

        slot.setClickable(true);
        if (data == null || "AVAILABLE".equals(data.type)) {
            // Ô TRỐNG (Màu xanh lime) -> Bấm để tạo lịch
            slot.setBackgroundResource(R.drawable.bg_slot_lime_available);
            TextView tv = new TextView(this);
            tv.setText("+");
            tv.setTextColor(Color.parseColor("#244B05"));
            tv.setTextSize(16);
            tv.setTypeface(null, Typeface.BOLD);
            tv.setGravity(Gravity.CENTER);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
            slot.addView(tv, lp);

            slot.setOnClickListener(v -> showCreateScheduleDialog(pitchName, timeStr, slot));

        } else if ("MAINTENANCE".equals(data.type)) {
            // Ô BẢO TRÌ (Màu đào / cam) -> Bấm xem chi tiết bảo trì
            slot.setBackgroundResource(R.drawable.bg_slot_peach_maintenance);
            TextView tv = new TextView(this);
            tv.setText(data.statusLabel != null && !data.statusLabel.isEmpty() ? data.statusLabel : "Bảo trì");
            tv.setTextColor(Color.parseColor("#B45309"));
            tv.setTextSize(10);
            tv.setTypeface(null, Typeface.BOLD);
            tv.setGravity(Gravity.CENTER);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
            slot.addView(tv, lp);

            slot.setOnClickListener(v -> showMaintenanceDialog(pitchName));

        } else if ("BOOKED_LIVE".equals(data.type)) {
            // Ô ĐANG ĐÁ (LIVE - Màu xanh đậm)
            slot.setBackgroundResource(R.drawable.bg_slot_live);
            LinearLayout layout = createBookedSlotContent(
                    data.statusLabel != null ? data.statusLabel : "● LIVE", "#CCF638",
                    data.team, Color.WHITE,
                    data.sub != null ? data.sub : "", Color.parseColor("#D1FAE5")
            );
            slot.addView(layout);

            slot.setOnClickListener(v -> showBookingDetailDialog(data, pitchName, timeStr, slot));

        } else if ("BOOKED_FIXED".equals(data.type)) {
            // Ô LỊCH CỐ ĐỊNH (Màu xanh lam nhạt)
            slot.setBackgroundResource(R.drawable.bg_slot_custom_fixed);
            LinearLayout layout = createBookedSlotContent(
                    "Cố định", "#0369A1",
                    data.team, Color.parseColor("#0F172A"),
                    data.sub != null ? data.sub : "", Color.parseColor("#475569")
            );
            slot.addView(layout);

            slot.setOnClickListener(v -> showBookingDetailDialog(data, pitchName, timeStr, slot));

        } else {
            // Ô ĐẶT LẺ THEO TRẬN (Màu xám nhạt)
            slot.setBackgroundResource(R.drawable.bg_slot_custom_single);
            LinearLayout layout = createBookedSlotContent(
                    "Đặt lẻ", "#475569",
                    data.team, Color.parseColor("#1E293B"),
                    data.sub != null ? data.sub : "", Color.parseColor("#64748B")
            );
            slot.addView(layout);

            slot.setOnClickListener(v -> showBookingDetailDialog(data, pitchName, timeStr, slot));
        }
    }

    private LinearLayout createBookedSlotContent(String tag, String tagColor, String team, int teamColor, String sub, int subColor) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(4, 4, 4, 4);
        layout.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        TextView tvTag = new TextView(this);
        tvTag.setText(tag);
        tvTag.setTextColor(Color.parseColor(tagColor));
        tvTag.setTextSize(9);
        tvTag.setTypeface(null, Typeface.BOLD);
        layout.addView(tvTag);

        TextView tvTeam = new TextView(this);
        tvTeam.setText(team);
        tvTeam.setTextColor(teamColor);
        tvTeam.setTextSize(10);
        tvTeam.setMaxLines(2);
        tvTeam.setEllipsize(TextUtils.TruncateAt.END);
        tvTeam.setGravity(Gravity.CENTER);
        tvTeam.setTypeface(null, Typeface.BOLD);
        layout.addView(tvTeam);

        if (sub != null && !sub.isEmpty()) {
            TextView tvSub = new TextView(this);
            tvSub.setText(sub);
            tvSub.setTextColor(subColor);
            tvSub.setTextSize(8.5f);
            tvSub.setGravity(Gravity.CENTER);
            layout.addView(tvSub);
        }

        return layout;
    }

    /**
     * Bottom Sheet Dialog: Chi tiết lịch trận đấu & CHỨC NĂNG HỦY LỊCH TRỰC QUAN
     */
    private void showBookingDetailDialog(SlotData data, String pitch, String time, ViewGroup slot) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_booking_detail, null);
        dialog.setContentView(dialogView);

        TextView tvTeam = dialogView.findViewById(R.id.tvDetailTeamName);
        TextView tvStatus = dialogView.findViewById(R.id.tvDetailStatusBadge);
        TextView tvPitch = dialogView.findViewById(R.id.tvDetailPitchSubtitle);
        TextView tvDate = dialogView.findViewById(R.id.tvDetailDate);
        TextView tvTime = dialogView.findViewById(R.id.tvDetailTime);
        TextView tvPhone = dialogView.findViewById(R.id.tvDetailPhone);
        TextView tvFee = dialogView.findViewById(R.id.tvDetailFee);

        if (tvTeam != null) tvTeam.setText(data.team);
        if (tvStatus != null) tvStatus.setText(data.statusLabel != null ? data.statusLabel : "Đặt sân");
        if (tvPitch != null) tvPitch.setText(pitch + " · " + currentComplexName);
        if (tvDate != null) {
            tvDate.setText(data.date != null && !data.date.isEmpty() ? data.date : formatVietnameseDate(currentScheduleCalendar));
        }
        if (tvTime != null) tvTime.setText(time);
        if (tvPhone != null) tvPhone.setText(data.phone != null && !data.phone.isEmpty() ? data.phone : "0908 123 456");
        if (tvFee != null) tvFee.setText(data.fee != null && !data.fee.isEmpty() ? data.fee : "240.000đ");

        dialogView.findViewById(R.id.btnCloseBookingDetail).setOnClickListener(v -> dialog.dismiss());

        // CHỨC NĂNG HỦY LỊCH ĐẶT SÂN
        dialogView.findViewById(R.id.btnCancelBooking).setOnClickListener(v -> {
            showCancelBookingReasonDialog(data, pitch, time, slot, dialog);
        });

        dialogView.findViewById(R.id.btnCheckinBooking).setOnClickListener(v -> {
            Toast.makeText(this, "Đã check-in cho đội \"" + data.team + "\" vào sân thi đấu!", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setGravity(Gravity.BOTTOM);
        }
        dialog.show();
    }

    /**
     * Hộp thoại chọn lý do hủy lịch và xác nhận hoàn cọc
     */
    private void showCancelBookingReasonDialog(SlotData data, String pitch, String time, ViewGroup slot, Dialog parentDialog) {
        String[] reasons = {
                "Khách hàng báo bận / xin dời lịch",
                "Thời tiết mưa bão sân ngập nước",
                "Trùng lịch sự kiện / giải đấu nội bộ",
                "Ban quản lý điều chỉnh lịch sân",
                "Lý do khác"
        };
        final int[] selectedReasonIndex = {0};

        new AlertDialog.Builder(this)
                .setTitle("Lý do hủy lịch đặt")
                .setSingleChoiceItems(reasons, 0, (d, which) -> selectedReasonIndex[0] = which)
                .setPositiveButton("Tiếp tục", (d, which) -> {
                    String chosenReason = reasons[selectedReasonIndex[0]];

                    // Xác nhận hủy và giải phóng ô sân
                    new AlertDialog.Builder(this)
                            .setTitle("Xác nhận hủy trận: " + data.team)
                            .setMessage("• Đội: " + data.team + "\n• Sân: " + pitch + " (" + time + ")\n• Lý do: " + chosenReason + "\n\nKhung giờ này sẽ được mở lại cho khách khác đặt ngay lập tức.")
                            .setPositiveButton("Hủy trận ngay", (d2, which2) -> {
                                // 1. Chuyển slot thành AVAILABLE
                                SlotData availableData = new SlotData("AVAILABLE", "", "+", "", "", "");

                                String key = normalizeComplexKey(currentComplexName);
                                Map<Integer, SlotData> map = getOrCreateScheduleMap(key, formatDateKey(currentScheduleCalendar));
                                map.put(slot.getId(), availableData);
                                String complexKey = currentComplexName.toLowerCase().replaceAll("[^a-zA-Z0-9]", "_");
                                if (currentComplexName.contains("Tất cả") || currentComplexName.contains("Toàn hệ thống")) {
                                    complexKey = "all";
                                }
                                FirebaseBookingHelper.getLiveOwnerSchedule(complexKey, bookings -> {
                                    if (bookings != null) {
                                        for (BookingItem bk : bookings) {
                                            String tStr = bk.getTimeSlotStr() != null ? bk.getTimeSlotStr() : bk.getTimeText();
                                            String pName = bk.getSubPitchName();
                                            if (tStr != null && tStr.contains(time) && pName != null && pName.equalsIgnoreCase(pitch)) {
                                                FirebaseBookingHelper.cancelBooking(bk.getId(), null);
                                                break;
                                            }
                                        }
                                    }
                                });

                                renderSlot(slot, availableData, pitch, time);

                                if (parentDialog != null && parentDialog.isShowing()) {
                                    parentDialog.dismiss();
                                }

                                Toast.makeText(this, "Đã hủy lịch trận đấu của \"" + data.team + "\" trên Firebase!", Toast.LENGTH_LONG).show();
                            })
                            .setNegativeButton("Quay lại", null)
                            .show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    /**
     * Bottom Sheet Dialog: Tạo lịch sân mới (Gắn trực tiếp vào ô lịch)
     */
    private void showCreateScheduleDialog(String defaultPitch, String defaultTime, ViewGroup targetSlot) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_create_schedule, null);
        dialog.setContentView(dialogView);

        TextView tvPitch = dialogView.findViewById(R.id.tvSchedulePitch);
        TextView tvTime = dialogView.findViewById(R.id.tvScheduleTime);
        TextView tvDate = dialogView.findViewById(R.id.tvScheduleDate);
        View layoutDate = dialogView.findViewById(R.id.layoutScheduleDate);
        EditText edtTeam = dialogView.findViewById(R.id.edtScheduleTeam);
        EditText edtPhone = dialogView.findViewById(R.id.edtSchedulePhone);
        EditText edtFee = dialogView.findViewById(R.id.edtScheduleFee);

        final String[] bookingType = {"Đặt lẻ"};
        final Calendar selectedBookingCal = (Calendar) currentScheduleCalendar.clone();

        if (tvDate != null) {
            tvDate.setText(formatVietnameseDate(selectedBookingCal));
        }
        if (layoutDate != null) {
            layoutDate.setOnClickListener(v -> {
                DatePickerDialog datePicker = new DatePickerDialog(
                        OwnerScheduleActivity.this,
                        (view, year, month, dayOfMonth) -> {
                            selectedBookingCal.set(year, month, dayOfMonth);
                            if (tvDate != null) {
                                tvDate.setText(formatVietnameseDate(selectedBookingCal));
                            }
                        },
                        selectedBookingCal.get(Calendar.YEAR),
                        selectedBookingCal.get(Calendar.MONTH),
                        selectedBookingCal.get(Calendar.DAY_OF_MONTH)
                );
                datePicker.show();
            });
        }

        if (tvPitch != null) {
            tvPitch.setText(defaultPitch);
            dialogView.findViewById(R.id.layoutSchedulePitch).setOnClickListener(v -> {
                String[] pitches = getPitchNamesForComplex(currentComplexName);
                new AlertDialog.Builder(this)
                        .setTitle("Chọn sân đặt")
                        .setItems(pitches, (d, which) -> {
                            String chosen = pitches[which];
                            tvPitch.setText(chosen);
                            if (edtFee != null) {
                                if (chosen.contains("7")) edtFee.setText("360.000đ");
                                else edtFee.setText("220.000đ");
                            }
                        })
                        .show();
            });
        }

        if (tvTime != null) {
            tvTime.setText(defaultTime);
            dialogView.findViewById(R.id.layoutScheduleTime).setOnClickListener(v -> {
                new AlertDialog.Builder(this)
                        .setTitle("Chọn khung giờ đá")
                        .setItems(timeSlots, (d, which) -> tvTime.setText(timeSlots[which]))
                        .show();
            });
        }

        // Chọn hình thức đặt (Đặt lẻ, Cố định, Toàn sân)
        View chipSingle = dialogView.findViewById(R.id.chipTypeSingle);
        View chipFixed = dialogView.findViewById(R.id.chipTypeFixed);
        View chipFull = dialogView.findViewById(R.id.chipTypeFull);

        if (chipSingle != null) {
            chipSingle.setOnClickListener(v -> {
                bookingType[0] = "Đặt lẻ";
                Toast.makeText(this, "Hình thức: Đặt sân theo trận (Đặt lẻ)", Toast.LENGTH_SHORT).show();
            });
        }
        if (chipFixed != null) {
            chipFixed.setOnClickListener(v -> {
                bookingType[0] = "Cố định";
                Toast.makeText(this, "Hình thức: Đặt lịch cố định hàng tuần", Toast.LENGTH_SHORT).show();
            });
        }
        if (chipFull != null) {
            chipFull.setOnClickListener(v -> {
                bookingType[0] = "Đặt lẻ";
                if (tvPitch != null) tvPitch.setText("Sân 11 (Toàn sân)");
                if (edtFee != null) edtFee.setText("1.200.000đ");
                Toast.makeText(this, "Đã chọn đặt Toàn sân (Sân 11 chuẩn)!", Toast.LENGTH_SHORT).show();
            });
        }

        dialogView.findViewById(R.id.btnCloseCreateSchedule).setOnClickListener(v -> dialog.dismiss());
        dialogView.findViewById(R.id.btnSubmitCreateSchedule).setOnClickListener(v -> {
            String team = edtTeam != null ? edtTeam.getText().toString().trim() : "";
            String phone = edtPhone != null ? edtPhone.getText().toString().trim() : "";
            String pitch = tvPitch != null ? tvPitch.getText().toString() : defaultPitch;
            String time = tvTime != null ? tvTime.getText().toString() : defaultTime;
            String fee = edtFee != null && !edtFee.getText().toString().trim().isEmpty() ? edtFee.getText().toString().trim() : "240.000đ";

            if (team.isEmpty()) {
                if (edtTeam != null) edtTeam.setError("Vui lòng nhập tên đội bóng");
                return;
            }
            if (phone.isEmpty()) {
                if (edtPhone != null) edtPhone.setError("Vui lòng nhập số điện thoại");
                return;
            }

            String complexKey = currentComplexName.toLowerCase().replaceAll("[^a-zA-Z0-9]", "_");
            if (currentComplexName.contains("Tất cả") || currentComplexName.contains("Toàn hệ thống")) {
                complexKey = "all";
            }

            String vangLaiCode = fpoly.duan1.sporthub_new.utils.BookingCodeGenerator.generateVangLaiBookingCode();

            BookingItem booking = new BookingItem(
                    vangLaiCode,
                    currentComplexName,
                    team,
                    "Chờ check-in",
                    getSelectedDateStr(),
                    time,
                    fee,
                    "0đ",
                    0
            );
            booking.setComplexId(complexKey);
            booking.setSubPitchName(pitch);
            booking.setPitchName(currentComplexName);
            booking.setSubTitle(team);
            booking.setDateStr(getSelectedDateStr());
            booking.setTimeSlotStr(time);
            booking.setCustomerPhone(phone);
            booking.setCustomerName(team);
            booking.setTotalPrice(fee);
            booking.setSource("Tạo thủ công · Khách vãng lai");
            if ("Cố định".equalsIgnoreCase(bookingType[0])) {
                booking.setFixed(true);
            }

            FirebaseBookingHelper.createBooking(booking, new FirebaseBookingHelper.OnActionListener() {
                @Override
                public void onSuccess(String message) {
                    Toast.makeText(OwnerScheduleActivity.this, "Đã đẩy lịch lên Firebase thành công!", Toast.LENGTH_SHORT).show();
                    loadScheduleForComplex(currentComplexName);
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(OwnerScheduleActivity.this, "Lỗi: " + error, Toast.LENGTH_SHORT).show();
                }
            });

            // Nếu người dùng bấm trực tiếp vào 1 ô lịch cụ thể
            if (targetSlot != null) {
                String slotType = "Cố định".equals(bookingType[0]) ? "BOOKED_FIXED" : "BOOKED_SINGLE";
                SlotData newSlot = new SlotData(slotType, team, bookingType[0], pitch, phone, fee);

                String key = normalizeComplexKey(currentComplexName);
                Map<Integer, SlotData> map = complexSchedules.get(key);
                if (map != null) {
                    map.put(targetSlot.getId(), newSlot);
                }
            }

            Toast.makeText(this, "Đã tạo lịch sân thành công cho \"" + team + "\" (" + pitch + " · " + time + ")!", Toast.LENGTH_LONG).show();
            dialog.dismiss();
        });

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setGravity(Gravity.BOTTOM);
        }
        dialog.show();
    }

    private int findRowIndexForTime(String time) {
        if (time == null) return -1;
        for (int r = 0; r < timeSlots.length; r++) {
            if (timeSlots[r].equals(time)) {
                return r;
            }
        }
        return -1;
    }

    private int findColIndexForPitch(String pitch) {
        if (pitch == null) return -1;
        String[] pitches = getPitchNamesForComplex(currentComplexName);
        for (int c = 0; c < pitches.length; c++) {
            if (pitches[c].equals(pitch)) {
                return c;
            }
        }
        return -1;
    }

    /**
     * Modal: Bảo trì sân con
     */
    private void showMaintenanceDialog(String pitchName) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_maintenance_pitch, null);
        dialog.setContentView(dialogView);

        TextView tvTitle = dialogView.findViewById(R.id.tvMaintenanceTitle);
        if (tvTitle != null) {
            tvTitle.setText(pitchName + " đang bảo trì");
        }

        dialogView.findViewById(R.id.btnCloseMaintenance).setOnClickListener(v -> dialog.dismiss());
        dialogView.findViewById(R.id.btnConfirmMaintenance).setOnClickListener(v -> {
            Toast.makeText(this, "Đã kiểm tra trạng thái bảo trì cho " + pitchName + "!", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setGravity(Gravity.BOTTOM);
        }
        dialog.show();
    }

    private void showFixedBookingDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_fixed_booking, null);
        dialog.setContentView(dialogView);

        EditText edtTeam = dialogView.findViewById(R.id.edtFixedBookingTeam);
        EditText edtPhone = dialogView.findViewById(R.id.edtFixedBookingPhone);
        TextView tvComplex = dialogView.findViewById(R.id.tvFixedBookingComplex);
        TextView tvPitch = dialogView.findViewById(R.id.tvFixedBookingPitch);
        TextView tvTime = dialogView.findViewById(R.id.tvFixedBookingTime);
        TextView tvDays = dialogView.findViewById(R.id.tvFixedBookingDays);

        if (tvComplex != null) {
            tvComplex.setText(currentComplexName);
            tvComplex.setOnClickListener(v -> {
                String[] complexes = {"Cụm Sân Thăng Long", "Cụm Sân Mai Dịch", "Cụm Sân Riverside (Tạm ngưng)"};
                new AlertDialog.Builder(this)
                        .setTitle("Chọn cụm sân đặt lịch cố định")
                        .setItems(complexes, (d, which) -> {
                            if (which == 2) {
                                new AlertDialog.Builder(this)
                                        .setTitle("⚠️ Cụm sân đang Tạm ngưng")
                                        .setMessage("Cụm sân Riverside đang tạm ngưng hoạt động để bảo trì cỏ. Vui lòng chọn Cụm Thăng Long hoặc Cụm Mai Dịch để đặt lịch cố định!")
                                        .setPositiveButton("Đã hiểu", (dialog1, which1) -> dialog1.dismiss())
                                        .show();
                                return;
                            }
                            tvComplex.setText(complexes[which]);
                            if (which == 0 && tvPitch != null) {
                                tvPitch.setText("TL · Sân 5-A");
                            } else if (which == 1 && tvPitch != null) {
                                tvPitch.setText("MD · Sân 5-1");
                            }
                        })
                        .show();
            });
        }

        if (tvPitch != null) {
            tvPitch.setOnClickListener(v -> {
                String currentComplex = tvComplex != null ? tvComplex.getText().toString() : "";
                String[] pitches;
                if (currentComplex.contains("Mai Dịch")) {
                    pitches = new String[]{"MD · Sân 5-1", "MD · Sân 5-2", "MD · Sân 7-1", "MD · Sân 7-2"};
                } else {
                    pitches = new String[]{"TL · Sân 5-A", "TL · Sân 5-B", "TL · Sân 7-1", "TL · Sân 7-2", "TL · Sân 11 (Toàn sân)"};
                }

                new AlertDialog.Builder(this)
                        .setTitle("Chọn sân con")
                        .setItems(pitches, (d, which) -> tvPitch.setText(pitches[which]))
                        .show();
            });
        }

        if (tvTime != null) {
            tvTime.setOnClickListener(v -> {
                new AlertDialog.Builder(this)
                        .setTitle("Chọn khung giờ cố định")
                        .setItems(timeSlots, (d, which) -> tvTime.setText(timeSlots[which]))
                        .show();
            });
        }

        if (tvDays != null) {
            tvDays.setOnClickListener(v -> {
                String[] days = {
                        "🗓️ Thứ Hai & Thứ Sáu hàng tuần",
                        "🗓️ Thứ Ba & Thứ Bảy hàng tuần",
                        "🗓️ Thứ Tư & Chủ Nhật hàng tuần",
                        "🗓️ Thứ Hai, Tư, Sáu (3 buổi/tuần)",
                        "🗓️ Thứ Ba, Năm, Bảy (3 buổi/tuần)",
                        "🗓️ Hàng ngày trong tuần (T2 - T6)",
                        "🗓️ Cuối tuần (Thứ Bảy & Chủ Nhật)"
                };
                new AlertDialog.Builder(this)
                        .setTitle("Chọn ngày cố định trong tuần")
                        .setItems(days, (d, which) -> tvDays.setText(days[which]))
                        .show();
            });
        }

        dialogView.findViewById(R.id.btnCloseFixedBooking).setOnClickListener(v -> dialog.dismiss());
        dialogView.findViewById(R.id.btnSubmitFixedBooking).setOnClickListener(v -> {
            String team = edtTeam != null ? edtTeam.getText().toString().trim() : "";
            String phone = edtPhone != null ? edtPhone.getText().toString().trim() : "";
            String complex = tvComplex != null ? tvComplex.getText().toString() : "Cụm Thăng Long";
            String pitch = tvPitch != null ? tvPitch.getText().toString() : "Sân 5-A";
            String time = tvTime != null ? tvTime.getText().toString() : "19:00 - 20:30";
            String days = tvDays != null ? tvDays.getText().toString() : "Thứ Hai & Thứ Sáu";

            if (team.isEmpty()) {
                if (edtTeam != null) edtTeam.setError("Vui lòng nhập tên đội bóng");
                return;
            }
            if (phone.isEmpty()) {
                if (edtPhone != null) edtPhone.setError("Vui lòng nhập số điện thoại");
                return;
            }

            Toast.makeText(this, "Đã giữ lịch cố định cho \"" + team + "\" (" + pitch + " · " + time + " · " + days + ") tại " + complex + " thành công!", Toast.LENGTH_LONG).show();
            dialog.dismiss();
        });

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setGravity(Gravity.BOTTOM);
        }
        dialog.show();
    }

    private void setupBottomNav() {
        OwnerBottomNavHelper.setup(this, OwnerBottomNavHelper.TAB_SCHEDULE, () -> currentComplexName);
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(0, 0);
    }
}
