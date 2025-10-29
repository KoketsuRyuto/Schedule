package com.hubell.schedule.controller.calendar;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.hubell.schedule.dto.ScheduleDto;
import com.hubell.schedule.entity.MasterUsers;
import com.hubell.schedule.entity.Schedule;
import com.hubell.schedule.entity.TypeMaster;
import com.hubell.schedule.service.HolidayService;
import com.hubell.schedule.service.MasterUsersService;
import com.hubell.schedule.service.ScheduleService;
import com.hubell.schedule.service.TypeMasterService;
import com.hubell.schedule.session.UserSession;

import jakarta.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("calendar/weekly")
public class WeeklyController {
	
	// クラスレベルの定数
	private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy年MM月");
//	private static final DateTimeFormatter DAY_FORMATTER = DateTimeFormatter.ofPattern("d");
//	private static final String calendarType = "WEEKLY";

	@Autowired
	UserSession userSession;
	
	@Autowired
	CommonCalendarController common;
	
	@Autowired
	ScheduleService scheduleService;
	
	@Autowired
	MasterUsersService userService;
	
	@Autowired
	TypeMasterService typeService;
	
	@Autowired
	HolidayService holidayService;
	
	@Autowired
	HttpServletRequest request;
	
	/**
	 * 週間カレンダー表示処理
	 * @param date2
	 * @param selectedUserIds
	 * @param direction
	 * @param model
	 * @return
	 */
	@PostMapping("")
	public String showWeeklyCalendar(@RequestParam(value="date2", required=false) LocalDate date2,
			@RequestParam(value="selectedUserIds", required=false) List<Integer> userIds, 
			@RequestParam(value="direction", required=false) String direction, Model model) {
		
		if (userSession.getId() == null) {
	        return "logout";
	    }
	    
		LocalDate sessionDate = userSession.getToday();
		
		boolean isMatchYMD = date2 != null ? date2.getYear() == sessionDate.getYear() &&
                	date2.getMonthValue() == sessionDate.getMonthValue() : true;
		
		String direct = direction.isEmpty() ? null : direction;
		
		LocalDate adjustedDate = Optional.ofNullable(direction)
			    .map(dir -> common.adjustDate(date2, dir))
			    .orElse(date2);
	    // directionが指定されている場合、日付を調整
		LocalDate baseDate;
		if (isMatchYMD) {
		    // 年月が一致する場合、directionに応じた日付調整を行う前にセッションの日付を基準に設定
			baseDate = direct == null ? sessionDate : adjustedDate;
		} else {
			baseDate = adjustedDate;
		}

	    
	    LocalDate startDate = common.calculateStartDate(baseDate);
	    LocalDate endDate = common.calculateEndDate(baseDate);

	    // 全アクティブユーザーを取得
	    List<MasterUsers> users = userService.selectUsers();
	    MasterUsers sessionUser = userService.selectById(userSession.getId());

	    // セッションユーザーをリストの先頭に追加
	    users.removeIf(user -> user.getId().equals(sessionUser.getId()));
	    users.add(0, sessionUser);
	    
	    List<Integer> allUserIds = users.stream().map(MasterUsers::getId).collect(Collectors.toList());
	    
	
		// ユーザーごとの週間スケジュールマップを作成
		List<Schedule> schedules = scheduleService.selectScheduleAll(startDate, endDate, allUserIds, false);
		Map<Integer, Map<String, List<Map<String, Object>>>> userWeeklyCalendarMap = 
		    common.getUserWeeklyScheduleMap(users, schedules, startDate, endDate);
	    
	    List<String> holidays = holidayService.selectByBetween(startDate, endDate);
	    
	    List<Map<String, Object>> weekDates = startDate.datesUntil(endDate.plusDays(1))
	            .map(day -> {
	                return common.generateDailyScheduleMap(day, startDate, null, holidays);
	            })
	            .collect(Collectors.toList());
	    
	    List<TypeMaster> scheduleTypes = typeService.selectScheduleType();
	    
	    for (TypeMaster type : scheduleTypes) {
	    	type.setIcon(common.getIcon(type.getTypeId()));
	    }
	    
	    model.addAttribute("userWeeklyCalendarMap", userWeeklyCalendarMap)
	    	.addAttribute("weekDates", weekDates)
	    	.addAttribute("usersList", users)
		    .addAttribute("users", userService.selectActiveUsers(userSession.getId(), true))
		    .addAttribute("selectedUserIds", allUserIds)
		    .addAttribute("types", scheduleTypes)
		    .addAttribute("mainMonth", common.getMonthRange(startDate, endDate))
		    .addAttribute("subMonth", baseDate.format(MONTH_FORMATTER))
		    .addAttribute("subCalendar", common.getSubCalendar(baseDate))
		    .addAttribute("date2", baseDate)
		    .addAttribute("date1", baseDate.withDayOfMonth(1))
		    .addAttribute("weekDays", common.getJapaneseWeekDays())
		    .addAttribute("currentUrl", request.getRequestURI())
		    .addAttribute("userSession", userSession);
		
		return "calendar/weekly";
	}
	
	/**
	 * ユーザチェックボックス変更イベント
	 * @param userId
	 * @param date
	 * @return
	 */
	@PostMapping("user")
	public ResponseEntity<Map<String, Object>> getUserInfo(@RequestBody ScheduleDto request) {
		LocalDate baseDate = common.getBaseDate(request.getDate());
	    LocalDate startDate = common.calculateStartDate(baseDate);
		LocalDate endDate = common.calculateEndDate(baseDate);
		List<Schedule> schedules = scheduleService.selectUserSchedule(startDate, endDate, request.getUserId());
		
		List<Map<String, Object>> scheduleList = common.transformSchedules(schedules);
		
		MasterUsers user = userService.selectById(request.getUserId());
	    Map<String, String> userInfo = Map.of(
	    	"userId", user.getId().toString(),
	        "firstName", user.getFirstName(),
	        "lastName", user.getLastName()
	    );
	    
	    List<String> holidays = holidayService.selectByBetween(startDate, endDate);
	    
	    List<Map<String, Object>> weekDates = startDate.datesUntil(endDate.plusDays(1))
	            .map(day -> {
	                return common.generateDailyScheduleMap(day, startDate, null, holidays);
	            })
	            .collect(Collectors.toList());
	    
	    // レスポンスにユーザー情報とスケジュールリストを含める
	    Map<String, Object> response = new LinkedHashMap<>();
	    response.put("user", userInfo);
	    response.put("schedules", scheduleList);
	    response.put("weekDates", weekDates);
	    
		return ResponseEntity.ok(response);
	}
	
	@PostMapping("selectAll")
	public ResponseEntity<List<Map<String, Object>>> getScheduleAll(@RequestBody ScheduleDto request) {
		LocalDate baseDate = common.getBaseDate(request.getDate());
	    LocalDate startDate = common.calculateStartDate(baseDate);
		LocalDate endDate = common.calculateEndDate(baseDate);
		List<Integer> userIds = request.getUserIds();
	    if (userIds != null && userIds.isEmpty()) {
	        userIds = null;
	    }
	    
	    List<Map<String, String>> userInfoList = new ArrayList<>();
	    if (userIds != null) {
	    	for (Integer userId : userIds) {
		    	MasterUsers user = userService.selectById(userId);
		    	Map<String, String> userInfo = Map.of(
	                    "userId", user.getId().toString(),
	                    "firstName", user.getFirstName(),
	                    "lastName", user.getLastName()
	                );
		    	userInfoList.add(userInfo);
		    }
	    }
	    
	    List<Map<String, Object>> userResponseList = new ArrayList<>();
        
        List<String> holidays = holidayService.selectByBetween(startDate, endDate);
	    
	    List<Map<String, Object>> weekDates = startDate.datesUntil(endDate.plusDays(1))
	            .map(day -> {
	                return common.generateDailyScheduleMap(day, startDate, null, holidays);
	            })
	            .collect(Collectors.toList());
	    
	    for (Map<String, String> userInfo : userInfoList) {
	        Map<String, Object> userResponse = new LinkedHashMap<>();
	        Integer userId = Integer.parseInt(userInfo.get("userId"));
	        
	        List<Schedule> schedules = scheduleService.selectUserSchedule(startDate, endDate, userId);
			
			List<Map<String, Object>> scheduleList = common.transformSchedules(schedules);
	        
	        userResponse.put("user", userInfo);
	        userResponse.put("schedules", scheduleList); // 各ユーザごとのスケジュールをセット
	        userResponse.put("weekDates", weekDates); // 全ユーザ共通の週の日付をセット
	        
	        // レスポンスリストに追加
	        userResponseList.add(userResponse);
	    }
        
		return ResponseEntity.ok(userResponseList);
	}
	
	/**
	 * サブカレンダーの表示月変更処理（非同期）
	 * @param date1
	 * @param direction
	 * @param model
	 * @return
	 */
	@PostMapping("changeCalendar")
	@ResponseBody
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
