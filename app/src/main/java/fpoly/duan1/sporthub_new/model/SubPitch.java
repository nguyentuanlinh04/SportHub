package fpoly.duan1.sporthub_new.model;

import java.io.Serializable;

public class SubPitch implements Serializable {
    private String id;
    private String name;
    private String type; // "Sân 5", "Sân 7", "Sân 11"
    private String spec;
    private String pricePerHour;
    private boolean maintenance;
    private String maintenanceReason;

    public SubPitch(String id, String name, String type, String spec, String pricePerHour, boolean maintenance, String maintenanceReason) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.spec = spec;
        this.pricePerHour = pricePerHour;
        this.maintenance = maintenance;
        this.maintenanceReason = maintenanceReason != null ? maintenanceReason : "";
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
    }
}
