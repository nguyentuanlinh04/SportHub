package fpoly.duan1.sporthub_new.utils;

import android.graphics.Bitmap;
import android.graphics.Color;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.util.EnumMap;
import java.util.Map;

public class QRCodeGenerator {

    /**
     * Tạo Bitmap chứa mã QR động từ chuỗi dữ liệu (ví dụ: Booking ID hoặc JSON mã vé)
     *
     * @param text Content cần mã hóa thành QR
     * @param size Kích thước vuông (pixels)
     * @return Bitmap mã QR hoặc null nếu xảy ra lỗi
     */
    public static Bitmap generateQRCode(String text, int size) {
        return generateQRCode(text, size, size);
    }

    /**
     * Tạo Bitmap chứa mã QR động từ chuỗi dữ liệu
     *
     * @param text   Content cần mã hóa thành QR
     * @param width  Chiều rộng (pixels)
     * @param height Chiều cao (pixels)
     * @return Bitmap mã QR hoặc null nếu xảy ra lỗi
     */
    public static Bitmap generateQRCode(String text, int width, int height) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }

        try {
            QRCodeWriter writer = new QRCodeWriter();
            Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.MARGIN, 2); // Quiet zone chuẩn cho mọi Camera điện thoại quét dễ dàng
            hints.put(EncodeHintType.ERROR_CORRECTION, com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.M);

            BitMatrix bitMatrix = writer.encode(text, BarcodeFormat.QR_CODE, width, height, hints);
            int matrixWidth = bitMatrix.getWidth();
            int matrixHeight = bitMatrix.getHeight();

            int[] pixels = new int[matrixWidth * matrixHeight];
            for (int y = 0; y < matrixHeight; y++) {
                int offset = y * matrixWidth;
                for (int x = 0; x < matrixWidth; x++) {
                    pixels[offset + x] = bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE;
                }
            }

            Bitmap bitmap = Bitmap.createBitmap(matrixWidth, matrixHeight, Bitmap.Config.ARGB_8888);
            bitmap.setPixels(pixels, 0, matrixWidth, 0, 0, matrixWidth, matrixHeight);
            return bitmap;

        } catch (WriterException e) {
            e.printStackTrace();
            return null;
        }
    }
}
