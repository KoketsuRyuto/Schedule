package com.hubell.schedule.service;

import java.time.LocalDate;
import java.util.List;

import com.hubell.schedule.entity.Holiday;

public interface HolidayService {

	// 全件取得
	Iterable<Holiday> selectAll();
	// 主キーを使用して１件取得
	Holiday selectById(String id);
	// 範囲取得
	List<String> selectByBetween(LocalDate from, LocalDate to);
	// 登録
	void insert(Holiday entity);
	// 削除登録
	void deleteInsert(String[] values, LocalDate from, LocalDate to);
	// 削除
	void delete(String id);
	// 対象範囲削除
	void deleteByBetween(LocalDate from, LocalDate to);
	
}
