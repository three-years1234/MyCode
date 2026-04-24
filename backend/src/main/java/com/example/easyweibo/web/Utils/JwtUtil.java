package com.example.easyweibo.web.Utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class JwtUtil {

    private static final String SECRET = "EasyWeibo_Secret_Key_2024_Very_Long_And_Secure";

    private static final long EXPIRATION_TIME = 24 * 60 * 60 * 1000; // 24小时

    private static final Algorithm ALGORITHM = Algorithm.HMAC256(SECRET);

    public static String generateToken(Long userId, String username) {
        Map<String, Object> headerClaims = new HashMap<>();
        headerClaims.put("alg", "HS256");
        headerClaims.put("typ", "JWT");

        return JWT.create()
                .withHeader(headerClaims)
                .withClaim("userId", userId)
                .withClaim("username", username)
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .sign(ALGORITHM);
    }

    public static DecodedJWT verifyToken(String token) {
        try {
            JWTVerifier verifier = JWT.require(ALGORITHM).build();
            return verifier.verify(token);
        } catch (Exception e) {
            return null;
        }
    }

    public static Long getUserIdFromToken(String token) {
        try {
            DecodedJWT jwt = verifyToken(token);
            if (jwt != null) {
                return jwt.getClaim("userId").asLong();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static String getUsernameFromToken(String token) {
        try {
            DecodedJWT jwt = verifyToken(token);
            if (jwt != null) {
                return jwt.getClaim("username").asString();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static boolean validateToken(String token) {
        try {
            DecodedJWT jwt = verifyToken(token);
            if (jwt == null) {
                return false;
            }

            Date expiresAt = jwt.getExpiresAt();
            return expiresAt != null && expiresAt.after(new Date());
        } catch (Exception e) {
            return false;
        }
    }
}
