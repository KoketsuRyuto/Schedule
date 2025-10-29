package com.hubell.schedule.service.implement;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hubell.schedule.entity.Schedule;
import com.hubell.schedule.repository.ScheduleRepository;
import com.hubell.schedule.service.ScheduleService;
import com.hubell.schedule.session.UserSession;

@Service
@Transactional
public class ScheduleServiceImpl implements ScheduleService {

	@Autowired
	ScheduleRepository repository;
	
	@Autowired
	UserSession session;
	
	@Override
	public Iterable<Schedule> selectAll() {
		return repository.findAll();
	}

	@Override
	public Schedule selectById(Integer id) {
		Optional<Schedule> optional =  repository.findById(id);
		if (optional.isEmpty()) {
			return null;
		}
		return optional.get();
	}
	
	@Override
	public List<Schedule> selectSchedule(LocalDate from, LocalDate to, List<Integer> userIds, boolean sessionFlg) {
		if (sessionFlg) {
			return repository.usersSchedule(from, to, userIds);
		}
		return repository.findSchedules(from, to, session.getId(), userIds);
	}
	
	@Override
	public List<Schedule> selectScheduleAll(LocalDate from, LocalDate to, List<Integer> userIds, boolean sessionFlg) {
		if (sessionFlg) {
			return repository.otherSessionSchedule(from, to, userIds);
		}
		return repository.findAllSchedules(from, to, session.getId(), userIds);
	}
	
	@Override
	public List<Schedule> selectUserSchedule(LocalDate from, LocalDate to, Integer userId) {
		return repository.userSchedules(from, to, userId);
	}
	
	@Override
	public List<Schedule> selectUserTodo(LocalDate from, LocalDate to, List<Integer> userIds) {
		return repository.usersTodo(from, to, session.getId(), userIds);
	}

	@Override
	public void insert(Schedule entity) {
		entity.setId(null);
		entity.setCreatedBy(session.getId());
		entity.setUpdatedBy(session.getId());
        LocalDateTime now = LocalDateTime.now(); 
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
		repository.save(entity);
	}

	@Override
	public void update(Schedule entity) {
		entity.setUpdatedBy(session.getId());
		entity.setUpdatedAt(LocalDateTime.now());
		repository.save(entity);
	}

	@Override
	public void delete(Integer id) {
		repository.deleteById(id);
	}

}
