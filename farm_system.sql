/*
 Navicat Premium Data Transfer

 Source Server         : localhost_3306
 Source Server Type    : MySQL
 Source Server Version : 80042
 Source Host           : localhost:3306
 Source Schema         : farm_system

 Target Server Type    : MySQL
 Target Server Version : 80042
 File Encoding         : 65001

 Date: 12/12/2025 08:54:14
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for address
-- ----------------------------
DROP TABLE IF EXISTS `address`;
CREATE TABLE `address`  (
  `id` int(0) NOT NULL AUTO_INCREMENT,
  `user_id` int(0) NOT NULL,
  `consignee` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '收货人',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '手机号',
  `province` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '省',
  `city` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '市',
  `district` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '区',
  `detail` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '详细地址',
  `is_default` tinyint(1) NULL DEFAULT 0 COMMENT '是否默认地址',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of address
-- ----------------------------
INSERT INTO `address` VALUES (6, 7, '王芳', '14562365411', '四川省', '成都市', '金堂县', '白果街道', 1, '2025-11-22 21:30:47', '2025-12-08 13:58:28');
INSERT INTO `address` VALUES (7, 9, '1', '14565456454', '1', '1', '1', '1', 1, '2025-11-25 11:55:41', '2025-11-25 11:55:41');
INSERT INTO `address` VALUES (8, 7, 'wf2', '14563214512', 'sc', 'cg', 'jt', '1', 0, '2025-11-30 21:54:48', '2025-12-08 12:54:22');
INSERT INTO `address` VALUES (9, 1, '李四', '14562132141', '1', '1', '1', '1', 1, '2025-12-04 21:59:59', '2025-12-04 21:59:59');
INSERT INTO `address` VALUES (10, 7, '1', '14565456545', '1', '1', '1', '1', 0, '2025-12-08 11:07:21', '2025-12-08 11:07:25');
INSERT INTO `address` VALUES (11, 14, 'zxx', '13565656565', 'sc', 'sc', 'sc', 'sc', 1, '2025-12-09 13:33:35', '2025-12-09 13:33:35');

-- ----------------------------
-- Table structure for admin
-- ----------------------------
DROP TABLE IF EXISTS `admin`;
CREATE TABLE `admin`  (
  `id` int(0) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `username` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '账号',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '密码',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '名称',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '头像',
  `role` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '角色',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '管理员信息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of admin
-- ----------------------------
INSERT INTO `admin` VALUES (1, 'admin', '123', '管理员', 'http://192.168.88.1:9090/files/download/1764473127898-头像.jpg', 'ADMIN');

-- ----------------------------
-- Table structure for category
-- ----------------------------
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category`  (
  `id` int(0) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '名称',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '农产品分类' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of category
-- ----------------------------
INSERT INTO `category` VALUES (1, '蔬菜');
INSERT INTO `category` VALUES (2, '水果');
INSERT INTO `category` VALUES (3, '农副产品');
INSERT INTO `category` VALUES (4, '菌菇');
INSERT INTO `category` VALUES (5, '水产');
INSERT INTO `category` VALUES (6, '肉类');

-- ----------------------------
-- Table structure for goods
-- ----------------------------
DROP TABLE IF EXISTS `goods`;
CREATE TABLE `goods`  (
  `id` int(0) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '名称',
  `img` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '图片',
  `descr` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '简介',
  `specials` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '特色',
  `price` decimal(10, 2) NULL DEFAULT NULL COMMENT '单价',
  `unit` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '单位',
  `store` int(0) NULL DEFAULT NULL COMMENT '库存量',
  `category_id` int(0) NULL DEFAULT NULL COMMENT '分类',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 164 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '农产品信息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of goods
-- ----------------------------
INSERT INTO `goods` VALUES (5, '番茄', 'http://192.168.88.1:9090/files/preview/1763605717770-番茄.jpg', '自然成熟，酸甜多汁', '果肉饱满，富含维生素', 4.50, '斤', 24, 1);
INSERT INTO `goods` VALUES (6, '黄瓜', 'http://192.168.88.1:9090/files/preview/1763605711123-黄瓜.jpg', '新鲜翠绿，口感清脆', '刺瘤明显，凉拌佳品', 3.00, '斤', 258, 1);
INSERT INTO `goods` VALUES (7, '胡萝卜', 'http://192.168.88.1:9090/files/preview/1763605703987-胡萝卜.jpg', '颜色鲜亮，肉质细密', '甜脆可口，营养丰富', 2.80, '斤', 38, 1);
INSERT INTO `goods` VALUES (8, '土豆', 'http://192.168.88.1:9090/files/preview/1763605697973-土豆.jpg', '黄心土豆，粉糯适中', '炖煮易烂，家常必备', 2.20, '斤', 89, 1);
INSERT INTO `goods` VALUES (9, '青椒', 'http://192.168.88.1:9090/files/preview/1763605687971-青辣椒.jpg', '果肉厚实，微辣爽口', '颜色鲜绿，虎皮青椒原料', 5.00, '斤', 35, 1);
INSERT INTO `goods` VALUES (10, '茄子', 'http://192.168.88.1:9090/files/preview/1763605677427-茄子.jpg', '紫黑油亮，肉质鲜嫩', '蒸炒皆宜，吸味性强', 4.00, '斤', 43, 1);
INSERT INTO `goods` VALUES (11, '菠菜', 'http://192.168.88.1:9090/files/preview/1763605671789-菠菜.jpg', '叶嫩根红，新鲜采摘', '富含铁质，做汤清炒', 6.00, '斤', 25, 1);
INSERT INTO `goods` VALUES (12, '小白菜', 'http://192.168.88.1:9090/files/preview/1763605666307-小白菜.jpg', '当季小白菜，清脆可口', '生长周期短，无公害', 3.50, '斤', 30, 1);
INSERT INTO `goods` VALUES (13, '西兰花', 'http://192.168.88.1:9090/files/preview/1763605656974-西兰花.jpg', '花球紧实，颜色翠绿', '营养之王，健身首选', 7.50, '斤', 20, 1);
INSERT INTO `goods` VALUES (14, '卷心菜', 'http://192.168.88.1:9090/files/preview/1763605649217-卷心菜.jpg', '叶片脆嫩，包心结实', '耐储存，手撕包菜原料', 2.00, '斤', 78, 1);
INSERT INTO `goods` VALUES (15, '芹菜', 'http://192.168.88.1:9090/files/preview/1763605641553-西芹.jpg', '茎干粗壮，香气浓郁', '降压清热，纤维丰富', 4.80, '斤', 30, 1);
INSERT INTO `goods` VALUES (16, '韭菜', 'http://192.168.88.1:9090/files/preview/1763605632220-韭菜.jpg', '叶片宽厚，香味独特', '壮阳补肾，饺子馅必备', 5.50, '斤', 28, 1);
INSERT INTO `goods` VALUES (17, '南瓜', 'http://192.168.88.1:9090/files/preview/1763605624969-南瓜.jpg', '老南瓜，甜糯起沙', '蒸煮烤皆宜，营养健康', 1.80, '斤', 54, 1);
INSERT INTO `goods` VALUES (18, '苦瓜', 'http://192.168.88.1:9090/files/preview/1763605616957-苦瓜.jpg', '瘤状突出，苦味适中', '清热降火，夏季时令', 6.50, '斤', 22, 1);
INSERT INTO `goods` VALUES (19, '丝瓜', 'http://192.168.88.1:9090/files/preview/1763605609765-丝瓜.jpg', '嫩绿顺直，汁水丰富', '口感软滑，做汤鲜美', 5.20, '斤', 33, 1);
INSERT INTO `goods` VALUES (20, '山药', 'http://192.168.88.1:9090/files/preview/1763605600760-山药.jpg', '铁棍山药，粉质细腻', '健脾养胃，药食同源', 9.80, '斤', 21, 1);
INSERT INTO `goods` VALUES (21, '莲藕', 'http://192.168.88.1:9090/files/preview/1763605589728-莲藕.jpg', '九孔粉藕，藕断丝连', '炖汤粉糯，清炒脆甜', 8.00, '斤', 26, 1);
INSERT INTO `goods` VALUES (22, '白萝卜', 'http://192.168.88.1:9090/files/preview/1763605579600-白萝卜.jpg', '水分充足，清脆爽口', '冬吃萝卜夏吃姜，腌炖皆可', 1.50, '斤', 72, 1);
INSERT INTO `goods` VALUES (23, '茼蒿', 'http://192.168.88.1:9090/files/preview/1763603938997-茼蒿.jpg', '鲜嫩茎叶，特有香气', '火锅伴侣，营养丰富', 7.00, '斤', 13, 1);
INSERT INTO `goods` VALUES (24, '油麦菜', 'http://192.168.88.1:9090/files/preview/1763603929992-油麦菜.jpg', '叶片鲜嫩，形似凤尾', '口感脆嫩，蒜蓉清炒', 4.20, '斤', 43, 1);
INSERT INTO `goods` VALUES (25, '香菇', 'http://192.168.88.1:9090/files/preview/1763605521705-香菇.jpg', '干香菇，菌肉厚实', '香味浓郁，炖汤提鲜', 38.00, '袋', 40, 4);
INSERT INTO `goods` VALUES (26, '金针菇', 'http://192.168.88.1:9090/files/preview/1763605516482-金针菇.jpg', '菌盖滑嫩，柄脆', '火锅明星，凉拌佳品', 6.50, '包', 60, 4);
INSERT INTO `goods` VALUES (27, '平菇', 'http://192.168.88.1:9090/files/preview/1763605508346-平菇.jpg', '片大肉厚，口感柔韧', '价格亲民，素炒鲜美', 5.50, '斤', 45, 4);
INSERT INTO `goods` VALUES (28, '杏鲍菇', 'http://192.168.88.1:9090/files/preview/1763605499436-杏鲍菇.jpg', '菌柄粗壮，肉质肥厚', '口感似鲍鱼，干煸尤佳', 8.80, '斤', 35, 4);
INSERT INTO `goods` VALUES (29, '白玉菇', 'http://192.168.88.1:9090/files/preview/1763605490464-白玉菇.jpg', '通体洁白，晶莹剔透', '口感清脆，味道鲜美', 9.90, '盒', 30, 4);
INSERT INTO `goods` VALUES (30, '蟹味菇', 'http://192.168.88.1:9090/files/preview/1763605480126-蟹味菇.jpg', '菌盖小，菌柄细长', '有独特蟹香味', 10.50, '盒', 28, 4);
INSERT INTO `goods` VALUES (31, '秀珍菇', 'http://192.168.88.1:9090/files/preview/1763605473454-秀珍菇.jpg', '外形小巧，味道鲜美', '营养丰富，口感细腻', 12.00, '斤', 25, 4);
INSERT INTO `goods` VALUES (32, '茶树菇', 'http://192.168.88.1:9090/files/preview/1763605462582-茶树菇.jpg', '菌盖细嫩，柄脆', '香气浓郁，干锅首选', 32.00, '袋', 20, 4);
INSERT INTO `goods` VALUES (33, '猴头菇', 'http://192.168.88.1:9090/files/preview/1763605456158-猴头菇.jpg', '外形似猴头，肉质鲜嫩', '养胃佳品，炖汤滋补', 45.00, '盒', 15, 4);
INSERT INTO `goods` VALUES (34, '鸡腿菇', 'http://192.168.88.1:9090/files/preview/1763605449133-鸡腿菇.jpg', '形似鸡腿，肉质细腻', '味道鲜美，炒食爽口', 9.50, '斤', 32, 4);
INSERT INTO `goods` VALUES (35, '双孢蘑菇', 'http://192.168.88.1:9090/files/preview/1763605428440-双孢菇.jpg', '经典白蘑菇，肉质肥厚', '西餐常用，煎炒皆宜', 11.00, '斤', 40, 4);
INSERT INTO `goods` VALUES (36, '花菇', 'http://192.168.88.1:9090/files/preview/1763605416623-花菇.jpg', '香菇上品，菌盖有花纹', '肉质厚，香味更浓', 52.00, '袋', 18, 4);
INSERT INTO `goods` VALUES (37, '黑木耳', 'http://192.168.88.1:9090/files/preview/1763605408949-黑木耳.jpg', '耳片乌黑，肉厚质软', '清肺除尘，凉拌脆爽', 35.00, '袋', 50, 4);
INSERT INTO `goods` VALUES (38, '银耳', 'http://192.168.88.1:9090/files/preview/1763605400473-白木耳.jpg', '色泽淡黄，朵形圆整', '美容养颜，出胶率高', 28.00, '袋', 30, 4);
INSERT INTO `goods` VALUES (39, '竹荪', 'http://192.168.88.1:9090/files/preview/1763605390206-竹荪.jpg', '菌中皇后，网状菌裙', '炖汤极品，味道鲜美', 120.00, '盒', 10, 4);
INSERT INTO `goods` VALUES (40, '牛肝菌', 'http://192.168.88.1:9090/files/preview/1763605381834-牛肝菌.jpg', '肉质肥厚，菌柄粗壮', '味道鲜美，营养丰富', 85.00, '袋', 10, 4);
INSERT INTO `goods` VALUES (41, '松茸', 'http://192.168.88.1:9090/files/preview/1763605545311-赤松茸.jpg', '珍稀野生菌，香气独特', '口感如鲍鱼，滋补强壮', 300.00, '盒', 5, 4);
INSERT INTO `goods` VALUES (42, '鸡枞菌', 'http://192.168.88.1:9090/files/preview/1763605336723-鸡枞菌.jpg', '肉质细嫩，味道鲜甜', '可与鸡肉媲美', 110.00, '袋', 8, 4);
INSERT INTO `goods` VALUES (43, '姬松茸', 'http://192.168.88.1:9090/files/preview/1763605325908-姬松茸.jpg', '杏仁香味，菌盖嫩', '抗癌增强免疫力', 65.00, '袋', 22, 4);
INSERT INTO `goods` VALUES (44, '滑子蘑', 'http://192.168.88.1:9090/files/preview/1763605316579-滑子蘑.jpg', '菌盖小，表面有黏液', '口感滑嫩，味道鲜美', 15.00, '袋', 28, 4);
INSERT INTO `goods` VALUES (65, '土鸡蛋', 'http://192.168.88.1:9090/files/preview/1763606436691-土鸡蛋.jpg', '散养土鸡，自然产蛋', '蛋黄饱满，营养丰富', 1.50, '个', 196, 3);
INSERT INTO `goods` VALUES (66, '新鲜牛奶', 'http://192.168.88.1:9090/files/preview/1763606423146-新鲜牛奶.jpg', '当日配送，巴氏杀菌', '口感醇厚，奶香浓郁', 8.00, '瓶', 60, 3);
INSERT INTO `goods` VALUES (67, '农家蜂蜜', 'http://192.168.88.1:9090/files/preview/1763606428723-农家蜂蜜.jpg', '百花蜜，自然结晶', '味道清甜，润肠通便', 50.00, '瓶', 35, 3);
INSERT INTO `goods` VALUES (68, '红薯粉条', 'http://192.168.88.1:9090/files/preview/1763606416325-红薯粉条.jpg', '纯红薯制作，久煮不烂', '口感筋道，火锅炖菜', 12.00, '斤', 40, 3);
INSERT INTO `goods` VALUES (69, '菜籽油', 'http://192.168.88.1:9090/files/preview/1763606411426-菜籽油.jpg', '物理压榨，香味浓郁', '炒菜增香，油烟少', 15.00, '升', 30, 3);
INSERT INTO `goods` VALUES (70, '农家腊肉', 'http://192.168.88.1:9090/files/preview/1763606404605-农家腊肉.jpg', '柏树枝熏制，风味独特', '肥而不腻，腊味十足', 42.00, '斤', 25, 3);
INSERT INTO `goods` VALUES (71, '手工豆腐', 'http://192.168.88.1:9090/files/preview/1763606392402-手工豆腐.jpg', '卤水点制，豆香浓郁', '口感嫩滑，当日现做', 4.50, '斤', 20, 3);
INSERT INTO `goods` VALUES (72, '干辣椒', 'http://192.168.88.1:9090/files/preview/1763606385752-干辣椒.jpg', '晒制干辣椒，辣味醇正', '增香提辣，烹饪必备', 18.00, '袋', 50, 3);
INSERT INTO `goods` VALUES (73, '黑芝麻', 'http://192.168.88.1:9090/files/preview/1763606380132-黑芝麻.jpg', '颗粒饱满，炒制熟香', '乌发养颜，营养丰富', 25.00, '斤', 28, 3);
INSERT INTO `goods` VALUES (74, '红枣', 'http://192.168.88.1:9090/files/preview/1763606356117-红枣.jpg', '新疆大枣，肉厚核小', '甘甜可口，补血益气', 22.00, '袋', 45, 3);
INSERT INTO `goods` VALUES (75, '核桃', 'http://192.168.88.1:9090/files/preview/1763606343237-核桃.jpg', '纸皮核桃，易剥取仁', '健脑益智，果仁饱满', 20.00, '斤', 38, 3);
INSERT INTO `goods` VALUES (76, '花生', 'http://192.168.88.1:9090/files/preview/1763606333312-花生.jpg', '带壳鲜花生，泥沙少', '水煮油炸，下酒好菜', 6.50, '斤', 60, 3);
INSERT INTO `goods` VALUES (77, '黄豆', 'http://192.168.88.1:9090/files/preview/1763606322549-黄豆.jpg', '非转基因，颗粒均匀', '打豆浆，生豆芽', 5.80, '斤', 69, 3);
INSERT INTO `goods` VALUES (78, '糯米', 'http://192.168.88.1:9090/files/preview/1763606316633-糯米.jpg', '长粒糯米，米香浓郁', '黏软香糯，包粽子做甜点', 6.20, '斤', 55, 3);
INSERT INTO `goods` VALUES (79, '小米', 'http://192.168.88.1:9090/files/preview/1763606310000-小米.jpg', '沁州黄小米，色泽金黄', '熬粥米油厚，养胃', 8.50, '斤', 40, 3);
INSERT INTO `goods` VALUES (80, '玉米糁', 'http://192.168.88.1:9090/files/preview/1763606305516-玉米糁.jpg', '粗粮细作，颗粒均匀', '煮粥香甜，营养健康', 4.00, '斤', 65, 3);
INSERT INTO `goods` VALUES (81, '干香菇', 'http://192.168.88.1:9090/files/preview/1763606300096-干香菇.jpg', '精选厚菇，香味浓郁', '炖汤炒菜，提鲜佳品', 40.00, '袋', 30, 3);
INSERT INTO `goods` VALUES (82, '笋干', 'http://192.168.88.1:9090/files/preview/1763606293628-笋干.jpg', '野生小笋，晒制而成', '泡发后炒肉，口感脆嫩', 35.00, '袋', 22, 3);
INSERT INTO `goods` VALUES (83, '梅干菜', 'http://192.168.88.1:9090/files/preview/1763606286329-梅干菜.jpg', '芥菜腌制，晒干', '蒸扣肉，味道咸香', 18.00, '袋', 35, 3);
INSERT INTO `goods` VALUES (84, '花椒', 'http://192.168.88.1:9090/files/preview/1763606273734-花椒.jpg', '大红袍花椒，麻味纯正', '去腥增香，川菜灵魂', 45.00, '袋', 23, 3);
INSERT INTO `goods` VALUES (85, '苹果', 'http://192.168.88.1:9090/files/preview/1763606260527-苹果.jpg', '红富士，果形端正', '脆甜多汁，果香浓郁', 6.50, '斤', 79, 2);
INSERT INTO `goods` VALUES (86, '香蕉', 'http://192.168.88.1:9090/files/preview/1763606254432-香蕉.jpg', '自然成熟，无催熟', '软糯香甜，营养丰富', 3.80, '斤', 65, 2);
INSERT INTO `goods` VALUES (87, '橙子', 'http://192.168.88.1:9090/files/preview/1763606246597-橙子.jpg', '果肉饱满，汁水丰富', '酸甜适中，维C之王', 5.90, '斤', 55, 2);
INSERT INTO `goods` VALUES (88, '梨', 'http://192.168.88.1:9090/files/preview/1763606240425-梨.jpg', '雪梨，果肉洁白', '润肺止咳，汁多核小', 4.50, '斤', 60, 2);
INSERT INTO `goods` VALUES (89, '葡萄', 'http://192.168.88.1:9090/files/preview/1763606234401-葡萄.jpg', '巨峰葡萄，果粒饱满', '果粉均匀，酸甜可口', 8.80, '斤', 35, 2);
INSERT INTO `goods` VALUES (90, '草莓', 'http://192.168.88.1:9090/files/preview/1763606225284-草莓.jpg', '奶油草莓，色泽鲜红', '香气浓郁，甜而不酸', 25.00, '盒', 40, 2);
INSERT INTO `goods` VALUES (91, '桃子', 'http://192.168.88.1:9090/files/preview/1763606218726-桃.jpg', '水蜜桃，绒毛短少', '皮薄多汁，肉质柔软', 7.50, '斤', 42, 2);
INSERT INTO `goods` VALUES (92, '西瓜', 'http://192.168.88.1:9090/files/preview/1763606210527-西瓜.jpg', '宁夏硒砂瓜，皮薄瓤红', '沙甜多汁，解暑佳品', 2.50, '斤', 50, 2);
INSERT INTO `goods` VALUES (93, '哈密瓜', 'http://192.168.88.1:9090/files/preview/1763606200033-哈密瓜.jpg', '新疆哈密瓜，网纹清晰', '香甜脆爽，风味独特', 6.00, '斤', 30, 2);
INSERT INTO `goods` VALUES (94, '荔枝', 'http://192.168.88.1:9090/files/preview/1763606168802-荔枝.jpg', '妃子笑，核小肉厚', '果肉晶莹，清甜多汁', 12.80, '斤', 28, 2);
INSERT INTO `goods` VALUES (95, '芒果', 'http://192.168.88.1:9090/files/preview/1763606160660-芒果.jpg', '台农芒果，香气浓郁', '果肉细腻，纤维少', 9.90, '斤', 38, 2);
INSERT INTO `goods` VALUES (96, '菠萝', 'http://192.168.88.1:9090/files/preview/1763606152845-菠萝.jpg', '徐闻菠萝，果眼浅', '果肉金黄，香甜不涩', 4.20, '个', 45, 2);
INSERT INTO `goods` VALUES (97, '猕猴桃', 'http://192.168.88.1:9090/files/preview/1763606146387-猕猴桃.jpg', '翠香猕猴桃，果肉翠绿', '酸甜可口，维C丰富', 8.50, '斤', 33, 2);
INSERT INTO `goods` VALUES (98, '火龙果', 'http://192.168.88.1:9090/files/preview/1763606139845-火龙果.jpg', '红心火龙果，果肉鲜艳', '清甜不腻，通便润肠', 7.80, '个', 40, 2);
INSERT INTO `goods` VALUES (99, '榴莲', 'http://192.168.88.1:9090/files/preview/1763606132615-榴莲.jpg', '金枕头，果肉饱满', '绵密细腻，香味浓郁', 35.00, '斤', 15, 2);
INSERT INTO `goods` VALUES (100, '蓝莓', 'http://192.168.88.1:9090/files/preview/1763606122294-蓝莓.jpg', '新鲜蓝莓，果粉完整', '护眼明目，口感酸甜', 20.00, '盒', 25, 2);
INSERT INTO `goods` VALUES (101, '樱桃', 'http://192.168.88.1:9090/files/preview/1763606116212-樱桃.jpg', '美早大樱桃，颜色深红', '肉厚核小，口感脆甜', 45.00, '斤', 20, 2);
INSERT INTO `goods` VALUES (102, '柠檬', 'http://192.168.88.1:9090/files/preview/1763606107161-柠檬.jpg', '安岳柠檬，香气清新', '酸味纯正，泡水美白', 6.50, '斤', 50, 2);
INSERT INTO `goods` VALUES (103, '石榴', 'http://192.168.88.1:9090/files/preview/1763606089838-石榴.jpg', '突尼斯软籽石榴', '籽软可食，汁水丰沛', 10.80, '个', 32, 2);
INSERT INTO `goods` VALUES (104, '柚子', 'http://192.168.88.1:9090/files/preview/1763606081924-柚子.jpg', '琯溪蜜柚，皮薄肉厚', '清甜微酸，耐储存', 3.80, '个', 48, 2);
INSERT INTO `goods` VALUES (145, '鲜活鲫鱼', 'http://192.168.88.1:9090/files/preview/1763606778746-鲜活鲫鱼.jpg', '鲜活配送，肉质细嫩', '炖汤鲜美，营养丰富', 12.00, '斤', 28, 5);
INSERT INTO `goods` VALUES (146, '基围虾', 'http://192.168.88.1:9090/files/preview/1763606768915-基围虾.jpg', '活虾蹦跳，晶莹剔透', '白灼酥脆，味道鲜甜', 35.00, '斤', 22, 5);
INSERT INTO `goods` VALUES (147, '大闸蟹', 'http://192.168.88.1:9090/files/preview/1763606762303-大闸蟹.jpg', '金爪黄毛，膏肥黄满', '清蒸极品，秋季时令', 60.00, '对', 40, 5);
INSERT INTO `goods` VALUES (148, '草鱼', 'http://192.168.88.1:9090/files/preview/1763606755949-草鱼.jpg', '鱼身滑溜，活力十足', '刺少肉厚，水煮鱼佳品', 9.50, '斤', 35, 5);
INSERT INTO `goods` VALUES (149, '黄花鱼', 'http://192.168.88.1:9090/files/preview/1763606741352-黄花鱼.jpg', '冰鲜保鲜，眼球饱满', '蒜瓣肉，清蒸香煎', 25.00, '斤', 20, 5);
INSERT INTO `goods` VALUES (150, '罗氏沼虾', 'http://192.168.88.1:9090/files/preview/1763606731353-罗氏沼虾.jpg', '虾头富含虾黄，体型大', '肉质饱满，椒盐风味佳', 42.00, '斤', 18, 5);
INSERT INTO `goods` VALUES (151, '鳙鱼头', 'http://192.168.88.1:9090/files/preview/1763606725139-鳙鱼头.jpg', '鱼头硕大，新鲜处理', '剁椒鱼头首选，富含胶质', 15.00, '个', 15, 5);
INSERT INTO `goods` VALUES (152, '生蚝', 'http://192.168.88.1:9090/files/preview/1763606717627-生蚝.jpg', '乳山生蚝，壳薄肉肥', '蒜蓉烤制，汁水丰盈', 8.00, '个', 50, 5);
INSERT INTO `goods` VALUES (153, '鱿鱼', 'http://192.168.88.1:9090/files/preview/1763606711984-鱿鱼.jpg', '冰鲜处理，肉质紧实', '爆炒烧烤，口感Q弹', 20.00, '斤', 28, 5);
INSERT INTO `goods` VALUES (154, '牛蛙', 'http://192.168.88.1:9090/files/preview/1763606703218-牛蛙.jpg', '鲜活处理，肉质雪白', '口感嫩滑，干锅泡椒', 18.00, '斤', 21, 5);
INSERT INTO `goods` VALUES (155, '黑猪五花肉', 'http://192.168.88.1:9090/files/preview/1763606690807-黑猪五花肉.jpg', '土猪养殖，肥瘦相间', '层次分明，红烧肉原料', 28.00, '斤', 40, 6);
INSERT INTO `goods` VALUES (156, '农家土鸡', 'http://192.168.88.1:9090/files/preview/1763606819422-农家土鸡.jpg', '山林散养，肉质紧实', '炖汤鲜香，营养滋补', 35.00, '只', 25, 6);
INSERT INTO `goods` VALUES (157, '牛腩', 'http://192.168.88.1:9090/files/preview/1763606650120-牛腩.jpg', '牛腹部软肉，筋膜丰富', '久炖不柴，番茄牛腩佳品', 45.00, '斤', 20, 6);
INSERT INTO `goods` VALUES (158, '羊排', 'http://192.168.88.1:9090/files/preview/1763606643676-羊排.jpg', '内蒙古羔羊，肋骨整齐', '膻味轻，烤制炖煮', 52.00, '斤', 18, 6);
INSERT INTO `goods` VALUES (159, '猪里脊', 'http://192.168.88.1:9090/files/preview/1763606635985-猪里脊.jpg', '猪脊椎内侧嫩肉', '肉质细嫩，糖醋里脊原料', 25.00, '斤', 35, 6);
INSERT INTO `goods` VALUES (160, '牛里脊', 'http://192.168.88.1:9090/files/preview/1763606629059-牛里脊.jpg', '牛背部柔嫩瘦肉', '菲力牛排部位，煎烤极佳', 60.00, '斤', 15, 6);
INSERT INTO `goods` VALUES (161, '鸡中翅', 'http://192.168.88.1:9090/files/preview/1763606597927-鸡中翅.jpg', '鸡翅中段，肉质饱满', '可乐鸡翅，烧烤经典', 22.00, '斤', 42, 6);
INSERT INTO `goods` VALUES (162, '猪肝', 'http://192.168.88.1:9090/files/preview/1763606591822-猪肝.jpg', '新鲜处理，色泽红润', '补血明目，爆炒嫩滑', 10.00, '斤', 30, 6);
INSERT INTO `goods` VALUES (163, '鸭血', 'http://192.168.88.1:9090/files/preview/1763606578253-鸭血.jpg', '盒装保鲜，嫩滑如豆腐', '火锅伴侣，麻辣鲜香', 5.00, '盒', 57, 6);
INSERT INTO `goods` VALUES (164, '手打牛肉丸', 'http://192.168.88.1:9090/files/preview/1763606570785-手打牛肉丸.jpg', '纯牛肉制作，Q弹多汁', '潮汕风味，火锅汤品', 38.00, '斤', 25, 6);

-- ----------------------------
-- Table structure for goods_stock
-- ----------------------------
DROP TABLE IF EXISTS `goods_stock`;
CREATE TABLE `goods_stock`  (
  `id` int(0) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `goods_id` int(0) NULL DEFAULT NULL COMMENT '商品id',
  `num` int(0) NULL DEFAULT NULL COMMENT '进货数量',
  `channel` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '进货渠道',
  `date` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '进货日期',
  `comment` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 18 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '农产品进货' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of goods_stock
-- ----------------------------
INSERT INTO `goods_stock` VALUES (18, 6, 200, '农产品批发市场', '2025-11-20', '全款');

-- ----------------------------
-- Table structure for notice
-- ----------------------------
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice`  (
  `id` int(0) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '标题',
  `content` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '内容',
  `time` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统公告' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of notice
-- ----------------------------
INSERT INTO `notice` VALUES (1, '好物上新！新鲜黄桃低至5元起！', '好物上新！新鲜黄桃低至5元起！甄选黄桃，口味绝佳，夏日必备！', '2025-11-17 15:00:00');
INSERT INTO `notice` VALUES (2, '夏天最适合吃什么？当然是西瓜更配！', '新鲜无籽麒麟西瓜新鲜上市！农家自种，现摘现发，无添加更健康！', '2025-11-17 15:00:00');
INSERT INTO `notice` VALUES (7, '限时秒杀｜新疆红枣买一送一', '精选特级和田大枣，肉厚核小，甘甜滋补。今日16:00-18:00限时抢购，机会不容错过！', '2025-11-20 16:45:00');
INSERT INTO `notice` VALUES (8, '新品预售｜高山散养土鸡', '山林间自由觅食，肉质紧实鲜美。现接受预订，本周六统一宰杀发货，保证新鲜！', '2025-11-21 10:00:00');
INSERT INTO `notice` VALUES (9, '\"薯\"于你的美味｜蜜薯到货', '红皮黄心，软糯流蜜，蒸煮烤皆宜。这个冬天，让甜蜜温暖你的胃。', '2025-11-21 14:10:00');
INSERT INTO `notice` VALUES (10, '会员专享｜全场果蔬9.5折优惠', '为感谢会员长久以来的支持，本周末凭会员身份下单，即可享受全场果蔬类产品额外折扣！', '2025-11-22 09:30:00');
INSERT INTO `notice` VALUES (11, '冬日火锅季｜菌菇合集上线', '金针菇、香菇、平菇等新鲜菌菇组合装现已上架，为您的火锅盛宴增添一份山野鲜香。', '2025-11-22 13:00:00');
INSERT INTO `notice` VALUES (12, '紧急助农｜本地芹菜寻销路', '因天气转暖，本地农户种植的西芹大量集中成熟，现爱心促销，价格低廉，恳请支持！', '2025-11-23 08:00:00');

-- ----------------------------
-- Table structure for orders
-- ----------------------------
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders`  (
  `id` int(0) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `order_no` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `goods_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '商品ID',
  `num` int(0) NULL DEFAULT NULL COMMENT '购买数量',
  `user_id` int(0) NULL DEFAULT NULL COMMENT '下单人',
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '订单状态',
  `time` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '创建时间',
  `address_id` int(0) NULL DEFAULT NULL COMMENT '收货地址ID',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 82 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '订单信息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of orders
-- ----------------------------
INSERT INTO `orders` VALUES (5, 'aa5581b0e1204a7f93dda56b260d3e70', '24', 2, 1, '已完成', '2025-11-19 13:26:02', NULL);
INSERT INTO `orders` VALUES (6, '9d6fcee43a634c77822f97037f6ee4e6', '24', 1, 1, '已取消', '2025-11-19 13:37:47', NULL);
INSERT INTO `orders` VALUES (9, 'd7cf9afcbb39406ea9327a38d93b5239', '24', 2, 7, '待支付', '2025-11-20 10:48:32', NULL);
INSERT INTO `orders` VALUES (10, '9f1d109f679c4aeab46329bf2dd1f3a5', '84', 2, 7, '待支付', '2025-11-20 10:48:42', NULL);
INSERT INTO `orders` VALUES (11, 'c9f541cdcd0944609ab6b919c4338f8a', '164', 1, 7, '已取消', '2025-11-20 10:56:10', NULL);
INSERT INTO `orders` VALUES (12, '583d4a9afa4841f8a58c99b796eaffab', '163', 2, 7, '待收货', '2025-11-20 10:59:59', NULL);
INSERT INTO `orders` VALUES (13, '1fd9625be29b4d7bb4347cf0c143c86d', '164', 2, 7, '已取消', '2025-11-20 11:03:24', NULL);
INSERT INTO `orders` VALUES (14, '90dfbd79e65a4b97854eb63c30a7319a', '163', 1, 7, '待支付', '2025-11-20 11:03:47', NULL);
INSERT INTO `orders` VALUES (15, 'fa813152d6fe449db855c119ea4cec14', '163', 1, 7, '已取消', '2025-11-20 11:06:29', NULL);
INSERT INTO `orders` VALUES (16, 'b6e116bc0d1c4bd5a66eb319f345563c', '163', 2, 7, '已取消', '2025-11-20 11:06:41', NULL);
INSERT INTO `orders` VALUES (17, 'ba54973fbce24540ad055d1b1e5c2517', '164', 1, 7, '已取消', '2025-11-20 13:30:05', NULL);
INSERT INTO `orders` VALUES (18, '65a80fcd66d24d89b541213c621ba7b8', '22', 2, 7, '已完成', '2025-11-20 14:18:46', NULL);
INSERT INTO `orders` VALUES (19, '5613534da7d54fac8818a4cf548a7ae1', '5', 1, 8, '待发货', '2025-11-21 10:25:13', NULL);
INSERT INTO `orders` VALUES (20, '04fe81c570fa4893a29c5540312e7fa1', '5', 4, 8, '待支付', '2025-11-22 10:48:25', NULL);
INSERT INTO `orders` VALUES (21, '1553dc9e3fd649a5a599c437b1917c70', '5', 2, 8, '待支付', '2025-11-22 10:48:39', NULL);
INSERT INTO `orders` VALUES (22, '97b98fff2e0f43f2833769c37001925c', '6', 2, 8, '待支付', '2025-11-22 10:56:21', NULL);
INSERT INTO `orders` VALUES (23, '0e22c9e63d364d5a8d682e243ff226a1', '5', 2, 8, '待支付', '2025-11-22 11:00:06', NULL);
INSERT INTO `orders` VALUES (24, '9ec260c48b1a421c96a32ebcf10f83f9', '8', 1, 8, '待发货', '2025-11-22 11:10:12', NULL);
INSERT INTO `orders` VALUES (25, 'f87d66b0583d4fb39da43526f7cdf6dd', '5', 1, 8, '待支付', '2025-11-22 21:09:03', 4);
INSERT INTO `orders` VALUES (26, '643fd28474d8477db440a9d5c6e551a6', '77', 1, 8, '待支付', '2025-11-22 21:28:51', 4);
INSERT INTO `orders` VALUES (27, 'd0e245032d034376a0511de978675d29', '145', 2, 8, '待收货', '2025-11-22 21:29:06', 4);
INSERT INTO `orders` VALUES (28, '20a3c197155a46e7883c7bacfe01d534', '65', 2, 7, '已取消', '2025-11-22 21:30:58', 6);
INSERT INTO `orders` VALUES (29, '785a18cdf65d4b0c84b2da752bd2c9c9', '8', 1, 7, '已取消', '2025-11-22 21:52:46', 6);
INSERT INTO `orders` VALUES (30, '8224bba5fdd747c79a4109044f276a80', '8', 1, 7, '已取消', '2025-11-22 22:01:57', 6);
INSERT INTO `orders` VALUES (31, 'e657c78617be42c1a0cb347562a48fca', '8', 2, 8, '待支付', '2025-11-24 10:45:44', 4);
INSERT INTO `orders` VALUES (32, 'fd1348f82bba4c328277bba203084292', '5', 1, 8, '待支付', '2025-11-24 10:47:24', 4);
INSERT INTO `orders` VALUES (33, 'bf4c3f149b4a4757886f7cd0427e8f2b', '5', 1, 8, '待支付', '2025-11-24 10:47:30', 4);
INSERT INTO `orders` VALUES (34, '77fff5551eed49fa9a77535e620609a9', '5', 1, 8, '待支付', '2025-11-24 10:47:33', 4);
INSERT INTO `orders` VALUES (35, 'd709433712134dfba236ed38b0d8f53a', '5', 1, 8, '待支付', '2025-11-24 10:47:36', 4);
INSERT INTO `orders` VALUES (36, '3935c9f4accd455ab1df23931227e852', '5', 2, 8, '待支付', '2025-11-24 10:47:45', 4);
INSERT INTO `orders` VALUES (37, '8b4800592f094ed199aee24df648cc0e', '161', 1, 8, '待支付', '2025-11-24 11:28:19', 4);
INSERT INTO `orders` VALUES (38, 'da48b7752a2048a1865dcbfe063aeb4a', '161', 1, 8, '已取消', '2025-11-24 11:28:21', 4);
INSERT INTO `orders` VALUES (39, '53320a0c64e5413190d461f2729b98dc', '5', 1, 9, '待支付', '2025-11-25 11:55:45', 7);
INSERT INTO `orders` VALUES (40, '19dc1798666148a28bd587e304a6ae17', '5', 1, 9, '待支付', '2025-11-25 13:43:18', 7);
INSERT INTO `orders` VALUES (41, 'cc4a211b487e496b9ab0b6c8ec94d2d0', '9', 1, 9, '已取消', '2025-11-25 14:32:39', 7);
INSERT INTO `orders` VALUES (42, 'b89debe4e45c4fc9a289fbe96564b438', '5', 1, 7, '已取消', '2025-11-25 15:32:09', 6);
INSERT INTO `orders` VALUES (43, '7dc222f99e2448a78687dba05e96086e', '7', 1, 7, '已取消', '2025-11-25 15:32:14', 6);
INSERT INTO `orders` VALUES (44, '45277157eeca41308300edf79a4207b0', '146', 1, 7, '待支付', '2025-11-25 16:02:24', 6);
INSERT INTO `orders` VALUES (45, '25dbaef5fb144267a723efe321eec515', '8', 1, 7, '待支付', '2025-11-30 15:36:38', 6);
INSERT INTO `orders` VALUES (46, 'f1c2eb84d257416cbe2ddc5c3cbac3c9', '65', 1, 7, '已完成', '2025-11-30 15:36:42', 6);
INSERT INTO `orders` VALUES (47, '6c351d893619455980ba5b9a3f00dc0a', '5', 1, 7, '待支付', '2025-11-30 17:06:57', 6);
INSERT INTO `orders` VALUES (48, '6deff4c440d14770a93f9061af4e4a2b', '40', 1, 7, '待支付', '2025-11-30 19:39:04', 6);
INSERT INTO `orders` VALUES (49, '07d0c4b1f0174d4682e3393a19bf1b0b', '8', 2, 7, '待支付', '2025-12-01 10:09:14', 6);
INSERT INTO `orders` VALUES (50, '1f04203101ac47b0bf604ac8391284c7', '8', 1, 7, '待收货', '2025-12-01 10:09:29', 8);
INSERT INTO `orders` VALUES (51, '7fd46895360447d3b5e139817a07f487', '5', 1, 7, '待支付', '2025-12-01 10:13:22', 6);
INSERT INTO `orders` VALUES (52, 'd535d8aacb374137a35492bb400ed364', '7', 1, 7, '待发货', '2025-12-01 10:13:34', 6);
INSERT INTO `orders` VALUES (53, '6e3e9d87f37f4a96bddcd0867d3995e5', '65', 1, 7, '待支付', '2025-12-01 10:16:09', 6);
INSERT INTO `orders` VALUES (54, 'e7a45fcf1a1d44efa9a95261750e8c5e', '8', 1, 1, '待支付', '2025-12-04 22:00:30', 9);
INSERT INTO `orders` VALUES (55, 'f4fb5645751c4488a35c9cd6d830c4ac', '5', 1, 1, '待支付', '2025-12-05 09:53:18', 9);
INSERT INTO `orders` VALUES (56, '65b21bf9f1b241d9b4775bcdb636c14e', '7', 1, 1, '待支付', '2025-12-05 09:53:28', 9);
INSERT INTO `orders` VALUES (57, '8a564dc7594e460cba207aaca90b1f39', '8', 1, 7, '已取消', '2025-12-05 20:35:19', 6);
INSERT INTO `orders` VALUES (58, 'd972d5673a714fa19a1c5f27c82db48e', '146', 1, 7, '待支付', '2025-12-05 20:35:30', 6);
INSERT INTO `orders` VALUES (59, 'a300fcf6d8e44f00a721a41464e5bb94', '161', 1, 7, '待发货', '2025-12-05 20:36:16', 8);
INSERT INTO `orders` VALUES (60, 'a63e9a99c8124cc2837dccfb4cdb3480', '22', 1, 7, '待支付', '2025-12-05 20:51:29', 6);
INSERT INTO `orders` VALUES (61, 'c940ea2b62934eebbe7314ca3b203a72', '5', 1, 7, '已取消', '2025-12-05 20:52:24', 6);
INSERT INTO `orders` VALUES (62, '0c4875f14e934959b9d751beeac3c074', '8', 1, 7, '待支付', '2025-12-05 20:53:14', 6);
INSERT INTO `orders` VALUES (63, '3c41e5eb3ef148e29c05a65f33d6c709', '40', 1, 7, '待支付', '2025-12-05 20:53:21', 6);
INSERT INTO `orders` VALUES (64, 'b834d50ea24644e892bea925bfd4a347', '5', 1, 7, '待支付', '2025-12-05 20:53:47', 6);
INSERT INTO `orders` VALUES (65, 'bf72fc5c53e24ff0945e6ab8342caca0', '146', 1, 7, '待支付', '2025-12-05 21:08:44', 6);
INSERT INTO `orders` VALUES (66, '2b99794f6e0f499d8415cc23166f384e', '85', 1, 7, '待支付', '2025-12-05 22:06:25', 6);
INSERT INTO `orders` VALUES (67, 'a6b49d54faca440ab3c7513e91f750c1', '17', 1, 7, '待支付', '2025-12-05 22:21:28', 6);
INSERT INTO `orders` VALUES (68, '3a779b368dfa457d9cb102d41082dde4', '14', 1, 7, '待收货', '2025-12-08 09:59:27', 6);
INSERT INTO `orders` VALUES (69, '22884c7ade6f449a8016d512cc9991c2', '8', 1, 7, '待支付', '2025-12-08 09:59:50', 6);
INSERT INTO `orders` VALUES (70, '7e077308e5e348d492ce588f32485728', '65', 2, 7, '待支付', '2025-12-08 10:00:29', 6);
INSERT INTO `orders` VALUES (71, '2bdbec5dac934cc594c72ccd3d19bdd3', '14', 1, 7, '待支付', '2025-12-08 12:27:22', 6);
INSERT INTO `orders` VALUES (72, '855b69767b9942f4947f1b8f12e28926', '5', 2, 7, '待支付', '2025-12-08 13:58:33', 10);
INSERT INTO `orders` VALUES (73, '2968646d185d45e48f8d5270a5c16871', '5', 1, 7, '已取消', '2025-12-08 14:25:47', 6);
INSERT INTO `orders` VALUES (74, '48075c8d31f3477fad104eecfd66c2a0', '10', 1, 7, '已完成', '2025-12-08 14:25:51', 6);
INSERT INTO `orders` VALUES (75, '3384262b951e40fe97350c99449c43d8', '10', 1, 7, '待支付', '2025-12-08 14:28:24', 6);
INSERT INTO `orders` VALUES (76, 'd7f5b32e666f4017a9b9fe74cc3dc3ff', '161', 1, 7, '待支付', '2025-12-08 22:37:07', 6);
INSERT INTO `orders` VALUES (77, '5a4b37a0d66343139be1189d337667a8', '5', 1, 14, '待发货', '2025-12-09 13:34:11', 11);
INSERT INTO `orders` VALUES (78, '1c6809364f294c7181919349509b9ac5', '40', 1, 14, '已取消', '2025-12-09 13:43:00', 11);
INSERT INTO `orders` VALUES (79, '52d1535aaffd448599045ee3901125a8', '7', 1, 14, '已取消', '2025-12-09 13:43:34', 11);
INSERT INTO `orders` VALUES (80, '8af70c2d97d74470bf6b18c55031ba34', '8', 1, 14, '待支付', '2025-12-09 13:45:01', 11);
INSERT INTO `orders` VALUES (81, '6d9108c79c874ff59e72acf410bd297a', '5', 1, 7, '待支付', '2025-12-09 14:11:09', 6);
INSERT INTO `orders` VALUES (82, '29acee95f50a49f9a7550a48d4e93e3d', '154', 1, 14, '已完成', '2025-12-09 14:49:21', 11);

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` int(0) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `username` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '账号',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '密码',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '名称',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '头像',
  `role` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '角色',
  `sex` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '性别',
  `phone` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '电话',
  `email` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '邮箱',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 14 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '管理员信息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, '李四', '123', '李四', 'http://192.168.88.1:9090/files/preview/1763819052935-7.jpg', 'USER', '女', '14789563213', '2442429241@qq.com');
INSERT INTO `user` VALUES (7, '王芳', '123', '王芳', '/files/avatars/2daa43ac-d481-4eb0-acf9-76e3f2fa9a4c.jpg', 'USER', '女', '14789546231', 'wangfang@qq.com');
INSERT INTO `user` VALUES (8, '张三', '123', '张三', 'http://192.168.88.1:9090/files/preview/1763644883680-1.jpg', 'USER', '男', '14785456321', 'zhangshan@qq.com');
INSERT INTO `user` VALUES (9, '111', '123456', '111', 'http://192.168.88.1:9090/files/preview/default-avatar.jpg', 'USER', '未知', '14563214512', '111@qq.com');
INSERT INTO `user` VALUES (10, '123', '123', '123', 'http://192.168.88.1:9090/files/preview/default-avatar.jpg', 'USER', '未知', '14563214563', '123@qq.com');
INSERT INTO `user` VALUES (11, '1234', '123', '1234', 'http://192.168.88.1:9090/files/preview/default-avatar.jpg', 'USER', '未知', '14563210212', '1234@qq.com');
INSERT INTO `user` VALUES (12, '12345', '123', '12345', 'http://192.168.88.1:9090/files/preview/default-avatar.jpg', 'USER', '未知', '14525252502', '12345@qq.com');
INSERT INTO `user` VALUES (13, '123456', '111', '123456', 'http://192.168.88.1:9090/files/preview/default-avatar.jpg', 'USER', '未知', '14521201201', '123456@qq.com');
INSERT INTO `user` VALUES (14, 'zxx', '123', 'zxx', '/files/avatars/e1bdbb3e-2092-4de1-9739-09a20b3ed1ee.jpg', 'USER', '女', '13565656565', 'zxx@qq.com');

SET FOREIGN_KEY_CHECKS = 1;
