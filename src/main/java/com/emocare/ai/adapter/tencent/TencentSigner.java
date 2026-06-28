package com.emocare.ai.adapter.tencent;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/**
 * 腾讯云 TC3-HMAC-SHA256 签名工具
 * 参考：https://cloud.tencent.com/document/api/1721/101843
 */
public class TencentSigner {

    private static final String ALGORITHM = "TC3-HMAC-SHA256";
    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneOffset.UTC);

    private final String secretId;
    private final String secretKey;
    private final String service;
    private final String host;

    public TencentSigner(String secretId, String secretKey, String service, String host) {
        this.secretId = secretId;
        this.secretKey = secretKey;
        this.service = service;
        this.host = host;
    }

    /**
     * 计算请求签名所需的 Authorization header 值
     *
     * @param action    接口 Action（如 AnalyzeFace）
     * @param payload   请求体（原始 JSON 字符串）
     * @param timestamp 秒级时间戳
     * @return 完整 Authorization header 值（含 TC3-HMAC-SHA256 Credential=...）
     */
    public String sign(String action, String payload, long timestamp) {
        String date = DATE_FMT.format(Instant.ofEpochSecond(timestamp));
        String credentialScope = date + "/" + service + "/tc3_request";

        String hashedPayload = sha256Hex(payload == null ? "" : payload);

        String canonicalRequest = "POST\n"
                + "/\n"
                + "\n"
                + "content-type:application/json; charset=utf-8\n"
                + "host:" + host + "\n"
                + "x-tc-action:" + action.toLowerCase() + "\n"
                + "\n"
                + "content-type;host;x-tc-action\n"
                + hashedPayload;

        String stringToSign = ALGORITHM + "\n"
                + timestamp + "\n"
                + credentialScope + "\n"
                + sha256Hex(canonicalRequest);

        byte[] secretDate = hmacSha256("TC3" + secretKey, date);
        byte[] secretService = hmacSha256(secretDate, service);
        byte[] secretSigning = hmacSha256(secretService, "tc3_request");
        String signature = toHex(hmacSha256(secretSigning, stringToSign));

        return ALGORITHM
                + " Credential=" + secretId + "/" + credentialScope
                + ", SignedHeaders=content-type;host;x-tc-action"
                + ", Signature=" + signature;
    }

    private static String sha256Hex(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(s.getBytes(StandardCharsets.UTF_8));
            return toHex(hash);
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }

    private static byte[] hmacSha256(String key, String msg) {
        return hmacSha256(key.getBytes(StandardCharsets.UTF_8), msg);
    }

    private static byte[] hmacSha256(byte[] key, String msg) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key, "HmacSHA256"));
            return mac.doFinal(msg.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new IllegalStateException("HmacSHA256 unavailable", e);
        }
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }
}