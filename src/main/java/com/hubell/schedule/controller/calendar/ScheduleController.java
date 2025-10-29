package com.hubell.schedule.controller.calendar;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hubell.schedule.entity.Schedule;
import com.hubell.schedule.form.calendar.ScheduleForm;
import com.hubell.schedule.service.ScheduleService;
import com.hubell.schedule.service.TypeMasterService;
import com.hubell.schedule.session.UserSession;
import com.hubell.schedule.type.Show;

@Controller
@RequestMapping("schedule")
public class ScheduleController {
	
	private static final DateTimeFormatter YMD_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
	private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

	@Autowired
	ScheduleService service;
	
	@Autowired
	TypeMasterService service2;
	
	@Autowired
	CommonCalendarController common;
	
	@Autowired
	UserSession userSession;
	
	@ModelAttribute
	public ScheduleForm setUpForm() {
		return new ScheduleForm();
	}
	
	@RequestMapping(value="", method= {RequestMethod.GET, RequestMethod.POST})
	public String showScheduleForm(@RequestParam(required=false) Integer scheduleId, ScheduleForm form,
			@RequestParam(required=false) LocalDate date, Model model) {
		if (userSession.getId() == null) {
			return "logout";
		}
		
		if(scheduleId != null) {
			Schedule schedule = service.selectById(scheduleId);
			form.setDate(LocalDate.parse(schedule.getDateFrom(), YMD_FORMAT));
			form.setTimeFrom((schedule.getTimeFrom() != null) ? LocalTime.parse(schedule.getTimeFrom(), TIME_FORMAT) : null);
			form.setTimeTo((schedule.getTimeTo() != null) ? LocalTime.parse(schedule.getTimeTo(), TIME_FORMAT) : null);
			form.setTitle(schedule.getTitle());
			form.setContent(schedule.getContent());
			form.setScheduleType(schedule.getScheduleType());
			form.setTodoFlg(schedule.getTodoFlg());
			form.setTodoStatus(schedule.getTodoStatus());
			form.setId(schedule.getId());
			form.setUpdatedAt(schedule.getUpdatedAt());
		}
		
		if (date != null) {
			form.setDate(date);
		}
		
		model.addAttribute("scheduleType", service2.selectByGroup(3));
		model.addAttribute("todoType", service2.selectByGroup(4));
		model.addAttribute("currentUrl", "/schedule");
		model.addAttribute("userSession", userSession);
		
		return "calendar/schedule";
	}
	
	@PostMapping("insert")
	public String insert(@Validated ScheduleForm form, BindingResult bindingResult, Model model,
			RedirectAttributes redirectAttributes) {
		
		if (bindingResult.hasErrors()) {
			return showScheduleForm(null, form, null, model);
		}
		
		try {
			Schedule schedule = new Schedule();
			schedule.setUserId(userSession.getId());
			schedule.setDateFrom(form.getDate().toString());
			schedule.setTimeFrom(form.getTimeFrom() != null ? form.getTimeFrom().toString() : null);
			schedule.setTimeTo(form.getTimeTo() != null ? form.getTimeTo().toString() : null);
			schedule.setTitle(form.getTitle());
			schedule.setContent(form.getContent().isEmpty() ? null : form.getContent());
			schedule.setScheduleType(form.getScheduleType());
			schedule.setTodoFlg(form.getTodoFlg() != null ? form.getTodoFlg() : "0");
			schedule.setTodoStatus(form.getTodoStatus());
			schedule.setShowType(Show.VALID);
			
			service.insert(schedule);
			redirectAttributes.addFlashAttribute("message", "予定登録が完了しました。");
			redirectAttributes.addFlashAttribute("type", "active");
			redirectAttributes.addAttribute("date2", form.getDate());
		} catch (Exception e) {
			String errorMessage = "作成処理中にエラーが発生しました：管理者にご問い合わせの上、再度実行して下さい。";
		    model.addAttribute("errorMessage", errorMessage);
		    return showScheduleForm(null, form, null, model);
		}
		
		
		return "redirect:/calendar/monthly";
	}
	
	@PostMapping("update")
	public String update(@Validated ScheduleForm form, BindingResult bindingResult, Model model,
			Integer scheduleId, RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			return showScheduleForm(scheduleId, form, null, model);
		}
		
		try {
			if (scheduleId == null) {
				model.addAttribute("errorMessage", "IDが未指定です。");
				return showScheduleForm(scheduleId, form, null, model);
			}
			
			Schedule schedule = service.selectById(scheduleId);
			if (schedule.equals(null)) {
				model.addAttribute("errorMessage", "指定された予定は存在しません。");
				return showScheduleForm(scheduleId, form, null, model);
			}
			
			if (schedule.getUpdatedAt().compareTo(form.getUpdatedAt()) == 0) {
				schedule.setDateFrom(form.getDate().toString());
				schedule.setTimeFrom(form.getTimeFrom() != null ? form.getTimeFrom().toString() : null);
				schedule.setTimeTo(form.getTimeTo() != null ? form.getTimeTo().toString() : null);
				schedule.setTitle(form.getTitle());
				schedule.setContent(form.getContent().isEmpty() ? null : form.getContent());
				schedule.setScheduleType(form.getScheduleType());
				schedule.setTodoFlg(form.getTodoFlg() != null ? form.getTodoFlg() : "0");
				schedule.setTodoStatus(form.getTodoStatus());
				
				service.update(schedule);
				redirectAttributes.addFlashAttribute("message", "更新が完了しました。");
				redirectAttributes.addFlashAttribute("type", "active");
				redirectAttributes.addAttribute("date2", form.getDate());
			} else {
				redirectAttributes.addFlashAttribute("errorMessage", "更新に失敗しました。");
				return showScheduleForm(scheduleId, form, null, model);
			}
			
		} catch(Exception e) {
			model.addAttribute("errorMessage", "更新処理中にエラーが発生しました: 管理者にご問い合わせの上、再度実行してください。");
			return showScheduleForm(scheduleId, form, null, model);
		}
		
		return "redirect:/calendar/monthly";
	}
	
	@PostMapping("moveSchedule")
    public ResponseEntity<?> moveSchedule(@RequestBody Schedule request) {
        if (userSession.getId() == null) {
            return ResponseEntity.badRequest().body("ユーザーがログインしていません。");
        }
        
        try {
            Schedule schedule = service.selectById(request.getId());
            if (schedule == null) {
                return ResponseEntity.badRequest().body("指定されたスケジュールが見つかりません。");
            }
            
            schedule.setDateFrom(request.getDateFrom());
            // スケジュールの時間は変更しないため、dateFromだけを更新
            service.update(schedule);
            
            // クライアントに返すためのスケジュール情報を設定
            Map<String, Object> scheduleMap = common.createScheduleEntry(schedule);
            
            return ResponseEntity.ok(scheduleMap);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("スケジュールの移動中にエラーが発生しました。");
        }
    }
	
	@PostMapping("duplicateSchedule")
    public ResponseEntity<?> duplicateSchedule(@RequestBody Schedule request) {
        if (userSession.getId() == null) {
            return ResponseEntity.badRequest().body("ユーザーがログインしていません。");
        }

        try {
        	Schedule schedule = service.selectById(request.getId());
            if (schedule == null) {
                return ResponseEntity.badRequest().body("スケジュールの複製に失敗しました。");
            }
            
            Schedule param = new Schedule();
            param.setUserId(userSession.getId());
            param.setDateFrom(request.getDateFrom());
            param.setTimeFrom(schedule.getTimeFrom() != null ? schedule.getTimeFrom().toString() : null);
            param.setTimeTo(schedule.getTimeTo() != null ? schedule.getTimeTo().toString() : null);
            param.setTitle(schedule.getTitle());
            param.setContent((schedule.getContent() != null && !schedule.getContent().isEmpty()) ? schedule.getContent() : null);
            param.setScheduleType(schedule.getScheduleType());
            param.setTodoFlg(schedule.getTodoFlg() != null ? schedule.getTodoFlg() : "0");
            param.setTodoStatus(schedule.getTodoStatus() != null ? schedule.getTodoStatus() : null);
            param.setShowType(Show.VALID);
            
            service.insert(param);
            
            // クライアントに返すためのスケジュール情報を設定
            Map<String, Object> scheduleMap = common.createScheduleEntry(param);
            
            return ResponseEntity.ok(scheduleMap);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("スケジュールの複製中にエラーが発生しました。");
        }
    }
	
	@PostMapping("delete")
	public String deleteSchedule(@RequestParam("scheduleId") Integer scheduleId, 
            RedirectAttributes redirectAttributes) {
		if (scheduleId == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "削除する予定のIDが未指定です。");
			return "redirect:/calendar/monthly";
		}
		
		try {
			Schedule schedule = service.selectById(scheduleId);
			if (schedule == null) {
				redirectAttributes.addFlashAttribute("errorMessage", "削除する予定が見つかりませんでした。");
			} else {
				schedule.setShowType(Show.INVALID);
				service.update(schedule);
				redirectAttributes.addFlashAttribute("message", "予定を削除されました。");
				redirectAttributes.addFlashAttribute("type", "active");
				redirectAttributes.addAttribute("date2", schedule.getDateFrom());
			}
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("errorMessage", "削除処理中にエラーが発生しました。");
		}
		
		return "redirect:/calendar/monthly";
	}

}
