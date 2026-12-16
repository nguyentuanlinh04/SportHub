package fpoly.duan1.sporthub_new.model;

import java.util.ArrayList;
import java.util.List;

public class PitchComplex {
    private String id;
    private String name;
    private String distanceAndAddress;
    private double rating;
    private int reviewCount;
    private List<String> tags;
    private String priceText;
    private String statusText;
    private boolean isAvailable; // true: Còn trống, false: Sắp hết giờ
    private boolean isFavorite;
    private String subPitchInfo;
    private String avatarUri;
    private List<String> facilityPhotoUris = new ArrayList<>();

    public PitchComplex(String id, String name, String distanceAndAddress, double rating, int reviewCount, List<String> tags, String priceText, String statusText, boolean isAvailable) {
        this(id, name, distanceAndAddress, rating, reviewCount, tags, priceText, statusText, isAvailable, "");
    }

    public PitchComplex(String id, String name, String distanceAndAddress, double rating, int reviewCount, List<String> tags, String priceText, String statusText, boolean isAvailable, String subPitchInfo) {
        this(id, name, distanceAndAddress, rating, reviewCount, tags, priceText, statusText, isAvailable, subPitchInfo, null, new ArrayList<>());
    }

    public PitchComplex(String id, String name, String distanceAndAddress, double rating, int reviewCount, List<String> tags, String priceText, String statusText, boolean isAvailable, String subPitchInfo, String avatarUri, List<String> facilityPhotoUris) {
        this.id = id;
        this.name = name;
        this.distanceAndAddress = distanceAndAddress;
        this.rating = rating;
        this.reviewCount = reviewCount;
        this.tags = tags;
        this.priceText = priceText;
        this.statusText = statusText;
        this.isAvailable = isAvailable;
        this.subPitchInfo = subPitchInfo;
        this.avatarUri = avatarUri;
        this.facilityPhotoUris = facilityPhotoUris != null ? facilityPhotoUris : new ArrayList<>();
    }

    public boolean isFavorite() {
        return isFavorite;
    }

    public void setFavorite(boolean favorite) {
        isFavorite = favorite;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDistanceAndAddress() {
        return distanceAndAddress;
    }

    public double getRating() {
        return rating;
    }

    public int getReviewCount() {
        return reviewCount;
    }

    public List<String> getTags() {
        return tags;
    }

    public String getPriceText() {
        return priceText;
    }

    public String getStatusText() {
        return statusText;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public String getSubPitchInfo() {
        return subPitchInfo;
    }

    public void setSubPitchInfo(String subPitchInfo) {
        this.subPitchInfo = subPitchInfo;
    }

    public String getAvatarUri() {
        return avatarUri;
    }

    public void setAvatarUri(String avatarUri) {
        this.avatarUri = avatarUri;
    }

    public List<String> getFacilityPhotoUris() {
        return facilityPhotoUris;
    }

    public void setFacilityPhotoUris(List<String> facilityPhotoUris) {
        this.facilityPhotoUris = facilityPhotoUris != null ? facilityPhotoUris : new ArrayList<>();
    }
}
