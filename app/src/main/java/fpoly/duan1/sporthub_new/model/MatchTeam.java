package fpoly.duan1.sporthub_new.model;

import java.io.Serializable;

public class MatchTeam implements Serializable {
    private String id;
    private String teamName;
    private String captainName;
    private String distance;
    private String levelText;
    private String timeText;
    private String pitchType;
    private String splitFee;
    private String avatarText;
    private int avatarBgRes;
    private int levelBgRes;
    private int levelTextColor;
    private String status; // "PENDING", "APPROVED", "REJECTED", "ACCEPTED"
    private String contactPhone;

    public MatchTeam() {
        this.status = "APPROVED";
    }

    public MatchTeam(String id, String teamName, String captainName, String distance, String levelText,
                     String timeText, String pitchType, String splitFee, String avatarText,
                     int avatarBgRes, int levelBgRes, int levelTextColor) {
        this(id, teamName, captainName, distance, levelText, timeText, pitchType, splitFee, avatarText, avatarBgRes, levelBgRes, levelTextColor, "APPROVED");
    }

    public MatchTeam(String id, String teamName, String captainName, String distance, String levelText,
                     String timeText, String pitchType, String splitFee, String avatarText,
                     int avatarBgRes, int levelBgRes, int levelTextColor, String status) {
        this.id = id;
        this.teamName = teamName;
        this.captainName = captainName;
        this.distance = distance;
        this.levelText = levelText;
        this.timeText = timeText;
        this.pitchType = pitchType;
        this.splitFee = splitFee;
        this.avatarText = avatarText;
        this.avatarBgRes = avatarBgRes;
        this.levelBgRes = levelBgRes;
        this.levelTextColor = levelTextColor;
        this.status = status != null ? status : "APPROVED";
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public String getCaptainName() {
        return captainName;
    }

    public void setCaptainName(String captainName) {
        this.captainName = captainName;
    }

    public String getDistance() {
        return distance;
    }

    public void setDistance(String distance) {
        this.distance = distance;
    }

    public String getLevelText() {
        return levelText;
    }

    public void setLevelText(String levelText) {
        this.levelText = levelText;
    }

    public String getTimeText() {
        return timeText;
    }

    public void setTimeText(String timeText) {
        this.timeText = timeText;
    }

    public String getPitchType() {
        return pitchType;
    }

    public void setPitchType(String pitchType) {
        this.pitchType = pitchType;
    }

    public String getSplitFee() {
        return splitFee;
    }

    public void setSplitFee(String splitFee) {
        this.splitFee = splitFee;
    }

    public String getAvatarText() {
        return avatarText;
    }

    public void setAvatarText(String avatarText) {
        this.avatarText = avatarText;
    }

    public int getAvatarBgRes() {
        return avatarBgRes;
    }

    public void setAvatarBgRes(int avatarBgRes) {
        this.avatarBgRes = avatarBgRes;
    }

    public int getLevelBgRes() {
        return levelBgRes;
    }

    public void setLevelBgRes(int levelBgRes) {
        this.levelBgRes = levelBgRes;
    }

    public int getLevelTextColor() {
        return levelTextColor;
    }

    public void setLevelTextColor(int levelTextColor) {
        this.levelTextColor = levelTextColor;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getContactPhone() {
        return contactPhone != null ? contactPhone : "0912 345 678";
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }
}
