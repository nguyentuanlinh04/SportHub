package fpoly.duan1.sporthub_new.fragment;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import fpoly.duan1.sporthub_new.helper.FirebaseComplexHelper;
import fpoly.duan1.sporthub_new.NotificationActivity;
import fpoly.duan1.sporthub_new.PitchDetailActivity;
import fpoly.duan1.sporthub_new.R;
import fpoly.duan1.sporthub_new.SelectLocationActivity;
import fpoly.duan1.sporthub_new.adapter.FilterChipAdapter;
import fpoly.duan1.sporthub_new.adapter.PitchAdapter;
import fpoly.duan1.sporthub_new.model.FilterChip;
import fpoly.duan1.sporthub_new.model.FilterOptions;
import fpoly.duan1.sporthub_new.model.PitchComplex;

public class HomeFragment extends Fragment {

    private TextView tvLocation;
    private RecyclerView rvFilterChips;
    private RecyclerView rvPitches;
    private EditText edtSearch;
    private ImageButton btnFilter;

    private FilterChipAdapter filterChipAdapter;
    private PitchAdapter pitchAdapter;

    private final List<PitchComplex> fullPitchList = new ArrayList<>();
    private final List<PitchComplex> displayPitchList = new ArrayList<>();
    private final List<FilterChip> filterChips = new ArrayList<>();

    private FilterOptions activeFilterOptions = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupFilterChips();
        setupPitchList();
        setupSearchAndFilter();
        loadSavedLocation();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadSavedLocation();
    }

    private void initViews(View view) {
        tvLocation = view.findViewById(R.id.tvLocation);
        rvFilterChips = view.findViewById(R.id.rvFilterChips);
        rvPitches = view.findViewById(R.id.rvPitches);
        edtSearch = view.findViewById(R.id.edtSearch);
        btnFilter = view.findViewById(R.id.btnFilter);

        View llLocationHeader = view.findViewById(R.id.llLocationHeader);
        if (llLocationHeader != null) {
            llLocationHeader.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), SelectLocationActivity.class);
                startActivity(intent);
            });
        }

        view.findViewById(R.id.btnNotification).setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), NotificationActivity.class);
            startActivity(intent);
        });
    }

    private void loadSavedLocation() {
        if (tvLocation == null || getContext() == null) return;
        SharedPreferences pref = requireContext().getSharedPreferences("sporthub_users_db", Context.MODE_PRIVATE);
        String savedLoc = pref.getString(SelectLocationActivity.PREF_SELECTED_LOCATION, "");
        if (savedLoc == null || savedLoc.trim().isEmpty()) {
            tvLocation.setText(SelectLocationActivity.DEFAULT_LOCATION_HINT);
        } else {
            tvLocation.setText(savedLoc);
        }

        View view = getView();
        if (view != null) {
            TextView tvGreeting = view.findViewById(R.id.tvGreeting);
            if (tvGreeting != null) {
                fpoly.duan1.sporthub_new.model.User user = fpoly.duan1.sporthub_new.helper.FirebaseUserHelper.getLoggedInUser(requireContext());
                String name = fpoly.duan1.sporthub_new.utils.UserProfileManager.getInstance().getFullName(requireContext());
                if (user != null && user.getFullName() != null && !user.getFullName().isEmpty()) {
                    name = user.getFullName();
                }
                tvGreeting.setText("Xin chào, " + name);
            }
        }
    }

    private void setupFilterChips() {
        filterChips.clear();
        filterChips.add(new FilterChip("Sân 5", true, true));
        filterChips.add(new FilterChip("Sân 7", false, true));
        filterChips.add(new FilterChip("Sân 11", false, true));
        filterChips.add(new FilterChip("Có đèn chiếu sáng", false, false));

        filterChipAdapter = new FilterChipAdapter(requireContext(), filterChips, (chip, position) -> {
            filterPitchList();
        });

        rvFilterChips.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        rvFilterChips.setAdapter(filterChipAdapter);
    }

    private void setupPitchList() {
        fullPitchList.clear();
        displayPitchList.clear();

        pitchAdapter = new PitchAdapter(requireContext(), displayPitchList, pitch -> {
            Intent intent = new Intent(requireContext(), PitchDetailActivity.class);
            intent.putExtra("pitch_id", pitch.getId());
            intent.putExtra("pitch_name", pitch.getName());
            intent.putExtra("pitch_address", pitch.getDistanceAndAddress());
            intent.putExtra("pitch_rating", pitch.getRating());
            intent.putExtra("pitch_review_count", pitch.getReviewCount());
            intent.putExtra("pitch_price", pitch.getPriceText());
            startActivity(intent);
        });

        rvPitches.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvPitches.setAdapter(pitchAdapter);

        loadLiveActiveComplexes();
    }

    private void loadLiveActiveComplexes() {
        FirebaseComplexHelper.getLiveActiveComplexes(complexes -> {
            if (!isAdded() || getContext() == null) return;
            fullPitchList.clear();
            if (complexes != null && !complexes.isEmpty()) {
                fullPitchList.addAll(complexes);
            } else {
                fullPitchList.add(new PitchComplex(
                        "p1",
                        "Cụm sân Thăng Long",
                        "0,8 km · 12 Trần Thái Tông",
                        4.8,
                        126,
                        Arrays.asList("Sân 5", "Sân 7", "Đèn LED"),
                        "250.000đ",
                        "Còn trống",
                        true
                ));
            }
            filterPitchList();
        });
    }

    private void setupSearchAndFilter() {
        if (edtSearch != null) {
            edtSearch.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filterPitchList();
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        if (btnFilter != null) {
            btnFilter.setOnClickListener(v -> {
                FilterBottomSheetFragment bottomSheet = FilterBottomSheetFragment.newInstance();
                bottomSheet.setOnFilterAppliedListener(options -> {
                    activeFilterOptions = options;
                    filterPitchList();
                });
                bottomSheet.show(getChildFragmentManager(), "FilterBottomSheet");
            });
        }
    }

    private void filterPitchList() {
        String query = edtSearch != null ? edtSearch.getText().toString().trim().toLowerCase() : "";

        // Tìm chip loại sân được chọn từ FilterChipAdapter
        String chipPitchType = null;
        boolean chipLighting = false;

        for (FilterChip chip : filterChips) {
            if (chip.isSelected()) {
                if (chip.isSingleChoice()) {
                    chipPitchType = chip.getTitle();
                } else if ("Có đèn chiếu sáng".equals(chip.getTitle())) {
                    chipLighting = true;
                }
            }
        }

        displayPitchList.clear();

        for (PitchComplex pitch : fullPitchList) {
            boolean matchesSearch = query.isEmpty() ||
                    pitch.getName().toLowerCase().contains(query) ||
                    pitch.getDistanceAndAddress().toLowerCase().contains(query);

            boolean matchesChipType = (chipPitchType == null) ||
                    (pitch.getTags() != null && pitch.getTags().contains(chipPitchType));

            boolean matchesChipLighting = !chipLighting ||
                    (pitch.getTags() != null && (pitch.getTags().contains("Đèn LED") || pitch.getTags().contains("Đèn chiếu sáng")));

            if (!matchesSearch || !matchesChipType || !matchesChipLighting) {
                continue;
            }

            // Detailed FilterOptions match from FilterBottomSheetFragment
            if (activeFilterOptions != null) {
                // Pitch Size match (Sân 5 / Sân 7 / Sân 11)
                if (activeFilterOptions.getPitchSize() != null && !activeFilterOptions.getPitchSize().isEmpty()) {
                    String targetSize = activeFilterOptions.getPitchSize();
                    boolean hasSize = pitch.getTags() != null && pitch.getTags().contains(targetSize);
                    if (!hasSize && pitch.getSubPitchInfo() != null && pitch.getSubPitchInfo().contains(targetSize)) {
                        hasSize = true;
                    }
                    if (!hasSize) continue;
                }

                // Lighting match
                if (activeFilterOptions.isHasLighting()) {
                    boolean hasLight = pitch.getTags() != null &&
                            (pitch.getTags().contains("Đèn LED") || pitch.getTags().contains("Đèn chiếu sáng"));
                    if (!hasLight) continue;
                }

                // Radius distance match
                if (activeFilterOptions.getRadiusKm() > 0) {
                    double dist = parseDistanceKm(pitch.getDistanceAndAddress());
                    if (dist > activeFilterOptions.getRadiusKm()) continue;
                }

                // Price range match
                if (activeFilterOptions.getPriceRange() != null && !activeFilterOptions.getPriceRange().isEmpty()) {
                    long price = parsePrice(pitch.getPriceText());
                    String pRange = activeFilterOptions.getPriceRange();
                    if ("UNDER_200K".equals(pRange) && price >= 200000) continue;
                    if ("200K_300K".equals(pRange) && (price < 200000 || price > 300000)) continue;
                    if ("300K_400K".equals(pRange) && (price < 300000 || price > 400000)) continue;
                    if ("OVER_400K".equals(pRange) && price <= 400000) continue;
                }

                // Amenities match
                if (activeFilterOptions.isHasParking()) {
                    boolean hasPark = pitch.getTags() != null && pitch.getTags().contains("Bãi đỗ xe");
                    if (!hasPark) continue;
                }
                if (activeFilterOptions.isHasDressingRoom()) {
                    boolean hasRoom = pitch.getTags() != null && pitch.getTags().contains("Phòng thay đồ");
                    if (!hasRoom) continue;
                }
                if (activeFilterOptions.isHasCanteen()) {
                    boolean hasCant = pitch.getTags() != null && pitch.getTags().contains("Căn tin");
                    if (!hasCant) continue;
                }
            }

            displayPitchList.add(pitch);
        }

        if (pitchAdapter != null) {
            pitchAdapter.notifyDataSetChanged();
        }
    }

    private double parseDistanceKm(String distStr) {
        if (distStr == null) return 0.8;
        try {
            String clean = distStr.replace(",", ".").replaceAll("[^0-9.]", "");
            if (!clean.isEmpty()) {
                return Double.parseDouble(clean);
            }
        } catch (Exception ignored) {}
        return 0.8;
    }

    private long parsePrice(String priceStr) {
        if (priceStr == null) return 250000;
        try {
            String clean = priceStr.replaceAll("[^0-9]", "");
            if (!clean.isEmpty()) {
                return Long.parseLong(clean);
            }
        } catch (Exception ignored) {}
        return 250000;
    }
}
