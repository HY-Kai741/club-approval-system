package com.club.common;

import com.google.gson.reflect.TypeToken;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

public final class JwtUtil {
    private static final Type MAP_TYPE = new TypeToken<Map<String, Object>>() { }.getType();
    private static final String SECRET = System.getenv().getOrDefault(
            "JWT_SECRET", "club-approval-demo-secret-change-before-production-2026");
    private static final long EXPIRE_SECONDS = 8 * 60 * 60;

    private JwtUtil() {
    }

    public static String issue(long userId, String username) {
        Map<String, Object> header = Map.of("alg", "HS256", "typ", "JWT");
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sub", userId);
        payload.put("username", username);
        payload.put("exp", Instant.now().getEpochSecond() + EXPIRE_SECONDS);
        String content = encode(Json.gson().toJson(header)) + "." + encode(Json.gson().toJson(payload));
        return content + "." + encode(sign(content));
    }

    public static Map<String, Object> verify(String token) {
        if (token == null || token.isBlank()) {
            throw ApiException.unauthorized("请先登录");
        }
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                throw ApiException.unauthorized("登录凭证格式不正确");
            }
            String content = parts[0] + "." + parts[1];
            byte[] expected = sign(content);
            byte[] actual = Base64.getUrlDecoder().decode(parts[2]);
            if (!java.security.MessageDigest.isEqual(expected, actual)) {
                throw ApiException.unauthorized("登录凭证校验失败");
            }
            Map<String, Object> payload = Json.gson().fromJson(
                    new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8), MAP_TYPE);
            if (payload == null || !(payload.get("exp") instanceof Number)
                    || !(payload.get("sub") instanceof Number)) {
                throw ApiException.unauthorized("登录凭证内容不完整");
            }
            long exp = ((Number) payload.get("exp")).longValue();
            if (Instant.now().getEpochSecond() >= exp) {
                throw ApiException.unauthorized("登录已过期，请重新登录");
            }
            return payload;
        } catch (ApiException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw ApiException.unauthorized("登录凭证无效");
        }
    }

    private static byte[] sign(String content) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return mac.doFinal(content.getBytes(StandardCharsets.UTF_8));
        } catch (Exception exception) {
            throw new IllegalStateException("令牌签名失败", exception);
        }
    }

    private static String encode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String encode(String value) {
        return encode(value.getBytes(StandardCharsets.UTF_8));
    }
}
