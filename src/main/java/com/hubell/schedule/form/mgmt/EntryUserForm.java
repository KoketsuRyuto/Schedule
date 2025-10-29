package com.hubell.schedule.form.mgmt;

import java.time.LocalDateTime;

import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class EntryUserForm {

	@NotBlank(message="社員番号を入力してください。")
	@Length(min=3, max=3, message="社員番号は{max}桁で入力してください。")
	@Pattern(regexp="[0-9]*" , message="社員番号は半角数字で入力してください。")
	private String number;

	@NotBlank(message="名称（姓）を入力してください。")
	@Length(min=1, max=20, message="名称（姓）は{max}文字以内で入力してください。")
	private String lastName;

	@NotBlank(message="名称（名）を入力してください。")
	@Length(min=1, max=20, message="名称（名）は{max}文字以内で入力してください。")
	private String firstName;

	@NotBlank(message = "メールアドレスを入力してください")
    @Email(regexp="^[!-~]+$",message = "メールアドレスの形式が正しくありません")
    @Length(max = 255, message = "メールアドレスは{max}文字以内で入力してください")
	private String email;

	private String staffType;
	
	private Integer id;
	
	private LocalDateTime updatedAt;

}
