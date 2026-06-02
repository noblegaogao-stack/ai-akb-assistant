create table if not exists sys_tenant (
  id bigint primary key auto_increment,
  name varchar(128) not null,
  code varchar(64) not null,
  status tinyint not null default 1,
  created_at datetime not null,
  deleted_at datetime null,
  unique key uk_sys_tenant_code (code)
) engine=InnoDB default charset=utf8mb4;

create table if not exists sys_user (
  id bigint primary key auto_increment,
  tenant_id bigint not null,
  username varchar(64) not null,
  password_hash varchar(255) not null,
  status tinyint not null default 1,
  created_at datetime not null,
  deleted_at datetime null,
  unique key uk_sys_user_tenant_username (tenant_id, username),
  key idx_sys_user_tenant (tenant_id),
  key idx_sys_user_deleted_at (deleted_at)
) engine=InnoDB default charset=utf8mb4;

create table if not exists sys_role (
  id bigint primary key auto_increment,
  tenant_id bigint not null,
  code varchar(64) not null,
  name varchar(128) not null,
  status tinyint not null default 1,
  created_at datetime not null,
  deleted_at datetime null,
  unique key uk_sys_role_tenant_code (tenant_id, code),
  key idx_sys_role_tenant (tenant_id)
) engine=InnoDB default charset=utf8mb4;

create table if not exists sys_permission (
  id bigint primary key auto_increment,
  code varchar(128) not null,
  name varchar(128) not null,
  resource varchar(128) null,
  action varchar(64) null,
  created_at datetime not null,
  unique key uk_sys_permission_code (code)
) engine=InnoDB default charset=utf8mb4;

create table if not exists sys_user_role (
  id bigint primary key auto_increment,
  tenant_id bigint not null,
  user_id bigint not null,
  role_id bigint not null,
  created_at datetime not null,
  unique key uk_sys_user_role (tenant_id, user_id, role_id),
  key idx_sys_user_role_user (tenant_id, user_id),
  key idx_sys_user_role_role (tenant_id, role_id)
) engine=InnoDB default charset=utf8mb4;

create table if not exists sys_role_perm (
  id bigint primary key auto_increment,
  tenant_id bigint not null,
  role_id bigint not null,
  perm_id bigint not null,
  created_at datetime not null,
  unique key uk_sys_role_perm (tenant_id, role_id, perm_id),
  key idx_sys_role_perm_role (tenant_id, role_id),
  key idx_sys_role_perm_perm (perm_id)
) engine=InnoDB default charset=utf8mb4;

insert into sys_tenant (id, name, code, status, created_at, deleted_at)
values (1, 'Default Tenant', 'default', 1, now(), null)
on duplicate key update name = values(name);

insert into sys_role (id, tenant_id, code, name, status, created_at, deleted_at)
values
  (1, 1, 'USER', '普通用户', 1, now(), null),
  (2, 1, 'ADMIN', '管理员', 1, now(), null)
on duplicate key update name = values(name);

insert into sys_permission (id, code, name, resource, action, created_at)
values
  (1, 'user:me', '查看个人信息', 'user', 'me', now()),
  (2, 'admin:user:list', '用户列表', 'admin_user', 'list', now())
on duplicate key update name = values(name);

insert into sys_role_perm (tenant_id, role_id, perm_id, created_at)
values
  (1, 1, 1, now()),
  (1, 2, 1, now()),
  (1, 2, 2, now())
on duplicate key update created_at = values(created_at);

