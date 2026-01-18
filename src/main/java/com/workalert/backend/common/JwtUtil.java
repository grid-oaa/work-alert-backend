package com.workalert.backend.common;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;

public class JwtUtil {
  public static String generateToken(Long userId, String secret, long expireMillis) {
    SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    return Jwts.builder()
      .setSubject(String.valueOf(userId))
      .setIssuedAt(new Date())
      .setExpiration(new Date(System.currentTimeMillis() + expireMillis))
      .signWith(key, SignatureAlgorithm.HS256)
      .compact();
  }

  public static Long parseUserId(String token, String secret) {
    SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    Claims claims = Jwts.parserBuilder()
      .setSigningKey(key)
      .build()
      .parseClaimsJws(token)
      .getBody();
    return Long.valueOf(claims.getSubject());
  }
}
