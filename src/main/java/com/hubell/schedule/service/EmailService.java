package com.hubell.schedule.service;

public interface EmailService {
	// 添付ファイル無し形式
	void sendMail(String to, String subject, String text);
}
