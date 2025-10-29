package com.hubell.schedule.controller.calendar;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.hubell.schedule.entity.MasterUsers;
import com.hubell.schedule.entity.Schedule;
import com.hubell.schedule.service.MasterUsersService;
import com.hubell.schedule.service.TypeMasterService;

@Component
public class CommonCalendarController {

	// クラスレベルの定数
	private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy年MM月");
	private static final DateTimeFormatter DAY_FORMATTER = DateTimeFormatter.ofPattern("d");

	@Autowired
	MasterUsersService userService;
	
	@Autowired
	TypeMasterService typeService;

	/**
	 * 基準日を取得する（nullの場合は現在の日付）
	 * @param date
	 * @return
	 */
	public LocalDate getBaseDate(LocalDate date) {
		return Optional.ofNullable(date).orElseGet(LocalDate::now);
	}
	
	/**
	 * 月初が月曜日かどうか確認し、適切な開始日を設定
	 * @param baseDate
	 * @return
	 */
	public LocalDate calculateStartOfMonth(LocalDate baseDate) {
        LocalDate startOfMonth = baseDate.withDayOfMonth(1);
        return startOfMonth.getDayOfWeek() == DayOfWeek.MONDAY ? startOfMonth : startOfMonth.with(TemporalAdjusters.previous(DayOfWeek.MONDAY));
    }

	/**
	 * 月末が日曜日かどうか確認し、適切な終了日を設定
	 * @param baseDate
	 * @return
	 */
    public LocalDate calculateEndOfMonth(LocalDate baseDate) {
        LocalDate endOfMonth = baseDate.withDayOfMonth(baseDate.lengthOfMonth());
        return endOfMonth.getDayOfWeek() == DayOfWeek.SUNDAY ? endOfMonth : endOfMonth.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
    }
    
    /**
     * 月曜日またはその週の前の月曜日を返す
     * @param baseDate
     * @return
     */
    public LocalDate calculateStartDate(LocalDate baseDate) {
        return baseDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    /**
     * 日曜日またはその週の次の日曜日を返す
     * @param baseDate
     * @return
     */
    public LocalDate calculateEndDate(LocalDate baseDate) {
        return baseDate.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
    }
    
    /**
     * 前次月・前次週のボタンに応じて日付を設定
     * @param date
     * @param direction
     * @return
     */
    public LocalDate adjustDate(LocalDate date, String direction) {
        Map<String, UnaryOperator<LocalDate>> adjustments = Map.of(
            "prevWeek", d -> d.minusWeeks(1),
            "nextWeek", d -> d.plusWeeks(1),
            "prevMonth", d -> d.minusMonths(1),
            "nextMonth", d -> d.plusMonths(1)
        );
        return Optional.ofNullable(adjustments.get(direction))
                       .map(func -> func.apply(date))
                       .orElse(date);
    }
    
    /**
     * 年月日の表示形式を調整
     * @param startDate
     * @param endDate
     * @return
     */
    public String getMonthRange(LocalDate startDate, LocalDate endDate) {
        return startDate.getYear() == endDate.getYear() && startDate.getMonth() == endDate.getMonth()
                ? startDate.format(MONTH_FORMATTER)
                : startDate.format(MONTH_FORMATTER) + " ～ " + endDate.format(MONTH_FORMATTER);
    }
    
    /**
     * スケジュールマップ生成
     * @param schedules
     * @return
     */
    public Map<String, List<Map<String, Object>>> createScheduleMap(List<Schedule> schedules) {
        return schedules.stream().collect(Collectors.groupingBy(
            schedule -> schedule.getDateFrom().toString(),
            LinkedHashMap::new,
            Collectors.mapping(this::createScheduleEntry, Collectors.toList())
        ));
    }
    
    /**
     * スケジュールリスト生成
     * @param schedules
     * @return
     */
    public List<Map<String, Object>> transformSchedules(List<Schedule> schedules) {
        return schedules.stream().map(this::createScheduleEntry).collect(Collectors.toList());
    }
    
    /**
     * スケジュールの成形
     * @param schedules
     * @return
     */
    public Map<String, Object> createScheduleEntry(Schedule schedule) {
    	Map<String, Object> scheduleMap = new LinkedHashMap<>();
    	Map<Integer, String> userColorMap = userService.usersColorMap();
    	Map<String, String> typeMap = typeService.typesColor();
    	scheduleMap.put("id", schedule.getId().toString());
    	scheduleMap.put("userId", schedule.getUserId().toString());
    	String userInitial = getUserInitial(schedule.getUserId());
    	String titleWithInitial = (schedule.getTodoFlg().equals("1") ? getTodoIcon(schedule.getTodoStatus()) : getIcon(schedule.getScheduleType())) 
    		    + " " + userInitial + " " 
    		    + Optional.ofNullable(schedule.getTimeFrom())
    		              .map(time -> time + " " + schedule.getTitle())
    		              .orElse(schedule.getTitle());
    	scheduleMap.put("title", titleWithInitial);
    	scheduleMap.put("date", schedule.getDateFrom().toString());
    	scheduleMap.put("content", createContentString(schedule));
    	scheduleMap.put("time", schedule.getTimeFrom());
    	scheduleMap.put("todoFlg", schedule.getTodoFlg());
    	String color = userColorMap.get(schedule.getUserId());
        scheduleMap.put("color", color);
        
        String type;
        if ("1".equals(schedule.getTodoFlg())) {
            type = "task";
        } else {
            type = typeMap.getOrDefault(schedule.getScheduleType(), "other");
        }

        scheduleMap.put("type", type);
    	
    	return scheduleMap;
    }
    
    /**
     * ユーザーのイニシャル取得
     * @param userId
     * @return
     */
    public String getUserInitial(Integer userId) {
        MasterUsers user = userService.selectById(userId);
        if (user != null && user.getLastName() != null && !user.getLastName().isEmpty()) {
            return String.valueOf(user.getLastName());
        }
        return "";
    }
    
    public String getIcon(String scheduleType) {
    	switch (scheduleType) {
	        case "1": return "<i class=\"fa-solid fa-building\"></i>";
	        case "2": return "<i class=\"fa-solid fa-house\"></i>";
	        case "3": return "<i class=\"fa-solid fa-person-walking\"></i>";
	        case "4": return "<i class=\"fa-solid fa-bed\"></i>";
	        case "5": default: return "<i class=\"fa-solid fa-minus\"></i>";
	    }
    }
    
    public String getTodoIcon(String todoStatus) {
    	switch (todoStatus) {
	        case "1": default: return "<i class=\"fa-regular fa-circle\"></i>";
	        case "2": return "<i class=\"fa-solid fa-circle-pause\"></i>";
	        case "9": return "<i class=\"fa-solid fa-circle-check\"></i>";
	    }
    }
	
    /**
     * スケジュール内容の成形
     * @param task
     * @return
     */
    public String createContentString(Schedule task) {
        MasterUsers user = userService.selectById(task.getUserId());
        StringBuilder contentBuilder = new StringBuilder((task.getTodoFlg().equals("1") ? getTodoIcon(task.getTodoStatus()) : getIcon(task.getScheduleType()))
        		+ " " + task.getTitle());

        // 時間のフォーマットを簡潔に
        String timeFrom = Optional.ofNullable(task.getTimeFrom()).orElse("");
        String timeTo = Optional.ofNullable(task.getTimeTo()).filter(t -> !t.isEmpty()).orElse("");
        
        // 時間が設定されている場合のみ、文字列に追加
        if (!timeFrom.isEmpty() || !timeTo.isEmpty()) {
            contentBuilder.append('\n').append(timeFrom).append("～").append(timeTo);
        }

        // コンテンツが存在する場合のみ追加
        Optional.ofNullable(task.getContent())
                .filter(content -> !content.isEmpty())
                .ifPresent(content -> contentBuilder.append('\n').append(content));

        // ユーザーの姓を追加
        contentBuilder.append("\n\n").append(user.getLastName());

        return contentBuilder.toString();
    }
	
	/**
	 * 表示カレンダー用のリストを生成する
	 * @param startDate
	 * @param endDate
	 * @param baseDate
	 * @param map
	 * @param calendarType
	 * @return
	 */
	public List<List<Map<String, Object>>> getCalendar(LocalDate startDate, LocalDate endDate, LocalDate baseDate, Map<String, List<Map<String, Object>>> map, List<String> holidays, String calendarType) {
	    List<List<Map<String, Object>>> calendarMap = new ArrayList<>();

        LocalDate calculationDate = startDate;
        while (calculationDate.isBefore(endDate)) {
            List<Map<String, Object>> weeklyScheduleList = generateScheduleList(calculationDate, baseDate, map, holidays);
            calendarMap.add(weeklyScheduleList);
            calculationDate = calculationDate.plusDays(7); // 次の週に進む
        }

	    return calendarMap;
	}
	
	/**
	 * 週間の予定リストを生成する
	 * @param calculationDate
	 * @param baseDate
	 * @param scheduleMap
	 * @return
	 */
	private List<Map<String, Object>> generateScheduleList(LocalDate calculationDate, LocalDate baseDate, Map<String, List<Map<String, Object>>> scheduleMap, List<String> holidays) {
		List<Map<String, Object>> scheduleList = new ArrayList<>();
		for (int i = 0; i < 7; i++) {
			List<Map<String, Object>> tasksForDate = scheduleMap.getOrDefault(calculationDate.toString(), new ArrayList<>());
			scheduleList.add(generateDailyScheduleMap(calculationDate, baseDate, tasksForDate, holidays));
            calculationDate = calculationDate.plusDays(1);
		}
		return scheduleList;
	}
	
	/**
	 * 日別の予定マップを生成する
	 * @param calculationDate
	 * @param baseDate
	 * @param tasksForDate
	 * @return
	 */
	public Map<String, Object> generateDailyScheduleMap(LocalDate calculationDate, LocalDate baseDate, List<Map<String, Object>> tasksForDate, List<String> holidays) {
	    Map<String, Object> dailyMap = new LinkedHashMap<>();
	    dailyMap.put("day", calculationDate.format(DAY_FORMATTER));
	    dailyMap.put("date", calculationDate);
	    dailyMap.put("isToday", calculationDate.equals(LocalDate.now()));
	    dailyMap.put("isNotThisMonth", calculationDate.getMonthValue() != baseDate.getMonthValue());
	    dailyMap.put("isHoliday", holidays != null && holidays.contains(calculationDate.toString()));
	    dailyMap.put("schedules", tasksForDate);

	    return dailyMap;
	}
	
	public Map<Integer, Map<String, List<Map<String, Object>>>> getUserWeeklyScheduleMap(
		    List<MasterUsers> users, 
		    List<Schedule> schedules, 
		    LocalDate startDate, 
		    LocalDate endDate) {

        // ユーザーIDをキーとし、日付をキーとするスケジュールマップを値とするマップを初期化
		Map<Integer, Map<String, List<Map<String, Object>>>> userWeeklyScheduleMap = new LinkedHashMap<>();

        // ユーザーごとにマップを生成
        for (MasterUsers user : users) {
        	Map<String, List<Map<String, Object>>> dailyScheduleMap = new LinkedHashMap<>();
            
            // 日付ごとにスケジュールリストを生成
        	for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
                List<Map<String, Object>> dailySchedulesForUser = new ArrayList<>();

                for (Schedule schedule : schedules) {
                    LocalDate scheduleDate = LocalDate.parse(schedule.getDateFrom());
                    if (schedule.getUserId().equals(user.getId()) && scheduleDate.isEqual(date)) {
                        Map<String, Object> scheduleEntry = createScheduleEntry(schedule);
                        dailySchedulesForUser.add(scheduleEntry);
                    }
                }

                dailyScheduleMap.put(date.format(DAY_FORMATTER), dailySchedulesForUser);
            }

            // ユーザーIDをキーとし、日付ごとのスケジュールマップを値として最終マップに追加
            userWeeklyScheduleMap.put(user.getId(), dailyScheduleMap);
        }

        return userWeeklyScheduleMap;
    }
	
	/**
	 * サブカレンダーを生成するメソッド
	 * @param date1
	 * @return
	 */
	public List<Object> getSubCalendar(LocalDate date1) {
		
		LocalDate baseDate = getBaseDate(date1);
	    LocalDate startDate = calculateStartOfMonth(baseDate);
	    LocalDate endDate = calculateEndOfMonth(baseDate);

	    List<Object> subCalendarList = new ArrayList<>();
	    LocalDate calculationDate = startDate;

	    // 計算日が終了日を超えるまでループ
	    while (calculationDate.isBefore(endDate)) {
	        List<Map<String, Object>> weeklyList = new ArrayList<>();
		    // 繰り返し処理
		    for (int i = 0; i < 7; i++) {
		    	Map<String, Object> dailyMap = new LinkedHashMap<>();
		    	dailyMap.put("date", calculationDate.toString());
		    	dailyMap.put("day", calculationDate.format(DAY_FORMATTER));
			    dailyMap.put("isToday", calculationDate.equals(LocalDate.now()));
			    dailyMap.put("isNotThisMonth", calculationDate.getMonthValue() != baseDate.getMonthValue());
		        weeklyList.add(dailyMap);
		        calculationDate = calculationDate.plusDays(1); // 次の日へ
		    }
		    subCalendarList.add(weeklyList);
	    }
	    return subCalendarList;
	}
	
	/**
	 * 月から日までを日本語表記にしてリストにする
	 * @return
	 */
	public List<String> getJapaneseWeekDays() {
        return Arrays.stream(DayOfWeek.values())
                     .map(this::getJapaneseDayName)
                     .collect(Collectors.toList());
    }

	/**
	 * 日本語表記に変換
	 * @param day
	 * @return
	 */
	private String getJapaneseDayName(DayOfWeek day) {
        Map<DayOfWeek, String> dayNames = Map.of(
            DayOfWeek.MONDAY, "月", DayOfWeek.TUESDAY, "火", DayOfWeek.WEDNESDAY, "水",
            DayOfWeek.THURSDAY, "木", DayOfWeek.FRIDAY, "金", DayOfWeek.SATURDAY, "土",
            DayOfWeek.SUNDAY, "日"
        );
        return dayNames.getOrDefault(day, "");
    }
}
