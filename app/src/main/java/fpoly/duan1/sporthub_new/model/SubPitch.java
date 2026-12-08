package fpoly.duan1.sporthub_new.model;

import java.io.Serializable;

public class SubPitch implements Serializable {
public class SubPitch {
    private String pitchId;
    private String complexId;
    private String name;
    private String type; // Ví dụ: "Sân 5", "Sân 7", "Sân 11"
    private String specs;
    private long pricePerHour;
    private String status; // "ACTIVE" hoặc "MAINTENANCE"
    private String maintenanceReason;

    public SubPitch() {
        this.status = "ACTIVE";
        this.maintenanceReason = "";
    }


    public SubPitch(String pitchId, String complexId, String name, String type, String specs, long pricePerHour, String status, String maintenanceReason) {
        this.pitchId = pitchId;
        this.complexId = complexId;
        this.name = name;
        this.type = type;
        this.specs = specs;
        this.pricePerHour = pricePerHour;
        this.status = status != null ? status : "ACTIVE";
        this.maintenanceReason = maintenanceReason != null ? maintenanceReason : "";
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

    public String getSpec() {
        return spec;
    }

    public void setSpec(String spec) {
        this.spec = spec;
    }

    public String getPricePerHour() {
        return pricePerHour;
    }

    public void setPricePerHour(String pricePerHour) {
        this.pricePerHour = pricePerHour;
    }

    public boolean isMaintenance() {
        return maintenance;
    }

    public void setMaintenance(boolean maintenance) {
        this.maintenance = maintenance;
    }

    public String getMaintenanceReason() {
        return maintenanceReason;
    }

    public void setMaintenanceReason(String maintenanceReason) {
        this.maintenanceReason = maintenanceReason != null ? maintenanceReason : "";
    public String getSpecs() {
        return specs;
    }


    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
