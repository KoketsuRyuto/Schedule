package com.hubell.schedule.controller.mgmt;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hubell.schedule.entity.MasterUsers;
import com.hubell.schedule.form.mgmt.PasswordForm;
import com.hubell.schedule.service.MasterUsersService;
import com.hubell.schedule.session.UserSession;

import jakarta.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("password")
public class PasswordController {
	
	@Autowired
	MasterUsersService service;
	
	@Autowired
	UserSession userSession;
	
	@Autowired
	HttpServletRequest request;
	
	@ModelAttribute
	public PasswordForm setUpForm() {
		return new PasswordForm();
	}
	
	@RequestMapping(value="", method= {RequestMethod.GET, RequestMethod.POST})
	public String showPasswordForm(PasswordForm form, Model model) {
		model.addAttribute("userSession", userSession);
		model.addAttribute("currentUrl", request.getRequestURI());
		return "mgmt/password";
	}
	
	@PostMapping("entry")
	public String entry(@Validated PasswordForm form, BindingResult bindingResult, Model model,
			RedirectAttributes redirectAttributes) {
		model.addAttribute("userSession", userSession);
		if (bindingResult.hasErrors()) {
			// バリデーションエラーがある場合
			return showPasswordForm(form, model);
		}
		
		try {
			MasterUsers user = service.selectById(userSession.getId());
			if (user == null) {
				redirectAttributes.addFlashAttribute("errorMessage", "対象のユーザが存在しません。");
				return "redirect:/password";
			} else {
				String password = form.getPassword();
				user.setSaltKey(user.getSaltValue());
				user.setPassword(user.encrypt(password));
				
				service.update(user);
			}
			redirectAttributes.addFlashAttribute("message", "更新が完了しました。");
			redirectAttributes.addFlashAttribute("type", "active");
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("errorMessage", "更新に失敗しました。");
            return "redirect:/password";
		}
		
		return "redirect:/calendar/monthly";
	}
}
