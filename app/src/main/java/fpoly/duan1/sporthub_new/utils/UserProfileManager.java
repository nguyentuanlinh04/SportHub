package fpoly.duan1.sporthub_new.utils;

import android.content.Context;
import android.content.SharedPreferences;

import fpoly.duan1.sporthub_new.helper.FirebaseUserHelper;
import fpoly.duan1.sporthub_new.model.User;

public class UserProfileManager {

    private static final String PREF_NAME_BASE = "sporthub_user_profile_pref_";
    private static final String KEY_NAME = "user_full_name";
    private static final String KEY_PHONE = "user_phone_number";
    private static final String KEY_ADDRESS = "user_address";
    private static final String KEY_EMAIL = "user_email";
    private static final String KEY_TEAM_NAME = "user_team_name";

    private static UserProfileManager instance;

    private UserProfileManager() {}

    public static synchronized UserProfileManager getInstance() {
        if (instance == null) {
            instance = new UserProfileManager();
        }
        return instance;
    }

    private SharedPreferences getPrefs(Context context) {
        User user = FirebaseUserHelper.getLoggedInUser(context);
        String phone = (user != null && user.getPhoneNumber() != null && !user.getPhoneNumber().isEmpty()) ? user.getPhoneNumber().replaceAll("[^a-zA-Z0-9]", "") : "default_user";
        return context.getSharedPreferences(PREF_NAME_BASE + phone, Context.MODE_PRIVATE);
    }

    public String getFullName(Context context) {
        User user = FirebaseUserHelper.getLoggedInUser(context);
        String defaultName = (user != null && user.getFullName() != null && !user.getFullName().isEmpty()) ? user.getFullName() : "Khách hàng";
        return getPrefs(context).getString(KEY_NAME, defaultName);
    }

    public String getPhoneNumber(Context context) {
        User user = FirebaseUserHelper.getLoggedInUser(context);
        String defaultPhone = (user != null && user.getPhoneNumber() != null && !user.getPhoneNumber().isEmpty()) ? user.getPhoneNumber() : "+84 912 345 678";
        return getPrefs(context).getString(KEY_PHONE, defaultPhone);
    }

    public String getAddress(Context context) {
        User user = FirebaseUserHelper.getLoggedInUser(context);
        String defaultAddress = (user != null && user.getAddress() != null && !user.getAddress().isEmpty()) ? user.getAddress() : "Cầu Giấy, Hà Nội";
        return getPrefs(context).getString(KEY_ADDRESS, defaultAddress);
    }

    public String getEmail(Context context) {
        return getPrefs(context).getString(KEY_EMAIL, "khachhang@sporthub.com");
    }

    public String getTeamName(Context context) {
        return getPrefs(context).getString(KEY_TEAM_NAME, "FC Thăng Long");
    }

    public void updateProfile(Context context, String name, String phone, String address, String email) {
        updateProfile(context, name, phone, address, email, getTeamName(context));
    }

    public void updateProfile(Context context, String name, String phone, String address, String email, String teamName) {
        SharedPreferences.Editor editor = getPrefs(context).edit();
        editor.putString(KEY_NAME, name);
        editor.putString(KEY_PHONE, phone);
        editor.putString(KEY_ADDRESS, address);
        editor.putString(KEY_EMAIL, email);
        editor.putString(KEY_TEAM_NAME, teamName);
        editor.apply();
    }
}
