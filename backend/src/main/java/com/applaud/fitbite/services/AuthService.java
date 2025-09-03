package com.applaud.fitbite.services;

import com.applaud.fitbite.builder.EmailBuilder;
import com.applaud.fitbite.dto.LoginUserDto;
import com.applaud.fitbite.dto.RegisterUserDto;
import com.applaud.fitbite.exceptions.*;
import com.applaud.fitbite.dto.EmailRequest;
import com.applaud.fitbite.model.User;
import com.applaud.fitbite.model.UserCalorieDetails;
import com.applaud.fitbite.model.UserProfile;
import com.applaud.fitbite.repository.UserCalorieDetailsRepository;
import com.applaud.fitbite.repository.UserProfileRepository;
import com.applaud.fitbite.repository.UserRepository;
import jakarta.mail.MessagingException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.regex.Pattern;


@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final EmailService emailService;
    private final EmailBuilder emailBuilder;


    // Not specific to dal email (This is general email validation)
    private static final int EXPIRATION_MINUTES = 15;
    private static final String UNVERIFIED_EMAIL_MSG = "Email already exists but not verified. Verification link resent.";
    private static final String PWD_RULES_MSG = "Password must include uppercase, lowercase, digit, special character, and be at least 8 characters long";
    private static final String TOKEN_ERROR_MSG = "Invalid or expired verification token";

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$");
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@$!%*?&#])[A-Za-z\\d@$!%*?&#]{8,}$");

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private UserCalorieDetailsRepository userCalorieDetailsRepository;

    public AuthService(UserRepository userRepository, AuthenticationManager authenticationManager, PasswordEncoder passwordEncoder, EmailService emailService, EmailBuilder emailBuilder

    ) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.emailBuilder = emailBuilder;
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }
    public void signup(RegisterUserDto input) {
        validateEmail(input.getEmail());
        validatePassword(input.getPassword());

        // Check if the user already exists
        Optional<User> existingUserOpt = userRepository.findByEmail(input.getEmail());

        if (existingUserOpt.isPresent()) {
            User existingUser = existingUserOpt.get();

            // User is already verified
            if (existingUser.isEnabled()) {
                throw new DuplicateResourceException("Email already registered and verified.");
            }
            // User exists but not verified
            existingUser.setUsername(input.getUsername());
            existingUser.setPassword(passwordEncoder.encode(input.getPassword()));
            String verificationToken = UUID.randomUUID().toString();
            existingUser.setVerificationLink(verificationToken);
            existingUser.setVerificationLinkExpiresAt(LocalDateTime.now().plusMinutes(EXPIRATION_MINUTES));

            userRepository.save(existingUser);
            sendVerificationEmail(existingUser, verificationToken);
            throw new DuplicateResourceException(UNVERIFIED_EMAIL_MSG);

        }

        // New user
        User user = new User(input.getUsername(), input.getEmail(), passwordEncoder.encode(input.getPassword()));
        String verificationToken = UUID.randomUUID().toString();
        user.setVerificationLink(verificationToken);
        user.setVerificationLinkExpiresAt(LocalDateTime.now().plusMinutes(EXPIRATION_MINUTES));
        user.setEnabled(false);

        userRepository.save(user);
        sendVerificationEmail(user, verificationToken);
    }


    // User authentication
    public User authenticate(LoginUserDto input) {
        User user = findUserByEmail(input.getEmail());

        if (!user.isEnabled()) {
            throw new VerificationException("Account not verified. Please verify your account.");
        }
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(input.getEmail(), input.getPassword()));
        } catch (BadCredentialsException e) {
            throw new AuthenticationException("Invalid password provided");
        }

        return user;
    }

    private void validateEmail(String email) {
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new AuthenticationException("Invalid email format");
        }
    }

    private void validatePassword(String password) {
        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            throw new AuthenticationException(PWD_RULES_MSG);
        }
    }

    /*
     * Verifies a user's signup using a verification token.
     *
     * @param token The verification token sent to the user's email.
     * @throws VerificationException If the token is invalid, expired, or verification fails.
     */
    @Transactional
    public void verifySignup(String token) {
        // Find user by verification token
        Optional<User> optionalUser = userRepository.findByVerificationLink(token);
        User user = optionalUser.orElseThrow(() ->
                new VerificationException(TOKEN_ERROR_MSG));

        // Check if verification link is expired
        if (user.getVerificationLinkExpiresAt().isBefore(LocalDateTime.now())) {
            throw new VerificationException("Verification link has expired");
        }

        // Enable user and clear verification details
        user.setEnabled(true);
        user.setVerificationLink(null);
        user.setVerificationLinkExpiresAt(null);
        userRepository.save(user);

        // Fetch or create user profile
        UserProfile userProfile = userProfileRepository.findById(user.getId()).orElse(null);

        if (userProfile == null) {
            userProfile = new UserProfile();
            userProfile.setUser(user);
        }

        // Update profile details with user credentials
        userProfile.setFullName(user.getUsername());
        userProfile.setEmail(user.getEmail());

        userProfileRepository.save(userProfile);

        // Insert into user_calorie_details table
        UserCalorieDetails calorieDetails = new UserCalorieDetails();
        calorieDetails.setUserProfile(userProfile); // Set user_id reference
        userCalorieDetailsRepository.save(calorieDetails);
    }


    public void initiatePasswordReset(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

        String resetToken = UUID.randomUUID().toString();
        user.setVerificationLink(resetToken);
        LocalDateTime expiryTime = LocalDateTime.now().plusMinutes(EXPIRATION_MINUTES);
        user.setVerificationLinkExpiresAt(expiryTime);
        userRepository.save(user);
        long expiryMinutes = ChronoUnit.MINUTES.between(LocalDateTime.now(), expiryTime);

        UriComponentsBuilder builder = ServletUriComponentsBuilder.fromCurrentContextPath();
        builder.path("/reset-password");
        builder.queryParam("token", resetToken);
        String resetLink = builder.toUriString();

        try {
            EmailRequest emailRequest = new EmailRequest();
            emailRequest.setTo(user.getEmail());
            emailRequest.setSubject("Password Reset");
            emailRequest.setBody(emailBuilder.buildPasswordResetEmail(resetLink, expiryMinutes));
            emailService.sendHtmlEmail(emailRequest);
        } catch (MessagingException e) {
            throw new ServiceException("Failed to send password reset email", e);
        }
    }

    public void resetPassword(String token, String newPassword) {

        Optional<User> userOptional = userRepository.findByVerificationLink(token);
        User user = userOptional.orElseThrow(
                () -> new VerificationException("Invalid or expired reset token"));


        if (user.getVerificationLinkExpiresAt().isBefore(LocalDateTime.now())) {
            throw new VerificationException("Reset token has expired");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setVerificationLink(null);
        user.setVerificationLinkExpiresAt(null);
        userRepository.save(user);
    }

    private void sendVerificationEmail(User user, String token) {
        if (user.isEnabled()) {
            throw new VerificationException("Account is already verified");
        }

        String baseUrl = ServletUriComponentsBuilder.fromCurrentContextPath().toUriString();
        String verificationLink = baseUrl + "/auth/verify-signup?token=" + token;

        LocalDateTime expiryTime = LocalDateTime.now().plusMinutes(EXPIRATION_MINUTES);
        user.setVerificationLinkExpiresAt(expiryTime);
        userRepository.save(user);

        long expiryMinutes = ChronoUnit.MINUTES.between(LocalDateTime.now(), expiryTime);


        try {
            EmailRequest emailRequest = new EmailRequest();
            emailRequest.setTo(user.getEmail());
            emailRequest.setSubject("Verify Your Account");

            // Call the HTML email builder
            String htmlContent = emailBuilder.buildVerificationEmail(user.getUsername(), verificationLink, expiryMinutes);
            emailRequest.setBody(htmlContent);

            // Send the HTML email
            emailService.sendHtmlEmail(emailRequest);
        } catch (MessagingException e) {
            throw new ServiceException("Failed to send verification email", e);
        }
    }

    private User getUserByVerificationToken(String token) {
        String resourceName = "User";
        String fieldName = "verification token";
        Supplier<ResourceNotFoundException> exception =
                () -> new ResourceNotFoundException(resourceName, fieldName, token);
        return userRepository.findByVerificationLink(token).orElseThrow(exception);
    }
    public void resetPasswordWithValidation(String token, String newPassword) {
        // Validate password format before fetching the user
        if (!PASSWORD_PATTERN.matcher(newPassword).matches()) {
            throw new AuthenticationException(PWD_RULES_MSG);
        }
        User user = getUserByVerificationToken(token);

        if (user.getVerificationLinkExpiresAt() == null || user.getVerificationLinkExpiresAt().isBefore(LocalDateTime.now())) {
            throw new VerificationException("Reset token has expired. Please request a new reset link.");
        }

        // Reset the password
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setVerificationLink(null);
        user.setVerificationLinkExpiresAt(null);
        userRepository.save(user);
    }

}
