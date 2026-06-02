package com.company.akb.security.jwt;

import com.company.akb.security.principal.AkbUserPrincipal;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

public class JwtAuthenticationFilter extends OncePerRequestFilter {
  private final JwtTokenService jwtTokenService;

  public JwtAuthenticationFilter(JwtTokenService jwtTokenService) {
    this.jwtTokenService = jwtTokenService;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request,
      HttpServletResponse response,
      FilterChain filterChain
  ) throws ServletException, IOException {
    String auth = request.getHeader(HttpHeaders.AUTHORIZATION);
    if (auth != null && auth.startsWith("Bearer ")) {
      String token = auth.substring("Bearer ".length());
      try {
        Jws<Claims> jws = jwtTokenService.parse(token);
        Claims claims = jws.getPayload();
        Object uidObj = claims.get("uid");
        long uid = uidObj instanceof Number n ? n.longValue() : Long.parseLong(String.valueOf(uidObj));
        @SuppressWarnings("unchecked")
        List<String> codes = claims.get("auth", List.class);
        AkbUserPrincipal principal = new AkbUserPrincipal(uid, claims.getSubject(), "", true, codes);
        UsernamePasswordAuthenticationToken authentication =
            new UsernamePasswordAuthenticationToken(principal, token, principal.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
      } catch (Exception ignored) {
      }
    }
    filterChain.doFilter(request, response);
  }
}

