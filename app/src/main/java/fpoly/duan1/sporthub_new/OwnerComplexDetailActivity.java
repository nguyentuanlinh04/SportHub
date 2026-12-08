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
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import fpoly.duan1.sporthub_new.helper.OwnerBottomNavHelper;
import fpoly.duan1.sporthub_new.helper.FirebaseComplexHelper;
import fpoly.duan1.sporthub_new.helper.OwnerComplexManager;
import fpoly.duan1.sporthub_new.helper.OwnerImageHelper;
import fpoly.duan1.sporthub_new.model.OwnerComplex;
import fpoly.duan1.sporthub_new.model.SubPitch;

public class OwnerComplexDetailActivity extends AppCompatActivity {

    private TextView tabOverview, tabPitchList, tabPriceTable;
    private View layoutOverviewContainer, layoutPitchListContainer, layoutPriceTableContainer;
    private LinearLayout layoutSubPitchCardsContainer;
    private View layoutEmptySubPitches;
    private TextView tvComplexDetailTitle, tvComplexDetailSub, tvComplexDetailAddress, tvComplexDetailHours, tvComplexDetailCoordinates, tvComplexDetailHotline;
    private String currentComplexName = "Cụm Sân Thăng Long";
    private String currentComplexId = null;

    private ImageView imgComplexDetailBanner;
    private TextView tvDetailPhotosTitle;
    private HorizontalScrollView scrollDetailPhotos;
    private LinearLayout layoutDetailPhotosContainer;
    private TextView tvDetailPhotosEmpty;
    private Uri tempCameraUri = null;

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
    private ActivityResultLauncher<Intent> editComplexLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_owner_complex_detail);

        OwnerBottomNavHelper.applyInsetsAndDisableTransitions(this, R.id.mainOwnerComplexDetail);

        if (savedInstanceState != null) {
            String savedTempUri = savedInstanceState.getString("TEMP_CAMERA_URI");
            if (savedTempUri != null) {
                tempCameraUri = Uri.parse(savedTempUri);
            }
            String savedComplexId = savedInstanceState.getString("CURRENT_COMPLEX_ID");
            String savedComplexName = savedInstanceState.getString("CURRENT_COMPLEX_NAME");
            if (savedComplexId != null) currentComplexId = savedComplexId;
            if (savedComplexName != null) currentComplexName = savedComplexName;
        } else {
            String complexName = getIntent().getStringExtra("COMPLEX_NAME");
            if (complexName != null && !complexName.isEmpty()) {
                currentComplexName = complexName;
            }
        }

        initImagePickers();
        initViews();
        setupTabs();
        setupPitchActions();
        setupBottomNav();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (tempCameraUri != null) {
            outState.putString("TEMP_CAMERA_URI", tempCameraUri.toString());
        }
        if (currentComplexId != null) {
            outState.putString("CURRENT_COMPLEX_ID", currentComplexId);
        }
        if (currentComplexName != null) {
            outState.putString("CURRENT_COMPLEX_NAME", currentComplexName);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (currentComplexId != null) {
            OwnerComplex updated = OwnerComplexManager.getInstance().getComplexById(currentComplexId);
            if (updated != null) {
                bindComplexData(updated.getName());
            }
        }
    }

    private void initImagePickers() {
        takePictureLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                success -> {
                    if (success && tempCameraUri != null) {
                        addPhotoUriToCurrentComplex(tempCameraUri, "Đã chụp và tải ảnh cơ sở lên thành công!");
                    }
                }
        );

        pickGalleryLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        addPhotoUriToCurrentComplex(uri, "Đã chọn và tải ảnh cơ sở từ máy thành công!");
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

        editComplexLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        String updatedId = result.getData().getStringExtra("UPDATED_COMPLEX_ID");
                        String updatedName = result.getData().getStringExtra("UPDATED_COMPLEX_NAME");
                        if (updatedId != null) {
                            currentComplexId = updatedId;
                            OwnerComplex updated = OwnerComplexManager.getInstance().getComplexById(updatedId);
                            if (updated != null) {
                                bindComplexData(updated.getName());
                                return;
                            }
                        }
                        if (updatedName != null) {
                            bindComplexData(updatedName);
                        }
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
        layoutSubPitchCardsContainer = findViewById(R.id.layoutSubPitchCardsContainer);
        layoutEmptySubPitches = findViewById(R.id.layoutEmptySubPitches);

        tvComplexDetailTitle = findViewById(R.id.tvComplexDetailTitle);
        tvComplexDetailSub = findViewById(R.id.tvComplexDetailSub);
        tvComplexDetailAddress = findViewById(R.id.tvComplexDetailAddress);
        tvComplexDetailHours = findViewById(R.id.tvComplexDetailHours);
        tvComplexDetailCoordinates = findViewById(R.id.tvComplexDetailCoordinates);
        tvComplexDetailHotline = findViewById(R.id.tvComplexDetailHotline);

        imgComplexDetailBanner = findViewById(R.id.imgComplexDetailBanner);
        tvDetailPhotosTitle = findViewById(R.id.tvDetailPhotosTitle);
        scrollDetailPhotos = findViewById(R.id.scrollDetailPhotos);
        layoutDetailPhotosContainer = findViewById(R.id.layoutDetailPhotosContainer);
        tvDetailPhotosEmpty = findViewById(R.id.tvDetailPhotosEmpty);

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

        // Nút Sửa thông tin cụm sân
        View btnEditCurrentComplex = findViewById(R.id.btnEditCurrentComplex);
        if (btnEditCurrentComplex != null) {
            btnEditCurrentComplex.setOnClickListener(v -> openEditCurrentComplex());
        }

        // Nút Xóa cụm sân này
        View btnDeleteCurrentComplex = findViewById(R.id.btnDeleteCurrentComplex);
        if (btnDeleteCurrentComplex != null) {
            btnDeleteCurrentComplex.setOnClickListener(v -> confirmDeleteCurrentComplex());
        }

        // Thêm hình ảnh cơ sở (+)
        View btnAddDetailPhoto = findViewById(R.id.btnAddDetailPhoto);
        if (btnAddDetailPhoto != null) {
            btnAddDetailPhoto.setOnClickListener(v -> {
                if (currentComplexId == null) {
                    Toast.makeText(this, "Vui lòng chọn một cụm sân cụ thể để thêm hình ảnh.", Toast.LENGTH_SHORT).show();
                    return;
                }
                showChooseImageSourceDialog();
            });
        }

        View badgeRoleDetail = findViewById(R.id.badgeRoleDetail);
        if (badgeRoleDetail != null) {
            badgeRoleDetail.setOnClickListener(v -> {
                Intent intent = new Intent(OwnerComplexDetailActivity.this, OwnerProfileActivity.class);
                OwnerBottomNavHelper.startActivityNoAnim(OwnerComplexDetailActivity.this, intent);
            });
        }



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

    private void openEditCurrentComplex() {
        if (currentComplexName.contains("Tất cả")) {
            Toast.makeText(this, "Vui lòng chọn một cụm sân cụ thể để chỉnh sửa.", Toast.LENGTH_LONG).show();
            return;
        }
        OwnerComplex found = (currentComplexId != null)
                ? OwnerComplexManager.getInstance().getComplexById(currentComplexId)
                : OwnerComplexManager.getInstance().getComplexByName(currentComplexName);
        if (found == null) {
            Toast.makeText(this, "Không tìm thấy thông tin cụm sân.", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(OwnerComplexDetailActivity.this, AddComplexActivity.class);
        intent.putExtra("EDIT_COMPLEX_ID", found.getId());
        intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
        editComplexLauncher.launch(intent);
        overridePendingTransition(0, 0);
    }

    private void confirmDeleteCurrentComplex() {
        if (currentComplexName.contains("Tất cả")) {
            Toast.makeText(this, "Không thể xóa mục 'Tất cả các sân'. Vui lòng chọn một cụm sân cụ thể để xóa.", Toast.LENGTH_LONG).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa cụm sân")
                .setMessage("Bạn có chắc chắn muốn xóa \"" + currentComplexName + "\" không?\n\nToàn bộ thông tin cơ sở và các sân con thuộc cụm này sẽ bị xóa khỏi Firebase.")
                .setPositiveButton("Xóa cụm sân", (dialog, which) -> {
                    String complexKey = currentComplexName.toLowerCase().replaceAll("[^a-zA-Z0-9]", "_");
                    FirebaseComplexHelper.getLiveOwnerComplexes("0888888888", list -> {
                        if (list != null) {
                            for (OwnerComplex c : list) {
                                if (c.getName().equalsIgnoreCase(currentComplexName) || c.getId().equalsIgnoreCase(complexKey)) {
                                    FirebaseComplexHelper.deleteComplex(c.getId(), null);
                                    break;
                                }
                            }
                        }
                    });
                    OwnerComplexManager.getInstance().deleteComplexByName(currentComplexName);
                    Toast.makeText(this, "Đã xóa cụm sân \"" + currentComplexName + "\" thành công khỏi Firebase!", Toast.LENGTH_SHORT).show();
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

    private void bindComplexData(String complexName) {
        String targetName = (complexName == null || complexName.isEmpty()) ? "Cụm Sân Thăng Long" : complexName;

        OwnerComplex found = OwnerComplexManager.getInstance().getComplexByName(name);
        if (found != null) {
            currentComplexId = found.getId();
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
            renderDetailBannerAndPhotos(found);
            renderSubPitches(found.getSubPitches());
            return;
        }

        currentComplexId = null;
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
            renderDetailBannerAndPhotos(null);
            List<SubPitch> allPitches = new ArrayList<>();
            for (OwnerComplex c : OwnerComplexManager.getInstance().getComplexList()) {
                if (c.getSubPitches() != null) {
                    allPitches.addAll(c.getSubPitches());
                }
            }
            renderSubPitches(allPitches);
        } else {
            currentComplexName = name;
            if (tvComplexDetailTitle != null) tvComplexDetailTitle.setText(name);
            if (tvComplexDetailSub != null) tvComplexDetailSub.setText(name + " · 0 sân ▾");
            if (tvComplexDetailAddress != null) tvComplexDetailAddress.setText("Hà Nội, Việt Nam");
            if (tvComplexDetailHours != null) tvComplexDetailHours.setText("Khung giờ mở cửa · 06:00 - 23:00");
            if (tvComplexDetailCoordinates != null) tvComplexDetailCoordinates.setText("21.0285° B, 105.8542° Đ");
            if (tvComplexDetailHotline != null) tvComplexDetailHotline.setText("0908 123 456");
            if (tabPitchList != null) tabPitchList.setText("Sân con (0)");
            renderDetailBannerAndPhotos(null);
            renderSubPitches(new ArrayList<>());
        }
    }

    private void addPhotoUriToCurrentComplex(Uri sourceUri, String toastMsg) {
        OwnerComplex target = (currentComplexId != null)
                ? OwnerComplexManager.getInstance().getComplexById(currentComplexId)
                : OwnerComplexManager.getInstance().getComplexByName(currentComplexName);
        if (target == null) {
            Toast.makeText(this, "Vui lòng chọn một cụm sân cụ thể để thêm hình ảnh.", Toast.LENGTH_SHORT).show();
            return;
        }
        Uri persisted = OwnerImageHelper.persistImageToInternal(this, sourceUri, "detail");
        String uriStr = persisted != null ? persisted.toString() : sourceUri.toString();
        target.getFacilityPhotoUris().add(0, uriStr);
        renderDetailBannerAndPhotos(target);
        if (scrollDetailPhotos != null) {
            scrollDetailPhotos.post(() -> scrollDetailPhotos.fullScroll(View.FOCUS_LEFT));
        }
        Toast.makeText(this, toastMsg, Toast.LENGTH_SHORT).show();
    }

    private void renderDetailBannerAndPhotos(OwnerComplex complex) {
        // 1. Banner image
        if (imgComplexDetailBanner != null) {
            String bannerUri = null;
            if (complex != null) {
                bannerUri = complex.getAvatarUri();
                if ((bannerUri == null || bannerUri.isEmpty())
                        && complex.getFacilityPhotoUris() != null
                        && !complex.getFacilityPhotoUris().isEmpty()) {
                    bannerUri = complex.getFacilityPhotoUris().get(0);
                }
            }
            OwnerImageHelper.loadUriIntoImageView(
                    imgComplexDetailBanner,
                    bannerUri,
                    R.drawable.bg_profile_pitch_banner,
                    ImageView.ScaleType.CENTER_CROP
            );
        }

        // 2. Facility photos strip
        if (layoutDetailPhotosContainer == null) return;
        layoutDetailPhotosContainer.removeAllViews();

        List<String> realUris = new ArrayList<>();
        if (complex != null) {
            if (complex.getFacilityPhotoUris() != null) {
                realUris.addAll(complex.getFacilityPhotoUris());
            }
        } else {
            for (OwnerComplex c : OwnerComplexManager.getInstance().getComplexList()) {
                if (c.getFacilityPhotoUris() != null) {
                    realUris.addAll(c.getFacilityPhotoUris());
                }
            }
        }

        int totalCount = 0;

        for (String uriStr : realUris) {
            View photoCard = getLayoutInflater().inflate(R.layout.item_owner_detail_photo, layoutDetailPhotosContainer, false);
            ImageView imgThumb = photoCard.findViewById(R.id.imgDetailPhotoThumb);
            TextView tvCaption = photoCard.findViewById(R.id.tvDetailPhotoCaption);
            TextView btnRemove = photoCard.findViewById(R.id.btnRemoveDetailPhoto);

            OwnerImageHelper.loadUriIntoImageView(
                    imgThumb,
                    uriStr,
                    R.drawable.bg_profile_pitch_banner,
                    ImageView.ScaleType.CENTER_CROP
            );
            if (tvCaption != null) {
                tvCaption.setText("Ảnh sân");
            }
            if (btnRemove != null) {
                if (complex != null) {
                    btnRemove.setVisibility(View.VISIBLE);
                    btnRemove.setOnClickListener(v -> {
                        complex.getFacilityPhotoUris().remove(uriStr);
                        renderDetailBannerAndPhotos(complex);
                        Toast.makeText(this, "Đã xóa ảnh cơ sở!", Toast.LENGTH_SHORT).show();
                    });
                } else {
                    btnRemove.setVisibility(View.GONE);
                }
            }
            photoCard.setOnClickListener(v -> showPhotoPreviewDialog(uriStr));
            layoutDetailPhotosContainer.addView(photoCard);
            totalCount++;
        }

        boolean showSamplePlaceholders = (complex == null) || !complex.isCustom();
        if (showSamplePlaceholders) {
            for (int i = 0; i < 3; i++) {
                View sampleCard = getLayoutInflater().inflate(R.layout.item_owner_detail_photo, layoutDetailPhotosContainer, false);
                ImageView imgThumb = sampleCard.findViewById(R.id.imgDetailPhotoThumb);
                TextView tvCaption = sampleCard.findViewById(R.id.tvDetailPhotoCaption);
                View btnRemove = sampleCard.findViewById(R.id.btnRemoveDetailPhoto);
                if (imgThumb != null) {
                    imgThumb.setImageResource(R.drawable.bg_profile_pitch_banner);
                }
                if (tvCaption != null) {
                    tvCaption.setText("Ảnh mẫu");
                }
                if (btnRemove != null) {
                    btnRemove.setVisibility(View.GONE);
                }
                sampleCard.setOnClickListener(v -> showPhotoPreviewDialog(null));
                layoutDetailPhotosContainer.addView(sampleCard);
                totalCount++;
            }
        }

        if (tvDetailPhotosTitle != null) {
            tvDetailPhotosTitle.setText("Hình ảnh (" + totalCount + ")");
        }
        if (scrollDetailPhotos != null) {
            scrollDetailPhotos.setVisibility(totalCount > 0 ? View.VISIBLE : View.GONE);
        }
        if (tvDetailPhotosEmpty != null) {
            tvDetailPhotosEmpty.setVisibility(totalCount == 0 ? View.VISIBLE : View.GONE);
        }
    }

    private void showPhotoPreviewDialog(String uriStr) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#CC000000"));
        root.setPadding(32, 32, 32, 32);
        root.setGravity(Gravity.CENTER);

        ImageView preview = new ImageView(this);
        LinearLayout.LayoutParams imgParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                (int) (getResources().getDisplayMetrics().heightPixels * 0.55f)
        );
        preview.setLayoutParams(imgParams);
        preview.setAdjustViewBounds(true);
        OwnerImageHelper.loadUriIntoImageView(
                preview,
                uriStr,
                R.drawable.bg_profile_pitch_banner,
                ImageView.ScaleType.FIT_CENTER
        );
        if (uriStr != null && !uriStr.isEmpty()) {
            preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        }

        TextView btnClose = new TextView(this);
        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        btnParams.topMargin = 24;
        btnClose.setLayoutParams(btnParams);
        btnClose.setText("Đóng");
        btnClose.setTextColor(Color.WHITE);
        btnClose.setTextSize(14f);
        btnClose.setTypeface(null, Typeface.BOLD);
        btnClose.setPadding(48, 20, 48, 20);
        btnClose.setBackgroundResource(R.drawable.bg_owner_add_btn);
        btnClose.setOnClickListener(v -> dialog.dismiss());

        root.addView(preview);
        root.addView(btnClose);
        root.setOnClickListener(v -> dialog.dismiss());

        dialog.setContentView(root);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        dialog.show();
    }

    private void renderSubPitches(List<SubPitch> pitches) {
        if (layoutSubPitchCardsContainer == null) return;
        layoutSubPitchCardsContainer.removeAllViews();

        if (pitches == null || pitches.isEmpty()) {
            if (layoutEmptySubPitches != null) layoutEmptySubPitches.setVisibility(View.VISIBLE);
            layoutSubPitchCardsContainer.setVisibility(View.GONE);
            return;
        }

        if (layoutEmptySubPitches != null) layoutEmptySubPitches.setVisibility(View.GONE);
        layoutSubPitchCardsContainer.setVisibility(View.VISIBLE);

        for (SubPitch pitch : pitches) {
            View cardRoot = getLayoutInflater().inflate(R.layout.item_owner_sub_pitch, layoutSubPitchCardsContainer, false);
            TextView tvTag = cardRoot.findViewById(R.id.tvSubPitchTag);
            TextView tvStatus = cardRoot.findViewById(R.id.tvSubPitchStatus);
            TextView tvTitle = cardRoot.findViewById(R.id.tvSubPitchTitle);
            TextView tvSpec = cardRoot.findViewById(R.id.tvSubPitchSpec);
            TextView tvReason = cardRoot.findViewById(R.id.tvSubPitchReason);
            TextView tvPrice = cardRoot.findViewById(R.id.tvSubPitchPrice);
            Button btnEdit = cardRoot.findViewById(R.id.btnEditSubPitch);
            Button btnToggle = cardRoot.findViewById(R.id.btnToggleSubPitchMaintenance);

            tvTag.setText(pitch.getType());
            tvTitle.setText(pitch.getName());
            tvSpec.setText(pitch.getSpec());
            tvPrice.setText(pitch.getPricePerHour());

            applySubPitchCardState(cardRoot, tvStatus, tvReason, btnToggle, pitch);

            View.OnClickListener editClickListener = v -> showEditSubPitchDialog(
                    pitch,
                    cardRoot,
                    tvTitle,
                    tvSpec,
                    tvPrice,
                    tvStatus,
                    tvTag,
                    tvReason,
                    btnToggle
            );
            cardRoot.setOnClickListener(editClickListener);
            btnEdit.setOnClickListener(editClickListener);

            btnToggle.setOnClickListener(v -> toggleMaintenance(pitch, cardRoot, tvStatus, tvReason, btnToggle));

            layoutSubPitchCardsContainer.addView(cardRoot);
        }
    }

    private void applySubPitchCardState(View cardRoot, TextView tvStatus, TextView tvReason, Button btnChange, SubPitch pitch) {
        if (cardRoot != null) {
            int padL = cardRoot.getPaddingLeft();
            int padT = cardRoot.getPaddingTop();
            int padR = cardRoot.getPaddingRight();
            int padB = cardRoot.getPaddingBottom();
            cardRoot.setBackgroundResource(pitch.isMaintenance() ? R.drawable.bg_card_pitch_maintenance : R.drawable.bg_owner_white_card);
            cardRoot.setPadding(padL, padT, padR, padB);
        }

        if (pitch.isMaintenance()) {
            if (tvStatus != null) {
                tvStatus.setText("Bảo trì");
                tvStatus.setBackground(null);
                tvStatus.setTextColor(Color.parseColor("#B45309"));
            }
            if (tvReason != null) {
                String reason = pitch.getMaintenanceReason();
                if (reason == null || reason.trim().isEmpty()) {
                    reason = "Đang bảo dưỡng định kỳ";
                }
                tvReason.setText("Lý do: " + reason);
                tvReason.setVisibility(View.VISIBLE);
            }
            if (btnChange != null) {
                btnChange.setText("Mở lại sân");
                btnChange.setBackgroundResource(R.drawable.bg_owner_add_btn);
                btnChange.setTextColor(Color.WHITE);
            }
        } else {
            if (tvStatus != null) {
                tvStatus.setText("Hoạt động");
                tvStatus.setBackgroundResource(R.drawable.bg_owner_status_active);
                tvStatus.setTextColor(ContextCompat.getColor(this, R.color.owner_status_active_text));
            }
            if (tvReason != null) {
                tvReason.setVisibility(View.GONE);
            }
            if (btnChange != null) {
                btnChange.setText("Bảo trì");
                btnChange.setBackgroundResource(R.drawable.bg_owner_btn_manage);
                btnChange.setTextColor(ContextCompat.getColor(this, R.color.owner_btn_manage_text));
            }
        }
        currentComplexName = targetName;
        if (tvComplexDetailTitle != null) tvComplexDetailTitle.setText(targetName);

        FirebaseComplexHelper.getLiveOwnerComplexes("0888888888", list -> {
            if (isFinishing() || isDestroyed()) return;
            OwnerComplex foundComplex = null;
            for (OwnerComplex c : list != null ? list : new ArrayList<OwnerComplex>()) {
                if (c.getName().equalsIgnoreCase(targetName) || c.getId().equalsIgnoreCase(targetName)) {
                    foundComplex = c;
                    break;
                }
            }

            if (foundComplex != null) {
                currentComplexId = foundComplex.getId();
                currentComplexName = foundComplex.getName();
                if (tvComplexDetailTitle != null) tvComplexDetailTitle.setText(foundComplex.getName());
                if (tvComplexDetailAddress != null) tvComplexDetailAddress.setText(foundComplex.getAddress());
                if (tvComplexDetailHours != null) tvComplexDetailHours.setText("Khung giờ mở cửa · " + foundComplex.getHours());
                if (tvComplexDetailCoordinates != null) {
                    tvComplexDetailCoordinates.setText(foundComplex.getCoordinates() != null && !foundComplex.getCoordinates().isEmpty()
                            ? foundComplex.getCoordinates()
                            : "21.0285° B, 105.8542° Đ");
                }
                if (tvComplexDetailHotline != null) tvComplexDetailHotline.setText(foundComplex.getHotline());
            } else {
                currentComplexId = targetName.toLowerCase().replaceAll("[^a-zA-Z0-9]", "_");
            }

            loadLiveOwnerSubPitches(currentComplexId);
        });
    }

    private void loadLiveOwnerSubPitches(String complexId) {
        LinearLayout containerList = findViewById(R.id.containerSubPitchesOwnerList);
        FirebaseComplexHelper.getLiveSubPitches(complexId, subPitches -> {
            if (isFinishing() || isDestroyed()) return;
            if (containerList != null) {
                containerList.removeAllViews();

                int count = subPitches != null ? subPitches.size() : 0;
                if (tabPitchList != null) tabPitchList.setText("Sân con (" + count + ")");
                if (tvComplexDetailSub != null) tvComplexDetailSub.setText(currentComplexName + " · " + count + " sân ▾");

                if (subPitches != null && !subPitches.isEmpty()) {
                    for (SubPitch sp : subPitches) {
                        View card = getLayoutInflater().inflate(R.layout.item_owner_sub_pitch_card, containerList, false);
                        TextView tvTag = card.findViewById(R.id.tvOwnerPitchTag);
                        TextView tvStatus = card.findViewById(R.id.tvOwnerPitchStatus);
                        TextView tvTitle = card.findViewById(R.id.tvOwnerPitchTitle);
                        TextView tvSpec = card.findViewById(R.id.tvOwnerPitchSpec);
                        TextView tvPrice = card.findViewById(R.id.tvOwnerPitchPrice);
                        Button btnEdit = card.findViewById(R.id.btnOwnerEditPitch);
                        Button btnChange = card.findViewById(R.id.btnOwnerChangeStatusPitch);

                        if (tvTag != null) tvTag.setText(sp.getType() != null ? sp.getType() : "Sân 5");
                        if (tvTitle != null) tvTitle.setText(sp.getName());
                        if (tvSpec != null) tvSpec.setText(sp.getSpecs() != null && !sp.getSpecs().isEmpty() ? sp.getSpecs() : "20 × 40 m · Cỏ tiêu chuẩn FIFA");
                        if (tvPrice != null) tvPrice.setText(String.format(Locale.GERMANY, "%,dđ/giờ", sp.getPricePerHour()));

                        boolean isActive = "ACTIVE".equalsIgnoreCase(sp.getStatus());
                        if (tvStatus != null) {
                            tvStatus.setText(isActive ? "Hoạt động" : "Bảo trì");
                            tvStatus.setBackgroundResource(isActive ? R.drawable.bg_owner_status_active : R.drawable.bg_owner_chip_unselected);
                        }

                        if (btnEdit != null) {
                            btnEdit.setOnClickListener(v -> Toast.makeText(this, "Chỉnh sửa: " + sp.getName(), Toast.LENGTH_SHORT).show());
                        }

                        if (btnChange != null) {
                            btnChange.setText(isActive ? "Bảo trì" : "Mở lại");
                            btnChange.setOnClickListener(v -> {
                                sp.setStatus(isActive ? "MAINTENANCE" : "ACTIVE");
                                FirebaseComplexHelper.saveSubPitch(complexId, sp, null);
                            });
                        }

                        containerList.addView(card);
                    }
                } else {
                    TextView tvEmpty = new TextView(this);
                    tvEmpty.setText("Cụm sân này hiện có 0 sân con. Bấm '+ Thêm sân' để thiết lập sân thành phần.");
                    tvEmpty.setTextColor(getResources().getColor(R.color.text_sub));
                    tvEmpty.setPadding(0, 32, 0, 32);
                    tvEmpty.setGravity(Gravity.CENTER);
                    containerList.addView(tvEmpty);
                }
            }
        });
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

                String complexKey = currentComplexName.toLowerCase().replaceAll("[^a-zA-Z0-9]", "_");
                FirebaseComplexHelper.getLiveOwnerComplexes("0888888888", list -> {
                    if (list != null) {
                        for (OwnerComplex c : list) {
                            if (c.getName().equalsIgnoreCase(currentComplexName) || c.getId().equalsIgnoreCase(complexKey)) {
                                c.setHours(newHours + " · Hằng ngày");
                                FirebaseComplexHelper.saveOrUpdateComplex(c, null);
                                break;
                            }
                        }
                    }
                });

                Toast.makeText(this, "Đã cập nhật khung giờ và đồng bộ lên Firebase: " + newHours, Toast.LENGTH_SHORT).show();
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

        // Nút "✏️ Chỉnh sửa bảng giá" ở Tab 3
        if (btnQuickEditPriceTable != null) {
            btnQuickEditPriceTable.setOnClickListener(v -> showEditSubPitchDialog(
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null
            ));
        }
    }

    private void toggleMaintenance(SubPitch pitch, View cardRoot, TextView tvStatus, TextView tvReason, Button btnChange) {
        if (pitch == null || tvStatus == null || btnChange == null) return;
        if (!pitch.isMaintenance()) {
            showMaintenanceDialog(pitch, cardRoot, tvStatus, tvReason, btnChange);
        } else {
            pitch.setMaintenance(false);
            pitch.setMaintenanceReason("");
            applySubPitchCardState(cardRoot, tvStatus, tvReason, btnChange, pitch);
            Toast.makeText(this, "Đã mở lại hoạt động cho " + pitch.getName() + " thành công!", Toast.LENGTH_SHORT).show();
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
            SubPitch pitch,
            View cardRoot,
            TextView tvTargetTitle,
            TextView tvTargetSpec,
            TextView tvTargetPrice,
            TextView tvTargetStatus,
            TextView tvTargetTag,
            TextView tvTargetReason,
            Button btnTargetChange
    ) {
        String initialPitchName = pitch != null ? pitch.getName() : "Bảng giá chung";
        String initialPitchType = pitch != null ? pitch.getType() : "Sân 5";
        String initialSpec = pitch != null ? pitch.getSpec() : "Áp dụng cho toàn bộ các khung giờ";
        String initialBasePrice = pitch != null ? pitch.getPricePerHour() : "220.000đ/giờ";
        String initialStatus = (pitch != null && pitch.isMaintenance()) ? "Bảo trì" : "Hoạt động";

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

        Button btnDeletePitch = dialogView.findViewById(R.id.btnDeleteEditPitch);
        if (btnDeletePitch != null) {
            if (pitch == null) {
                btnDeletePitch.setVisibility(View.GONE);
            } else {
                btnDeletePitch.setVisibility(View.VISIBLE);
                btnDeletePitch.setOnClickListener(v -> {
                    new AlertDialog.Builder(this)
                            .setTitle("Xác nhận xóa sân con")
                            .setMessage("Bạn có chắc chắn muốn xóa \"" + pitch.getName() + "\" khỏi cụm sân không?")
                            .setPositiveButton("Xóa sân", (d, which) -> {
                                for (OwnerComplex c : OwnerComplexManager.getInstance().getComplexList()) {
                                    c.removeSubPitch(pitch);
                                }
                                Toast.makeText(this, "Đã xóa " + pitch.getName() + " thành công!", Toast.LENGTH_SHORT).show();
                                dialog.dismiss();
                                bindComplexData(currentComplexName);
                            })
                            .setNegativeButton("Hủy", null)
                            .show();
                });
            }
        }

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

            if (pitch != null) {
                pitch.setName(newName);
                if (!newSpec.isEmpty()) pitch.setSpec(newSpec);
                pitch.setPricePerHour(formattedBasePrice);
                pitch.setType(currentType[0]);
                pitch.setMaintenance(!isActive);
                if (isActive) {
                    pitch.setMaintenanceReason("");
                } else if (pitch.getMaintenanceReason() == null || pitch.getMaintenanceReason().isEmpty()) {
                    pitch.setMaintenanceReason("Đang bảo dưỡng định kỳ");
                }
            }

            // Update sub-pitch card
            if (tvTargetTitle != null) tvTargetTitle.setText(newName);
            if (tvTargetSpec != null && !newSpec.isEmpty()) tvTargetSpec.setText(newSpec);
            if (tvTargetPrice != null) tvTargetPrice.setText(formattedBasePrice);
            if (tvTargetTag != null) tvTargetTag.setText(currentType[0]);

            if (pitch != null) {
                applySubPitchCardState(cardRoot, tvTargetStatus, tvTargetReason, btnTargetChange, pitch);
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
        OwnerComplex currentComplex = (currentComplexId != null)
                ? OwnerComplexManager.getInstance().getComplexById(currentComplexId)
                : OwnerComplexManager.getInstance().getComplexByName(currentComplexName);
        if (currentComplex == null) {
            Toast.makeText(this, "Vui lòng chọn một cụm sân cụ thể để thêm sân con.", Toast.LENGTH_SHORT).show();
            return;
        }

        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_sub_pitch, null);
        dialog.setContentView(dialogView);

        TextView tvSubtitle = dialogView.findViewById(R.id.tvAddSubPitchSubtitle);
        if (tvSubtitle != null) {
            tvSubtitle.setText(currentComplex.getName() + " · Thêm sân con mới");
        }

        EditText edtPitchName = dialogView.findViewById(R.id.edtDialogPitchName);
        EditText edtLength = dialogView.findViewById(R.id.edtDialogPitchLength);
        EditText edtWidth = dialogView.findViewById(R.id.edtDialogPitchWidth);
        EditText edtSurface = dialogView.findViewById(R.id.edtDialogPitchSurface);
        EditText edtPrice = dialogView.findViewById(R.id.edtDialogPitchPrice);
        MaterialSwitch switchMerged = dialogView.findViewById(R.id.switchDialogPitchMerged);
        EditText edtPitchLength = dialogView.findViewById(R.id.edtPitchLength);
        EditText edtPitchWidth = dialogView.findViewById(R.id.edtPitchWidth);
        EditText edtPitchSurface = dialogView.findViewById(R.id.edtPitchSurface);
        EditText edtDialogPitchPrice = dialogView.findViewById(R.id.edtDialogPitchPrice);

        TextView chip5 = dialogView.findViewById(R.id.chipPitch5);
        TextView chip7 = dialogView.findViewById(R.id.chipPitch7);
        TextView chip11 = dialogView.findViewById(R.id.chipPitch11);

        final String[] selectedType = {"Sân 5"};

        View.OnClickListener chipListener = v -> {
            chip5.setBackgroundResource(R.drawable.bg_owner_chip_unselected);
            chip5.setTextColor(ContextCompat.getColor(this, R.color.owner_chip_unselected_text));
            chip5.setTypeface(null, Typeface.NORMAL);

            chip7.setBackgroundResource(R.drawable.bg_owner_chip_unselected);
            chip7.setTextColor(ContextCompat.getColor(this, R.color.owner_chip_unselected_text));
            chip7.setTypeface(null, Typeface.NORMAL);

            chip11.setBackgroundResource(R.drawable.bg_owner_chip_unselected);
            chip11.setTextColor(ContextCompat.getColor(this, R.color.owner_chip_unselected_text));
            chip11.setTypeface(null, Typeface.NORMAL);

            TextView clicked = (TextView) v;
            clicked.setBackgroundResource(R.drawable.bg_owner_chip_selected);
            clicked.setTextColor(Color.WHITE);
            clicked.setTypeface(null, Typeface.BOLD);

            selectedType[0] = clicked.getText().toString();

            if ("Sân 7".equalsIgnoreCase(selectedType[0])) {
                if (edtDialogPitchPrice != null) edtDialogPitchPrice.setText("320000");
                if (edtPitchLength != null) edtPitchLength.setText("60");
                if (edtPitchWidth != null) edtPitchWidth.setText("30");
            } else if ("Sân 11".equalsIgnoreCase(selectedType[0])) {
                if (edtDialogPitchPrice != null) edtDialogPitchPrice.setText("700000");
                if (edtPitchLength != null) edtPitchLength.setText("100");
                if (edtPitchWidth != null) edtPitchWidth.setText("68");
            } else {
                if (edtDialogPitchPrice != null) edtDialogPitchPrice.setText("250000");
                if (edtPitchLength != null) edtPitchLength.setText("40");
                if (edtPitchWidth != null) edtPitchWidth.setText("20");
            }
        };

        // Mặc định ban đầu chọn Sân 5
        if (edtDialogPitchPrice != null) edtDialogPitchPrice.setText("250000");
        if (edtPitchLength != null) edtPitchLength.setText("40");
        if (edtPitchWidth != null) edtPitchWidth.setText("20");

        if (chip5 != null) chip5.setOnClickListener(chipListener);
        if (chip7 != null) chip7.setOnClickListener(chipListener);
        if (chip11 != null) chip11.setOnClickListener(chipListener);

        Button btnSavePitch = dialogView.findViewById(R.id.btnDialogSavePitch);
        Button btnCancelPitch = dialogView.findViewById(R.id.btnDialogCancelPitch);
        View btnCancelIcon = dialogView.findViewById(R.id.btnDialogCancelPitchIcon);

        final String[] selectedType = {"Sân 5"};
        int unselectedColor = ContextCompat.getColor(this, R.color.owner_chip_unselected_text);

        Runnable updateTypeChips = () -> {
            if (chip5 != null) {
                boolean s5 = "Sân 5".equals(selectedType[0]);
                chip5.setBackgroundResource(s5 ? R.drawable.bg_owner_chip_selected : R.drawable.bg_owner_chip_unselected);
                chip5.setTextColor(s5 ? Color.WHITE : unselectedColor);
                chip5.setTypeface(null, s5 ? Typeface.BOLD : Typeface.NORMAL);
            }
            if (chip7 != null) {
                boolean s7 = "Sân 7".equals(selectedType[0]);
                chip7.setBackgroundResource(s7 ? R.drawable.bg_owner_chip_selected : R.drawable.bg_owner_chip_unselected);
                chip7.setTextColor(s7 ? Color.WHITE : unselectedColor);
                chip7.setTypeface(null, s7 ? Typeface.BOLD : Typeface.NORMAL);
            }
            if (chip11 != null) {
                boolean s11 = "Sân 11".equals(selectedType[0]);
                chip11.setBackgroundResource(s11 ? R.drawable.bg_owner_chip_selected : R.drawable.bg_owner_chip_unselected);
                chip11.setTextColor(s11 ? Color.WHITE : unselectedColor);
                chip11.setTypeface(null, s11 ? Typeface.BOLD : Typeface.NORMAL);
            }
        };

        if (chip5 != null) chip5.setOnClickListener(v -> {
            selectedType[0] = "Sân 5";
            if (edtLength != null) edtLength.setText("40");
            if (edtWidth != null) edtWidth.setText("20");
            if (edtPrice != null) edtPrice.setText("250000");
            updateTypeChips.run();
        });
        if (chip7 != null) chip7.setOnClickListener(v -> {
            selectedType[0] = "Sân 7";
            if (edtLength != null) edtLength.setText("50");
            if (edtWidth != null) edtWidth.setText("30");
            if (edtPrice != null) edtPrice.setText("380000");
            updateTypeChips.run();
        });
        if (chip11 != null) chip11.setOnClickListener(v -> {
            selectedType[0] = "Sân 11";
            if (edtLength != null) edtLength.setText("105");
            if (edtWidth != null) edtWidth.setText("68");
            if (edtPrice != null) edtPrice.setText("1200000");
            updateTypeChips.run();
        });

        btnSavePitch.setOnClickListener(v -> {
            String name = edtPitchName.getText().toString().trim();
            if (name.isEmpty()) {
                edtPitchName.setError("Vui lòng nhập tên sân con");
                return;
            }

            String lengthStr = edtPitchLength != null ? edtPitchLength.getText().toString().trim() : "40";
            String widthStr = edtPitchWidth != null ? edtPitchWidth.getText().toString().trim() : "20";
            String surfaceStr = edtPitchSurface != null ? edtPitchSurface.getText().toString().trim() : "Cỏ nhân tạo";
            String priceStr = edtDialogPitchPrice != null ? edtDialogPitchPrice.getText().toString().trim() : "250000";

            long price = 250000;
            try {
                price = Long.parseLong(priceStr.replace(".", "").replace(",", ""));
            } catch (Exception ignored) {}

            String specs = widthStr + " × " + lengthStr + " m · " + surfaceStr;

            SubPitch subPitch = new SubPitch(
                    "sp_" + System.currentTimeMillis(),
                    currentComplexId,
                    name,
                    selectedType[0],
                    specs,
                    price,
                    "ACTIVE"
            );

            FirebaseComplexHelper.saveSubPitch(currentComplexId, subPitch, new FirebaseComplexHelper.OnActionListener() {
                @Override
                public void onSuccess(String message) {
                    Toast.makeText(OwnerComplexDetailActivity.this, "Đã thêm sân con \"" + name + "\" thành công lên Firebase!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(OwnerComplexDetailActivity.this, "Lỗi: " + error, Toast.LENGTH_SHORT).show();
                }
            });
        });

        btnCancelPitch.setOnClickListener(v -> dialog.dismiss());
        if (btnCancelIcon != null) btnCancelIcon.setOnClickListener(v -> dialog.dismiss());

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setGravity(Gravity.BOTTOM);
        }
        dialog.show();
    }

    // Modal: Chuyển sân sang bảo trì
    private void showMaintenanceDialog(SubPitch pitch, View cardRoot, TextView tvStatus, TextView tvReason, Button btnChange) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_maintenance_pitch, null);
        dialog.setContentView(dialogView);

        TextView tvTitle = dialogView.findViewById(R.id.tvMaintenanceTitle);
        if (tvTitle != null) {
            tvTitle.setText("Chuyển " + pitch.getName() + " sang bảo trì");
        }
        EditText edtReason = dialogView.findViewById(R.id.edtMaintenanceReason);

        dialogView.findViewById(R.id.btnCloseMaintenance).setOnClickListener(v -> dialog.dismiss());
        dialogView.findViewById(R.id.btnConfirmMaintenance).setOnClickListener(v -> {
            String reason = edtReason != null ? edtReason.getText().toString().trim() : "";
            if (reason.isEmpty()) {
                reason = "Bảo dưỡng hạt cao su, kiểm tra đèn pha và lưới.";
            }
            pitch.setMaintenance(true);
            pitch.setMaintenanceReason(reason);
            applySubPitchCardState(cardRoot, tvStatus, tvReason, btnChange, pitch);
            Toast.makeText(this, "Đã xác nhận đưa " + pitch.getName() + " sang trạng thái bảo trì!", Toast.LENGTH_SHORT).show();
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
        OwnerBottomNavHelper.setup(this, OwnerBottomNavHelper.TAB_FACILITIES, () -> currentComplexName);
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(0, 0);
    }
}
