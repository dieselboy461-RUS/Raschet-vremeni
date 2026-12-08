package ru.keaz.raschetvremeni;

import android.Manifest;
import android.app.Activity;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.view.KeyEvent;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

/**
 * Одноэкранное приложение: интерфейс "Расчет времени" целиком живёт в WebView,
 * логика — в файле assets/raschet-vremeni.html (localStorage сохраняется).
 * Мост AndroidBridge.saveFile(name, mime, data) сохраняет экспорт (CSV) в «Загрузки».
 */
public class MainActivity extends Activity {

    private WebView web;
    private String pendName, pendData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        web = new WebView(this);
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);      // журнал серий хранится локально
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        web.addJavascriptInterface(new Bridge(), "AndroidBridge");
        web.loadUrl("file:///android_asset/raschet-vremeni.html");
    }

    private class Bridge {
        @JavascriptInterface
        public void saveFile(String name, String mime, String data) {
            runOnUiThread(() -> doSave(name, data));
        }
    }

    private void doSave(String name, String data) {
        // Android 10+ : MediaStore.Downloads — разрешение не нужно.
        // Android 9 и ниже — нужен WRITE_EXTERNAL_STORAGE, запрашиваем один раз.
        if (Build.VERSION.SDK_INT < 29 &&
                checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        != PackageManager.PERMISSION_GRANTED) {
            pendName = name;
            pendData = data;
            Toast.makeText(this, "Разрешите запись — файл сохранится в «Загрузки»",
                    Toast.LENGTH_LONG).show();
            requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 101);
            return;
        }
        saveNow(name, data);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == 101 && results.length > 0 &&
                results[0] == PackageManager.PERMISSION_GRANTED &&
                pendName != null) {
            saveNow(pendName, pendData);
            pendName = null;
            pendData = null;
        } else if (requestCode == 101) {
            Toast.makeText(this, "Без разрешения файл не сохранён", Toast.LENGTH_LONG).show();
        }
    }

    private void saveNow(String name, String data) {
        try {
            byte[] bytes = data.getBytes("UTF-8");
            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.Files.FileColumns.DISPLAY_NAME, name);
                cv.put(MediaStore.Files.FileColumns.MIME_TYPE, "text/csv");
                cv.put(MediaStore.Files.FileColumns.RELATIVE_PATH, "Download/");
                Uri uri = getContentResolver().insert(
                        MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                if (uri == null) throw new IllegalStateException("insert failed");
                OutputStream os = getContentResolver().openOutputStream(uri);
                os.write(bytes);
                os.close();
            } else {
                File dir = Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_DOWNLOADS);
                dir.mkdirs();
                File f = new File(dir, name);
                FileOutputStream fos = new FileOutputStream(f);
                fos.write(bytes);
                fos.close();
            }
            Toast.makeText(this, "Сохранено в «Загрузки»: " + name, Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Не удалось сохранить файл", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK && web != null && web.canGoBack()) {
            web.goBack();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }
}
