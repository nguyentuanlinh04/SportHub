package fpoly.duan1.sporthub_new.model;

import java.io.Serializable;

public class FilterOptions implements Serializable {
    private double radiusKm; // 1.0, 3.0, 5.0, 10.0 or 0 for ALL
    private String pitchSize; // "Sân 5", "Sân 7", "Sân 11" or null for ALL
    private String turfQuality; // "Tiêu chuẩn", "Cao cấp" or null for ALL
    private boolean hasLighting;
    private String priceRange; // "UNDER_200K", "200K_300K", "300K_400K", "OVER_400K" or null for ALL
    private boolean hasParking;
    private boolean hasDressingRoom;
    private boolean hasCanteen;

    public FilterOptions() {
    }

    public FilterOptions(double radiusKm, String pitchSize, String turfQuality, boolean hasLighting, String priceRange, boolean hasParking, boolean hasDressingRoom, boolean hasCanteen) {
        this.radiusKm = radiusKm;
        this.pitchSize = pitchSize;
        this.turfQuality = turfQuality;
        this.hasLighting = hasLighting;
        this.priceRange = priceRange;
        this.hasParking = hasParking;
        this.hasDressingRoom = hasDressingRoom;
        this.hasCanteen = hasCanteen;
    }

    public double getRadiusKm() {
        return radiusKm;
    }

    public void setRadiusKm(double radiusKm) {
        this.radiusKm = radiusKm;
    }

    public String getPitchSize() {
        return pitchSize;
    }

    public void setPitchSize(String pitchSize) {
        this.pitchSize = pitchSize;
    }

    public String getTurfQuality() {
        return turfQuality;
    }

    public void setTurfQuality(String turfQuality) {
        this.turfQuality = turfQuality;
    }

    public boolean isHasLighting() {
        return hasLighting;
    }

    public void setHasLighting(boolean hasLighting) {
        this.hasLighting = hasLighting;
    }

    public String getPriceRange() {
        return priceRange;
    }

    public void setPriceRange(String priceRange) {
        this.priceRange = priceRange;
    }

    public boolean isHasParking() {
        return hasParking;
    }

    public void setHasParking(boolean hasParking) {
        this.hasParking = hasParking;
    }

    public boolean isHasDressingRoom() {
        return hasDressingRoom;
    }

    public void setHasDressingRoom(boolean hasDressingRoom) {
        this.hasDressingRoom = hasDressingRoom;
    }

    public boolean isHasCanteen() {
        return hasCanteen;
    }

    public void setHasCanteen(boolean hasCanteen) {
        this.hasCanteen = hasCanteen;
    }
}
