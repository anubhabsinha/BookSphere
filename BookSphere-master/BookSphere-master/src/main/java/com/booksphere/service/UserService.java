package com.booksphere.service;

import com.booksphere.dto.AuthenticatedUser;
import com.booksphere.model.User;

public interface UserService {
    /** Returns an AuthenticatedUser on success, or null if credentials are wrong. */
    AuthenticatedUser authenticate(String username, String rawPassword);
    User findByUsername(String username);
    void save(User user);
}
