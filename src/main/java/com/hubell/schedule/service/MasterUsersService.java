package com.hubell.schedule.service;

import java.util.List;
import java.util.Map;

import com.hubell.schedule.entity.MasterUsers;

/**
 * Usersサービス処理インターフェース
 */
public interface MasterUsersService {
	// 全件取得
	Iterable<MasterUsers> selectAll();
	// セッションユーザ以外取得
	List<MasterUsers> selectUsers();
	// 主キーを使用して１件取得
	MasterUsers selectById(Integer id);
	// 社員番号を使用して１件取得
	MasterUsers selectByNumber(String number);
	// 有効なユーザー情報を取得
	List<MasterUsers> selectActiveUsers(Integer sessionId, boolean sessionFlg);
	
	Map<Integer, String> usersColorMap();
	// 登録
	void insert(MasterUsers entity);
	// 更新
	void update(MasterUsers entity);
	// 削除
	void delete(Integer id);
}