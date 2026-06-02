package com.company.akb.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.StreamSupport;
import javax.crypto.SecretKey;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

@Component
public class JwtTokenService {
  private final JwtProperties props;
  private final SecretKey secretKey;

  public JwtTokenService(JwtProperties props) {
    this.props = props;
    this.secretKey = Keys.hmacShaKeyFor(props.secret().getBytes(StandardCharsets.UTF_8));
  }

  public String createAccessToken(long userId, String username, List<String> authorities) {
    Instant now = Instant.now();
    Instant exp = now.plusSeconds(props.accessTtlSeconds());
    return Jwts.builder()
        .issuer(props.issuer())
        .subject(username)
        .id(UUID.randomUUID().toString())
        .issuedAt(Date.from(now))
        .expiration(Date.from(exp))
        .claim("uid", userId)
        .claim("auth", authorities)
        .signWith(secretKey)
        .compact();
  }

  public Jws<Claims> parse(String token) {
    return Jwts.parser()
        .verifyWith(secretKey)
        .build()
        .parseSignedClaims(token);
  }

  public static List<String> toAuthorityCodes(Iterable<? extends GrantedAuthority> authorities) {
    if (authorities == null) {
      return List.of();
    }
    return StreamSupport.stream(authorities.spliterator(), false)
        .map(GrantedAuthority::getAuthority)
        .toList();
  }
}

