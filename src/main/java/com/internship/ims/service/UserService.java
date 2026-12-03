package com.internship.ims.service;

import com.internship.ims.dto.RegistrationDto;
import com.internship.ims.entity.User;
import com.internship.ims.exception.UserAlreadyExistsException;
import com.internship.ims.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       EmailService emailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    public User registerUser(RegistrationDto dto) {
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new UserAlreadyExistsException("Email already registered: " + dto.getEmail());
        }

        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }

        User user = User.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .role(dto.getRole())
                .active(true)
                .phone(dto.getPhone())
                .portfolioLink(dto.getPortfolioLink())
                .companyName(dto.getCompanyName())
                .build();

        User saved = userRepository.save(user);
        emailService.sendWelcomeEmail(saved.getEmail(), saved.getName());
        return saved;
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public User updateProfile(User user) {
        return userRepository.save(user);
    }

    public List<User> getAllStudents() {
        return userRepository.findByRole(User.Role.STUDENT);
    }

    public List<User> getAllEmployers() {
        return userRepository.findByRole(User.Role.EMPLOYER);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public void toggleUserStatus(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setActive(!user.isActive());
        userRepository.save(user);
    }

    public long countStudents() {
        return userRepository.countByRole(User.Role.STUDENT);
    }

    public long countEmployers() {
        return userRepository.countByRole(User.Role.EMPLOYER);
    }

    public long countAll() {
        return userRepository.count();
    }

    // Initialize default admin if not exists
    @Transactional
    public void createDefaultAdminIfNotExists() {
        if (!userRepository.existsByEmail("admin@ims.com")) {
            User admin = User.builder()
                    .name("System Admin")
                    .email("admin@ims.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(User.Role.ADMIN)
                    .active(true)
                    .build();
            userRepository.save(admin);
        }
    }
}
