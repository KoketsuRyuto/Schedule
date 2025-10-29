package com.hubell.schedule.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ComplexPasswordValidator implements ConstraintValidator<ComplexPassword, String> {

	@Override
    public void initialize(ComplexPassword constraintAnnotation) {
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
    	// 最初に空白チェックを行う
        if (value == null || value.trim().isEmpty()) {
            context.disableDefaultConstraintViolation(); // 既存のバリデーションメッセージをクリア
            context.buildConstraintViolationWithTemplate("必須入力です。").addConstraintViolation();
            return false;
        }
		
	    boolean hasUppercase = value.matches(".*[A-Z].*");
	    boolean hasLowercase = value.matches(".*[a-z].*");
	    boolean hasNumber = value.matches(".*[0-9].*");
	    boolean hasPunct = value.matches(".*[\\p{Punct}].*");
	    boolean isLength = value.length() >= 10;
	    boolean isValid = hasUppercase && hasLowercase && hasNumber && hasPunct;
	    
	    if (!isLength) {
	    	context.disableDefaultConstraintViolation(); // 既存のバリデーションメッセージをクリア
            context.buildConstraintViolationWithTemplate("パスワードが10文字未満です。").addConstraintViolation();
            return false;
        }
	    if (!isValid) {
	        context.disableDefaultConstraintViolation();
	        context.buildConstraintViolationWithTemplate(
	                "半角大小英数記号をそれぞれ1文字以上含む必要があります。"
	        ).addConstraintViolation();
	    }
	
	    return isValid;
	}
}
