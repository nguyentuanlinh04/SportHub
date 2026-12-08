package fpoly.duan1.sporthub_new;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

import fpoly.duan1.sporthub_new.helper.StaffDataStore;
import fpoly.duan1.sporthub_new.model.BookingOrder;

public class OrderSuccessActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_order_success);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainOrderSuccess), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Bind dynamic order data
        String orderCode = getIntent().getStringExtra("EXTRA_ORDER_CODE");
        BookingOrder order = orderCode != null ? StaffDataStore.getOrderByCode(orderCode) : StaffDataStore.getLatestCreatedOrder();

        if (order != null) {
            TextView tvOrderCode = findViewById(R.id.tvOrderCode);
            if (tvOrderCode != null) {
                tvOrderCode.setText(order.getOrderCode());
            }

            TextView tvCustomerDetail = findViewById(R.id.tvCustomerDetail);
            if (tvCustomerDetail != null) {
                tvCustomerDetail.setText(order.getCustomerName() + " · " + order.getCustomerPhone());
            }

            TextView tvCourtDetail = findViewById(R.id.tvCourtDetail);
            if (tvCourtDetail != null) {
                tvCourtDetail.setText(order.getCourt());
            }

            TextView tvTimeDetail = findViewById(R.id.tvTimeDetail);
            if (tvTimeDetail != null) {
                String datePrefix = order.getDate() != null && !order.getDate().isEmpty() ? "CN " + order.getDate() + " · " : "";
                tvTimeDetail.setText(datePrefix + order.getTimeSlot());
            }

            TextView tvPriceDetail = findViewById(R.id.tvPriceDetail);
            if (tvPriceDetail != null) {
                tvPriceDetail.setText(String.format(Locale.GERMANY, "%,dđ", order.getPrice()));
            }

            TextView tvSuccessNotice = findViewById(R.id.tvSuccessNotice);
            if (tvSuccessNotice != null) {
                tvSuccessNotice.setText("Lịch hôm nay đã cập nhật. Khung " + order.getTimeSlot() + " " + order.getCourt() + " hiện đã có khách.");
            }
        }

        Button btnViewScheduleToday = findViewById(R.id.btnViewScheduleToday);
        if (btnViewScheduleToday != null) {
            btnViewScheduleToday.setOnClickListener(v -> {
                Intent intent = new Intent(OrderSuccessActivity.this, StaffMainActivity.class);
                intent.putExtra("TARGET_TAB", R.id.nav_schedule);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            });
        }

        Button btnAddService = findViewById(R.id.btnAddService);
        if (btnAddService != null) {
            btnAddService.setOnClickListener(v -> {
                Intent intent = new Intent(OrderSuccessActivity.this, IncidentalServicesActivity.class);
                startActivity(intent);
                finish();
            });
        }

        Button btnCreateAnother = findViewById(R.id.btnCreateAnother);
        if (btnCreateAnother != null) {
            btnCreateAnother.setOnClickListener(v -> {
                Intent intent = new Intent(OrderSuccessActivity.this, CreateOrderActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }
}
