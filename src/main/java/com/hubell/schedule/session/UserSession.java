package com.hubell.schedule.session;

import java.io.Serializable;
import java.time.LocalDate;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import lombok.Data;

/**
 * ログインしたユーザー情報
 */
@Data
@Component
@SessionScope
public class UserSession implements Serializable {
	// ID
	private Integer id;
	// 社員名
	private String name;
	// 社員種別
	private String type;
	// セッション日付
	private LocalDate today;
}
