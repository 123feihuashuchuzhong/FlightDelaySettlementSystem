# UPDATE `user` SET `userPassword` = '25d55ad283aa400af464c76d713c07ad' WHERE `userAccount` = 'admin';
# -- 验证修改结果
# SELECT userAccount, userPassword FROM `user` WHERE userAccount = 'admin';
# -- 在MySQL中验证MD5值
# SELECT MD5('yupi12345678') as encrypted_password;
# -- 更新admin用户密码为正确的加盐加密值
# UPDATE `user` SET `userPassword` = 'b0dd3697a192885d7c055db46155b26a' WHERE `userAccount` = 'admin';
#
# DESCRIBE `airline`;
#
# -- 插入几条航班延误收入结算测试数据
# INSERT INTO delay_data (
#     delayNumber, flightNumber, flightDate, airline, delayReason, serviceReason,
#     personType, cabinType, serviceItem, personCount, times, roomCount,
#     unitPrice, totalAmount, taxRate, taxAmount, finalAmount,
#     costId, authNumber, department, hotel, status, settlementStatus,
#     createdBy, createTime, updateTime, isDelete
# ) VALUES
#       (
#           'DELAY20240520001', 'CA1234', '2024-05-20 08:00:00', '中国国际航空', '天气原因', '航班延误餐饮服务',
#           '旅客', '经济舱', '午餐', 150, 1, NULL,
#           50.00, 7500.00, 0.06, 450.00, 7950.00,
#           'COST001', 'AUTH20240520001', '地运部', NULL, 'PENDING', 'UNSETTLED',
#           'user01', NOW(), NOW(), 0
#       ),
#       (
#           'DELAY20240520002', 'MU5678', '2024-05-20 14:30:00', '东方航空', '航空管制', '航班延误住宿服务',
#           '旅客', '头等舱', '住宿费', 80, 1, 40,
#           300.00, 24000.00, 0.06, 1440.00, 25440.00,
#           'COST002', 'AUTH20240520002', '宾馆部', '机场宾馆', 'APPROVED', 'UNSETTLED',
#           'user02', NOW(), NOW(), 0
#       ),
#       (
#           'DELAY20240520003', 'CZ9012', '2024-05-20 20:15:00', '南方航空', '机械故障', '航班延误交通服务',
#           '机组', '头等舱', '市区往返交通费', 15, 2, NULL,
#           100.00, 3000.00, 0.06, 180.00, 3180.00,
#           'COST003', 'AUTH20240520003', '地运部', NULL, 'APPROVED', 'SETTLED',
#           'user01', NOW(), NOW(), 0
#       ),
#       (
#           'DELAY20240521001', 'HU3456', '2024-05-21 09:45:00', '海南航空', '流量控制', '航班延误餐饮服务',
#           '旅客', '经济舱', '晚餐', 200, 1, NULL,
#           60.00, 12000.00, 0.06, 720.00, 12720.00,
#           'COST004', 'AUTH20240521001', '餐厅部', NULL, 'PENDING', 'UNSETTLED',
#           'user03', NOW(), NOW(), 0
#       ),
#       (
#           'DELAY20240521002', 'MF7890', '2024-05-21 16:20:00', '厦门航空', '前序航班延误', '航班延误综合服务',
#           '机长', '头等舱', '夜宵', 5, 1, NULL,
#           80.00, 400.00, 0.06, 24.00, 424.00,
#           'COST005', 'AUTH20240521002', '地运部', '市区酒店', 'REJECTED', 'UNSETTLED',
#           'user02', NOW(), NOW(), 0
#       );
#
#
# -- 插入航班信息测试数据到flight表
# INSERT INTO flight (
#     flightNumber, airline, aircraftNumber, aircraftType, route, segment,
#     airport, scheduledTime, actualTime, delayMinutes, delayReason,
#     status, createTime, updateTime, isDelete
# ) VALUES
#       (
#           'CA1234', '中国国际航空', 'B-1234', 'A320', '北京-上海', 'PEK-PVG',
#           '北京首都机场', '2024-05-20 08:00:00', '2024-05-20 09:30:00', 90, '天气原因',
#           'DELAYED', NOW(), NOW(), 0
#       ),
#       (
#           'MU5678', '东方航空', 'B-5678', 'B737', '上海-广州', 'PVG-CAN',
#           '上海浦东机场', '2024-05-20 14:30:00', '2024-05-20 16:00:00', 90, '航空管制',
#           'DELAYED', NOW(), NOW(), 0
#       ),
#       (
#           'CZ9012', '南方航空', 'B-9012', 'A330', '广州-深圳', 'CAN-SZX',
#           '广州白云机场', '2024-05-20 20:15:00', '2024-05-20 21:45:00', 90, '机械故障',
#           'DELAYED', NOW(), NOW(), 0
#       ),
#       (
#           'HU3456', '海南航空', 'B-3456', 'B787', '海口-北京', 'HAK-PEK',
#           '海口美兰机场', '2024-05-21 09:45:00', '2024-05-21 11:15:00', 90, '流量控制',
#           'DELAYED', NOW(), NOW(), 0
#       ),
#       (
#           'MF7890', '厦门航空', 'B-7890', 'B737', '厦门-成都', 'XMN-CTU',
#           '厦门高崎机场', '2024-05-21 16:20:00', '2024-05-21 17:50:00', 90, '前序航班延误',
#           'DELAYED', NOW(), NOW(), 0
#       ),
#       (
#           'CA1111', '中国国际航空', 'B-1111', 'A321', '北京-广州', 'PEK-CAN',
#           '北京首都机场', '2024-05-22 10:00:00', '2024-05-22 10:00:00', 0, NULL,
#           'ON_TIME', NOW(), NOW(), 0
#       ),
#       (
#           'MU2222', '东方航空', 'B-2222', 'A320', '上海-西安', 'PVG-XIY',
#           '上海浦东机场', '2024-05-22 14:00:00', '2024-05-22 15:30:00', 90, '天气原因',
#           'DELAYED', NOW(), NOW(), 0
#       );
#
# -- 插入一些正常航班作为对比
# INSERT INTO flight (
#     flightNumber, airline, aircraftNumber, aircraftType, route, segment,
#     airport, scheduledTime, actualTime, delayMinutes, delayReason,
#     status, createTime, updateTime, isDelete
# ) VALUES
#       (
#           'CZ3333', '南方航空', 'B-3333', 'A319', '深圳-重庆', 'SZX-CKG',
#           '深圳宝安机场', '2024-05-23 08:30:00', '2024-05-23 08:30:00', 0, NULL,
#           'ON_TIME', NOW(), NOW(), 0
#       ),
#       (
#           'HU4444', '海南航空', 'B-4444', 'B738', '三亚-上海', 'SYX-PVG',
#           '三亚凤凰机场', '2024-05-23 12:00:00', '2024-05-23 12:00:00', 0, NULL,
#           'ON_TIME', NOW(), NOW(), 0
#       );
#
# -- 插入结算单测试数据到setElement表
# INSERT INTO settlement (
#     settlementNumber, airline, settlementDate, startDate, endDate,
#     totalAmount, taxAmount, finalAmount, status, remarks,
#     createdBy, completedBy, completeTime, createTime, updateTime, isDelete
# ) VALUES
#       (
#           'SET202405001', '中国国际航空', '2024-05-25', '2024-05-01', '2024-05-20',
#           18570.00, 1114.20, 19684.20, 'COMPLETED', '5月份延误航班餐饮和交通费用结算',
#           'finance01', 'finance02', '2024-05-25 15:30:00', '2024-05-21 09:00:00', '2024-05-25 15:30:00', 0
#       ),
#       (
#           'SET202405002', '东方航空', '2024-05-26', '2024-05-01', '2024-05-20',
#           25440.00, 1526.40, 26966.40, 'COMPLETED', '5月份延误航班住宿费用结算',
#           'finance01', 'finance01', '2024-05-26 10:15:00', '2024-05-22 14:20:00', '2024-05-26 10:15:00', 0
#       ),
#       (
#           'SET202405003', '南方航空', '2024-05-27', '2024-05-01', '2024-05-20',
#           3180.00, 190.80, 3370.80, 'COMPLETED', '5月份机组交通费用结算',
#           'finance02', 'finance02', '2024-05-27 11:45:00', '2024-05-23 16:30:00', '2024-05-27 11:45:00', 0
#       ),
#       (
#           'SET202405004', '海南航空', '2024-05-28', '2024-05-01', '2024-05-25',
#           12720.00, 763.20, 13483.20, 'PENDING', '5月份延误航班餐饮费用待审核',
#           'finance03', NULL, NULL, '2024-05-26 08:45:00', '2024-05-26 08:45:00', 0
#       ),
#       (
#           'SET202405005', '厦门航空', '2024-05-29', '2024-05-01', '2024-05-25',
#           424.00, 25.44, 449.44, 'PENDING', '5月份机组餐饮费用，等待财务确认',
#           'finance01', NULL, NULL, '2024-05-27 13:20:00', '2024-05-27 13:20:00', 0
#       ),
#       (
#           'SET202406001', '中国国际航空', '2024-06-05', '2024-05-21', '2024-06-05',
#           25000.00, 1500.00, 26500.00, 'PENDING', '6月初延误航班费用预估结算',
#           'finance02', NULL, NULL, '2024-06-03 10:00:00', '2024-06-03 10:00:00', 0
#       ),
#       (
#           'SET202405006', '东方航空', '2024-05-30', '2024-05-01', '2024-05-30',
#           18000.00, 1080.00, 19080.00, 'COMPLETED', '5月份全月延误费用最终结算',
#           'finance03', 'finance01', '2024-05-30 16:20:00', '2024-05-28 11:30:00', '2024-05-30 16:20:00', 0
#       ),
#       (
#           'SET202405007', '南方航空', '2024-05-31', '2024-05-01', '2024-05-31',
#           9500.00, 570.00, 10070.00, 'COMPLETED', '5月份延误服务费用月结',
#           'finance01', 'finance03', '2024-05-31 14:10:00', '2024-05-29 09:15:00', '2024-05-31 14:10:00', 0
#       );
#
# -- 插入一些历史结算数据
# INSERT INTO settlement (
#     settlementNumber, airline, settlementDate, startDate, endDate,
#     totalAmount, taxAmount, finalAmount, status, remarks,
#     createdBy, completedBy, completeTime, createTime, updateTime, isDelete
# ) VALUES
#       (
#           'SET202404001', '中国国际航空', '2024-04-25', '2024-04-01', '2024-04-25',
#           15600.00, 936.00, 16536.00, 'COMPLETED', '4月份延误航班费用结算',
#           'finance01', 'finance02', '2024-04-25 16:45:00', '2024-04-20 10:30:00', '2024-04-25 16:45:00', 0
#       ),
#       (
#           'SET202404002', '东方航空', '2024-04-26', '2024-04-01', '2024-04-26',
#           19800.00, 1188.00, 20988.00, 'COMPLETED', '4月份住宿和餐饮费用结算',
#           'finance02', 'finance01', '2024-04-26 11:20:00', '2024-04-21 14:15:00', '2024-04-26 11:20:00', 0
#       );
