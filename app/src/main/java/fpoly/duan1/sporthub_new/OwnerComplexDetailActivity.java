package fpoly.duan1.sporthub_new;

import android.Manifest;
import android.app.Dialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.File;
import java.util.List;
import java.util.Locale;

import fpoly.duan1.sporthub_new.helper.OwnerComplexManager;
import fpoly.duan1.sporthub_new.model.OwnerComplex;

public class OwnerComplexDetailActivity extends AppCompatActivity {

    private TextView tabOverview, tabPitchList, tabPriceTable;
    private View layoutOverviewContainer, layoutPitchListContainer, layoutPriceTableContainer;
    private TextView tvComplexDetailTitle, tvComplexDetailSub, tvComplexDetailAddress, tvComplexDetailHours, tvComplexDetailCoordinates, tvComplexDetailHotline;
    private View cardPitch11;
    private String currentComplexName = "Cụm Sân Thăng Long";

    private TextView tvDetailPhotosTitle;
    private int customPhotosCount = 3;
    private Uri tempCameraUri = null;

    // Pitch 5-A
    private TextView tvPitchTag5A, tvPitchStatus5A, tvPitchTitle5A, tvPitchSpec5A, tvPitchPrice5A;
    private Button btnEdit5A, btnChange5A;

    // Pitch 5-B
    private TextView tvPitchTag5B, tvPitchStatus5B, tvPitchTitle5B, tvPitchSpec5B, tvPitchPrice5B;
    private Button btnEdit5B, btnChange5B;

    // Pitch 7-1
    private TextView tvPitchTag71, tvPitchStatus71, tvPitchTitle71, tvPitchSpec71, tvPitchPrice71;
    private Button btnEdit71, btnChange71;

    // Pitch 7-2
    private TextView tvPitchTag72, tvPitchStatus72, tvPitchTitle72, tvPitchSpec72, tvPitchPrice72;
    private Button btnEdit72, btnChange72;

    // Pitch 11
    private TextView tvPitchTag11, tvPitchStatus11, tvPitchTitle11, tvPitchSpec11, tvPitchPrice11;
    private Button btnEdit11, btnChange11;

    // Price Table TextViews
    private TextView tvPriceSlot1_Pitch5, tvPriceSlot1_Pitch7, tvPriceSlot1_Pitch11;
    private TextView tvPriceSlot2_Pitch5, tvPriceSlot2_Pitch7, tvPriceSlot2_Pitch11;
    private TextView tvPriceSlot3_Pitch5, tvPriceSlot3_Pitch7, tvPriceSlot3_Pitch11;
    private TextView tvPriceSlot4_Pitch5, tvPriceSlot4_Pitch7, tvPriceSlot4_Pitch11;
    private TextView tvPriceWeekend_Pitch5, tvPriceWeekend_Pitch7, tvPriceWeekend_Pitch11;
    private Button btnQuickEditPriceTable;

    private ActivityResultLauncher<Uri> takePictureLauncher;
    private ActivityResultLauncher<String> pickGalleryLauncher;
    private ActivityResultLauncher<String> requestCameraPermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_owner_complex_detail);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainOwnerComplexDetail), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        initImagePickers();
        initViews();
        setupTabs();
        setupPitchActions();
        setupBottomNav();
    }

    private void initImagePickers() {
        takePictureLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                success -> {
                    if (success) {
                        customPhotosCount++;
                        if (tvDetailPhotosTitle != null) {
                            tvDetailPhotosTitle.setText("Hình ảnh (" + customPhotosCount + ")");
                        }
                        Toast.makeText(this, "Đã chụp và tải ảnh cơ sở lên thành công!", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        pickGalleryLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        customPhotosCount++;
                        if (tvDetailPhotosTitle != null) {
                            tvDetailPhotosTitle.setText("Hình ảnh (" + customPhotosCount + ")");
                        }
                        Toast.makeText(this, "Đã chọn và tải ảnh cơ sở từ máy thành công!", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        requestCameraPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        launchCamera();
                    } else {
                        Toast.makeText(this, "Cần cấp quyền máy ảnh để chụp hình", Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    private void initViews() {
        tabOverview = findViewById(R.id.tabOverview);
        tabPitchList = findViewById(R.id.tabPitchList);
        tabPriceTable = findViewById(R.id.tabPriceTable);

        layoutOverviewContainer = findViewById(R.id.layoutOverviewContainer);
        layoutPitchListContainer = findViewById(R.id.layoutPitchListContainer);
        layoutPriceTableContainer = findViewById(R.id.layoutPriceTableContainer);

        tvComplexDetailTitle = findViewById(R.id.tvComplexDetailTitle);
        tvComplexDetailSub = findViewById(R.id.tvComplexDetailSub);
        tvComplexDetailAddress = findViewById(R.id.tvComplexDetailAddress);
        tvComplexDetailHours = findViewById(R.id.tvComplexDetailHours);
        tvComplexDetailCoordinates = findViewById(R.id.tvComplexDetailCoordinates);
        tvComplexDetailHotline = findViewById(R.id.tvComplexDetailHotline);
        cardPitch11 = findViewById(R.id.cardPitch11);

        String complexName = getIntent().getStringExtra("COMPLEX_NAME");
        if (complexName != null && !complexName.isEmpty()) {
            currentComplexName = complexName;
        }

        bindComplexData(currentComplexName);

        if (tvComplexDetailSub != null) {
            tvComplexDetailSub.setOnClickListener(v -> showComplexSwitcherDialog());
        }

        if (tvComplexDetailHours != null) {
            tvComplexDetailHours.setOnClickListener(v -> showEditOperatingHoursPicker());
        }

        findViewById(R.id.btnBackDetail).setOnClickListener(v -> finish());

        // Nút Ghim lại vị trí bản đồ
        View btnViewMap = findViewById(R.id.btnViewMap);
        if (btnViewMap != null) {
            btnViewMap.setOnClickListener(v -> showPinMapDialog());
        }

        // Nút Xóa cụm sân này
        View btnDeleteCurrentComplex = findViewById(R.id.btnDeleteCurrentComplex);
        if (btnDeleteCurrentComplex != null) {
            btnDeleteCurrentComplex.setOnClickListener(v -> confirmDeleteCurrentComplex());
        }

        // Thêm hình ảnh cơ sở (+)
        tvDetailPhotosTitle = findViewById(R.id.tvDetailPhotosTitle);
        View btnAddDetailPhoto = findViewById(R.id.btnAddDetailPhoto);
        if (btnAddDetailPhoto != null) {
            btnAddDetailPhoto.setOnClickListener(v -> showChooseImageSourceDialog());
        }

        View badgeRoleDetail = findViewById(R.id.badgeRoleDetail);
        if (badgeRoleDetail != null) {
            badgeRoleDetail.setOnClickListener(v -> {
                Intent intent = new Intent(OwnerComplexDetailActivity.this, OwnerProfileActivity.class);
                startActivity(intent);
            });
        }

        // Sub pitch cards
        tvPitchTag5A = findViewById(R.id.tvPitchTag5A);
        tvPitchStatus5A = findViewById(R.id.tvPitchStatus5A);
        tvPitchTitle5A = findViewById(R.id.tvPitchTitle5A);
        tvPitchSpec5A = findViewById(R.id.tvPitchSpec5A);
        tvPitchPrice5A = findViewById(R.id.tvPitchPrice5A);
        btnEdit5A = findViewById(R.id.btnEdit5A);
        btnChange5A = findViewById(R.id.btnChange5A);

        tvPitchTag5B = findViewById(R.id.tvPitchTag5B);
        tvPitchStatus5B = findViewById(R.id.tvPitchStatus5B);
        tvPitchTitle5B = findViewById(R.id.tvPitchTitle5B);
        tvPitchSpec5B = findViewById(R.id.tvPitchSpec5B);
        tvPitchPrice5B = findViewById(R.id.tvPitchPrice5B);
        btnEdit5B = findViewById(R.id.btnEdit5B);
        btnChange5B = findViewById(R.id.btnChange5B);

        tvPitchTag71 = findViewById(R.id.tvPitchTag71);
        tvPitchStatus71 = findViewById(R.id.tvPitchStatus71);
        tvPitchTitle71 = findViewById(R.id.tvPitchTitle71);
        tvPitchSpec71 = findViewById(R.id.tvPitchSpec71);
        tvPitchPrice71 = findViewById(R.id.tvPitchPrice71);
        btnEdit71 = findViewById(R.id.btnEdit71);
        btnChange71 = findViewById(R.id.btnChange71);

        tvPitchTag72 = findViewById(R.id.tvPitchTag72);
        tvPitchStatus72 = findViewById(R.id.tvPitchStatus72);
        tvPitchTitle72 = findViewById(R.id.tvPitchTitle72);
        tvPitchSpec72 = findViewById(R.id.tvPitchSpec72);
        tvPitchPrice72 = findViewById(R.id.tvPitchPrice72);
        btnEdit72 = findViewById(R.id.btnEdit72);
        btnChange72 = findViewById(R.id.btnChange72);

        tvPitchTag11 = findViewById(R.id.tvPitchTag11);
        tvPitchStatus11 = findViewById(R.id.tvPitchStatus11);
        tvPitchTitle11 = findViewById(R.id.tvPitchTitle11);
        tvPitchSpec11 = findViewById(R.id.tvPitchSpec11);
        tvPitchPrice11 = findViewById(R.id.tvPitchPrice11);
        btnEdit11 = findViewById(R.id.btnEdit11);
        btnChange11 = findViewById(R.id.btnChange11);

        // Price table views
        tvPriceSlot1_Pitch5 = findViewById(R.id.tvPriceSlot1_Pitch5);
        tvPriceSlot1_Pitch7 = findViewById(R.id.tvPriceSlot1_Pitch7);
        tvPriceSlot1_Pitch11 = findViewById(R.id.tvPriceSlot1_Pitch11);

        tvPriceSlot2_Pitch5 = findViewById(R.id.tvPriceSlot2_Pitch5);
        tvPriceSlot2_Pitch7 = findViewById(R.id.tvPriceSlot2_Pitch7);
        tvPriceSlot2_Pitch11 = findViewById(R.id.tvPriceSlot2_Pitch11);

        tvPriceSlot3_Pitch5 = findViewById(R.id.tvPriceSlot3_Pitch5);
        tvPriceSlot3_Pitch7 = findViewById(R.id.tvPriceSlot3_Pitch7);
        tvPriceSlot3_Pitch11 = findViewById(R.id.tvPriceSlot3_Pitch11);

        tvPriceSlot4_Pitch5 = findViewById(R.id.tvPriceSlot4_Pitch5);
        tvPriceSlot4_Pitch7 = findViewById(R.id.tvPriceSlot4_Pitch7);
        tvPriceSlot4_Pitch11 = findViewById(R.id.tvPriceSlot4_Pitch11);

        tvPriceWeekend_Pitch5 = findViewById(R.id.tvPriceWeekend_Pitch5);
        tvPriceWeekend_Pitch7 = findViewById(R.id.tvPriceWeekend_Pitch7);
        tvPriceWeekend_Pitch11 = findViewById(R.id.tvPriceWeekend_Pitch11);

        btnQuickEditPriceTable = findViewById(R.id.btnQuickEditPriceTable);
    }

    private void showChooseImageSourceDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_choose_image_source, null);
        dialog.setContentView(dialogView);

        TextView tvTitle = dialogView.findViewById(R.id.tvImageSourceTitle);
        if (tvTitle != null) {
            tvTitle.setText("Thêm hình ảnh cho " + currentComplexName);
        }

        // Chụp ảnh mới
        dialogView.findViewById(R.id.btnOptionCamera).setOnClickListener(v -> {
            dialog.dismiss();
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                launchCamera();
            } else {
                requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA);
            }
        });

        // Chọn ảnh từ máy
        dialogView.findViewById(R.id.btnOptionGallery).setOnClickListener(v -> {
            dialog.dismiss();
            pickGalleryLauncher.launch("image/*");
        });

        dialogView.findViewById(R.id.btnCancelImageSource).setOnClickListener(v -> dialog.dismiss());

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setGravity(Gravity.BOTTOM);
        }
        dialog.show();
    }

    private void launchCamera() {
        try {
            File cacheDir = new File(getCacheDir(), "camera_cache");
            if (!cacheDir.exists()) {
                cacheDir.mkdirs();
            }
            File imageFile = File.createTempFile("detail_" + System.currentTimeMillis(), ".jpg", cacheDir);
            tempCameraUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", imageFile);
            takePictureLauncher.launch(tempCameraUri);
        } catch (Exception e) {
            Toast.makeText(this, "Không thể mở máy ảnh", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDeleteCurrentComplex() {
        if (currentComplexName.contains("Tất cả")) {
            Toast.makeText(this, "Không thể xóa mục 'Tất cả các sân'. Vui lòng chọn một cụm sân cụ thể để xóa.", Toast.LENGTH_LONG).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa cụm sân")
                .setMessage("Bạn có chắc chắn muốn xóa \"" + currentComplexName + "\" không?\n\nToàn bộ thông tin cơ sở và các sân con thuộc cụm này sẽ bị xóa khỏi hệ thống.")
                .setPositiveButton("Xóa cụm sân", (dialog, which) -> {
                    OwnerComplexManager.getInstance().deleteComplexByName(currentComplexName);
                    Toast.makeText(this, "Đã xóa cụm sân \"" + currentComplexName + "\" thành công!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showComplexSwitcherDialog() {
        List<String> optionsList = OwnerComplexManager.getInstance().getAllComplexOptionsForSwitcher();
        String[] options = optionsList.toArray(new String[0]);
        new AlertDialog.Builder(this)
                .setTitle("Chọn cụm sân quản lý")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        bindComplexData("Tất cả các sân");
                    } else {
                        String selected = options[which];
                        String extracted = selected.replace("⚽ ", "").replaceAll(" \\(.*\\)", "").trim();
                        bindComplexData(extracted);
                    }
                    Toast.makeText(this, "Đã chuyển sang: " + currentComplexName, Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void bindComplexData(String name) {
        if (name == null || name.isEmpty()) {
            name = "Cụm Sân Thăng Long";
        }

        OwnerComplex found = OwnerComplexManager.getInstance().getComplexByName(name);
        if (found != null) {
            currentComplexName = found.getName();
            if (tvComplexDetailTitle != null) tvComplexDetailTitle.setText(found.getName());
            if (tvComplexDetailSub != null) tvComplexDetailSub.setText(found.getName() + " · " + found.getSubPitchesCount() + " sân ▾");
            if (tvComplexDetailAddress != null) tvComplexDetailAddress.setText(found.getAddress());
            if (tvComplexDetailHours != null) tvComplexDetailHours.setText("Khung giờ mở cửa · " + found.getHours());
            if (tvComplexDetailCoordinates != null) {
                tvComplexDetailCoordinates.setText(found.getCoordinates() != null && !found.getCoordinates().isEmpty()
                        ? found.getCoordinates()
                        : "21.0285° B, 105.8542° Đ");
            }
            if (tvComplexDetailHotline != null) tvComplexDetailHotline.setText(found.getHotline());
            if (tabPitchList != null) tabPitchList.setText("Sân con (" + found.getSubPitchesCount() + ")");
            if (cardPitch11 != null) cardPitch11.setVisibility(found.getSubPitchesCount() >= 5 ? View.VISIBLE : View.GONE);
            return;
        }

        if (name.contains("Tất cả") || name.contains("Toàn hệ thống")) {
            currentComplexName = "Tất cả các sân";
            int total = OwnerComplexManager.getInstance().getTotalCount();
            int pitches = OwnerComplexManager.getInstance().getTotalSubPitches();
            if (tvComplexDetailTitle != null) tvComplexDetailTitle.setText("Tất cả các sân");
            if (tvComplexDetailSub != null) tvComplexDetailSub.setText("Tất cả các sân · " + total + " cơ sở · " + pitches + " sân ▾");
            if (tvComplexDetailAddress != null) tvComplexDetailAddress.setText("Toàn bộ các cơ sở trong hệ thống");
            if (tvComplexDetailHours != null) tvComplexDetailHours.setText("Khung giờ mở cửa · 05:30 - 23:30");
            if (tvComplexDetailCoordinates != null) tvComplexDetailCoordinates.setText("Toàn quốc · " + total + " cụm sân");
            if (tvComplexDetailHotline != null) tvComplexDetailHotline.setText("1900 6868");
            if (tabPitchList != null) tabPitchList.setText("Sân con (" + pitches + ")");
            if (cardPitch11 != null) cardPitch11.setVisibility(View.VISIBLE);
        } else {
            currentComplexName = name;
            if (tvComplexDetailTitle != null) tvComplexDetailTitle.setText(name);
            if (tvComplexDetailSub != null) tvComplexDetailSub.setText(name + " · 4 sân ▾");
            if (tvComplexDetailAddress != null) tvComplexDetailAddress.setText("Hà Nội, Việt Nam");
            if (tvComplexDetailHours != null) tvComplexDetailHours.setText("Khung giờ mở cửa · 06:00 - 23:00");
            if (tvComplexDetailCoordinates != null) tvComplexDetailCoordinates.setText("21.0285° B, 105.8542° Đ");
            if (tvComplexDetailHotline != null) tvComplexDetailHotline.setText("0908 123 456");
            if (tabPitchList != null) tabPitchList.setText("Sân con (4)");
            if (cardPitch11 != null) cardPitch11.setVisibility(View.GONE);
        }
    }

    private void showEditOperatingHoursPicker() {
        int defOpenH = 5, defOpenM = 30;
        int defCloseH = 23, defCloseM = 30;
        if (tvComplexDetailHours != null) {
            String text = tvComplexDetailHours.getText().toString();
            try {
                String[] parts = text.split("·");
                if (parts.length > 1) {
                    String timeRange = parts[1].trim();
                    String[] times = timeRange.split("–|-");
                    if (times.length == 2) {
                        String[] op = times[0].trim().split(":");
                        String[] cl = times[1].trim().split(":");
                        defOpenH = Integer.parseInt(op[0].trim());
                        defOpenM = Integer.parseInt(op[1].trim());
                        defCloseH = Integer.parseInt(cl[0].trim());
                        defCloseM = Integer.parseInt(cl[1].trim());
                    }
                }
            } catch (Exception ignored) {}
        }

        final int closeH = defCloseH;
        final int closeM = defCloseM;

        MaterialTimePicker openPicker = new MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_24H)
                .setHour(defOpenH)
                .setMinute(defOpenM)
                .setTitleText("Set time")
                .setInputMode(MaterialTimePicker.INPUT_MODE_KEYBOARD)
                .build();

        openPicker.addOnPositiveButtonClickListener(v -> {
            int openH = openPicker.getHour();
            int openM = openPicker.getMinute();
            String openStr = String.format(Locale.getDefault(), "%02d:%02d", openH, openM);

            MaterialTimePicker closePicker = new MaterialTimePicker.Builder()
                    .setTimeFormat(TimeFormat.CLOCK_24H)
                    .setHour(closeH)
                    .setMinute(closeM)
                    .setTitleText("Set time")
                    .setInputMode(MaterialTimePicker.INPUT_MODE_KEYBOARD)
                    .build();

            closePicker.addOnPositiveButtonClickListener(v2 -> {
                int clH = closePicker.getHour();
                int clM = closePicker.getMinute();
                String closeStr = String.format(Locale.getDefault(), "%02d:%02d", clH, clM);

                String newHours = openStr + " – " + closeStr;
                if (tvComplexDetailHours != null) {
                    tvComplexDetailHours.setText("Khung giờ mở cửa · " + newHours + " · Hằng ngày");
                }
                OwnerComplexManager.getInstance().updateHours(currentComplexName, newHours);
                Toast.makeText(this, "Đã cập nhật khung giờ mở cửa: " + newHours, Toast.LENGTH_SHORT).show();
            });

            closePicker.show(getSupportFragmentManager(), "CLOSE_TIME_PICKER");
        });

        openPicker.show(getSupportFragmentManager(), "OPEN_TIME_PICKER");
    }

    private void showPinMapDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_pin_map_location, null);
        dialog.setContentView(dialogView);

        EditText edtAddress = dialogView.findViewById(R.id.edtPinAddress);
        EditText edtLat = dialogView.findViewById(R.id.edtPinLatitude);
        EditText edtLng = dialogView.findViewById(R.id.edtPinLongitude);
        TextView tvBadge = dialogView.findViewById(R.id.tvPinBadgeCoordinates);
        View simulatedCanvas = dialogView.findViewById(R.id.layoutSimulatedMapCanvas);

        OwnerComplex complex = OwnerComplexManager.getInstance().getComplexByName(currentComplexName);
        double initialLat = (complex != null && complex.getLatitude() != 0) ? complex.getLatitude() : 21.028511;
        double initialLng = (complex != null && complex.getLongitude() != 0) ? complex.getLongitude() : 105.854167;
        String initialAddress = (complex != null && complex.getAddress() != null)
                ? complex.getAddress()
                : (tvComplexDetailAddress != null ? tvComplexDetailAddress.getText().toString() : "Hà Nội, Việt Nam");

        edtAddress.setText(initialAddress);
        final double[] tempCoords = new double[]{initialLat, initialLng};
        edtLat.setText(String.format(Locale.US, "%.6f", tempCoords[0]));
        edtLng.setText(String.format(Locale.US, "%.6f", tempCoords[1]));
        tvBadge.setText(String.format(Locale.US, "%.4f° B, %.4f° Đ", tempCoords[0], tempCoords[1]));

        // Auto geocode button
        dialogView.findViewById(R.id.btnAutoGeocode).setOnClickListener(v -> {
            String target = edtAddress.getText().toString().trim().toLowerCase();
            if (target.contains("hồ chí minh") || target.contains("hcm") || target.contains("thủ đức") || target.contains("quận 1") || target.contains("quận 7")) {
                tempCoords[0] = 10.776889 + (Math.abs(target.hashCode() % 1000) / 100000.0);
                tempCoords[1] = 106.700806 + (Math.abs(target.hashCode() % 800) / 100000.0);
            } else if (target.contains("đà nẵng")) {
                tempCoords[0] = 16.054407 + (Math.abs(target.hashCode() % 1000) / 100000.0);
                tempCoords[1] = 108.202167 + (Math.abs(target.hashCode() % 800) / 100000.0);
            } else if (target.contains("hải phòng")) {
                tempCoords[0] = 20.844912 + (Math.abs(target.hashCode() % 1000) / 100000.0);
                tempCoords[1] = 106.688084 + (Math.abs(target.hashCode() % 800) / 100000.0);
            } else if (target.contains("cần thơ")) {
                tempCoords[0] = 10.045162 + (Math.abs(target.hashCode() % 1000) / 100000.0);
                tempCoords[1] = 105.746853 + (Math.abs(target.hashCode() % 800) / 100000.0);
            } else {
                tempCoords[0] = 21.028511 + (Math.abs(target.hashCode() % 1000) / 100000.0);
                tempCoords[1] = 105.854167 + (Math.abs(target.hashCode() % 800) / 100000.0);
            }
            edtLat.setText(String.format(Locale.US, "%.6f", tempCoords[0]));
            edtLng.setText(String.format(Locale.US, "%.6f", tempCoords[1]));
            String coordsStr = String.format(Locale.US, "%.4f° B, %.4f° Đ", tempCoords[0], tempCoords[1]);
            tvBadge.setText(coordsStr);
            Toast.makeText(this, "Đã tự động xác định tọa độ từ địa chỉ cơ sở!", Toast.LENGTH_SHORT).show();
        });

        // Current GPS button
        dialogView.findViewById(R.id.btnCurrentGps).setOnClickListener(v -> {
            tempCoords[0] = 21.038245;
            tempCoords[1] = 105.782789;
            edtLat.setText(String.format(Locale.US, "%.6f", tempCoords[0]));
            edtLng.setText(String.format(Locale.US, "%.6f", tempCoords[1]));
            String coordsStr = String.format(Locale.US, "%.4f° B, %.4f° Đ", tempCoords[0], tempCoords[1]);
            tvBadge.setText(coordsStr);
            Toast.makeText(this, "Đã lấy tọa độ GPS từ vị trí hiện tại của thiết bị!", Toast.LENGTH_SHORT).show();
        });

        // Interactive touch on map canvas
        if (simulatedCanvas != null) {
            simulatedCanvas.setOnClickListener(v -> {
                tempCoords[0] += (Math.random() - 0.5) * 0.001;
                tempCoords[1] += (Math.random() - 0.5) * 0.001;
                edtLat.setText(String.format(Locale.US, "%.6f", tempCoords[0]));
                edtLng.setText(String.format(Locale.US, "%.6f", tempCoords[1]));
                String coordsStr = String.format(Locale.US, "%.4f° B, %.4f° Đ", tempCoords[0], tempCoords[1]);
                tvBadge.setText(coordsStr);
                Toast.makeText(this, "Đã dịch chuyển tâm ghim trên bản đồ!", Toast.LENGTH_SHORT).show();
            });
        }

        // Open Google Maps
        dialogView.findViewById(R.id.btnOpenGoogleMaps).setOnClickListener(v -> {
            try {
                double lat = Double.parseDouble(edtLat.getText().toString().trim());
                double lng = Double.parseDouble(edtLng.getText().toString().trim());
                String label = currentComplexName;
                Uri gmmIntentUri = Uri.parse("geo:" + lat + "," + lng + "?q=" + lat + "," + lng + "(" + Uri.encode(label) + ")");
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                startActivity(mapIntent);
            } catch (Exception e) {
                Toast.makeText(this, "Không thể mở ứng dụng bản đồ hoặc tọa độ chưa hợp lệ.", Toast.LENGTH_SHORT).show();
            }
        });

        // Close button
        dialogView.findViewById(R.id.btnClosePinMap).setOnClickListener(v -> dialog.dismiss());

        // Confirm button
        dialogView.findViewById(R.id.btnConfirmPinLocation).setOnClickListener(v -> {
            double finalLat;
            double finalLng;
            try {
                finalLat = Double.parseDouble(edtLat.getText().toString().trim());
                finalLng = Double.parseDouble(edtLng.getText().toString().trim());
            } catch (Exception ignored) {
                finalLat = tempCoords[0];
                finalLng = tempCoords[1];
            }
            String coordsStr = String.format(Locale.US, "%.4f° B, %.4f° Đ", finalLat, finalLng);

            // Update in OwnerComplexManager
            OwnerComplexManager.getInstance().updateCoordinates(currentComplexName, finalLat, finalLng, coordsStr);

            if (tvComplexDetailCoordinates != null) {
                tvComplexDetailCoordinates.setText(coordsStr);
            }

            Toast.makeText(this, "Đã ghim vị trí mới cho \"" + currentComplexName + "\" thành công!", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setGravity(Gravity.BOTTOM);
        }
        dialog.show();
    }

    private void setupTabs() {
        tabOverview.setOnClickListener(v -> selectSubTab(0));
        tabPitchList.setOnClickListener(v -> selectSubTab(1));
        tabPriceTable.setOnClickListener(v -> selectSubTab(2));
    }

    private void selectSubTab(int index) {
        int unselectedColor = ContextCompat.getColor(this, R.color.owner_chip_unselected_text);

        // Reset sub tabs
        tabOverview.setBackgroundResource(R.drawable.bg_owner_chip_unselected);
        tabOverview.setTextColor(unselectedColor);
        tabOverview.setTypeface(null, Typeface.NORMAL);

        tabPitchList.setBackgroundResource(R.drawable.bg_owner_chip_unselected);
        tabPitchList.setTextColor(unselectedColor);
        tabPitchList.setTypeface(null, Typeface.NORMAL);

        tabPriceTable.setBackgroundResource(R.drawable.bg_owner_chip_unselected);
        tabPriceTable.setTextColor(unselectedColor);
        tabPriceTable.setTypeface(null, Typeface.NORMAL);

        layoutOverviewContainer.setVisibility(View.GONE);
        layoutPitchListContainer.setVisibility(View.GONE);
        layoutPriceTableContainer.setVisibility(View.GONE);

        if (index == 0) {
            tabOverview.setBackgroundResource(R.drawable.bg_owner_chip_selected);
            tabOverview.setTextColor(Color.WHITE);
            tabOverview.setTypeface(null, Typeface.BOLD);
            layoutOverviewContainer.setVisibility(View.VISIBLE);
        } else if (index == 1) {
            tabPitchList.setBackgroundResource(R.drawable.bg_owner_chip_selected);
            tabPitchList.setTextColor(Color.WHITE);
            tabPitchList.setTypeface(null, Typeface.BOLD);
            layoutPitchListContainer.setVisibility(View.VISIBLE);
        } else {
            tabPriceTable.setBackgroundResource(R.drawable.bg_owner_chip_selected);
            tabPriceTable.setTextColor(Color.WHITE);
            tabPriceTable.setTypeface(null, Typeface.BOLD);
            layoutPriceTableContainer.setVisibility(View.VISIBLE);
        }
    }

    private void setupPitchActions() {
        // Nút "+ Thêm sân"
        findViewById(R.id.btnAddSubPitch).setOnClickListener(v -> showAddSubPitchDialog());

        // Nút ✏️ Sửa Sân 5-A
        if (btnEdit5A != null) {
            btnEdit5A.setOnClickListener(v -> showEditSubPitchDialog(
                    tvPitchTitle5A != null ? tvPitchTitle5A.getText().toString() : "Sân 5-A",
                    tvPitchTag5A != null ? tvPitchTag5A.getText().toString() : "Sân 5",
                    tvPitchSpec5A != null ? tvPitchSpec5A.getText().toString() : "20 × 40 m · Cỏ kim cương 5 cm",
                    tvPitchPrice5A != null ? tvPitchPrice5A.getText().toString() : "220.000đ/giờ",
                    tvPitchStatus5A != null ? tvPitchStatus5A.getText().toString() : "Hoạt động",
                    tvPitchTitle5A, tvPitchSpec5A, tvPitchPrice5A, tvPitchStatus5A, tvPitchTag5A, btnChange5A
            ));
        }

        // Nút ✏️ Sửa Sân 5-B
        if (btnEdit5B != null) {
            btnEdit5B.setOnClickListener(v -> showEditSubPitchDialog(
                    tvPitchTitle5B != null ? tvPitchTitle5B.getText().toString() : "Sân 5-B",
                    tvPitchTag5B != null ? tvPitchTag5B.getText().toString() : "Sân 5",
                    tvPitchSpec5B != null ? tvPitchSpec5B.getText().toString() : "20 × 40 m · Cỏ kim cương 5 cm",
                    tvPitchPrice5B != null ? tvPitchPrice5B.getText().toString() : "220.000đ/giờ",
                    tvPitchStatus5B != null ? tvPitchStatus5B.getText().toString() : "Hoạt động",
                    tvPitchTitle5B, tvPitchSpec5B, tvPitchPrice5B, tvPitchStatus5B, tvPitchTag5B, btnChange5B
            ));
        }

        // Nút ✏️ Sửa Sân 7-1
        if (btnEdit71 != null) {
            btnEdit71.setOnClickListener(v -> showEditSubPitchDialog(
                    tvPitchTitle71 != null ? tvPitchTitle71.getText().toString() : "Sân 7-1 (ghép)",
                    tvPitchTag71 != null ? tvPitchTag71.getText().toString() : "Sân 7",
                    tvPitchSpec71 != null ? tvPitchSpec71.getText().toString() : "33 × 52 m · Ghép từ 5-A và 5-B",
                    tvPitchPrice71 != null ? tvPitchPrice71.getText().toString() : "380.000đ/giờ",
                    tvPitchStatus71 != null ? tvPitchStatus71.getText().toString() : "Hoạt động",
                    tvPitchTitle71, tvPitchSpec71, tvPitchPrice71, tvPitchStatus71, tvPitchTag71, btnChange71
            ));
        }

        // Nút ✏️ Sửa Sân 7-2
        if (btnEdit72 != null) {
            btnEdit72.setOnClickListener(v -> showEditSubPitchDialog(
                    tvPitchTitle72 != null ? tvPitchTitle72.getText().toString() : "Sân 7-2",
                    tvPitchTag72 != null ? tvPitchTag72.getText().toString() : "Sân 7",
                    tvPitchSpec72 != null ? tvPitchSpec72.getText().toString() : "30 × 50 m · Monofilament 5,5 cm",
                    tvPitchPrice72 != null ? tvPitchPrice72.getText().toString() : "380.000đ/giờ",
                    tvPitchStatus72 != null ? tvPitchStatus72.getText().toString() : "Bảo trì",
                    tvPitchTitle72, tvPitchSpec72, tvPitchPrice72, tvPitchStatus72, tvPitchTag72, btnChange72
            ));
        }

        // Nút ✏️ Sửa Sân 11
        if (btnEdit11 != null) {
            btnEdit11.setOnClickListener(v -> showEditSubPitchDialog(
                    tvPitchTitle11 != null ? tvPitchTitle11.getText().toString() : "Sân 11",
                    tvPitchTag11 != null ? tvPitchTag11.getText().toString() : "Sân 11",
                    tvPitchSpec11 != null ? tvPitchSpec11.getText().toString() : "68 × 105 m · Cỏ tự nhiên Zeon Zoysia",
                    tvPitchPrice11 != null ? tvPitchPrice11.getText().toString() : "1.200.000đ/giờ",
                    tvPitchStatus11 != null ? tvPitchStatus11.getText().toString() : "Hoạt động",
                    tvPitchTitle11, tvPitchSpec11, tvPitchPrice11, tvPitchStatus11, tvPitchTag11, btnChange11
            ));
        }

        // Click cả thẻ sân con để sửa
        View card5A = findViewById(R.id.cardSubPitch5A);
        if (card5A != null) card5A.setOnClickListener(v -> { if (btnEdit5A != null) btnEdit5A.performClick(); });
        View card5B = findViewById(R.id.cardSubPitch5B);
        if (card5B != null) card5B.setOnClickListener(v -> { if (btnEdit5B != null) btnEdit5B.performClick(); });
        View card71 = findViewById(R.id.cardSubPitch71);
        if (card71 != null) card71.setOnClickListener(v -> { if (btnEdit71 != null) btnEdit71.performClick(); });
        View card72 = findViewById(R.id.cardSubPitch72);
        if (card72 != null) card72.setOnClickListener(v -> { if (btnEdit72 != null) btnEdit72.performClick(); });
        View card11 = findViewById(R.id.cardPitch11);
        if (card11 != null) card11.setOnClickListener(v -> { if (btnEdit11 != null) btnEdit11.performClick(); });

        // Nút "✏️ Chỉnh sửa bảng giá" ở Tab 3
        if (btnQuickEditPriceTable != null) {
            btnQuickEditPriceTable.setOnClickListener(v -> showEditSubPitchDialog(
                    "Bảng giá chung",
                    "Sân 5",
                    "Áp dụng cho toàn bộ các khung giờ",
                    "220.000đ/giờ",
                    "Hoạt động",
                    null, null, null, null, null, null
            ));
        }

        // Nút Bảo trì / Mở lại sân
        if (btnChange5A != null) btnChange5A.setOnClickListener(v -> toggleMaintenance(tvPitchStatus5A, btnChange5A, "Sân 5-A"));
        if (btnChange5B != null) btnChange5B.setOnClickListener(v -> toggleMaintenance(tvPitchStatus5B, btnChange5B, "Sân 5-B"));
        if (btnChange71 != null) btnChange71.setOnClickListener(v -> toggleMaintenance(tvPitchStatus71, btnChange71, "Sân 7-1 (ghép)"));
        if (btnChange72 != null) btnChange72.setOnClickListener(v -> toggleMaintenance(tvPitchStatus72, btnChange72, "Sân 7-2"));
        if (btnChange11 != null) btnChange11.setOnClickListener(v -> toggleMaintenance(tvPitchStatus11, btnChange11, "Sân 11"));
    }

    private void toggleMaintenance(TextView tvStatus, Button btnChange, String pitchName) {
        if (tvStatus == null || btnChange == null) return;
        boolean isCurrentlyActive = "Hoạt động".equalsIgnoreCase(tvStatus.getText().toString());
        if (isCurrentlyActive) {
            showMaintenanceDialog(pitchName, tvStatus, btnChange);
        } else {
            tvStatus.setText("Hoạt động");
            tvStatus.setBackgroundResource(R.drawable.bg_owner_status_active);
            tvStatus.setTextColor(ContextCompat.getColor(this, R.color.owner_status_active_text));
            btnChange.setText("Bảo trì");
            btnChange.setBackgroundResource(R.drawable.bg_owner_btn_manage);
            btnChange.setTextColor(ContextCompat.getColor(this, R.color.owner_btn_manage_text));
            Toast.makeText(this, "Đã mở lại hoạt động cho " + pitchName + " thành công!", Toast.LENGTH_SHORT).show();
        }
    }

    private String getPriceFor(int slot, String type) {
        if ("Sân 5".equals(type)) {
            switch (slot) {
                case 1: return tvPriceSlot1_Pitch5 != null ? tvPriceSlot1_Pitch5.getText().toString() : "180.000";
                case 2: return tvPriceSlot2_Pitch5 != null ? tvPriceSlot2_Pitch5.getText().toString() : "240.000";
                case 3: return tvPriceSlot3_Pitch5 != null ? tvPriceSlot3_Pitch5.getText().toString() : "310.000";
                case 4: return tvPriceSlot4_Pitch5 != null ? tvPriceSlot4_Pitch5.getText().toString() : "200.000";
                case 5: return tvPriceWeekend_Pitch5 != null ? tvPriceWeekend_Pitch5.getText().toString() : "40.000";
            }
        } else if ("Sân 7".equals(type)) {
            switch (slot) {
                case 1: return tvPriceSlot1_Pitch7 != null ? tvPriceSlot1_Pitch7.getText().toString() : "300.000";
                case 2: return tvPriceSlot2_Pitch7 != null ? tvPriceSlot2_Pitch7.getText().toString() : "420.000";
                case 3: return tvPriceSlot3_Pitch7 != null ? tvPriceSlot3_Pitch7.getText().toString() : "580.000";
                case 4: return tvPriceSlot4_Pitch7 != null ? tvPriceSlot4_Pitch7.getText().toString() : "450.000";
                case 5: return tvPriceWeekend_Pitch7 != null ? tvPriceWeekend_Pitch7.getText().toString() : "70.000";
            }
        } else {
            switch (slot) {
                case 1: return tvPriceSlot1_Pitch11 != null ? tvPriceSlot1_Pitch11.getText().toString() : "900.000";
                case 2: return tvPriceSlot2_Pitch11 != null ? tvPriceSlot2_Pitch11.getText().toString() : "1.200.000";
                case 3: return tvPriceSlot3_Pitch11 != null ? tvPriceSlot3_Pitch11.getText().toString() : "1.800.000";
                case 4: return tvPriceSlot4_Pitch11 != null ? tvPriceSlot4_Pitch11.getText().toString() : "1.300.000";
                case 5: return tvPriceWeekend_Pitch11 != null ? tvPriceWeekend_Pitch11.getText().toString() : "200.000";
            }
        }
        return "200.000";
    }

    private void updatePriceTableFor(String type, String s1, String s2, String s3, String s4, String wk) {
        if ("Sân 5".equals(type)) {
            if (tvPriceSlot1_Pitch5 != null) tvPriceSlot1_Pitch5.setText(s1);
            if (tvPriceSlot2_Pitch5 != null) tvPriceSlot2_Pitch5.setText(s2);
            if (tvPriceSlot3_Pitch5 != null) tvPriceSlot3_Pitch5.setText(s3);
            if (tvPriceSlot4_Pitch5 != null) tvPriceSlot4_Pitch5.setText(s4);
            if (tvPriceWeekend_Pitch5 != null) tvPriceWeekend_Pitch5.setText(wk);
        } else if ("Sân 7".equals(type)) {
            if (tvPriceSlot1_Pitch7 != null) tvPriceSlot1_Pitch7.setText(s1);
            if (tvPriceSlot2_Pitch7 != null) tvPriceSlot2_Pitch7.setText(s2);
            if (tvPriceSlot3_Pitch7 != null) tvPriceSlot3_Pitch7.setText(s3);
            if (tvPriceSlot4_Pitch7 != null) tvPriceSlot4_Pitch7.setText(s4);
            if (tvPriceWeekend_Pitch7 != null) tvPriceWeekend_Pitch7.setText(wk);
        } else {
            if (tvPriceSlot1_Pitch11 != null) tvPriceSlot1_Pitch11.setText(s1);
            if (tvPriceSlot2_Pitch11 != null) tvPriceSlot2_Pitch11.setText(s2);
            if (tvPriceSlot3_Pitch11 != null) tvPriceSlot3_Pitch11.setText(s3);
            if (tvPriceSlot4_Pitch11 != null) tvPriceSlot4_Pitch11.setText(s4);
            if (tvPriceWeekend_Pitch11 != null) tvPriceWeekend_Pitch11.setText(wk);
        }
    }

    private void showEditSubPitchDialog(
            String initialPitchName,
            String initialPitchType,
            String initialSpec,
            String initialBasePrice,
            String initialStatus,
            TextView tvTargetTitle,
            TextView tvTargetSpec,
            TextView tvTargetPrice,
            TextView tvTargetStatus,
            TextView tvTargetTag,
            Button btnTargetChange
    ) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_sub_pitch, null);
        dialog.setContentView(dialogView);

        EditText edtName = dialogView.findViewById(R.id.edtEditPitchName);
        RadioGroup rgType = dialogView.findViewById(R.id.rgEditPitchType);
        RadioButton rb5 = dialogView.findViewById(R.id.rbEditType5);
        RadioButton rb7 = dialogView.findViewById(R.id.rbEditType7);
        RadioButton rb11 = dialogView.findViewById(R.id.rbEditType11);
        EditText edtSpec = dialogView.findViewById(R.id.edtEditPitchSpec);
        EditText edtBasePrice = dialogView.findViewById(R.id.edtEditPitchBasePrice);

        EditText edtSlot1 = dialogView.findViewById(R.id.edtEditPriceSlot1);
        EditText edtSlot2 = dialogView.findViewById(R.id.edtEditPriceSlot2);
        EditText edtSlot3 = dialogView.findViewById(R.id.edtEditPriceSlot3);
        EditText edtSlot4 = dialogView.findViewById(R.id.edtEditPriceSlot4);
        EditText edtWeekend = dialogView.findViewById(R.id.edtEditPriceWeekend);

        RadioGroup rgStatus = dialogView.findViewById(R.id.rgEditPitchStatus);
        RadioButton rbActive = dialogView.findViewById(R.id.rbEditStatusActive);
        RadioButton rbMaintenance = dialogView.findViewById(R.id.rbEditStatusMaintenance);

        // Pre-fill
        edtName.setText(initialPitchName);
        edtSpec.setText(initialSpec);
        String cleanPrice = initialBasePrice.replace("đ/giờ", "").replace(".", "").replace(",", "").trim();
        edtBasePrice.setText(cleanPrice.isEmpty() ? "220000" : cleanPrice);

        final String[] currentType = {initialPitchType};
        if ("Sân 7".equalsIgnoreCase(initialPitchType)) {
            rb7.setChecked(true);
            currentType[0] = "Sân 7";
        } else if ("Sân 11".equalsIgnoreCase(initialPitchType)) {
            rb11.setChecked(true);
            currentType[0] = "Sân 11";
        } else {
            rb5.setChecked(true);
            currentType[0] = "Sân 5";
        }

        Runnable populateSlotPrices = () -> {
            edtSlot1.setText(getPriceFor(1, currentType[0]));
            edtSlot2.setText(getPriceFor(2, currentType[0]));
            edtSlot3.setText(getPriceFor(3, currentType[0]));
            edtSlot4.setText(getPriceFor(4, currentType[0]));
            edtWeekend.setText(getPriceFor(5, currentType[0]));
        };
        populateSlotPrices.run();

        rgType.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbEditType7) {
                currentType[0] = "Sân 7";
            } else if (checkedId == R.id.rbEditType11) {
                currentType[0] = "Sân 11";
            } else {
                currentType[0] = "Sân 5";
            }
            populateSlotPrices.run();
        });

        if ("Bảo trì".equalsIgnoreCase(initialStatus)) {
            rbMaintenance.setChecked(true);
        } else {
            rbActive.setChecked(true);
        }

        dialogView.findViewById(R.id.btnCloseEditPitch).setOnClickListener(v -> dialog.dismiss());
        dialogView.findViewById(R.id.btnCancelEditPitch).setOnClickListener(v -> dialog.dismiss());

        dialogView.findViewById(R.id.btnSaveEditPitch).setOnClickListener(v -> {
            String newName = edtName.getText().toString().trim();
            if (newName.isEmpty()) {
                edtName.setError("Vui lòng nhập tên sân con");
                return;
            }

            String newSpec = edtSpec.getText().toString().trim();
            String rawBasePrice = edtBasePrice.getText().toString().trim();
            if (rawBasePrice.isEmpty()) {
                rawBasePrice = "220000";
            }
            String formattedBasePrice;
            try {
                long priceLong = Long.parseLong(rawBasePrice.replace(".", "").replace(",", ""));
                formattedBasePrice = String.format(Locale.GERMANY, "%,dđ/giờ", priceLong);
            } catch (Exception e) {
                formattedBasePrice = rawBasePrice + "đ/giờ";
            }

            String s1 = edtSlot1.getText().toString().trim();
            String s2 = edtSlot2.getText().toString().trim();
            String s3 = edtSlot3.getText().toString().trim();
            String s4 = edtSlot4.getText().toString().trim();
            String wk = edtWeekend.getText().toString().trim();

            if (s1.isEmpty()) s1 = getPriceFor(1, currentType[0]);
            if (s2.isEmpty()) s2 = getPriceFor(2, currentType[0]);
            if (s3.isEmpty()) s3 = getPriceFor(3, currentType[0]);
            if (s4.isEmpty()) s4 = getPriceFor(4, currentType[0]);
            if (wk.isEmpty()) wk = getPriceFor(5, currentType[0]);

            // Sync sang Tab 3
            updatePriceTableFor(currentType[0], s1, s2, s3, s4, wk);

            boolean isActive = rbActive.isChecked();

            // Update sub-pitch card
            if (tvTargetTitle != null) tvTargetTitle.setText(newName);
            if (tvTargetSpec != null && !newSpec.isEmpty()) tvTargetSpec.setText(newSpec);
            if (tvTargetPrice != null) tvTargetPrice.setText(formattedBasePrice);
            if (tvTargetTag != null) tvTargetTag.setText(currentType[0]);

            if (tvTargetStatus != null) {
                if (isActive) {
                    tvTargetStatus.setText("Hoạt động");
                    tvTargetStatus.setBackgroundResource(R.drawable.bg_owner_status_active);
                    tvTargetStatus.setTextColor(ContextCompat.getColor(this, R.color.owner_status_active_text));
                    if (btnTargetChange != null) {
                        btnTargetChange.setText("Bảo trì");
                        btnTargetChange.setBackgroundResource(R.drawable.bg_owner_btn_manage);
                        btnTargetChange.setTextColor(ContextCompat.getColor(this, R.color.owner_btn_manage_text));
                    }
                } else {
                    tvTargetStatus.setText("Bảo trì");
                    tvTargetStatus.setBackgroundResource(R.drawable.bg_owner_chip_unselected);
                    tvTargetStatus.setTextColor(Color.parseColor("#B45309"));
                    if (btnTargetChange != null) {
                        btnTargetChange.setText("Mở lại sân");
                        btnTargetChange.setBackgroundResource(R.drawable.bg_owner_add_btn);
                        btnTargetChange.setTextColor(Color.WHITE);
                    }
                }
            }

            Toast.makeText(this, "Đã cập nhật " + newName + " và đồng bộ bảng giá thành công!", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setGravity(Gravity.BOTTOM);
        }
        dialog.show();
    }

    // Modal: Thêm sân con mới
    private void showAddSubPitchDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_sub_pitch, null);
        dialog.setContentView(dialogView);

        EditText edtPitchName = dialogView.findViewById(R.id.edtDialogPitchName);
        Button btnSavePitch = dialogView.findViewById(R.id.btnDialogSavePitch);
        Button btnCancelPitch = dialogView.findViewById(R.id.btnDialogCancelPitch);

        btnSavePitch.setOnClickListener(v -> {
            String name = edtPitchName.getText().toString().trim();
            if (name.isEmpty()) {
                edtPitchName.setError("Vui lòng nhập tên sân con");
                return;
            }
            Toast.makeText(this, "Thêm " + name + " vào cụm sân thành công!", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        btnCancelPitch.setOnClickListener(v -> dialog.dismiss());

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setGravity(Gravity.BOTTOM);
        }
        dialog.show();
    }

    // Modal: Chuyển sân sang bảo trì
    private void showMaintenanceDialog(String pitchName, TextView tvStatus, Button btnChange) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_maintenance_pitch, null);
        dialog.setContentView(dialogView);

        TextView tvTitle = dialogView.findViewById(R.id.tvMaintenanceTitle);
        if (tvTitle != null) {
            tvTitle.setText("Chuyển " + pitchName + " sang bảo trì");
        }

        dialogView.findViewById(R.id.btnCloseMaintenance).setOnClickListener(v -> dialog.dismiss());
        dialogView.findViewById(R.id.btnConfirmMaintenance).setOnClickListener(v -> {
            if (tvStatus != null) {
                tvStatus.setText("Bảo trì");
                tvStatus.setBackgroundResource(R.drawable.bg_owner_chip_unselected);
                tvStatus.setTextColor(Color.parseColor("#B45309"));
            }
            if (btnChange != null) {
                btnChange.setText("Mở lại sân");
                btnChange.setBackgroundResource(R.drawable.bg_owner_add_btn);
                btnChange.setTextColor(Color.WHITE);
            }
            Toast.makeText(this, "Đã xác nhận đưa " + pitchName + " sang trạng thái bảo trì!", Toast.LENGTH_SHORT).show();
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
        findViewById(R.id.navDetailFacilities).setOnClickListener(v -> finish());
        findViewById(R.id.navDetailSchedule).setOnClickListener(v -> {
            Intent intent = new Intent(this, OwnerScheduleActivity.class);
            intent.putExtra("COMPLEX_NAME", currentComplexName);
            startActivity(intent);
            finish();
        });
        findViewById(R.id.navDetailStaff).setOnClickListener(v -> {
            Intent intent = new Intent(this, OwnerStaffActivity.class);
            intent.putExtra("COMPLEX_NAME", currentComplexName);
            startActivity(intent);
            finish();
        });
        findViewById(R.id.navDetailFinance).setOnClickListener(v -> {
            Intent intent = new Intent(this, OwnerFinanceActivity.class);
            intent.putExtra("COMPLEX_NAME", currentComplexName);
            startActivity(intent);
            finish();
        });
        findViewById(R.id.navDetailReviews).setOnClickListener(v -> {
            Intent intent = new Intent(this, OwnerReviewActivity.class);
            intent.putExtra("COMPLEX_NAME", currentComplexName);
            startActivity(intent);
            finish();
        });
    }
}
