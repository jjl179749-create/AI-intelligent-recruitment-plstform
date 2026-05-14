-- =============================================
-- 岗位模块数据库脚本
-- 创建日期: 2026-04-15
-- 说明: 包含岗位表、分类表、技能标签表、浏览记录表
-- =============================================

-- 使用数据库
USE recsystem;

-- =============================================
-- 1. 岗位表（job）
-- =============================================
DROP TABLE IF EXISTS `job`;
CREATE TABLE `job` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '岗位ID',
  `company_id` BIGINT NOT NULL COMMENT '企业ID（关联enterprise_profile表的id）',
  `title` VARCHAR(100) NOT NULL COMMENT '岗位名称',
  `description` TEXT NOT NULL COMMENT '职位描述',
  `requirements` TEXT NOT NULL COMMENT '职位要求',
  `salary_min` DECIMAL(10,2) NOT NULL COMMENT '最低薪资',
  `salary_max` DECIMAL(10,2) NOT NULL COMMENT '最高薪资',
  `salary_unit` VARCHAR(10) DEFAULT '月' COMMENT '薪资单位：月、年',
  `city` VARCHAR(50) NOT NULL COMMENT '工作城市',
  `address` VARCHAR(255) DEFAULT NULL COMMENT '详细地址',
  `experience_required` VARCHAR(20) DEFAULT NULL COMMENT '经验要求：不限、1年以下、1-3年、3-5年、5-10年、10年以上',
  `education_required` VARCHAR(20) DEFAULT NULL COMMENT '学历要求：不限、大专、本科、硕士、博士',
  `recruit_number` INT DEFAULT 1 COMMENT '招聘人数',
  `job_type` VARCHAR(20) DEFAULT '全职' COMMENT '工作类型：全职、兼职、实习',
  `welfare` VARCHAR(500) DEFAULT NULL COMMENT '岗位福利，多个用逗号分隔',
  `tags` VARCHAR(200) DEFAULT NULL COMMENT '岗位标签，多个用逗号分隔',
  `category_id` BIGINT DEFAULT NULL COMMENT '岗位分类ID',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-待审核，1-招聘中，2-已下架，3-已结束',
  `refresh_time` DATETIME DEFAULT NULL COMMENT '刷新时间',
  `view_count` INT DEFAULT 0 COMMENT '浏览量',
  `apply_count` INT DEFAULT 0 COMMENT '投递数',
  `deadline` DATE DEFAULT NULL COMMENT '截止日期',
  `created_by` BIGINT NOT NULL COMMENT '创建人ID',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_company_id` (`company_id`),
  KEY `idx_status` (`status`),
  KEY `idx_city` (`city`),
  KEY `idx_category` (`category_id`),
  KEY `idx_created_at` (`created_at`),
  KEY `idx_refresh_time` (`refresh_time`),
  FULLTEXT KEY `ft_title_desc` (`title`, `description`),
  CONSTRAINT `fk_job_company` FOREIGN KEY (`company_id`) REFERENCES `enterprise_profile` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='岗位表';

-- =============================================
-- 2. 岗位分类表（job_category）
-- =============================================
DROP TABLE IF EXISTS `job_category`;
CREATE TABLE `job_category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父分类ID，0表示一级分类',
  `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `level` TINYINT NOT NULL COMMENT '层级：1-一级，2-二级',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `icon` VARCHAR(255) DEFAULT NULL COMMENT '图标',
  `is_active` TINYINT DEFAULT 1 COMMENT '是否启用：0-禁用，1-启用',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='岗位分类表';

-- 初始化岗位分类数据
INSERT INTO `job_category` (`parent_id`, `name`, `level`, `sort_order`, `is_active`) VALUES
(0, '技术', 1, 1, 1),
(1, '后端开发', 2, 1, 1),
(1, '前端开发', 2, 2, 1),
(1, '移动端开发', 2, 3, 1),
(1, '算法工程师', 2, 4, 1),
(1, '测试工程师', 2, 5, 1),
(1, '运维工程师', 2, 6, 1),
(0, '产品', 1, 2, 1),
(7, '产品经理', 2, 1, 1),
(7, '产品运营', 2, 2, 1),
(7, '数据产品经理', 2, 3, 1),
(0, '设计', 1, 3, 1),
(11, 'UI设计', 2, 1, 1),
(11, '交互设计', 2, 2, 1),
(11, '视觉设计', 2, 3, 1),
(0, '运营', 1, 4, 1),
(15, '内容运营', 2, 1, 1),
(15, '用户运营', 2, 2, 1),
(15, '活动运营', 2, 3, 1),
(0, '市场', 1, 5, 1),
(19, '市场推广', 2, 1, 1),
(19, '品牌营销', 2, 2, 1),
(0, '销售', 1, 6, 1),
(22, '销售代表', 2, 1, 1),
(22, '大客户经理', 2, 2, 1),
(0, '人事', 1, 7, 1),
(25, 'HRBP', 2, 1, 1),
(25, '招聘专员', 2, 2, 1),
(25, '培训专员', 2, 3, 1);

-- =============================================
-- 3. 岗位技能标签表（job_skill_tag）
-- =============================================
DROP TABLE IF EXISTS `job_skill_tag`;
CREATE TABLE `job_skill_tag` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `job_id` BIGINT NOT NULL COMMENT '岗位ID',
  `skill_name` VARCHAR(50) NOT NULL COMMENT '技能名称',
  `importance` TINYINT DEFAULT 1 COMMENT '重要程度：1-一般，2-重要，3-必须',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_job_id` (`job_id`),
  KEY `idx_skill_name` (`skill_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='岗位技能标签表';

-- =============================================
-- 4. 岗位浏览记录表（job_view_log）
-- =============================================
DROP TABLE IF EXISTS `job_view_log`;
CREATE TABLE `job_view_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `job_id` BIGINT NOT NULL COMMENT '岗位ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `view_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '浏览时间',
  `duration` INT DEFAULT 0 COMMENT '浏览时长（秒）',
  PRIMARY KEY (`id`),
  KEY `idx_job_id` (`job_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_view_time` (`view_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='岗位浏览记录表';

-- =============================================
-- 5. 创建索引（性能优化）
-- =============================================

-- 岗位表复合索引
ALTER TABLE `job` ADD INDEX `idx_status_city` (`status`, `city`);
ALTER TABLE `job` ADD INDEX `idx_status_category` (`status`, `category_id`);
ALTER TABLE `job` ADD INDEX `idx_company_status` (`company_id`, `status`);

-- 浏览记录普通索引（支持按用户和岗位查询）
ALTER TABLE `job_view_log` ADD INDEX `idx_job_user_time` (`job_id`, `user_id`, `view_time`);

-- =============================================
-- 6. 插入测试数据（可选）
-- =============================================

-- 插入测试岗位数据
INSERT INTO `job` (`company_id`, `title`, `description`, `requirements`, `salary_min`, `salary_max`, 
                   `salary_unit`, `city`, `experience_required`, `education_required`, 
                   `recruit_number`, `job_type`, `welfare`, `tags`, `category_id`, `status`, 
                   `refresh_time`, `created_by`) VALUES
(2, 'Java后端开发工程师', 
 '负责公司核心业务系统的后端开发，参与系统架构设计和优化。',
 '1. 计算机相关专业本科及以上学历\n2. 3年以上Java开发经验\n3. 熟练掌握Spring Boot、MyBatis等框架\n4. 熟悉MySQL数据库，具备SQL优化能力\n5. 了解Redis、MQ等中间件\n6. 具备良好的沟通能力和团队协作精神',
 15000.00, 25000.00, '月', '北京', '3-5年', '本科', 2, '全职', 
 '五险一金,年终奖,弹性工作,带薪年假', '急聘,高薪', 2, 1, NOW(), 2),

(2, 'Vue前端开发工程师',
 '负责公司Web应用的前端开发，优化用户体验。',
 '1. 计算机相关专业本科及以上学历\n2. 2年以上前端开发经验\n3. 精通Vue.js框架及其生态\n4. 熟悉HTML5、CSS3、JavaScript\n5. 了解Webpack、Vite等构建工具\n6. 具备良好的代码规范意识',
 12000.00, 20000.00, '月', '上海', '1-3年', '本科', 1, '全职',
 '五险一金,周末双休,节日福利', '热招', 3, 1, NOW(), 2),

(3, '产品经理',
 '负责产品的规划、设计和迭代优化。',
 '1. 本科及以上学历，3年以上产品经验\n2. 具备优秀的逻辑思维和分析能力\n3. 熟练使用Axure、XMind等产品工具\n4. 良好的沟通协调能力\n5. 有B端产品经验者优先',
 18000.00, 30000.00, '月', '深圳', '3-5年', '本科', 1, '全职',
 '五险一金,股票期权,弹性工作', '急聘', 8, 1, NOW(), 3),

(2, 'Python算法工程师',
 '负责机器学习算法的研发和优化。',
 '1. 硕士及以上学历，计算机、数学相关专业\n2. 扎实的机器学习理论基础\n3. 熟练掌握Python编程\n4. 熟悉TensorFlow或PyTorch框架\n5. 有NLP或推荐系统经验者优先',
 25000.00, 40000.00, '月', '北京', '3-5年', '硕士', 1, '全职',
 '五险一金,年终奖,技术培训,免费三餐', '高薪,急聘', 4, 1, NOW(), 2),

(3, 'UI设计师',
 '负责产品的UI设计和视觉优化。',
 '1. 设计相关专业本科及以上学历\n2. 2年以上UI设计经验\n3. 精通Sketch、Figma等设计工具\n4. 具备良好的审美和创新能力\n5. 有移动端设计经验者优先',
 10000.00, 18000.00, '月', '广州', '1-3年', '本科', 1, '全职',
 '五险一金,弹性工作,团建活动', '', 12, 1, NOW(), 3);

-- 插入测试技能标签数据
INSERT INTO `job_skill_tag` (`job_id`, `skill_name`, `importance`) VALUES
(1, 'Java', 3),
(1, 'Spring Boot', 3),
(1, 'MySQL', 2),
(1, 'Redis', 2),
(1, 'MyBatis', 2),
(1, '微服务', 1),

(2, 'Vue.js', 3),
(2, 'JavaScript', 3),
(2, 'HTML5', 2),
(2, 'CSS3', 2),
(2, 'Element Plus', 1),

(3, '产品设计', 3),
(3, '需求分析', 3),
(3, 'Axure', 2),
(3, '数据分析', 2),

(4, 'Python', 3),
(4, '机器学习', 3),
(4, 'TensorFlow', 2),
(4, '深度学习', 2),
(4, 'NLP', 1),

(5, 'UI设计', 3),
(5, 'Figma', 3),
(5, 'Sketch', 2),
(5, 'Photoshop', 2);

-- =============================================
-- 完成提示
-- =============================================
SELECT '岗位模块数据库创建成功！' AS message;
SELECT COUNT(*) AS category_count FROM job_category;
SELECT COUNT(*) AS job_count FROM job;
SELECT COUNT(*) AS skill_tag_count FROM job_skill_tag;
