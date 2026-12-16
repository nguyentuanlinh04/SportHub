package fpoly.duan1.sporthub_new.helper;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import fpoly.duan1.sporthub_new.model.OwnerComplex;
import fpoly.duan1.sporthub_new.model.PitchComplex;
import fpoly.duan1.sporthub_new.model.SubPitch;

public class FirebaseComplexHelper {

    private static boolean isInitialized = false;

    public interface OnComplexesLoadedListener {
        void onLoaded(List<OwnerComplex> complexes);
    }

    public interface OnPitchComplexesLoadedListener {
        void onLoaded(List<PitchComplex> pitchComplexes);
    }

    public interface OnSubPitchesLoadedListener {
        void onLoaded(List<SubPitch> subPitches);
    }

    public interface OnActionListener {
        void onSuccess(String message);
        void onError(String error);
    }

    private static DatabaseReference getComplexesRef() {
        try {
            return FirebaseDatabase.getInstance("https://sporthub-4293d-default-rtdb.asia-southeast1.firebasedatabase.app").getReference("complexes");
        } catch (Exception e) {
            try {
                return FirebaseDatabase.getInstance().getReference("complexes");
            } catch (Exception ex) {
                return null;
            }
        }
    }

    public static OwnerComplex parseOwnerComplex(DataSnapshot child) {
        if (child == null || !child.exists()) return null;
        try {
            OwnerComplex c = new OwnerComplex();
            String id = child.child("id").getValue(String.class);
            if (id == null || id.isEmpty()) id = child.getKey();
            c.setId(id != null ? id : "complex_id");

            String name = child.child("name").getValue(String.class);
            c.setName(name != null ? name : "Cụm sân");

            String hotline = child.child("hotline").getValue(String.class);
            c.setHotline(hotline != null ? hotline : "0888888888");

            String address = child.child("address").getValue(String.class);
            c.setAddress(address != null ? address : "Hà Nội");

            String hours = child.child("hours").getValue(String.class);
            c.setHours(hours != null ? hours : "06:00 – 22:00");

            String status = child.child("status").getValue(String.class);
            c.setStatus(status != null ? status : "ACTIVE");

            Integer spCount = child.child("subPitchesCount").getValue(Integer.class);
            if (spCount == null) {
                Long lCount = child.child("subPitchesCount").getValue(Long.class);
                spCount = lCount != null ? lCount.intValue() : 0;
            }
            c.setSubPitchesCount(spCount);

            String desc = child.child("description").getValue(String.class);
            c.setDescription(desc != null ? desc : "");

            Boolean custom = child.child("custom").getValue(Boolean.class);
            if (custom == null) {
                custom = child.child("isCustom").getValue(Boolean.class);
            }
            c.setCustom(custom != null ? custom : false);

            Double lat = child.child("latitude").getValue(Double.class);
            if (lat == null) {
                Long lLat = child.child("latitude").getValue(Long.class);
                lat = lLat != null ? lLat.doubleValue() : 21.0285;
            }
            c.setLatitude(lat);

            Double lng = child.child("longitude").getValue(Double.class);
            if (lng == null) {
                Long lLng = child.child("longitude").getValue(Long.class);
                lng = lLng != null ? lLng.doubleValue() : 105.8542;
            }
            c.setLongitude(lng);

            String coords = child.child("coordinates").getValue(String.class);
            c.setCoordinates(coords != null ? coords : "21.0285° B, 105.8542° Đ");

            String ownerPhone = child.child("ownerPhone").getValue(String.class);
            c.setOwnerPhone(ownerPhone != null ? ownerPhone : "0888888888");

            String avatarUri = child.child("avatarUri").getValue(String.class);
            c.setAvatarUri(avatarUri);

            DataSnapshot photoSnap = child.child("facilityPhotoUris");
            if (photoSnap.exists()) {
                List<String> photos = new ArrayList<>();
                for (DataSnapshot pChild : photoSnap.getChildren()) {
                    String pStr = pChild.getValue(String.class);
                    if (pStr != null && !pStr.isEmpty()) photos.add(pStr);
                }
                c.setFacilityPhotoUris(photos);
            }

            DataSnapshot subSnap = child.child("subPitches");
            if (subSnap.exists()) {
                List<SubPitch> subList = new ArrayList<>();
                if (subSnap.hasChildren()) {
                    for (DataSnapshot spChild : subSnap.getChildren()) {
                        SubPitch sp = parseSubPitch(spChild);
                        if (sp != null) subList.add(sp);
                    }
                } else {
                    Object val = subSnap.getValue();
                    if (val instanceof List) {
                        for (Object item : (List<?>) val) {
                            if (item instanceof Map) {
                                SubPitch sp = parseSubPitchFromMap((Map<?, ?>) item);
                                if (sp != null) subList.add(sp);
                            }
                        }
                    } else if (val instanceof Map) {
                        for (Object valObj : ((Map<?, ?>) val).values()) {
                            if (valObj instanceof Map) {
                                SubPitch sp = parseSubPitchFromMap((Map<?, ?>) valObj);
                                if (sp != null) subList.add(sp);
                            }
                        }
                    }
                }
                c.setSubPitches(subList);
                if (subList.size() > 0) {
                    c.setSubPitchesCount(subList.size());
                }
            }

            if (c.getSubPitchesCount() == 0) {
                if (c.getName().contains("Thăng Long")) {
                    c.setSubPitchesCount(5);
                } else if (c.getName().contains("Mai Dịch")) {
                    c.setSubPitchesCount(4);
                }
            }

            return c;
        } catch (Exception e) {
            return null;
        }
    }

    private static SubPitch parseSubPitch(DataSnapshot spChild) {
        if (spChild == null || !spChild.exists()) return null;
        try {
            SubPitch sp = new SubPitch();
            String pId = spChild.child("pitchId").getValue(String.class);
            sp.setPitchId(pId != null ? pId : "sp_id");

            String cId = spChild.child("complexId").getValue(String.class);
            sp.setComplexId(cId != null ? cId : "");

            String name = spChild.child("name").getValue(String.class);
            sp.setName(name != null ? name : "Sân");

            String type = spChild.child("type").getValue(String.class);
            sp.setType(type != null ? type : "Sân 5");

            String specs = spChild.child("specs").getValue(String.class);
            sp.setSpecs(specs != null ? specs : "20 × 40 m");

            Long price = spChild.child("pricePerHour").getValue(Long.class);
            if (price == null) {
                Integer iPrice = spChild.child("pricePerHour").getValue(Integer.class);
                price = iPrice != null ? iPrice.longValue() : 200000L;
            }
            sp.setPricePerHour(price);

            String status = spChild.child("status").getValue(String.class);
            sp.setStatus(status != null ? status : "ACTIVE");
            return sp;
        } catch (Exception e) {
            return null;
        }
    }

    private static SubPitch parseSubPitchFromMap(Map<?, ?> map) {
        try {
            SubPitch sp = new SubPitch();
            sp.setPitchId(map.containsKey("pitchId") && map.get("pitchId") != null ? String.valueOf(map.get("pitchId")) : "sp_id");
            sp.setComplexId(map.containsKey("complexId") && map.get("complexId") != null ? String.valueOf(map.get("complexId")) : "");
            sp.setName(map.containsKey("name") && map.get("name") != null ? String.valueOf(map.get("name")) : "Sân");
            sp.setType(map.containsKey("type") && map.get("type") != null ? String.valueOf(map.get("type")) : "Sân 5");
            sp.setSpecs(map.containsKey("specs") && map.get("specs") != null ? String.valueOf(map.get("specs")) : "20 × 40 m");
            if (map.containsKey("pricePerHour")) {
                Object p = map.get("pricePerHour");
                if (p instanceof Number) {
                    sp.setPricePerHour(((Number) p).longValue());
                } else if (p != null) {
                    try {
                        sp.setPricePerHour(Long.parseLong(p.toString()));
                    } catch (Exception ignored) {
                        sp.setPricePerHour(200000L);
                    }
                }
            } else {
                sp.setPricePerHour(200000L);
            }
            sp.setStatus(map.containsKey("status") && map.get("status") != null ? String.valueOf(map.get("status")) : "ACTIVE");
            return sp;
        } catch (Exception e) {
            return null;
        }
    }

    public static void initDefaultComplexesOnFirebase() {
        if (isInitialized) return;

        DatabaseReference ref = getComplexesRef();
        if (ref == null) return;

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists() || snapshot.getChildrenCount() == 0) {
                    List<OwnerComplex> defaultList = new ArrayList<>();

                    OwnerComplex c1 = new OwnerComplex(
                            "tl",
                            "Cụm Sân Thăng Long",
                            "0908 123 456",
                            "152 Hoàng Quốc Việt, Cầu Giấy, Hà Nội",
                            "05:30 – 23:30 · Hằng ngày",
                            "ACTIVE",
                            2,
                            "Cụm sân bóng đá cỏ nhân tạo tiêu chuẩn FIFA",
                            false,
                            21.0458,
                            105.7981,
                            "21.0458° B, 105.7981° Đ",
                            "0888888888"
                    );
                    List<SubPitch> spList1 = new ArrayList<>();
                    spList1.add(new SubPitch("tl_1", "tl", "Sân 5-A", "Sân 5", "Cỏ nhân tạo · 5 người", 250000, "ACTIVE"));
                    spList1.add(new SubPitch("tl_2", "tl", "Sân 5-B", "Sân 5", "Cỏ nhân tạo · 5 người", 250000, "ACTIVE"));
                    spList1.add(new SubPitch("tl_3", "tl", "Sân 7-1", "Sân 7", "Cỏ nhân tạo · 7 người", 400000, "ACTIVE"));
                    spList1.add(new SubPitch("tl_4", "tl", "Sân 7-2", "Sân 7", "Cỏ nhân tạo · 7 người", 400000, "MAINTENANCE"));
                    c1.setSubPitches(spList1);
                    c1.setSubPitchesCount(4);
                    defaultList.add(c1);

                    OwnerComplex c2 = new OwnerComplex(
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
                            "21.0375° B, 105.7825° Đ",
                            "0888888888"
                    );
                    List<SubPitch> spList2 = new ArrayList<>();
                    spList2.add(new SubPitch("md_1", "md", "Sân 5-1", "Sân 5", "Cỏ nhân tạo · 5 người", 220000, "ACTIVE"));
                    spList2.add(new SubPitch("md_2", "md", "Sân 5-2", "Sân 5", "Cỏ nhân tạo · 5 người", 220000, "ACTIVE"));
                    spList2.add(new SubPitch("md_3", "md", "Sân 7-1", "Sân 7", "Cỏ nhân tạo · 7 người", 350000, "ACTIVE"));
                    spList2.add(new SubPitch("md_4", "md", "Sân 7-2", "Sân 7", "Cỏ nhân tạo · 7 người", 350000, "ACTIVE"));
                    c2.setSubPitches(spList2);
                    c2.setSubPitchesCount(4);
                    defaultList.add(c2);

                    OwnerComplex c3 = new OwnerComplex(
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
                            "10.8032° B, 106.7324° Đ",
                            "0888888888"
                    );
                    List<SubPitch> spList3 = new ArrayList<>();
                    spList3.add(new SubPitch("rs_1", "rs", "RS 5-1", "Sân 5", "Cỏ nhân tạo · 5 người", 200000, "MAINTENANCE"));
                    spList3.add(new SubPitch("rs_2", "rs", "RS 5-2", "Sân 5", "Cỏ nhân tạo · 5 người", 200000, "MAINTENANCE"));
                    spList3.add(new SubPitch("rs_3", "rs", "RS 7-1", "Sân 7", "Cỏ nhân tạo · 7 người", 400000, "MAINTENANCE"));
                    spList3.add(new SubPitch("rs_4", "rs", "RS 7-2", "Sân 7", "Cỏ nhân tạo · 7 người", 400000, "MAINTENANCE"));
                    c3.setSubPitches(spList3);
                    c3.setSubPitchesCount(0);
                    defaultList.add(c3);

                    for (OwnerComplex c : defaultList) {
                        ref.child(c.getId()).setValue(c);
                        try {
                            FirebaseFirestore.getInstance().collection("complexes").document(c.getId()).set(c);
                        } catch (Exception ignored) {
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });

        isInitialized = true;
    }

    public static void getLiveActiveComplexes(OnPitchComplexesLoadedListener listener) {
        initDefaultComplexesOnFirebase();
        DatabaseReference ref = getComplexesRef();

        if (ref == null) {
            if (listener != null) listener.onLoaded(new ArrayList<>());
            return;
        }

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<PitchComplex> pitchComplexes = new ArrayList<>();
                if (snapshot.exists()) {
                    for (DataSnapshot child : snapshot.getChildren()) {
                        OwnerComplex c = parseOwnerComplex(child);
                        if (c != null && "ACTIVE".equalsIgnoreCase(c.getStatus())) {
                            String cName = c.getName() != null ? c.getName() : "Cụm sân";
                            String cAddr = c.getAddress() != null ? c.getAddress() : "Hà Nội";

                            List<SubPitch> subPitches = c.getSubPitches();
                            long minPrice = Long.MAX_VALUE;
                            long maxPrice = 0;
                            List<String> tags = new ArrayList<>();
                            tags.add("Cỏ nhân tạo");

                            if (subPitches != null && !subPitches.isEmpty()) {
                                for (SubPitch sp : subPitches) {
                                    if (sp.getPricePerHour() > 0) {
                                        if (sp.getPricePerHour() < minPrice) minPrice = sp.getPricePerHour();
                                        if (sp.getPricePerHour() > maxPrice) maxPrice = sp.getPricePerHour();
                                    }
                                    if (sp.getType() != null && !tags.contains(sp.getType())) {
                                        tags.add(sp.getType());
                                    }
                                }
                            } else {
                                tags.addAll(Arrays.asList("Sân 5", "Sân 7", "Đèn chiếu sáng"));
                            }

                            String priceText;
                            if (minPrice != Long.MAX_VALUE && maxPrice > 0) {
                                if (minPrice == maxPrice) {
                                    priceText = String.format(Locale.GERMANY, "%,dđ/giờ", minPrice);
                                } else {
                                    priceText = String.format(Locale.GERMANY, "%,dđ - %,dđ/h", minPrice, maxPrice);
                                }
                            } else {
                                priceText = "200k - 400k/h";
                            }

                            String subPitchInfoText;
                            if (subPitches != null && !subPitches.isEmpty()) {
                                StringBuilder sb = new StringBuilder(subPitches.size() + " sân con: ");
                                for (int i = 0; i < subPitches.size(); i++) {
                                    sb.append(subPitches.get(i).getName());
                                    if (i < subPitches.size() - 1) sb.append(", ");
                                }
                                subPitchInfoText = sb.toString();
                            } else {
                                subPitchInfoText = "0 sân con · Chưa thiết lập";
                            }

                            boolean hasSubPitches = subPitches != null && !subPitches.isEmpty();
                            PitchComplex pc = new PitchComplex(
                                    c.getId() != null ? c.getId() : "complex",
                                    cName,
                                    "0.8 km · " + cAddr,
                                    4.8,
                                    128,
                                    tags,
                                    priceText,
                                    hasSubPitches ? ("Còn trống (" + subPitches.size() + " sân)") : "0 sân con",
                                    hasSubPitches,
                                    subPitchInfoText,
                                    c.getAvatarUri(),
                                    c.getFacilityPhotoUris()
                            );
                            pitchComplexes.add(pc);
                        }
                    }
                }
                if (listener != null) listener.onLoaded(pitchComplexes);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (listener != null) listener.onLoaded(new ArrayList<>());
            }
        });
    }

    public static void getLiveOwnerComplexes(String ownerPhone, OnComplexesLoadedListener listener) {
        initDefaultComplexesOnFirebase();
        DatabaseReference ref = getComplexesRef();

        if (ref == null) {
            if (listener != null) listener.onLoaded(new ArrayList<>());
            return;
        }

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<OwnerComplex> list = new ArrayList<>();
                if (snapshot.exists()) {
                    for (DataSnapshot child : snapshot.getChildren()) {
                        OwnerComplex c = parseOwnerComplex(child);
                        if (c != null) {
                            if (ownerPhone == null || ownerPhone.isEmpty() ||
                                ownerPhone.equals(c.getOwnerPhone()) ||
                                "0888888888".equals(c.getOwnerPhone())) {
                                list.add(c);
                            }
                        }
                    }
                }
                OwnerComplexManager.getInstance().updateFromFirebase(list);
                if (listener != null) listener.onLoaded(list);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (listener != null) listener.onLoaded(new ArrayList<>());
            }
        });
    }

    public static void saveOrUpdateComplex(OwnerComplex complex, OnActionListener listener) {
        if (complex == null) {
            if (listener != null) listener.onError("Dữ liệu cụm sân không hợp lệ!");
            return;
        }

        if (complex.getId() == null || complex.getId().isEmpty()) {
            complex.setId("complex_" + System.currentTimeMillis());
        }

        DatabaseReference ref = getComplexesRef();

        try {
            FirebaseFirestore.getInstance().collection("complexes").document(complex.getId()).set(complex);
        } catch (Exception ignored) {
        }

        if (ref != null) {
            ref.child(complex.getId()).setValue(complex)
                    .addOnSuccessListener(aVoid -> {
                        if (listener != null) listener.onSuccess("Đã lưu cụm sân thành công lên Firebase!");
                    })
                    .addOnFailureListener(e -> {
                        if (listener != null) listener.onError("Lỗi lưu Firebase: " + e.getMessage());
                    });
        } else {
            if (listener != null) listener.onSuccess("Đã lưu cụm sân thành công!");
        }
    }

    public static void deleteComplex(String complexId, OnActionListener listener) {
        if (complexId == null || complexId.isEmpty()) return;

        DatabaseReference ref = getComplexesRef();

        try {
            FirebaseFirestore.getInstance().collection("complexes").document(complexId).delete();
        } catch (Exception ignored) {
        }

        if (ref != null) {
            ref.child(complexId).removeValue()
                    .addOnSuccessListener(aVoid -> {
                        if (listener != null) listener.onSuccess("Đã xóa cụm sân thành công khỏi Firebase!");
                    })
                    .addOnFailureListener(e -> {
                        if (listener != null) listener.onError("Lỗi xóa Firebase: " + e.getMessage());
                    });
        } else {
            if (listener != null) listener.onSuccess("Đã xóa cụm sân!");
        }
    }

    public static void saveSubPitch(String complexIdOrName, SubPitch subPitch, OnActionListener listener) {
        if (complexIdOrName == null || complexIdOrName.isEmpty() || subPitch == null) return;

        if (subPitch.getPitchId() == null || subPitch.getPitchId().isEmpty()) {
            subPitch.setPitchId("sp_" + System.currentTimeMillis());
        }

        DatabaseReference ref = getComplexesRef();
        if (ref == null) return;

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                DataSnapshot targetChild = null;
                if (snapshot.hasChild(complexIdOrName)) {
                    targetChild = snapshot.child(complexIdOrName);
                } else {
                    for (DataSnapshot child : snapshot.getChildren()) {
                        OwnerComplex c = parseOwnerComplex(child);
                        if (c != null && (c.getId().equalsIgnoreCase(complexIdOrName) ||
                                c.getName().equalsIgnoreCase(complexIdOrName) ||
                                c.getName().toLowerCase().contains(complexIdOrName.toLowerCase()) ||
                                complexIdOrName.toLowerCase().contains(c.getName().toLowerCase()))) {
                            targetChild = child;
                            break;
                        }
                    }
                }

                if (targetChild != null && targetChild.exists()) {
                    OwnerComplex complex = parseOwnerComplex(targetChild);
                    if (complex != null) {
                        subPitch.setComplexId(complex.getId());
                        List<SubPitch> list = complex.getSubPitches();
                        if (list == null) list = new ArrayList<>();

                        boolean found = false;
                        for (int i = 0; i < list.size(); i++) {
                            if (list.get(i).getPitchId().equals(subPitch.getPitchId()) ||
                                list.get(i).getName().equalsIgnoreCase(subPitch.getName())) {
                                list.set(i, subPitch);
                                found = true;
                                break;
                            }
                        }
                        if (!found) {
                            list.add(subPitch);
                        }
                        complex.setSubPitches(list);
                        complex.setSubPitchesCount(list.size());

                        targetChild.getRef().setValue(complex);
                        try {
                            FirebaseFirestore.getInstance().collection("complexes").document(complex.getId()).set(complex);
                        } catch (Exception ignored) {
                        }

                        if (listener != null) listener.onSuccess("Đã lưu sân con vào chi tiết cụm sân trên Firebase!");
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (listener != null) listener.onError(error.getMessage());
            }
        });
    }

    public static void getLiveSubPitches(String complexIdOrName, OnSubPitchesLoadedListener listener) {
        if (complexIdOrName == null || complexIdOrName.isEmpty()) {
            if (listener != null) listener.onLoaded(new ArrayList<>());
            return;
        }

        DatabaseReference ref = getComplexesRef();
        if (ref == null) {
            if (listener != null) listener.onLoaded(new ArrayList<>());
            return;
        }

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<SubPitch> list = new ArrayList<>();
                if (snapshot.exists()) {
                    DataSnapshot targetChild = null;
                    if (snapshot.hasChild(complexIdOrName)) {
                        targetChild = snapshot.child(complexIdOrName);
                    } else {
                        for (DataSnapshot child : snapshot.getChildren()) {
                            OwnerComplex c = parseOwnerComplex(child);
                            if (c != null && (c.getId().equalsIgnoreCase(complexIdOrName) ||
                                    c.getName().equalsIgnoreCase(complexIdOrName) ||
                                    c.getName().toLowerCase().contains(complexIdOrName.toLowerCase()) ||
                                    complexIdOrName.toLowerCase().contains(c.getName().toLowerCase()))) {
                                targetChild = child;
                                break;
                            }
                        }
                    }

                    if (targetChild != null && targetChild.exists()) {
                        OwnerComplex complex = parseOwnerComplex(targetChild);
                        if (complex != null && complex.getSubPitches() != null) {
                            list.addAll(complex.getSubPitches());
                        }
                    }
                }
                if (listener != null) listener.onLoaded(list);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (listener != null) listener.onLoaded(new ArrayList<>());
            }
        });
    }
}
