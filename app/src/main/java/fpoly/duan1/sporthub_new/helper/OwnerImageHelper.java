package fpoly.duan1.sporthub_new.helper;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.util.Base64;
import android.widget.ImageView;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

import fpoly.duan1.sporthub_new.R;

public class OwnerImageHelper {

    private static final int MAX_STORED_DIMENSION = 1280;

    public static String encodeUriToBase64(Context context, Uri uri) {
        if (context == null || uri == null) return null;
        try {
            String uriStr = uri.toString();
            if (uriStr.startsWith("data:image") || uriStr.contains("base64,")) {
                return uriStr;
            }

            InputStream in = context.getContentResolver().openInputStream(uri);
            if (in == null) return uri.toString();

            BitmapFactory.Options boundsOpts = new BitmapFactory.Options();
            boundsOpts.inJustDecodeBounds = true;
            BitmapFactory.decodeStream(in, null, boundsOpts);
            in.close();

            int width = boundsOpts.outWidth;
            int height = boundsOpts.outHeight;
            if (width <= 0 || height <= 0) return uri.toString();

            int sampleSize = 1;
            int maxDim = Math.max(width, height);
            while (maxDim / sampleSize > 800) {
                sampleSize *= 2;
            }

            InputStream in2 = context.getContentResolver().openInputStream(uri);
            BitmapFactory.Options decodeOpts = new BitmapFactory.Options();
            decodeOpts.inSampleSize = sampleSize;
            Bitmap bmp = BitmapFactory.decodeStream(in2, null, decodeOpts);
            if (in2 != null) in2.close();

            if (bmp == null) return uri.toString();

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bmp.compress(Bitmap.CompressFormat.JPEG, 75, baos);
            byte[] bytes = baos.toByteArray();
            bmp.recycle();

            String base64 = Base64.encodeToString(bytes, Base64.NO_WRAP);
            return "data:image/jpeg;base64," + base64;
        } catch (Exception e) {
            return uri.toString();
        }
    }

    public static Uri persistImageToInternal(Context context, Uri sourceUri, String prefix) {
        if (context == null || sourceUri == null) return null;

        try {
            File dir = new File(context.getFilesDir(), "complex_photos");
            if (!dir.exists()) {
                dir.mkdirs();
            }

            File destFile = new File(dir, prefix + "_" + System.currentTimeMillis() + ".jpg");
            try (InputStream in = context.getContentResolver().openInputStream(sourceUri);
                 FileOutputStream out = new FileOutputStream(destFile)) {
                if (in == null) return sourceUri;
                byte[] buffer = new byte[8192];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    out.write(buffer, 0, read);
                }
            }

            normalizeAndCompressImage(destFile);
            return Uri.fromFile(destFile);
        } catch (Exception e) {
            return sourceUri;
        }
    }

    private static void normalizeAndCompressImage(File file) {
        try {
            BitmapFactory.Options boundsOpts = new BitmapFactory.Options();
            boundsOpts.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getAbsolutePath(), boundsOpts);

            int width = boundsOpts.outWidth;
            int height = boundsOpts.outHeight;
            if (width <= 0 || height <= 0) return;

            int orientation = ExifInterface.ORIENTATION_NORMAL;
            try {
                ExifInterface exif = new ExifInterface(file.getAbsolutePath());
                orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            } catch (Exception ignored) {}

            int sampleSize = 1;
            int maxDim = Math.max(width, height);
            while (maxDim / sampleSize > MAX_STORED_DIMENSION) {
                sampleSize *= 2;
            }

            if (sampleSize == 1 && orientation == ExifInterface.ORIENTATION_NORMAL) {
                return;
            }

            BitmapFactory.Options decodeOpts = new BitmapFactory.Options();
            decodeOpts.inSampleSize = sampleSize;
            Bitmap decoded = BitmapFactory.decodeFile(file.getAbsolutePath(), decodeOpts);
            if (decoded == null) return;

            Bitmap rotated = rotateBitmapIfRequired(decoded, orientation);
            if (rotated != decoded) {
                decoded.recycle();
            }

            try (FileOutputStream out = new FileOutputStream(file, false)) {
                rotated.compress(Bitmap.CompressFormat.JPEG, 88, out);
            }
            rotated.recycle();
        } catch (Exception ignored) {}
    }

    private static Bitmap rotateBitmapIfRequired(Bitmap bitmap, int orientation) {
        Matrix matrix = new Matrix();
        switch (orientation) {
            case ExifInterface.ORIENTATION_ROTATE_90:
                matrix.postRotate(90);
                break;
            case ExifInterface.ORIENTATION_ROTATE_180:
                matrix.postRotate(180);
                break;
            case ExifInterface.ORIENTATION_ROTATE_270:
                matrix.postRotate(270);
                break;
            default:
                return bitmap;
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
    }

    public static void loadUriIntoImageView(
            ImageView imageView,
            String uriStr,
            int fallbackResId,
            ImageView.ScaleType fallbackScaleType
    ) {
        if (imageView == null) return;
        int safeFallback = (fallbackResId != 0 && fallbackResId != R.drawable.ic_football_pitch_thumb && fallbackResId != R.drawable.bg_profile_pitch_banner)
                ? fallbackResId
                : R.drawable.bg_turf_pitch_thumbnail;
        ImageView.ScaleType safeScaleType = fallbackScaleType != null ? fallbackScaleType : ImageView.ScaleType.CENTER_CROP;

        if (uriStr == null || uriStr.trim().isEmpty()) {
            imageView.setScaleType(safeScaleType);
            imageView.setImageResource(safeFallback);
            return;
        }

        // Base64 Image Decoding
        if (uriStr.startsWith("data:image") || uriStr.contains("base64,")) {
            try {
                int base64Idx = uriStr.indexOf("base64,");
                String base64Data = base64Idx >= 0 ? uriStr.substring(base64Idx + 7) : uriStr;
                byte[] decodedBytes = Base64.decode(base64Data, Base64.DEFAULT);
                Bitmap bmp = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
                if (bmp != null) {
                    imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    imageView.setImageBitmap(bmp);
                    return;
                }
            } catch (Exception ignored) {}
        }

        try {
            Uri uri = Uri.parse(uriStr);
            if ("file".equalsIgnoreCase(uri.getScheme()) && uri.getPath() != null) {
                File f = new File(uri.getPath());
                if (f.exists()) {
                    BitmapFactory.Options opts = new BitmapFactory.Options();
                    opts.inJustDecodeBounds = true;
                    BitmapFactory.decodeFile(f.getAbsolutePath(), opts);
                    int sample = 1;
                    int maxDim = Math.max(opts.outWidth, opts.outHeight);
                    while (maxDim / sample > MAX_STORED_DIMENSION) {
                        sample *= 2;
                    }
                    BitmapFactory.Options decodeOpts = new BitmapFactory.Options();
                    decodeOpts.inSampleSize = sample;
                    Bitmap bmp = BitmapFactory.decodeFile(f.getAbsolutePath(), decodeOpts);
                    if (bmp != null) {
                        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        imageView.setImageBitmap(bmp);
                        return;
                    }
                } else {
                    // Local file from another device does not exist on this device -> Load real turf grass photo
                    imageView.setScaleType(safeScaleType);
                    imageView.setImageResource(safeFallback);
                    return;
                }
            }

            // High compatibility image URI setting with fallback protection
            imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
            imageView.setImageURI(null);
            imageView.setImageURI(uri);
            if (imageView.getDrawable() == null) {
                imageView.setScaleType(safeScaleType);
                imageView.setImageResource(safeFallback);
            }
        } catch (Exception e) {
            imageView.setScaleType(safeScaleType);
            imageView.setImageResource(safeFallback);
        }
    }
}
