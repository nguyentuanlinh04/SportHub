package fpoly.duan1.sporthub_new.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class OwnerComplex implements Serializable {
    private String id;
    private String name;
    private String hotline;
    private String address;
    private String hours;
    private String status; // "ACTIVE" or "PAUSED"
    private int subPitchesCount;
    private String description;
    private boolean isCustom;
    private double latitude;
    private double longitude;
    private String coordinates;
    private String avatarUri;
    private List<String> facilityPhotoUris = new ArrayList<>();
    private List<SubPitch> subPitches = new ArrayList<>();
    private String ownerPhone;

    public OwnerComplex() {
    }

    public OwnerComplex(String id, String name, String hotline, String address, String hours, String status, int subPitchesCount, String description, boolean isCustom) {
        this(id, name, hotline, address, hours, status, subPitchesCount, description, isCustom, 21.0285, 105.8542, "21.0285° B, 105.8542° Đ", "0888888888");
    }

    public OwnerComplex(String id, String name, String hotline, String address, String hours, String status, int subPitchesCount, String description, boolean isCustom, double latitude, double longitude, String coordinates) {
        this(id, name, hotline, address, hours, status, subPitchesCount, description, isCustom, latitude, longitude, coordinates, "0888888888");
    }

    public OwnerComplex(String id, String name, String hotline, String address, String hours, String status, int subPitchesCount, String description, boolean isCustom, double latitude, double longitude, String coordinates, String ownerPhone) {
        this.id = id;
        this.name = name;
        this.hotline = hotline;
        this.address = address;
        this.hours = hours;
        this.status = status;
        this.subPitchesCount = subPitchesCount;
        this.description = description;
        this.isCustom = isCustom;
        this.latitude = latitude;
        this.longitude = longitude;
        this.coordinates = coordinates;
        this.ownerPhone = ownerPhone;
        this.subPitches = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getHotline() {
        return hotline;
    }

    public void setHotline(String hotline) {
        this.hotline = hotline;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getHours() {
        return hours;
    }

    public void setHours(String hours) {
        this.hours = hours;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getSubPitchesCount() {
        if (subPitches != null && !subPitches.isEmpty()) {
            return subPitches.size();
        }
        return subPitchesCount;
    }

    public void setSubPitchesCount(int subPitchesCount) {
        this.subPitchesCount = subPitchesCount;
    }

    public List<SubPitch> getSubPitches() {
        if (subPitches == null) {
            subPitches = new ArrayList<>();
        }
        return subPitches;
    }

    public void setSubPitches(List<SubPitch> subPitches) {
        this.subPitches = subPitches != null ? subPitches : new ArrayList<>();
        this.subPitchesCount = this.subPitches.size();
    }

    public void addSubPitch(SubPitch subPitch) {
        if (subPitch != null) {
            if (this.subPitches == null) {
                this.subPitches = new ArrayList<>();
            }
            this.subPitches.add(subPitch);
            this.subPitchesCount = this.subPitches.size();
        }
    }

    public boolean removeSubPitch(SubPitch subPitch) {
        if (subPitch != null && this.subPitches != null) {
            boolean removed = this.subPitches.remove(subPitch);
            this.subPitchesCount = this.subPitches.size();
            return removed;
        }
        return false;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isCustom() {
        return isCustom;
    }

    public void setCustom(boolean custom) {
        isCustom = custom;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getCoordinates() {
        return coordinates;
    }

    public void setCoordinates(String coordinates) {
        this.coordinates = coordinates;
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

    public String getOwnerPhone() {
        return ownerPhone;
    }

    public void setOwnerPhone(String ownerPhone) {
        this.ownerPhone = ownerPhone;
    }
}
