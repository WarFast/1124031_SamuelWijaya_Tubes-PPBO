package com.bloodbank.ui;

import com.bloodbank.model.User;

public interface Navigator {
    void showLogin();

    void showRegister();

    void showHome(User user);
}
