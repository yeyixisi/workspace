-- 第一步：创建数据库paltform
create database platform_study;

-- 第二步：使用数据库paltform
use platform_study;

-- 第三步：创建表格
/*role
create table users1(
`userid` int NOT NULL AUTO_INCREMENT,
`username` varchar(32) not null unique,
`password` varchar(255) not null,
`enable` boolean default true,
`locked` boolean default false,
primary key(`userid`)
);*/

-- User Table
CREATE TABLE `user` (
    `user_id` INT PRIMARY KEY AUTO_INCREMENT,
    `telephone` VARCHAR(20) NOT NULL UNIQUE CHECK (LENGTH(telephone) = 11),
    `username` VARCHAR(15) NOT NULL CHECK (
        LENGTH(username) BETWEEN 6 AND 15
    ),
    `password` CHAR(60) NOT NULL,
    `identity` ENUM('student', 'teacher', 'root') NOT NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) AUTO_INCREMENT = 1;

-- Course Table
CREATE TABLE course (
    `course_id` INT PRIMARY KEY AUTO_INCREMENT,
    `course_name` VARCHAR(30) NOT NULL,
    `teacher_id` INT NOT NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (teacher_id) REFERENCES `user` (user_id)
) AUTO_INCREMENT = 1;

-- Student-Course Relationship
CREATE TABLE student_course (
    `student_id` INT NOT NULL,
    `course_id` INT NOT NULL,
    `enrollment_date` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (student_id, course_id),
    FOREIGN KEY (student_id) REFERENCES `user` (user_id),
    FOREIGN KEY (course_id) REFERENCES course (course_id)
);

-- Job Table
CREATE TABLE job (
    `job_id` INT PRIMARY KEY AUTO_INCREMENT,
    `course_id` INT NOT NULL,
    `description` TEXT NOT NULL,
    `pdf_path` VARCHAR(512) NOT NULL,
    FOREIGN KEY (course_id) REFERENCES course (course_id)
) AUTO_INCREMENT = 1;

-- Job Submission
CREATE TABLE job_submission (
    `submission_id` INT PRIMARY KEY AUTO_INCREMENT,
    `student_id` INT NOT NULL,
    `job_id` INT NOT NULL,
    `grade` DECIMAL(5, 2) CHECK (grade BETWEEN 0 AND 100),
    `submitted_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `late_submission` BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (student_id) REFERENCES `user` (user_id),
    FOREIGN KEY (job_id) REFERENCES job (job_id)
) AUTO_INCREMENT = 1;

-- Course Resource
CREATE TABLE course_resource (
    `resource_id` INT PRIMARY KEY AUTO_INCREMENT,
    `course_id` INT NOT NULL,
    `url` VARCHAR(2048) NOT NULL,
    `resource_type` ENUM('video', 'document', 'link') NOT NULL,
    FOREIGN KEY (course_id) REFERENCES course (course_id)
) AUTO_INCREMENT = 1;

-- Role Table
CREATE TABLE `role` (
    `role_id` INT PRIMARY KEY AUTO_INCREMENT,
    `role_name` VARCHAR(30) NOT NULL UNIQUE,
    `permission` JSON NOT NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) AUTO_INCREMENT = 1;

-- Friends Relationship
CREATE TABLE friends (
    `requester_id` INT NOT NULL,
    `acceptor_id` INT NOT NULL,
    `established_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (requester_id, acceptor_id),
    FOREIGN KEY (requester_id) REFERENCES `user` (user_id),
    FOREIGN KEY (acceptor_id) REFERENCES `user` (user_id)
);

-- Group Table
CREATE TABLE `group` (
    `group_id` INT PRIMARY KEY AUTO_INCREMENT,
    `owner_id` INT NOT NULL,
    `group_name` VARCHAR(30) NOT NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `members_count` INT DEFAULT 1,
    FOREIGN KEY (owner_id) REFERENCES `user` (user_id)
) AUTO_INCREMENT = 1;

-- Group Membership
CREATE TABLE group_member (
    `group_id` INT NOT NULL,
    `user_id` INT NOT NULL,
    `joined_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `role` ENUM('member', 'admin') NOT NULL,
    PRIMARY KEY (group_id, user_id),
    FOREIGN KEY (group_id) REFERENCES `group` (group_id),
    FOREIGN KEY (user_id) REFERENCES `user` (user_id)
);

-- Group Chat
CREATE TABLE group_chat (
    `message_id` INT PRIMARY KEY AUTO_INCREMENT,
    `group_id` INT NOT NULL,
    `sender_id` INT NOT NULL,
    `content` TEXT NOT NULL,
    `time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `message_type` ENUM('text', 'image', 'file'),
    FOREIGN KEY (group_id) REFERENCES `group` (group_id),
    FOREIGN KEY (sender_id) REFERENCES `user` (user_id)
) AUTO_INCREMENT = 1;

-- User Table (生成8条)
INSERT INTO
    `user` (
        telephone,
        username,
        password,
        identity
    )
VALUES (
        '17872113467',
        'teacher_czw',
        '123456',
        'teacher'
    ),
    (
        '18678098121',
        'admin_shw',
        '123456',
        'root'
    ),
    (
        '18012345678',
        'student_xy',
        '123456',
        'student'
    ),
    (
        '13012345678',
        'student_hq',
        '123456',
        'student'
    ),
    (
        '13023456789',
        'student_fyq',
        '123456',
        'student'
    ),
    (
        '18907559399',
        'student_djs',
        '123456',
        'student'
    ),
    (
        '18812345678',
        'student01',
        '$2a$10$E9x8Z7Jz1Uo6Zq3vV4sZzO',
        'student'
    ),
    (
        '18823456789',
        'teacher_li',
        '$2a$10$W2s5dRfT9iKjL3hH6yM8vB',
        'teacher'
    ),
    (
        '18834567890',
        'admin_root',
        '$2a$10$Qw3e5tY7uI9o0pL1Kj3hFv',
        'root'
    ),
    (
        '13112345678',
        'emma_wang',
        '$2a$10$R4t5y7U9I0O1L2K3J4H5F6',
        'student'
    ),
    (
        '13123456789',
        'alex_chen',
        '$2a$10$T6y7U8I9O0P1L2K3J4H5G7',
        'student'
    ),
    (
        '13134567890',
        'dr_zhang',
        '$2a$10$Y8U9I0O1P2L3K4J5H6F7G8',
        'teacher'
    ),
    (
        '18600001111',
        'sara_liu',
        '$2a$10$I9O0P1L2K3J4H5G6F7D8S9',
        'student'
    ),
    (
        '18611112222',
        'prof_wang',
        '$2a$10$P1L2K3J4H5G6F7D8S9A0Q1',
        'teacher'
    );

-- Course Table (生成6条)
INSERT INTO
    course (course_name, teacher_id)
VALUES ('高等数学', 2),
    ('大学英语', 3),
    ('数据结构', 6),
    ('计算机网络', 8),
    ('软件工程', 2),
    ('人工智能导论', 8);

-- Student_Course (生成10条)
INSERT INTO
    student_course (student_id, course_id)
VALUES (1, 1),
    (1, 2),
    (4, 3),
    (5, 1),
    (5, 4),
    (7, 5),
    (4, 2),
    (5, 5),
    (7, 3),
    (1, 5);

-- Job Table (生成8条)
INSERT INTO
    job (
        course_id,
        description,
        pdf_path
    )
VALUES (
        1,
        '第一次作业：微积分基础',
        '/docs/math/job1.pdf'
    ),
    (
        1,
        '第二次作业：微分方程',
        '/docs/math/job2.pdf'
    ),
    (
        3,
        '链表实现实验',
        '/docs/ds/lab1.pdf'
    ),
    (
        4,
        'TCP协议分析报告',
        '/docs/cn/report1.pdf'
    ),
    (
        5,
        '需求规格说明书',
        '/docs/se/srs.docx'
    ),
    (
        6,
        '机器学习基础练习',
        '/docs/ai/exercise1.ipynb'
    ),
    (
        2,
        '英语作文提交',
        '/docs/eng/essay1.doc'
    ),
    (
        3,
        '树结构编程作业',
        '/docs/ds/tree.py'
    );

-- Job_Submission (生成12条)
INSERT INTO
    job_submission (
        student_id,
        job_id,
        grade,
        late_submission
    )
VALUES (1, 1, 85.5, FALSE),
    (1, 2, 92.0, TRUE),
    (4, 3, 78.5, FALSE),
    (5, 1, 88.0, FALSE),
    (5, 5, 95.5, FALSE),
    (7, 6, 81.0, TRUE),
    (4, 7, 79.5, FALSE),
    (5, 8, 94.5, FALSE),
    (7, 3, 83.0, TRUE),
    (1, 5, 90.5, FALSE),
    (4, 4, 76.0, TRUE),
    (5, 6, 89.5, FALSE);

-- Course_Resource (生成9条)
INSERT INTO
    course_resource (course_id, url, resource_type)
VALUES (
        1,
        'https://edu.com/math/lecture1.mp4',
        'video'
    ),
    (
        1,
        '/docs/math/textbook.pdf',
        'document'
    ),
    (
        3,
        'https://ds-algo.com/lab-guide',
        'link'
    ),
    (
        4,
        'https://edu.com/cn/slides.ppt',
        'document'
    ),
    (
        5,
        '/video/se/uml-tutorial.mp4',
        'video'
    ),
    (
        6,
        'https://ai-blog.org/intro',
        'link'
    ),
    (
        2,
        '/docs/eng/grammar.pdf',
        'document'
    ),
    (
        3,
        'https://ds-algo.com/code-examples',
        'link'
    ),
    (
        5,
        '/docs/se/case-study.docx',
        'document'
    );

-- Role Table (生成6条)
INSERT INTO
    `role` (role_name, permission)
VALUES (
        'ROLE_Student',
        '{"read": true, "submit": true}'
    ),
    (
        'ROLE_Teacher',
        '{"create_course": true, "grade": true}'
    ),
    (
        'ROLE_Admin',
        '{"manage_users": true, "audit": true}'
    );

-- Friends (生成8条)
INSERT INTO
    friends (requester_id, acceptor_id)
VALUES (1, 4),
    (1, 5),
    (4, 5),
    (2, 6),
    (3, 8),
    (7, 4),
    (5, 7),
    (6, 8);

-- Group Table (生成6条)
INSERT INTO
    `group` (owner_id, group_name)
VALUES (2, '数学学习小组'),
    (6, '数据结构讨论组'),
    (8, '网络技术交流'),
    (2, '软件工程项目组'),
    (8, 'AI兴趣小组'),
    (3, '英语角');

-- Group_Member (生成15条)
INSERT INTO
    group_member (group_id, user_id, role)
VALUES (1, 2, 'admin'),
    (1, 1, 'member'),
    (1, 4, 'member'),
    (2, 6, 'admin'),
    (2, 4, 'member'),
    (2, 5, 'member'),
    (3, 8, 'admin'),
    (3, 7, 'member'),
    (3, 5, 'member'),
    (4, 2, 'admin'),
    (4, 5, 'member'),
    (4, 7, 'member'),
    (5, 8, 'admin'),
    (5, 4, 'member'),
    (5, 1, 'member');

-- Group_Chat (生成12条)
INSERT INTO
    group_chat (
        group_id,
        sender_id,
        content,
        message_type
    )
VALUES (1, 2, '欢迎加入数学学习小组！', 'text'),
    (1, 1, '今天的作业什么时候交？', 'text'),
    (2, 6, '请查看实验指导文档', 'file'),
    (3, 8, '网络拓扑图已上传', 'image'),
    (4, 5, '需求文档初稿请审阅', 'file'),
    (1, 4, '这个公式怎么推导？', 'text'),
    (2, 4, '链表反转的代码示例', 'file'),
    (3, 7, '抓包数据截图', 'image'),
    (4, 2, '项目会议通知', 'text'),
    (5, 1, '神经网络演示文件', 'file'),
    (6, 3, '英语角活动安排', 'text');

use platform_study;

CREATE TABLE `user_role` (
    `id` INT PRIMARY KEY AUTO_INCREMENT,
    `username` VARCHAR(15) NOT NULL CHECK (
        LENGTH(username) BETWEEN 6 AND 15
    ),
    `rolename` VARCHAR(30) NOT NULL
) AUTO_INCREMENT = 1;

INSERT INTO
    `user_role` (username, rolename)
VALUES ('teacher_czw', 'ROLE_Teacher'),
    ('admin_shw', 'ROLE_Admin'),
    ('teacher_czw', 'ROLE_Student'),
    ('student_xy', 'ROLE_Student'),
    ('student_hq', 'ROLE_Student'),
    ('student_fyq', 'ROLE_Student'),
    ('student_djs', 'ROLE_Student'),
    ('admin_root', 'ROLE_Admin'),
    ('teacher_li', 'ROLE_Teacher'),
    ('dr_zhang', 'ROLE_Student');

-- 如果表名是保留字（如 `user`），需用反引号包裹
CREATE VIEW `v_users_user_role_roles` AS
SELECT
    `u`.`username` AS `username`, -- 明确指定别名（可选）
    `r`.`role_name` AS `rolename`,
    `r`.`permission` AS `permission`
FROM
    `user` `u` -- MySQL中必须用反引号包裹保留字表名
    INNER JOIN `user_role` `ur` ON `u`.`username` = `ur`.`username`
    INNER JOIN `role` `r` ON `ur`.`rolename` = `r`.`role_name`;
-- 修改字段类型并添加非空约束
ALTER TABLE role MODIFY COLUMN permission VARCHAR(64) NOT NULL;

select * from user where username = 'admin_shw';

INSERT INTO
    `user` (
        telephone,
        username,
        password,
        identity
    )
VALUES (
        '17876663467',
        '李华',
        '123456',
        'teacher'
    );

use platform_study;

ALTER TABLE course
ADD COLUMN `start_time` DATETIME NOT NULL DEFAULT '2025-01-01 00:00:00' COMMENT '开始时间',
ADD COLUMN `end_time` DATETIME NOT NULL DEFAULT '2025-01-31 23:59:59' COMMENT '结束时间';

-- 高等数学（假设 course_id = 1）
UPDATE course
SET
    start_time = '2023-09-01 08:00:00',
    end_time = '2024-01-15 17:00:00'
WHERE
    course_id = 1;

-- 大学英语（假设 course_id = 2）
UPDATE course
SET
    start_time = '2023-09-01 09:30:00',
    end_time = '2023-12-20 16:30:00'
WHERE
    course_id = 2;

-- 数据结构（假设 course_id = 3）
UPDATE course
SET
    start_time = '2023-10-10 10:00:00',
    end_time = '2024-02-01 18:00:00'
WHERE
    course_id = 3;

-- 计算机网络（假设 course_id = 4）
UPDATE course
SET
    start_time = '2024-03-01 13:00:00',
    end_time = '2024-06-30 15:30:00'
WHERE
    course_id = 4;

-- 软件工程（假设 course_id = 5）
UPDATE course
SET
    start_time = '2023-09-15 14:00:00',
    end_time = '2023-12-15 12:00:00'
WHERE
    course_id = 5;

-- 人工智能导论（假设 course_id = 6）
UPDATE course
SET
    start_time = '2024-04-01 09:00:00',
    end_time = '2024-07-15 17:30:00'
WHERE
    course_id = 6;