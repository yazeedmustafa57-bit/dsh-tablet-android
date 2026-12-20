package de.dshtablet;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.StatFs;
import android.util.Base64;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.DownloadListener;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

import org.json.JSONObject;

/**
 * DeepSeek Harness – Tablet (inoffiziell).
 *
 * Startet standardmaessig die EINGEBAUTE Tablet-App (assets/index.html) – die laeuft
 * komplett in dieser App, ohne PC und ohne Server. Der DeepSeek-API-Key wird nur
 * auf dem Geraet gespeichert.
 *
 * Optional (Menue): eine eigene dsh-Web-Adresse eintragen, z. B.
 * http://192.168.1.25:3080/?token=...  (echtes dsh auf PC/Termux im Heim-WLAN).
 */
public class MainActivity extends Activity {

    private static final String KEY_URL = "url";
    private static final String BUILTIN_URL = "file:///android_asset/index.html";

    private static final int REQ_FILE = 41;

    private WebView webView;
    private String currentUrl = BUILTIN_URL;
    private ValueCallback<Uri[]> filePathCallback;

    /** Bruecke fuer Downloads und externe Links aus der Web-App. */
    public class AndroidBridge {
        /** Echte Geräte-Shell (/system/bin/sh, Androids toybox). Timeout 15 s, max. 64 KB Ausgabe. */
        @JavascriptInterface
        public String shell(String cmd) {
            if (cmd == null || cmd.trim().isEmpty()) return "";
            try {
                ProcessBuilder pb = new ProcessBuilder("/system/bin/sh", "-c", cmd);
                pb.redirectErrorStream(true);
                Process p = pb.start();
                ByteArrayOutputStream buf = new ByteArrayOutputStream();
                Thread reader = new Thread(() -> {
                    try {
                        byte[] chunk = new byte[4096];
                        int n;
                        while ((n = p.getInputStream().read(chunk)) >= 0) {
                            synchronized (buf) {
                                if (buf.size() < 65536) buf.write(chunk, 0, Math.min(n, 65536 - buf.size()));
                            }
                        }
                    } catch (Exception ignored) { }
                });
                reader.setDaemon(true);
                reader.start();
                boolean done = p.waitFor(15, TimeUnit.SECONDS);
                if (!done) {
                    p.destroyForcibly();
                    synchronized (buf) { buf.write("\n[Timeout nach 15 Sekunden]\n".getBytes(StandardCharsets.UTF_8)); }
                }
                reader.join(1000);
                synchronized (buf) {
                    return new String(buf.toByteArray(), StandardCharsets.UTF_8);
                }
            } catch (Exception e) {
                return "Geräte-Shell nicht verfügbar: " + e.getMessage();
            }
        }

        /** Echte Geräte-Infos als JSON (Modell, Android-Version, Akku, Speicher, Bildschirm). */
        @JavascriptInterface
        public String deviceInfo() {
            try {
                JSONObject o = new JSONObject();
                o.put("marke", Build.MANUFACTURER);
                o.put("modell", Build.MODEL);
                o.put("android", Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")");
                o.put("geraet", Build.DEVICE);
                o.put("sprache", Locale.getDefault().toString());
                o.put("zeitzone", TimeZone.getDefault().getID());
                try {
                    Intent batt = getApplicationContext()
                            .registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
                    if (batt != null) {
                        int level = batt.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                        int scale = batt.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
                        int status = batt.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
                        o.put("akkuProzent", scale > 0 ? (level * 100 / scale) : -1);
                        o.put("akkuLaedt", status == BatteryManager.BATTERY_STATUS_CHARGING
                                || status == BatteryManager.BATTERY_STATUS_FULL);
                    }
                } catch (Exception ignored) { }
                try {
                    StatFs stat = new StatFs(getFilesDir().getAbsolutePath());
                    o.put("speicherGesamt", stat.getTotalBytes());
                    o.put("speicherFrei", stat.getAvailableBytes());
                } catch (Exception ignored) { }
                try {
                    android.util.DisplayMetrics dm = getResources().getDisplayMetrics();
                    o.put("breitePx", dm.widthPixels);
                    o.put("hoehePx", dm.heightPixels);
                    o.put("dichte", dm.density);
                } catch (Exception ignored) { }
                return o.toString();
            } catch (Exception e) {
                return "{}";
            }
        }

        /** Speichert eine fertige Webseite und öffnet sie im System-Browser. */
        @JavascriptInterface
        public void openHtml(String name, String base64Content) {
            try {
                byte[] data = Base64.decode(base64Content, Base64.DEFAULT);
                String safeName = name.replaceAll("[^a-zA-Z0-9._-]", "_");
                if (!safeName.toLowerCase().endsWith(".html") && !safeName.toLowerCase().endsWith(".htm"))
                    safeName += ".html";
                android.content.ContentValues values = new android.content.ContentValues();
                values.put(android.provider.MediaStore.Downloads.DISPLAY_NAME, safeName);
                values.put(android.provider.MediaStore.Downloads.MIME_TYPE, "text/html");
                values.put(android.provider.MediaStore.Downloads.RELATIVE_PATH,
                        Environment.DIRECTORY_DOWNLOADS + "/DSH-Tablet");
                Uri uri = getContentResolver().insert(
                        android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri == null) throw new Exception("Speichern fehlgeschlagen");
                try (OutputStream out = getContentResolver().openOutputStream(uri)) { out.write(data); }
                Intent i = new Intent(Intent.ACTION_VIEW);
                i.setDataAndType(uri, "text/html");
                i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
            } catch (Exception e) {
                Toast.makeText(MainActivity.this, "Konnte nicht öffnen: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }

        /** Darf die App alle Dateien auf dem Gerät lesen/schreiben? */
        @JavascriptInterface
        public boolean hasAllFilesAccess() {
            try {
                if (Build.VERSION.SDK_INT >= 30) return Environment.isExternalStorageManager();
                return checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        == android.content.pm.PackageManager.PERMISSION_GRANTED;
            } catch (Exception e) { return false; }
        }

        /** Öffnet die Android-Einstellung, wo der Nutzer den Datei-Zugriff einmal erlaubt. */
        @JavascriptInterface
        public void requestAllFilesAccess() {
            try {
                if (Build.VERSION.SDK_INT >= 30) {
                    startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                            Uri.parse("package:" + getPackageName())));
                } else {
                    requestPermissions(new String[]{ android.Manifest.permission.READ_EXTERNAL_STORAGE,
                            android.Manifest.permission.WRITE_EXTERNAL_STORAGE }, 42);
                }
            } catch (Exception e) {
                try { startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)); }
                catch (Exception ignored) { }
            }
        }

        @JavascriptInterface
        public void openUrl(String url) {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            } catch (Exception ignored) { }
        }

        @JavascriptInterface
        public void saveFile(String name, String base64Content) {
            try {
                byte[] data = Base64.decode(base64Content, Base64.DEFAULT);
                String safeName = name.replaceAll("[^a-zA-Z0-9._-]", "_");
                String mime = "text/plain";
                if (safeName.endsWith(".zip")) mime = "application/zip";
                else if (safeName.endsWith(".html") || safeName.endsWith(".htm")) mime = "text/html";
                else if (safeName.endsWith(".json")) mime = "application/json";
                else if (safeName.endsWith(".png")) mime = "image/png";
                else if (safeName.endsWith(".js")) mime = "application/javascript";
                else if (safeName.endsWith(".css")) mime = "text/css";
                android.content.ContentValues values = new android.content.ContentValues();
                values.put(android.provider.MediaStore.Downloads.DISPLAY_NAME, safeName);
                values.put(android.provider.MediaStore.Downloads.MIME_TYPE, mime);
                values.put(android.provider.MediaStore.Downloads.RELATIVE_PATH,
                        Environment.DIRECTORY_DOWNLOADS + "/DSH-Tablet");
                Uri uri = getContentResolver().insert(
                        android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri != null) {
                    try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                        out.write(data);
                    }
                    Toast.makeText(MainActivity.this,
                            "Gespeichert: Download/DSH-Tablet/" + safeName, Toast.LENGTH_LONG).show();
                    return;
                }
            } catch (Exception e) {
                Toast.makeText(MainActivity.this,
                        "Speichern fehlgeschlagen: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences("dsh", MODE_PRIVATE);
        currentUrl = prefs.getString(KEY_URL, BUILTIN_URL);
        if (currentUrl == null || currentUrl.isEmpty()) currentUrl = BUILTIN_URL;

        webView = new WebView(this);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                // Eingebaute App + eigene dsh-Adressen bleiben in der App,
                // fremde Links (z. B. platform.deepseek.com) gehen in den Browser.
                if (url.startsWith("file:///android_asset/")
                        || url.equals(currentUrl)
                        || url.startsWith("http://127.0.0.1")
                        || url.startsWith("http://192.168.")
                        || url.startsWith("http://10.")) {
                    return false;
                }
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                return true;
            }
        });
        // Datei-/Foto-Auswahl aus der Web-App heraus (input type=file)
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback,
                                            FileChooserParams params) {
                if (filePathCallback != null) filePathCallback.onReceiveValue(null);
                filePathCallback = callback;
                try {
                    startActivityForResult(params.createIntent(), REQ_FILE);
                    return true;
                } catch (Exception e) {
                    filePathCallback = null;
                    return false;
                }
            }
        });
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setDatabaseEnabled(true);
        webView.getSettings().setAllowFileAccess(true);
        webView.addJavascriptInterface(new AndroidBridge(), "AndroidBridge");
        webView.setDownloadListener(new DownloadListener() {
            @Override
            public void onDownloadStart(String url, String userAgent, String contentDisposition,
                                        String mimeType, long contentLength) {
                DownloadManager.Request req =
                        new DownloadManager.Request(Uri.parse(url));
                req.setMimeType(mimeType);
                req.setDestinationInExternalPublicDir(
                        Environment.DIRECTORY_DOWNLOADS, "DSH-Tablet/download");
                req.setNotificationVisibility(
                        DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                String cookie = CookieManager.getInstance().getCookie(url);
                if (cookie != null && !cookie.isEmpty()) req.addRequestHeader("Cookie", cookie);
                ((DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE)).enqueue(req);
            }
        });
        webView.setKeepScreenOn(true); // lange Antworten nicht abdunkeln lassen
        setContentView(webView);
        webView.loadUrl(currentUrl);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 1, 0, "Adresse aendern (dsh-URL mit ?token=...)");
        menu.add(0, 2, 0, "Eingebaute Tablet-App oeffnen");
        menu.add(0, 3, 0, "Neu laden");
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        SharedPreferences prefs = getSharedPreferences("dsh", MODE_PRIVATE);
        switch (item.getItemId()) {
            case 1: {
                final EditText input = new EditText(this);
                input.setText(currentUrl.equals(BUILTIN_URL) ? "" : currentUrl);
                input.setHint("http://192.168.1.25:3080/?token=...");
                new AlertDialog.Builder(this)
                        .setTitle("dsh-Adresse")
                        .setMessage("Komplette Adresse aus dem dsh-Terminal eintragen (mit ?token=...).\n"
                                + "Nur eigene Geraete im Heim-WLAN verwenden!")
                        .setView(input)
                        .setPositiveButton("Oeffnen", (dialog, which) -> {
                            String url = input.getText().toString().trim();
                            if (!url.isEmpty()) {
                                currentUrl = url;
                                prefs.edit().putString(KEY_URL, url).apply();
                                webView.loadUrl(url);
                            }
                        })
                        .setNegativeButton("Abbrechen", null)
                        .show();
                return true;
            }
            case 2:
                currentUrl = BUILTIN_URL;
                prefs.edit().putString(KEY_URL, BUILTIN_URL).apply();
                webView.loadUrl(BUILTIN_URL);
                return true;
            case 3:
                webView.reload();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == REQ_FILE && filePathCallback != null) {
            filePathCallback.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(resultCode, data));
            filePathCallback = null;
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        if (webView != null) webView.destroy();
        super.onDestroy();
    }
}
