package fpoly.duan1.sporthub_new.helper;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.widget.ImageView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class OwnerImageHelper {

    private static final int MAX_STORED_DIMENSION = 1280;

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
        if (uriStr == null || uriStr.trim().isEmpty()) {
            imageView.setScaleType(fallbackScaleType);
            imageView.setImageResource(fallbackResId);
            return;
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
                }
            }

            imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
            imageView.setImageURI(null);
            imageView.setImageURI(uri);
            if (imageView.getDrawable() == null) {
                imageView.setScaleType(fallbackScaleType);
                imageView.setImageResource(fallbackResId);
            }
        } catch (Exception e) {
            imageView.setScaleType(fallbackScaleType);
            imageView.setImageResource(fallbackResId);
        }
    }
}
