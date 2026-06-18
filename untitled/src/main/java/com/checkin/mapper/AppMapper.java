package com.checkin.mapper;

import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 系统业务 Mapper。
 *
 * <p>该接口集中声明课程可视化签到系统的主要 SQL。为了让 Swing 表格可以快速展示查询结果，
 * 多数查询直接返回 List&lt;Map&lt;String,Object&gt;&gt;，Map 的 key 使用中文列名，JTable 会直接显示这些列名。</p>
 */
@Mapper
public interface AppMapper {
    /** 查询学生可见课程，并通过 LEFT JOIN 判断该学生是否已选课。 */
    @Select("SELECT c.Cno AS 课程号,c.Cname AS 课程名,c.Cpno AS 先修课,c.Ccredit AS 学分,IF(sc.Sno IS NULL,'否','是') AS 已选 FROM course c LEFT JOIN sc ON c.Cno=sc.Cno AND sc.Sno=#{sno} ORDER BY c.Cno")
    List<Map<String, Object>> studentCourses(String sno);

    /** 学生选课：INSERT IGNORE 用于忽略重复选课。 */
    @Insert("INSERT IGNORE INTO sc(Sno,Cno,Grade,CheckinScore) VALUES(#{sno},#{cno},NULL,0)")
    int enroll(@Param("sno") String sno, @Param("cno") String cno);

    /** 查询学生已选课程的排课和签到记录。 */
    @Select("SELECT ts.SessionId AS 排课ID,c.Cname AS 课程,CONCAT(cr.Building,cr.RoomNo) AS 教室,ts.StartTime AS 开始时间,ts.EndTime AS 结束时间,r.SeatRow AS 座位行,r.SeatCol AS 座位列,r.Status AS 状态,r.CheckinTime AS 签到时间 FROM teaching_session ts JOIN course c ON ts.Cno=c.Cno JOIN classroom cr ON ts.RoomId=cr.RoomId LEFT JOIN checkin_record r ON r.SessionId=ts.SessionId AND r.Sno=#{sno} JOIN sc ON sc.Cno=ts.Cno AND sc.Sno=#{sno} ORDER BY ts.StartTime DESC")
    List<Map<String, Object>> studentRecords(String sno);

    /** 统计学生个人签到情况和平均签到分。 */
    @Select("SELECT COUNT(*) AS 总次数,SUM(Status=1) AS 正常,SUM(Status=2) AS 迟到,SUM(Status=0) AS 缺勤,ROUND(AVG(CASE WHEN Status=1 THEN 100 WHEN Status=2 THEN 80 WHEN Status IN (4,5) THEN 60 ELSE 0 END),2) AS 平均签到分 FROM checkin_record WHERE Sno=#{sno}")
    List<Map<String, Object>> studentStats(String sno);

    /** 查询排课列表，并关联课程、教室和教师姓名。 */
    @Select("SELECT ts.SessionId AS 排课ID,c.Cno AS 课程号,c.Cname AS 课程,cr.RoomId AS 教室ID,CONCAT(cr.Building,cr.RoomNo) AS 教室,ts.StartTime AS 开始时间,ts.EndTime AS 结束时间 FROM teaching_session ts JOIN course c ON ts.Cno=c.Cno JOIN classroom cr ON ts.RoomId=cr.RoomId WHERE ts.Cno IN (SELECT Cno FROM sc WHERE Sno=#{sno}) ORDER BY ts.StartTime DESC")
    List<Map<String, Object>> sessionsForStudent(String sno);

    @Select("SELECT r.RecordId AS 记录ID,r.Sno AS 学号,s.Sname AS 姓名,r.SeatRow AS 座位行,r.SeatCol AS 座位列,r.Status AS 状态,r.CheckinTime AS 签到时间 FROM checkin_record r JOIN student s ON r.Sno=s.Sno WHERE r.SessionId=#{sessionId}")
    List<Map<String, Object>> recordsBySession(int sessionId);

    @Select("SELECT LayoutRows FROM classroom cr JOIN teaching_session ts ON cr.RoomId=ts.RoomId WHERE ts.SessionId=#{sessionId}")
    int layoutRows(int sessionId);

    @Select("SELECT LayoutCols FROM classroom cr JOIN teaching_session ts ON cr.RoomId=ts.RoomId WHERE ts.SessionId=#{sessionId}")
    int layoutCols(int sessionId);

    /** 插入签到记录，座位行列来自学生点击的可视化座位。 */
    @Insert("INSERT INTO checkin_record(SessionId,Sno,SeatRow,SeatCol,IpAddress,Status) VALUES(#{sessionId},#{sno},#{row},#{col},'127.0.0.1',1)")
    int checkin(@Param("sessionId") int sessionId, @Param("sno") String sno, @Param("row") int row, @Param("col") int col);

    /** 查询课程列表，供学生选课和教师课程管理使用。 */
    @Select("SELECT Cno AS 课程号,Cname AS 课程名,Cpno AS 先修课,Ccredit AS 学分 FROM course ORDER BY Cno")
    List<Map<String, Object>> courses();

    @Insert("INSERT INTO course(Cno,Cname,Cpno,Ccredit) VALUES(#{cno},#{name},#{cpno},#{credit})")
    int addCourse(@Param("cno") String cno, @Param("name") String name, @Param("cpno") String cpno, @Param("credit") BigDecimal credit);

    @Update("UPDATE course SET Cname=#{name},Cpno=#{cpno},Ccredit=#{credit} WHERE Cno=#{cno}")
    int updateCourse(@Param("cno") String cno, @Param("name") String name, @Param("cpno") String cpno, @Param("credit") BigDecimal credit);

    @Delete("DELETE FROM course WHERE Cno=#{cno}")
    int deleteCourse(String cno);

    /** 查询教室列表，供排课和管理员教室管理使用。 */
    @Select("SELECT RoomId AS 教室ID,Building AS 教学楼,RoomNo AS 教室,LayoutRows AS 行数,LayoutCols AS 列数 FROM classroom ORDER BY Building,RoomNo")
    List<Map<String, Object>> classrooms();

    @Insert("INSERT INTO classroom(Building,RoomNo,LayoutRows,LayoutCols) VALUES(#{building},#{roomNo},#{rows},#{cols})")
    int addClassroom(@Param("building") String building, @Param("roomNo") String roomNo, @Param("rows") int rows, @Param("cols") int cols);

    @Update("UPDATE classroom SET Building=#{building},RoomNo=#{roomNo},LayoutRows=#{rows},LayoutCols=#{cols} WHERE RoomId=#{roomId}")
    int updateClassroom(@Param("roomId") int roomId, @Param("building") String building, @Param("roomNo") String roomNo, @Param("rows") int rows, @Param("cols") int cols);

    @Delete("DELETE FROM classroom WHERE RoomId=#{roomId}")
    int deleteClassroom(int roomId);

    @Select("SELECT ts.SessionId AS 排课ID,c.Cno AS 课程号,c.Cname AS 课程,cr.RoomId AS 教室ID,CONCAT(cr.Building,cr.RoomNo) AS 教室,ts.TeacherId AS 教师ID,u.Name AS 教师,ts.StartTime AS 开始时间,ts.EndTime AS 结束时间 FROM teaching_session ts JOIN course c ON ts.Cno=c.Cno JOIN classroom cr ON ts.RoomId=cr.RoomId JOIN user u ON ts.TeacherId=u.UserId ORDER BY ts.StartTime DESC")
    List<Map<String, Object>> sessions();

    @Insert("INSERT INTO teaching_session(Cno,RoomId,TeacherId,StartTime,EndTime) VALUES(#{cno},#{roomId},#{teacherId},#{start},#{end})")
    int addSession(@Param("cno") String cno, @Param("roomId") int roomId, @Param("teacherId") int teacherId, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Update("UPDATE teaching_session SET Cno=#{cno},RoomId=#{roomId},TeacherId=#{teacherId},StartTime=#{start},EndTime=#{end} WHERE SessionId=#{sessionId}")
    int updateSession(@Param("sessionId") int sessionId, @Param("cno") String cno, @Param("roomId") int roomId, @Param("teacherId") int teacherId, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Delete("DELETE FROM teaching_session WHERE SessionId=#{sessionId}")
    int deleteSession(int sessionId);

    /** 教师修改签到状态。 */
    @Update("UPDATE checkin_record SET Status=#{status} WHERE RecordId=#{recordId}")
    int updateStatus(@Param("recordId") int recordId, @Param("status") int status);

    /** 查询用户列表，供管理员维护用户。 */
    @Select("SELECT u.UserId AS 用户ID,u.Username AS 用户名,u.Role AS 角色,u.Name AS 姓名,u.RefId AS 关联ID FROM user u ORDER BY u.UserId")
    List<Map<String, Object>> users();

    @Insert("INSERT INTO user(Username,Password,Role,Name,RefId) VALUES(#{username},#{password},#{role},#{name},#{refId})")
    int addUser(@Param("username") String username, @Param("password") String password, @Param("role") int role, @Param("name") String name, @Param("refId") String refId);

    @Update("UPDATE user SET Username=#{username},Role=#{role},Name=#{name},RefId=#{refId} WHERE UserId=#{userId}")
    int updateUser(@Param("userId") int userId, @Param("username") String username, @Param("role") int role, @Param("name") String name, @Param("refId") String refId);

    @Delete("DELETE FROM user WHERE UserId=#{userId}")
    int deleteUser(int userId);

    /**
     * 新增或更新学生基础信息。
     *
     * <p>管理员新增学生用户时，不能只写 user 表；选课表 sc.Sno 外键指向 student.Sno。
     * 因此学生账号必须同步写入 student 表，否则该用户能登录但无法选课。</p>
     */
    @Insert("INSERT INTO student(Sno,Sname,Ssex,Sage,Sdept) VALUES(#{sno},#{name},NULL,NULL,'未分配') ON DUPLICATE KEY UPDATE Sname=#{name}")
    int upsertStudent(@Param("sno") String sno, @Param("name") String name);

    /** 汇总系统关键数据量。 */
    @Select("SELECT '用户数' AS 指标,COUNT(*) AS 数值 FROM user UNION ALL SELECT '课程数',COUNT(*) FROM course UNION ALL SELECT '教室数',COUNT(*) FROM classroom UNION ALL SELECT '排课数',COUNT(*) FROM teaching_session UNION ALL SELECT '签到记录数',COUNT(*) FROM checkin_record")
    List<Map<String, Object>> systemStats();

    /** 按课程统计签到记录数和平均签到分。 */
    @Select("SELECT c.Cname AS 课程,COUNT(r.RecordId) AS 签到次数,ROUND(AVG(CASE WHEN r.Status=1 THEN 100 WHEN r.Status=2 THEN 80 WHEN r.Status IN (4,5) THEN 60 ELSE 0 END),2) AS 平均签到分 FROM course c JOIN teaching_session ts ON c.Cno=ts.Cno LEFT JOIN checkin_record r ON ts.SessionId=r.SessionId GROUP BY c.Cno,c.Cname")
    List<Map<String, Object>> courseCheckinStats();
}