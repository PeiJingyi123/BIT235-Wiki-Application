package edu.bit235.wiki.service;

import java.util.Optional;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import edu.bit235.wiki.model.User;
import edu.bit235.wiki.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public boolean authenticate(String username, String rawPassword) {
        if (username == null || username.isBlank() || rawPassword == null || rawPassword.isBlank()) {
            return false;
        }
        Optional<User> found = userRepository.findByUsername(username.trim());
        return found.isPresent() && passwordEncoder.matches(rawPassword, found.get().getPasswordHash());
    }

    public boolean usernameExists(String username) {
        return username != null && userRepository.findByUsername(username.trim()).isPresent();
    }

    public String register(String username, String password, String confirmPassword) {
        if (username == null || username.trim().length() < 3) {
            return "Username must be at least 3 characters.";
        }
        if (password == null || password.length() < 4) {
            return "Password must be at least 4 characters.";
        }
        if (!password.equals(confirmPassword)) {
            return "Passwords do not match.";
        }
        if (usernameExists(username)) {
            return "That username is already taken. Choose another one.";
        }
        userRepository.save(new User(username.trim(), passwordEncoder.encode(password)));
        return null;
    }

    public String hashPassword(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }
}
