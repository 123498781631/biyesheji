USE bilibili_clone;

-- 插入初始分类数据
INSERT INTO category (name, description, parent_id, level, order_num) VALUES
('动画', '动画相关内容', NULL, 1, 1),
('番剧', '番剧相关内容', NULL, 1, 2),
('国创', '国创相关内容', NULL, 1, 3),
('音乐', '音乐相关内容', NULL, 1, 4),
('舞蹈', '舞蹈相关内容', NULL, 1, 5),
('游戏', '游戏相关内容', NULL, 1, 6),
('科技', '科技相关内容', NULL, 1, 7),
('生活', '生活相关内容', NULL, 1, 8),
('美食', '美食相关内容', NULL, 1, 9),
('鬼畜', '鬼畜相关内容', NULL, 1, 10);

SELECT '分类数据插入完成！' AS message;