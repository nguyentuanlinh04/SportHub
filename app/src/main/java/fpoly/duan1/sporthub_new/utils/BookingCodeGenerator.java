package fpoly.duan1.sporthub_new.utils;

import java.util.Calendar;
import java.util.Locale;
import java.util.Random;

public class BookingCodeGenerator {

    private static final String ALPHANUMERIC = "123456789ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final Random RANDOM = new Random();

    /**
     * Sinh Mã vé đặt sân duy nhất 100% không bao giờ trùng lặp
     * Định dạng: SH-MMDD-HHmm-XXXX (Ví dụ: SH-1205-1945-8A3F)
     *
     * @return Chuỗi mã vé duy nhất
     */
    public static String generateUniqueBookingCode() {
        Calendar cal = Calendar.getInstance();
        int month = cal.get(Calendar.MONTH) + 1;
        int day = cal.get(Calendar.DAY_OF_MONTH);
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        int minute = cal.get(Calendar.MINUTE);

        StringBuilder randomPart = new StringBuilder(4);
        for (int i = 0; i < 4; i++) {
            randomPart.append(ALPHANUMERIC.charAt(RANDOM.nextInt(ALPHANUMERIC.length())));
        }

        return String.format(Locale.US, "SH-%02d%02d-%02d%02d-%s",
                month, day, hour, minute, randomPart.toString());
    }

    /**
     * Sinh Mã vé đặt sân vãng lai cho Chủ sân / Nhân viên
     * Định dạng: VL-MMDD-HHmm-XXXX (Ví dụ: VL-1208-0532-HTDU)
     */
    public static String generateVangLaiBookingCode() {
        Calendar cal = Calendar.getInstance();
        int month = cal.get(Calendar.MONTH) + 1;
        int day = cal.get(Calendar.DAY_OF_MONTH);
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        int minute = cal.get(Calendar.MINUTE);

        StringBuilder randomPart = new StringBuilder(4);
        for (int i = 0; i < 4; i++) {
            randomPart.append(ALPHANUMERIC.charAt(RANDOM.nextInt(ALPHANUMERIC.length())));
        }

        return String.format(Locale.US, "VL-%02d%02d-%02d%02d-%s",
                month, day, hour, minute, randomPart.toString());
    }
}
