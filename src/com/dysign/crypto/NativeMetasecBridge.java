package com.dysign.crypto;

import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;

public final class NativeMetasecBridge {

    public static final String DEFAULT_AID = "1128";
    public static final String DEFAULT_SDK_VERSION = "v04.09.07.03-bugfix";
    public static final String DEFAULT_LICENSE_36 = "bo95dJizD1WFcV03zOuLzN5Pn1sFtVa3szqiVQmflMJTNW0p0Kpqfw8D4i0zUlfrou4kuYt/i0521YRygM83dwv/wn3DD+TMJF+QFzW9wb8Qq2/1B4jPMbObrDNdyMMukpAYqy1fLWtbLGVIPxsFsZegwQy5lsRX9h49PH/Qx8MwgYvWvH7ZTFLV28LwTWZiljQyBPaBE+TsyumEu0Y+JRkeidHFEYcVs0yRoa+xC004hugQhdPupIt6dBiWA4phsB3fNJZjFTAKGE1lPB4gzt6Qf+FmlgZBbRvT8zekxTV2HZ5dUvSutB2/0QpbHKAvWL4DRA==";

    private static volatile boolean initialized = false;
    private static Method method36;
    private static long handle36 = 0L;
    private static Method method326;
    private static long handle326 = 0L;

    private NativeMetasecBridge() {}

    public static String buildConfigJson(String aid, String license, String sdkVersion, String deviceId, String installId, String sessionId) {
        return "[\"" + esc(aid) + "\",\"\",\"\",\"" + esc(license) + "\",\"" + esc(sdkVersion)
                + "\",\"\",\"" + esc(deviceId) + "\",\"\",\"" + esc(installId) + "\",\"" + esc(sessionId)
                + "\",\"0\",\"-1\",\"99999\",\"" + esc(deviceId) + "\",\"1\",[],[\"tk_key\",\"douyin\"]]";
    }

    public static String buildDefaultConfig(String deviceId, String installId, String sessionId) {
        return buildConfigJson(DEFAULT_AID, DEFAULT_LICENSE_36, DEFAULT_SDK_VERSION, deviceId, installId, sessionId);
    }

    public static boolean initDefault(Object androidContext, String deviceId, String installId, String sessionId) {
        return init(androidContext, "metasec_ml", DEFAULT_AID, buildDefaultConfig(deviceId, installId, sessionId));
    }

    public static synchronized boolean init(Object androidContext, String libName, String aid, String configJson) {
        if (initialized) return true;
        loadNativeOnce(libName);
        if (init36(androidContext, configJson)) return true;
        return init326(androidContext, libName, aid, configJson);
    }

    private static boolean init36(Object androidContext, String configJson) {
        try {
            Class<?> p2 = Class.forName("ms.bd.c.p2");
            Method m = p2.getMethod("a", int.class, int.class, long.class, String.class, Object.class);
            Object appCtx = androidContext.getClass().getMethod("getApplicationContext").invoke(androidContext);
            m.invoke(null, 16777219, 0, 0L, null, appCtx);
            m.invoke(null, 67108865, 0, 0L, configJson, null);
            Object h = m.invoke(null, 67108866, 0, 0L, null, null);
            if (h instanceof Number && ((Number) h).longValue() != 0L) {
                method36 = m;
                handle36 = ((Number) h).longValue();
                initialized = true;
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static boolean init326(Object androidContext, String libName, String aid, String configJson) {
        try {
            Class<?> p2 = Class.forName("ms.bd.c.p2");
            Class<?> ctxClass = Class.forName("android.content.Context");
            p2.getMethod("a", ctxClass, String.class, boolean.class).invoke(null, androidContext, libName, false);
            Class<?> bClass = Class.forName("ms.bd.c.b");
            Object ok = bClass.getMethod("a", int.class, String.class).invoke(null, 67108865, configJson);
            if (!Boolean.TRUE.equals(ok)) return false;
            Object h = bClass.getMethod("a", int.class, String.class).invoke(null, 67108866, aid);
            if (!(h instanceof Number) || ((Number) h).longValue() == 0L) return false;
            handle326 = ((Number) h).longValue();
            method326 = Class.forName("ms.bd.c.m").getMethod("a", int.class, int.class, long.class, String.class, Object.class);
            initialized = true;
            return true;
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static synchronized void reconfigure(String aid, String configJson) throws Exception {
        if (!initialized) return;
        if (method326 != null) {
            Class<?> bClass = Class.forName("ms.bd.c.b");
            bClass.getMethod("a", int.class, String.class).invoke(null, 67108865, configJson);
            Object h = bClass.getMethod("a", int.class, String.class).invoke(null, 67108866, aid);
            if (h instanceof Number && ((Number) h).longValue() != 0L) {
                handle326 = ((Number) h).longValue();
            }
        } else if (method36 != null) {
            method36.invoke(null, 67108865, 0, 0L, configJson, null);
            Object h = method36.invoke(null, 67108866, 0, 0L, null, null);
            if (h instanceof Number && ((Number) h).longValue() != 0L) {
                handle36 = ((Number) h).longValue();
            }
        }
    }

    public static Map<String, String> sign(String url, byte[] body) throws Exception {
        byte[] payload = body == null ? new byte[0] : body;
        Object raw;
        if (method326 != null && handle326 != 0L) {
            raw = method326.invoke(null, 33554438, 0, handle326, url, payload);
        } else if (method36 != null && handle36 != 0L) {
            raw = method36.invoke(null, 33554438, 0, handle36, url, payload);
        } else {
            throw new IllegalStateException("NativeMetasecBridge not initialized");
        }
        Map<String, String> out = new LinkedHashMap<>();
        if (raw instanceof String[]) {
            String[] arr = (String[]) raw;
            for (int i = 0; i + 1 < arr.length; i += 2) {
                out.put(arr[i], arr[i + 1]);
            }
        }
        return out;
    }

    private static void loadNativeOnce(String libName) {
        try {
            Class<?> lib = Class.forName("com.bytedance.librarian.Librarian");
            lib.getMethod("LIZLLL", String.class).invoke(null, libName);
            return;
        } catch (Throwable ignored) {
        }
        System.loadLibrary(libName);
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
