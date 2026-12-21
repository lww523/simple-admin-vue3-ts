/*
 Navicat Premium Dump SQL

 Source Server         : localhost_3306
 Source Server Type    : MySQL
 Source Server Version : 80030 (8.0.30)
 Source Host           : localhost:3306
 Source Schema         : kuang_jia

 Target Server Type    : MySQL
 Target Server Version : 80030 (8.0.30)
 File Encoding         : 65001

 Date: 25/10/2026 11:11:45
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for sys_config
-- ----------------------------
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config`  (
  `config_id` bigint NOT NULL AUTO_INCREMENT COMMENT '参数ID',
  `config_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '参数名称（如 上传大小上限）',
  `config_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '参数键（如 upload_limit，Redis 的 key 用它）',
  `config_value` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '参数值（如 10）',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime NOT NULL COMMENT '创建时间（后端上传时 set）',
  PRIMARY KEY (`config_id`) USING BTREE,
  UNIQUE INDEX `config_key`(`config_key` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统参数表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_config
-- ----------------------------
INSERT INTO `sys_config` VALUES (3, '分页大小', 'page_size', '10', '123', '2026-10-15 12:00:00');
INSERT INTO `sys_config` VALUES (5, '测试1', 'ce_shi', '0', '', '2026-10-16 14:37:07');
INSERT INTO `sys_config` VALUES (6, '测试1', 'ch1', '1', '1', '2026-10-16 14:37:28');
INSERT INTO `sys_config` VALUES (7, '测试1', 'crt_1', '1', '', '2026-10-16 15:04:38');

-- ----------------------------
-- Table structure for sys_dept
-- ----------------------------
DROP TABLE IF EXISTS `sys_dept`;
CREATE TABLE `sys_dept`  (
  `dept_id` bigint NOT NULL AUTO_INCREMENT COMMENT '部门ID',
  `dept_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '部门名称',
  `parent_id` bigint NOT NULL DEFAULT 0 COMMENT '父部门ID（0=顶级）',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`dept_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '部门表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_dept
-- ----------------------------
INSERT INTO `sys_dept` VALUES (1, '总公司', 0, '2026-10-12 12:27:02');
INSERT INTO `sys_dept` VALUES (2, '技术部', 1, '2026-10-12 12:27:02');
INSERT INTO `sys_dept` VALUES (3, '人事部', 1, '2026-10-12 12:27:02');
INSERT INTO `sys_dept` VALUES (4, '财务部', 1, '2026-10-12 12:27:02');
INSERT INTO `sys_dept` VALUES (9, '前端部', 2, '2026-10-22 15:34:16');
INSERT INTO `sys_dept` VALUES (10, '后端部', 2, '2026-10-22 15:34:28');

-- ----------------------------
-- Table structure for sys_dict_data
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict_data`;
CREATE TABLE `sys_dict_data`  (
  `dict_data_id` bigint NOT NULL AUTO_INCREMENT COMMENT '字典数据ID',
  `dict_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '归属类型编码',
  `dict_label` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '显示值，如：启用',
  `dict_value` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '存储值，如：1',
  `sort` int NULL DEFAULT 0 COMMENT '排序',
  PRIMARY KEY (`dict_data_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 21 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '字典数据表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_dict_data
-- ----------------------------
INSERT INTO `sys_dict_data` VALUES (12, 'user_status', 'ceshi1', '0', 1);
INSERT INTO `sys_dict_data` VALUES (13, 'user_status', 'ceshi2', '1', 2);
INSERT INTO `sys_dict_data` VALUES (14, 'sex', '男', 'M', 1);
INSERT INTO `sys_dict_data` VALUES (15, 'sex', '女', 'F', 2);
INSERT INTO `sys_dict_data` VALUES (19, 'ce_shi', 'ceshi', '1', 1);
INSERT INTO `sys_dict_data` VALUES (20, 'ce_shi', 'ceshi2', '2', 1);

-- ----------------------------
-- Table structure for sys_dict_type
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict_type`;
CREATE TABLE `sys_dict_type`  (
  `dict_id` bigint NOT NULL AUTO_INCREMENT COMMENT '字典类型ID',
  `dict_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '类型显示名，如：用户状态',
  `dict_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '类型编码，如：user_status',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态（0正常 1停用）',
  PRIMARY KEY (`dict_id`) USING BTREE,
  UNIQUE INDEX `dict_type`(`dict_type` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '字典类型表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_dict_type
-- ----------------------------
INSERT INTO `sys_dict_type` VALUES (7, '用户状态', 'user_status', 0);
INSERT INTO `sys_dict_type` VALUES (8, '性别', 'sex', 1);
INSERT INTO `sys_dict_type` VALUES (9, '省份', 'province', 0);
INSERT INTO `sys_dict_type` VALUES (11, '测试', 'ce_shi', 0);

-- ----------------------------
-- Table structure for sys_file
-- ----------------------------
DROP TABLE IF EXISTS `sys_file`;
CREATE TABLE `sys_file`  (
  `file_id` bigint NOT NULL AUTO_INCREMENT COMMENT '文件ID（主键）',
  `file_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '原始文件名',
  `file_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '磁盘相对路径（uploads/UUID.pdf）',
  `file_size` bigint NOT NULL DEFAULT 0 COMMENT '文件大小（字节）',
  `file_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '扩展名（.pdf / .png）',
  `create_time` datetime NULL DEFAULT NULL COMMENT '上传时间',
  PRIMARY KEY (`file_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '文件管理表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_file
-- ----------------------------
-- ----------------------------
-- Table structure for sys_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu`  (
  `menu_id` bigint NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `parent_id` bigint NULL DEFAULT 0 COMMENT '父菜单ID(0=顶级)',
  `title` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '菜单标题(对应路由title)',
  `path` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '路由路径(如 /user)',
  `component` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '前端组件路径(如 system/user/index)，为空表示是目录',
  `menu_type` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'C' COMMENT '菜单类型 M目录 C菜单 F按钮',
  `icon` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '菜单图标组件名',
  `perms` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '权限标识 按钮专用',
  `is_fixed` tinyint NOT NULL DEFAULT 0 COMMENT '是否固定页签(0=可关,1=固定)',
  `is_cache` tinyint NOT NULL DEFAULT 0 COMMENT '是否缓存页面(0否1是,仅菜单C有效)',
  PRIMARY KEY (`menu_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 59 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '菜单权限表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_menu
-- ----------------------------
INSERT INTO `sys_menu` VALUES (1, 0, '系统管理', NULL, NULL, 'M', 'Tools', '', 0, 0);
INSERT INTO `sys_menu` VALUES (2, 1, '用户管理', NULL, NULL, 'M', NULL, '', 0, 0);
INSERT INTO `sys_menu` VALUES (3, 1, '角色管理', '/system/role', 'role/index', 'C', NULL, NULL, 0, 0);
INSERT INTO `sys_menu` VALUES (4, 1, '菜单管理', '/system/menu', 'menu/index', 'C', 'FolderOpened', '', 0, 0);
INSERT INTO `sys_menu` VALUES (5, 1, '部门管理', '/system/dept', 'dept/index', 'C', 'Filter', '', 1, 0);
INSERT INTO `sys_menu` VALUES (6, 1, '岗位管理', '/system/post', 'post/index', 'C', 'FirstAidKit', '', 0, 0);
INSERT INTO `sys_menu` VALUES (11, 1, '字典管理', '/system/dict', 'dict/index', 'C', 'Grid', '', 0, 0);
INSERT INTO `sys_menu` VALUES (12, 1, '文件管理', '/system/file', 'file/index', 'C', 'Message', '', 0, 1);
INSERT INTO `sys_menu` VALUES (13, 1, '参数管理', '/system/config', 'config/index', 'C', 'Plus', '', 0, 0);
INSERT INTO `sys_menu` VALUES (16, 0, '任务管理', NULL, NULL, 'M', 'Watch', '', 0, 0);
INSERT INTO `sys_menu` VALUES (17, 16, '定时任务管理1', '/job/jobInfo', 'job/index', 'C', 'WarningFilled', '', 0, 0);
INSERT INTO `sys_menu` VALUES (18, 12, '上传文件', '', '', 'F', NULL, 'file:upload', 0, 0);
INSERT INTO `sys_menu` VALUES (19, 12, '下载文件', '', '', 'F', NULL, 'file:download', 0, 0);
INSERT INTO `sys_menu` VALUES (20, 12, '删除文件', '', '', 'F', NULL, 'file:delete', 0, 0);
INSERT INTO `sys_menu` VALUES (21, 12, '重命名文件', '', '', 'F', NULL, 'file:update', 0, 0);
INSERT INTO `sys_menu` VALUES (22, 51, '新增用户', '', '', 'F', NULL, 'system:user:add', 0, 0);
INSERT INTO `sys_menu` VALUES (23, 51, '删除用户', '', '', 'F', NULL, 'system:user:delete', 0, 0);
INSERT INTO `sys_menu` VALUES (24, 51, '编辑用户', '', '', 'F', NULL, 'system:user:edit', 0, 0);
INSERT INTO `sys_menu` VALUES (25, 3, '新增角色', '', '', 'F', NULL, 'system:role:add', 0, 0);
INSERT INTO `sys_menu` VALUES (26, 3, '编辑角色', '', '', 'F', NULL, 'system:role:edit', 0, 0);
INSERT INTO `sys_menu` VALUES (27, 3, '删除角色', '', '', 'F', NULL, 'system:role:delete', 0, 0);
INSERT INTO `sys_menu` VALUES (28, 4, '新增菜单', '', '', 'F', NULL, 'system:menu:add', 0, 0);
INSERT INTO `sys_menu` VALUES (29, 4, '编辑菜单', '', '', 'F', NULL, 'system:menu:edit', 0, 0);
INSERT INTO `sys_menu` VALUES (30, 4, '删除菜单', '', '', 'F', NULL, 'system:menu:delete', 0, 0);
INSERT INTO `sys_menu` VALUES (31, 5, '新增部门', '', '', 'F', NULL, 'system:dept:add', 0, 0);
INSERT INTO `sys_menu` VALUES (32, 5, '编辑部门', '', '', 'F', NULL, 'system:dept:edit', 0, 0);
INSERT INTO `sys_menu` VALUES (33, 5, '删除部门', '', '', 'F', NULL, 'system:dept:delete', 0, 0);
INSERT INTO `sys_menu` VALUES (34, 6, '新增岗位', '', '', 'F', NULL, 'system:post:add', 0, 0);
INSERT INTO `sys_menu` VALUES (35, 6, '编辑岗位', '', '', 'F', NULL, 'system:post:edit', 0, 0);
INSERT INTO `sys_menu` VALUES (36, 6, '删除岗位', '', '', 'F', NULL, 'system:post:delete', 0, 0);
INSERT INTO `sys_menu` VALUES (37, 11, '新增字典', '', '', 'F', NULL, 'dict:add', 0, 0);
INSERT INTO `sys_menu` VALUES (38, 11, '编辑字典', '', '', 'F', NULL, 'dict:edit', 0, 0);
INSERT INTO `sys_menu` VALUES (39, 11, '删除字典', '', '', 'F', NULL, 'dict:delete', 0, 0);
INSERT INTO `sys_menu` VALUES (40, 11, '新增字典数据', '', '', 'F', NULL, 'dict:data:add', 0, 0);
INSERT INTO `sys_menu` VALUES (41, 11, '编辑字典数据', '', '', 'F', NULL, 'dict:data:edit', 0, 0);
INSERT INTO `sys_menu` VALUES (42, 11, '删除字典数据', '', '', 'F', NULL, 'dict:data:delete', 0, 0);
INSERT INTO `sys_menu` VALUES (43, 13, '新增参数', '', '', 'F', NULL, 'config:add', 0, 0);
INSERT INTO `sys_menu` VALUES (44, 13, '编辑参数', '', '', 'F', NULL, 'config:edit', 0, 0);
INSERT INTO `sys_menu` VALUES (45, 13, '删除参数', '', '', 'F', NULL, 'config:delete', 0, 0);
INSERT INTO `sys_menu` VALUES (46, 13, '写入Redis', '', '', 'F', NULL, 'config:sync', 0, 0);
INSERT INTO `sys_menu` VALUES (47, 17, '启动任务', '', '', 'F', NULL, 'job:start', 0, 0);
INSERT INTO `sys_menu` VALUES (48, 17, '停止任务', '', '', 'F', NULL, 'job:stop', 0, 0);
INSERT INTO `sys_menu` VALUES (49, 17, '执行一次', '', '', 'F', NULL, 'job:trigger', 0, 0);
INSERT INTO `sys_menu` VALUES (51, 2, '用户页面', '/system/user/userList', 'user/index', 'C', 'User', NULL, 0, 1);
INSERT INTO `sys_menu` VALUES (52, 2, '个人页面', '/system/user/profile', 'profile/index', 'C', 'UserFilled', NULL, 0, 0);
INSERT INTO `sys_menu` VALUES (53, 51, '重置密码', '', '', 'F', NULL, 'system:user:reset', 0, 0);
INSERT INTO `sys_menu` VALUES (57, 3, '角色管理测试1', '/system/role/ceshi', '', 'C', 'Apple', '', 0, 0);
INSERT INTO `sys_menu` VALUES (58, 1, '测试', '/system/ceshi', '', 'C', 'Basketball', '', 0, 0);

-- ----------------------------
-- Table structure for sys_post
-- ----------------------------
DROP TABLE IF EXISTS `sys_post`;
CREATE TABLE `sys_post`  (
  `post_id` bigint NOT NULL AUTO_INCREMENT COMMENT '岗位ID',
  `post_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '岗位名称',
  `dept_id` bigint NULL DEFAULT NULL COMMENT '所属部门ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `del_flag` tinyint NOT NULL DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
  `create_by` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `update_by` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`post_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 19 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '岗位表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_post
-- ----------------------------
INSERT INTO `sys_post` VALUES (8, '技术经理', 2, '2026-10-12 14:48:50', 0, NULL, NULL, NULL);
INSERT INTO `sys_post` VALUES (9, '程序员', 2, '2026-10-12 14:48:50', 0, NULL, NULL, NULL);
INSERT INTO `sys_post` VALUES (10, '会计', 4, '2026-10-12 14:48:50', 0, NULL, NULL, NULL);
INSERT INTO `sys_post` VALUES (12, '人事专员', 3, '2026-10-12 14:48:50', 0, NULL, NULL, NULL);
INSERT INTO `sys_post` VALUES (13, '后端开发', 2, '2026-10-13 11:27:25', 0, NULL, NULL, NULL);

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role`  (
  `role_id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色名称',
  `dept_id` bigint NULL DEFAULT NULL COMMENT '所属部门ID（角色=部门 1:1）',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`role_id`) USING BTREE,
  UNIQUE INDEX `uk_role_name`(`role_name` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 15 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '角色表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role
-- ----------------------------
INSERT INTO `sys_role` VALUES (1, '超级管理员', 1, '2026-10-12 10:16:41');
INSERT INTO `sys_role` VALUES (2, '财务人员', 4, '2026-10-12 12:56:53');
INSERT INTO `sys_role` VALUES (3, '人事人员', 3, '2026-10-12 12:56:53');
INSERT INTO `sys_role` VALUES (4, '技术人员', 2, '2026-10-12 12:56:53');
INSERT INTO `sys_role` VALUES (14, '测试', 2, '2026-10-16 14:35:03');

-- ----------------------------
-- Table structure for sys_role_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu`  (
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `menu_id` bigint NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (`role_id`, `menu_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '角色菜单关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role_menu
-- ----------------------------
INSERT INTO `sys_role_menu` VALUES (1, 1);
INSERT INTO `sys_role_menu` VALUES (1, 2);
INSERT INTO `sys_role_menu` VALUES (1, 3);
INSERT INTO `sys_role_menu` VALUES (1, 4);
INSERT INTO `sys_role_menu` VALUES (1, 5);
INSERT INTO `sys_role_menu` VALUES (1, 6);
INSERT INTO `sys_role_menu` VALUES (1, 11);
INSERT INTO `sys_role_menu` VALUES (1, 12);
INSERT INTO `sys_role_menu` VALUES (1, 13);
INSERT INTO `sys_role_menu` VALUES (1, 16);
INSERT INTO `sys_role_menu` VALUES (1, 17);
INSERT INTO `sys_role_menu` VALUES (1, 18);
INSERT INTO `sys_role_menu` VALUES (1, 19);
INSERT INTO `sys_role_menu` VALUES (1, 20);
INSERT INTO `sys_role_menu` VALUES (1, 21);
INSERT INTO `sys_role_menu` VALUES (1, 22);
INSERT INTO `sys_role_menu` VALUES (1, 23);
INSERT INTO `sys_role_menu` VALUES (1, 24);
INSERT INTO `sys_role_menu` VALUES (1, 25);
INSERT INTO `sys_role_menu` VALUES (1, 26);
INSERT INTO `sys_role_menu` VALUES (1, 27);
INSERT INTO `sys_role_menu` VALUES (1, 28);
INSERT INTO `sys_role_menu` VALUES (1, 29);
INSERT INTO `sys_role_menu` VALUES (1, 30);
INSERT INTO `sys_role_menu` VALUES (1, 31);
INSERT INTO `sys_role_menu` VALUES (1, 32);
INSERT INTO `sys_role_menu` VALUES (1, 33);
INSERT INTO `sys_role_menu` VALUES (1, 34);
INSERT INTO `sys_role_menu` VALUES (1, 35);
INSERT INTO `sys_role_menu` VALUES (1, 36);
INSERT INTO `sys_role_menu` VALUES (1, 37);
INSERT INTO `sys_role_menu` VALUES (1, 38);
INSERT INTO `sys_role_menu` VALUES (1, 39);
INSERT INTO `sys_role_menu` VALUES (1, 40);
INSERT INTO `sys_role_menu` VALUES (1, 41);
INSERT INTO `sys_role_menu` VALUES (1, 42);
INSERT INTO `sys_role_menu` VALUES (1, 43);
INSERT INTO `sys_role_menu` VALUES (1, 44);
INSERT INTO `sys_role_menu` VALUES (1, 45);
INSERT INTO `sys_role_menu` VALUES (1, 46);
INSERT INTO `sys_role_menu` VALUES (1, 47);
INSERT INTO `sys_role_menu` VALUES (1, 48);
INSERT INTO `sys_role_menu` VALUES (1, 49);
INSERT INTO `sys_role_menu` VALUES (1, 52);
INSERT INTO `sys_role_menu` VALUES (1, 57);
INSERT INTO `sys_role_menu` VALUES (2, 1);
INSERT INTO `sys_role_menu` VALUES (2, 2);
INSERT INTO `sys_role_menu` VALUES (2, 3);
INSERT INTO `sys_role_menu` VALUES (2, 5);
INSERT INTO `sys_role_menu` VALUES (2, 6);
INSERT INTO `sys_role_menu` VALUES (2, 11);
INSERT INTO `sys_role_menu` VALUES (2, 12);
INSERT INTO `sys_role_menu` VALUES (2, 13);
INSERT INTO `sys_role_menu` VALUES (2, 16);
INSERT INTO `sys_role_menu` VALUES (2, 17);
INSERT INTO `sys_role_menu` VALUES (2, 18);
INSERT INTO `sys_role_menu` VALUES (2, 19);
INSERT INTO `sys_role_menu` VALUES (2, 20);
INSERT INTO `sys_role_menu` VALUES (2, 21);
INSERT INTO `sys_role_menu` VALUES (2, 31);
INSERT INTO `sys_role_menu` VALUES (2, 32);
INSERT INTO `sys_role_menu` VALUES (2, 33);
INSERT INTO `sys_role_menu` VALUES (2, 34);
INSERT INTO `sys_role_menu` VALUES (2, 35);
INSERT INTO `sys_role_menu` VALUES (2, 36);
INSERT INTO `sys_role_menu` VALUES (2, 39);
INSERT INTO `sys_role_menu` VALUES (2, 40);
INSERT INTO `sys_role_menu` VALUES (2, 41);
INSERT INTO `sys_role_menu` VALUES (2, 42);
INSERT INTO `sys_role_menu` VALUES (2, 43);
INSERT INTO `sys_role_menu` VALUES (2, 44);
INSERT INTO `sys_role_menu` VALUES (2, 45);
INSERT INTO `sys_role_menu` VALUES (2, 46);
INSERT INTO `sys_role_menu` VALUES (2, 47);
INSERT INTO `sys_role_menu` VALUES (2, 48);
INSERT INTO `sys_role_menu` VALUES (2, 49);
INSERT INTO `sys_role_menu` VALUES (2, 52);
INSERT INTO `sys_role_menu` VALUES (2, 57);
INSERT INTO `sys_role_menu` VALUES (3, 1);
INSERT INTO `sys_role_menu` VALUES (3, 2);
INSERT INTO `sys_role_menu` VALUES (3, 3);
INSERT INTO `sys_role_menu` VALUES (3, 52);
INSERT INTO `sys_role_menu` VALUES (4, 1);
INSERT INTO `sys_role_menu` VALUES (4, 2);
INSERT INTO `sys_role_menu` VALUES (4, 3);
INSERT INTO `sys_role_menu` VALUES (4, 5);
INSERT INTO `sys_role_menu` VALUES (4, 6);
INSERT INTO `sys_role_menu` VALUES (4, 11);
INSERT INTO `sys_role_menu` VALUES (4, 12);
INSERT INTO `sys_role_menu` VALUES (4, 13);
INSERT INTO `sys_role_menu` VALUES (4, 16);
INSERT INTO `sys_role_menu` VALUES (4, 17);
INSERT INTO `sys_role_menu` VALUES (4, 52);
INSERT INTO `sys_role_menu` VALUES (14, 1);
INSERT INTO `sys_role_menu` VALUES (14, 2);
INSERT INTO `sys_role_menu` VALUES (14, 3);
INSERT INTO `sys_role_menu` VALUES (14, 52);

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `user_id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `user_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '登录账号',
  `dept_id` bigint NULL DEFAULT NULL COMMENT '所属部门ID',
  `password` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码(BCrypt加密后的密文)',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`user_id`) USING BTREE,
  UNIQUE INDEX `uk_user_name`(`user_name` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
-- ----------------------------
-- Table structure for sys_user_post
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_post`;
CREATE TABLE `sys_user_post`  (
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `post_id` bigint NOT NULL COMMENT '岗位ID',
  PRIMARY KEY (`user_id`, `post_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户-岗位关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user_post
-- ----------------------------
-- ----------------------------
-- Table structure for sys_user_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role`  (
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`user_id`, `role_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户角色关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user_role
-- ----------------------------
SET FOREIGN_KEY_CHECKS = 1;

-- Local development account. Change the password before deployment.
INSERT INTO `sys_user` (`user_id`, `user_name`, `dept_id`, `password`) VALUES (1, 'admin', 1, '$2a$10$htkMmgyZIfDuMpB3XQRI8.aOi9AYoGyYZLmvw9mQiyaRjKXlQapva');
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES (1, 1);
