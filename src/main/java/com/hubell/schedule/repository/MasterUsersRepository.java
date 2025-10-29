package com.hubell.schedule.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import com.hubell.schedule.entity.MasterUsers;

/**
 * ユーザマスタテーブルRepositoryImpl
 */
public interface MasterUsersRepository extends CrudRepository<MasterUsers, Integer> {
	// 社員番号を使用して１件取得
	@Query("SELECT * FROM m_users WHERE number = :number")
	Optional<MasterUsers> selectByNumber(@Param("number") String number);
	
	@Query("SELECT id, last_name, first_name FROM m_users WHERE id != :sessionId AND show_type = :showType")
	List<MasterUsers> findActiveUsers(@Param("sessionId") Integer sessionId, @Param("showType") String showType);
	
	@Query("SELECT * FROM m_users WHERE id != :sessionId")
	List<MasterUsers> findUsers(@Param("sessionId") Integer sessionId);
	
	@Query("SELECT id, last_name, first_name FROM m_users WHERE show_type = :showType")
	List<MasterUsers> findActAll(@Param("showType") String showType);
}
