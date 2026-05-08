/*
 Navicat Premium Data Transfer

 Source Server         : mysql
 Source Server Type    : MySQL
 Source Server Version : 80030
 Source Host           : localhost:3306
 Source Schema         : wjc02

 Target Server Type    : MySQL
 Target Server Version : 80030
 File Encoding         : 65001

 Date: 03/03/2026 13:29:56
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for exam_student
-- ----------------------------
DROP TABLE IF EXISTS `exam_student`;
CREATE TABLE `exam_student`  (
  `id` int(0) NOT NULL AUTO_INCREMENT,
  `exam_id` int(0) NOT NULL COMMENT '考试ID',
  `student_id` int(0) NOT NULL COMMENT '学生ID',
  `assigned_by` int(0) NOT NULL COMMENT '分配人ID（老师）',
  `assigned_time` datetime(0) DEFAULT CURRENT_TIMESTAMP COMMENT '分配时间',
  `is_allowed` tinyint(1) DEFAULT 1 COMMENT '是否允许参加 1允许 0禁止',
  `create_time` datetime(0) DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `unique_exam_student`(`exam_id`, `student_id`) USING BTREE,
  INDEX `exam_id`(`exam_id`) USING BTREE,
  INDEX `student_id`(`student_id`) USING BTREE,
  INDEX `assigned_by`(`assigned_by`) USING BTREE,
  CONSTRAINT `exam_student_ibfk_1` FOREIGN KEY (`exam_id`) REFERENCES `exam` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `exam_student_ibfk_2` FOREIGN KEY (`student_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `exam_student_ibfk_3` FOREIGN KEY (`assigned_by`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 48 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '考试学生关联表' ROW_FORMAT = Dynamic;

SET FOREIGN_KEY_CHECKS = 1;
