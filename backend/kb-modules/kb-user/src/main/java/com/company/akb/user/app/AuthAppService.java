package com.company.akb.user.app;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.akb.common.error.BizException;
import com.company.akb.security.jwt.JwtTokenService;
import com.company.akb.user.api.dto.TokenResponse;
import com.company.akb.user.domain.entity.SysRoleEntity;
import com.company.akb.user.domain.entity.SysUserEntity;
import com.company.akb.user.domain.entity.SysUserRoleEntity;
import com.company.akb.user.domain.mapper.SysPermissionMapper;
import com.company.akb.user.domain.mapper.SysRoleMapper;
import com.company.akb.user.domain.mapper.SysUserMapper;
import com.company.akb.user.domain.mapper.SysUserRoleMapper;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthAppService {
  private static final long DEFAULT_TENANT_ID = 1L;
  private static final String DEFAULT_ROLE_CODE = "USER";

  private final SysUserMapper userMapper;
  private final SysRoleMapper roleMapper;
  private final SysUserRoleMapper userRoleMapper;
  private final SysPermissionMapper permissionMapper;
  private final PasswordEncoder passwordEncoder;
  private final JwtTokenService jwtTokenService;

  public AuthAppService(
      SysUserMapper userMapper,
      SysRoleMapper roleMapper,
      SysUserRoleMapper userRoleMapper,
      SysPermissionMapper permissionMapper,
      PasswordEncoder passwordEncoder,
      JwtTokenService jwtTokenService
  ) {
    this.userMapper = userMapper;
    this.roleMapper = roleMapper;
    this.userRoleMapper = userRoleMapper;
    this.permissionMapper = permissionMapper;
    this.passwordEncoder = passwordEncoder;
    this.jwtTokenService = jwtTokenService;
  }

  @Transactional
  public void register(String username, String password) {
    SysUserEntity existed = userMapper.selectOne(new LambdaQueryWrapper<SysUserEntity>()
        .eq(SysUserEntity::getTenantId, DEFAULT_TENANT_ID)
        .eq(SysUserEntity::getUsername, username)
        .isNull(SysUserEntity::getDeletedAt)
        .last("limit 1"));
    if (existed != null) {
      throw new BizException("USERNAME_EXISTS", "用户名已存在");
    }

    SysUserEntity user = new SysUserEntity();
    user.setTenantId(DEFAULT_TENANT_ID);
    user.setUsername(username);
    user.setPasswordHash(passwordEncoder.encode(password));
    user.setStatus(1);
    user.setCreatedAt(LocalDateTime.now());
    userMapper.insert(user);

    SysRoleEntity role = roleMapper.selectOne(new LambdaQueryWrapper<SysRoleEntity>()
        .eq(SysRoleEntity::getTenantId, DEFAULT_TENANT_ID)
        .eq(SysRoleEntity::getCode, DEFAULT_ROLE_CODE)
        .isNull(SysRoleEntity::getDeletedAt)
        .last("limit 1"));
    if (role == null) {
      throw new BizException("ROLE_NOT_FOUND", "默认角色不存在，请初始化数据");
    }

    SysUserRoleEntity rel = new SysUserRoleEntity();
    rel.setTenantId(DEFAULT_TENANT_ID);
    rel.setUserId(user.getId());
    rel.setRoleId(role.getId());
    rel.setCreatedAt(LocalDateTime.now());
    userRoleMapper.insert(rel);
  }

  public TokenResponse login(String username, String password) {
    SysUserEntity user = userMapper.selectOne(new LambdaQueryWrapper<SysUserEntity>()
        .eq(SysUserEntity::getTenantId, DEFAULT_TENANT_ID)
        .eq(SysUserEntity::getUsername, username)
        .isNull(SysUserEntity::getDeletedAt)
        .last("limit 1"));
    if (user == null) {
      throw new BizException("INVALID_CREDENTIALS", "用户名或密码错误");
    }
    if (user.getStatus() == null || user.getStatus() != 1) {
      throw new BizException("USER_DISABLED", "用户已被禁用");
    }
    if (!passwordEncoder.matches(password, user.getPasswordHash())) {
      throw new BizException("INVALID_CREDENTIALS", "用户名或密码错误");
    }

    List<String> permissionCodes = permissionMapper.selectPermissionCodesByUser(DEFAULT_TENANT_ID, user.getId());
    String token = jwtTokenService.createAccessToken(user.getId(), user.getUsername(), permissionCodes);
    return new TokenResponse(token);
  }
}

