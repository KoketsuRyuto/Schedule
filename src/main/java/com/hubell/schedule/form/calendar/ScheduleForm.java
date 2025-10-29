package com.hubell.schedule.form.calendar;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.hibernate.validator.constraints.Length;
import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class ScheduleForm {
	
	private Integer id;
	
	@NotNull(message = "開始日は必須です。")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
	private LocalDate date;
	
	@DateTimeFormat(pattern = "HH:mm")
	private LocalTime timeFrom;
	
	@DateTimeFormat(pattern = "HH:mm")
	private LocalTime timeTo;
	
	@NotBlank(message = "タイトルは必須です。")
	@Length(min=1,max=50 , message="タイトルは{max}文字以内で入力してください。")
	private String title;
	
	@Length(min=0,max=300 , message="内容は{max}文字以内で入力してください。")
	private String content;
	
	private String scheduleType;

	private String todoFlg;
	
	private String todoStatus;
	
	private LocalDateTime updatedAt;
	
	@AssertTrue(message="終了時間は開始時間より後の時間を設定してください。")
	public boolean isTimeCheck() {
		if (timeFrom == null || timeTo == null) {
            return true; // どちらかが null の場合はチェックをスキップ
        }
        return !timeFrom.isAfter(timeTo);
	}
}
