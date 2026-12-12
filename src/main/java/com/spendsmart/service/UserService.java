
    package com.spendsmart.service;

    import com.spendsmart.entity.User;
    import com.spendsmart.repository.UserRepository;
    import org.springframework.security.crypto.password.PasswordEncoder;
    import org.springframework.stereotype.Service;
    import com.spendsmart.entity.PasswordResetToken;
    import com.spendsmart.repository.PasswordResetTokenRepository;
    import java.time.LocalDateTime;
    import java.util.UUID;
    import org.springframework.transaction.annotation.Transactional;

    @Service
    public class UserService {

        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final PasswordResetTokenRepository tokenRepository;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            PasswordResetTokenRepository tokenRepository) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenRepository = tokenRepository;
    }

       public User registerUser(User user) {

    // Username validation
    if (user.getUsername() == null ||
            user.getUsername().trim().length() < 3) {
        throw new IllegalArgumentException(
                "Username must contain at least 3 characters");
    }

    // Email validation
    if (user.getEmail() == null ||
            !user.getEmail().trim().matches(
                    "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
        throw new IllegalArgumentException(
                "Please enter a valid email address");
    }

    // Password validation
    if (user.getPassword() == null ||
            user.getPassword().length() < 8) {
        throw new IllegalArgumentException(
                "Password must contain at least 8 characters");
    }

    user.setUsername(user.getUsername().trim());
    user.setEmail(user.getEmail().trim().toLowerCase());

    // Duplicate username validation
    if (userRepository.existsByUsername(user.getUsername())) {
        throw new IllegalArgumentException("Username already exists");
    }

    // Duplicate email validation
    if (userRepository.existsByEmail(user.getEmail())) {
        throw new IllegalArgumentException("Email already exists");
    }

    user.setPassword(passwordEncoder.encode(user.getPassword()));

    return userRepository.save(user);
}
    @Transactional
    public String createPasswordResetToken(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        // Delete any previous reset tokens
        tokenRepository.deleteByUserId(user.getId());

        // Generate a unique token
        String token = UUID.randomUUID().toString();

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setToken(token);
        resetToken.setUser(user);
resetToken.setExpiryDate(LocalDateTime.now().plusMinutes(30));
        tokenRepository.save(resetToken);

        return token;
    }
    @Transactional
    public void resetPassword(String token, String newPassword) {
if (token == null || token.isBlank()) {
    throw new IllegalArgumentException(                         "Invalid reset link");
}
        PasswordResetToken resetToken = tokenRepository
                .findByToken(token)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid reset link"));

        if (resetToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            tokenRepository.delete(resetToken);
            throw new IllegalArgumentException("Reset link has expired");
        }

        if (newPassword == null || newPassword.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters");
        }

        User user = resetToken.getUser();

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        tokenRepository.deleteByUserId(user.getId());
    }

    }   
