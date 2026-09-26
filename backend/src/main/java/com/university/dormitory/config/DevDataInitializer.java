package com.university.dormitory.config;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("dev")
@Order(100)
@ConditionalOnProperty(prefix = "app.demo", name = "enabled", havingValue = "true")
public class DevDataInitializer implements CommandLineRunner {
    private final JdbcTemplate jdbc;
    private final PasswordEncoder encoder;
    private final AppProperties properties;

    public DevDataInitializer(JdbcTemplate jdbc, PasswordEncoder encoder, AppProperties properties) {
        this.jdbc = jdbc;
        this.encoder = encoder;
        this.properties = properties;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(String... args) {
        AppProperties.Demo demo = properties.demo();
        requirePassword("DMS_DEMO_ADMIN_PASSWORD", demo.adminPassword());
        requirePassword("DMS_DEMO_MANAGER_PASSWORD", demo.managerPassword());
        requirePassword("DMS_DEMO_STUDENT_PASSWORD", demo.studentPassword());

        long admin = ensureUser("admin", demo.adminPassword(), "系统管理员", "13800000001");
        long manager = ensureUser("manager001", demo.managerPassword(), "一号楼宿管", "13800000002");
        long student = ensureUser("2023010826", demo.studentPassword(), "张同学", "13800000003");
        long roommate = ensureUser("2023010001", demo.studentPassword(), "李同学", "13800000004");
        grant(admin, "ADMIN");
        grant(manager, "DORM_MANAGER");
        grant(student, "STUDENT");
        grant(roommate, "STUDENT");

        jdbc.update("INSERT IGNORE INTO student_profile(user_id,student_no,college,major_class,gender,created_at,created_by,updated_at,updated_by,version,deleted) VALUES(?,?,?,?,?,CURRENT_TIMESTAMP(3),?,CURRENT_TIMESTAMP(3),?,0,0)",
                student, "2023010826", "计算机学院", "软件工程2302班", "MALE", admin, admin);
        jdbc.update("INSERT IGNORE INTO student_profile(user_id,student_no,college,major_class,gender,created_at,created_by,updated_at,updated_by,version,deleted) VALUES(?,?,?,?,?,CURRENT_TIMESTAMP(3),?,CURRENT_TIMESTAMP(3),?,0,0)",
                roommate, "2023010001", "计算机学院", "软件工程2301班", "MALE", admin, admin);
        jdbc.update("INSERT IGNORE INTO dorm_manager_profile(user_id,job_no,shift_name,created_at,created_by,updated_at,updated_by,version,deleted) VALUES(?,?,?,CURRENT_TIMESTAMP(3),?,CURRENT_TIMESTAMP(3),?,0,0)",
                manager, "M0001", "白班", admin, admin);

        jdbc.update("INSERT IGNORE INTO dorm_building(code,name,campus,floor_count,manager_phone,enabled,created_at,created_by,updated_at,updated_by,version,deleted) VALUES('B01','桃园一号楼','主校区',6,'010-88880001',1,CURRENT_TIMESTAMP(3),?,CURRENT_TIMESTAMP(3),?,0,0)", admin, admin);
        jdbc.update("INSERT IGNORE INTO dorm_building(code,name,campus,floor_count,manager_phone,enabled,created_at,created_by,updated_at,updated_by,version,deleted) VALUES('B02','桃园二号楼','主校区',6,'010-88880002',1,CURRENT_TIMESTAMP(3),?,CURRENT_TIMESTAMP(3),?,0,0)", admin, admin);
        long building = id("SELECT id FROM dorm_building WHERE code='B01'");
        long building2 = id("SELECT id FROM dorm_building WHERE code='B02'");
        jdbc.update("INSERT IGNORE INTO manager_building(manager_user_id,building_id,created_at,created_by) VALUES(?,?,CURRENT_TIMESTAMP(3),?)", manager, building, admin);
        ensureRoom(building, "301", 3, admin);
        ensureRoom(building, "302", 3, admin);
        ensureRoom(building2, "201", 2, admin);
        long room = id("SELECT id FROM dorm_room WHERE building_id=? AND room_no='301'", building);
        for (int index = 1; index <= 4; index++) ensureBed(room, String.valueOf(index), admin);
        long occupiedBed = id("SELECT id FROM dorm_bed WHERE room_id=? AND bed_no='2'", room);
        jdbc.update("INSERT INTO accommodation_record(student_user_id,bed_id,status,active_flag,check_in_date,created_at,created_by,updated_at,updated_by,version) " +
                "SELECT ?,?,'ACTIVE',1,?,CURRENT_TIMESTAMP(3),?,CURRENT_TIMESTAMP(3),?,0 WHERE NOT EXISTS(SELECT 1 FROM accommodation_record WHERE student_user_id=? AND active_flag=1)",
                roommate, occupiedBed, LocalDate.now().minusMonths(10), admin, admin, roommate);
        jdbc.update("UPDATE dorm_bed SET status='OCCUPIED',updated_at=CURRENT_TIMESTAMP(3) WHERE id=? AND EXISTS(SELECT 1 FROM accommodation_record WHERE bed_id=? AND active_flag=1)", occupiedBed, occupiedBed);
        long historicBed = id("SELECT id FROM dorm_bed WHERE room_id=? AND bed_no='1'", room);
        jdbc.update("INSERT INTO accommodation_record(student_user_id,bed_id,status,active_flag,check_in_date,check_out_date,end_reason,created_at,created_by,updated_at,updated_by,version) " +
                "SELECT ?,?,'ENDED',NULL,?,?,?,CURRENT_TIMESTAMP(3),?,CURRENT_TIMESTAMP(3),?,0 WHERE NOT EXISTS(SELECT 1 FROM accommodation_record WHERE student_user_id=? AND status='ENDED')",
                student, historicBed, LocalDate.now().minusYears(1), LocalDate.now().minusMonths(2), "暑期退宿", admin, admin, student);

        jdbc.update("INSERT IGNORE INTO accommodation_application(request_no,client_request_id,student_user_id,application_type,desired_campus,desired_building_id,desired_room_type,planned_date,reason,status,created_at,created_by,updated_at,updated_by,version) " +
                "VALUES('SQ-DEMO-0001','demo-transfer-0001',?,'TRANSFER','主校区',?,'FOUR_PERSON',?,'希望调整到安静楼层','SUBMITTED',CURRENT_TIMESTAMP(3),?,CURRENT_TIMESTAMP(3),?,0)",
                roommate, building, LocalDate.now().plusDays(7), roommate, roommate);
        jdbc.update("INSERT IGNORE INTO repair_order(order_no,client_request_id,student_user_id,room_id,title,description,category,status,created_at,created_by,updated_at,updated_by,version) " +
                "VALUES('BX-DEMO-0001','demo-repair-0001',?,?,'洗手池漏水','洗手池下方管道持续滴水','PLUMBING','PENDING',CURRENT_TIMESTAMP(3),?,CURRENT_TIMESTAMP(3),?,0)",
                roommate, room, roommate, roommate);
        jdbc.update("INSERT IGNORE INTO visitor_application(request_no,client_request_id,student_user_id,building_id,visitor_name,visitor_phone,visit_time,purpose,status,created_at,created_by,updated_at,updated_by,version) " +
                "VALUES('FK-DEMO-0001','demo-visitor-0001',?,?,'李家长','139****0001',?,'探望学生','PENDING',CURRENT_TIMESTAMP(3),?,CURRENT_TIMESTAMP(3),?,0)",
                roommate, building, LocalDateTime.now().plusDays(2), roommate, roommate);
        jdbc.update("INSERT INTO announcement(title,content,scope_type,building_id,status,publisher_user_id,published_at,action_note,created_at,created_by,updated_at,updated_by,version) " +
                "SELECT '新学期住宿办理通知','请同学们按申请结果和规定时间办理入住。','ALL',NULL,'PUBLISHED',?,CURRENT_TIMESTAMP(3),'演示公告',CURRENT_TIMESTAMP(3),?,CURRENT_TIMESTAMP(3),?,0 WHERE NOT EXISTS(SELECT 1 FROM announcement WHERE title='新学期住宿办理通知')",
                admin, admin, admin);
        jdbc.update("INSERT IGNORE INTO fee_bill(bill_no,student_user_id,building_id,bill_type,billing_period,amount,due_date,status,created_at,created_by,updated_at,updated_by,version) " +
                "VALUES('ZD-DEMO-0001',?,?,'ACCOMMODATION','2026-2027学年',1200.00,?,'UNPAID',CURRENT_TIMESTAMP(3),?,CURRENT_TIMESTAMP(3),?,0)",
                student, building, LocalDate.now().plusMonths(1), admin, admin);
        jdbc.update("INSERT IGNORE INTO utility_reading(building_id,meter_code,utility_type,reading_date,previous_value,current_value,usage_value,estimated_cost,reader_user_id,created_at,created_by,updated_at,updated_by,version) " +
                "VALUES(?, 'B01-E-MAIN','ELECTRICITY',?,10000.000,10285.500,285.500,171.30,?,CURRENT_TIMESTAMP(3),?,CURRENT_TIMESTAMP(3),?,0)",
                building, LocalDate.now(), manager, manager, manager);
        Long reading = jdbc.queryForObject("SELECT id FROM utility_reading WHERE meter_code='B01-E-MAIN' AND utility_type='ELECTRICITY' AND reading_date=?", Long.class, LocalDate.now());
        jdbc.update("INSERT IGNORE INTO utility_alert(event_no,reading_id,building_id,utility_type,severity,title,description,status,created_at,created_by,updated_at,updated_by,version) " +
                "VALUES('GJ-DEMO-0001',?,?,'ELECTRICITY','HIGH','用电量异常升高','较上期用量显著升高，请核查公共区域设备。','OPEN',CURRENT_TIMESTAMP(3),?,CURRENT_TIMESTAMP(3),?,0)",
                reading, building, manager, manager);
        jdbc.update("INSERT INTO operation_audit_log(operator_user_id,operator_roles,action_code,resource_type,resource_id,result,summary,client_ip,trace_id,created_at) " +
                "SELECT ?,'ADMIN','DEMO_DATA_INITIALIZED','SYSTEM',NULL,'SUCCESS','开发环境答辩数据已就绪','127.0.0.1','demo-initializer',CURRENT_TIMESTAMP(3) WHERE NOT EXISTS(SELECT 1 FROM operation_audit_log WHERE action_code='DEMO_DATA_INITIALIZED')", admin);
    }

    private long ensureUser(String username, String password, String displayName, String phone) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM sys_user WHERE username=?", Integer.class, username);
        if (count != null && count == 0) {
            jdbc.update("INSERT INTO sys_user(username,password_hash,display_name,phone,enabled,must_change_password,security_version,created_at,updated_at,version,deleted) VALUES(?,?,?,?,1,1,1,CURRENT_TIMESTAMP(3),CURRENT_TIMESTAMP(3),0,0)",
                    username, encoder.encode(password), displayName, phone);
        }
        return id("SELECT id FROM sys_user WHERE username=?", username);
    }

    private void grant(long userId, String roleCode) {
        jdbc.update("INSERT IGNORE INTO sys_user_role(user_id,role_id,created_at) SELECT ?,id,CURRENT_TIMESTAMP(3) FROM sys_role WHERE code=?", userId, roleCode);
    }

    private void ensureRoom(long buildingId, String roomNo, int floor, long admin) {
        jdbc.update("INSERT IGNORE INTO dorm_room(building_id,room_no,floor_no,room_type,capacity,facilities,enabled,created_at,created_by,updated_at,updated_by,version,deleted) VALUES(?,?,?,'FOUR_PERSON',4,'独立卫浴、空调、书桌',1,CURRENT_TIMESTAMP(3),?,CURRENT_TIMESTAMP(3),?,0,0)",
                buildingId, roomNo, floor, admin, admin);
    }

    private void ensureBed(long roomId, String bedNo, long admin) {
        jdbc.update("INSERT IGNORE INTO dorm_bed(room_id,bed_no,status,created_at,created_by,updated_at,updated_by,version,deleted) VALUES(?,?,'AVAILABLE',CURRENT_TIMESTAMP(3),?,CURRENT_TIMESTAMP(3),?,0,0)", roomId, bedNo, admin, admin);
    }

    private long id(String sql, Object... args) { return jdbc.queryForObject(sql, Long.class, args); }
    private void requirePassword(String name, String value) {
        if (value == null || value.length() < 10) throw new IllegalStateException(name + " must contain at least 10 characters when demo data is enabled");
    }
}
