package com.hubell.schedule.controller.mgmt;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.context.annotation.SessionScope;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hubell.schedule.entity.MasterUsers;
import com.hubell.schedule.entity.TypeMaster;
import com.hubell.schedule.service.MasterUsersService;
import com.hubell.schedule.service.TypeMasterService;
import com.hubell.schedule.session.UserSession;
import com.hubell.schedule.type.Show;

import jakarta.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("mgmt")
@SessionScope
public class ListUsersController {

	@Autowired
	MasterUsersService service;

	@Autowired
	TypeMasterService service2;

	@Autowired
	UserSession userSession;
	
	@Autowired
	HttpServletRequest request;

	/**
	 * ユーザ一覧画面表示処理
	 * @param userId
	 * @param model
	 * @return
	 */
	@RequestMapping(value="users", method= {RequestMethod.GET, RequestMethod.POST})
	public String showUserList(Integer userId, Model model) {
		
		if(!userSession.getType().equals(Show.INVALID)) {
			return "logout";
		}

		List<MasterUsers> list = service.selectUsers();
		Iterable<TypeMaster> staffType = service2.selectByGroup(2);
		Iterable<TypeMaster> showType = service2.selectByGroup(1);

		model.addAttribute("list", list);
		model.addAttribute("staffType", staffType);
		model.addAttribute("showType", showType);
		model.addAttribute("currentUrl", request.getRequestURI());
		model.addAttribute("userSession", userSession);
		
		return "mgmt/listUser";
	}

	/**
	 * ユーザ論理削除処理
	 * @param userId
	 * @param model
	 * @param updatedAt
	 * @param redirectAttributes
	 * @return
	 */
	@PostMapping("delete")
	public String deleteUser(@RequestParam Integer userId, Model model,
			@RequestParam LocalDateTime updatedAt,
			RedirectAttributes redirectAttributes) {

		try {
	        MasterUsers user = service.selectById(userId);
    		if (user == null) {
    		    redirectAttributes.addFlashAttribute("errorMessage", "ユーザーが存在しません。");
    		    return "redirect:/";
    		}
	        LocalDateTime dbUpdatedAt = user.getUpdatedAt();
	        // 楽観的排他チェック
	        if (dbUpdatedAt.compareTo(updatedAt) != 0) {
	            model.addAttribute("errorMessage", "ユーザーが更新されています。");
	            return showUserList(userId, model);
	        }

	        user.setShowType(Show.INVALID); // 表示種別を9に設定
	        service.update(user);

	        model.addAttribute("successMessage", "削除が完了しました。");
	    } catch (RuntimeException e) {
	    	model.addAttribute("errorMessage", "エラーが発生しました: 管理者にご問い合わせの上、再度実行してください。");
	    }
		
		return showUserList(userId, model);

	}
}
