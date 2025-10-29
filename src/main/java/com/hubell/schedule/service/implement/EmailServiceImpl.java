package com.hubell.schedule.service.implement;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.hubell.schedule.service.EmailService;

@Service
@Transactional(isolation = Isolation.READ_UNCOMMITTED,timeout=10)
public class EmailServiceImpl implements EmailService {
	
	@Autowired
    private MailSender mailSender;

	@Override
	public void sendMail(String to, String subject, String text) {
		SimpleMailMessage mail = new SimpleMailMessage();
		mail.setFrom("osaka_7650_hub@hubell.co.jp");
		mail.setTo(to);
		mail.setSubject(subject);
		mail.setText(text);
		mailSender.send(mail);
	}

}
