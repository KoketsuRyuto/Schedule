package com.hubell.schedule.entity;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * タイプマスタテーブル
 */
@AllArgsConstructor
@Data
@NoArgsConstructor
@Table(name="m_type", schema="dbo")
public class TypeMaster {
	// ID
	@Id
	private Integer id;
	// グループＩＤ
	@Column(value="group_id")
	private int groupId;
	// 種別ＩＤ
	@Column(value="type_id")
	private String typeId;
	// 名称
	private String name;
	// 表示種別
	@Column(value="show_type")
	private String showType;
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
	
	@Transient
	private String type;
	
	@Transient
	private String icon;
}
