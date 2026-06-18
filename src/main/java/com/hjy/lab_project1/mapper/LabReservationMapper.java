package com.hjy.lab_project1.mapper;

import com.hjy.lab_project1.dto.ReservationQueryDTO;
import com.hjy.lab_project1.entity.LabReservationNew;
import com.hjy.lab_project1.vo.ReservationRemindVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Mapper
public interface LabReservationMapper {

    // ========== LabReservationNew 相关方法 ==========
    int insertNew(LabReservationNew reservation);
    int updateNewById(LabReservationNew reservation);

    /**
     * 【新增】审核专用更新方法
     * 直接更新审核结果，不通过动态<set>，确保所有审核字段都被更新
     */
    int updateReviewResult(@Param("reservationId") Long reservationId,
                           @Param("status") String status,
                           @Param("reviewRemark") String reviewRemark,
                           @Param("reviewerId") Long reviewerId,
                           @Param("reviewerName") String reviewerName,
                           @Param("reviewTime") java.time.LocalDateTime reviewTime);

    LabReservationNew selectNewById(Long id);
    List<LabReservationNew> selectNewList(ReservationQueryDTO query);
    Long selectNewCount(ReservationQueryDTO query);
    int updateStatusNew(@Param("reservationId") Long reservationId, @Param("status") String status);
    List<ReservationRemindVO> selectTodayReminders(@Param("userId") Long userId);
    List<LabReservationNew> selectConflictReservations(@Param("labId") Long labId, @Param("date") LocalDate date);

    // ========== 新增统计方法 ==========

    @Select("SELECT COUNT(*) FROM lab_reservation_new WHERE lab_id = #{labId} AND reservation_date = #{date}")
    Integer countTodayReservations(@Param("labId") Long labId, @Param("date") LocalDate date);

    @Select("SELECT IFNULL(SUM(people_count), 0) FROM lab_reservation_new " +
            "WHERE lab_id = #{labId} AND reservation_date = #{date} AND status = 'APPROVED' " +
            "AND start_time <= #{now} AND end_time >= #{now}")
    Integer countCurrentPeople(@Param("labId") Long labId, @Param("date") LocalDate date, @Param("now") LocalTime now);

    @Select("SELECT IFNULL(SUM(duration_hours), 0) FROM lab_reservation_new " +
            "WHERE lab_id = #{labId} AND reservation_date BETWEEN #{startDate} AND #{endDate} " +
            "AND status IN ('APPROVED', 'COMPLETED')")
    Double sumUsedHours(@Param("labId") Long labId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Select("SELECT COUNT(*) FROM lab_reservation_new WHERE status = 'PENDING'")
    Long countPending();

    @Select("SELECT EXISTS(SELECT 1 FROM lab_reservation_new " +
            "WHERE lab_id = #{labId} AND reservation_date = #{date} AND status = 'APPROVED' " +
            "AND start_time <= #{now} AND end_time >= #{now})")
    Boolean isLabInUseNow(@Param("labId") Long labId, @Param("date") LocalDate date, @Param("now") LocalTime now);

    // ========== 旧版 LabReservation 方法（如不再需要可删除）==========
    List<com.hjy.lab_project1.entity.LabReservation> selectAll();
    com.hjy.lab_project1.entity.LabReservation selectById(Long id);
    List<com.hjy.lab_project1.entity.LabReservation> selectByUserId(Long userId);
    List<com.hjy.lab_project1.entity.LabReservation> selectByLabId(Long labId);
    List<com.hjy.lab_project1.entity.LabReservation> selectByStatus(@Param("status") String status);
    int insert(com.hjy.lab_project1.entity.LabReservation reservation);
    int updateById(com.hjy.lab_project1.entity.LabReservation reservation);
    int deleteById(Long id);
    int updateStatus(@Param("id") Long id, @Param("status") String status);
}