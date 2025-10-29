package com.hubell.schedule.service.implement;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hubell.schedule.entity.TypeMaster;
import com.hubell.schedule.repository.TypeMasterRepository;
import com.hubell.schedule.service.TypeMasterService;
import com.hubell.schedule.type.Show;

@Service
@Transactional
public class TypeMasterServiceImpl implements TypeMasterService {
	
	private final List<String> types = Arrays.asList("attendance", "home", "outing", "leave", "other");

    @Autowired
    TypeMasterRepository repository;

    /**
     * 全件取得
     */
	@Override
	public Iterable<TypeMaster> selectAll() {
        return repository.findAll();
    }

	/**
	 * グループＩＤを使用して取得
	 */
	@Override
	public Iterable<TypeMaster> selectByGroup(int groupId) {
        return repository.selectByGroup(groupId, Show.VALID);
    }
	
	public List<TypeMaster> selectScheduleType() {
		List<TypeMaster> scheduleType = repository.selectScheduleGroup(Show.VALID);
		
		scheduleType.forEach(type -> {
			int typeIndex = (Integer.parseInt(type.getTypeId()) - 1) % types.size();
			type.setType(types.get(typeIndex));
		});
		
		return scheduleType;
	}
	
	public Map<String, String> typesColor(){
		List<TypeMaster> scheduleTypes = repository.selectScheduleGroup(Show.VALID);
		Map<String, String> typeDetails = new LinkedHashMap<>();
		
		scheduleTypes.forEach(type -> {
			int typeIndex = (Integer.parseInt(type.getTypeId()) - 1) % types.size();
			String sType = types.get(typeIndex);
			typeDetails.put(type.getTypeId().toString(), sType);
		});

	    return typeDetails;
	}

}
