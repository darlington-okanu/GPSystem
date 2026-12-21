package service;

import auth.User;
import auth.UserRole;

public class AuthService {

    public User login(String username, String password) {

        if ("admin".equals(username) && "admin123".equals(password)) {
            return new User(username, UserRole.ADMIN);
        }

        if ("gp".equals(username) && "gp123".equals(password)) {
            return new User(username, UserRole.GP);
        }

        if ("nurse".equals(username) && "nurse123".equals(password)) {
            return new User(username, UserRole.NURSE);
        }

        return null;
    }
}