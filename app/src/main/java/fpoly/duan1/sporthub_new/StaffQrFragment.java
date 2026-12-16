package fpoly.duan1.sporthub_new;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.zxing.ResultPoint;
import com.journeyapps.barcodescanner.BarcodeCallback;
import com.journeyapps.barcodescanner.BarcodeResult;
import com.journeyapps.barcodescanner.DecoratedBarcodeView;

import java.util.List;

import fpoly.duan1.sporthub_new.helper.FirebaseBookingHelper;
import fpoly.duan1.sporthub_new.helper.StaffDataStore;
import fpoly.duan1.sporthub_new.model.BookingOrder;

public class StaffQrFragment extends Fragment {

    private DecoratedBarcodeView barcodeScannerView;
    private LinearLayout layoutRecentScansContainer;
    private boolean isTorchOn = false;

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    startScanner();
                } else if (isAdded()) {
                    Toast.makeText(requireContext(), "Bạn cần cấp quyền Camera để quét mã QR", Toast.LENGTH_LONG).show();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_staff_qr, container, false);

        barcodeScannerView = view.findViewById(R.id.barcodeScannerView);
        if (barcodeScannerView != null) {
            barcodeScannerView.setStatusText("");
        }
        layoutRecentScansContainer = view.findViewById(R.id.layout_recent_scans_container);

        // Torch toggle
        FrameLayout btnTorch = view.findViewById(R.id.btn_torch_toggle);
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
                if (isTorchOn) {
                    btnTorch.setBackgroundColor(0xFF3B82F6);
                    Toast.makeText(getContext(), "Đã bật đèn pin", Toast.LENGTH_SHORT).show();
                } else {
                    btnTorch.setBackgroundResource(R.drawable.bg_torch_btn);
                    Toast.makeText(getContext(), "Đã tắt đèn pin", Toast.LENGTH_SHORT).show();
                }
            });
        }

        // Tabs
        TextView tabScanQr = view.findViewById(R.id.tab_scan_qr);
        TextView tabEnterCode = view.findViewById(R.id.tab_enter_code);

        if (tabScanQr != null && tabEnterCode != null) {
            tabScanQr.setOnClickListener(v -> {
                tabScanQr.setBackgroundResource(R.drawable.bg_qr_tab_active);
                tabScanQr.setTextColor(0xFF0C4A2B);
                tabEnterCode.setBackground(null);
                tabEnterCode.setTextColor(0xFF4B5563);
                checkCameraPermission();
            });

            tabEnterCode.setOnClickListener(v -> {
                tabEnterCode.setBackgroundResource(R.drawable.bg_qr_tab_active);
                tabEnterCode.setTextColor(0xFF0C4A2B);
                tabScanQr.setBackground(null);
                tabScanQr.setTextColor(0xFF4B5563);

                // Show enter code dialog
                EditText input = new EditText(requireContext());
                input.setHint("Ví dụ: SH-1108-0152");
                input.setPadding(40, 30, 40, 30);

                new AlertDialog.Builder(requireContext())
                        .setTitle("Nhập mã đặt sân thủ công")
                        .setView(input)
                        .setPositiveButton("Xác nhận", (dialog, which) -> {
                            String code = FirebaseBookingHelper.cleanQrCode(input.getText().toString().trim());
                            if (!code.isEmpty()) {
                                BookingOrder order = StaffDataStore.getOrderByCode(code);
                                String name = order != null ? order.getCustomerName() : "Khách hàng";
                                String court = order != null ? order.getCourt() + " · Check-in thủ công" : "Sân con · Check-in thủ công";
                                StaffDataStore.addRecentScan(code, name, court, true);
                                renderRecentScans();

                                Toast.makeText(getContext(), "Đã tìm thấy đơn " + code + ". Đang chuyển tới chi tiết...", Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(getActivity(), OrderDetailsActivity.class);
                                intent.putExtra("EXTRA_ORDER_CODE", code);
                                startActivity(intent);
                            } else {
                                Toast.makeText(getContext(), "Vui lòng nhập mã hợp lệ", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("Hủy", (dialog, which) -> {
                            tabScanQr.performClick();
                        })
                        .show();
            });
        }

        renderRecentScans();
        return view;
    }

    private void renderRecentScans() {
        if (layoutRecentScansContainer == null || getContext() == null) return;
        layoutRecentScansContainer.removeAllViews();

        List<StaffDataStore.RecentScanItem> recentItems = StaffDataStore.getRecentScans();
        LayoutInflater inflater = LayoutInflater.from(getContext());

        for (StaffDataStore.RecentScanItem item : recentItems) {
            View cardView = inflater.inflate(R.layout.item_recent_scan_card, layoutRecentScansContainer, false);

            ImageView ivStatusIcon = cardView.findViewById(R.id.ivRecentStatusIcon);
            TextView tvTitle = cardView.findViewById(R.id.tvRecentTitle);
            TextView tvSubTitle = cardView.findViewById(R.id.tvRecentSubtitle);
            TextView tvTime = cardView.findViewById(R.id.tvRecentTime);

            if (tvTitle != null) {
                tvTitle.setText(item.orderCode + " · " + item.customerName);
            }
            if (tvSubTitle != null) {
                tvSubTitle.setText(item.details);
            }
            if (tvTime != null) {
                tvTime.setText(item.scanTime);
            }
            if (ivStatusIcon != null) {
                ivStatusIcon.setImageResource(item.isValid ? R.drawable.ic_check_circle : R.drawable.ic_cancel_circle_red);
            }

            cardView.setOnClickListener(v -> {
                if (item.isValid) {
                    Intent intent = new Intent(getActivity(), OrderDetailsActivity.class);
                    intent.putExtra("EXTRA_ORDER_CODE", item.orderCode);
                    startActivity(intent);
                } else {
                    new AlertDialog.Builder(requireContext())
                            .setTitle("Chi tiết mã không hợp lệ")
                            .setMessage("Mã này được cấp bởi hệ thống Sân bóng Mai Dịch. Vui lòng hướng dẫn khách hàng kiểm tra lại đúng cơ sở đã đặt.")
                            .setPositiveButton("Đã hiểu", null)
                            .show();
                }
            });

            layoutRecentScansContainer.addView(cardView);
        }
    }

    private void checkCameraPermission() {
        if (getContext() == null) return;
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startScanner();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void startScanner() {
        if (barcodeScannerView != null) {
            barcodeScannerView.resume();
            barcodeScannerView.decodeContinuous(new BarcodeCallback() {
                @Override
                public void barcodeResult(BarcodeResult result) {
                    if (result.getText() != null && isAdded()) {
                        barcodeScannerView.pause();
                        String code = FirebaseBookingHelper.cleanQrCode(result.getText());

                        BookingOrder order = StaffDataStore.getOrderByCode(code);
                        String name = order != null ? order.getCustomerName() : "Khách hàng";
                        String court = order != null ? order.getCourt() + " · Check-in thành công" : "Sân con · Check-in thành công";
                        StaffDataStore.addRecentScan(code, name, court, true);
                        renderRecentScans();

                        Toast.makeText(getContext(), "Đã quét thành công mã QR: " + code, Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(getActivity(), OrderDetailsActivity.class);
                        intent.putExtra("EXTRA_ORDER_CODE", code);
                        startActivity(intent);
                    }
                }

                @Override
                public void possibleResultPoints(List<ResultPoint> resultPoints) {}
            });
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        renderRecentScans();
        checkCameraPermission();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (barcodeScannerView != null) {
            barcodeScannerView.pause();
        }
    }
}
