-- FridgeAI 数据库初始化脚本
-- 统一 userId 为 BIGINT（修复架构评审 P0 问题）
-- 所有表补全 created_at（修复架构评审 P1 问题）

CREATE DATABASE IF NOT EXISTS fridgeai DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE fridgeai;

-- 用户表
CREATE TABLE `user` (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    username    VARCHAR(50) NOT NULL UNIQUE,
    email       VARCHAR(100) NOT NULL,
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '用户表';

-- 用户健康档案
CREATE TABLE user_health_profile (
    user_id         BIGINT PRIMARY KEY,
    goal            ENUM('lose_fat','gain_muscle','maintain') NOT NULL,
    daily_cal_target INT NOT NULL COMMENT '每日目标热量(kcal)',
    protein_target  INT COMMENT '蛋白质目标(g)',
    carb_target     INT COMMENT '碳水目标(g)',
    fat_target      INT COMMENT '脂肪目标(g)',
    height_cm       INT,
    weight_kg       DECIMAL(5,2),
    family_size     TINYINT DEFAULT 1 COMMENT '家庭人数',
    allergies       JSON COMMENT '过敏源列表',
    taste_preferences JSON COMMENT '口味偏好',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES `user`(id)
) COMMENT '用户健康档案';

-- 采购记录表
CREATE TABLE grocery_purchase (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT NOT NULL,
    purchase_date   DATE NOT NULL COMMENT '采购日期',
    source          ENUM('receipt', 'photo', 'manual') NOT NULL COMMENT '录入方式',
    receipt_image   VARCHAR(500) COMMENT '小票图片路径',
    raw_text        TEXT COMMENT 'OCR原始识别结果',
    item_count      INT COMMENT '商品数量',
    total_amount    DECIMAL(10,2) COMMENT '总金额',
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_date (user_id, purchase_date),
    FOREIGN KEY (user_id) REFERENCES `user`(id)
) COMMENT '采购记录表';

-- 冰箱食材库存
CREATE TABLE fridge_item (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT NOT NULL,
    ingredient_name VARCHAR(100) NOT NULL COMMENT '食材名称',
    quantity        DECIMAL(8,2) NOT NULL COMMENT '数量',
    unit            VARCHAR(20) NOT NULL COMMENT '单位（个/斤/克/盒/袋）',
    category        VARCHAR(50) COMMENT '分类',
    purchase_date   DATE COMMENT '购买日期',
    expire_date     DATE COMMENT '过期日期',
    status          ENUM('active', 'consumed', 'expired') DEFAULT 'active',
    source_id       BIGINT COMMENT '关联的采购记录ID',
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_status (user_id, status),
    INDEX idx_expire (expire_date),
    INDEX idx_category (category),
    FOREIGN KEY (user_id) REFERENCES `user`(id),
    FOREIGN KEY (source_id) REFERENCES grocery_purchase(id)
) COMMENT '冰箱食材库存';

-- 饮食记录（先建，因为 fridge_consumption 需要引用）
CREATE TABLE meal_record (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id     BIGINT NOT NULL,
    recipe_id   BIGINT,
    meal_type   ENUM('breakfast','lunch','dinner','snack') NOT NULL,
    dish_name   VARCHAR(200) COMMENT '菜品名称',
    calories    INT NOT NULL,
    protein     DECIMAL(6,2),
    carbs       DECIMAL(6,2),
    fat         DECIMAL(6,2),
    record_date DATE NOT NULL,
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_date (user_id, record_date),
    FOREIGN KEY (user_id) REFERENCES `user`(id)
) COMMENT '饮食记录';

-- 食材消耗记录
CREATE TABLE fridge_consumption (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    fridge_item_id  BIGINT NOT NULL COMMENT '关联的库存食材',
    quantity_used   DECIMAL(8,2) NOT NULL COMMENT '消耗数量',
    used_for        VARCHAR(200) COMMENT '用于做什么菜',
    meal_record_id  BIGINT COMMENT '关联的饮食记录',
    consumed_at     DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (fridge_item_id) REFERENCES fridge_item(id),
    FOREIGN KEY (meal_record_id) REFERENCES meal_record(id)
) COMMENT '食材消耗记录';

-- 食谱表
CREATE TABLE recipe (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    name            VARCHAR(200) NOT NULL,
    calories        INT NOT NULL COMMENT '热量(kcal)/份',
    protein         DECIMAL(6,2) COMMENT '蛋白质(g)',
    carbs           DECIMAL(6,2) COMMENT '碳水化合物(g)',
    fat             DECIMAL(6,2) COMMENT '脂肪(g)',
    cook_time_min   INT COMMENT '烹饪时长(分钟)',
    difficulty      TINYINT COMMENT '1-简单 2-中等 3-较难',
    ingredients     JSON COMMENT '所需食材列表',
    steps           JSON COMMENT '烹饪步骤',
    tags            JSON COMMENT '标签',
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_calories (calories)
) COMMENT '食谱表';

-- 体重记录
CREATE TABLE weight_record (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id     BIGINT NOT NULL,
    weight_kg   DECIMAL(5,2) NOT NULL,
    body_fat_rate DECIMAL(4,1) COMMENT '体脂率(%)',
    record_date DATE NOT NULL,
    note        VARCHAR(200),
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_date (user_id, record_date),
    UNIQUE KEY uk_user_date (user_id, record_date),
    FOREIGN KEY (user_id) REFERENCES `user`(id)
) COMMENT '体重记录';

-- ==================== 种子数据 ====================

-- 测试用户
INSERT INTO `user` (username, email) VALUES ('testuser', 'test@example.com');

-- 测试用户健康档案
INSERT INTO user_health_profile (user_id, goal, daily_cal_target, protein_target, carb_target, fat_target)
VALUES (1, 'lose_fat', 1800, 120, 200, 60);

-- 食谱种子数据（30 道家常菜）
INSERT INTO recipe (name, calories, protein, carbs, fat, cook_time_min, difficulty, ingredients, steps, tags) VALUES
('西红柿炒鸡蛋', 250, 18.5, 12.0, 15.0, 15, 1,
 '["鸡蛋","西红柿","食用油","盐","糖"]',
 '["鸡蛋打散加少许盐搅匀","西红柿切块","热锅凉油，倒入蛋液炒散盛出","锅中加油，放入西红柿翻炒出汁","加入炒好的鸡蛋，加盐、糖调味","翻炒均匀出锅"]',
 '["快手菜","家常菜","低脂"]'),

('番茄蛋花汤', 120, 8.0, 8.0, 6.0, 10, 1,
 '["鸡蛋","西红柿","香油","盐","葱花"]',
 '["西红柿切小块","锅中加水烧开，放入西红柿","鸡蛋打散","水开后淋入蛋液","加盐、香油、葱花调味"]',
 '["汤类","快手菜","低脂"]'),

('蒜蓉西兰花', 80, 5.0, 6.0, 4.0, 10, 1,
 '["西兰花","大蒜","食用油","盐"]',
 '["西兰花掰成小朵，焯水","蒜切末","热锅加油，爆香蒜末","放入西兰花翻炒","加盐调味出锅"]',
 '["素菜","快手菜","减脂"]'),

('清炒时蔬', 60, 3.0, 5.0, 3.0, 8, 1,
 '["时蔬","大蒜","食用油","盐"]',
 '["时蔬洗净切段","蒜切末","热锅加油爆香蒜末","放入时蔬大火翻炒","加盐调味"]',
 '["素菜","快手菜","减脂"]'),

('红烧鸡腿', 350, 28.0, 10.0, 22.0, 30, 2,
 '["鸡腿","生抽","老抽","料酒","姜","蒜","冰糖"]',
 '["鸡腿洗净划几刀","冷水下锅焯水去腥","锅中加油，放冰糖炒糖色","放入鸡腿煎至两面金黄","加入姜蒜、生抽、老抽、料酒","加水没过鸡腿，大火烧开转小火炖20分钟","大火收汁"]',
 '["荤菜","家常菜"]'),

('宫保鸡丁', 320, 25.0, 15.0, 18.0, 20, 2,
 '["鸡胸肉","花生米","干辣椒","花椒","葱","姜","蒜","生抽","醋","糖","淀粉"]',
 '["鸡胸肉切丁，加料酒、淀粉腌制","花生米炸熟","调碗汁：生抽、醋、糖、淀粉、水","热锅加油，爆香干辣椒和花椒","放入鸡丁滑炒变色","加入葱姜蒜翻炒","倒入碗汁和花生米翻炒均匀"]',
 '["荤菜","川菜"]'),

('麻婆豆腐', 280, 18.0, 12.0, 18.0, 15, 2,
 '["豆腐","猪肉末","豆瓣酱","花椒粉","葱花","姜","蒜","淀粉"]',
 '["豆腐切块焯水","热锅加油，炒香肉末","加入豆瓣酱、姜蒜炒出红油","加水烧开，放入豆腐","小火炖5分钟","勾芡，撒花椒粉和葱花"]',
 '["川菜","家常菜"]'),

('可乐鸡翅', 380, 22.0, 20.0, 22.0, 25, 1,
 '["鸡翅","可乐","生抽","老抽","姜","料酒"]',
 '["鸡翅划几刀，焯水","热锅加油，煎鸡翅至两面金黄","加入姜片、生抽、老抽、料酒","倒入可乐没过鸡翅","大火烧开转小火炖15分钟","大火收汁"]',
 '["荤菜","家常菜"]'),

('蛋炒饭', 400, 15.0, 50.0, 16.0, 10, 1,
 '["米饭","鸡蛋","葱花","盐","食用油"]',
 '["鸡蛋打散","热锅加油，倒入蛋液炒散","加入米饭大火翻炒","加盐调味","撒葱花出锅"]',
 '["主食","快手菜"]'),

('青椒肉丝', 280, 20.0, 10.0, 18.0, 15, 1,
 '["青椒","猪肉","生抽","料酒","淀粉","盐","食用油"]',
 '["猪肉切丝，加料酒、淀粉腌制","青椒切丝","热锅加油，滑炒肉丝变色盛出","锅中加油，放入青椒翻炒","加入肉丝，加生抽、盐调味"]',
 '["荤菜","家常菜","快手菜"]'),

('酸辣土豆丝', 150, 3.0, 25.0, 5.0, 10, 1,
 '["土豆","干辣椒","醋","盐","食用油"]',
 '["土豆去皮切丝，泡水去淀粉","热锅加油，爆香干辣椒","放入土豆丝大火翻炒","加醋、盐调味","炒至断生出锅"]',
 '["素菜","快手菜","开胃"]'),

('红烧肉', 500, 25.0, 15.0, 38.0, 60, 3,
 '["五花肉","冰糖","生抽","老抽","料酒","姜","八角","桂皮"]',
 '["五花肉切块焯水","锅中加油，放冰糖炒糖色","放入五花肉翻炒上色","加入姜、八角、桂皮、生抽、老抽、料酒","加水没过肉，大火烧开转小火炖45分钟","大火收汁"]',
 '["荤菜","家常菜","硬菜"]'),

('凉拌黄瓜', 50, 2.0, 5.0, 3.0, 5, 1,
 '["黄瓜","蒜","醋","生抽","香油","辣椒油"]',
 '["黄瓜拍碎切段","蒜切末","加入醋、生抽、香油、辣椒油","拌匀即可"]',
 '["凉菜","快手菜","开胃"]'),

('蒸鸡蛋羹', 100, 8.0, 2.0, 6.0, 15, 1,
 '["鸡蛋","温水","盐","香油","生抽"]',
 '["鸡蛋打散，加入1.5倍温水","加少许盐搅匀，过滤泡沫","盖保鲜膜，扎几个小孔","水开后蒸10分钟","淋香油和生抽"]',
 '["快手菜","低脂","早餐"]'),

('虾仁滑蛋', 220, 22.0, 3.0, 13.0, 10, 1,
 '["虾仁","鸡蛋","盐","料酒","淀粉","食用油"]',
 '["虾仁去虾线，加料酒、淀粉腌制","鸡蛋打散","热锅加油，滑炒虾仁变色","倒入蛋液，轻轻推动","蛋液凝固即可出锅"]',
 '["荤菜","快手菜","高蛋白"]'),

('干煸四季豆', 180, 8.0, 12.0, 12.0, 15, 2,
 '["四季豆","猪肉末","干辣椒","花椒","蒜","生抽"]',
 '["四季豆掰段","热锅少油，煸炒四季豆至表皮起皱盛出","锅中加油，炒香肉末和干辣椒花椒","放入四季豆翻炒","加生抽、蒜末调味"]',
 '["素菜","川菜"]'),

('糖醋排骨', 420, 25.0, 25.0, 24.0, 35, 2,
 '["排骨","醋","糖","生抽","料酒","姜","淀粉"]',
 '["排骨焯水","调碗汁：醋、糖、生抽、料酒","热锅加油，煎排骨至金黄","倒入碗汁，加水没过排骨","大火烧开转小火炖25分钟","大火收汁，勾薄芡"]',
 '["荤菜","家常菜"]'),

('鱼香肉丝', 300, 20.0, 18.0, 16.0, 20, 2,
 '["猪肉","木耳","胡萝卜","青椒","泡椒","葱","姜","蒜","醋","糖","生抽","淀粉"]',
 '["猪肉切丝腌制","木耳泡发切丝，胡萝卜青椒切丝","调碗汁：醋、糖、生抽、淀粉、水","热锅炒香泡椒和葱姜蒜","放入肉丝滑炒","加入蔬菜丝翻炒","倒入碗汁翻炒均匀"]',
 '["川菜","家常菜"]'),

('水煮鱼', 380, 30.0, 5.0, 26.0, 30, 3,
 '["鱼片","豆芽","干辣椒","花椒","姜","蒜","料酒","淀粉","蛋清"]',
 '["鱼片加料酒、蛋清、淀粉腌制","豆芽焯水铺碗底","锅中炒香豆瓣酱、姜蒜","加水烧开，放入鱼片煮熟","捞出鱼片铺在豆芽上","撒干辣椒花椒，淋热油"]',
 '["川菜","硬菜"]'),

('香菇青菜', 70, 4.0, 6.0, 3.5, 10, 1,
 '["香菇","青菜","蒜","盐","食用油"]',
 '["香菇切片，青菜洗净","热锅加油，爆香蒜末","放入香菇翻炒","加入青菜大火翻炒","加盐调味"]',
 '["素菜","快手菜","低脂"]'),

('肉末茄子', 250, 12.0, 18.0, 15.0, 20, 2,
 '["茄子","猪肉末","蒜","生抽","豆瓣酱"]',
 '["茄子切条","热锅多油，炸软茄子捞出","锅中留底油，炒香肉末","加入豆瓣酱和蒜末","放入茄子翻炒","加生抽调味"]',
 '["家常菜","下饭菜"]'),

('玉米排骨汤', 300, 22.0, 15.0, 16.0, 60, 1,
 '["排骨","玉米","胡萝卜","姜","料酒","盐"]',
 '["排骨焯水","玉米切段，胡萝卜切块","所有食材放入砂锅","加水、姜片、料酒","大火烧开转小火炖50分钟","加盐调味"]',
 '["汤类","炖菜"]'),

('西红柿牛腩', 400, 30.0, 12.0, 25.0, 60, 2,
 '["牛腩","西红柿","姜","八角","桂皮","生抽","料酒"]',
 '["牛腩切块焯水","西红柿切块","热锅加油，炒香姜片","放入牛腩翻炒","加入西红柿、八角、桂皮、生抽、料酒","加水没过食材，大火烧开转小火炖50分钟"]',
 '["荤菜","炖菜","硬菜"]'),

('韭菜炒鸡蛋', 180, 12.0, 5.0, 12.0, 8, 1,
 '["韭菜","鸡蛋","盐","食用油"]',
 '["韭菜切段","鸡蛋打散","热锅加油，炒散鸡蛋","加入韭菜大火翻炒","加盐调味"]',
 '["快手菜","家常菜"]'),

('蒜苗回锅肉', 380, 20.0, 8.0, 30.0, 20, 2,
 '["五花肉","蒜苗","豆瓣酱","豆豉","生抽","料酒"]',
 '["五花肉整块煮熟切片","蒜苗切段","热锅不加油，煸炒五花肉出油","加入豆瓣酱、豆豉炒香","放入蒜苗翻炒","加生抽调味"]',
 '["川菜","家常菜","下饭菜"]'),

('芹菜炒香干', 160, 10.0, 8.0, 10.0, 10, 1,
 '["芹菜","香干","蒜","盐","食用油"]',
 '["芹菜切段，香干切条","热锅加油，爆香蒜末","放入香干翻炒","加入芹菜大火翻炒","加盐调味"]',
 '["素菜","快手菜"]'),

('白菜炖豆腐', 150, 12.0, 8.0, 8.0, 20, 1,
 '["白菜","豆腐","姜","盐","香油"]',
 '["白菜切块，豆腐切块","锅中加水，放入姜片","水开后放入白菜和豆腐","小火炖15分钟","加盐、香油调味"]',
 '["汤类","素菜","低脂"]'),

('辣子鸡', 350, 28.0, 8.0, 22.0, 25, 2,
 '["鸡腿","干辣椒","花椒","姜","蒜","料酒","淀粉"]',
 '["鸡腿切块，加料酒、淀粉腌制","热锅多油，炸鸡块至金黄捞出","锅中留底油，爆香大量干辣椒和花椒","放入鸡块翻炒","加姜蒜调味"]',
 '["川菜","硬菜"]'),

('葱油拌面', 350, 10.0, 50.0, 12.0, 15, 1,
 '["面条","小葱","生抽","老抽","糖","食用油"]',
 '["面条煮熟捞出","小葱切段","热锅多油，小火炸葱段至焦黄","加入生抽、老抽、糖煮开","将葱油浇在面上拌匀"]',
 '["主食","快手菜"]'),

('皮蛋瘦肉粥', 200, 12.0, 25.0, 5.0, 40, 1,
 '["大米","皮蛋","瘦肉","姜","盐","香油","葱花"]',
 '["大米洗净泡水30分钟","瘦肉切丝，皮蛋切块","大米加水大火烧开转小火","煮30分钟至粥稠","加入肉丝和皮蛋","煮10分钟，加盐、香油、葱花"]',
 '["粥类","早餐"]');
