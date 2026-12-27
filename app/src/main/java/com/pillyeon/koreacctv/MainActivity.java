package com.pillyeon.koreacctv;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Insets;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.webkit.GeolocationPermissions;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * 전국 CCTV — 독립 실행 앱.
 *
 * assets/index.html 을 WebView로 띄우고, 국가교통정보센터(ITS) OpenAPI
 * (https://openapi.its.go.kr:9443/cctvInfo)에서 지금 보고 있는 지역의 실시간 CCTV(HLS)를
 * 휴대폰에서 직접 받아 지도(Leaflet)와 목록에 표시한다.
 *
 * - ITS 목록 요청은 CORS 영향이 없도록 네이티브 Java 브리지(AndroidCctv.httpGetAsync)로 먼저 시도하고,
 *   브리지가 없거나 실패하면 JS fetch로 다시 시도한다.
 * - v1.0.3부터 경기도교통정보센터(GITS)·서울 TOPIS·대구광역시 목록도 같은 브리지로 부른다.
 *   서울 TOPIS 목록은 POST 폼(pageIndex, pageSize)만 받아서 POST용 httpPostAsync 브리지를 따로 둔다.
 *   브리지가 허용하는 주소는 https://openapi.its.go.kr:9443/, https://gits.gg.go.kr/, https://topis.seoul.go.kr/,
 *   https://car.daegu.go.kr/ 네 곳뿐이다.
 * - CCTV 영상은 http://cctvsec.ktict.co.kr/... (HTTP) 로 제공되므로 usesCleartextTraffic + MIXED_CONTENT_ALWAYS_ALLOW.
 * - 📍 내 주변 버튼의 위치 요청은 안드로이드 런타임 권한을 받아 WebView 위치(Geolocation)로 전달한다.
 */
public class MainActivity extends Activity {

    private static final String START_URL = "file:///android_asset/index.html";
    private static final int PAGE_BG = Color.parseColor("#F4F7FB");
    private static final int REQ_LOCATION = 1001;

    /** 네이티브 HTTP 브리지가 허용하는 주소 접두어 (ITS OpenAPI · 경기도 GITS · 서울 TOPIS · 대구). */
    private static final String[] ALLOWED_PREFIXES = {
            "https://openapi.its.go.kr:9443/",
            "https://gits.gg.go.kr/",
            "https://topis.seoul.go.kr/",
            "https://car.daegu.go.kr/"
    };

    private static boolean isAllowedUrl(String url) {
        if (url == null) return false;
        for (String prefix : ALLOWED_PREFIXES) {
            if (url.startsWith(prefix)) return true;
        }
        return false;
    }

    /** ITS가 리다이렉트를 보낼 때 따라갈 최대 횟수 (같은 ITS 주소 안에서만). */
    private static final int MAX_REDIRECTS = 3;

    private WebView webView;

    // 위치 권한 창이 떠 있는 동안 WebView에 돌려줄 콜백
    private GeolocationPermissions.Callback pendingGeoCallback;
    private String pendingGeoOrigin;
    private boolean geoPermissionRequestInFlight = false;

    @SuppressLint("SetJavaScriptEnabled")
    @SuppressWarnings("deprecation")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        final FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(PAGE_BG);
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        webView = new WebView(this);
        webView.setBackgroundColor(PAGE_BG);
        webView.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        root.addView(webView);

        // setContentView 이후에 시스템 바·Insets를 설정해야 DecorView가 생성된 상태라 충돌하지 않는다.
        // (Samsung One UI / Android 11~16에서 getInsetsController()를 먼저 부르면 시작 시 종료되던 문제)
        setContentView(root);

        try {
            Window window = getWindow();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                window.setDecorFitsSystemWindows(false);
                WindowInsetsController controller = window.getInsetsController();
                if (controller != null) {
                    int light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                            | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                    controller.setSystemBarsAppearance(light, light);
                }
                root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                    @Override
                    public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                        Insets bars = insets.getInsets(
                                WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                        // 검색창에 글자를 입력할 때 키보드에 목록이 가리지 않도록 IME 높이만큼 아래를 띄운다.
                        Insets ime = insets.getInsets(WindowInsets.Type.ime());
                        v.setPadding(bars.left, bars.top, bars.right, Math.max(bars.bottom, ime.bottom));
                        return WindowInsets.CONSUMED;
                    }
                });
                root.requestApplyInsets();
            } else {
                window.setStatusBarColor(PAGE_BG);
                int flags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    window.setNavigationBarColor(PAGE_BG);
                    flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                }
                window.getDecorView().setSystemUiVisibility(flags);
            }
        } catch (Throwable ignored) {
            // 기기별 시스템 바 API 차이로 앱이 종료되지 않도록 무시한다.
        }

        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(true);
        // file:///android_asset/ 페이지에서 로컬 저장(localStorage)·외부 API 요청·위치 API를 그대로 쓰게 한다
        s.setAllowFileAccessFromFileURLs(true);
        s.setAllowUniversalAccessFromFileURLs(true);
        s.setGeolocationEnabled(true);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        // 카메라를 탭하면 곧바로 재생되도록(사용자 제스처 요구 해제)
        s.setMediaPlaybackRequiresUserGesture(false);
        // CCTV 영상(m3u8·ts)이 http://cctvsec.ktict.co.kr/... 로 제공되어 혼합 콘텐츠를 허용한다
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);
        s.setLoadWithOverviewMode(false);
        s.setUseWideViewPort(false);
        s.setTextZoom(100);

        // 목록 API(ITS·경기도 GITS·서울 TOPIS·대구)만 중계하는 네이티브 GET/POST 브리지 (CORS 영향 없음)
        webView.addJavascriptInterface(new CctvBridge(), "AndroidCctv");

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onGeolocationPermissionsShowPrompt(String origin, GeolocationPermissions.Callback callback) {
                if (hasLocationPermission()) {
                    callback.invoke(origin, true, false);
                    return;
                }
                // 앞서 대기 중이던 요청이 있으면 거절 처리한다
                if (pendingGeoCallback != null) {
                    try {
                        pendingGeoCallback.invoke(pendingGeoOrigin, false, false);
                    } catch (Throwable ignored) {
                    }
                }
                pendingGeoCallback = callback;
                pendingGeoOrigin = origin;
                try {
                    geoPermissionRequestInFlight = true;
                    requestPermissions(new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    }, REQ_LOCATION);
                } catch (Throwable t) {
                    geoPermissionRequestInFlight = false;
                    pendingGeoCallback = null;
                    pendingGeoOrigin = null;
                    try {
                        callback.invoke(origin, false, false);
                    } catch (Throwable ignored) {
                    }
                }
            }

            @Override
            public void onGeolocationPermissionsHidePrompt() {
                // 권한 창이 닫힐 때(런타임 요청이 아닌 경우) 대기 중인 콜백을 정리한다
                if (!geoPermissionRequestInFlight && pendingGeoCallback != null) {
                    GeolocationPermissions.Callback cb = pendingGeoCallback;
                    String o = pendingGeoOrigin;
                    pendingGeoCallback = null;
                    pendingGeoOrigin = null;
                    try {
                        cb.invoke(o, false, false);
                    } catch (Throwable ignored) {
                    }
                }
            }
        });

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return handleUrl(request.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleUrl(Uri.parse(url));
            }
        });

        if (savedInstanceState == null || webView.restoreState(savedInstanceState) == null) {
            webView.loadUrl(START_URL);
        }
    }

    private boolean hasLocationPermission() {
        return checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQ_LOCATION) return;

        geoPermissionRequestInFlight = false;
        boolean granted = hasLocationPermission();
        if (grantResults != null) {
            for (int r : grantResults) {
                if (r == PackageManager.PERMISSION_GRANTED) granted = true;
            }
        }
        GeolocationPermissions.Callback cb = pendingGeoCallback;
        String origin = pendingGeoOrigin;
        pendingGeoCallback = null;
        pendingGeoOrigin = null;
        if (cb != null) {
            try {
                cb.invoke(origin, granted, false);
            } catch (Throwable ignored) {
            }
        }
    }

    /** ITS 가입·지도 링크·CCTV 영상 주소 등 http(s) 링크는 기본 브라우저/외부 앱에서 연다. */
    private boolean handleUrl(Uri uri) {
        if (uri == null) return true;
        String scheme = uri.getScheme();
        if ("file".equals(scheme) || "about".equals(scheme)) return false;
        if ("http".equals(scheme) || "https".equals(scheme)) {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            } catch (ActivityNotFoundException ignored) {
                // 열 수 있는 브라우저/앱이 없으면 그냥 무시한다
            }
            return true;
        }
        // javascript: 등 앱 안에서 열 수 없는 스킴은 가만히 둔다
        return true;
    }

    /**
     * 뒤로 가기: 앱 안에 열린 재생 창·설정 창·검색창이 있으면 그것부터 닫고,
     * 모두 닫혀 있을 때만 앱을 종료한다. (index.html의 window.__handleBack)
     */
    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (webView == null) {
            super.onBackPressed();
            return;
        }
        try {
            webView.evaluateJavascript(
                    "(function(){try{return window.__handleBack?String(window.__handleBack()):'false'}catch(e){return 'false'}})()",
                    new ValueCallback<String>() {
                        @Override
                        public void onReceiveValue(String value) {
                            boolean handled = "true".equals(value) || "\"true\"".equals(value);
                            if (!handled) {
                                try {
                                    MainActivity.super.onBackPressed();
                                } catch (Throwable ignored) {
                                }
                            }
                        }
                    });
        } catch (Throwable t) {
            try {
                super.onBackPressed();
            } catch (Throwable ignored) {
            }
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (webView != null) webView.saveState(outState);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) webView.onResume();
    }

    @Override
    protected void onPause() {
        if (webView != null) webView.onPause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (pendingGeoCallback != null) {
            try {
                pendingGeoCallback.invoke(pendingGeoOrigin, false, false);
            } catch (Throwable ignored) {
            }
            pendingGeoCallback = null;
            pendingGeoOrigin = null;
        }
        if (webView != null) {
            try {
                webView.removeJavascriptInterface("AndroidCctv");
            } catch (Throwable ignored) {
            }
            webView.loadUrl("about:blank");
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }

    // ---------------------------------------------------------------------------------------------
    // 목록 API 전용 네이티브 GET/POST 브리지
    //   JS: AndroidCctv.httpGetAsync(requestId, url)
    //       AndroidCctv.httpPostAsync(requestId, url, body)  — 서울 TOPIS 목록용(POST 폼)
    //   → window.__onNativeHttp(requestId, status, body, error)
    // ---------------------------------------------------------------------------------------------

    public class CctvBridge {

        @JavascriptInterface
        public void httpGetAsync(final String requestId, final String url) {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    doNativeGet(requestId, url);
                }
            }, "cctv-http").start();
        }

        @JavascriptInterface
        public void httpPostAsync(final String requestId, final String url, final String body) {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    doNativePost(requestId, url, body);
                }
            }, "cctv-http-post").start();
        }
    }

    private void doNativeGet(String requestId, String url) {
        int status = 0;
        String body = "";
        String error = "";
        HttpURLConnection conn = null;
        try {
            if (requestId == null || url == null || !isAllowedUrl(url)) {
                error = "blocked";
            } else {
                URL current = new URL(url);
                for (int hop = 0; hop <= MAX_REDIRECTS; hop++) {
                    // 리다이렉트도 허용한 주소 안일 때만 따라간다(요청·API 키가 다른 서버로 새지 않게).
                    if (!isAllowedUrl(current.toString())) {
                        error = "blocked_redirect";
                        status = 0;
                        break;
                    }
                    conn = (HttpURLConnection) current.openConnection();
                    conn.setConnectTimeout(6000);
                    conn.setReadTimeout(10000);
                    conn.setRequestMethod("GET");
                    conn.setInstanceFollowRedirects(false);
                    // ITS는 getType=json 이어도 XML·HTML을 돌려줄 때가 있어 XML도 받아들인다.
                    conn.setRequestProperty("Accept", "application/json, application/xml, text/xml, */*;q=0.8");
                    conn.setRequestProperty("Accept-Charset", "UTF-8");
                    int code = conn.getResponseCode();
                    String location = (code >= 300 && code < 400) ? conn.getHeaderField("Location") : null;
                    if (location != null && code != 304 && hop < MAX_REDIRECTS) {
                        URL next = new URL(current, location);
                        conn.disconnect();
                        conn = null;
                        current = next;
                        continue;
                    }
                    status = code;
                    InputStream in = null;
                    try {
                        in = (code >= 200 && code < 400) ? conn.getInputStream() : conn.getErrorStream();
                        body = readAll(in, charsetOf(conn.getContentType()));
                    } finally {
                        if (in != null) {
                            try {
                                in.close();
                            } catch (Throwable ignored) {
                            }
                        }
                    }
                    break;
                }
            }
        } catch (Throwable t) {
            error = t.getClass().getSimpleName() + ": " + String.valueOf(t.getMessage());
        } finally {
            if (conn != null) {
                try {
                    conn.disconnect();
                } catch (Throwable ignored) {
                }
            }
        }
        deliverNativeHttp(requestId, status, body, error);
    }

    /** 서울 TOPIS 목록처럼 POST 폼(pageIndex=..&pageSize=..)만 받는 요청을 대신 보낸다. */
    private void doNativePost(String requestId, String url, String body) {
        int status = 0;
        String respBody = "";
        String error = "";
        HttpURLConnection conn = null;
        try {
            if (requestId == null || url == null || !isAllowedUrl(url)) {
                error = "blocked";
            } else {
                URL current = new URL(url);
                byte[] payload = (body == null ? "" : body).getBytes(StandardCharsets.UTF_8);
                for (int hop = 0; hop <= MAX_REDIRECTS; hop++) {
                    // 리다이렉트도 허용한 주소 안일 때만 따라간다.
                    if (!isAllowedUrl(current.toString())) {
                        error = "blocked_redirect";
                        status = 0;
                        break;
                    }
                    conn = (HttpURLConnection) current.openConnection();
                    conn.setConnectTimeout(6000);
                    conn.setReadTimeout(12000);
                    conn.setRequestMethod("POST");
                    conn.setInstanceFollowRedirects(false);
                    conn.setDoOutput(true);
                    conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
                    conn.setRequestProperty("Accept", "application/json, */*;q=0.8");
                    conn.setRequestProperty("Accept-Charset", "UTF-8");
                    OutputStream out = null;
                    try {
                        out = conn.getOutputStream();
                        out.write(payload);
                        out.flush();
                    } finally {
                        if (out != null) {
                            try {
                                out.close();
                            } catch (Throwable ignored) {
                            }
                        }
                    }
                    int code = conn.getResponseCode();
                    String location = (code >= 300 && code < 400) ? conn.getHeaderField("Location") : null;
                    if (location != null && code != 304 && hop < MAX_REDIRECTS) {
                        URL next = new URL(current, location);
                        conn.disconnect();
                        conn = null;
                        current = next;
                        continue;
                    }
                    status = code;
                    InputStream in = null;
                    try {
                        in = (code >= 200 && code < 400) ? conn.getInputStream() : conn.getErrorStream();
                        respBody = readAll(in, charsetOf(conn.getContentType()));
                    } finally {
                        if (in != null) {
                            try {
                                in.close();
                            } catch (Throwable ignored) {
                            }
                        }
                    }
                    break;
                }
            }
        } catch (Throwable t) {
            error = t.getClass().getSimpleName() + ": " + String.valueOf(t.getMessage());
        } finally {
            if (conn != null) {
                try {
                    conn.disconnect();
                } catch (Throwable ignored) {
                }
            }
        }
        deliverNativeHttp(requestId, status, respBody, error);
    }

    private void deliverNativeHttp(final String requestId, final int status, final String body, final String error) {
        if (requestId == null) return;
        final String js;
        try {
            // JSONObject.quote 결과는 JS 문자열 리터럴로 그대로 쓸 수 있다.
            // 구형 WebView에서 줄바꿈으로 해석될 수 있는 U+2028/U+2029만 추가로 막는다.
            String quotedBody = JSONObject.quote(body == null ? "" : body)
                    .replace(String.valueOf((char) 0x2028), "\\u2028")
                    .replace(String.valueOf((char) 0x2029), "\\u2029");
            js = "window.__onNativeHttp && window.__onNativeHttp("
                    + JSONObject.quote(requestId) + ","
                    + status + ","
                    + quotedBody + ","
                    + JSONObject.quote(error == null ? "" : error) + ")";
        } catch (Throwable t) {
            return;
        }
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (webView != null) {
                    try {
                        webView.evaluateJavascript(js, null);
                    } catch (Throwable ignored) {
                    }
                }
            }
        });
    }

    /** Content-Type 헤더의 charset(예: application/xml; charset=utf-8)을 꺼낸다. 없으면 null. */
    private static String charsetOf(String contentType) {
        if (contentType == null) return null;
        String[] parts = contentType.split(";");
        for (int i = 1; i < parts.length; i++) {
            String p = parts[i].trim();
            if (p.toLowerCase(Locale.ROOT).startsWith("charset=")) {
                String cs = p.substring(8).trim();
                if (cs.length() > 1 && cs.startsWith("\"") && cs.endsWith("\"")) {
                    cs = cs.substring(1, cs.length() - 1);
                }
                if (cs.length() > 0) return cs;
            }
        }
        return null;
    }

    private static String readAll(InputStream in, String charset) throws IOException {
        if (in == null) return "";
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) != -1) {
            bos.write(buf, 0, n);
        }
        byte[] bytes = bos.toByteArray();
        // 기본은 UTF-8 (BOM이 남아 있으면 JS 쪽 parseItsText가 벗겨 낸다)
        Charset cs = StandardCharsets.UTF_8;
        if (charset != null) {
            try {
                cs = Charset.forName(charset);
            } catch (Throwable ignored) {
                cs = StandardCharsets.UTF_8;
            }
        }
        return new String(bytes, cs);
    }
}
