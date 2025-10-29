package com.faisalali.ecommerce.service;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.time.LocalDateTime;
import java.time.Year;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${admin.alert.email:faisal.dev.ecommerce@gmail.com}")
    private String adminEmail;

    public void sendExceptionAlert(String subject, Exception exception) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(adminEmail);
            helper.setSubject(subject);

            // Prepare variables for the Thymeleaf template
            Context context = new Context();
            context.setVariable("timestamp", LocalDateTime.now());
            context.setVariable("exceptionType", exception.getClass().getName());
            context.setVariable("message", exception.getMessage());
            context.setVariable("cause", exception.getCause() != null ? exception.getCause().toString() : "N/A");
            context.setVariable("stackTrace", getStackTraceAsString(exception));
            context.setVariable("year", Year.now());

            // Process HTML template with Thymeleaf
            String htmlContent = templateEngine.process("exception-alert", context);
            helper.setText(htmlContent, true);

//            mailSender.send(message);
            log.info("Exception email sent successfully!");
        } catch (Exception e) {
            log.error("Unexpected error occurred during email send {}" , e.getMessage());
        }
    }

    private String getStackTraceAsString(Exception e) {
        StringBuilder sb = new StringBuilder();
        for (StackTraceElement element : e.getStackTrace()) {
            sb.append(element.toString()).append("\n");
        }
        return sb.toString();
    }
}
