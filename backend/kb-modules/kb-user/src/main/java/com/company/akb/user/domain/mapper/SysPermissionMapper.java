package com.company.akb.user.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.akb.user.domain.entity.SysPermissionEntity;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface SysPermissionMapper extends BaseMapper<SysPermissionEntity> {

  @Select("""
      select p.code
      from sys_user_role ur
      join sys_role_perm rp on rp.role_id = ur.role_id and rp.tenant_id = ur.tenant_id
      join sys_permission p on p.id = rp.perm_id
      where ur.user_id = #{userId}
        and ur.tenant_id = #{tenantId}
      """)
  List<String> selectPermissionCodesByUser(@Param("tenantId") long tenantId, @Param("userId") long userId);
}

