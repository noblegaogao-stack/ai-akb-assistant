package com.company.akb.security.principal;

import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class AkbUserPrincipal implements UserDetails {
  private final long userId;
  private final String username;
  private final String password;
  private final boolean enabled;
  private final List<SimpleGrantedAuthority> authorities;

  public AkbUserPrincipal(long userId, String username, String password, boolean enabled, List<String> authorityCodes) {
    this.userId = userId;
    this.username = username;
    this.password = password;
    this.enabled = enabled;
    this.authorities = authorityCodes == null
        ? List.of()
        : authorityCodes.stream().map(SimpleGrantedAuthority::new).toList();
  }

  public long getUserId() {
    return userId;
  }

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    return authorities;
  }

  @Override
  public String getPassword() {
    return password;
  }

  @Override
  public String getUsername() {
    return username;
  }

  @Override
  public boolean isAccountNonExpired() {
    return true;
  }

  @Override
  public boolean isAccountNonLocked() {
    return true;
  }

  @Override
  public boolean isCredentialsNonExpired() {
    return true;
  }

  @Override
  public boolean isEnabled() {
    return enabled;
  }
}

