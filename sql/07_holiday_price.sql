-- ============================================================
-- 07 节假日动态定价（二价模型）
-- 适用：数据库已按 01~06 建好且有数据，本脚本为增量升级
-- 执行：mysql -uroot -p123456 hotel_room_management < 07_holiday_price.sql
-- ============================================================
USE hotel_room_management;

-- 1. 房型增加节假日适用价：NULL 表示节假日与平日同价
ALTER TABLE room_type
  ADD COLUMN holiday_price DECIMAL(10,2) DEFAULT NULL COMMENT '节假日适用价(元/天)，NULL 表示不区分';

-- 2. 节假日日历：哪天算节假日由本表决定，价格按日期自动匹配
CREATE TABLE IF NOT EXISTS holiday_calendar (
  id           BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  holiday_date DATE        NOT NULL COMMENT '节假日日期',
  name         VARCHAR(30) NOT NULL DEFAULT '节假日' COMMENT '节假日名称，如：元旦',
  status       TINYINT     NOT NULL DEFAULT 1 COMMENT '状态：1-生效 0-停用',
  create_time  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_holiday_date (holiday_date),
  KEY idx_status (status)
) ENGINE = InnoDB COMMENT = '节假日日历表';

-- 3. 入住记录增加节假日价快照与节假日夜间数
ALTER TABLE check_in_record
  ADD COLUMN holiday_price_snapshot DECIMAL(10,2) DEFAULT NULL COMMENT '入住时节假日价快照(元/天)',
  ADD COLUMN holiday_nights         INT           NOT NULL DEFAULT 0 COMMENT '节假日夜间数(退房时计算)';

-- 4. 账单增加节假日夜间数与节假日单价快照
ALTER TABLE bill
  ADD COLUMN holiday_nights INT           NOT NULL DEFAULT 0 COMMENT '节假日夜间数',
  ADD COLUMN holiday_price  DECIMAL(10,2) DEFAULT NULL COMMENT '节假日单价快照(元/天)';

-- 5. 预置固定日期节假日（公历固定，可重复执行）
--    春节/清明/端午/中秋按农历，需在“节假日日历”页面按当年国务院安排录入
INSERT IGNORE INTO holiday_calendar (holiday_date, name) VALUES
('2026-01-01', '元旦'),
('2026-10-01', '国庆节'), ('2026-10-02', '国庆节'), ('2026-10-03', '国庆节'),
('2027-01-01', '元旦'),
('2027-10-01', '国庆节'), ('2027-10-02', '国庆节'), ('2027-10-03', '国庆节'),
('2028-01-01', '元旦'),
('2028-10-01', '国庆节'), ('2028-10-02', '国庆节'), ('2028-10-03', '国庆节');

-- 6. 示例：给朝南两人间设置节假日价 280 元/天
-- UPDATE room_type SET holiday_price = 280.00 WHERE type_name = '朝南两人间';
