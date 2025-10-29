package com.hubell.schedule.form;

import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ログイン
 */
@AllArgsConstructor
@Data
@NoArgsConstructor
public class LoginForm {
    // 社員番号
    @NotBlank(message="社員番号は必須入力です。")
    @Length(min=3, max=3, message="社員番号は{max}桁で入力してください。")
    @Pattern(regexp="[0-9]*" , message="社員番号は半角数字で入力してください。")
    private String loginId;
    // パスワード
    @NotBlank(message="パスワードは必須入力です。")
    @Pattern(regexp="^[!-~]+$" , message="パスワードは半角英数字記号で入力してください。")
    private String password;
}
