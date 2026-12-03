package com.internship.ims.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Async
    public void sendWelcomeEmail(String toEmail, String name) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Welcome to Internship Management System!");
            message.setText(
                "Dear " + name + ",\n\n" +
                "Welcome to the Internship Management System!\n\n" +
                "Your account has been successfully created. You can now:\n" +
                "- Browse and apply for internships\n" +
                "- Track your application status\n" +
                "- Upload your resume and manage your profile\n\n" +
                "Best regards,\n" +
                "IMS Team"
            );
            mailSender.send(message);
            logger.info("Welcome email sent to: {}", toEmail);
        } catch (Exception e) {
            logger.error("Failed to send welcome email to: {}", toEmail, e);
        }
    }

    @Async
    public void sendApplicationStatusEmail(String toEmail, String studentName,
                                            String jobTitle, String status) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Application Status Update - " + jobTitle);

            String statusMessage = switch (status) {
                case "SHORTLISTED" -> "Congratulations! You have been SHORTLISTED for the internship.";
                case "REJECTED" -> "We regret to inform you that your application was not selected at this time.";
                case "UNDER_REVIEW" -> "Your application is currently UNDER REVIEW by the employer.";
                default -> "Your application status has been updated to: " + status;
            };

            message.setText(
                "Dear " + studentName + ",\n\n" +
                "Application Update for: " + jobTitle + "\n\n" +
                statusMessage + "\n\n" +
                "You can log in to your dashboard to view more details.\n\n" +
                "Best regards,\n" +
                "IMS Team"
            );
            mailSender.send(message);
            logger.info("Status email sent to: {} for job: {}", toEmail, jobTitle);
        } catch (Exception e) {
            logger.error("Failed to send status email to: {}", toEmail, e);
        }
    }

    @Async
    public void sendApplicationReceivedEmail(String toEmail, String studentName, String jobTitle) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Application Received - " + jobTitle);
            message.setText(
                "Dear " + studentName + ",\n\n" +
                "Your application for '" + jobTitle + "' has been successfully submitted.\n\n" +
                "The employer will review your application and update the status soon.\n" +
                "You can track your application status from your dashboard.\n\n" +
                "Best regards,\n" +
                "IMS Team"
            );
            mailSender.send(message);
        } catch (Exception e) {
            logger.error("Failed to send application received email", e);
        }
    }
}
