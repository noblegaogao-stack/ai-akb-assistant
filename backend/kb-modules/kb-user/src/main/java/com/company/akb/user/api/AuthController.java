package com.company.akb.user.api;

import com.company.akb.common.api.ApiResponse;
import com.company.akb.security.principal.AkbUserPrincipal;
import com.company.akb.user.api.dto.LoginRequest;
import com.company.akb.user.api.dto.MeResponse;
import com.company.akb.user.api.dto.RegisterRequest;
import com.company.akb.user.api.dto.TokenResponse;
import com.company.akb.user.app.AuthAppService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AuthController {
  private final AuthAppService authAppService;

  public AuthController(AuthAppService authAppService) {
    this.authAppService = authAppService;
  }

  @PostMapping("/auth/register")
  public ApiResponse<Void> register(@Valid @RequestBody RegisterRequest req) {
    authAppService.register(req.username(), req.password());
    return ApiResponse.ok();
  }

  @PostMapping("/auth/login")
  public ApiResponse<TokenResponse> login(@Valid @RequestBody LoginRequest req) {
    return ApiResponse.ok(authAppService.login(req.username(), req.password()));
  }

  @GetMapping("/users/me")
  public ApiResponse<MeResponse> me() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null || !(auth.getPrincipal() instanceof AkbUserPrincipal p)) {
      return ApiResponse.fail("UNAUTHORIZED", "未登录或登录已过期");
    }
    List<String> codes = auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
    return ApiResponse.ok(new MeResponse(p.getUserId(), p.getUsername(), codes));
  }
}

