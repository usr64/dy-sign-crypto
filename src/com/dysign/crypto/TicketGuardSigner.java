package com.dysign.crypto;

import java.io.ByteArrayInputStream;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.AlgorithmParameters;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.interfaces.ECPublicKey;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.ECParameterSpec;
import java.security.spec.ECPoint;
import java.security.spec.ECPrivateKeySpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.crypto.KeyAgreement;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public final class TicketGuardSigner {

    public static final class ReeKeyPair {
        public final PrivateKey privateKey;
        public final String publicKeyUncompressedBase64;
        public final String privateKeyPkcs8Base64;

        public ReeKeyPair(PrivateKey privateKey, String publicKeyUncompressedBase64, String privateKeyPkcs8Base64) {
            this.privateKey = privateKey;
            this.publicKeyUncompressedBase64 = publicKeyUncompressedBase64;
            this.privateKeyPkcs8Base64 = privateKeyPkcs8Base64;
        }
    }

    private TicketGuardSigner() {}

    public static ReeKeyPair generateReeKeyPair() throws Exception {
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("EC");
        kpg.initialize(new ECGenParameterSpec("secp256r1"));
        KeyPair kp = kpg.generateKeyPair();
        ECPublicKey ep = (ECPublicKey) kp.getPublic();
        ECPoint w = ep.getW();
        byte[] pub65 = new byte[65];
        pub65[0] = 0x04;
        copyUnsigned32(w.getAffineX(), pub65, 1);
        copyUnsigned32(w.getAffineY(), pub65, 33);
        String pubB64 = Base64.getEncoder().encodeToString(pub65);
        String privB64 = Base64.getEncoder().encodeToString(kp.getPrivate().getEncoded());
        return new ReeKeyPair(kp.getPrivate(), pubB64, privB64);
    }

    public static PrivateKey loadEcPrivateKeyFromHex(String hexScalar) throws Exception {
        AlgorithmParameters ap = AlgorithmParameters.getInstance("EC");
        ap.init(new ECGenParameterSpec("secp256r1"));
        ECParameterSpec params = ap.getParameterSpec(ECParameterSpec.class);
        return KeyFactory.getInstance("EC").generatePrivate(new ECPrivateKeySpec(new BigInteger(hexScalar, 16), params));
    }

    public static PrivateKey loadPkcs8PrivateKeyFromPem(String pem) throws Exception {
        StringBuilder sb = new StringBuilder();
        for (String line : pem.split("\\r?\\n")) {
            if (line.startsWith("-----")) continue;
            sb.append(line.trim());
        }
        byte[] der = Base64.getDecoder().decode(sb.toString());
        return KeyFactory.getInstance("EC").generatePrivate(new PKCS8EncodedKeySpec(der));
    }

    public static PublicKey loadPublicKeyFromCertPem(String certPem) throws Exception {
        CertificateFactory cf = CertificateFactory.getInstance("X.509");
        X509Certificate cert = (X509Certificate) cf.generateCertificate(
                new ByteArrayInputStream(certPem.getBytes(StandardCharsets.UTF_8)));
        return cert.getPublicKey();
    }

    public static Map<String, String> buildProviderHeaders(String reePublicKeyB64, String displayOsVersion) {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("bd-ticket-guard-ree-public-key", reePublicKeyB64);
        headers.put("bd-ticket-guard-tee-status", "0");
        headers.put("bd-ticket-guard-version", "3");
        headers.put("bd-ticket-guard-iteration-version", "2");
        headers.put("bd-ticket-guard-display-os-version", displayOsVersion);
        return headers;
    }

    public static String signReeClientData(
            PrivateKey reePrivateKey,
            String token,
            String path,
            String tsSignRee,
            long timestampSec
    ) throws Exception {
        String p = normalizePath(path);
        String content = "ticket=" + token + "&path=" + p + "&timestamp=" + timestampSec;
        Signature sig = Signature.getInstance("SHA256withECDSA");
        sig.initSign(reePrivateKey);
        sig.update(content.getBytes(StandardCharsets.UTF_8));
        String reqSignRee = Base64.getEncoder().encodeToString(sig.sign());
        String json = "{"
                + "\"req_content\":\"ticket,path,timestamp\","
                + "\"timestamp\":" + timestampSec + ","
                + "\"ts_sign\":\"\","
                + "\"ts_sign_ree\":\"" + esc(tsSignRee) + "\","
                + "\"req_sign\":\"\","
                + "\"req_sign_ree\":\"" + esc(reqSignRee) + "\""
                + "}";
        return Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));
    }

    public static String signFullClientData(
            PrivateKey clientCertPrivateKey,
            PrivateKey reePrivateKey,
            PublicKey serverPublicKey,
            String token,
            String path,
            String tsSign,
            String tsSignRee,
            long timestampSec
    ) throws Exception {
        String p = normalizePath(path);
        String content = "ticket=" + token + "&path=" + p + "&timestamp=" + timestampSec;
        byte[] cb = content.getBytes(StandardCharsets.UTF_8);

        Signature sig = Signature.getInstance("SHA256withECDSA");
        sig.initSign(clientCertPrivateKey);
        sig.update(cb);
        String reqSign = Base64.getEncoder().encodeToString(sig.sign());

        KeyAgreement ka = KeyAgreement.getInstance("ECDH");
        ka.init(reePrivateKey);
        ka.doPhase(serverPublicKey, true);
        byte[] shared = ka.generateSecret();
        if (shared.length < 32) {
            byte[] pad = new byte[32];
            System.arraycopy(shared, 0, pad, 32 - shared.length, shared.length);
            shared = pad;
        }
        byte[] prk = hmacSha256(new byte[32], shared);
        byte[] hk = hmacSha256(prk, new byte[]{1});
        String reqSignRee = Base64.getEncoder().encodeToString(hmacSha256(hk, cb));

        String json = "{"
                + "\"req_content\":\"ticket,path,timestamp\","
                + "\"timestamp\":" + timestampSec + ","
                + "\"ts_sign\":\"" + esc(tsSign) + "\","
                + "\"ts_sign_ree\":\"" + esc(tsSignRee) + "\","
                + "\"req_sign\":\"" + esc(reqSign) + "\","
                + "\"req_sign_ree\":\"" + esc(reqSignRee) + "\""
                + "}";
        return Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));
    }

    private static byte[] hmacSha256(byte[] key, byte[] data) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key, "HmacSHA256"));
        return mac.doFinal(data);
    }

    private static void copyUnsigned32(BigInteger bi, byte[] dst, int off) {
        byte[] src = bi.toByteArray();
        int len = Math.min(32, src.length);
        int srcPos = Math.max(0, src.length - 32);
        int dstPos = off + (32 - len);
        System.arraycopy(src, srcPos, dst, dstPos, len);
    }

    private static String normalizePath(String path) {
        if (path == null || path.isEmpty()) return "";
        return path.startsWith("/") ? path : "/" + path;
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
