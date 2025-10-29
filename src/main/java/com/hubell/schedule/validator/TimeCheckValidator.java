package com.hubell.schedule.validator;

import java.time.LocalTime;

import com.hubell.schedule.form.calendar.ScheduleForm;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class TimeCheckValidator implements ConstraintValidator<TimeCheck, ScheduleForm> {

	@Override
    public void initialize(TimeCheck constraintAnnotation) {
        // 初期化時の処理をここに書く（必要な場合）
    }

	@Override
    public boolean isValid(ScheduleForm form, ConstraintValidatorContext context) {
        LocalTime startTime = form.getTimeFrom();
        LocalTime endTime = form.getTimeTo();
        
        // 終了時間が開始時間より後であることを確認
        return !startTime.isAfter(endTime);
    }
	
    
}
