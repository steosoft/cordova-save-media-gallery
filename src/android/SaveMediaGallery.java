package com.agomezmoron.saveMediaGallery;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;

import org.apache.cordova.CallbackContext;
import org.apache.cordova.CordovaPlugin;
import org.apache.cordova.PermissionHelper;

import org.json.JSONArray;
import org.json.JSONException;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.util.Base64;
import android.util.Log;

import android.content.ContentValues;
import android.content.ContentResolver;
import android.provider.MediaStore;
import java.io.OutputStream;

/**
 * SaveMediaGallery.java
 *
 * Extended Android implementation of the Base64ToGallery for iOS.
 * Inspirated by StefanoMagrassi's code
 * https://github.com/Nexxa/cordova-base64-to-gallery
 *
 * @author Alejandro Gomez <agommor@gmail.com>
 * @author extended by Adam Wieckowski <adam.wieckowski@steosoft.pl>
 */
public class SaveMediaGallery extends CordovaPlugin {

    // Consts
    public static final String EMPTY_STR = "";

    public static final String JPG_FORMAT = "JPG";
    public static final String PNG_FORMAT = "PNG";

    // actions constants
    public static final String SAVE_BASE64_ACTION = "saveImageDataToLibrary";
    public static final String SAVE_VIDEO_ACTION = "saveVideoToLibrary";
    public static final String REMOVE_IMAGE_ACTION = "removeImageFromLibrary";

    public static final int WRITE_PERM_REQUEST_CODE = 1;
    private final String WRITE_EXTERNAL_STORAGE = Manifest.permission.WRITE_EXTERNAL_STORAGE;

    private JSONArray _args;
    private CallbackContext _callback;

    @Override
    public boolean execute(String action, JSONArray args, CallbackContext callbackContext) throws JSONException {

        if(action.equals(REMOVE_IMAGE_ACTION)) {
            this.removeImage(args, callbackContext);
        }
        else if (action.equals(SAVE_BASE64_ACTION)) {
            this._args = args;
            this._callback = callbackContext;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Log.d("SaveMediaGallery", "Android version is 10 or higher, no need to request WRITE_EXTERNAL_STORAGE permission");
                saveBase64Image(this._args, this._callback);
            } else {
                if (PermissionHelper.hasPermission(this, WRITE_EXTERNAL_STORAGE)) {
                    Log.d("SaveMediaGallery", "Permissions already granted, or Android version is lower than 6");
                    saveBase64Image(this._args, this._callback);
                } else {
                    Log.d("SaveMediaGallery", "Requesting permissions for WRITE_EXTERNAL_STORAGE");
                    PermissionHelper.requestPermission(this, WRITE_PERM_REQUEST_CODE, WRITE_EXTERNAL_STORAGE);
                }
            }
        } else if (action.equals(SAVE_VIDEO_ACTION)) {
            this._args = args;
            this._callback = callbackContext;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Log.d("SaveMediaGallery", "Android version is 10 or higher, no need to request WRITE_EXTERNAL_STORAGE permission");
                saveVideo(args, callbackContext);
            } else {
                if (PermissionHelper.hasPermission(SaveMediaGallery.this, Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                    Log.d("SaveMediaGallery", "Permissions already granted, or Android version is lower than 6");
                    saveVideo(args, callbackContext);
                } else {
                    Log.d("SaveMediaGallery", "Requesting permissions for WRITE_EXTERNAL_STORAGE");
                    PermissionHelper.requestPermission(this, WRITE_PERM_REQUEST_CODE, WRITE_EXTERNAL_STORAGE);
                }
            }
        } else {
            callbackContext.error("Invalid action: " + action);
        }

        return true;
    }

    /**
     * It deletes an image from the given path.
     */
    private void removeImage(JSONArray args, CallbackContext callbackContext) throws JSONException {
        String filename = args.optString(0);

        // isEmpty() requires API level 9
        if (filename.equals(EMPTY_STR)) {
            callbackContext.error("Missing filename string");
        }

        File file = new File(filename);
        if (file.exists()) {
            try {
                file.delete();
            } catch (Exception ex) {
                callbackContext.error(ex.getMessage());
            }
        }

        callbackContext.success(filename);

    }

    /**
     * It saves a Base64 String into an image.
     */
    private void saveBase64Image(JSONArray args, CallbackContext callbackContext) throws JSONException {
        String base64 = args.optString(0);
        String filePrefix = args.optString(1);
        boolean mediaScannerEnabled = args.optBoolean(2);
        String format = args.optString(3);
        int quality = args.optInt(4);
        String subFolderName = args.optString(5, "");

        List<String> allowedFormats = Arrays.asList(new String[] { JPG_FORMAT, PNG_FORMAT });

        // isEmpty() requires API level 9
        if (base64.equals(EMPTY_STR)) {
            callbackContext.error("Missing base64 string");
        }

        // isEmpty() requires API level 9
        if (format.equals(EMPTY_STR) || !allowedFormats.contains(format.toUpperCase())) {
            format = JPG_FORMAT;
        }

        if (quality <= 0) {
            quality = 100;
        }

        // Create the bitmap from the base64 string
        byte[] decodedString = Base64.decode(base64, Base64.DEFAULT);
        Bitmap bmp = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);

        if (bmp == null) {
            callbackContext.error("The image could not be decoded");

        } else {

            // Save the image
            File imageFile = savePhoto(bmp, filePrefix, format, quality, subFolderName);

            if (imageFile == null) {
                callbackContext.error("Error while saving image");
            }

            // Update image gallery
            if (mediaScannerEnabled) {
                scanPhoto(imageFile);
            }

            String path = imageFile.toString();

            if (!path.startsWith("file://")) {
                path = "file://" + path;
            }

            callbackContext.success(path);
        }
    }

    /**
     * Private method to save a {@link Bitmap} into the photo library/temp folder with a format, a prefix and with the given quality.
     */
    private File savePhoto(Bitmap bmp, String prefix, String format, int quality, String subFolderName) {
        File ret = null;
        String extension = format.equalsIgnoreCase("png") ? ".png" : ".jpg";
        String filename = prefix + "_" + System.currentTimeMillis() + extension;

        try {
            if (Build.VERSION.SDK_INT >= 29) {
                // --- MEDIASTORE (Android 10 - 15) ---
                ContentResolver resolver = cordova.getActivity().getContentResolver();
                ContentValues contentValues = new ContentValues();

                contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, filename);
                contentValues.put(MediaStore.MediaColumns.MIME_TYPE, format.equalsIgnoreCase("png") ? "image/png" : "image/jpeg");

                String relativePath = Environment.DIRECTORY_PICTURES;
                if (subFolderName != null && !subFolderName.trim().isEmpty()) {
                    relativePath += File.separator + subFolderName;
                }
                contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath);

                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 1);
                Uri uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues);

                if (uri != null) {
                    OutputStream out = resolver.openOutputStream(uri);
                    bmp.compress(format.equalsIgnoreCase("png") ? Bitmap.CompressFormat.PNG : Bitmap.CompressFormat.JPEG, quality, out);
                    out.close();

                    contentValues.clear();
                    contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0);
                    resolver.update(uri, contentValues, null, null);
                    ret = new File(uri.toString());
                }
            } else {
                // --- LEGACY (Android < 10) ---
                File storageDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);
                File finalDir = storageDir;

                if (subFolderName != null && !subFolderName.trim().isEmpty()) {
                    finalDir = new File(storageDir, subFolderName);
                    if (!finalDir.exists() && !finalDir.mkdirs()) {
                        finalDir = storageDir;
                    }
                }

                File file = new File(finalDir, filename);
                FileOutputStream out = new FileOutputStream(file);
                bmp.compress(format.equalsIgnoreCase("png") ? Bitmap.CompressFormat.PNG : Bitmap.CompressFormat.JPEG, quality, out);
                out.flush();
                out.close();

                scanPhoto(file);
                ret = file;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ret;
    }

    /**
     * Invoke the system's media scanner to add your photo to the Media Provider's database,
     * making it available in the Android Gallery application and to other apps.
     */
    private void scanPhoto(File imageFile) {
        Intent mediaScanIntent = new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE);
        Uri contentUri = Uri.fromFile(imageFile);

        mediaScanIntent.setData(contentUri);

        cordova.getActivity().sendBroadcast(mediaScanIntent);
    }

    private void saveVideo(JSONArray args, CallbackContext callbackContext) {
        final String videoPath = args.optString(0);
        final String filePrefix = args.optString(1);
        boolean mediaScannerEnabled = args.optBoolean(2);
        final String subfolder = args.optString(3);

        cordova.getThreadPool().execute(() -> saveVideoToGallery(videoPath, filePrefix, subfolder, mediaScannerEnabled, callbackContext));
    }

    private void saveVideoToGallery(String sourcePath, String prefix, String subfolder, boolean mediaScannerEnabled, CallbackContext callbackContext) {
        try {
            // Cordova can pass path with prefix "file://", needs to be fixed for File class
            if (sourcePath.startsWith("file://")) {
                sourcePath = sourcePath.replace("file://", "");
            }

            File sourceFile = new File(sourcePath);
            if (!sourceFile.exists()) {
                callbackContext.error("Source file does not exist: " + sourcePath);
                return;
            }

            String filename = prefix + "_" + System.currentTimeMillis() + ".mp4";
            File retFile = null;

            if (Build.VERSION.SDK_INT >= 29) {
                // --- ANDROID 10-15 (MediaStore) ---
                ContentResolver resolver = cordova.getActivity().getContentResolver();
                ContentValues contentValues = new ContentValues();

                contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, filename);
                contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4");

                String relativePath = Environment.DIRECTORY_MOVIES;
                if (subfolder != null && !subfolder.trim().isEmpty()) {
                    relativePath += File.separator + subfolder.replaceAll("[^a-zA-Z0-9\\s\\-_]", "");
                }
                contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath);
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 1);

                Uri uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, contentValues);

                if (uri != null) {
                    OutputStream out = resolver.openOutputStream(uri);
                    InputStream in = new FileInputStream(sourceFile);

                    // copy bytes (buffor 8KB for performance)
                    byte[] buffer = new byte[8192];
                    int bytesRead;
                    while ((bytesRead = in.read(buffer)) != -1) {
                        out.write(buffer, 0, bytesRead);
                    }

                    in.close();
                    out.close();

                    contentValues.clear();
                    contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0);
                    resolver.update(uri, contentValues, null, null);

                    retFile = new File(uri.toString());
                }
            } else {
                // --- ANDROID 8-9 (Legacy Storage) ---
                File storageDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES);
                File finalDir = storageDir;

                if (subfolder != null && !subfolder.trim().isEmpty()) {
                    finalDir = new File(storageDir, subfolder.replaceAll("[^a-zA-Z0-9\\s\\-_]", ""));
                    if (!finalDir.exists() && !finalDir.mkdirs()) {
                        finalDir = storageDir;
                    }
                }

                File destFile = new File(finalDir, filename);

                InputStream in = new FileInputStream(sourceFile);
                OutputStream out = new FileOutputStream(destFile);

                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }

                in.close();
                out.flush();
                out.close();

                if (mediaScannerEnabled) {
                    scanPhoto(destFile);
                }
                retFile = destFile;
            }

            if (retFile != null) {
                callbackContext.success(retFile.getAbsolutePath());
            } else {
                callbackContext.error("Error during video saving");
            }

        } catch (Exception e) {
            callbackContext.error("Exception during video saving: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Callback from PermissionHelper.requestPermission method
     */
    public void onRequestPermissionResult(int requestCode, String[] permissions, int[] grantResults) throws JSONException {
        for (int r : grantResults) {
            if (r == PackageManager.PERMISSION_DENIED) {
                Log.d("SaveMediaGallery", "Permission not granted by the user");
                _callback.error("Permissions denied");
                return;
            }
        }

        switch (requestCode) {
            case WRITE_PERM_REQUEST_CODE:
                Log.d("SaveMediaGallery", "User granted the permission for WRITE_EXTERNAL_STORAGE");
                saveBase64Image(this._args, this._callback);
                break;
        }
    }
}
