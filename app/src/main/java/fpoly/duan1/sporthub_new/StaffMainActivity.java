package fpoly.duan1.sporthub_new;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class StaffMainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_staff_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_staff), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        bottomNavigationView = findViewById(R.id.bottom_navigation);

        if (bottomNavigationView != null) {
            bottomNavigationView.setOnItemSelectedListener(item -> {
                Fragment fragment = null;
                int itemId = item.getItemId();
                if (itemId == R.id.nav_home) {
                    fragment = new StaffHomeFragment();
                } else if (itemId == R.id.nav_schedule) {
                    fragment = new StaffScheduleFragment();
                } else if (itemId == R.id.nav_qr) {
                    fragment = new StaffQrFragment();
                } else if (itemId == R.id.nav_shift) {
                    fragment = new StaffShiftFragment();
                } else if (itemId == R.id.nav_account) {
                    fragment = new StaffAccountFragment();
                }

                if (fragment != null) {
                    loadFragment(fragment);
                    return true;
                }
                return false;
            });
        }

        int targetTab = getIntent().getIntExtra("TARGET_TAB", -1);
        if (targetTab != -1 && bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(targetTab);
        } else if (savedInstanceState == null) {
            loadFragment(new StaffHomeFragment());
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        int targetTab = intent.getIntExtra("TARGET_TAB", -1);
        if (targetTab != -1 && bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(targetTab);
        }
    }

    public void loadFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.fragment_container, fragment);
        fragmentTransaction.commit();
    }

    public void updateBottomNavSelection(int menuId) {
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(menuId);
        }
    }
}
