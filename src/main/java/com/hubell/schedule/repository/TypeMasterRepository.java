package com.hubell.schedule.repository;

import java.util.List;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import com.hubell.schedule.entity.TypeMaster;

public interface TypeMasterRepository extends CrudRepository<TypeMaster, Integer> {

	// グループＩＤを使用して取得
	@Query("SELECT * FROM m_type WHERE group_id = :groupId AND show_type = :showType")
	Iterable<TypeMaster> selectByGroup(@Param("groupId") int groupId, @Param("showType") String showType);
	
	@Query("SELECT * FROM m_type WHERE group_id = '3' AND show_type = :showType")
	List<TypeMaster> selectScheduleGroup(@Param("showType") String showType);
}
