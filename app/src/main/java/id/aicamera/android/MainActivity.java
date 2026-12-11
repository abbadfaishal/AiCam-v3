package id.aicamera.android;

import android.Manifest;
import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.view.Window;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.webkit.WebViewAssetLoader;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private static final int REQUEST_MEDIA_PERMISSIONS = 4101;
    private static final int REQUEST_FILE_PICKER = 4102;
    private static final String APP_ASSET_URL = "https://appassets.androidplatform.net/assets/index.html";

    private WebView webView;
    private PermissionRequest pendingWebPermission;
    private ValueCallback<Uri[]> filePathCallback;
    private String[] pendingWebResources;
    private boolean initialPermissionsHandled = false;
    private boolean permissionRequestInProgress = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(0xFF000000);
        getWindow().setNavigationBarColor(0xFF000000);
        setContentView(createWebView());
        webView.loadUrl(APP_ASSET_URL);
    }

    private WebView createWebView() {
        webView = new WebView(this);
        webView.setBackgroundColor(0xFF000000);
        webView.setOverScrollMode(View.OVER_SCROLL_NEVER);

        WebViewAssetLoader assetLoader = new WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
                .build();

        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setMediaPlaybackRequiresUserGesture(false);
        webView.getSettings().setAllowFileAccess(false);
        webView.getSettings().setAllowContentAccess(true);
        webView.getSettings().setSupportZoom(false);
        webView.getSettings().setBuiltInZoomControls(false);
        webView.getSettings().setDisplayZoomControls(false);

        webView.addJavascriptInterface(new AndroidCameraBridge(), "AndroidCamera");

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public android.webkit.WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return assetLoader.shouldInterceptRequest(request.getUrl());
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                // Permission request is intentionally user-initiated after the notice is acknowledged.
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onPermissionRequest(PermissionRequest request) {
                runOnUiThread(() -> handleWebPermissionRequest(request));
            }

            @Override
            public void onPermissionRequestCanceled(PermissionRequest request) {
                if (pendingWebPermission == request) {
                    pendingWebPermission = null;
                    pendingWebResources = null;
                }
            }

            @Override
            public boolean onShowFileChooser(
                    WebView view,
                    ValueCallback<Uri[]> callback,
                    FileChooserParams fileChooserParams) {
                if (filePathCallback != null) {
                    filePathCallback.onReceiveValue(null);
                }
                filePathCallback = callback;
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("*/*");
                intent.putExtra(Intent.EXTRA_MIME_TYPES,
                        new String[]{"application/octet-stream", "text/plain", "application/x-cube"});
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                try {
                    startActivityForResult(intent, REQUEST_FILE_PICKER);
                } catch (Exception exception) {
                    filePathCallback = null;
                    callback.onReceiveValue(null);
                    showToast("Pemilih file tidak tersedia");
                }
                return true;
            }
        });

        return webView;
    }

    private void handleWebPermissionRequest(PermissionRequest request) {
        if (request == null) return;
        String host = request.getOrigin() == null ? "" : request.getOrigin().getHost();
        if (!"appassets.androidplatform.net".equals(host)) {
            request.deny();
            return;
        }

        List<String> androidPermissions = new ArrayList<>();
        List<String> webResources = new ArrayList<>();
        for (String resource : request.getResources()) {
            if (PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(resource)) {
                webResources.add(resource);
                if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                    androidPermissions.add(Manifest.permission.CAMERA);
                }
            } else if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(resource)) {
                webResources.add(resource);
                if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                    androidPermissions.add(Manifest.permission.RECORD_AUDIO);
                }
            } else {
                request.deny();
                return;
            }
        }

        if (webResources.isEmpty()) {
            request.deny();
            return;
        }
        if (androidPermissions.isEmpty()) {
            request.grant(webResources.toArray(new String[0]));
            return;
        }

        if (pendingWebPermission != null && pendingWebPermission != request) {
            pendingWebPermission.deny();
        }
        pendingWebPermission = request;
        pendingWebResources = webResources.toArray(new String[0]);
        requestPermissions(androidPermissions.toArray(new String[0]), REQUEST_MEDIA_PERMISSIONS);
    }

    private void requestMediaPermissionsFromNative() {
        if (permissionRequestInProgress) return;

        List<String> missing = new ArrayList<>();
        if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            missing.add(Manifest.permission.CAMERA);
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            missing.add(Manifest.permission.RECORD_AUDIO);
        }

        if (missing.isEmpty()) {
            notifyJavascriptMediaPermission(true, true);
            return;
        }

        permissionRequestInProgress = true;
        requestPermissions(missing.toArray(new String[0]), REQUEST_MEDIA_PERMISSIONS);
    }

    private void notifyJavascriptMediaPermission(boolean cameraGranted, boolean microphoneGranted) {
        if (webView == null) return;
        String script = "if (window.onAndroidMediaPermissionResult) { window.onAndroidMediaPermissionResult(" +
                cameraGranted + "," + microphoneGranted + "); }";
        webView.post(() -> webView.evaluateJavascript(script, null));
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQUEST_MEDIA_PERMISSIONS) return;

        permissionRequestInProgress = false;
        boolean cameraGranted = checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
        boolean microphoneGranted = checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;

        if (pendingWebPermission != null) {
            boolean requestedResourcesGranted = true;
            if (pendingWebResources != null) {
                for (String resource : pendingWebResources) {
                    if (PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(resource) && !cameraGranted) {
                        requestedResourcesGranted = false;
                    }
                    if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(resource) && !microphoneGranted) {
                        requestedResourcesGranted = false;
                    }
                }
            }
            if (requestedResourcesGranted && pendingWebResources != null) {
                pendingWebPermission.grant(pendingWebResources);
            } else {
                pendingWebPermission.deny();
                showToast("Izin kamera atau mikrofon tidak diberikan");
            }
            pendingWebPermission = null;
            pendingWebResources = null;
        } else {
            // Startup / retry permission request: camera is mandatory, microphone is optional.
            notifyJavascriptMediaPermission(cameraGranted, microphoneGranted);
        }
    }

    private class AndroidCameraBridge {
        @JavascriptInterface
        public void requestMediaPermissions() {
            runOnUiThread(() -> requestMediaPermissionsFromNative());
        }

        @JavascriptInterface
        public void savePhoto(String base64Data, String fileName) {
            savePhotoToDevice(base64Data, fileName);
        }

        @JavascriptInterface
        public void saveVideo(String base64Data, String fileName, String mimeType) {
            saveVideoToDevice(base64Data, fileName, mimeType);
        }
    }

    private void savePhotoToDevice(String base64Data, String fileName) {
        new Thread(() -> {
            Uri savedUri = null;
            OutputStream output = null;
            try {
                byte[] imageBytes = Base64.decode(base64Data, Base64.DEFAULT);
                String safeName = (fileName == null || fileName.trim().isEmpty())
                        ? "AiCamera_" + System.currentTimeMillis() + ".jpg"
                        : fileName.replaceAll("[^a-zA-Z0-9._-]", "_");

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    ContentValues values = new ContentValues();
                    values.put(MediaStore.Images.Media.DISPLAY_NAME, safeName);
                    values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
                    values.put(MediaStore.Images.Media.RELATIVE_PATH,
                            Environment.DIRECTORY_PICTURES + "/AiCamera");
                    values.put(MediaStore.Images.Media.IS_PENDING, 1);
                    savedUri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                    if (savedUri == null) throw new IllegalStateException("Tidak dapat membuat file foto");
                    output = getContentResolver().openOutputStream(savedUri);
                    if (output == null) throw new IllegalStateException("Tidak dapat membuka file foto");
                    output.write(imageBytes);
                    output.flush();
                    output.close();
                    output = null;
                    ContentValues ready = new ContentValues();
                    ready.put(MediaStore.Images.Media.IS_PENDING, 0);
                    getContentResolver().update(savedUri, ready, null, null);
                } else {
                    File pictures = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
                    File folder = new File(pictures, "AiCamera");
                    if (!folder.exists() && !folder.mkdirs()) {
                        throw new IllegalStateException("Folder foto tidak dapat dibuat");
                    }
                    File photo = new File(folder, safeName);
                    output = new FileOutputStream(photo);
                    output.write(imageBytes);
                    output.flush();
                    output.close();
                    output = null;
                    savedUri = Uri.fromFile(photo);
                }

                runOnUiThread(() -> showToast("Foto tersimpan di Pictures/AiCamera"));
            } catch (Exception exception) {
                if (output != null) {
                    try { output.close(); } catch (Exception ignored) { }
                }
                if (savedUri != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    getContentResolver().delete(savedUri, null, null);
                }
                runOnUiThread(() -> showToast("Gagal menyimpan foto. Coba lagi."));
            }
        }).start();
    }

    private void saveVideoToDevice(String base64Data, String fileName, String mimeType) {
        new Thread(() -> {
            Uri savedUri = null;
            OutputStream output = null;
            try {
                byte[] videoBytes = Base64.decode(base64Data, Base64.DEFAULT);
                String safeName = (fileName == null || fileName.trim().isEmpty())
                        ? "AiCamera_" + System.currentTimeMillis() + ".webm"
                        : fileName.replaceAll("[^a-zA-Z0-9._-]", "_");
                String safeMime = (mimeType != null && mimeType.toLowerCase().contains("mp4")) ? "video/mp4" : "video/webm";

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    ContentValues values = new ContentValues();
                    values.put(MediaStore.Video.Media.DISPLAY_NAME, safeName);
                    values.put(MediaStore.Video.Media.MIME_TYPE, safeMime);
                    values.put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/AiCamera");
                    values.put(MediaStore.Video.Media.IS_PENDING, 1);
                    savedUri = getContentResolver().insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values);
                    if (savedUri == null) throw new IllegalStateException("Tidak dapat membuat file video");
                    output = getContentResolver().openOutputStream(savedUri);
                    if (output == null) throw new IllegalStateException("Tidak dapat membuka file video");
                    output.write(videoBytes);
                    output.flush();
                    output.close();
                    output = null;
                    ContentValues ready = new ContentValues();
                    ready.put(MediaStore.Video.Media.IS_PENDING, 0);
                    getContentResolver().update(savedUri, ready, null, null);
                } else {
                    File movies = getExternalFilesDir(Environment.DIRECTORY_MOVIES);
                    File folder = new File(movies, "AiCamera");
                    if (!folder.exists() && !folder.mkdirs()) throw new IllegalStateException("Folder video tidak dapat dibuat");
                    File video = new File(folder, safeName);
                    output = new FileOutputStream(video);
                    output.write(videoBytes);
                    output.flush();
                    output.close();
                    output = null;
                }
                runOnUiThread(() -> showToast("Video tersimpan di Movies/AiCamera"));
            } catch (Exception exception) {
                if (output != null) { try { output.close(); } catch (Exception ignored) { } }
                if (savedUri != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) getContentResolver().delete(savedUri, null, null);
                runOnUiThread(() -> showToast("Gagal menyimpan video. Coba rekam lebih singkat."));
            }
        }).start();
    }


    @Override
    @SuppressWarnings("deprecation")
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_FILE_PICKER && filePathCallback != null) {
            Uri[] results = null;
            if (resultCode == RESULT_OK && data != null && data.getData() != null) {
                results = new Uri[]{data.getData()};
            }
            filePathCallback.onReceiveValue(results);
            filePathCallback = null;
        }
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        if (pendingWebPermission != null) {
            pendingWebPermission.deny();
            pendingWebPermission = null;
        }
        if (filePathCallback != null) {
            filePathCallback.onReceiveValue(null);
            filePathCallback = null;
        }
        if (webView != null) {
            webView.loadUrl("about:blank");
            webView.stopLoading();
            webView.setWebChromeClient(null);
            webView.setWebViewClient(null);
            webView.destroy();
        }
        super.onDestroy();
    }
}
