package com.hubell.schedule.controller.mgmt;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.codec.Hex;
import org.springframework.security.crypto.keygen.KeyGenerators;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hubell.schedule.entity.MasterUsers;
import com.hubell.schedule.form.mgmt.EntryUserForm;
import com.hubell.schedule.service.EmailService;
import com.hubell.schedule.service.MasterUsersService;
import com.hubell.schedule.service.TypeMasterService;
import com.hubell.schedule.session.UserSession;
import com.hubell.schedule.type.Show;

@Controller
@RequestMapping("mgmt")
public class EntryUserController {

	@Autowired
	MasterUsersService service;

	@Autowired
	TypeMasterService service2;
	
	@Autowired
	EmailService email;

	@Autowired
	UserSession userSession;
	
	/**
	 * form-backing bean
	 * @return EntryUserForm
	 */
	@ModelAttribute
	public EntryUserForm setUpForm() {
		return new EntryUserForm();
	}

	/**
	 * 登録・編集画面表示処理
	 * @param userId
	 * @param form
	 * @param model
	 * @return
	 */
	@RequestMapping(value="entry", method= {RequestMethod.GET, RequestMethod.POST})
    public String showEntryUserForm(@RequestParam(value = "userId", required = false) Integer userId, EntryUserForm form, Model model) {

		if(!userSession.getType().equals(Show.INVALID)) {
			return "logout";
		}

		if (userId != null) {
			MasterUsers user = service.selectById(userId);
			form.setId(user.getId());
			form.setNumber(user.getNumber());
			form.setLastName(user.getLastName());
			form.setFirstName(user.getFirstName());
			form.setEmail(user.getEmail());
			form.setStaffType(user.getStaffType());
			form.setUpdatedAt(user.getUpdatedAt());
		}
		
		model.addAttribute("staffType", service2.selectByGroup(2));
		model.addAttribute("userSession", userSession);
        return "mgmt/entryUser";
    }
	
	/**
	 * 新規登録処理
	 * @param form
	 * @param bindingResult
	 * @param userId
	 * @param model
	 * @param redirectAttributes
	 * @return
	 */
	@PostMapping("insert")
	public String insert(@Validated EntryUserForm form, BindingResult bindingResult,
			@RequestParam (value="userId", required=false) Integer userId, Model model, 
			RedirectAttributes redirectAttributes) {
		
		MasterUsers existUser = service.selectByNumber(form.getNumber());
		// ユーザーが存在するかどうかをチェック
		if (existUser != null && existUser.getShowType().equals(Show.VALID)) {
			// ユーザーが既に存在する場合の処理
			bindingResult.addError(new FieldError(bindingResult.getObjectName(), "number", "入力された社員番号は既に存在します。"));
		}
		
		if (bindingResult.hasErrors()) {
			// バリデーションエラーがある場合
			return showEntryUserForm(userId, form, model);
		}
		
		try {
			
	        MasterUsers user = new MasterUsers();
	        // ユーザー情報のセット
	        user.setNumber(form.getNumber());
	        user.setLastName(form.getLastName());
	        user.setFirstName(form.getFirstName());
	        user.setEmail(form.getEmail());
	        user.setStaffType(form.getStaffType());
	        user.setShowType(Show.VALID);

	        // ランダムパスワードの生成
	        byte[] bytes = KeyGenerators.secureRandom(10).generateKey();
	        String value = new String(Hex.encode(bytes));
	        user.setPassword(value);

	        // ユーザー情報の保存
	        service.insert(user);
	        
	        // メール送信
	        email.sendMail(user.getEmail(), "仮ユーザ登録完了", 
	        		user.getLastName() + "　様 \n\n"
	        				+ "スケジュール管理システムへの登録が完了しました。\n"
	        				+ "現在、仮登録の状態となっておりますので、下記リンクより本登録の完了をお願い申し上げます。\n\n"
	        				+ "URL　：http://User:8080/ \n\n"
	        				+ "初期ログインには下記情報が必要となります。\n"
	        				+ "-----------------------------------------\n"
	        				+ "社員番号　：" + user.getNumber() + "\n"
	        				+ "パスワード：" + user.getPassword() + "\n"
	        				+ "-----------------------------------------\n"
	        				+ "このメールは「スケジュール管理システム」からの自動送信メールです。\n"
	        				+ "このメールアドレスに返信をしないでください。");
	        
	        redirectAttributes.addFlashAttribute("successMessage", "ユーザー登録が完了しました。");
	    } catch (Exception e) {
	        // 例外処理
	        redirectAttributes.addFlashAttribute("errorMessage", "ユーザー登録中にエラーが発生しました。");
	        return showEntryUserForm(userId, form, model);
	    }
	    
	    return "redirect:/mgmt/users";
	}
	
	/**
	 * 更新処理
	 * @param form
	 * @param bindingResult
	 * @param userId
	 * @param model
	 * @param redirectAttributes
	 * @return
	 */
	@PostMapping("update")
	public String update(@Validated EntryUserForm form, BindingResult bindingResult,
			@RequestParam (value="userId", required=false) Integer userId, Model model,
			RedirectAttributes redirectAttributes) {
		
		if (bindingResult.hasErrors()) {
			//エラーがある場合
			return showEntryUserForm(userId, form, model);
		}
				
		try {
			// ユーザーIDがnullの場合
			if (userId == null) {
			    redirectAttributes.addFlashAttribute("errorMessage", "IDが未指定です。");
			    return "redirect:/";
			}

			// ユーザーIDが存在する場合
			MasterUsers user = service.selectById(userId);
			if (user.equals(null)) {
			    redirectAttributes.addFlashAttribute("errorMessage", "指定されたIDのユーザーは存在しません。");
			    return "redirect:/";
			}

			// 更新処理
			if (user.getUpdatedAt().compareTo(form.getUpdatedAt()) == 0) {
				
			    user.setId(userId);
			    user.setNumber(form.getNumber());
			    user.setLastName(form.getLastName());
			    user.setFirstName(form.getFirstName());
			    user.setStaffType(form.getStaffType());
			    if (!form.getEmail().equals(user.getEmail())) {
			    	email.sendMail(form.getEmail(), "メールアドレス変更のお知らせ"
			    			, form.getLastName() + "様\n\n"
			    				+ "メールアドレスが変更されたため連絡いたします。\n\n"
			    				+ "このメールは「スケジュール管理システム」からの自動送信メールです。\n"
		        				+ "このメールアドレスに返信をしないでください。");
			    	email.sendMail(user.getEmail(), "メールアドレス変更のお知らせ"
			    			, user.getLastName() + "様\n\n"
			    				+ "メールアドレスが変更されたため連絡いたします。\n\n"
			    				+ "このメールは「スケジュール管理システム」からの自動送信メールです。\n"
		        				+ "このメールアドレスに返信をしないでください。");
			    	user.setEmail(form.getEmail());
			    }
			    
			    service.update(user);
			    redirectAttributes.addFlashAttribute("successMessage", "更新が完了しました。");
			} else {
			    redirectAttributes.addFlashAttribute("errorMessage", "更新処理が重複しています。");
			}
			
	    } catch (Exception e) {
	        model.addAttribute("errorMessage", "更新処理中にエラーが発生しました: 管理者にご問い合わせの上、再度実行してください。");
	        return showEntryUserForm(userId, form, model);
	    }
		
		return "redirect:/mgmt/users";
	}
}
