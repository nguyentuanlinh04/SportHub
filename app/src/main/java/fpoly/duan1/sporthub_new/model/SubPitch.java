package fpoly.duan1.sporthub_new.model;

import java.io.Serializable;

public class SubPitch implements Serializable {
    private String pitchId;
    private String complexId;
    private String name;
    private String type;
    private String specs;
    private long pricePerHour;
    private String status; // "ACTIVE" or "MAINTENANCE"

    public SubPitch() {
    }

    public SubPitch(String pitchId, String complexId, String name, String type, String specs, long pricePerHour, String status) {
        this.pitchId = pitchId;
        this.complexId = complexId;
        this.name = name;
        this.type = type;
        this.specs = specs;
        this.pricePerHour = pricePerHour;
        this.status = status;
    }

    public String getPitchId() {
        return pitchId;
    }

    public void setPitchId(String pitchId) {
        this.pitchId = pitchId;
    }

    public String getComplexId() {
        return complexId;
    }

    public void setComplexId(String complexId) {
        this.complexId = complexId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getSpecs() {
        return specs;
    }

    public void setSpecs(String specs) {
        this.specs = specs;
    }

    public long getPricePerHour() {
        return pricePerHour;
    }

    public void setPricePerHour(long pricePerHour) {
        this.pricePerHour = pricePerHour;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
