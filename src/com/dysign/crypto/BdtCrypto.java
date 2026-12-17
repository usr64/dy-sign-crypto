package com.dysign.crypto;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public final class BdtCrypto {

    private static final String KEY_ALPHA = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final byte[] BDT_MAGIC = new byte[]{116, 99, 6, 16, 0, 0};
    private static final SecureRandom RNG = new SecureRandom();

    private BdtCrypto() {}

    public static String encryptBdtReport(String payloadJson, String detail) throws Exception {
        char[] kc = new char[32];
        for (int i = 0; i < 32; i++) {
            kc[i] = KEY_ALPHA.charAt(RNG.nextInt(KEY_ALPHA.length()));
        }
        String key = new String(kc);
        byte[] detailMd5 = MessageDigest.getInstance("MD5").digest(detail.getBytes(StandardCharsets.UTF_8));
        MessageDigest sha = MessageDigest.getInstance("SHA-512");
        sha.update(MessageDigest.getInstance("SHA-512").digest(key.getBytes(StandardCharsets.UTF_8)));
        sha.update(detailMd5);
        byte[] dig = sha.digest();
        byte[] aesKey = new byte[32];
        System.arraycopy(dig, 0, aesKey, 0, 32);
        byte[] iv = new byte[12];
        System.arraycopy(dig, 32, iv, 0, 12);

        byte[] pb = payloadJson.getBytes(StandardCharsets.UTF_8);
        byte[] psha = MessageDigest.getInstance("SHA-512").digest(pb);
        byte[] plain = new byte[psha.length + pb.length];
        System.arraycopy(psha, 0, plain, 0, psha.length);
        System.arraycopy(pb, 0, plain, psha.length, pb.length);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(aesKey, "AES"), new GCMParameterSpec(128, iv));
        byte[] ct = cipher.doFinal(plain);

        ByteArrayOutputStream out = new ByteArrayOutputStream(BDT_MAGIC.length + 32 + ct.length);
        out.write(BDT_MAGIC);
        out.write(key.getBytes(StandardCharsets.UTF_8));
        out.write(ct);
        return Base64.getEncoder().encodeToString(out.toByteArray());
    }

    public static String xor5Encode(String s) {
        byte[] b = s.getBytes(StandardCharsets.UTF_8);
        StringBuilder sb = new StringBuilder(b.length * 2);
        for (byte x : b) {
            sb.append(String.format("%02x", (x ^ 5) & 0xff));
        }
        return sb.toString();
    }

    public static String xor5Decode(String hex) {
        byte[] raw = unhex(hex);
        for (int i = 0; i < raw.length; i++) {
            raw[i] = (byte) ((raw[i] ^ 5) & 0xff);
        }
        return new String(raw, StandardCharsets.UTF_8);
    }

    public static byte[] decryptImAesGcm(byte[] encrypted, String skeyHex) throws Exception {
        byte[] key = unhex(skeyHex);
        if (key.length != 16 && key.length != 32) {
            throw new IllegalArgumentException("AES key must be 16 or 32 bytes");
        }
        if (encrypted == null || encrypted.length <= 12) {
            throw new IllegalArgumentException("ciphertext too short");
        }
        byte[] iv = new byte[12];
        System.arraycopy(encrypted, 0, iv, 0, 12);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, iv));
        return cipher.doFinal(encrypted, 12, encrypted.length - 12);
    }

    public static byte[] unhex(String s) {
        int n = s.length() / 2;
        byte[] out = new byte[n];
        for (int i = 0; i < n; i++) {
            out[i] = (byte) Integer.parseInt(s.substring(i * 2, i * 2 + 2), 16);
        }
        return out;
    }
}
