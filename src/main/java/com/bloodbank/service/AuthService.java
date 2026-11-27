package com.bloodbank.service;

import com.bloodbank.exception.AuthenticationException;
import com.bloodbank.exception.BloodBankException;
import com.bloodbank.exception.ValidationException;
import com.bloodbank.model.BloodGroup;
import com.bloodbank.model.User;
import com.bloodbank.repository.UserRepository;
import com.bloodbank.security.PasswordUtil;

public class AuthService {
    private final UserRepository users;

    public AuthService(UserRepository users) {
        this.users = users;
    }

    public User login(String username, String password) throws BloodBankException {
        User user = users.findByUsername(username.trim().toLowerCase());
        if (user == null || !user.getPasswordHash().equals(PasswordUtil.hash(user.getUsername(), password))) {
            throw new AuthenticationException("Username atau password salah.");
        }
        return user;
    }

    public void registerDonor(String username, String fullName, String password, BloodGroup group)
            throws BloodBankException {
        String name = username.trim().toLowerCase();
        if (name.length() < 4) {
            throw new ValidationException("Username minimal 4 karakter.");
        }
        if (fullName.trim().isEmpty()) {
            throw new ValidationException("Nama lengkap wajib diisi.");
        }
        if (password.length() < 6) {
            throw new ValidationException("Password minimal 6 karakter.");
        }
        if (users.findByUsername(name) != null) {
            throw new ValidationException("Username '" + name + "' sudah dipakai.");
        }
        users.insertDonor(name, PasswordUtil.hash(name, password), fullName.trim(), group);
    }
}
