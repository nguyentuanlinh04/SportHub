package fpoly.duan1.sporthub_new;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.zxing.ResultPoint;
import com.journeyapps.barcodescanner.BarcodeCallback;
import com.journeyapps.barcodescanner.BarcodeResult;
import com.journeyapps.barcodescanner.DecoratedBarcodeView;

import java.util.List;

import fpoly.duan1.sporthub_new.helper.StaffDataStore;

public class CheckInScannerActivity extends AppCompatActivity {

    private static final int CAMERA_PERMISSION_REQUEST = 101;
    private DecoratedBarcodeView barcodeScannerView;
    private boolean isTorchOn = false;
    private ImageView ivTorch;
    private EditText edtCheckInCode;
    private TextView tvOrderTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_check_in_scanner);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainCheckInScanner), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        barcodeScannerView = findViewById(R.id.barcodeScannerView);
        if (barcodeScannerView != null) {
            barcodeScannerView.setStatusText("");
        }
        tvOrderTitle = findViewById(R.id.tvOrderTitle);

        View btnClose = findViewById(R.id.btnClose);
        if (btnClose != null) {
            btnClose.setOnClickListener(v -> finish());
        }

        ivTorch = findViewById(R.id.ivTorch);
        View btnTorch = findViewById(R.id.btnTorch);
        if (btnTorch != null) {
            btnTorch.setOnClickListener(v -> {
                isTorchOn = !isTorchOn;
                if (barcodeScannerView != null) {
                    if (isTorchOn) {
                        barcodeScannerView.setTorchOn();
                    } else {
                        barcodeScannerView.setTorchOff();
                    }
                }
                if (ivTorch != null) {
                    ivTorch.setColorFilter(isTorchOn ? Color.parseColor("#F59E0B") : Color.parseColor("#111827"));
                }
                Toast.makeText(this, isTorchOn ? "Bật đèn flash" : "Tắt đèn flash", Toast.LENGTH_SHORT).show();
            });
        }

        View cardOrderCheckIn = findViewById(R.id.cardOrderCheckIn);
        if (cardOrderCheckIn != null) {
            cardOrderCheckIn.setOnClickListener(v -> {
                String code = edtCheckInCode != null ? edtCheckInCode.getText().toString().trim() : "";
                Intent intent = new Intent(CheckInScannerActivity.this, OrderDetailsActivity.class);
                if (!code.isEmpty()) {
                    intent.putExtra("EXTRA_ORDER_CODE", code);
                }
                startActivity(intent);
            });
        }

        MaterialButton btnConfirmHandoverCourt = findViewById(R.id.btnConfirmHandoverCourt);
        if (btnConfirmHandoverCourt != null) {
            btnConfirmHandoverCourt.setOnClickListener(v -> {
                StaffDataStore.checkInOrder();
                Toast.makeText(this, "Đã xác nhận bàn giao sân thành công!", Toast.LENGTH_SHORT).show();
                String code = edtCheckInCode != null ? edtCheckInCode.getText().toString().trim() : "";
                Intent intent = new Intent(CheckInScannerActivity.this, OrderDetailsActivity.class);
                if (!code.isEmpty()) {
                    intent.putExtra("EXTRA_ORDER_CODE", code);
                }
                startActivity(intent);
                finish();
            });
        }

        edtCheckInCode = findViewById(R.id.edtCheckInCode);
        MaterialButton btnSearchCheckIn = findViewById(R.id.btnSearchCheckIn);
        if (btnSearchCheckIn != null) {
            btnSearchCheckIn.setOnClickListener(v -> {
                String code = edtCheckInCode != null ? edtCheckInCode.getText().toString().trim() : "";
                if (!code.isEmpty()) {
                    Toast.makeText(this, "Đã tra cứu mã: " + code, Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(CheckInScannerActivity.this, OrderDetailsActivity.class);
                    intent.putExtra("EXTRA_ORDER_CODE", code);
                    startActivity(intent);
                } else {
                    Toast.makeText(this, "Vui lòng nhập mã đặt sân", Toast.LENGTH_SHORT).show();
                }
            });
        }

        checkCameraPermission();
    }

    private void checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_REQUEST);
        } else {
            startScanner();
        }
    }

    private void startScanner() {
        if (barcodeScannerView != null) {
            barcodeScannerView.resume();
            barcodeScannerView.decodeContinuous(new BarcodeCallback() {
                @Override
                public void barcodeResult(BarcodeResult result) {
                    if (result.getText() != null) {
                        barcodeScannerView.pause();
                        String scannedCode = fpoly.duan1.sporthub_new.helper.FirebaseBookingHelper.cleanQrCode(result.getText());
                        Toast.makeText(CheckInScannerActivity.this, "Quét mã QR thành công: " + scannedCode + "\nĐang nạp chi tiết vé...", Toast.LENGTH_SHORT).show();
                        if (edtCheckInCode != null) {
                            edtCheckInCode.setText(scannedCode);
                        }
                        if (tvOrderTitle != null) {
                            tvOrderTitle.setText(scannedCode + " · Khách hàng");
                        }

                        // Cập nhật lịch sử quét gần đây & trạng thái "Đang đá" khi check-in bằng QR thành công
                        StaffDataStore.addRecentScan(scannedCode, "Khách hàng", "Sân con · Check-in thành công", true);
                        fpoly.duan1.sporthub_new.helper.FirebaseBookingHelper.updateBookingStatus(scannedCode, "Đang đá", 0, null);

                        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                            Intent intent = new Intent(CheckInScannerActivity.this, OrderDetailsActivity.class);
                            intent.putExtra("EXTRA_ORDER_CODE", scannedCode);
                            startActivity(intent);
                        }, 500);
                    }
                }

                @Override
                public void possibleResultPoints(List<ResultPoint> resultPoints) {}
            });
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startScanner();
            } else {
                Toast.makeText(this, "Bạn cần cấp quyền Camera để quét mã QR", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            if (barcodeScannerView != null) {
                barcodeScannerView.resume();
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (barcodeScannerView != null) {
            barcodeScannerView.pause();
        }
    }
}