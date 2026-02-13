package com.unitask.service;

import com.unitask.dao.UserDao;
import com.unitask.model.User;

public class AuthService {
    private final UserDao userDao = new UserDao();

    public User register(String email, String password) throws Exception {
        if (email == null || !email.contains("@")) throw new IllegalArgumentException("Invalid email");
        if (password == null || password.length() < 4) throw new IllegalArgumentException("Password too short (min 4)");
        if (userDao.emailExists(email)) throw new IllegalArgumentException("Email already exists");

        return userDao.createUser(email, password);
    }

    public User login(String email, String password) throws Exception {
        User u = userDao.findByEmailAndPassword(email, password);
        if (u == null) throw new IllegalArgumentException("Wrong email or password");
        return u;
    }
}
