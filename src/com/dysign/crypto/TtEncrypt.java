package com.dysign.crypto;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.UUID;
import java.util.zip.GZIPOutputStream;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public final class TtEncrypt {

    public static final byte[] TT_MAGIC = new byte[]{0x74, 0x63, 0x05, 0x10, 0x00, 0x00};
    private static final byte[] TT_KDF_SALT = new byte[]{
            (byte) 0x4D, (byte) 0xD4, (byte) 0xC2, (byte) 0xE6, (byte) 0xB8, (byte) 0x31, (byte) 0x62, (byte) 0x09,
            (byte) 0x0E, (byte) 0x52, (byte) 0xB3, (byte) 0xC7, (byte) 0xA6, (byte) 0x73, (byte) 0x3B, (byte) 0xA4,
            (byte) 0x1C, (byte) 0xB2, (byte) 0x46, (byte) 0x2B, (byte) 0x82, (byte) 0x9A, (byte) 0xB5, (byte) 0x8A,
            (byte) 0x19, (byte) 0x6B, (byte) 0x39, (byte) 0xDB, (byte) 0x57, (byte) 0x17, (byte) 0x75, (byte) 0x24,
            (byte) 0xF4, (byte) 0x9B, (byte) 0xAF, (byte) 0x7F, (byte) 0x08, (byte) 0xE8, (byte) 0xD6, (byte) 0x8D,
            (byte) 0x26, (byte) 0xA7, (byte) 0x2E, (byte) 0x37, (byte) 0xC1, (byte) 0xA9, (byte) 0x5A, (byte) 0x2F,
            (byte) 0x1F, (byte) 0x05, (byte) 0xA5, (byte) 0x18, (byte) 0x92, (byte) 0xAE, (byte) 0xF2, (byte) 0x94,
            (byte) 0x97, (byte) 0x32, (byte) 0xB6, (byte) 0x2A, (byte) 0x38, (byte) 0xAA, (byte) 0xDD, (byte) 0x58
    };
    private static final SecureRandom RNG = new SecureRandom();

    private TtEncrypt() {}

    public static byte[] gzip(byte[] raw) throws Exception {
        ByteArrayOutputStream bo = new ByteArrayOutputStream(raw.length);
        try (GZIPOutputStream gz = new GZIPOutputStream(bo)) {
            gz.write(raw);
        }
        byte[] out = bo.toByteArray();
        if (out.length >= 10) out[9] = (byte) 0xFF;
        return out;
    }

    public static byte[] encrypt(byte[] raw) throws Exception {
        byte[] ks = new byte[32];
        RNG.nextBytes(ks);
        return encryptWithKeystream(raw, ks);
    }

    public static byte[] encryptWithKeystream(byte[] raw, byte[] ks) throws Exception {
        if (ks == null || ks.length != 32) {
            throw new IllegalArgumentException("keystream must be 32 bytes");
        }
        MessageDigest sha512 = MessageDigest.getInstance("SHA-512");
        byte[] h1 = sha512.digest(ks);
        sha512.reset();
        sha512.update(h1);
        sha512.update(TT_KDF_SALT);
        byte[] h2 = sha512.digest();
        byte[] key = new byte[16];
        byte[] iv = new byte[16];
        System.arraycopy(h2, 0, key, 0, 16);
        System.arraycopy(h2, 16, iv, 0, 16);

        sha512.reset();
        byte[] rawHash = sha512.digest(raw);
        byte[] pt = new byte[64 + raw.length];
        System.arraycopy(rawHash, 0, pt, 0, 64);
        System.arraycopy(raw, 0, pt, 64, raw.length);

        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, "AES"), new IvParameterSpec(iv));
        byte[] ct = cipher.doFinal(pt);

        byte[] out = new byte[TT_MAGIC.length + ks.length + ct.length];
        System.arraycopy(TT_MAGIC, 0, out, 0, TT_MAGIC.length);
        System.arraycopy(ks, 0, out, TT_MAGIC.length, ks.length);
        System.arraycopy(ct, 0, out, TT_MAGIC.length + ks.length, ct.length);
        return out;
    }

    public static byte[] encryptGzipJson(String json) throws Exception {
        return encrypt(gzip(json.getBytes(StandardCharsets.UTF_8)));
    }

    public static String buildDeviceRegisterPayload(
            String model,
            String brand,
            String manufacturer,
            String osVersion,
            int osApi,
            String resolutionHxW,
            int dpi,
            String rom,
            String buildId,
            String sigHash
    ) {
        String openudid = randomHex(8);
        String clientudid = UUID.randomUUID().toString();
        String cdid = UUID.randomUUID().toString();
        long nowMs = System.currentTimeMillis();
        return "{"
                + "\"magic_tag\":\"ss_app_log\","
                + "\"header\":{"
                + "\"aid\":1128,"
                + "\"app_name\":\"aweme\","
                + "\"version_code\":360000,"
                + "\"version_name\":\"36.0.0\","
                + "\"manifest_version_code\":360000,"
                + "\"update_version_code\":36000100,"
                + "\"device_platform\":\"android\","
                + "\"device_type\":\"" + esc(model) + "\","
                + "\"device_brand\":\"" + esc(brand) + "\","
                + "\"device_manufacturer\":\"" + esc(manufacturer) + "\","
                + "\"device_model\":\"" + esc(model) + "\","
                + "\"os\":\"Android\","
                + "\"os_api\":" + osApi + ","
                + "\"os_version\":\"" + esc(osVersion) + "\","
                + "\"resolution\":\"" + esc(resolutionHxW) + "\","
                + "\"dpi\":" + dpi + ","
                + "\"density_dpi\":" + dpi + ","
                + "\"language\":\"zh\","
                + "\"region\":\"CN\","
                + "\"app_language\":\"zh\","
                + "\"app_region\":\"CN\","
                + "\"access\":\"wifi\","
                + "\"ac\":\"wifi\","
                + "\"channel\":\"douyin-huidu-gw-huidu-3600\","
                + "\"package\":\"com.ss.android.ugc.aweme\","
                + "\"openudid\":\"" + openudid + "\","
                + "\"clientudid\":\"" + clientudid + "\","
                + "\"cdid\":\"" + cdid + "\","
                + "\"mcc_mnc\":\"46000\","
                + "\"sim_region\":\"cn\","
                + "\"timezone\":8,"
                + "\"tz_name\":\"Asia/Shanghai\","
                + "\"tz_offset\":28800,"
                + "\"cpu_abi\":\"arm64-v8a\","
                + "\"rom\":\"" + esc(rom) + "\","
                + "\"rom_version\":\"" + esc(buildId) + " release-keys\","
                + "\"sdk_target_version\":34,"
                + "\"release_build\":\"" + esc(buildId) + "\","
                + "\"sig_hash\":\"" + esc(sigHash) + "\","
                + "\"new_user_mode\":0,"
                + "\"not_request_sender\":0"
                + "},"
                + "\"_gen_time\":" + nowMs
                + "}";
    }

    public static String postDeviceRegister(String endpointBase, String payloadJson, String userAgent) throws Exception {
        String url = endpointBase + "?req_id=" + randomHex(8) + "&tt_data=a";
        byte[] body = encryptGzipJson(payloadJson);
        HttpURLConnection con = (HttpURLConnection) new URL(url).openConnection();
        InputStream is = null;
        try {
            con.setRequestMethod("POST");
            con.setConnectTimeout(12000);
            con.setReadTimeout(15000);
            con.setDoOutput(true);
            con.setRequestProperty("Content-Type", "application/octet-stream;tt-data=a");
            con.setRequestProperty("log-encode-type", "gzip");
            con.setRequestProperty("User-Agent", userAgent);
            try (OutputStream os = con.getOutputStream()) {
                os.write(body);
            }
            int code = con.getResponseCode();
            is = code >= 400 ? con.getErrorStream() : con.getInputStream();
            ByteArrayOutputStream bo = new ByteArrayOutputStream(1024);
            if (is != null) {
                byte[] buf = new byte[4096];
                int n;
                while ((n = is.read(buf)) > 0) bo.write(buf, 0, n);
            }
            return new String(bo.toByteArray(), StandardCharsets.UTF_8);
        } finally {
            if (is != null) try { is.close(); } catch (Throwable ignored) {}
            try { con.disconnect(); } catch (Throwable ignored) {}
        }
    }

    public static String randomHex(int byteLen) {
        byte[] b = new byte[byteLen];
        RNG.nextBytes(b);
        StringBuilder sb = new StringBuilder(byteLen * 2);
        for (byte x : b) sb.append(String.format("%02x", x & 0xff));
        return sb.toString();
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
