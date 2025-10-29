package com.hubell.schedule.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import com.hubell.schedule.entity.Schedule;

public interface ScheduleRepository extends CrudRepository<Schedule, Integer> {

	@Query("SELECT * FROM t_schedule WHERE id = :id")
	Optional<Schedule> selectById(@Param("id") Integer id);
	
	@Query("SELECT * FROM t_schedule WHERE date_from >= :startDate AND date_from <= :endDate AND show_type = '1'"
			+ " AND user_id IN (:sessionId, :userIds) AND todo_flg = '0' ORDER BY date_from, time_from, time_to")
    List<Schedule> findSchedules(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("sessionId") Integer sessionId,
            @Param("userIds") List<Integer> userIds);
	
	@Query("SELECT * FROM t_schedule WHERE date_from >= :startDate AND date_from <= :endDate AND show_type = '1'"
			+ " AND user_id IN (:sessionId, :userIds) ORDER BY date_from, time_from, time_to")
    List<Schedule> findAllSchedules(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("sessionId") Integer sessionId,
            @Param("userIds") List<Integer> userIds);
	
	@Query("SELECT * FROM t_schedule WHERE date_from >= :startDate AND date_from <= :endDate AND show_type = '1'"
			+ " AND user_id IN (:userId) ORDER BY date_from, time_from, time_to")
    List<Schedule> userSchedules(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("userId") Integer userId);
	
	@Query("SELECT * FROM t_schedule WHERE date_from >= :startDate AND date_from <= :endDate AND show_type = '1'"
			+ " AND user_id IN (:userId) AND todo_flg = '0' ORDER BY date_from, time_from, time_to")
    List<Schedule> usersSchedule(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("userId") List<Integer> userIds);
	
	@Query("SELECT * FROM t_schedule WHERE date_from >= :startDate AND date_from <= :endDate AND show_type = '1'"
			+ " AND user_id IN (:sessionId, :userIds) AND todo_flg = '1' ORDER BY date_from, time_from, time_to")
    List<Schedule> usersTodo(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("sessionId") Integer sessionId,
            @Param("userIds") List<Integer> userIds);
	
	@Query("SELECT * FROM t_schedule WHERE date_from >= :startDate AND date_from <= :endDate AND show_type = '1'"
			+ " AND user_id IN (:userIds) ORDER BY date_from, time_from, time_to")
    List<Schedule> otherSessionSchedule(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("userIds") List<Integer> userIds);
}
