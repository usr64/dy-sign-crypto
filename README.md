# dy-sign-crypto

纯标准 Java 实现的抖音协议加解密与请求签名工具集（零第三方依赖），涵盖请求头签名、`ttEncrypt`、`bdtEncrypt`、`TicketGuard v3`、表单 `xor5`、IM AES-GCM 解密以及 Android `libmetasec_ml.so` 反射桥接。仓库同时附带可直接使用的 `libmetasec_ml.so` 与裁剪版 metasec SDK dex。

> 本项目仅用于安全研究与协议学习，源码已脱敏，不含任何私人账号会话或固定设备凭证。

## 模块总览

| 类 | 涵盖算法 / 能力 |
| --- | --- |
| `com.dysign.crypto.Signer` | 纯 Java 请求签名：SM3、自定义 F13 哈希、X-Gorgon、X-Helios、X-Medusa（含 `xmxor` / `AESv3` / Protobuf 打包）、X-Khronos、X-Ladon、X-Argus |
| `com.dysign.crypto.TtEncrypt` | `ttEncrypt`（魔数 `74 63 05 10 00 00` + 32B 随机 keystream + SHA-512 KDF + AES-128-CBC + Java GZIP）及 `/service/2/device_register/` 请求构造与发送 |
| `com.dysign.crypto.BdtCrypto` | `bdtEncrypt`（魔数 `74 63 06 10 00 00` + 32 字符随机密钥 + MD5/SHA-512 KDF + AES-256-GCM）、`xor5` 编解码、IM 媒体 AES-GCM 解密 |
| `com.dysign.crypto.TicketGuardSigner` | TicketGuard v3：动态生成 EC P-256 (`secp256r1`) REE 密钥对、ECDSA-SHA256、ECDH + HKDF-SHA256 + HMAC-SHA256 业务签名 |
| `com.dysign.crypto.NativeMetasecBridge` | Android 端反射初始化与调用 `libmetasec_ml.so`（同时兼容 32.x `ms.bd.c.b`/`ms.bd.c.m` 与 36.x `ms.bd.c.p2`），内置默认 `DEFAULT_LICENSE_36` 与 `initDefault()` 一键初始化，支持动态拼接设备配置 |

## 内置二进制（可直接使用）

仓库附带 Android 端可直接使用的 metasec 原生库与裁剪版 SDK dex（`armeabi-v7a`）：

| 路径 | 大小 | 说明 |
| --- | --- | --- |
| `libs/armeabi-v7a/libmetasec_ml.so` | 1.8 MB | 抖音 32.2.6 metasec 原生签名库，仅依赖系统库（`libc` / `libm` / `libdl` / `liblog` / `libandroid`） |
| `sdk/ms-bd.dex` | 358 KB | 从抖音 SDK 裁剪合并的 metasec Java 层 dex（293 个类）：`ms.bd.*`、`com.bytedance.mobsec.*`、必要的 `X.*` 辅助类及精简 stub |
| `sdk/stub-src/` | — | 裁剪 dex 中精简 stub 类的源码（`GlobalProxyLancet`、helios api、lancet 等） |

`NativeMetasecBridge` 已内置默认配置（`DEFAULT_AID = "1128"`、`DEFAULT_LICENSE_36`、`DEFAULT_SDK_VERSION`），配合上述二进制即可直接出签名。

### Android 集成步骤

1. 将 `libs/armeabi-v7a/libmetasec_ml.so` 复制到工程的 `app/src/main/jniLibs/armeabi-v7a/`（`abiFilters` 仅保留 `armeabi-v7a`）。
2. 将 `sdk/ms-bd.dex` 作为 APK 的附加 dex 打入 APK 根目录（命名为 `classes2.dex`；若已有 `classes2.dex` 则顺延为 `classes3.dex` 等）。
   - 使用 Android Studio / Gradle 构建出 APK 后，可手工注入：
     ```bash
     cp sdk/ms-bd.dex classes2.dex
     zip -q -0 app-release.apk classes2.dex
     zipalign -p -f 4 app-release.apk app-aligned.apk
     apksigner sign --ks your.keystore --out app-signed.apk app-aligned.apk
     ```
3. 在代码中调用：

```java
boolean ok = NativeMetasecBridge.initDefault(getApplicationContext(), deviceId, installId, sessionId);
if (ok) {
    Map<String, String> headers = NativeMetasecBridge.sign(fullUrl, bodyBytes);
}
```

> 说明：`sdk/ms-bd.dex` 基于 32.2.6 版 `ms.bd.c.*` SDK 裁剪（`ms.bd.c.p2` 无 36.x 的重载），`NativeMetasecBridge` 会自动回退到 `ms.bd.c.b` / `ms.bd.c.m` 路径；若使用完整 36.0.0 SDK，可继续用 `init(context, "metasec_ml", aid, cfg)` 走 36.x 路径。设备身份更新后调用 `NativeMetasecBridge.reconfigure(aid, newCfg)` 即可刷新签名内核中的 `did/iid`。

真机验证（Android 14 / armeabi-v7a）：`initDefault()` 返回 `true`，`sign()` 返回 `X-Argus` / `X-Gorgon` / `X-Helios` / `X-Khronos` / `X-Ladon` / `X-Medusa` / `X-Soter` 共 7 个签名头。

## 快速编译与运行

需要 JDK 11 及以上版本（无需 Maven / Gradle）：

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name '*.java')
java -cp out examples.UsageExample
```

## 各模块调用方式

### 1. 请求签名（`Signer`）

```java
Signer.S ctx = new Signer.S();
ctx.aid = "1128";
ctx.clockNow = System.currentTimeMillis();
ctx.processStarted = ctx.clockNow;
ctx.processNonce = "<url-safe-base64-18bytes>";
ctx.device.put("device_id", did);
ctx.device.put("iid", iid);
ctx.device.put("version_name", "36.0.0");
ctx.device.put("device_type", "23013RK75C");
ctx.device.put("device_brand", "Redmi");
ctx.device.put("device_manufacturer", "Xiaomi");
ctx.device.put("os_version", "14");
ctx.device.put("os_api", "34");

LinkedHashMap<String, String> query = new LinkedHashMap<>();
query.put("aid", "1128");
query.put("device_id", did);
query.put("iid", iid);

Signer.Req req = Signer.sign(ctx, "https://aweme.snssdk.com/aweme/v2/fall/feed/", query, bodyBytes, userAgent, "601292");
// req.url     -> 带 ts / _rticket 的最终请求 URL
// req.headers -> x-gorgon / x-khronos / x-ladon / x-argus / x-helios / x-medusa / x-ss-stub 等
```

### 2. `ttEncrypt` 与独立设备注册（`TtEncrypt`）

加密结构：`TT_MAGIC(6B) || keystream(32B) || AES-128-CBC(SHA512(gzip) || gzip)`，其中 `key, iv = SHA512(SHA512(keystream) || TT_KDF_SALT)[0..32]`。

```java
String payload = TtEncrypt.buildDeviceRegisterPayload(
        "23013RK75C", "Redmi", "Xiaomi", "14", 34,
        "3200x1440", 560, "V816.0.8.0.UMN", "UKQ1.230804.001",
        "aea615ab910015038f73c47e45d21466"
);
String respJson = TtEncrypt.postDeviceRegister(
        "https://ib.snssdk.com/service/2/device_register/",
        payload,
        userAgent
);
```

### 3. `bdtEncrypt` / `xor5` / IM 媒体 AES-GCM 解密（`BdtCrypto`）

- `bdtEncrypt` 结构：`Base64(BDT_MAGIC(6B) || randKey(32B) || AES-256-GCM(SHA512(plain) || plain))`，密钥与 12B IV 由 `SHA512(SHA512(randKey) || MD5(detail))` 派生。

```java
String encryptedReport = BdtCrypto.encryptBdtReport(reportJson, detailFromServer);
String encodedMobile = BdtCrypto.xor5Encode("+86 13800138000");
byte[] plainMedia = BdtCrypto.decryptImAesGcm(encryptedBytes, skeyHex);
```

### 4. TicketGuard v3（`TicketGuardSigner`）

```java
TicketGuardSigner.ReeKeyPair kp = TicketGuardSigner.generateReeKeyPair();
Map<String, String> headers = TicketGuardSigner.buildProviderHeaders(kp.publicKeyUncompressedBase64, "UKQ1.230804.001");

// REE ECDSA 模式
String clientData = TicketGuardSigner.signReeClientData(kp.privateKey, ttToken, "/v1/message/send", tsSignRee, epochSec);

// 完整证书 + ECDH-HKDF-HMAC 模式
String fullClientData = TicketGuardSigner.signFullClientData(
        clientCertPrivKey, reePrivKey, serverCertPubKey,
        ttToken, "/aweme/v1/commit/item/digg/", tsSign, tsSignRee, epochSec
);
```

### 5. Android 原生 `libmetasec_ml.so` 桥接（`NativeMetasecBridge`）

```java
// 配合仓库自带的 libs/armeabi-v7a/libmetasec_ml.so + sdk/ms-bd.dex 直接使用
boolean ok = NativeMetasecBridge.initDefault(androidContext, did, iid, sessionId);
if (ok) {
    Map<String, String> nativeHeaders = NativeMetasecBridge.sign(fullUrl, bodyBytes);
}

// 或自行构造完整配置（例如 36.0.0 SDK）
String cfg = NativeMetasecBridge.buildConfigJson("1128", NativeMetasecBridge.DEFAULT_LICENSE_36,
        "v04.09.07.03-bugfix", did, iid, sessionId);
NativeMetasecBridge.init(androidContext, "metasec_ml", "1128", cfg);

// 设备身份变化后更新配置
NativeMetasecBridge.reconfigure("1128", NativeMetasecBridge.buildDefaultConfig(did, iid, sessionId));
```

## License

MIT
