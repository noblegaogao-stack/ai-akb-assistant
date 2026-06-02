package com.company.akb.infra.mybatis;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@MapperScan(basePackages = "com.company.akb.**.domain.mapper")
public class MybatisPlusConfig {
}

