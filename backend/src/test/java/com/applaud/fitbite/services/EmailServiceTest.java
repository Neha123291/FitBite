package com.applaud.fitbite.services;

import com.applaud.fitbite.dto.EmailRequest;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private EmailService emailService;

    @Mock
    private MimeMessage mimeMessage;

    private EmailRequest request;

    @BeforeEach
    void setup() {
        request = new EmailRequest();
        request.setTo("test@example.com");
        request.setSubject("Test Subject");
        request.setBody("<h1>Hello, HTML Email!</h1>");

        // set fake values for sender
        emailService = new EmailService(mailSender);
        // Use reflection to inject @Value fields manually
        ReflectionTestUtils.setField(emailService, "senderName", "FitBite");
        ReflectionTestUtils.setField(emailService, "senderEmail", "noreply@fitbite.com");
    }

    @Test
    void sendHtmlEmail_ShouldSendSuccessfully() throws MessagingException {
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        emailService.sendHtmlEmail(request);

        verify(mailSender, times(1)).send(mimeMessage);
    }

    @Test
    void sendTextEmail_ShouldSendSuccessfully() throws MessagingException {
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        emailService.sendTextEmail(request);

        verify(mailSender, times(1)).send(mimeMessage);
    }

    @Test
    void sendHtmlEmail_WhenMessagingException_ThrowsException() {
        when(mailSender.createMimeMessage()).thenThrow(new RuntimeException("Mail server unavailable"));

        assertThrows(RuntimeException.class, () -> emailService.sendHtmlEmail(request));
    }

    @Test
    void sendTextEmail_WhenMessagingException_ThrowsException() {
        when(mailSender.createMimeMessage()).thenThrow(new RuntimeException("Mail server unavailable"));

        assertThrows(RuntimeException.class, () -> emailService.sendTextEmail(request));
    }
}