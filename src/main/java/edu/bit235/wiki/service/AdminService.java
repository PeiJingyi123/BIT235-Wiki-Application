package edu.bit235.wiki.service;

import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import edu.bit235.wiki.model.Admin;
import edu.bit235.wiki.repository.AdminRepository;

@Service
public class AdminService {

    private final AdminRepository adminRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AdminService(AdminRepository adminRepository) {
        this.adminRepository = adminRepository;
    }

    public boolean authenticate(String username, String rawPassword) {
        if (username == null || username.isBlank() || rawPassword == null || rawPassword.isBlank()) {
            return false;
        }
        Optional<Admin> found = adminRepository.findByUsername(username.trim());
        return found.isPresent() && passwordEncoder.matches(rawPassword, found.get().getPasswordHash());
    }

    public String hashPassword(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    public Optional<Admin> findByUsername(String username) {
        return adminRepository.findByUsername(username);
    }

    public List<Admin> findAll() {
        return adminRepository.findAll();
    }

    public Optional<Admin> findById(Long id) {
        return adminRepository.findById(id);
    }

    public boolean usernameExists(String username) {
        return username != null && adminRepository.findByUsername(username.trim()).isPresent();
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
        adminRepository.save(new Admin(username.trim(), passwordEncoder.encode(password)));
        return null;
    }

    public void deleteById(Long id) {
        adminRepository.deleteById(id);
    }
}
