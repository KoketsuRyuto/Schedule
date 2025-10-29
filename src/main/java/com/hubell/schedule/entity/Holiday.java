package com.hubell.schedule.entity;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.InsertOnlyProperty;
import org.springframework.data.relational.core.mapping.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Table(name="t_holiday", schema="dbo")
public class Holiday {
	
	/**
	 * 日付
	 */
	@Id
	@Column(value="day_off")
	private String dayOff;
	/**
	 * 登録者
	 */
	@Column(value="created_by")
	@InsertOnlyProperty
	private int createdBy;
	/**
	 * 登録日時
	 */
	@Column(value="created_at")
	@InsertOnlyProperty
	private LocalDateTime createdAt;
	/**
	 * 更新者
	 */
	@Column(value="updated_by")
	private int updatedBy;
	/**
	 * 更新日時
	 */
	@Column(value="updated_at")
	private LocalDateTime updatedAt;
}
