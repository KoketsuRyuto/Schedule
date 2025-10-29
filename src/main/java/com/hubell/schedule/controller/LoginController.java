package com.hubell.schedule.controller;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import com.hubell.schedule.entity.MasterUsers;
import com.hubell.schedule.form.LoginForm;
import com.hubell.schedule.service.MasterUsersService;
import com.hubell.schedule.session.UserSession;

import jakarta.servlet.http.HttpServletRequest;

/**
 * ログイン
 */
@Controller
public class LoginController {
	// DI対象
	@Autowired
	private MasterUsersService service;
	@Autowired
	private UserSession session;

	/**
	 * form-backing bean
	 * @return LoginForm
	 */
	@ModelAttribute
	public LoginForm setUpForm() {
		return new LoginForm();
	}

	/**
	 * 初期処理
	 * @return ビュー名
	 */
	@GetMapping("/")
	public String init() {
		return "login";
	}

	/**
	 * エラー処理
	 * @param form 画面クラス
	 * @param bindingResult バリデーション結果
	 * @param request HTTPリクエスト
	 * @return
	 */
	@PostMapping("/")
	public String error(@Validated LoginForm form, BindingResult bindingResult, HttpServletRequest request) {
		UsernameNotFoundException exception = (UsernameNotFoundException) request.getAttribute("exception");
		switch (exception.getMessage()) {
		case "user not found":
			// ユーザマスタが社員番号で取得できなかった
			bindingResult.addError(new FieldError(bindingResult.getObjectName(), "loginId", "社員番号が存在しません"));
			break;

		case "invalid user":
			// ユーザマスタ．表示種別が無効になっている
			bindingResult.addError(new FieldError(bindingResult.getObjectName(), "loginId", "社員番号が存在しません"));
			break;

		case "authentication faild":
			// ユーザマスタ．パスワードが入力値と一致しない
			bindingResult.addError(new FieldError(bindingResult.getObjectName(), "password", "パスワードが不正です"));
			break;

		default:
			break;
		}
		return "login";
	}

	/**
	 * 画面遷移
	 * @param form 画面クラス
	 * @param bindingResult バリデーション結果
	 * @param model モデル
	 * @return ビュー名
	 */
	@RequestMapping(value="success", method={RequestMethod.GET, RequestMethod.POST})
	public String login(@Validated LoginForm form, BindingResult bindingResult, Model model) {
		if (bindingResult.hasErrors()) {
			// エラーがある場合
			return "login";
		}
		MasterUsers user = service.selectByNumber(form.getLoginId());
		// 引数を設定する
		session.setId(user.getId());
		session.setName(user.getLastName() + "　" + user.getFirstName());
		session.setType(user.getStaffType());
		session.setToday(LocalDate.now());

		String redirect = "redirect:/calendar/monthly";
		if (user.getSaltKey() == null) {
			// ソルトキーなし
			return "redirect:/password";
		}
		// リダイレクトする
		return redirect;
	}
}