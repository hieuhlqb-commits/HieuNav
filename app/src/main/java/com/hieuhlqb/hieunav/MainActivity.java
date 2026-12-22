package com.hieuhlqb.hieunav;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.content.Intent;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.util.Locale;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class MainActivity extends Activity implements LocationListener {
    private static final int LOCATION_REQUEST = 1001;
    private WebView webView;
    private LocationManager locationManager;
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private boolean pageReady = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int result = tts.setLanguage(new Locale("vi", "VN"));
                ttsReady = result != TextToSpeech.LANG_MISSING_DATA
                        && result != TextToSpeech.LANG_NOT_SUPPORTED;
                if (ttsReady) {
                    tts.setSpeechRate(0.88f);
                    tts.setPitch(1.08f);
                }
            }
        });
        webView = new WebView(this);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.setWebChromeClient(new WebChromeClient());
        webView.addJavascriptInterface(new AndroidBridge(), "HieuNavAndroid");
        webView.setWebViewClient(new WebViewClient() {
            @Override public void onPageFinished(WebView view, String url) {
                pageReady = true;
                requestLocationPermission();
            }
        });
        setContentView(webView);
        webView.loadUrl("file:///android_asset/index.html");
        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
    }

    private void requestLocationPermission() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION}, LOCATION_REQUEST);
        } else {
            startLocation();
        }
    }

    private void startLocation() {
        try {
            if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                    && checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) return;
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000L, 2f, this);
            }
            if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 3000L, 10f, this);
            }
            Location last = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            if (last != null) onLocationChanged(last);
        } catch (SecurityException ignored) { }
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == LOCATION_REQUEST && results.length > 0
                && results[0] == PackageManager.PERMISSION_GRANTED) startLocation();
    }

    @Override public void onLocationChanged(Location location) {
        if (!pageReady || webView == null) return;
        double speed = location.hasSpeed() ? location.getSpeed() * 3.6 : 0.0;
        String js = String.format(Locale.US, "window.hieuNavUpdateLocation(%.7f,%.7f,%.1f);",
                location.getLatitude(), location.getLongitude(), speed);
        runOnUiThread(() -> webView.evaluateJavascript(js, null));
    }

    @Override public void onProviderEnabled(String provider) { }
    @Override public void onProviderDisabled(String provider) { }
    @Override public void onStatusChanged(String provider, int status, Bundle extras) { }

    @Override protected void onPause() {
        super.onPause();
        if (locationManager != null) locationManager.removeUpdates(this);
    }

    @Override protected void onResume() {
        super.onResume();
        if (pageReady) startLocation();
    }

    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }

    @Override protected void onDestroy() {
        if (tts != null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }

    private class AndroidBridge {
        @JavascriptInterface public void vibrate() {
            runOnUiThread(() -> {
                android.os.Vibrator vibrator = (android.os.Vibrator) getSystemService(VIBRATOR_SERVICE);
                if (vibrator != null) {
                    if (android.os.Build.VERSION.SDK_INT >= 26)
                        vibrator.vibrate(android.os.VibrationEffect.createOneShot(500, android.os.VibrationEffect.DEFAULT_AMPLITUDE));
                    else vibrator.vibrate(500);
                }
            });
        }

        @JavascriptInterface public void speak(String text) {
            if (text == null || text.trim().isEmpty()) return;
            runOnUiThread(() -> {
                if (ttsReady && tts != null) {
                    tts.setSpeechRate(0.88f);
                    tts.setPitch(1.08f);
                    tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "hieunav-guidance");
                }
            });
        }

        @JavascriptInterface public boolean isVietnameseVoiceReady() {
            return ttsReady;
        }

        @JavascriptInterface public void openExternalNavigation(String provider, double latitude, double longitude) {
            if (!Double.isFinite(latitude) || !Double.isFinite(longitude)
                    || latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) return;
            final String selected = provider == null ? "" : provider.trim().toLowerCase(Locale.ROOT);
            runOnUiThread(() -> {
                try {
                    android.net.Uri uri;
                    if ("waze".equals(selected)) {
                        uri = new android.net.Uri.Builder()
                                .scheme("https").authority("waze.com").appendPath("ul")
                                .appendQueryParameter("ll", latitude + "," + longitude)
                                .appendQueryParameter("navigate", "yes").build();
                    } else if ("google".equals(selected)) {
                        uri = android.net.Uri.parse("google.navigation:q=" + latitude + "," + longitude + "&mode=d");
                    } else {
                        return;
                    }
                    Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                    startActivity(Intent.createChooser(intent, "Chọn ứng dụng dẫn đường"));
                } catch (Exception ignored) { }
            });
        }

        @JavascriptInterface public void requestTrafficRoute(double originLat, double originLon,
                                                               double destLat, double destLon,
                                                               String apiKey, String requestId) {
            new Thread(() -> {
                HttpURLConnection connection = null;
                String response;
                try {
                    String query = "origin=" + originLat + "," + originLon
                            + "&destination=" + destLat + "," + destLon
                            + "&mode=driving&departure_time=now&traffic_model=best_guess"
                            + "&language=vi&key=" + URLEncoder.encode(apiKey, "UTF-8");
                    URL url = new URL("https://maps.googleapis.com/maps/api/directions/json?" + query);
                    connection = (HttpURLConnection) url.openConnection();
                    connection.setConnectTimeout(12000);
                    connection.setReadTimeout(15000);
                    StringBuilder body = new StringBuilder();
                    try (BufferedReader reader = new BufferedReader(
                            new InputStreamReader(connection.getInputStream(), "UTF-8"))) {
                        String line;
                        while ((line = reader.readLine()) != null) body.append(line);
                    }
                    response = body.toString();
                } catch (Exception ex) {
                    response = "{\"status\":\"HIEUNAV_NETWORK_ERROR\",\"error_message\":"
                            + org.json.JSONObject.quote(ex.getMessage() == null ? "Network error" : ex.getMessage()) + "}";
                } finally {
                    if (connection != null) connection.disconnect();
                }
                final String result = response;
                runOnUiThread(() -> {
                    if (webView != null) {
                        webView.evaluateJavascript("window.onTrafficRouteResponse("
                                + org.json.JSONObject.quote(result) + ","
                                + org.json.JSONObject.quote(requestId) + ");", null);
                    }
                });
            }).start();
        }
    }
}
