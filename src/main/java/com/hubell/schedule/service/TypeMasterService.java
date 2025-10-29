package com.hubell.schedule.service;

import java.util.List;
import java.util.Map;

import com.hubell.schedule.entity.TypeMaster;

public interface TypeMasterService {
	// 全件取得
	Iterable<TypeMaster> selectAll();
	// グループＩＤを使用して１件取得
	Iterable<TypeMaster> selectByGroup(int groupId);
	
	List<TypeMaster> selectScheduleType();
	
	Map<String, String> typesColor();

}
