package com.booksphere.dao;

import com.booksphere.model.User;

public interface UserDao {
    User findByUsername(String username);
    void save(User user);
}
