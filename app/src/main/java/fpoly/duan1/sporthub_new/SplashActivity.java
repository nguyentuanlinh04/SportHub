package fpoly.duan1.sporthub_new;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

@SuppressLint("CustomSplashScreen")
public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainSplash), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Khởi tạo sẵn tài khoản Admin mặc định trên Firebase
        fpoly.duan1.sporthub_new.helper.FirebaseUserHelper.initDefaultAdminAccount(this);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            fpoly.duan1.sporthub_new.model.User currentUser = fpoly.duan1.sporthub_new.helper.FirebaseUserHelper.getLoggedInUser(this);
            if (currentUser != null) {
                String role = currentUser.getRole();
                Intent intent;
                if (fpoly.duan1.sporthub_new.model.User.ROLE_ADMIN.equals(role)) {
                    intent = new Intent(SplashActivity.this, AdminMainActivity.class);
                } else if (fpoly.duan1.sporthub_new.model.User.ROLE_CHU_SAN.equals(role)) {
                    intent = new Intent(SplashActivity.this, OwnerMainActivity.class);
                } else if (fpoly.duan1.sporthub_new.model.User.ROLE_NHAN_VIEN.equals(role)) {
                    intent = new Intent(SplashActivity.this, StaffMainActivity.class);
                } else {
                    intent = new Intent(SplashActivity.this, MainActivity.class);
                }
                intent.putExtra("LOGGED_IN_USER", currentUser);
                startActivity(intent);
            } else {
                Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
                startActivity(intent);
            }
            finish();
        }, 3000);
    }
}
