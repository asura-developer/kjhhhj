package com.backend.tl1system_fwf_logistics_spring.mail;

import javax.mail.MessagingException;

public interface EmailService {
    void sendMessageWithAttachment(String to, String subject, String text, String pathToAttachment, String fileName) throws MessagingException;
}
