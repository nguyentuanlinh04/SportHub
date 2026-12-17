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
        complexList.clear();
    }

    public List<OwnerComplex> getComplexList() {
        return complexList;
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
        String clean = name.replace("⚽ ", "").replaceAll(" \\(.*\\)", "").trim();
        for (OwnerComplex c : complexList) {
            if (c.getName().equalsIgnoreCase(clean) ||
                c.getName().toLowerCase().contains(clean.toLowerCase()) ||
                clean.toLowerCase().contains(c.getName().toLowerCase())) {
                return c;
            }
        }
        return !complexList.isEmpty() ? complexList.get(0) : null;
    }

    public void updateFromFirebase(List<OwnerComplex> list) {
        complexList.clear();
        if (list != null && !list.isEmpty()) {
            complexList.addAll(list);
        }
    }

    public int getTotalCount() {
        return complexList.size();
    }

    public int getTotalSubPitches() {
        int count = 0;
        for (OwnerComplex c : complexList) {
            if (c.getSubPitches() != null) {
                count += c.getSubPitches().size();
            }
        }
        return count;
    }

    public void updateHours(String name, String newHours) {
        OwnerComplex c = getComplexByName(name);
        if (c != null && newHours != null) {
            c.setHours(newHours);
        }
    }

    public void updateCoordinates(String name, double lat, double lng, String coordsStr) {
        OwnerComplex c = getComplexByName(name);
        if (c != null) {
            c.setLatitude(lat);
            c.setLongitude(lng);
            c.setCoordinates(coordsStr);
        }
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

    public List<String> getAllComplexOptionsForSwitcher() {
        List<String> options = new ArrayList<>();
        options.add("Tất cả các sân (Toàn hệ thống)");
        for (OwnerComplex c : complexList) {
            options.add("⚽ " + c.getName() + " (" + c.getSubPitches().size() + " sân)");
        }
        return options;
    }
}
