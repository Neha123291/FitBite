package com.applaud.fitbite.builder;

import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;


// EmailBuilder.java - Responsible for building email content templates
@Component
public class EmailBuilder {
    private final TemplateEngine templateEngine;

    public EmailBuilder(TemplateEngine templateEngine) {
        this.templateEngine = templateEngine;
    }

    // Build verification email content
    public String buildVerificationEmail(String firstName, String verificationLink, long expiryMinutes) {
        Context context = new Context();
        context.setVariable("firstName", firstName);
        context.setVariable("VerificationLink", verificationLink);
        context.setVariable("ExpiryMinutesForVerificationLink", expiryMinutes);
        return templateEngine.process("email-template", context);
    }

    // Build password reset email content
    public String buildPasswordResetEmail(String resetLink, long expiryMinutes) {
        Context context = new Context();
        context.setVariable("resetLink", resetLink);
        context.setVariable("ExpiryMinutesForPassword", expiryMinutes);
        return templateEngine.process("emails/password-reset", context);
    }
}
