package fpoly.duan1.sporthub_new.helper;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Build;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.ImageViewCompat;

import fpoly.duan1.sporthub_new.OwnerFinanceActivity;
import fpoly.duan1.sporthub_new.OwnerMainActivity;
import fpoly.duan1.sporthub_new.OwnerReviewActivity;
import fpoly.duan1.sporthub_new.OwnerScheduleActivity;
import fpoly.duan1.sporthub_new.OwnerStaffActivity;
import fpoly.duan1.sporthub_new.R;

public final class OwnerBottomNavHelper {

    public static final int TAB_NONE = -1;
    public static final int TAB_FACILITIES = 0;
    public static final int TAB_SCHEDULE = 1;
    public static final int TAB_STAFF = 2;
    public static final int TAB_FINANCE = 3;
    public static final int TAB_REVIEWS = 4;

    public interface ComplexNameProvider {
        String getComplexName();
    }

    private OwnerBottomNavHelper() {
    }

    public static void applyInsetsAndDisableTransitions(AppCompatActivity activity, int rootViewId) {
        disableActivityTransitions(activity);

        View rootView = activity.findViewById(rootViewId);
        if (rootView == null) return;

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);

            View navRoot = activity.findViewById(R.id.ownerBottomNavRoot);
            if (navRoot != null) {
                int topPad = dpToPx(activity, 4);
                int bottomPad = Math.max(dpToPx(activity, 4), systemBars.bottom);
                navRoot.setPadding(0, topPad, 0, bottomPad);
            }
            return insets;
        });
    }

    public static void disableActivityTransitions(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            activity.overrideActivityTransition(Activity.OVERRIDE_TRANSITION_OPEN, 0, 0);
            activity.overrideActivityTransition(Activity.OVERRIDE_TRANSITION_CLOSE, 0, 0);
        }
    }

    public static void startActivityNoAnim(Activity from, Intent intent) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
        from.startActivity(intent);
        from.overridePendingTransition(0, 0);
    }

    public static void finishNoAnim(Activity activity) {
        activity.finish();
        activity.overridePendingTransition(0, 0);
    }

    public static void setup(AppCompatActivity activity, int activeTab, String complexName) {
        setup(activity, activeTab, () -> complexName);
    }

    public static void setup(AppCompatActivity activity, int activeTab, ComplexNameProvider complexNameProvider) {
        View navFacilities = activity.findViewById(R.id.navOwnerFacilities);
        View navSchedule = activity.findViewById(R.id.navOwnerSchedule);
        View navStaff = activity.findViewById(R.id.navOwnerStaff);
        View navFinance = activity.findViewById(R.id.navOwnerFinance);
        View navReviews = activity.findViewById(R.id.navOwnerReviews);

        if (navFacilities == null) return;

        int activeColor = ContextCompat.getColor(activity, R.color.owner_lime_badge_text);
        int inactiveColor = ContextCompat.getColor(activity, R.color.owner_nav_inactive);

        applyTabState(
                activity.findViewById(R.id.navIndicatorFacilities),
                activity.findViewById(R.id.navIconFacilities),
                activity.findViewById(R.id.navLabelFacilities),
                activeTab == TAB_FACILITIES,
                activeColor,
                inactiveColor
        );
        applyTabState(
                activity.findViewById(R.id.navIndicatorSchedule),
                activity.findViewById(R.id.navIconSchedule),
                activity.findViewById(R.id.navLabelSchedule),
                activeTab == TAB_SCHEDULE,
                activeColor,
                inactiveColor
        );
        applyTabState(
                activity.findViewById(R.id.navIndicatorStaff),
                activity.findViewById(R.id.navIconStaff),
                activity.findViewById(R.id.navLabelStaff),
                activeTab == TAB_STAFF,
                activeColor,
                inactiveColor
        );
        applyTabState(
                activity.findViewById(R.id.navIndicatorFinance),
                activity.findViewById(R.id.navIconFinance),
                activity.findViewById(R.id.navLabelFinance),
                activeTab == TAB_FINANCE,
                activeColor,
                inactiveColor
        );
        applyTabState(
                activity.findViewById(R.id.navIndicatorReviews),
                activity.findViewById(R.id.navIconReviews),
                activity.findViewById(R.id.navLabelReviews),
                activeTab == TAB_REVIEWS,
                activeColor,
                inactiveColor
        );

        navFacilities.setOnClickListener(v -> {
            if (activity instanceof OwnerMainActivity) {
                return;
            }
            Intent intent = new Intent(activity, OwnerMainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivityNoAnim(activity, intent);
            finishNoAnim(activity);
        });

        if (navSchedule != null) {
            navSchedule.setOnClickListener(v -> navigateToTab(activity, activeTab, TAB_SCHEDULE, OwnerScheduleActivity.class, complexNameProvider));
        }
        if (navStaff != null) {
            navStaff.setOnClickListener(v -> navigateToTab(activity, activeTab, TAB_STAFF, OwnerStaffActivity.class, complexNameProvider));
        }
        if (navFinance != null) {
            navFinance.setOnClickListener(v -> navigateToTab(activity, activeTab, TAB_FINANCE, OwnerFinanceActivity.class, complexNameProvider));
        }
        if (navReviews != null) {
            navReviews.setOnClickListener(v -> navigateToTab(activity, activeTab, TAB_REVIEWS, OwnerReviewActivity.class, complexNameProvider));
        }
    }

    private static void navigateToTab(
            AppCompatActivity activity,
            int activeTab,
            int targetTab,
            Class<?> targetClass,
            ComplexNameProvider complexNameProvider
    ) {
        if (activeTab == targetTab) {
            return;
        }
        String rawName = complexNameProvider != null ? complexNameProvider.getComplexName() : null;
        String safeComplexName = (rawName == null || rawName.trim().isEmpty()) ? "Tất cả các sân" : rawName;

        Intent intent = new Intent(activity, targetClass);
        intent.putExtra("COMPLEX_NAME", safeComplexName);
        startActivityNoAnim(activity, intent);
        if (!(activity instanceof OwnerMainActivity)) {
            finishNoAnim(activity);
        }
    }

    private static void applyTabState(
            FrameLayout indicator,
            ImageView icon,
            TextView label,
            boolean isActive,
            int activeColor,
            int inactiveColor
    ) {
        if (indicator != null) {
            if (isActive) {
                indicator.setBackgroundResource(R.drawable.bg_owner_nav_active_indicator);
            } else {
                indicator.setBackground(null);
            }
        }
        if (icon != null) {
            ImageViewCompat.setImageTintList(icon, ColorStateList.valueOf(isActive ? activeColor : inactiveColor));
        }
        if (label != null) {
            label.setTextColor(isActive ? activeColor : inactiveColor);
            label.setTypeface(null, isActive ? Typeface.BOLD : Typeface.NORMAL);
        }
    }

    private static int dpToPx(Context context, int dp) {
        return Math.round(dp * context.getResources().getDisplayMetrics().density);
    }
}
