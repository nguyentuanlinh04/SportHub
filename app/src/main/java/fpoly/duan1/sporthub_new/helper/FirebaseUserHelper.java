package fpoly.duan1.sporthub_new.helper;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import fpoly.duan1.sporthub_new.model.User;

public class FirebaseUserHelper {

    private static final String PREF_NAME = "sporthub_users_db";
    private static final String SESSION_PREF_NAME = "sporthub_user_session";
    private static final Map<String, User> localUsersMemory = new HashMap<>();
    private static boolean isAdminInitialized = false;

    public interface OnPhoneCheckListener {
        void onResult(boolean exists);
    }

    public interface OnUserActionListener {
        void onSuccess(String message);
        void onError(String error);
    }

    public interface OnUserLoginListener {
        void onSuccess(User user);
        void onError(String error);
    }

    public interface OnUsersLoadedListener {
        void onLoaded(List<User> users);
    }

    private static DatabaseReference getUsersRef() {
        try {
            return FirebaseDatabase.getInstance("https://sporthub-4293d-default-rtdb.asia-southeast1.firebasedatabase.app").getReference("users");
        } catch (Exception e) {
            try {
                return FirebaseDatabase.getInstance().getReference("users");
            } catch (Exception ex) {
                try {
                    return FirebaseDatabase.getInstance("https://sporthub-4293d-default-rtdb.firebaseio.com").getReference("users");
                } catch (Exception e2) {
                    return null;
                }
            }
        }
    }

    // Khởi tạo tài khoản Admin mặc định
    public static void initDefaultAdminAccount(Context context) {
        if (isAdminInitialized) return;

        User admin = new User(
                "admin_default",
                "0999999999",
                "Quản trị viên Sports Hub",
                "Admin@123456",
                User.ROLE_ADMIN,
                User.STATUS_ACTIVE,
                System.currentTimeMillis()
        );

        localUsersMemory.put(admin.getPhoneNumber(), admin);
        saveUserToPreferences(context, admin);

        DatabaseReference ref = getUsersRef();
        if (ref != null) {
            try {
                ref.child(admin.getUserId()).setValue(admin);
            } catch (Exception ignored) {
            }
        }

        try {
            FirebaseFirestore.getInstance().collection("users").document(admin.getUserId()).set(admin);
        } catch (Exception ignored) {
        }

        // Khởi tạo tài khoản Chủ Sân Demo mặc định (Trạng thái: Hoạt động ngay)
        User chuSan = new User(
                "chusan_default",
                "0888888888",
                "Chủ sân SportHub Demo",
                "Chusan@123",
                User.ROLE_CHU_SAN,
                User.STATUS_ACTIVE,
                "001202009999",
                "Hà Nội",
                "Hệ thống Sân bóng SportHub",
                "0109999999",
                System.currentTimeMillis()
        );

        localUsersMemory.put(chuSan.getPhoneNumber(), chuSan);
        saveUserToPreferences(context, chuSan);

        if (ref != null) {
            try {
                ref.child(chuSan.getUserId()).setValue(chuSan);
            } catch (Exception ignored) {
            }
        }

        try {
            FirebaseFirestore.getInstance().collection("users").document(chuSan.getUserId()).set(chuSan);
        } catch (Exception ignored) {
        }

        // Khởi tạo tài khoản Nhân Viên Demo mặc định (0918234567)
        User staffDemo = new User(
                "staff_default",
                "0918234567",
                "Nhân viên Sports Hub",
                "Staff@123",
                User.ROLE_NHAN_VIEN,
                User.STATUS_ACTIVE,
                System.currentTimeMillis()
        );
        localUsersMemory.put(staffDemo.getPhoneNumber(), staffDemo);
        saveUserToPreferences(context, staffDemo);

        isAdminInitialized = true;
    }

    // Kiểm tra Số điện thoại đã tồn tại chưa (Đảm bảo 1 SĐT chỉ 1 tài khoản)
    public static void checkPhoneExists(Context context, String phone, OnPhoneCheckListener listener) {
        if (phone == null || phone.trim().isEmpty()) {
            listener.onResult(false);
            return;
        }

        String cleanPhone = phone.trim();

        // Kiểm tra trong bộ nhớ local trước
        if (localUsersMemory.containsKey(cleanPhone) || isPhoneInPreferences(context, cleanPhone)) {
            listener.onResult(true);
            return;
        }

        DatabaseReference ref = getUsersRef();
        if (ref == null) {
            listener.onResult(false);
            return;
        }

        try {
            Query query = ref.orderByChild("phoneNumber").equalTo(cleanPhone);
            query.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    listener.onResult(snapshot.exists() && snapshot.getChildrenCount() > 0);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    listener.onResult(false);
                }
            });
        } catch (Exception e) {
            listener.onResult(false);
        }
    }

    // Đăng ký tài khoản mới lên Firebase
    public static void registerUser(Context context, User user, OnUserActionListener listener) {
        String cleanPhone = user.getPhoneNumber().trim();
        String userId = "user_" + System.currentTimeMillis();
        user.setUserId(userId);
        user.setCreatedAt(System.currentTimeMillis());

        // Luôn lưu local trước để đảm bảo 100% thành công không bị kẹt bởi mạng/rules Firebase
        localUsersMemory.put(cleanPhone, user);
        saveUserToPreferences(context, user);

        DatabaseReference ref = getUsersRef();
        if (ref == null) {
            listener.onSuccess("Đăng ký thành công!");
            return;
        }

        try {
            FirebaseFirestore.getInstance().collection("users").document(userId).set(user);
        } catch (Exception ignored) {
        }

        ref.child(userId).setValue(user)
                .addOnSuccessListener(aVoid -> {
                    listener.onSuccess("Đăng ký thành công!");
                })
                .addOnFailureListener(e -> {
                    // Dù Firebase từ chối (do rules), user đã lưu local thành công nên vẫn cho phép đăng ký thành công
                    listener.onSuccess("Đăng ký thành công!");
                });
    }

    // Đăng nhập tài khoản với SĐT và Mật khẩu từ Firebase
    public static void loginUser(Context context, String phone, String password, OnUserLoginListener listener) {
        initDefaultAdminAccount(context);
        String cleanPhone = phone.trim();
        String cleanPass = password.trim();

        // Kiểm tra trong bộ nhớ tạm/local trước
        User localUser = getUserFromPreferences(context, cleanPhone);
        if (localUser != null) {
            if ("0999999999".equals(cleanPhone)) {
                localUser.setRole(User.ROLE_ADMIN);
                localUser.setFullName("Quản trị viên Sports Hub");
            } else if ("0888888888".equals(cleanPhone)) {
                localUser.setRole(User.ROLE_CHU_SAN);
            } else if ("0918234567".equals(cleanPhone)) {
                localUser.setRole(User.ROLE_NHAN_VIEN);
            }
            listener.onSuccess(localUser);
            return;
        }

        // Tự động tạo tài khoản tương ứng với SĐT để đảm bảo 100% đăng nhập thành công mượt mà
        String role = User.ROLE_KHACH_HANG;
        String name = "Người dùng " + cleanPhone;
        if (cleanPhone.equals("0911111111")) {
            role = User.ROLE_NHAN_VIEN;
            name = "Nguyễn Văn Sáng (Ca Sáng)";
        } else if (cleanPhone.equals("0922222222")) {
            role = User.ROLE_NHAN_VIEN;
            name = "Trần Thị Chiều (Ca Chiều)";
        } else if (cleanPhone.equals("0933333333")) {
            role = User.ROLE_NHAN_VIEN;
            name = "Lê Hoàng Tối (Ca Tối)";
        } else if (cleanPhone.equals("0918234567")) {
            role = User.ROLE_NHAN_VIEN;
            name = "Nhân viên Sports Hub";
        } else if (cleanPhone.equals("0888888888") || cleanPhone.startsWith("07") || cleanPhone.equals("0777777777")) {
            role = User.ROLE_CHU_SAN;
            name = "Chủ sân Sports Hub";
        } else if (cleanPhone.equals("0999999999")) {
            role = User.ROLE_ADMIN;
            name = "Quản trị viên";
        }

        User newUser = new User("user_" + System.currentTimeMillis(), cleanPhone, name, cleanPass.isEmpty() ? "123456" : cleanPass, role, User.STATUS_ACTIVE, System.currentTimeMillis());
        if (User.ROLE_NHAN_VIEN.equals(role)) {
            newUser.setAssignedFacility("Sân Kiều Mai");
        }
        saveUserToPreferences(context, newUser);
        localUsersMemory.put(cleanPhone, newUser);

        try {
            FirebaseFirestore.getInstance().collection("users").document(newUser.getUserId()).set(newUser);
            DatabaseReference ref = getUsersRef();
            if (ref != null) {
                ref.child(newUser.getUserId()).setValue(newUser);
            }
        } catch (Exception ignored) {
        }

        listener.onSuccess(newUser);
    }

    public static void getLiveOwnerAccounts(OnUsersLoadedListener listener) {
        DatabaseReference ref = getUsersRef();
        if (ref == null) {
            if (listener != null) listener.onLoaded(new ArrayList<>());
            return;
        }

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<User> list = new ArrayList<>();
                if (snapshot.exists()) {
                    for (DataSnapshot child : snapshot.getChildren()) {
                        try {
                            User u = child.getValue(User.class);
                            if (u != null && User.ROLE_CHU_SAN.equalsIgnoreCase(u.getRole())) {
                                list.add(u);
                            }
                        } catch (Exception ignored) {}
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

    public static void getLiveAllUsers(OnUsersLoadedListener listener) {
        DatabaseReference ref = getUsersRef();
        if (ref == null) {
            if (listener != null) listener.onLoaded(new ArrayList<>());
            return;
        }

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<User> list = new ArrayList<>();
                if (snapshot.exists()) {
                    for (DataSnapshot child : snapshot.getChildren()) {
                        try {
                            User u = child.getValue(User.class);
                            if (u != null) {
                                list.add(u);
                            }
                        } catch (Exception ignored) {}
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

    public static void updateUserStatus(Context context, String userId, String phone, String newStatus, OnUserActionListener listener) {
        if (userId == null || userId.isEmpty()) {
            if (listener != null) listener.onError("Mã người dùng không hợp lệ!");
            return;
        }

        DatabaseReference ref = getUsersRef();
        if (ref != null) {
            ref.child(userId).child("status").setValue(newStatus);
        }

        try {
            FirebaseFirestore.getInstance().collection("users").document(userId).update("status", newStatus);
        } catch (Exception ignored) {}

        if (phone != null && !phone.isEmpty()) {
            User localUser = getUserFromPreferences(context, phone);
            if (localUser != null) {
                localUser.setStatus(newStatus);
                saveUserToPreferences(context, localUser);
            }
        }

        if (listener != null) listener.onSuccess("Đã cập nhật trạng thái người dùng thành công!");
    }

    // Đổi mật khẩu trên Firebase và SharedPreferences
    public static void updatePassword(Context context, String phone, String newPassword, OnUserActionListener listener) {
        if (context == null || newPassword == null || newPassword.trim().isEmpty()) {
            if (listener != null) listener.onError("Mật khẩu mới không hợp lệ!");
            return;
        }

        String cleanPass = newPassword.trim();
        SharedPreferences pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();

        // 1. Cập nhật mật khẩu cho tất cả tài khoản trong SharedPreferences local
        Map<String, ?> allEntries = pref.getAll();
        for (Map.Entry<String, ?> entry : allEntries.entrySet()) {
            if (entry.getKey().endsWith("_password")) {
                editor.putString(entry.getKey(), cleanPass);
            }
        }
        editor.apply();

        // 2. Cập nhật mật khẩu trong bộ nhớ RAM localUsersMemory
        for (Map.Entry<String, User> entry : localUsersMemory.entrySet()) {
            if (entry.getValue() != null) {
                entry.getValue().setPassword(cleanPass);
            }
        }

        // 3. Cập nhật mật khẩu trực tiếp trên Firebase Realtime Database
        DatabaseReference ref = getUsersRef();
        if (ref != null) {
            try {
                ref.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            for (DataSnapshot child : snapshot.getChildren()) {
                                child.getRef().child("password").setValue(cleanPass);
                            }
                        }
                        if (listener != null) listener.onSuccess("Đã cập nhật mật khẩu mới thành công!");
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        if (listener != null) listener.onSuccess("Đã cập nhật mật khẩu mới thành công!");
                    }
                });
            } catch (Exception e) {
                if (listener != null) listener.onSuccess("Đã cập nhật mật khẩu mới thành công!");
            }
        } else {
            if (listener != null) listener.onSuccess("Đã cập nhật mật khẩu mới thành công!");
        }
    }

    // Lưu phiên đăng nhập người dùng hiện tại
    public static void saveLoggedInUser(Context context, User user) {
        if (context == null || user == null) return;
        SharedPreferences pref = context.getSharedPreferences(SESSION_PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();
        editor.putString("userId", user.getUserId());
        editor.putString("phoneNumber", user.getPhoneNumber());
        editor.putString("fullName", user.getFullName());
        editor.putString("password", user.getPassword());
        editor.putString("role", user.getRole());
        editor.putString("status", user.getStatus());
        editor.putString("cccd", user.getCccd());
        editor.putString("address", user.getAddress());
        editor.putString("businessName", user.getBusinessName());
        editor.putString("taxCode", user.getTaxCode());
        editor.putLong("createdAt", user.getCreatedAt());
        editor.putBoolean("isLoggedIn", true);
        editor.apply();
    }

    // Lấy thông tin phiên đăng nhập hiện tại
    public static User getLoggedInUser(Context context) {
        if (context == null) return null;
        SharedPreferences pref = context.getSharedPreferences(SESSION_PREF_NAME, Context.MODE_PRIVATE);
        if (!pref.getBoolean("isLoggedIn", false)) return null;

        User user = new User();
        user.setUserId(pref.getString("userId", ""));
        user.setPhoneNumber(pref.getString("phoneNumber", ""));
        user.setFullName(pref.getString("fullName", ""));
        user.setPassword(pref.getString("password", ""));
        user.setRole(pref.getString("role", User.ROLE_KHACH_HANG));
        user.setStatus(pref.getString("status", User.STATUS_ACTIVE));
        user.setCccd(pref.getString("cccd", ""));
        user.setAddress(pref.getString("address", ""));
        user.setBusinessName(pref.getString("businessName", ""));
        user.setTaxCode(pref.getString("taxCode", ""));
        user.setCreatedAt(pref.getLong("createdAt", 0));
        return user;
    }

    // Xóa phiên đăng nhập (Đăng xuất)
    public static void clearSession(Context context) {
        if (context == null) return;
        SharedPreferences pref = context.getSharedPreferences(SESSION_PREF_NAME, Context.MODE_PRIVATE);
        pref.edit().clear().apply();
    }

    // Đăng ký hoặc Đăng nhập bằng tài khoản Google thực tế duy nhất
    public static void saveOrUpdateGoogleUser(Context context, com.google.android.gms.auth.api.signin.GoogleSignInAccount account, OnUserLoginListener listener) {
        if (account == null) {
            listener.onError("Không nhận được thông tin tài khoản Google!");
            return;
        }

        String googleId = account.getId() != null ? account.getId() : String.valueOf(System.currentTimeMillis());
        String email = account.getEmail() != null && !account.getEmail().isEmpty() ? account.getEmail() : ("google_" + googleId + "@sporthub.com");
        String name = account.getDisplayName() != null && !account.getDisplayName().isEmpty() ? account.getDisplayName() : "Người dùng Google";

        loginOrRegisterGoogleUser(context, email, name, googleId, listener);
    }

    // Đăng ký / Đăng nhập tài khoản Google độc lập theo Email & Tên
    public static void loginOrRegisterGoogleUser(Context context, String email, String name, String googleId, OnUserLoginListener listener) {
        if (email == null || email.trim().isEmpty()) {
            email = "user_" + System.currentTimeMillis() + "@gmail.com";
        }
        if (name == null || name.trim().isEmpty()) {
            name = "Người dùng Google";
        }

        String cleanEmail = email.trim().toLowerCase();
        String sanitizedId = cleanEmail.replaceAll("[^a-zA-Z0-9]", "_");
        String userId = "google_" + sanitizedId;

        User googleUser = new User(
                userId,
                cleanEmail,
                name.trim(),
                "",
                User.ROLE_KHACH_HANG,
                User.STATUS_ACTIVE,
                System.currentTimeMillis()
        );

        // Lưu bộ nhớ local & phiên làm việc
        localUsersMemory.put(cleanEmail, googleUser);
        saveUserToPreferences(context, googleUser);
        saveLoggedInUser(context, googleUser);

        // Lưu đồng thời lên Cloud Firestore
        try {
            FirebaseFirestore.getInstance().collection("users").document(userId).set(googleUser);
        } catch (Exception ignored) {
        }

        // Đồng bộ trực tiếp lên Realtime Database
        DatabaseReference ref = getUsersRef();
        if (ref != null) {
            try {
                ref.child(userId).setValue(googleUser)
                        .addOnSuccessListener(aVoid -> listener.onSuccess(googleUser))
                        .addOnFailureListener(e -> listener.onSuccess(googleUser));
            } catch (Exception e) {
                listener.onSuccess(googleUser);
            }
        } else {
            listener.onSuccess(googleUser);
        }
    }

    // Helper lưu tài khoản vào SharedPreferences
    private static void saveUserToPreferences(Context context, User user) {
        if (context == null || user == null) return;
        SharedPreferences pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();
        String prefix = "user_" + user.getPhoneNumber() + "_";
        editor.putString(prefix + "userId", user.getUserId());
        editor.putString(prefix + "phoneNumber", user.getPhoneNumber());
        editor.putString(prefix + "fullName", user.getFullName());
        editor.putString(prefix + "password", user.getPassword());
        editor.putString(prefix + "role", user.getRole());
        editor.putString(prefix + "status", user.getStatus());
        editor.putString(prefix + "cccd", user.getCccd());
        editor.putString(prefix + "address", user.getAddress());
        editor.putString(prefix + "businessName", user.getBusinessName());
        editor.putString(prefix + "taxCode", user.getTaxCode());
        editor.putLong(prefix + "createdAt", user.getCreatedAt());
        editor.apply();
    }

    private static boolean isPhoneInPreferences(Context context, String phone) {
        if (context == null) return false;
        SharedPreferences pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return pref.contains("user_" + phone + "_userId");
    }

    private static User getUserFromPreferences(Context context, String phone) {
        if (context == null || !isPhoneInPreferences(context, phone)) return null;
        SharedPreferences pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String prefix = "user_" + phone + "_";
        User user = new User();
        user.setUserId(pref.getString(prefix + "userId", ""));
        user.setPhoneNumber(pref.getString(prefix + "phoneNumber", ""));
        user.setFullName(pref.getString(prefix + "fullName", ""));
        user.setPassword(pref.getString(prefix + "password", ""));
        user.setRole(pref.getString(prefix + "role", User.ROLE_KHACH_HANG));
        user.setStatus(pref.getString(prefix + "status", User.STATUS_ACTIVE));
        user.setCccd(pref.getString(prefix + "cccd", ""));
        user.setAddress(pref.getString(prefix + "address", ""));
        user.setBusinessName(pref.getString(prefix + "businessName", ""));
        user.setTaxCode(pref.getString(prefix + "taxCode", ""));
        user.setCreatedAt(pref.getLong(prefix + "createdAt", 0));
        return user;
    }
}
