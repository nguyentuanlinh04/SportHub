package fpoly.duan1.sporthub_new;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

import fpoly.duan1.sporthub_new.helper.FirebaseBookingHelper;
import fpoly.duan1.sporthub_new.helper.OwnerBottomNavHelper;
import fpoly.duan1.sporthub_new.helper.OwnerComplexManager;
import fpoly.duan1.sporthub_new.model.BookingItem;
import fpoly.duan1.sporthub_new.model.OwnerComplex;

public class OwnerFinanceActivity extends AppCompatActivity {

    private String currentComplexName = "Cụm Sân Thăng Long";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_owner_finance);

        OwnerBottomNavHelper.applyInsetsAndDisableTransitions(this, R.id.mainOwnerFinance);

        initViews();
        setupBottomNav();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateFinanceData();
    }

    private void initViews() {
        String passedComplex = getIntent().getStringExtra("COMPLEX_NAME");
        if (passedComplex != null && !passedComplex.isEmpty()) {
            currentComplexName = passedComplex;
        }

        updateFinanceData();

        TextView tvSub = findViewById(R.id.tvFinanceHeaderSubtitle);
        if (tvSub != null) {
            tvSub.setOnClickListener(v -> showComplexSwitcherDialog());
        }

        View btnBack = findViewById(R.id.btnBackFinance);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        View badgeRoleFinance = findViewById(R.id.badgeRoleFinance);
        if (badgeRoleFinance != null) {
            badgeRoleFinance.setOnClickListener(v -> {
                Intent intent = new Intent(OwnerFinanceActivity.this, OwnerProfileActivity.class);
                OwnerBottomNavHelper.startActivityNoAnim(OwnerFinanceActivity.this, intent);
            });
        }

        View btnExcel = findViewById(R.id.btnExportExcel);
        if (btnExcel != null) {
            btnExcel.setOnClickListener(v ->
                    Toast.makeText(this, "Đang xuất báo cáo Excel (" + currentComplexName + ")...", Toast.LENGTH_SHORT).show()
            );
        }

        View btnCsv = findViewById(R.id.btnExportCsv);
        if (btnCsv != null) {
            btnCsv.setOnClickListener(v ->
                    Toast.makeText(this, "Đang xuất tệp CSV (" + currentComplexName + ")...", Toast.LENGTH_SHORT).show()
            );
        }
    }

    private long getBaseRevenueForComplexName(String name, int pitchCount) {
        if (name == null) return 25000000L;
        if (name.contains("Thăng Long")) return 148650000L;
        if (name.contains("Mai Dịch")) return 137000000L;
        if (name.contains("Kiều Mai")) return 125000000L;
        if (name.contains("Nguyên Dương")) return 110000000L;
        if (name.contains("Phú Kiều")) return 95000000L;
        if (name.contains("An Bình")) return 88000000L;
        return pitchCount * 25000000L;
    }

    private int getBaseMatchesForComplexName(String name, int pitchCount) {
        if (name == null) return 60;
        if (name.contains("Thăng Long")) return 412;
        if (name.contains("Mai Dịch")) return 386;
        if (name.contains("Kiều Mai")) return 350;
        if (name.contains("Nguyên Dương")) return 290;
        if (name.contains("Phú Kiều")) return 240;
        if (name.contains("An Bình")) return 210;
        return pitchCount * 60;
    }

    private void updateFinanceData() {
        TextView tvSub = findViewById(R.id.tvFinanceHeaderSubtitle);
        TextView tvTotalRevenueMonth = findViewById(R.id.tvTotalRevenueMonth);
        TextView tvGoldHourFillRate = findViewById(R.id.tvGoldHourFillRate);
        TextView tvCompletedMatches = findViewById(R.id.tvCompletedMatches);

        final long baseRevenue;
        final int baseMatches;
        final String fillRateStr;

        boolean isAll = currentComplexName.contains("Tất cả") || currentComplexName.contains("Toàn hệ thống");

        if (isAll) {
            int totalComplexes = OwnerComplexManager.getInstance().getTotalCount();
            int totalPitches = OwnerComplexManager.getInstance().getTotalSubPitches();
            if (tvSub != null) {
                tvSub.setText("Tất cả các sân · " + totalComplexes + " cơ sở (" + totalPitches + " sân) ▾");
            }

            long sumRev = 0;
            int sumMat = 0;
            for (OwnerComplex c : OwnerComplexManager.getInstance().getComplexList()) {
                int pCount = c.getSubPitches() != null ? c.getSubPitches().size() : 4;
                sumRev += getBaseRevenueForComplexName(c.getName(), pCount);
                sumMat += getBaseMatchesForComplexName(c.getName(), pCount);
            }
            if (sumRev == 0) {
                sumRev = 285650000L;
                sumMat = 798;
            }
            baseRevenue = sumRev;
            baseMatches = sumMat;
            fillRateStr = "94,8%";
        } else {
            OwnerComplex c = OwnerComplexManager.getInstance().getComplexByName(currentComplexName);
            int pitchCount = (c != null && c.getSubPitches() != null) ? c.getSubPitches().size() : 4;
            String nameShow = c != null ? c.getName() : currentComplexName;
            if (tvSub != null) {
                tvSub.setText(nameShow + " · " + pitchCount + " sân ▾");
            }

            baseRevenue = getBaseRevenueForComplexName(currentComplexName, pitchCount);
            baseMatches = getBaseMatchesForComplexName(currentComplexName, pitchCount);

            if (currentComplexName.contains("Mai Dịch")) {
                fillRateStr = "93,5%";
            } else if (currentComplexName.contains("Thăng Long")) {
                fillRateStr = "96,2%";
            } else if (currentComplexName.contains("Kiều Mai")) {
                fillRateStr = "92,8%";
            } else if (currentComplexName.contains("Nguyên Dương")) {
                fillRateStr = "91,5%";
            } else if (currentComplexName.contains("Phú Kiều")) {
                fillRateStr = "90,8%";
            } else if (currentComplexName.contains("An Bình")) {
                fillRateStr = "90,2%";
            } else {
                fillRateStr = "91,0%";
            }
        }

        FirebaseBookingHelper.getLiveOwnerSchedule("all", bookings -> {
            if (isFinishing() || isDestroyed()) return;

            long extraRevenue = 0;
            int extraMatches = 0;

            if (bookings != null) {
                for (BookingItem bk : bookings) {
                    if (bk.getStatusCode() != 2) {
                        boolean match = isAll;
                        if (!match && bk.getPitchName() != null) {
                            String pName = bk.getPitchName().toLowerCase();
                            String cName = currentComplexName.toLowerCase();
                            if (pName.contains(cName) || cName.contains(pName)) {
                                match = true;
                            }
                        }
                        if (match) {
                            extraMatches++;
                            long price = 255000;
                            try {
                                if (bk.getTotalPrice() != null) {
                                    price = Long.parseLong(bk.getTotalPrice().replaceAll("[^0-9]", ""));
                                }
                            } catch (Exception ignored) {}
                            extraRevenue += price;
                        }
                    }
                }
            }

            long totalRevenueSum = baseRevenue + extraRevenue;
            int totalMatchesSum = baseMatches + extraMatches;

            if (tvTotalRevenueMonth != null) {
                if (totalRevenueSum == 0) {
                    tvTotalRevenueMonth.setText("0đ (Tạm ngưng)");
                } else {
                    tvTotalRevenueMonth.setText(String.format(Locale.GERMANY, "%,dđ", totalRevenueSum));
                }
            }

            if (tvGoldHourFillRate != null) tvGoldHourFillRate.setText(fillRateStr);
            if (tvCompletedMatches != null) tvCompletedMatches.setText(totalMatchesSum + " trận");
        });
    }

    private void showComplexSwitcherDialog() {
        java.util.List<String> optionsList = OwnerComplexManager.getInstance().getAllComplexOptionsForSwitcher();
        String[] options = optionsList.toArray(new String[0]);
        new AlertDialog.Builder(this)
                .setTitle("Chọn cụm sân xem doanh thu")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        currentComplexName = "Tất cả các sân";
                    } else {
                        String selected = options[which];
                        currentComplexName = selected.replace("⚽ ", "").replaceAll(" \\(.*\\)", "").trim();
                    }
                    updateFinanceData();
                    Toast.makeText(this, "Đã chuyển sang doanh thu: " + currentComplexName, Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void setupBottomNav() {
        OwnerBottomNavHelper.setup(this, OwnerBottomNavHelper.TAB_FINANCE, () -> currentComplexName);
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(0, 0);
    }
}
