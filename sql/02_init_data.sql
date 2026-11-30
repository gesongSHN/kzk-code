USE kzk;
INSERT IGNORE INTO sys_user(id,external_user_id,display_name,status) VALUES(1,'demo-admin-001','本地演示管理员',1);
INSERT IGNORE INTO sys_role(id,name,code,description,enabled,built_in) VALUES(1,'超级管理员','SUPER_ADMIN','本地演示及系统初始化管理员角色',1,1);
INSERT IGNORE INTO sys_user_role(user_id,role_id) VALUES(1,1);
INSERT IGNORE INTO sys_menu(id,parent_id,name,name_ja,name_en,type,path,component,permission,icon,sort,enabled,built_in) VALUES
(1,0,'工作台','ダッシュボード','Dashboard','MENU','/dashboard','dashboard/index', 'dashboard:view','DataBoard',1,1,1),
(2,0,'系统管理','システム管理','System','DIRECTORY',NULL,NULL,NULL,'Setting',10,1,1),
(3,2,'用户映射','ユーザーマッピング','User mappings','MENU','/system/users','system/user/index','system:user:list','User',10,1,1),
(4,2,'角色管理','ロール管理','Roles','MENU','/system/roles','system/role/index','system:role:list','Avatar',20,1,1),
(5,2,'菜单管理','メニュー管理','Menus','MENU','/system/menus','system/menu/index','system:menu:list','Menu',30,1,1),
(6,2,'权限管理','権限管理','Permissions','MENU','/system/permissions','system/permission/index','system:permission:list','Lock',40,1,1),
(7,0,'日志管理','ログ管理','Logs','DIRECTORY',NULL,NULL,NULL,'Document',20,1,1),
(8,7,'登录日志','ログインログ','Login logs','MENU','/logs/login','logs/login/index','system:log:login','Clock',10,1,1),
(9,7,'操作日志','操作ログ','Operation logs','MENU','/logs/operation','logs/operation/index','system:log:operation','Tickets',20,1,1),
(10,3,'分配角色','ロール付与','Grant roles','BUTTON',NULL,NULL,'system:user:grant',NULL,10,1,1),
(11,4,'新增角色','ロール追加','Add role','BUTTON',NULL,NULL,'system:role:add',NULL,10,1,1),
(12,4,'编辑角色','ロール編集','Edit role','BUTTON',NULL,NULL,'system:role:edit',NULL,20,1,1),
(13,4,'删除角色','ロール削除','Delete role','BUTTON',NULL,NULL,'system:role:delete',NULL,30,1,1),
(14,5,'新增菜单','メニュー追加','Add menu','BUTTON',NULL,NULL,'system:menu:add',NULL,10,1,1),
(15,5,'编辑菜单','メニュー編集','Edit menu','BUTTON',NULL,NULL,'system:menu:edit',NULL,20,1,1),
(16,5,'删除菜单','メニュー削除','Delete menu','BUTTON',NULL,NULL,'system:menu:delete',NULL,30,1,1);
INSERT IGNORE INTO sys_role_menu(role_id,menu_id) SELECT 1,id FROM sys_menu;
