package com.hubell.schedule.repository;

import java.time.LocalDateTime;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import com.hubell.schedule.entity.Holiday;

public interface HolidayRepository extends CrudRepository<Holiday, String> {
	// 範囲取得
	@Query("SELECT * FROM t_holiday WHERE day_off >= :from AND day_off <= :to")
	Iterable<Holiday> selectByBetween(@Param("from") String from, @Param("to") String to);
	// 範囲削除
	@Modifying
	@Query("DELETE FROM t_holiday WHERE day_off >= :from AND day_off <= :to")
	void deleteByBetween(@Param("from") String from, @Param("to") String to);
	
	// 休日登録
	@Modifying
	@Query("INSERT INTO t_holiday (day_off, created_by, created_at, updated_by, updated_at)"
			+ " VALUES (:day_off, :created_by, :created_at, :updated_by, :updated_at)")
	void insertHolidays(@Param("day_off") String dayOff,
			            @Param("created_by") int createdBy,
			            @Param("created_at") LocalDateTime createdAt,
			            @Param("updated_by") int updatedBy,
			            @Param("updated_at") LocalDateTime updatedAt);
}
