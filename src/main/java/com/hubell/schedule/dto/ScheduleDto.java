package com.hubell.schedule.dto;

import java.time.LocalDate;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class ScheduleDto {

	private List<Integer> userIds;
	
    private Integer userId;
    
    private LocalDate date;
    
    private boolean todoFlg;
}
