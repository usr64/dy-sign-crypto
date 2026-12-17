package com;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.Uri;
import android.os.Bundle;
import android.os.Looper;
import android.provider.Settings;
import android.webkit.WebSettings;

import java.io.File;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.util.regex.Pattern;

import org.json.JSONObject;

public class GlobalProxyLancet {
    public static Bundle com_bytedance_sysoptimizer_BadParcelableLancet_getBundleExtra(Intent intent, String str) {
        return intent.getBundleExtra(str);
    }

    public static Process com_ss_android_ugc_aweme_lancet_ExecLancet_exec(Runtime runtime, String str) throws Exception {
        return runtime.exec(str);
    }

    public static boolean com_ss_android_ugc_aweme_lancet_FileLancet_delete(File file) {
        return file.delete();
    }

    public static Cursor com_ss_android_ugc_aweme_lancet_FileLancet_query_com_bytedance_alliance_lancet_AllianceProcessIsolateLancet_query(
            ContentResolver cr, Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        return cr.query(uri, projection, selection, selectionArgs, sortOrder);
    }

    public static void com_ss_android_ugc_aweme_lancet_LoadSoLancet_loadLibrary_com_ss_android_ugc_aweme_lancet_JatoBoostLancet_loadLibrary(String str) {
        System.loadLibrary(str);
    }

    public static void com_ss_android_ugc_aweme_lancet_LoadSoLancet_load_com_ss_android_ugc_aweme_lancet_JatoBoostLancet_load(String str) {
        System.load(str);
    }

    public static Looper com_ss_android_ugc_aweme_lancet_MainLooperLancet_getMainLooper() {
        return Looper.getMainLooper();
    }

    public static String com_ss_android_ugc_aweme_lancet_MemoryOptLancet_toString(JSONObject obj) {
        return obj == null ? null : obj.toString();
    }

    public static Object com_ss_android_ugc_aweme_lancet_MethodLancet_invoke(Method method, Object target, Object[] args) throws Exception {
        return method.invoke(target, args);
    }

    public static PackageInfo com_ss_android_ugc_aweme_lancet_PackageManagerLancet_getPackageInfo(PackageManager pm, String pkg, int flags) throws Exception {
        return pm.getPackageInfo(pkg, flags);
    }

    public static Pattern com_ss_android_ugc_aweme_lancet_PatternProtectLancet_compile(String regex) {
        return Pattern.compile(regex);
    }

    public static Intent com_ss_android_ugc_aweme_lancet_ReceiverTarget34Lancet_registerReceiver_com_bytedance_sysoptimizer_ReceiverRegisterLancet_registerReceiver(
            Context context, BroadcastReceiver receiver, IntentFilter filter) {
        return context.registerReceiver(receiver, filter);
    }

    public static boolean com_ss_android_ugc_aweme_lancet_StartServiceLancet_bindService(Context context, Intent intent, ServiceConnection conn, int flags) {
        return context.bindService(intent, conn, flags);
    }

    public static ComponentName com_ss_android_ugc_aweme_lancet_StartServiceLancet_startService(Context context, Intent intent) {
        return context.startService(intent);
    }

    public static void com_ss_android_ugc_aweme_lancet_ThrowableLancet_thrPrintStackTrace(Throwable th) {
        th.printStackTrace();
    }

    public static Sensor com_ss_android_ugc_aweme_lancet_UserPrivacyLancet_getDefaultSensor(SensorManager sm, int type) {
        return sm.getDefaultSensor(type);
    }

    public static String com_ss_android_ugc_aweme_lancet_UserPrivacyLancet_getString(ContentResolver cr, String name) {
        return Settings.System.getString(cr, name);
    }

    public static File com_ss_android_ugc_aweme_lancet_ipc_FileDirLancet_getFilesDir(Context context) {
        return context.getFilesDir();
    }

    public static Network com_ss_android_ugc_aweme_lancet_network_ConnecttivityManagerLancet_getActiveNetwork(ConnectivityManager cm) {
        return cm.getActiveNetwork();
    }

    public static String com_ss_android_ugc_aweme_lancet_webview_WebSettingsLancet_getDefaultUserAgent(Context context) {
        return WebSettings.getDefaultUserAgent(context);
    }

    public static InputStream com_ss_android_ugc_aweme_net_lancet_UrlConnectionLancet_getInputStream(HttpURLConnection conn) throws Exception {
        return conn.getInputStream();
    }

    public static int com_ss_android_ugc_aweme_net_lancet_UrlConnectionLancet_getResponseCode(HttpURLConnection conn) throws Exception {
        return conn.getResponseCode();
    }

    public static URLConnection com_ss_android_ugc_aweme_net_lancet_UrlConnectionLancet_openConnection(URL url) throws Exception {
        return url.openConnection();
    }

    public static void com_ss_android_ugc_aweme_net_lancet_UrlConnectionLancet_setRequestProperty(HttpURLConnection conn, String key, String value) {
        conn.setRequestProperty(key, value);
    }
}
