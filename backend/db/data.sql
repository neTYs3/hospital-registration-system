SET NAMES utf8mb4;

INSERT INTO users(account, password, role) VALUES
('patient@example.com', '123456', 'PATIENT'),
('13800138000', '123456', 'PATIENT'),
('admin@example.com', '123456', 'ADMIN');

INSERT INTO patients(user_id, name, id_card, phone) VALUES
(1, '张三', '440100199001011234', '13800138000'),
(1, '李四', '440100199202022345', '13900139000'),
(2, '王五', '440100199303033456', '13700137000');

INSERT INTO departments(name, description) VALUES
('内科', '常见内科疾病、慢性病复诊与健康管理'),
('外科', '普外科常见疾病、术前评估与术后随访'),
('儿科', '儿童常见病、发热咳嗽与生长发育咨询'),
('皮肤科', '皮炎湿疹、痤疮、过敏及皮肤感染诊疗');

INSERT INTO doctors(department_id, name, title, specialty, introduction) VALUES
(1, '王明', '主任医师', '高血压、糖尿病、呼吸道感染', '从事内科临床工作20年，擅长慢病综合管理。'),
(1, '陈静', '副主任医师', '消化系统疾病、胃炎、肠炎', '关注患者长期随访，重视用药安全。'),
(2, '刘强', '主任医师', '胆囊、疝气、甲状腺外科', '具备丰富普外科手术及围手术期管理经验。'),
(2, '赵琳', '主治医师', '创伤处理、术后复查', '擅长外科常见病初诊和术后恢复指导。'),
(3, '孙悦', '副主任医师', '儿童发热、咳嗽、哮喘', '多年儿科门诊经验，沟通耐心细致。'),
(3, '周航', '主治医师', '儿童腹泻、营养与生长发育', '重视儿童用药剂量与家庭护理指导。'),
(4, '吴青', '主任医师', '皮炎湿疹、荨麻疹、银屑病', '擅长慢性皮肤病规范诊疗。'),
(4, '郑然', '主治医师', '痤疮、皮肤感染、过敏性疾病', '熟悉皮肤科常见病诊疗流程。');

DELIMITER //
DROP PROCEDURE IF EXISTS seed_schedules //
CREATE PROCEDURE seed_schedules()
BEGIN
    DECLARE day_offset INT DEFAULT 1;
    DECLARE doctor_id_value BIGINT DEFAULT 1;
    WHILE doctor_id_value <= 8 DO
        SET day_offset = 1;
        WHILE day_offset <= 7 DO
            INSERT INTO schedules(doctor_id, schedule_date, period, total_count, available_count, status)
            VALUES
            (doctor_id_value, DATE_ADD(CURDATE(), INTERVAL day_offset DAY), 'MORNING', 15, 15, 'AVAILABLE'),
            (doctor_id_value, DATE_ADD(CURDATE(), INTERVAL day_offset DAY), 'AFTERNOON', 12, 12, 'AVAILABLE');
            SET day_offset = day_offset + 1;
        END WHILE;
        SET doctor_id_value = doctor_id_value + 1;
    END WHILE;
END //
DELIMITER ;

CALL seed_schedules();
DROP PROCEDURE seed_schedules;
