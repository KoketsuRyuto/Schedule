package com.hubell.schedule.entity;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Table(name="t_schedule", schema="dbo")
public class Schedule {
	// ID
	@Id
	private Integer id;
	// 社員ID
	@Column(value="user_id")
	private Integer userId;
	// 予定日付
	@Column(value="date_from")
	private String dateFrom;
	// 時刻（自）
	@Column(value="time_from")
	private String timeFrom;
	// 時刻（至）
	@Column(value="time_to")
	private String timeTo;
	// 件名
	private String title;
	// 内容
	private String content;
	// 表示種別
	@Column(value="show_type")
	private String showType;
	// 予定種別
	@Column(value="schedule_type")
	private String scheduleType;
	// ToDo種別
	@Column(value="todo_flg")
	private String todoFlg;
	// ToDo種別
	@Column(value="todo_status")
	private String todoStatus;
	// 登録者
	@Column(value="created_by")
	private int createdBy;
	// 登録日時
	@Column(value="created_at")
	private LocalDateTime createdAt;
	// 更新者
	@Column(value="updated_by")
	private int updatedBy;
	// 更新日時
	@Column(value="updated_at")
	private LocalDateTime updatedAt;
}
