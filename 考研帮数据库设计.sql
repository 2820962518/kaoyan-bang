-- ============================================================
-- 考研帮交流学习平台 - MySQL 数据库设计脚本
-- 版本: 1.0
-- 生成日期: 2026-06-23
-- ============================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS kaoyan_bang
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;

USE kaoyan_bang;

-- ============================================================
-- 1. 用户表 (sys_user)
-- 存储学生和管理员的基本信息
-- ============================================================
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
    `id`            BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '用户ID',
    `username`      VARCHAR(50)     NOT NULL                 COMMENT '登录用户名',
    `password`      VARCHAR(255)    NOT NULL                 COMMENT '加密后的密码',
    `nickname`      VARCHAR(50)     DEFAULT NULL             COMMENT '昵称/显示名',
    `avatar`        VARCHAR(500)    DEFAULT NULL             COMMENT '头像URL',
    `email`         VARCHAR(100)    DEFAULT NULL             COMMENT '邮箱',
    `phone`         VARCHAR(20)     DEFAULT NULL             COMMENT '手机号',
    `role`          TINYINT         NOT NULL DEFAULT 0       COMMENT '角色: 0=学生, 1=管理员',
    `status`        TINYINT         NOT NULL DEFAULT 1       COMMENT '帐号状态: 0=禁用, 1=启用, 2=注销',
    `target_score`  INT             DEFAULT NULL             COMMENT '目标考研分数',
    `target_major`  VARCHAR(100)    DEFAULT NULL             COMMENT '志愿专业',
    `created_at`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    `updated_at`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_status` (`status`),
    KEY `idx_role` (`role`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ============================================================
-- 2. 院校表 (university)
-- 存储高校基本信息
-- ============================================================
DROP TABLE IF EXISTS `university`;
CREATE TABLE `university` (
    `id`          BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '院校ID',
    `name`        VARCHAR(100)    NOT NULL                 COMMENT '院校名称',
    `logo`        VARCHAR(500)    DEFAULT NULL             COMMENT '校徽图片URL',
    `province`    VARCHAR(50)     DEFAULT NULL             COMMENT '所在省份',
    `city`        VARCHAR(50)     DEFAULT NULL             COMMENT '所在城市',
    `address`     VARCHAR(255)    DEFAULT NULL             COMMENT '详细地址',
    `contact`     VARCHAR(100)    DEFAULT NULL             COMMENT '联系电话/招生办电话',
    `website`     VARCHAR(200)    DEFAULT NULL             COMMENT '官网URL',
    `type`        VARCHAR(50)     DEFAULT NULL             COMMENT '院校类别: 985/211/双一流/普通',
    `category`    VARCHAR(50)     DEFAULT NULL             COMMENT '院校分类: 综合类/理工类/师范类/医药类等',
    `description` TEXT            DEFAULT NULL             COMMENT '院校简介',
    `sort_order`  INT             DEFAULT 0               COMMENT '排序权重(越大越靠前)',
    `created_at`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_name` (`name`),
    KEY `idx_province` (`province`),
    KEY `idx_type` (`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='院校信息表';

-- ============================================================
-- 3. 专业表 (major)
-- 存储各院校开设的硕士专业
-- ============================================================
DROP TABLE IF EXISTS `major`;
CREATE TABLE `major` (
    `id`            BIGINT        NOT NULL AUTO_INCREMENT  COMMENT '专业ID',
    `university_id` BIGINT        NOT NULL                 COMMENT '所属院校ID',
    `name`          VARCHAR(100)  NOT NULL                 COMMENT '专业名称',
    `code`          VARCHAR(20)   DEFAULT NULL             COMMENT '专业代码',
    `category`      VARCHAR(50)   DEFAULT NULL             COMMENT '学科门类: 工学/理学/文学/经济学等',
    `created_at`    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_university_id` (`university_id`),
    KEY `idx_name` (`name`),
    KEY `idx_category` (`category`),
    CONSTRAINT `fk_major_university` FOREIGN KEY (`university_id`) REFERENCES `university` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='专业表';

-- ============================================================
-- 4. 录取分数线表 (admission_score)
-- 存储各院校各专业往年录取分数，用于分数匹配计算
-- ============================================================
DROP TABLE IF EXISTS `admission_score`;
CREATE TABLE `admission_score` (
    `id`              BIGINT        NOT NULL AUTO_INCREMENT  COMMENT '记录ID',
    `university_id`   BIGINT        NOT NULL                 COMMENT '院校ID',
    `major_id`        BIGINT        DEFAULT NULL             COMMENT '专业ID(可为空,表示院校整体线)',
    `year`            INT           NOT NULL                 COMMENT '录取年份',
    `min_score`       DECIMAL(6,2)  DEFAULT NULL             COMMENT '最低录取分数',
    `avg_score`       DECIMAL(6,2)  DEFAULT NULL             COMMENT '平均录取分数',
    `max_score`       DECIMAL(6,2)  DEFAULT NULL             COMMENT '最高录取分数',
    `enrollment_count` INT          DEFAULT NULL             COMMENT '录取人数',
    `remark`          VARCHAR(255)  DEFAULT NULL             COMMENT '备注(如: 国家线/自划线等)',
    `created_at`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_university_id` (`university_id`),
    KEY `idx_major_id` (`major_id`),
    KEY `idx_year` (`year`),
    CONSTRAINT `fk_score_university` FOREIGN KEY (`university_id`) REFERENCES `university` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_score_major`      FOREIGN KEY (`major_id`)      REFERENCES `major` (`id`)      ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='录取分数线表';

-- ============================================================
-- 5. 文章表 (article)
-- 文章社区中用户发布的学习文章
-- ============================================================
DROP TABLE IF EXISTS `article`;
CREATE TABLE `article` (
    `id`             BIGINT        NOT NULL AUTO_INCREMENT  COMMENT '文章ID',
    `user_id`        BIGINT        NOT NULL                 COMMENT '作者用户ID',
    `title`          VARCHAR(200)  NOT NULL                 COMMENT '文章标题',
    `content`        LONGTEXT      NOT NULL                 COMMENT '文章正文',
    `summary`        VARCHAR(500)  DEFAULT NULL             COMMENT '文章摘要',
    `cover_image`    VARCHAR(500)  DEFAULT NULL             COMMENT '封面图URL',
    `category`       VARCHAR(50)   DEFAULT NULL             COMMENT '文章分类: 经验分享/资料推荐/政策解读/其他',
    `status`         TINYINT       NOT NULL DEFAULT 1       COMMENT '状态: 0=草稿, 1=待审核, 2=已发布, 3=驳回',
    `view_count`     INT           NOT NULL DEFAULT 0       COMMENT '浏览量',
    `like_count`     INT           NOT NULL DEFAULT 0       COMMENT '点赞数',
    `comment_count`  INT           NOT NULL DEFAULT 0       COMMENT '评论数',
    `review_comment` VARCHAR(500)  DEFAULT NULL             COMMENT '审核意见',
    `reviewer_id`    BIGINT        DEFAULT NULL             COMMENT '审核人ID(管理员)',
    `reviewed_at`    DATETIME      DEFAULT NULL             COMMENT '审核时间',
    `created_at`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_category` (`category`),
    KEY `idx_created_at` (`created_at`),
    CONSTRAINT `fk_article_user`     FOREIGN KEY (`user_id`)     REFERENCES `sys_user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_article_reviewer` FOREIGN KEY (`reviewer_id`) REFERENCES `sys_user` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章表';

-- ============================================================
-- 6. 文章评论表 (article_comment)
-- 文章下的评论与回复
-- ============================================================
DROP TABLE IF EXISTS `article_comment`;
CREATE TABLE `article_comment` (
    `id`         BIGINT      NOT NULL AUTO_INCREMENT  COMMENT '评论ID',
    `article_id` BIGINT      NOT NULL                 COMMENT '文章ID',
    `user_id`    BIGINT      NOT NULL                 COMMENT '评论用户ID',
    `parent_id`  BIGINT      DEFAULT NULL             COMMENT '父评论ID(支持嵌套回复)',
    `content`    TEXT        NOT NULL                 COMMENT '评论内容',
    `like_count` INT         NOT NULL DEFAULT 0       COMMENT '点赞数',
    `created_at` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
    PRIMARY KEY (`id`),
    KEY `idx_article_id` (`article_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_parent_id` (`parent_id`),
    CONSTRAINT `fk_comment_article` FOREIGN KEY (`article_id`) REFERENCES `article` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_comment_user`    FOREIGN KEY (`user_id`)    REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章评论表';

-- ============================================================
-- 7. 讨论帖表 (discussion_post)
-- 社区交流板块的讨论帖
-- ============================================================
DROP TABLE IF EXISTS `discussion_post`;
CREATE TABLE `discussion_post` (
    `id`          BIGINT        NOT NULL AUTO_INCREMENT  COMMENT '帖子ID',
    `user_id`     BIGINT        NOT NULL                 COMMENT '发帖用户ID',
    `title`       VARCHAR(200)  NOT NULL                 COMMENT '帖子标题',
    `content`     TEXT          NOT NULL                 COMMENT '帖子内容',
    `is_pinned`   TINYINT       NOT NULL DEFAULT 0       COMMENT '是否置顶: 0=否, 1=是',
    `view_count`  INT           NOT NULL DEFAULT 0       COMMENT '浏览量',
    `reply_count` INT           NOT NULL DEFAULT 0       COMMENT '回复数',
    `like_count`  INT           NOT NULL DEFAULT 0       COMMENT '点赞数',
    `status`      TINYINT       NOT NULL DEFAULT 0       COMMENT '状态: 0=正常, 1=已隐藏',
    `created_at`  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发帖时间',
    `updated_at`  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_created_at` (`created_at`),
    CONSTRAINT `fk_post_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社区讨论帖表';

-- ============================================================
-- 8. 讨论回复表 (discussion_reply)
-- 讨论帖下的回复
-- ============================================================
DROP TABLE IF EXISTS `discussion_reply`;
CREATE TABLE `discussion_reply` (
    `id`         BIGINT      NOT NULL AUTO_INCREMENT  COMMENT '回复ID',
    `post_id`    BIGINT      NOT NULL                 COMMENT '所属帖子ID',
    `user_id`    BIGINT      NOT NULL                 COMMENT '回复用户ID',
    `parent_id`  BIGINT      DEFAULT NULL             COMMENT '父回复ID(楼中楼)',
    `content`    TEXT        NOT NULL                 COMMENT '回复内容',
    `like_count` INT         NOT NULL DEFAULT 0       COMMENT '点赞数',
    `created_at` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '回复时间',
    PRIMARY KEY (`id`),
    KEY `idx_post_id` (`post_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_parent_id` (`parent_id`),
    CONSTRAINT `fk_reply_post` FOREIGN KEY (`post_id`) REFERENCES `discussion_post` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_reply_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='讨论回复表';

-- ============================================================
-- 9. 点赞记录表 (user_like)
-- 通用点赞记录(文章/评论/帖子/回复)
-- ============================================================
DROP TABLE IF EXISTS `user_like`;
CREATE TABLE `user_like` (
    `id`          BIGINT    NOT NULL AUTO_INCREMENT  COMMENT '记录ID',
    `user_id`     BIGINT    NOT NULL                 COMMENT '用户ID',
    `target_type` TINYINT   NOT NULL                 COMMENT '目标类型: 0=文章, 1=文章评论, 2=讨论帖, 3=讨论回复',
    `target_id`   BIGINT    NOT NULL                 COMMENT '目标ID',
    `created_at`  DATETIME  NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_target` (`user_id`, `target_type`, `target_id`),
    KEY `idx_target` (`target_type`, `target_id`),
    CONSTRAINT `fk_like_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='点赞记录表';

-- ============================================================
-- 10. 收藏记录表 (user_favorite)
-- 通用收藏记录(文章/院校/帖子)
-- ============================================================
DROP TABLE IF EXISTS `user_favorite`;
CREATE TABLE `user_favorite` (
    `id`          BIGINT    NOT NULL AUTO_INCREMENT  COMMENT '记录ID',
    `user_id`     BIGINT    NOT NULL                 COMMENT '用户ID',
    `target_type` TINYINT   NOT NULL                 COMMENT '收藏类型: 0=文章, 1=院校, 2=讨论帖',
    `target_id`   BIGINT    NOT NULL                 COMMENT '目标ID',
    `created_at`  DATETIME  NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_target` (`user_id`, `target_type`, `target_id`),
    KEY `idx_target` (`target_type`, `target_id`),
    CONSTRAINT `fk_favorite_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏记录表';

-- ============================================================
-- 初始化数据: 插入默认管理员账号 (密码: admin123, 需后续加密)
-- ============================================================
INSERT INTO `sys_user` (`username`, `password`, `nickname`, `role`, `status`)
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', '系统管理员', 1, 1);

-- ============================================================
-- 初始化测试院校数据 (部分示例)
-- ============================================================
INSERT INTO `university` (`name`, `province`, `city`, `type`, `category`, `description`) VALUES
('清华大学',   '北京市', '北京市', '985/211/双一流', '综合类', '清华大学是中国著名高等学府，坐落于北京西北部风景秀丽的清华园。'),
('北京大学',   '北京市', '北京市', '985/211/双一流', '综合类', '北京大学创办于1898年，初名京师大学堂，是中国第一所国立综合性大学。'),
('浙江大学',   '浙江省', '杭州市', '985/211/双一流', '综合类', '浙江大学坐落于杭州，是一所特色鲜明、在海内外有较大影响的综合型大学。'),
('复旦大学',   '上海市', '上海市', '985/211/双一流', '综合类', '复旦大学位于上海，是中国人自主创办的第一所高等院校。'),
('武汉大学',   '湖北省', '武汉市', '985/211/双一流', '综合类', '武汉大学环绕东湖水，坐拥珞珈山，校园环境优美，被誉为中国最美丽的大学之一。');

-- ============================================================
-- 初始化测试专业数据
-- ============================================================
INSERT INTO `major` (`university_id`, `name`, `code`, `category`) VALUES
-- 清华大学 (id=1)
(1, '计算机科学与技术', '081200', '工学'),
(1, '软件工程',         '083500', '工学'),
(1, '电子信息',         '085400', '工学'),
(1, '工商管理',         '120200', '管理学'),
-- 北京大学 (id=2)
(2, '计算机科学与技术', '081200', '工学'),
(2, '法学',             '030100', '法学'),
(2, '经济学',           '020200', '经济学'),
(2, '中国语言文学',     '050100', '文学'),
-- 浙江大学 (id=3)
(3, '计算机科学与技术', '081200', '工学'),
(3, '控制科学与工程',   '081100', '工学'),
(3, '软件工程',         '083500', '工学'),
(3, '临床医学',         '100200', '医学'),
-- 复旦大学 (id=4)
(4, '计算机科学与技术', '081200', '工学'),
(4, '新闻传播学',       '050300', '文学'),
(4, '金融学',           '020204', '经济学'),
(4, '临床医学',         '100200', '医学'),
-- 武汉大学 (id=5)
(5, '计算机科学与技术', '081200', '工学'),
(5, '测绘科学与技术',   '081600', '工学'),
(5, '法学',             '030100', '法学'),
(5, '图书情报与档案管理', '120500', '管理学');

-- ============================================================
-- 初始化测试录取分数数据 (2023-2025年)
-- ============================================================
INSERT INTO `admission_score` (`university_id`, `major_id`, `year`, `min_score`, `avg_score`, `max_score`, `enrollment_count`) VALUES
-- 清华大学-计算机 (major_id=1) - 高分学校
(1, 1, 2023, 395.00, 405.50, 420.00, 15),
(1, 1, 2024, 398.00, 408.00, 425.00, 18),
(1, 1, 2025, 400.00, 410.00, 428.00, 20),
-- 清华大学-软件工程 (major_id=2)
(1, 2, 2023, 385.00, 395.00, 410.00, 20),
(1, 2, 2024, 388.00, 398.00, 415.00, 22),
(1, 2, 2025, 390.00, 400.00, 418.00, 25),
-- 清华大学-电子信息 (major_id=3)
(1, 3, 2023, 390.00, 398.00, 412.00, 18),
(1, 3, 2024, 392.00, 400.00, 415.00, 20),
(1, 3, 2025, 395.00, 402.00, 418.00, 22),

-- 北京大学-计算机 (major_id=5)
(2, 5, 2023, 390.00, 400.00, 418.00, 12),
(2, 5, 2024, 393.00, 403.00, 420.00, 15),
(2, 5, 2025, 396.00, 406.00, 422.00, 18),

-- 浙江大学-计算机 (major_id=9)
(3, 9, 2023, 370.00, 382.00, 398.00, 25),
(3, 9, 2024, 373.00, 385.00, 400.00, 28),
(3, 9, 2025, 375.00, 388.00, 405.00, 30),
-- 浙江大学-软件工程 (major_id=11)
(3, 11, 2023, 360.00, 372.00, 390.00, 35),
(3, 11, 2024, 363.00, 375.00, 393.00, 38),
(3, 11, 2025, 365.00, 378.00, 396.00, 40),

-- 复旦大学-计算机 (major_id=13)
(4, 13, 2023, 372.00, 385.00, 400.00, 15),
(4, 13, 2024, 375.00, 388.00, 405.00, 16),
(4, 13, 2025, 378.00, 390.00, 408.00, 18),

-- 武汉大学-计算机 (major_id=17)
(5, 17, 2023, 355.00, 368.00, 385.00, 30),
(5, 17, 2024, 358.00, 370.00, 388.00, 32),
(5, 17, 2025, 360.00, 372.00, 390.00, 35);
