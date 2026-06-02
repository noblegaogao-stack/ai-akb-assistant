package com.company.akb.user.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.akb.user.domain.entity.SysUserEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUserEntity> {
}

