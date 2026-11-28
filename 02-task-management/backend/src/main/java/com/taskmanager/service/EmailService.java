package com.taskmanager.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {
    
    private final JavaMailSender mailSender;
    
    @Value("${spring.mail.username}")
    private String fromEmail;
    
    @Async
    public void sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            
            mailSender.send(message);
            log.info("Email sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send email to: {}", to, e);
        }
    }
    
    @Async
    public void sendTaskAssignmentEmail(String to, String taskTitle, String assignedBy) {
        String subject = "New Task Assigned: " + taskTitle;
        String body = (
                """
                Hello,
                
                You have been assigned a new task: %s
                Assigned by: %s
                
                Please log in to the Task Management System to view details.
                
                Best regards,
                Task Management Team""").formatted(
                taskTitle, assignedBy
        );
        sendEmail(to, subject, body);
    }
    
    @Async
    public void sendTaskReminderEmail(String to, String taskTitle, String dueDate) {
        String subject = "Task Due Soon: " + taskTitle;
        String body = (
                """
                Hello,
                
                This is a reminder that your task '%s' is due on %s.
                
                Please log in to the Task Management System to update its status.
                
                Best regards,
                Task Management Team""").formatted(
                taskTitle, dueDate
        );
        sendEmail(to, subject, body);
    }
    
    @Async
    public void sendWelcomeEmail(String to, String fullName) {
        String subject = "Welcome to Task Management System";
        String body = (
                """
                Hello %s,
                
                Welcome to the Task Management System!
                
                You can now start creating projects, managing tasks, and collaborating with your team.
                
                Best regards,
                Task Management Team""").formatted(
                fullName
        );
        sendEmail(to, subject, body);
    }
}
