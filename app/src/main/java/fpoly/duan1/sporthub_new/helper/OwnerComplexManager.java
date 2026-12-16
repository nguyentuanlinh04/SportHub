package fpoly.duan1.sporthub_new.helper;

import java.util.ArrayList;
import java.util.List;

import fpoly.duan1.sporthub_new.model.OwnerComplex;

public class OwnerComplexManager {

    private static OwnerComplexManager instance;
    private final List<OwnerComplex> complexList;

    private OwnerComplexManager() {
        complexList = new ArrayList<>();
        initDefaultComplexes();
    }

    public static synchronized OwnerComplexManager getInstance() {
        if (instance == null) {
            instance = new OwnerComplexManager();
        }
        return instance;
    }

    private void initDefaultComplexes() {
        OwnerComplex thangLong = new OwnerComplex(
                "tl",
                "Cụm Sân Thăng Long",
                "0908 123 456",
                "152 Hoàng Quốc Việt, Cầu Giấy , Hà nội",
                "05:30 – 23:30 · Hằng ngày",
                "ACTIVE",
                5,
                "Cụm sân bóng đá cỏ nhân tạo tiêu chuẩn FIFA",
                false,
                21.0458,
                105.7981,
                "21.0458° B, 105.7981° Đ"
        );
        thangLong.addSubPitch(new fpoly.duan1.sporthub_new.model.SubPitch("tl_5a", "tl", "Sân 5-A", "Sân 5", "20 × 40 m · Cỏ kim cương 5 cm", 220000, "ACTIVE", ""));
        thangLong.addSubPitch(new fpoly.duan1.sporthub_new.model.SubPitch("tl_5b", "tl", "Sân 5-B", "Sân 5", "20 × 40 m · Cỏ kim cương 5 cm", 220000, "ACTIVE", ""));
        thangLong.addSubPitch(new fpoly.duan1.sporthub_new.model.SubPitch("tl_71", "tl", "Sân 7-1 (ghép)", "Sân 7", "33 × 52 m · Ghép từ 5-A và 5-B", 380000, "ACTIVE", ""));
        thangLong.addSubPitch(new fpoly.duan1.sporthub_new.model.SubPitch("tl_72", "tl", "Sân 7-2", "Sân 7", "30 × 50 m · Monofilament 5,5 cm", 380000, "MAINTENANCE", "Bảo dưỡng hạt cao su định kỳ, căng lưới"));
        thangLong.addSubPitch(new fpoly.duan1.sporthub_new.model.SubPitch("tl_11", "tl", "Sân 11", "Sân 11", "68 × 105 m · Cỏ tự nhiên Zeon Zoysia", 1200000, "ACTIVE", ""));
        complexList.add(thangLong);

        OwnerComplex maiDich = new OwnerComplex(
                "md",
                "Cụm sân Mai Dịch",
                "0918 654 321",
                "28 Đường số 2, P. Bình An, TP. Hà Nội",
                "06:00 – 23:00 · Hằng ngày",
                "ACTIVE",
                4,
                "Cụm sân bóng đá cỏ nhân tạo cao cấp",
                false,
                21.0375,
                105.7825,
                "21.0375° B, 105.7825° Đ"
        );
        maiDich.addSubPitch(new fpoly.duan1.sporthub_new.model.SubPitch("md_5a", "md", "Sân 5-A", "Sân 5", "20 × 40 m · Cỏ kim cương 5 cm", 220000, "ACTIVE", ""));
        maiDich.addSubPitch(new fpoly.duan1.sporthub_new.model.SubPitch("md_5b", "md", "Sân 5-B", "Sân 5", "20 × 40 m · Cỏ kim cương 5 cm", 220000, "ACTIVE", ""));
        maiDich.addSubPitch(new fpoly.duan1.sporthub_new.model.SubPitch("md_71", "md", "Sân 7-1 (ghép)", "Sân 7", "33 × 52 m · Ghép từ 5-A và 5-B", 380000, "ACTIVE", ""));
        maiDich.addSubPitch(new fpoly.duan1.sporthub_new.model.SubPitch("md_72", "md", "Sân 7-2", "Sân 7", "30 × 50 m · Monofilament 5,5 cm", 380000, "MAINTENANCE", "Bảo dưỡng hạt cao su định kỳ, căng lưới"));
        complexList.add(maiDich);

        complexList.add(new OwnerComplex(
                "rs",
                "Cụm sân Riverside",
                "0909 888 999",
                "86 Nguyễn Văn Hưởng, P. Thảo Điền, TP. Thủ Đức, TP.HCM",
                "06:00 – 22:00 · Hằng ngày",
                "PAUSED",
                0,
                "Đang bảo dưỡng nâng cấp cơ sở vật chất",
                false,
                10.8032,
                106.7324,
                "10.8032° B, 106.7324° Đ"
        ));
    }

    public List<OwnerComplex> getComplexList() {
        return complexList;
    }

    public void addComplex(OwnerComplex complex) {
        if (complex != null) {
            complexList.add(complex);
        }
    }

    public boolean deleteComplex(OwnerComplex complex) {
        if (complex == null) return false;
        return complexList.remove(complex);
    }

    public boolean deleteComplexById(String id) {
        if (id == null) return false;
        for (int i = 0; i < complexList.size(); i++) {
            if (id.equals(complexList.get(i).getId())) {
                complexList.remove(i);
                return true;
            }
        }
        return false;
    }

    public boolean deleteComplexByName(String name) {
        if (name == null) return false;
        for (int i = 0; i < complexList.size(); i++) {
            OwnerComplex c = complexList.get(i);
            if (c.getName().equalsIgnoreCase(name.trim()) ||
                name.toLowerCase().contains(c.getName().toLowerCase()) ||
                c.getName().toLowerCase().contains(name.toLowerCase())) {
                complexList.remove(i);
                return true;
            }
        }
        return false;
    }

    public OwnerComplex getComplexById(String id) {
        if (id == null) return null;
        for (OwnerComplex c : complexList) {
            if (id.equals(c.getId())) {
                return c;
            }
        }
        return null;
    }

    public OwnerComplex getComplexByName(String name) {
        if (name == null) return null;
        for (OwnerComplex c : complexList) {
            if (c.getName().equalsIgnoreCase(name.trim())) {
                return c;
            }
        }
        for (OwnerComplex c : complexList) {
            if (name.toLowerCase().contains(c.getName().toLowerCase()) ||
                c.getName().toLowerCase().contains(name.toLowerCase())) {
                return c;
            }
        }
        return null;
    }

    public boolean updateComplex(String id, String name, String hotline, String address, String hours, String status, String description, double latitude, double longitude, String coordinates) {
        OwnerComplex complex = getComplexById(id);
        if (complex != null) {
            complex.setName(name);
            complex.setHotline(hotline);
            complex.setAddress(address);
            complex.setHours(hours);
            complex.setStatus(status);
            complex.setDescription(description);
            complex.setLatitude(latitude);
            complex.setLongitude(longitude);
            complex.setCoordinates(coordinates);
            return true;
        }
        return false;
    }

    public boolean updateCoordinates(String complexName, double lat, double lng, String coordinatesStr) {
        OwnerComplex complex = getComplexByName(complexName);
        if (complex != null) {
            complex.setLatitude(lat);
            complex.setLongitude(lng);
            complex.setCoordinates(coordinatesStr);
            return true;
        }
        return false;
    }

    public boolean updateHours(String complexName, String hours) {
        OwnerComplex complex = getComplexByName(complexName);
        if (complex != null) {
            complex.setHours(hours);
            return true;
        }
        return false;
    }

    public int getTotalCount() {
        return complexList.size();
    }

    public int getActiveCount() {
        int count = 0;
        for (OwnerComplex c : complexList) {
            if ("ACTIVE".equalsIgnoreCase(c.getStatus())) {
                count++;
            }
        }
        return count;
    }

    public int getPausedCount() {
        int count = 0;
        for (OwnerComplex c : complexList) {
            if ("PAUSED".equalsIgnoreCase(c.getStatus())) {
                count++;
            }
        }
        return count;
    }

    public int getTotalSubPitches() {
        int total = 0;
        for (OwnerComplex c : complexList) {
            int count = c.getSubPitchesCount();
            if (count == 0 && c.getName().contains("Thăng Long")) count = 5;
            else if (count == 0 && c.getName().contains("Mai Dịch")) count = 4;
            total += count;
        }
        return total;
    }

    public synchronized void updateFromFirebase(List<OwnerComplex> liveList) {
        if (liveList == null || liveList.isEmpty()) return;
        for (OwnerComplex live : liveList) {
            boolean found = false;
            for (int i = 0; i < complexList.size(); i++) {
                OwnerComplex existing = complexList.get(i);
                if (existing.getId().equalsIgnoreCase(live.getId()) ||
                    existing.getName().equalsIgnoreCase(live.getName()) ||
                    existing.getName().toLowerCase().contains(live.getName().toLowerCase()) ||
                    live.getName().toLowerCase().contains(existing.getName().toLowerCase())) {

                    if (live.getSubPitchesCount() > 0) {
                        existing.setSubPitchesCount(live.getSubPitchesCount());
                    } else if (live.getSubPitches() != null && !live.getSubPitches().isEmpty()) {
                        existing.setSubPitchesCount(live.getSubPitches().size());
                    }
                    if (live.getStatus() != null) existing.setStatus(live.getStatus());
                    if (live.getSubPitches() != null) existing.setSubPitches(live.getSubPitches());
                    if (live.getName() != null && !live.getName().isEmpty()) existing.setName(live.getName());
                    found = true;
                    break;
                }
            }
            if (!found) {
                if (live.getSubPitchesCount() == 0 && live.getSubPitches() != null && !live.getSubPitches().isEmpty()) {
                    live.setSubPitchesCount(live.getSubPitches().size());
                }
                complexList.add(live);
            }
        }
    }

    public List<String> getAllComplexOptionsForSwitcher() {
        List<String> options = new ArrayList<>();
        int totalSub = getTotalSubPitches();
        if (totalSub == 0) totalSub = 9;
        options.add("🌐 Tất cả các sân (Toàn hệ thống · " + totalSub + " sân)");
        for (OwnerComplex c : complexList) {
            int count = c.getSubPitchesCount();
            if (count == 0 && c.getName().contains("Thăng Long")) count = 5;
            else if (count == 0 && c.getName().contains("Mai Dịch")) count = 4;

            String status = "PAUSED".equalsIgnoreCase(c.getStatus()) ? " (Tạm ngưng)" : " (" + count + " sân con)";
            options.add("⚽ " + c.getName() + status);
        }
        return options;
    }
}
