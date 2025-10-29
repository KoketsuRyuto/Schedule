package com.hubell.schedule.service.implement;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.hubell.schedule.entity.Holiday;
import com.hubell.schedule.repository.HolidayRepository;
import com.hubell.schedule.service.HolidayService;
import com.hubell.schedule.session.UserSession;

@Service
@Transactional(isolation = Isolation.READ_UNCOMMITTED,timeout=10)
public class HolidayServiceImpl implements HolidayService {
	
	/**
	 * 年月日形式に変換
	 */
	public final static DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

	@Autowired
	HolidayRepository repository;
	
	@Autowired
	UserSession session;
	
	@Override
	public Iterable<Holiday> selectAll() {
		return repository.findAll();
	}

	@Override
	public Holiday selectById(String id) {
		Optional<Holiday> optional =  repository.findById(id);
		if (optional.isEmpty()) {
			return null;
		}
		return optional.get();
	}

	@Override
	public List<String> selectByBetween(LocalDate from, LocalDate to) {
		Iterable<Holiday> entitys = repository.selectByBetween(from.format(FORMATTER), to.format(FORMATTER));
		// Listに詰め替え
		List<String> returnValue = new ArrayList<String>();
		entitys.forEach(entity -> returnValue.add(entity.getDayOff()));
		return returnValue;
	}

	@Override
	public void insert(Holiday entity) {
		entity.setCreatedBy(session.getId());
		entity.setUpdatedBy(session.getId());
        LocalDateTime now = LocalDateTime.now(); 
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        repository.insertHolidays(entity.getDayOff(),
                entity.getCreatedBy(),
                entity.getCreatedAt(),
                entity.getUpdatedBy(),
                entity.getUpdatedAt());
	}

	@Override
	public void deleteInsert(String[] values, LocalDate from, LocalDate to) {
		repository.deleteByBetween(from.format(FORMATTER), to.format(FORMATTER));
		if (values != null && values.length > 0) {
			for (String value : values) {
				Holiday entity = new Holiday();
				entity.setDayOff(value);
				entity.setCreatedBy(session.getId());
				entity.setUpdatedBy(session.getId());
		        LocalDateTime now = LocalDateTime.now(); 
		        entity.setCreatedAt(now);
		        entity.setUpdatedAt(now);
		        repository.insertHolidays(entity.getDayOff(),
		                entity.getCreatedBy(),
		                entity.getCreatedAt(),
		                entity.getUpdatedBy(),
		                entity.getUpdatedAt());
			}
		}
		
	}

	@Override
	public void delete(String id) {
		repository.deleteById(id);
	}

	@Override
	public void deleteByBetween(LocalDate from, LocalDate to) {
		repository.deleteByBetween(from.format(FORMATTER), to.format(FORMATTER));
	}

}
