package com.emocare.ai.adapter.iflytek;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * 讯飞 API 鉴权 URL 生成器（通用 RFC1123 + HMAC-SHA256）
 * 适用于讯飞各 HTTPS 产品；不同产品的 endpoint/path/host 需调用方传入
 */
public class IFlytekAuth {

    private static final String ALGORITHM = "hmac-sha256";

    private final String apiKey;
    private final String apiSecret;

    public IFlytekAuth(String apiKey, String apiSecret) {
        this.apiKey = apiKey;
        this.apiSecret = apiSecret;
    }

    /**
     * 生成带鉴权参数的完整 URL（query string 形式）
     * 参考：https://www.xfyun.cn/doc/asr/iat/API.html 中的鉴权说明
     *
     * @param endpoint 完整 endpoint（如 https://api-dx.xf-yun.com）
     * @param path     接口路径（如 /v1/private/dts_se）
     * @param host     header/鉴权中的 host（一般从 endpoint 解析）
     */
    public String buildAuthUrl(String endpoint, String path, String host) {
        long ts = System.currentTimeMillis() / 1000L;
        String date = rfc1123Date(new Date(ts * 1000L));
        String requestLine = "POST " + path + " HTTP/1.1";

        String signStr = "host: " + host + "\n"
                + "date: " + date + "\n"
                + requestLine;

        String signature;
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(apiSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            signature = Base64.getEncoder().encodeToString(mac.doFinal(signStr.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("HmacSHA256 unavailable", e);
        }

        String authOrigin = "api_key=\"" + apiKey + "\", algorithm=\"" + ALGORITHM
                + "\", headers=\"host date request-line\", signature=\"" + signature + "\"";

        String authorization;
        try {
            authorization = Base64.getEncoder().encodeToString(authOrigin.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new IllegalStateException("base64 encode failed", e);
        }

        return endpoint + path
                + "?host=" + urlEncode(host)
                + "&date=" + urlEncode(date)
                + "&authorization=" + urlEncode(authorization);
    }

    private static String rfc1123Date(Date d) {
        SimpleDateFormat fmt = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.US);
        fmt.setTimeZone(TimeZone.getTimeZone("GMT"));
        return fmt.format(d);
    }

    private static String urlEncode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}