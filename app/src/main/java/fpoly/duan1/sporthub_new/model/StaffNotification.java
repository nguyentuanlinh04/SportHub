package fpoly.duan1.sporthub_new.model;

public class StaffNotification {
    private String id;
    private String title;
    private String content;
    private String time;
    private String type; // ORDER, SHIFT, SCHEDULE, SYSTEM
    private boolean isRead;
    private int iconRes;
    private int iconBgRes;
    private String relatedOrderCode;

    public StaffNotification(String id, String title, String content, String time, String type, boolean isRead, int iconRes, int iconBgRes, String relatedOrderCode) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.time = time;
        this.type = type;
        this.isRead = isRead;
        this.iconRes = iconRes;
        this.iconBgRes = iconBgRes;
        this.relatedOrderCode = relatedOrderCode;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }

    public int getIconRes() {
        return iconRes;
    }

    public void setIconRes(int iconRes) {
        this.iconRes = iconRes;
    }

    public int getIconBgRes() {
        return iconBgRes;
    }

    public void setIconBgRes(int iconBgRes) {
        this.iconBgRes = iconBgRes;
    }

    public String getRelatedOrderCode() {
        return relatedOrderCode;
    }

    public void setRelatedOrderCode(String relatedOrderCode) {
        this.relatedOrderCode = relatedOrderCode;
    }
}
