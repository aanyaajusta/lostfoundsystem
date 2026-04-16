package com.nmims.lostfound.service;

import com.nmims.lostfound.model.User;
import com.nmims.lostfound.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Register user
    public User registerUser(String name, String email, String password, String role, String phone) {

        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email);

        // ✅ FIX: encode password
        user.setPassword(passwordEncoder.encode(password));

        // ✅ FIX: handle lowercase/uppercase role safely
        user.setRole(User.Role.valueOf(role.toUpperCase()));

        user.setPhone(phone);

        return userRepository.save(user);
    }

    // Find user
    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }
}
