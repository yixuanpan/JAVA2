package com.checkin.service;

import com.checkin.mapper.AppMapper;
import com.checkin.security.PasswordEncoder;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 系统业务服务门面。
 *
 * <p>DashboardFrame 不直接访问 Mapper，而是通过该服务完成学生、教师、管理员功能。
 * 这样可以把事务、密码加密、异常转换等业务规则放在服务层，界面层只负责展示和收集输入。</p>
 */
@Service
public class AppService {
    /** 聚合课程、排课、签到、用户、教室等业务 SQL 的 Mapper。 */
    private final AppMapper mapper;
    /** 管理员新增用户时用于加密初始密码。 */
    private final PasswordEncoder passwordEncoder;

    public AppService(AppMapper mapper, PasswordEncoder passwordEncoder) {
        this.mapper = mapper;
        this.passwordEncoder = passwordEncoder;
    }

    /** 查询学生可选课程以及是否已经选课。 */
    public List<Map<String, Object>> studentCourses(String sno) { return mapper.studentCourses(sno); }
    /** 为学生选课；数据库使用 INSERT IGNORE 避免重复选课报错。 */
    public void enroll(String sno, String cno) { mapper.enroll(sno, cno); }
    /** 查询学生已选课程对应的签到记录。 */
    public List<Map<String, Object>> studentRecords(String sno) { return mapper.studentRecords(sno); }
    /** 汇总学生个人签到次数、正常/迟到/缺勤数量和平均签到分。 */
    public List<Map<String, Object>> studentStats(String sno) { return mapper.studentStats(sno); }
    public List<Map<String, Object>> sessionsForStudent(String sno) { return mapper.sessionsForStudent(sno); }
    public List<Map<String, Object>> recordsBySession(int sessionId) { return mapper.recordsBySession(sessionId); }
    public int layoutRows(int sessionId) { return mapper.layoutRows(sessionId); }
    public int layoutCols(int sessionId) { return mapper.layoutCols(sessionId); }

    /**
     * 学生按座位签到。
     *
     * <p>签到记录表对“同一次排课同一座位”和“同一次排课同一学生”都设置了唯一约束，
     * 因此这里捕获 DuplicateKeyException，并转换成用户能看懂的提示。</p>
     */
    @Transactional
    public void checkin(int sessionId, String sno, int row, int col) {
        try {
            mapper.checkin(sessionId, sno, row, col);
        } catch (DuplicateKeyException ex) {
            throw new IllegalStateException("该课程已签到，或座位已被占用");
        }
    }

    /** 查询全部课程，供教师课程管理和学生选课使用。 */
    public List<Map<String, Object>> courses() { return mapper.courses(); }
    /** 新增课程。 */
    public void addCourse(String cno, String name, String cpno, BigDecimal credit) { mapper.addCourse(cno, name, cpno, credit); }
    /** 修改课程。 */
    public void updateCourse(String cno, String name, String cpno, BigDecimal credit) { mapper.updateCourse(cno, name, cpno, credit); }
    /** 删除课程。 */
    public void deleteCourse(String cno) { mapper.deleteCourse(cno); }
    /** 查询全部教室，供排课和管理员教室管理使用。 */
    public List<Map<String, Object>> classrooms() { return mapper.classrooms(); }
    public void addClassroom(String building, String roomNo, int rows, int cols) { mapper.addClassroom(building, roomNo, rows, cols); }
    public void updateClassroom(int roomId, String building, String roomNo, int rows, int cols) { mapper.updateClassroom(roomId, building, roomNo, rows, cols); }
    public void deleteClassroom(int roomId) { mapper.deleteClassroom(roomId); }
    /** 查询全部排课，供教师排课管理和签到管理使用。 */
    public List<Map<String, Object>> sessions() { return mapper.sessions(); }
    public void addSession(String cno, int roomId, int teacherId, LocalDateTime start, LocalDateTime end) { mapper.addSession(cno, roomId, teacherId, start, end); }
    public void updateSession(int sessionId, String cno, int roomId, int teacherId, LocalDateTime start, LocalDateTime end) { mapper.updateSession(sessionId, cno, roomId, teacherId, start, end); }
    public void deleteSession(int sessionId) { mapper.deleteSession(sessionId); }
    /** 教师修改学生签到状态。 */
    public void updateStatus(int recordId, int status) { mapper.updateStatus(recordId, status); }
    /** 查询系统用户列表，供管理员用户管理使用。 */
    public List<Map<String, Object>> users() { return mapper.users(); }
    /**
     * 新增用户，并在入库前对初始密码进行 BCrypt 加密。
     *
     * <p>如果新增的是学生角色，则同步创建 student 表记录。这样学生登录后才能被 sc
     * 选课表的外键识别，避免“user 表有账号但 student 表无学号”导致无法选课。</p>
     */
    @Transactional
    public void addUser(String username, String rawPassword, int role, String name, String refId) {
        String normalizedRefId = normalizeStudentRefId(username, role, refId);
        mapper.addUser(username, passwordEncoder.encode(rawPassword), role, name, normalizedRefId);
        syncStudentIfNeeded(username, role, name, normalizedRefId);
    }

    /**
     * 修改用户基础信息。
     *
     * <p>当管理员把用户修改为学生角色，或修改学生姓名/关联学号时，同步维护 student 表，
     * 保证后续选课、签到统计等功能都能通过 student.Sno 找到学生。</p>
     */
    @Transactional
    public void updateUser(int userId, String username, int role, String name, String refId) {
        String normalizedRefId = normalizeStudentRefId(username, role, refId);
        mapper.updateUser(userId, username, role, name, normalizedRefId);
        syncStudentIfNeeded(username, role, name, normalizedRefId);
    }
    public void deleteUser(int userId) { mapper.deleteUser(userId); }

    /**
     * 规范化学生关联学号。
     *
     * <p>学生账号通常以学号作为用户名。如果管理员没有填写关联 ID，则默认使用用户名作为学号；
     * 非学生角色不强制生成关联 ID，保持原输入。</p>
     */
    private String normalizeStudentRefId(String username, int role, String refId) {
        if (role == 0 && (refId == null || refId.isBlank())) {
            return username;
        }
        return refId;
    }

    /**
     * 学生用户同步 student 表。
     *
     * <p>只有 role=0 的学生需要同步；教师和管理员没有 student.Sno，因此不写 student 表。</p>
     */
    private void syncStudentIfNeeded(String username, int role, String name, String refId) {
        if (role != 0) {
            return;
        }
        String sno = normalizeStudentRefId(username, role, refId);
        mapper.upsertStudent(sno, name);
    }
    /** 汇总用户、课程、教室、排课、签到记录等系统级数量。 */
    public List<Map<String, Object>> systemStats() { return mapper.systemStats(); }
    /** 按课程统计签到次数和平均签到分。 */
    public List<Map<String, Object>> courseCheckinStats() { return mapper.courseCheckinStats(); }
}