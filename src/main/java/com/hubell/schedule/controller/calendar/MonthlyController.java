package com.hubell.schedule.controller.calendar;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import com.hubell.schedule.dto.ScheduleDto;
import com.hubell.schedule.entity.Schedule;
import com.hubell.schedule.service.HolidayService;
import com.hubell.schedule.service.MasterUsersService;
import com.hubell.schedule.service.ScheduleService;
import com.hubell.schedule.session.UserSession;

import jakarta.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("calendar/monthly")
public class MonthlyController {
	
	// クラスレベルの定数
	private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy年MM月");
	private static final String calendarType = "MONTHLY";
	
	@Autowired
	CommonCalendarController common;
	
	@Autowired
	UserSession userSession;
	
	@Autowired
	ScheduleService scheduleService;
	
	@Autowired
	MasterUsersService userService;
	
	@Autowired
	HolidayService holidayService;
	
	@Autowired
	HttpServletRequest request;
	
	/**
	 * 月間カレンダー画面表示処理
	 * @param date2
	 * @param selectedUserIds
	 * @param direction
	 * @param model
	 * @return
	 */
	@RequestMapping(value="", method= {RequestMethod.GET, RequestMethod.POST})
	public String showMonthlyCalendar(@RequestParam(value="date2", required=false) LocalDate date2,
			@RequestParam(value="selectedUserIds", required=false) List<Integer> userIds,
			@RequestParam(value="todoFlg", required=false) boolean todoFlg,
			@RequestParam(value="direction", required=false) String direction, Model model) {
		
		if (userSession.getId() == null) {
		    return "logout";
		}
		
		// directionが指定されている場合、日付を調整
	    LocalDate baseDate = Optional.ofNullable(direction)
	                                     .map(dir -> common.adjustDate(date2, dir))
	                                     .orElseGet(() -> common.getBaseDate(date2));
	    LocalDate startDate = common.calculateStartOfMonth(baseDate);
		LocalDate endDate = common.calculateEndOfMonth(baseDate);
	    
		List<Schedule> schedules;
        if (todoFlg) {
            schedules = scheduleService.selectScheduleAll(startDate, endDate, userIds, false);
        } else {
            schedules = scheduleService.selectSchedule(startDate, endDate, userIds, false);
        }
        
		List<String> holidays = holidayService.selectByBetween(startDate, endDate);
	    List<List<Map<String, Object>>> monthly = common.getCalendar(startDate, endDate, baseDate, common.createScheduleMap(schedules), holidays, calendarType);

	    model.addAttribute("users", userService.selectActiveUsers(userSession.getId(), true))
	        .addAttribute("selectedUserIds", userIds != null ? userIds : new ArrayList<>())
		    .addAttribute("todoChecked", todoFlg)
	        .addAttribute("mainMonth", baseDate.format(MONTH_FORMATTER))
	        .addAttribute("subMonth", baseDate.format(MONTH_FORMATTER))
	        .addAttribute("mainCalendar", monthly)
	        .addAttribute("subCalendar", common.getSubCalendar(baseDate))
	        .addAttribute("date2", baseDate.withDayOfMonth(1))
	        .addAttribute("date1", baseDate.withDayOfMonth(1))
	        .addAttribute("weekDays", common.getJapaneseWeekDays())
	        .addAttribute("currentUrl", request.getRequestURI())
	        .addAttribute("userSession", userSession);
		
		return "calendar/monthly";
	}
	
	/**
	 * ユーザチェックボックス変更イベント
	 * @param userId
	 * @param date
	 * @return
	 */
	@PostMapping("user")
	public ResponseEntity<List<Map<String, Object>>> getUserInfo(@RequestBody ScheduleDto request) {
		LocalDate baseDate = common.getBaseDate(request.getDate());
	    LocalDate startDate = common.calculateStartOfMonth(baseDate);
		LocalDate endDate = common.calculateEndOfMonth(baseDate);
		List<Schedule> data = scheduleService.selectUserSchedule(startDate, endDate, request.getUserId());
		
		List<Map<String, Object>> response = common.transformSchedules(data);
		
		return ResponseEntity.ok(response);
	}
	
	@PostMapping("todo")
	public ResponseEntity<List<Map<String, Object>>> getTodoInfo(@RequestBody ScheduleDto request) {
		LocalDate baseDate = common.getBaseDate(request.getDate());
	    LocalDate startDate = common.calculateStartOfMonth(baseDate);
		LocalDate endDate = common.calculateEndOfMonth(baseDate);
		List<Integer> userIds = request.getUserIds();
	    if (userIds != null && userIds.isEmpty()) {
	        userIds = null;
	    }
		List<Schedule> data = scheduleService.selectUserTodo(startDate, endDate, userIds);
		List<Map<String, Object>> scheduleList = common.transformSchedules(data);
		
		return ResponseEntity.ok(scheduleList);
	}
	
	@PostMapping("selectAll")
	public ResponseEntity<List<Map<String, Object>>> getScheduleAll(@RequestBody ScheduleDto request) {
		LocalDate baseDate = common.getBaseDate(request.getDate());
	    LocalDate startDate = common.calculateStartOfMonth(baseDate);
		LocalDate endDate = common.calculateEndOfMonth(baseDate);
		List<Integer> userIds = request.getUserIds();
	    if (userIds != null && userIds.isEmpty()) {
	        userIds = null;
	    }
		List<Schedule> data;
        if (request.isTodoFlg()) {
        	data = scheduleService.selectScheduleAll(startDate, endDate, userIds, true);
        } else {
        	data = scheduleService.selectSchedule(startDate, endDate, userIds, true);
        }
        
        List<Map<String, Object>> scheduleList = common.transformSchedules(data);
		
		return ResponseEntity.ok(scheduleList);
	}
	
	/**
	 * サブカレンダーの表示月変更処理（非同期）
	 * @param date1
	 * @param direction
	 * @param model
	 * @return
	 */
	@PostMapping("changeCalendar")
	public ResponseEntity<Map<String, Object>> changeSubCalendar(LocalDate date1, String direction, Model model) {
		
		date1 = common.adjustDate(date1, direction);
		
		Map<String, Object> responseData = new LinkedHashMap<>();
		List<Object> subCalendarData = common.getSubCalendar(date1);

	    responseData.put("subCalendar", subCalendarData);
	    responseData.put("subMonth", date1.format(MONTH_FORMATTER));
	    responseData.put("date1", date1);

	    return ResponseEntity.ok(responseData);
	}
	
}
