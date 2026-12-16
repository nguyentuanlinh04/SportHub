package fpoly.duan1.sporthub_new;

import android.content.Intent;
import android.net.Uri;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import fpoly.duan1.sporthub_new.helper.FirebaseComplexHelper;
import fpoly.duan1.sporthub_new.model.PitchComplex;
import fpoly.duan1.sporthub_new.model.SubPitch;
import fpoly.duan1.sporthub_new.utils.FavoriteManager;

public class PitchDetailActivity extends AppCompatActivity {

    private ImageButton btnBack, btnFavorite;
    private TextView tvPhotoCount, tvDetailPitchName, tvDetailRating;
    private TextView tvDetailAddress, tvDetailDistance, btnDirections;
    private TextView tvDetailBottomPrice, btnSelectBookingTime;

    private boolean isFavorite = false;
    private String pitchName = "Cụm sân Thắng Long";
    private String pitchAddressText = "12 Trần Thái Tông, Cầu Giấy, Hà Nội";
    private String complexId = "thang_long";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pitch_detail);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainPitchDetail), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        extractIntentData();
        loadLiveCustomerSubPitches();
        loadLiveComplexImages();
        setupListeners();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        btnFavorite = findViewById(R.id.btnFavorite);
        tvPhotoCount = findViewById(R.id.tvPhotoCount);

        tvDetailPitchName = findViewById(R.id.tvDetailPitchName);
        tvDetailRating = findViewById(R.id.tvDetailRating);

        tvDetailAddress = findViewById(R.id.tvDetailAddress);
        tvDetailDistance = findViewById(R.id.tvDetailDistance);
        btnDirections = findViewById(R.id.btnDirections);

        tvDetailBottomPrice = findViewById(R.id.tvDetailBottomPrice);
        btnSelectBookingTime = findViewById(R.id.btnSelectBookingTime);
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
                tvDetailPitchName.setText(pitchName);
            }

            double rating = intent.getDoubleExtra("pitch_rating", 4.8);
            int reviews = intent.getIntExtra("pitch_review_count", 126);
            tvDetailRating.setText(String.format("%s (%d đánh giá)", rating, reviews));

            String addr = intent.getStringExtra("pitch_address");
            if (addr != null && !addr.isEmpty()) {
                if (addr.contains("·")) {
                    String[] parts = addr.split("·");
                    tvDetailDistance.setText("Cách bạn " + parts[0].trim());
                    pitchAddressText = parts[1].trim() + ", Hà Nội";
                    tvDetailAddress.setText(pitchAddressText);
                } else {
                    tvDetailAddress.setText(addr);
                }
            }

            String price = intent.getStringExtra("pitch_price");
            if (price != null && !price.isEmpty()) {
                tvDetailBottomPrice.setText(price);
            }
        }

        isFavorite = FavoriteManager.getInstance().isFavorite(this, pitchName);
        btnFavorite.setImageResource(isFavorite ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnFavorite.setOnClickListener(v -> {
            List<String> tags = new ArrayList<>();
            tags.add("Sân 5");
            tags.add("Sân 7");
            PitchComplex dummy = new PitchComplex("p_detail", pitchName, pitchAddressText, 4.8, 126, tags, tvDetailBottomPrice.getText().toString(), "Còn trống", true);

            isFavorite = FavoriteManager.getInstance().toggleFavorite(this, dummy);
            btnFavorite.setImageResource(isFavorite ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
            Toast.makeText(this, isFavorite ? "Đã thêm vào danh sách yêu thích!" : "Đã xóa khỏi danh sách yêu thích", Toast.LENGTH_SHORT).show();
        });

        btnDirections.setOnClickListener(v -> {
            try {
                Uri gmmIntentUri = Uri.parse("geo:0,0?q=" + Uri.encode(pitchAddressText));
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                mapIntent.setPackage("com.google.android.apps.maps");
                startActivity(mapIntent);
            } catch (Exception e) {
                Toast.makeText(this, "Chỉ đường tới: " + pitchAddressText, Toast.LENGTH_SHORT).show();
            }
        });

        btnSelectBookingTime.setOnClickListener(v -> {
            Intent intent = new Intent(PitchDetailActivity.this, BookingTimeActivity.class);
            intent.putExtra("pitch_id", complexId);
            intent.putExtra("pitch_name", pitchName);
            startActivity(intent);
        });
    }

    private void loadLiveCustomerSubPitches() {
        android.widget.LinearLayout containerSubPitchesCustomer = findViewById(R.id.containerSubPitchesCustomer);
        fpoly.duan1.sporthub_new.helper.FirebaseComplexHelper.getLiveSubPitches(complexId, subPitches -> {
            if (isFinishing() || isDestroyed()) return;
            if (containerSubPitchesCustomer != null) {
                containerSubPitchesCustomer.removeAllViews();
                if (subPitches != null && !subPitches.isEmpty()) {
                    for (fpoly.duan1.sporthub_new.model.SubPitch sp : subPitches) {
                        View card = getLayoutInflater().inflate(R.layout.item_customer_sub_pitch_card, containerSubPitchesCustomer, false);
                        TextView tvTitle = card.findViewById(R.id.tvCustomerPitchTitle);
                        TextView tvSpec = card.findViewById(R.id.tvCustomerPitchSpec);
                        TextView tvPrice = card.findViewById(R.id.tvCustomerPitchPrice);

                        if (tvTitle != null) tvTitle.setText(sp.getName());
                        if (tvSpec != null) tvSpec.setText(sp.getSpecs() != null && !sp.getSpecs().isEmpty() ? sp.getSpecs() : (sp.getType() + " · Cỏ tiêu chuẩn FIFA"));
                        if (tvPrice != null) tvPrice.setText(String.format(Locale.GERMANY, "%,dđ/giờ", sp.getPricePerHour()));

                        containerSubPitchesCustomer.addView(card);
                    }
                } else {
                    TextView tvEmpty = new TextView(this);
                    tvEmpty.setText("Chưa có sân con nào trong cụm này.");
                    tvEmpty.setTextColor(getResources().getColor(R.color.text_sub));
                    tvEmpty.setPadding(0, 16, 0, 16);
                    containerSubPitchesCustomer.addView(tvEmpty);
                }
            }
        });
    }

    private void loadLiveComplexImages() {
        android.widget.ImageView imgHeroBannerPitch = findViewById(R.id.imgHeroBannerPitch);
        android.widget.LinearLayout layoutFacilityPhotosSection = findViewById(R.id.layoutFacilityPhotosCustomerSection);
        android.widget.LinearLayout containerFacilityPhotos = findViewById(R.id.containerFacilityPhotosCustomer);

        FirebaseComplexHelper.getLiveOwnerComplexes("all", complexes -> {
            if (isFinishing() || isDestroyed()) return;
            fpoly.duan1.sporthub_new.model.OwnerComplex matched = null;
            if (complexes != null) {
                for (fpoly.duan1.sporthub_new.model.OwnerComplex c : complexes) {
                    if ((complexId != null && c.getId() != null && c.getId().equalsIgnoreCase(complexId)) ||
                        (pitchName != null && c.getName() != null && c.getName().equalsIgnoreCase(pitchName)) ||
                        (pitchName != null && c.getName() != null && c.getName().toLowerCase().contains(pitchName.toLowerCase()))) {
                        matched = c;
                        break;
                    }
                }
            }

            if (matched != null) {
                // 1. Nạp ảnh đại diện lên Banner trên cùng
                if (matched.getAvatarUri() != null && !matched.getAvatarUri().isEmpty() && imgHeroBannerPitch != null) {
                    fpoly.duan1.sporthub_new.helper.OwnerImageHelper.loadUriIntoImageView(
                            imgHeroBannerPitch,
                            matched.getAvatarUri(),
                            R.drawable.bg_pitch_field_hero,
                            android.widget.ImageView.ScaleType.CENTER_CROP
                    );
                }

                // 2. Nạp danh sách ảnh cơ sở chi tiết
                List<String> photos = matched.getFacilityPhotoUris();
                if (photos != null && !photos.isEmpty() && layoutFacilityPhotosSection != null && containerFacilityPhotos != null) {
                    layoutFacilityPhotosSection.setVisibility(View.VISIBLE);
                    containerFacilityPhotos.removeAllViews();
                    if (tvPhotoCount != null) {
                        tvPhotoCount.setText("1 / " + photos.size() + " ảnh");
                    }

                    for (String photoUriStr : photos) {
                        View card = getLayoutInflater().inflate(R.layout.item_facility_photo_thumbnail, containerFacilityPhotos, false);
                        android.widget.ImageView imgThumb = card.findViewById(R.id.imgFacilityThumb);
                        View btnRemove = card.findViewById(R.id.btnRemoveFacilityThumb);
                        if (btnRemove != null) btnRemove.setVisibility(View.GONE);

                        if (imgThumb != null) {
                            fpoly.duan1.sporthub_new.helper.OwnerImageHelper.loadUriIntoImageView(
                                    imgThumb,
                                    photoUriStr,
                                    R.drawable.bg_pitch_field_hero,
                                    android.widget.ImageView.ScaleType.CENTER_CROP
                            );
                        }
                        containerFacilityPhotos.addView(card);
                    }
                }
            }
        });
    }
}
