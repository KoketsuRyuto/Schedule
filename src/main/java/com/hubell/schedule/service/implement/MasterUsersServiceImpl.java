package com.hubell.schedule.service.implement;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.hubell.schedule.entity.MasterUsers;
import com.hubell.schedule.repository.MasterUsersRepository;
import com.hubell.schedule.service.MasterUsersService;
import com.hubell.schedule.session.UserSession;
import com.hubell.schedule.type.Show;

/**
 * MasterUsersサービス処理実装クラス
 */
@Service
@Transactional(isolation = Isolation.READ_UNCOMMITTED,timeout=10)
public class MasterUsersServiceImpl implements MasterUsersService {
	
	private final List<String> colors = Arrays.asList(
	        "red", "orange", "yellow", "lightGreen", "green",
	        "blue", "greenBlue", "gray", "purple", "pink"
	    );
	
    @Autowired
    MasterUsersRepository repository;
    
    @Autowired
	UserSession session;

    /**
     * 全件取得
     */
	@Override
	public Iterable<MasterUsers> selectAll() {
        return repository.findAll();
    }
	
	public List<MasterUsers> selectUsers() {
		return repository.findUsers(session.getId());
	}

	/**
	/**
	 * 主キーを使用して１件取得
	 */
	@Override
	public MasterUsers selectById(Integer id) {
		Optional<MasterUsers> optional = repository.findById(id);
		if (optional.isEmpty()) {
			return null;
		}
        return optional.get();
    }

	/**
	 * 社員番号を使用して１件取得
	 */
	@Override
	public MasterUsers selectByNumber(String number) {
		Optional<MasterUsers> optional = repository.selectByNumber(number);
		if (optional.isEmpty()) {
			return null;
		}
        return optional.get();
    }
	
	/*
	 * セッションID以外の有効なユーザーを取得
	 */
	@Override
	public List<MasterUsers> selectActiveUsers(Integer sessionId, boolean sessionFlg) {
	    List<MasterUsers> activeUsers = repository.findActAll(Show.VALID);
        Map<Integer, String> userColorMap = assignColorsToUsers(activeUsers);
        
        if (sessionFlg == true) {
        	activeUsers.removeIf(user -> sessionId.equals(user.getId()));
        }
        activeUsers.forEach(user -> user.setColor(userColorMap.get(user.getId())));
        
	    return activeUsers;
	}
	
	@Override
	public Map<Integer, String> usersColorMap() {
	    List<MasterUsers> activeUsers = repository.findActAll(Show.VALID);
	    Map<Integer, String> userColorMap = assignColorsToUsers(activeUsers);

	    return userColorMap;
	}
	
	private Map<Integer, String> assignColorsToUsers(List<MasterUsers> users) {
        Map<Integer, String> userColorMap = new HashMap<>();
        HashSet<String> assignedColors = new HashSet<>();
        users.forEach(user -> {
            int colorIndex = user.getId() % colors.size();
            String color = colors.get(colorIndex);
            while (assignedColors.contains(color)) {
                colorIndex = (colorIndex + 1) % colors.size();
                color = colors.get(colorIndex);
            }
            assignedColors.add(color);
            userColorMap.put(user.getId(), color);
        });
        return userColorMap;
    }


	/**
	 * 登録
	 */
	@Override
	public void insert(MasterUsers entity) {
        entity.setId(null);
        entity.setCreatedBy(session.getId());
        entity.setUpdatedBy(session.getId());
        LocalDateTime now = LocalDateTime.now(); 
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        repository.save(entity);
	}

	/**
	 * 更新
	 */
	@Override
	public void update(MasterUsers entity) {
        entity.setUpdatedBy(session.getId());
        entity.setUpdatedAt(LocalDateTime.now());
        repository.save(entity);
	}

	/**
	 * 削除
	 */
	@Override
	public void delete(Integer id) {
		repository.deleteById(id);
	}
}
