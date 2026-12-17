package examples;

import com.dysign.crypto.BdtCrypto;
import com.dysign.crypto.NativeMetasecBridge;
import com.dysign.crypto.Signer;
import com.dysign.crypto.TicketGuardSigner;
import com.dysign.crypto.TtEncrypt;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

public final class UsageExample {

    public static void main(String[] args) throws Exception {
        long now = System.currentTimeMillis();

        Signer.S ctx = new Signer.S();
        ctx.aid = "1128";
        ctx.clockNow = now;
        ctx.processStarted = now;
        byte[] nonce = new byte[18];
        new SecureRandom().nextBytes(nonce);
        ctx.processNonce = Base64.getUrlEncoder().withoutPadding().encodeToString(nonce);
        ctx.device.put("device_id", "1000000000000000");
        ctx.device.put("iid", "1000000000000001");
        ctx.device.put("version_name", "36.0.0");
        ctx.device.put("device_type", "23013RK75C");
        ctx.device.put("device_brand", "Redmi");
        ctx.device.put("device_manufacturer", "Xiaomi");
        ctx.device.put("os_version", "14");
        ctx.device.put("os_api", "34");

        LinkedHashMap<String, String> params = new LinkedHashMap<>();
        params.put("aid", "1128");
        params.put("version_code", "360000");
        params.put("device_id", "1000000000000000");
        params.put("iid", "1000000000000001");

        String ua = "com.ss.android.ugc.aweme/360000 (Linux; U; Android 14; zh_CN; 23013RK75C; Build/UKQ1.230804.001)";
        Signer.Req signed = Signer.sign(ctx, "https://aweme.snssdk.com/aweme/v2/fall/feed/", params, null, ua, "601292");
        System.out.println("Signed URL: " + signed.url);
        System.out.println("x-gorgon:   " + signed.headers.get("x-gorgon"));
        System.out.println("x-helios:   " + signed.headers.get("x-helios"));
        System.out.println("x-medusa:   " + signed.headers.get("x-medusa"));

        String regJson = TtEncrypt.buildDeviceRegisterPayload(
                "23013RK75C", "Redmi", "Xiaomi", "14", 34,
                "3200x1440", 560, "V816.0.8.0.UMN", "UKQ1.230804.001",
                "aea615ab910015038f73c47e45d21466"
        );
        byte[] ttCipher = TtEncrypt.encryptGzipJson(regJson);
        System.out.println("ttEncrypt bytes: " + ttCipher.length);

        String bdtCipher = BdtCrypto.encryptBdtReport("{\"data_type\":\"pre_collect\"}", "sample_detail");
        System.out.println("bdtEncrypt len:  " + bdtCipher.length());

        String xored = BdtCrypto.xor5Encode("+86 13800138000");
        System.out.println("xor5 roundtrip:  " + BdtCrypto.xor5Decode(xored));

        TicketGuardSigner.ReeKeyPair kp = TicketGuardSigner.generateReeKeyPair();
        Map<String, String> tgHeaders = TicketGuardSigner.buildProviderHeaders(kp.publicKeyUncompressedBase64, "UKQ1.230804.001");
        String clientData = TicketGuardSigner.signReeClientData(kp.privateKey, "sample_token", "/v1/message/send", "ts_sign_ree_sample", now / 1000L);
        System.out.println("TicketGuard headers: " + tgHeaders.keySet() + ", clientDataLen=" + clientData.length());

        String msCfg = NativeMetasecBridge.buildConfigJson("1128", "<LICENSE>", "v04.09.07.03-bugfix", "1000000000000000", "1000000000000001", "");
        System.out.println("Metasec CFG len: " + msCfg.length() + ", sm3 hex=" + Signer.hexs(Signer.sm3("hello".getBytes(StandardCharsets.UTF_8))));
    }
}
