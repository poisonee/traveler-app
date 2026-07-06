INSERT INTO user_info (username, phone, password, avatar, status, role, created_at) VALUES
('旅行小白','13900001111','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVYITi','https://api.dicebear.com/7.x/adventurer/svg?seed=user2',0,'USER','2026-06-20 10:00:00'),
('背包客阿杰','13900002222','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVYITi','https://api.dicebear.com/7.x/adventurer/svg?seed=user3',0,'USER','2026-06-18 14:20:00'),
('美食侦探','13900003333','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVYITi','https://api.dicebear.com/7.x/adventurer/svg?seed=user4',0,'USER','2026-06-15 09:00:00'),
('摄影达人Lily','13900004444','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVYITi','https://api.dicebear.com/7.x/adventurer/svg?seed=user5',0,'USER','2026-06-10 11:30:00'),
('户外爱好者','13900005555','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVYITi','https://api.dicebear.com/7.x/adventurer/svg?seed=user6',0,'USER','2026-06-05 08:00:00'),
('文艺小青年','13900006666','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVYITi','https://api.dicebear.com/7.x/adventurer/svg?seed=user7',0,'USER','2026-05-28 20:00:00'),
('骑行大王','13900007777','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVYITi','https://api.dicebear.com/7.x/adventurer/svg?seed=user8',0,'USER','2026-05-20 13:45:00');

INSERT INTO user_favorite (user_id, scenic_id, created_at) VALUES
(2,14,'2026-06-21 10:30:00'),(2,16,'2026-06-21 11:00:00'),(2,18,'2026-06-22 09:00:00'),
(3,15,'2026-06-19 15:20:00'),(3,17,'2026-06-20 10:00:00'),
(4,14,'2026-06-16 14:00:00'),(4,16,'2026-06-16 15:00:00'),(4,20,'2026-06-17 08:30:00'),
(5,19,'2026-06-12 10:00:00'),(5,21,'2026-06-13 09:00:00'),
(6,18,'2026-06-06 14:00:00'),(7,22,'2026-05-30 16:00:00'),(8,23,'2026-05-25 11:00:00');

INSERT INTO travel_route (user_id, name, description, days, travel_date, budget, type, is_public, status, created_at) VALUES
(2,'北京三日文化游','故宫-长城-颐和园三日深度游',3,'2026-07-15',2500.00,'SELF',1,0,'2026-06-25 10:00:00'),
(3,'云南七日自驾','丽江-大理-香格里拉经典路线',7,'2026-08-01',8000.00,'SELF',1,0,'2026-06-22 15:00:00'),
(4,'华东五市精华游','上海-杭州-苏州-南京-无锡',5,'2026-07-20',5000.00,'AI',1,0,'2026-06-20 09:00:00'),
(5,'西藏朝圣之旅','拉萨-纳木错-日喀则8日深度',8,'2026-09-01',12000.00,'SELF',0,0,'2026-06-15 14:00:00');

INSERT INTO route_node (route_id, sequence, scenic_id, name, arrive_time, leave_time, remark, created_at) VALUES
(1,1,14,'故宫博物院','08:30:00','12:00:00','建议提前预约','2026-06-25 10:00:00'),
(1,2,NULL,'天安门广场','12:30:00','13:30:00','免费参观','2026-06-25 10:00:00'),
(1,3,15,'八达岭长城','14:00:00','17:30:00','缆车省力','2026-06-25 10:00:00'),
(2,1,22,'丽江古城','09:00:00','17:00:00','古城民宿','2026-06-22 15:00:00'),
(2,2,NULL,'大理古城','10:00:00','16:00:00','环洱海骑行','2026-06-22 15:00:00'),
(2,3,NULL,'香格里拉','09:00:00','18:00:00','松赞林寺','2026-06-22 15:00:00');

INSERT INTO merchant (name, description, address, phone, status, user_id) VALUES
('西湖国宾馆','坐落在西湖核心景区，五星级度假酒店','浙江省杭州市西湖区杨公堤18号','0571-87970022',0,1),
('黄山温泉度假酒店','地处黄山风景区，提供温泉SPA服务','安徽省黄山市黄山区汤口镇','0559-5562999',0,1),
('老北京炸酱面馆','传承三代的老北京味道','北京市东城区南锣鼓巷56号','010-64021115',0,1);

INSERT INTO accommodation (name, type, address, city, description, min_price, max_price, rating, rating_count, phone, facilities, merchant_id, status) VALUES
('西湖国宾馆','HOTEL','浙江省杭州市西湖区杨公堤18号','杭州','西湖核心景区五星级酒店',680.00,2880.00,4.80,1256,'0571-87970022','WiFi,停车场,游泳池,SPA,餐厅',1,0),
('黄山温泉度假酒店','RESORT','安徽省黄山市黄山区汤口镇','黄山','黄山脚下温泉酒店',398.00,1580.00,4.60,863,'0559-5562999','WiFi,温泉,停车场,餐厅',2,0),
('鼓浪屿民宿','HOMESTAY','福建省厦门市思明区鼓浪屿龙头路68号','厦门','老洋房改造的文艺民宿',280.00,680.00,4.90,528,'0592-2066123','WiFi,花园,早餐,行李寄存',NULL,0);

INSERT INTO restaurant (name, type, address, city, description, avg_price, rating, rating_count, phone, open_time, special_dishes, merchant_id, status) VALUES
('老北京炸酱面馆','中餐','北京市东城区南锣鼓巷56号','北京','传承三代的老北京味道',45.00,4.70,2035,'010-64021115','10:00-22:00','老北京炸酱面,京酱肉丝,炒肝',3,0),
('西湖楼外楼','中餐','浙江省杭州市西湖区孤山路30号','杭州','百年老店，正宗杭帮菜',120.00,4.50,3567,'0571-87969682','10:30-21:00','西湖醋鱼,龙井虾仁,东坡肉',NULL,0),
('云南过桥米线坊','中餐','云南省丽江市古城区五一街文治巷76号','丽江','正宗云南风味，匠心熬制高汤',38.00,4.80,1823,'0888-5136668','08:00-22:00','过桥米线,汽锅鸡,鲜花饼',NULL,0);

INSERT INTO post (user_id, scenic_id, title, content, image_urls, like_count, comment_count, status, created_at) VALUES
(2,14,'故宫真的很震撼！','第一次来故宫，红墙黄瓦太美了，建议大家早点来人少好拍照。','https://picsum.photos/seed/post1a/400/300,https://picsum.photos/seed/post1b/400/300',128,23,0,'2026-06-25 12:00:00'),
(3,17,'黄山的云海绝了','凌晨四点起来爬山看日出，云海翻滚如仙境，此生必去！','https://picsum.photos/seed/post2a/400/300,https://picsum.photos/seed/post2b/400/300',256,45,0,'2026-06-23 06:00:00'),
(4,16,'西湖骑行攻略','环西湖骑行一圈大概2小时，沿途风景如画，分享几个最佳拍照点。','https://picsum.photos/seed/post3/400/300',89,15,0,'2026-06-20 16:00:00'),
(5,19,'九寨沟的色彩','秋天的九寨沟是上帝打翻的调色盘，太美了！','https://picsum.photos/seed/post4a/400/300,https://picsum.photos/seed/post4b/400/300',312,67,0,'2026-06-18 10:00:00'),
(6,21,'鼓浪屿小巷漫步','走在鼓浪屿的小巷里，每一栋老建筑都有故事','https://picsum.photos/seed/post5/400/300',56,8,0,'2026-06-10 14:00:00'),
(7,22,'丽江发呆日记','在丽江古城找一家咖啡馆，发呆一整天也不错','https://picsum.photos/seed/post6/400/300',78,12,0,'2026-06-05 15:00:00');

INSERT INTO comment (post_id, user_id, content, parent_id, like_count, created_at) VALUES
(1,3,'拍得太美了！请问用的是哪款相机？',NULL,15,'2026-06-25 14:00:00'),
(1,4,'同问，求推荐机位！',NULL,8,'2026-06-25 15:00:00'),
(1,2,'回复：用的索尼A7M4加24-70mm',1,20,'2026-06-25 16:00:00'),
(2,5,'这个云海太震撼了！',NULL,12,'2026-06-23 08:00:00'),
(2,6,'请问需要几点出发才能看到日出？',NULL,6,'2026-06-23 09:00:00'),
(2,3,'回复：凌晨4点从山脚出发就行',5,10,'2026-06-23 10:00:00'),
(3,2,'收藏了，下次去杭州用！',NULL,5,'2026-06-21 09:00:00'),
(4,7,'秋天一定要去一次九寨沟！',NULL,9,'2026-06-19 11:00:00'),
(5,3,'鼓浪屿真的适合慢慢逛',NULL,3,'2026-06-12 10:00:00'),
(6,4,'丽江的慢生活让人向往',NULL,4,'2026-06-06 10:00:00');

INSERT INTO post_like (user_id, post_id) VALUES (2,2),(3,1),(3,4),(4,2),(4,1),(5,2),(5,1),(6,1),(6,4),(7,2),(7,6),(8,2),(8,5);

INSERT INTO user_follow (user_id, follow_user_id) VALUES (2,3),(2,4),(3,2),(3,5),(4,2),(4,3),(5,3),(6,2),(7,4),(8,6);

INSERT INTO feedback (user_id, type, title, content, status, reply_content, created_at, updated_at) VALUES
(2,'SUGGESTION','建议增加语音导览','希望APP能增加景区的语音导览功能。',1,'感谢您的建议，语音导览功能正在开发中。','2026-06-20 10:00:00','2026-06-21 10:00:00'),
(3,'BUG','地图定位偏移','在黄山景区使用导航时，地图定位有偏移。',1,'已转交技术团队排查。','2026-06-18 15:00:00','2026-06-19 09:00:00'),
(4,'SUGGESTION','希望增加拼车功能','一个人去景区交通不方便。',0,NULL,'2026-06-25 14:00:00','2026-06-25 14:00:00'),
(5,'COMPLAINT','门票价格不准确','张家界门票显示与实际不符。',1,'已更新为248元，非常抱歉。','2026-06-15 10:00:00','2026-06-16 10:00:00');

INSERT INTO help (user_id, scenic_id, title, content, status, solved_user_id, solved_time, created_at, updated_at) VALUES
(2,14,'故宫现场可以买票吗？','计划7月15号去故宫，网上预约满了，现场还能买票吗？',1,3,'2026-06-26 15:00:00','2026-06-25 16:00:00','2026-06-27 16:00:00'),
(3,17,'黄山住宿推荐','第一次去黄山，想在山顶住一晚看日出，有推荐的酒店吗？',1,4,'2026-06-22 10:00:00','2026-06-21 16:00:00','2026-06-23 10:00:00'),
(5,19,'九寨沟现在开放了吗？','听说之前地震影响，想知道现在的开放情况',0,NULL,NULL,'2026-06-28 10:00:00','2026-06-28 10:00:00'),
(4,NULL,'一个人旅行安全吗？','女生一个人想去西藏，有点担心安全问题',0,NULL,NULL,'2026-06-27 14:00:00','2026-06-27 14:00:00');

INSERT INTO help_answer (help_id, user_id, content, created_at) VALUES
(1,3,'建议提前一周网上预约，现场基本买不到票。','2026-06-26 10:00:00'),
(1,4,'确实，节假日更是一票难求。','2026-06-26 11:00:00'),
(2,4,'黄山北海宾馆不错，离光明顶日出观景点很近。','2026-06-22 09:00:00'),
(2,6,'推荐西海饭店，价格适中，位置也很好。','2026-06-22 10:00:00'),
(3,7,'九寨沟已经全面恢复开放了，我刚去过！','2026-06-28 14:00:00');

INSERT INTO product (merchant_id, name, description, image_url, price, stock, status) VALUES
(1,'西湖龙井明前特级','核心产区正宗西湖龙井，明前采摘','https://picsum.photos/seed/prod1/400/300',288.00,500,0),
(2,'黄山毛峰礼盒','黄山风景区内自产毛峰，清香甘醇','https://picsum.photos/seed/prod2/400/300',168.00,300,0),
(3,'老北京特产礼包','炸酱、糖葫芦、蜜饯等经典老北京味道','https://picsum.photos/seed/prod3/400/300',128.00,200,0);

INSERT INTO order_info (order_no, user_id, product_id, merchant_id, quantity, total_amount, status, payment_time, created_at) VALUES
('TRV2026062500001',2,1,1,2,576.00,1,'2026-06-25 10:30:00','2026-06-25 10:00:00'),
('TRV2026062600002',3,2,2,1,168.00,2,'2026-06-26 14:00:00','2026-06-26 13:00:00'),
('TRV2026062700003',4,3,3,3,384.00,0,NULL,'2026-06-27 09:00:00');

INSERT INTO scenic_spot_route (scenic_id, route_name, route_desc) VALUES
(14,'中轴线精华线','午门-太和门-太和殿-中和殿-保和殿-乾清宫-御花园-神武门'),
(16,'环湖经典线','断桥残雪-白堤-苏堤-花港观鱼-雷峰塔-南山路'),
(17,'黄山一日精华','云谷寺-白鹅岭-始信峰-光明顶-迎客松-玉屏楼'),
(20,'张家界经典线','森林公园入口-袁家界-天子山-金鞭溪-十里画廊');
