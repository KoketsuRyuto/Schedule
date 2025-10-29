package com.hubell.schedule.controller.mgmt;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.context.annotation.SessionScope;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hubell.schedule.controller.calendar.CommonCalendarController;
import com.hubell.schedule.service.HolidayService;
import com.hubell.schedule.session.UserSession;
import com.hubell.schedule.type.Staff;

import jakarta.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("holiday")
@SessionScope
public class HolidayController {
	
	@Autowired
	HolidayService service;
	
	@Autowired
	CommonCalendarController common;
	
	@Autowired
	UserSession userSession;
	
	@Autowired
	HttpServletRequest request;
	
	@RequestMapping(value="", method= {RequestMethod.GET, RequestMethod.POST})
	public String showHoliday(@RequestParam(required=false) Integer year, Model model) {
		
		if (userSession.getId().equals(null)
				|| !userSession.getType().equals(Staff.ADMIN)) {
			// ログイン情報が取得できないのでログインのビュー名を返す
			return "logout";
		}
		
		if (year == null) {
			year = LocalDate.now().getYear();
		}
		
		model.addAttribute("currentYear", year);
		
		// 前後1年を含むリストを作成
		List<Integer> years = new ArrayList<>();
        years.add(LocalDate.now().getYear() - 1); // 前年
        years.add(LocalDate.now().getYear());     // 当年
        years.add(LocalDate.now().getYear() + 1); // 翌年
        model.addAttribute("years", years);
		
		List<String> holidays = service.selectByBetween(LocalDate.of(year, 1, 1), LocalDate.of(year, 12, 31));
		
		if (holidays.isEmpty()) {
			holidays = calculateHolidays(year);
		}
		
		Map<Integer, List<List<Map<String, String>>>> calendar = getCalendar(year, holidays);
		
		model.addAttribute("calendar", calendar);
		model.addAttribute("dates", holidays);
		model.addAttribute("weekDays", common.getJapaneseWeekDays());
		model.addAttribute("currentUrl", request.getRequestURI());
		model.addAttribute("userSession", userSession);
		
		return "mgmt/holiday"; 
	}
	
	@PostMapping("entry")
	public String entry(@RequestParam Integer year, @RequestParam String[] dates, Model model,
			RedirectAttributes redirectAttributes) {
		if (userSession.getId().equals(null)
				|| !userSession.getType().equals(Staff.ADMIN)) {
			// ログイン情報が取得できないのでログインのビュー名を返す
			return "logout";
		}
		
		try {
			service.deleteInsert(dates ,LocalDate.of(year, 1, 1), LocalDate.of(year, 12, 31));
			
	        redirectAttributes.addFlashAttribute("successMessage", "登録が完了しました。");
	        redirectAttributes.addAttribute("year", year);
		} catch(Exception e) {
			redirectAttributes.addFlashAttribute("errorMessage", "登録に失敗しました。");
			return showHoliday(year, model);
		}
		
		return "redirect:/holiday";
	}
	
	// 一年間のカレンダーを生成するメソッド
    private Map<Integer, List<List<Map<String, String>>>> getCalendar(Integer year, List<String> holidays) {
        Map<Integer, List<List<Map<String, String>>>> calendar = new HashMap<>();
        
        for (int month = 1; month <= 12; month++) {
            List<List<Map<String, String>>> monthCalendar = new ArrayList<>();
            List<Map<String, String>> weekCalendar = new ArrayList<>();
            LocalDate startOfMonth = LocalDate.of(year, month, 1);
            LocalDate endOfMonth = startOfMonth.plusMonths(1).minusDays(1);
            
            // 月初めの曜日によって空のマップを追加して、週の開始を月曜日に合わせる
            int firstDayOfWeekValue = startOfMonth.getDayOfWeek().getValue();
            for (int i = 1; i < firstDayOfWeekValue; i++) {
                weekCalendar.add(new HashMap<>()); // 空のマップを追加して週の始まりを埋める
            }
            
            for (LocalDate date = startOfMonth; !date.isAfter(endOfMonth); date = date.plusDays(1)) {
                Map<String, String> dayInfo = new HashMap<>();
                String dayType = holidays.contains(date.toString()) ? "holiday" : "weekday";
                String day = date.format(DateTimeFormatter.ofPattern("d"));
                dayInfo.put("date", date.toString());
                dayInfo.put("day", day);
                dayInfo.put("dayType", dayType);
                
                // 新しい週の開始を検知
                if (weekCalendar.isEmpty() || date.getDayOfWeek().getValue() == 1) {
                    if (!weekCalendar.isEmpty()) {
                        monthCalendar.add(weekCalendar);
                        weekCalendar = new ArrayList<>();
                    }
                }
                
                weekCalendar.add(dayInfo);
                
                // 月の最終日の処理
                if (date.equals(endOfMonth)) {
                    monthCalendar.add(weekCalendar);
                }
            }
                
            // 月のカレンダーが6週間に満たない場合、空の週を追加
            while (monthCalendar.size() < 6) {
                List<Map<String, String>> emptyWeek = new ArrayList<>();
                for (int i = 0; i < 7; i++) {
                    emptyWeek.add(new HashMap<>()); // 空の日を表す空のマップを追加
                }
                monthCalendar.add(emptyWeek); // 空の週を追加
            }
            
            calendar.put(month, monthCalendar);
        }
        
        return calendar;
    }
    
    // "国民の祝日" を計算するメソッド
    public List<String> calculateHolidays(int year) {
        // TreeSetを使用して自動的に日付をソートし、重複を防ぐ
        Set<LocalDate> holidays = new TreeSet<>();

        // 祝日の追加
        addNationalHolidays(year, holidays);

        // 法律第3条第2項
        addTransferHolidays(holidays);

        // 法律第3条第3項
        addSandwichedHolidays(holidays);
        
        // 土日の追加
        addWeekends(year, holidays);

        // 祝日リストを文字列形式で返す
        return holidays.stream().map(LocalDate::toString).collect(Collectors.toList());
    }
    
    private void addNationalHolidays(int year, Set<LocalDate> holidays) {
    	// 元旦
		holidays.add(LocalDate.of(year, 1, 1));
		// 成人の日(1月の第2月曜日)
		holidays.add(LocalDate.of(year, 1, 1).with(TemporalAdjusters.dayOfWeekInMonth(2, DayOfWeek.MONDAY)));
		// 建国記念の日
		holidays.add(LocalDate.of(year, 2, 11));
		// 天皇誕生日// 令和天皇
		holidays.add(LocalDate.of(year, 2, 23));
		// 春分の日
		holidays.add(LocalDate.of(year, 3, (int) (20.8431+0.242194*(year-1980))-((year-1980)/4)));
		// 昭和の日
		holidays.add(LocalDate.of(year, 4, 29));
		// 憲法記念日
		holidays.add(LocalDate.of(year, 5, 3));
		// みどりの日
		holidays.add(LocalDate.of(year, 5, 4));
		// こどもの日
		holidays.add(LocalDate.of(year, 5, 5));
		// 海の日(7月の第3月曜日)
		holidays.add(LocalDate.of(year, 7, 1).with(TemporalAdjusters.dayOfWeekInMonth(3, DayOfWeek.MONDAY)));
		// 山の日
		holidays.add(LocalDate.of(year, 8, 11));
		// 敬老の日(9月の第3月曜日)
		holidays.add(LocalDate.of(year, 9, 1).with(TemporalAdjusters.dayOfWeekInMonth(3, DayOfWeek.MONDAY)));
		// 秋分の日
		holidays.add(LocalDate.of(year, 9, (int) (23.2488+0.242194*(year-1980))-((year-1980)/4)));
		// スポーツの日(10月の第2月曜日)
		holidays.add(LocalDate.of(year, 10, 1).with(TemporalAdjusters.dayOfWeekInMonth(2, DayOfWeek.MONDAY)));
		// 文化の日
		holidays.add(LocalDate.of(year, 11, 3));
		// 勤労感謝の日
		holidays.add(LocalDate.of(year, 11, 23));
    }

    private void addTransferHolidays(Set<LocalDate> holidays) {
        Set<LocalDate> transferHolidays = new TreeSet<>();
        for (LocalDate holiday : holidays) {
            if (holiday.getDayOfWeek() == DayOfWeek.SUNDAY) {
                LocalDate nextDay = holiday.plusDays(1);
                while (nextDay.getDayOfWeek() == DayOfWeek.SUNDAY || holidays.contains(nextDay)) {
                    nextDay = nextDay.plusDays(1);
                }
                transferHolidays.add(nextDay);
            }
        }
        holidays.addAll(transferHolidays);
    }

    private void addSandwichedHolidays(Set<LocalDate> holidays) {
        Set<LocalDate> sandwichedHolidays = new TreeSet<>();
        LocalDate[] holidayArray = holidays.toArray(new LocalDate[0]);
        for (int i = 0; i < holidayArray.length - 1; i++) {
            LocalDate currentHoliday = holidayArray[i];
            LocalDate nextHoliday = holidayArray[i + 1];
            // 次の祝日が2日後で、間の日が平日の場合、その日を休日リストに追加
            if (nextHoliday.equals(currentHoliday.plusDays(2)) && 
                currentHoliday.plusDays(1).getDayOfWeek() != DayOfWeek.SATURDAY &&
                currentHoliday.plusDays(1).getDayOfWeek() != DayOfWeek.SUNDAY) {
                sandwichedHolidays.add(currentHoliday.plusDays(1));
            }
        }
        holidays.addAll(sandwichedHolidays);
    }
    
    // 土日を休日リストに追加するメソッド
    private void addWeekends(int year, Set<LocalDate> holidays) {
        LocalDate startOfYear = LocalDate.of(year, 1, 1);
        LocalDate endOfYear = LocalDate.of(year, 12, 31);
        LocalDate currentDate = startOfYear;
        while (!currentDate.isAfter(endOfYear)) {
            if (currentDate.getDayOfWeek() == DayOfWeek.SATURDAY || currentDate.getDayOfWeek() == DayOfWeek.SUNDAY) {
                holidays.add(currentDate);
            }
            currentDate = currentDate.plusDays(1);
        }
    }
}