-- =============================================
-- 智能背单词系统 - 数据库设计
-- Database: word_master
-- =============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS word_master 
DEFAULT CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

USE word_master;

-- =============================================
-- 1. 用户表 (users)
-- =============================================
DROP TABLE IF EXISTS users;
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
    email VARCHAR(100) NOT NULL UNIQUE COMMENT '邮箱',
    avatar VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX idx_username (username),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- =============================================
-- 2. 单词表 (words)
-- =============================================
DROP TABLE IF EXISTS words;
CREATE TABLE words (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '单词ID',
    word VARCHAR(100) NOT NULL COMMENT '单词',
    phonetic VARCHAR(100) DEFAULT NULL COMMENT '音标',
    definition TEXT NOT NULL COMMENT '释义',
    example_sentence TEXT DEFAULT NULL COMMENT '例句',
    difficulty_level TINYINT DEFAULT 1 COMMENT '难度等级(1-5: 简单到困难)',
    category VARCHAR(50) DEFAULT 'general' COMMENT '分类(如: CET4, CET6, TOEFL等)',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标记',
    UNIQUE INDEX uk_word (word),
    INDEX idx_difficulty (difficulty_level),
    INDEX idx_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='单词表';

-- =============================================
-- 3. 学习记录表 (study_records)
-- =============================================
DROP TABLE IF EXISTS study_records;
CREATE TABLE study_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    word_id BIGINT NOT NULL COMMENT '单词ID',
    mastery_level TINYINT DEFAULT 0 COMMENT '掌握程度(0-5: 未学到精通)',
    review_count INT DEFAULT 0 COMMENT '复习次数',
    correct_count INT DEFAULT 0 COMMENT '正确次数',
    next_review_time DATETIME DEFAULT NULL COMMENT '下次复习时间',
    last_reviewed_at DATETIME DEFAULT NULL COMMENT '上次复习时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_user_word (user_id, word_id),
    INDEX idx_user_id (user_id),
    INDEX idx_next_review (next_review_time),
    INDEX idx_mastery (mastery_level),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (word_id) REFERENCES words(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学习记录表';

-- =============================================
-- 4. 初始单词数据 (示例数据)
-- =============================================
INSERT INTO words (word, phonetic, definition, example_sentence, difficulty_level, category) VALUES
('abandon', '/əˈbændən/', 'v. 抛弃，放弃；n. 放纵', 'He abandoned his wife and children.', 2, 'CET4'),
('ability', '/əˈbɪləti/', 'n. 能力，才能', 'She has the ability to solve complex problems.', 1, 'CET4'),
('absence', '/ˈæbsəns/', 'n. 缺席，不在；缺乏', 'His absence from the meeting was noticed.', 2, 'CET4'),
('absolute', '/ˈæbsəluːt/', 'adj. 绝对的，完全的', 'I have absolute confidence in her.', 2, 'CET4'),
('abstract', '/ˈæbstrækt/', 'adj. 抽象的；n. 摘要', 'The painting is very abstract.', 3, 'CET4'),
('academic', '/ˌækəˈdemɪk/', 'adj. 学术的；n. 学者', 'His academic achievements are impressive.', 2, 'CET4'),
('accelerate', '/əkˈseləreɪt/', 'v. 加速，促进', 'The car began to accelerate.', 3, 'CET6'),
('accept', '/əkˈsept/', 'v. 接受，承认', 'She accepted the job offer.', 1, 'CET4'),
('access', '/ˈækses/', 'n. 入口，通道；v. 访问', 'Students have access to the library.', 2, 'CET4'),
('accommodate', '/əˈkɒmədeɪt/', 'v. 容纳；提供住宿', 'The hotel can accommodate 500 guests.', 3, 'CET6'),
('accomplish', '/əˈkʌmplɪʃ/', 'v. 完成，实现', 'She accomplished her goal.', 2, 'CET4'),
('according', '/əˈkɔːdɪŋ/', 'prep. 根据，按照', 'According to the report, sales increased.', 1, 'CET4'),
('account', '/əˈkaʊnt/', 'n. 账户；叙述；v. 说明', 'I opened a bank account yesterday.', 2, 'CET4'),
('accurate', '/ˈækjərət/', 'adj. 准确的，精确的', 'The data is accurate and reliable.', 2, 'CET4'),
('achieve', '/əˈtʃiːv/', 'v. 实现，达到', 'He achieved great success in his career.', 1, 'CET4'),
('acknowledge', '/əkˈnɒlɪdʒ/', 'v. 承认；感谢', 'He acknowledged his mistake.', 3, 'CET6'),
('acquire', '/əˈkwaɪər/', 'v. 获得，取得', 'She acquired a new skill.', 2, 'CET4'),
('adapt', '/əˈdæpt/', 'v. 适应；改编', 'You must adapt to the new environment.', 2, 'CET4'),
('adequate', '/ˈædɪkwət/', 'adj. 足够的，适当的', 'We have adequate resources for the project.', 3, 'CET6'),
('adjust', '/əˈdʒʌst/', 'v. 调整，调节', 'Please adjust the volume.', 2, 'CET4'),
('administration', '/ədˌmɪnɪˈstreɪʃn/', 'n. 管理，行政', 'The administration announced new policies.', 3, 'CET6'),
('admire', '/ədˈmaɪər/', 'v. 钦佩，赞美', 'I admire her courage.', 2, 'CET4'),
('admit', '/ədˈmɪt/', 'v. 承认；准许进入', 'He admitted his mistake.', 2, 'CET4'),
('adopt', '/əˈdɒpt/', 'v. 采用；收养', 'They decided to adopt a child.', 2, 'CET4'),
('advance', '/ədˈvɑːns/', 'v. 前进；n. 进步', 'Technology continues to advance rapidly.', 2, 'CET4'),
('advantage', '/ədˈvɑːntɪdʒ/', 'n. 优势，好处', 'What are the advantages of this method?', 1, 'CET4'),
('adventure', '/ədˈventʃər/', 'n. 冒险；v. 冒险', 'Life is full of adventure.', 2, 'CET4'),
('advertise', '/ˈædvətaɪz/', 'v. 做广告，宣传', 'They advertise their products on TV.', 2, 'CET4'),
('advice', '/ədˈvaɪs/', 'n. 建议，忠告', 'She gave me some good advice.', 1, 'CET4'),
('advocate', '/ˈædvəkeɪt/', 'v. 提倡；n. 倡导者', 'He advocates for environmental protection.', 3, 'CET6');

-- =============================================
-- 5. 测试用户数据
-- 密码均为: 123456 (BCrypt加密)
-- =============================================
INSERT INTO users (username, password, email, avatar) VALUES
('admin', '$2a$10$EIXXkqdPtD.ywVSgfX8l4O4sM7tGxr0Q4UKFXC4bNbzJI0C5IbYbC', 'admin@wordmaster.com', NULL),
('test', '$2a$10$EIXXkqdPtD.ywVSgfX8l4O4sM7tGxr0Q4UKFXC4bNbzJI0C5IbYbC', 'test@example.com', NULL),
('zhangsan', '$2a$10$EIXXkqdPtD.ywVSgfX8l4O4sM7tGxr0Q4UKFXC4bNbzJI0C5IbYbC', 'zhangsan@example.com', NULL),
('lisi', '$2a$10$EIXXkqdPtD.ywVSgfX8l4O4sM7tGxr0Q4UKFXC4bNbzJI0C5IbYbC', 'lisi@example.com', NULL);

