package fpoly.duan1.sporthub_new.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
    private java.util.List<String> facilityPhotoUris = new java.util.ArrayList<>();
    private java.util.List<SubPitch> subPitches = new java.util.ArrayList<>();
    private String ownerPhone;
    private Object subPitches = new ArrayList<>();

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
        List<SubPitch> list = getSubPitches();
        if (list != null) {
            return list.size();
        }
        return subPitchesCount;
    }

    public void setSubPitchesCount(int subPitchesCount) {
        this.subPitchesCount = subPitchesCount;
    }

    public java.util.List<SubPitch> getSubPitches() {
        return subPitches;
    }

    public void setSubPitches(java.util.List<SubPitch> subPitches) {
        this.subPitches = subPitches != null ? subPitches : new java.util.ArrayList<>();
        this.subPitchesCount = this.subPitches.size();
    }

    public void addSubPitch(SubPitch subPitch) {
        if (subPitch != null) {
            if (this.subPitches == null) {
                this.subPitches = new java.util.ArrayList<>();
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

    public java.util.List<String> getFacilityPhotoUris() {
        return facilityPhotoUris;
    }

    public void setFacilityPhotoUris(java.util.List<String> facilityPhotoUris) {
        this.facilityPhotoUris = facilityPhotoUris != null ? facilityPhotoUris : new java.util.ArrayList<>();
    public String getOwnerPhone() {
        return ownerPhone;
    }

    public void setOwnerPhone(String ownerPhone) {
        this.ownerPhone = ownerPhone;
    }

    public List<SubPitch> getSubPitches() {
        List<SubPitch> list = new ArrayList<>();
        if (subPitches instanceof List) {
            for (Object item : (List<?>) subPitches) {
                if (item instanceof SubPitch) {
                    list.add((SubPitch) item);
                } else if (item instanceof Map) {
                    SubPitch sp = parseSubPitchFromMap((Map<?, ?>) item);
                    if (sp != null) list.add(sp);
                }
            }
        } else if (subPitches instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) subPitches;
            for (Object value : map.values()) {
                if (value instanceof SubPitch) {
                    list.add((SubPitch) value);
                } else if (value instanceof Map) {
                    SubPitch sp = parseSubPitchFromMap((Map<?, ?>) value);
                    if (sp != null) list.add(sp);
                }
            }
        }
        return list;
    }

    public void setSubPitches(Object subPitches) {
        this.subPitches = subPitches;
        if (subPitches != null) {
            List<SubPitch> list = getSubPitches();
            this.subPitchesCount = list.size();
        }
    }

    private SubPitch parseSubPitchFromMap(Map<?, ?> map) {
        try {
            SubPitch sp = new SubPitch();
            if (map.containsKey("pitchId")) sp.setPitchId(String.valueOf(map.get("pitchId")));
            if (map.containsKey("complexId")) sp.setComplexId(String.valueOf(map.get("complexId")));
            if (map.containsKey("name")) sp.setName(String.valueOf(map.get("name")));
            if (map.containsKey("type")) sp.setType(String.valueOf(map.get("type")));
            if (map.containsKey("specs")) sp.setSpecs(String.valueOf(map.get("specs")));
            if (map.containsKey("pricePerHour")) {
                Object p = map.get("pricePerHour");
                if (p instanceof Number) {
                    sp.setPricePerHour(((Number) p).longValue());
                } else if (p != null) {
                    sp.setPricePerHour(Long.parseLong(p.toString()));
                }
            }
            if (map.containsKey("status")) sp.setStatus(String.valueOf(map.get("status")));
            return sp;
        } catch (Exception e) {
            return null;
        }
    }
}
