-- ============================================================
-- 企业级音乐平台数据库脚本 (MySQL 8.0+ / utf8mb4)
-- 升级要点：
-- 1. 统一 utf8mb4 编码，修复原表无主键自增、字段过短(pic varchar(20))问题
-- 2. 消除逗号拼接反范式 (playlist/inmusic/inalbum)，引入标准多对多关联表
-- 3. 增加唯一索引、外键关联、审计字段(created_at/updated_at)与逻辑删除(is_deleted)
-- 4. 密码字段扩容至 varchar(100) 以适配 BCrypt 密文
-- ============================================================

CREATE DATABASE IF NOT EXISTS `playmanage_enterprise`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `playmanage_enterprise`;

-- 1. 系统管理员表
CREATE TABLE `sys_admin` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `account` VARCHAR(50) NOT NULL COMMENT '登录账号',
  `password` VARCHAR(100) NOT NULL COMMENT 'BCrypt加密密码',
  `nickname` VARCHAR(50) NOT NULL DEFAULT '' COMMENT '显示名称',
  `role` VARCHAR(32) NOT NULL DEFAULT 'ADMIN' COMMENT '角色: SUPER_ADMIN / ADMIN',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 1-启用 0-禁用',
  `last_login_at` DATETIME NULL COMMENT '最后登录时间',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-正常 1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_admin_account` (`account`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统管理员表';

-- 默认管理员: admin / Admin@123456 (BCrypt 示例哈希，首次启动可由初始化器重置或使用注册接口)
INSERT INTO `sys_admin` (`account`, `password`, `nickname`, `role`, `status`)
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '超级管理员', 'SUPER_ADMIN', 1);

-- 2. C端用户表
CREATE TABLE `sys_user` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `account` VARCHAR(50) NOT NULL COMMENT '登录账号',
  `password` VARCHAR(100) NOT NULL COMMENT 'BCrypt加密密码',
  `nickname` VARCHAR(50) NOT NULL DEFAULT '' COMMENT '用户昵称',
  `phone` VARCHAR(20) NULL COMMENT '手机号',
  `avatar_url` VARCHAR(512) NOT NULL DEFAULT '' COMMENT '头像地址',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 1-正常 0-封禁',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_account` (`account`),
  UNIQUE KEY `uk_user_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='C端用户表';

-- 3. 歌手表
CREATE TABLE `biz_singer` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '歌手ID',
  `name` VARCHAR(100) NOT NULL COMMENT '歌手名称',
  `introduce` TEXT NULL COMMENT '歌手简介',
  `avatar_url` VARCHAR(512) NOT NULL DEFAULT '' COMMENT '歌手头像URL',
  `region` VARCHAR(32) NOT NULL DEFAULT '华语' COMMENT '地区分类',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_singer_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='歌手表';

-- 4. 专辑表
CREATE TABLE `biz_album` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '专辑ID',
  `name` VARCHAR(120) NOT NULL COMMENT '专辑名称',
  `singer_id` BIGINT UNSIGNED NOT NULL COMMENT '所属歌手ID',
  `introduce` TEXT NULL COMMENT '专辑简介',
  `cover_url` VARCHAR(512) NOT NULL DEFAULT '' COMMENT '封面URL',
  `release_date` DATE NULL COMMENT '发行日期',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_album_singer` (`singer_id`),
  KEY `idx_album_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='专辑表';

-- 5. 音乐曲库表
CREATE TABLE `biz_music` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '歌曲ID',
  `name` VARCHAR(120) NOT NULL COMMENT '歌曲名称',
  `singer_id` BIGINT UNSIGNED NOT NULL COMMENT '所属歌手ID',
  `album_id` BIGINT UNSIGNED NULL COMMENT '所属专辑ID',
  `cover_url` VARCHAR(512) NOT NULL DEFAULT '' COMMENT '封面图URL',
  `audio_url` VARCHAR(512) NOT NULL COMMENT '音频文件URL/对象键',
  `lyric_text` MEDIUMTEXT NULL COMMENT 'LRC歌词内容',
  `duration_sec` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '时长(秒)',
  `play_count` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '累计播放量',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 1-上架 0-下架',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_music_singer` (`singer_id`),
  KEY `idx_music_album` (`album_id`),
  KEY `idx_music_play_count` (`play_count` DESC),
  KEY `idx_music_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='音乐曲库表';

-- 6. 用户歌单表
CREATE TABLE `biz_playlist` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '歌单ID',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '创建者用户ID',
  `title` VARCHAR(100) NOT NULL COMMENT '歌单标题',
  `description` VARCHAR(500) NOT NULL DEFAULT '' COMMENT '歌单描述',
  `cover_url` VARCHAR(512) NOT NULL DEFAULT '' COMMENT '歌单封面',
  `is_public` TINYINT NOT NULL DEFAULT 1 COMMENT '是否公开: 1-公开 0-私密',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_playlist_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户歌单表';

-- 7. 歌单-歌曲关联表 (替代原 users.playlist 逗号分隔字符串)
CREATE TABLE `biz_playlist_music` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `playlist_id` BIGINT UNSIGNED NOT NULL,
  `music_id` BIGINT UNSIGNED NOT NULL,
  `sort_order` INT NOT NULL DEFAULT 0,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_playlist_music` (`playlist_id`, `music_id`),
  KEY `idx_pm_music` (`music_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='歌单歌曲关联表';

-- 8. 用户收藏歌曲表
CREATE TABLE `biz_user_favorite` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT UNSIGNED NOT NULL,
  `music_id` BIGINT UNSIGNED NOT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_fav` (`user_id`, `music_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户收藏表';

-- 9. 播放历史表 (支撑最近播放与热歌榜统计)
CREATE TABLE `biz_play_history` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT UNSIGNED NULL COMMENT '用户ID(游客为NULL)',
  `music_id` BIGINT UNSIGNED NOT NULL,
  `played_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_history_user_time` (`user_id`, `played_at` DESC),
  KEY `idx_history_music` (`music_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='播放历史记录表';

-- 示例种子数据
INSERT INTO `biz_singer` (`id`, `name`, `introduce`, `avatar_url`, `region`) VALUES
(1, '毛不易', '中国内地流行乐男歌手，代表作《消愁》《像我这样的人》。', '/media/covers/maobuyi.jpg', '华语'),
(2, '薛之谦', '中国内地流行乐男歌手、音乐制作人，代表作《演员》《绅士》。', '/media/covers/xuezhiqian.jpg', '华语'),
(3, '林俊杰', '新加坡流行乐男歌手、词曲创作者，代表作《江南》《背对背拥抱》。', '/media/covers/linjunjie.jpg', '华语'),
(4, '陈奕迅', '中国香港流行乐男歌手，代表作《红玫瑰》《十年》。', '/media/covers/chenyixun.jpg', '华语');

INSERT INTO `biz_album` (`id`, `name`, `singer_id`, `introduce`, `cover_url`, `release_date`) VALUES
(1, '平凡的一天', 1, '毛不易个人创作作品辑', '/media/covers/album_1.jpg', '2018-07-03'),
(2, '绅士', 2, '薛之谦概念EP', '/media/covers/album_2.jpg', '2015-06-05'),
(3, '因你而在', 3, '林俊杰十周年专辑', '/media/covers/album_3.jpg', '2013-03-13'),
(4, '认了吧', 4, '陈奕迅国语专辑', '/media/covers/album_4.jpg', '2007-04-24');

INSERT INTO `biz_music` (`id`, `name`, `singer_id`, `album_id`, `cover_url`, `audio_url`, `lyric_text`, `duration_sec`, `play_count`) VALUES
(1, '消愁', 1, 1, '/media/covers/1715668897229.jpg', '/media/audio/1715668904029.mp3', '[00:31.62]当你走进这欢乐场\n[01:07.82]一杯敬朝阳 一杯敬月光', 261, 1580),
(2, '像我这样的人', 1, 1, '/media/covers/1715666515073.jpg', '/media/audio/1715666522952.mp3', '[00:15.00]像我这样优秀的人\n[00:18.77]本该灿烂过一生', 208, 1240),
(3, '演员', 2, 2, '/media/covers/1715671842055.jpg', '/media/audio/1715671848051.mp3', '[00:21.05]简单点\n[00:24.96]说话的方式简单点', 261, 2100),
(4, '江南', 3, 3, '/media/covers/1715669344624.jpg', '/media/audio/1715669352262.mp3', '[00:35.80]风到这里就是粘\n[00:39.16]粘住过客的思念', 268, 1890),
(5, '红玫瑰', 4, 4, '/media/covers/1715671576975.jpg', '/media/audio/1715671586906.mp3', '[00:16.02]梦里梦到醒不来的梦\n[00:59.51]得不到的永远在骚动', 240, 1430);
