package com.hubell.schedule.service;

import java.time.LocalDate;
import java.util.List;

import com.hubell.schedule.entity.Schedule;

public interface ScheduleService {

	Iterable<Schedule> selectAll();
	
	Schedule selectById(Integer id);
	
	// ユーザーに紐づく１カ月のスケジュールを取得
	List<Schedule> selectSchedule(LocalDate from, LocalDate to, List<Integer> userIds, boolean sessionFlg);
	
	// ユーザーに紐づく１カ月のスケジュールを取得
	List<Schedule> selectScheduleAll(LocalDate from, LocalDate to, List<Integer> userIds, boolean sessionFlg); 
	
	// チェックボックスのユーザに紐づくスケジュールを取得
	List<Schedule> selectUserSchedule(LocalDate from, LocalDate to, Integer userId);
	
	// チェックボックスのユーザに紐づくスケジュールを取得
	List<Schedule> selectUserTodo(LocalDate from, LocalDate to, List<Integer> userIds);
	
	void insert(Schedule entity);
	void update(Schedule entity);
//	void logicalDelete(Integer id, Date updatedAt);
	void delete(Integer id);
}
