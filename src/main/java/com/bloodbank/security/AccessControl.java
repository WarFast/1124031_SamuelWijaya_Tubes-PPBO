package com.bloodbank.security;

import com.bloodbank.exception.AccessDeniedException;
import com.bloodbank.model.Role;
import com.bloodbank.model.User;
public class AccessControl {

    public static void require(User user, Role role) throws AccessDeniedException {
        if (user == null || user.getRole() != role) {
            throw new AccessDeniedException("Akses ditolak: fitur ini hanya untuk " + role.getLabel() + ".");
        }
    }
}
