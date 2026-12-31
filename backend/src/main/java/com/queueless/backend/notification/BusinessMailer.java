package com.queueless.backend.notification;

import com.queueless.backend.business.Business;
import com.queueless.backend.token.QueueToken;
import com.queueless.backend.user.Role;
import com.queueless.backend.user.UserRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import java.io.UnsupportedEncodingException;

@Slf4j
@Component
public class BusinessMailer {

    private final JavaMailSender mailSender;
    private final UserRepository userRepository;
    private final String from;

    public BusinessMailer(JavaMailSender mailSender, UserRepository userRepository,
                          @Value("${spring.mail.username}") String from) {
        this.mailSender = mailSender;
        this.userRepository = userRepository;
        this.from = from;
    }

    public void send(QueueToken token, String subject, String text) {
        Business business = token.getQueue().getBusiness();

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");
            helper.setFrom(from, business.getName());
            helper.setTo(token.getCustomerEmail());
            helper.setSubject(subject + ": token " + token.getTokenNumber());
            helper.setText(text + "\n\n" + business.getName() + ", " + business.getPhone());

            var owners = userRepository.findByBusinessIdAndRoleOrderByFullNameAsc(
                    business.getId(), Role.BUSINESS_ADMIN);

            if (!owners.isEmpty()) {
                helper.setReplyTo(owners.get(0).getEmail());
            }

            mailSender.send(message);
        } catch (MailException | MessagingException | UnsupportedEncodingException exception) {
            log.warn("Email failed for token id {}", token.getId(), exception);
        }
    }
}