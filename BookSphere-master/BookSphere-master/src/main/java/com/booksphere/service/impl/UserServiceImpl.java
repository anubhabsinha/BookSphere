package com.booksphere.service.impl;

import com.booksphere.dao.UserDao;
import com.booksphere.dto.AuthenticatedUser;
import com.booksphere.model.User;
import com.booksphere.service.UserService;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private static final Logger LOG = LoggerFactory.getLogger(UserServiceImpl.class);

    @Autowired private UserDao userDao;

    @Value("${bcrypt.strength:12}")
    private int bcryptStrength;

    /**
     * Verifies credentials using BCrypt's constant-time comparison.
     * BCrypt.checkpw is intentionally slow — this is the defence against brute force.
     * Returns null on failure so the controller can show a generic "Invalid credentials" message
     * (never reveal whether the username or password was wrong — that leaks user enumeration info).
     */
    @Override
    @Transactional(readOnly = true)
    public AuthenticatedUser authenticate(String username, String rawPassword) {
        LOG.info("BookSphere :: authenticate({})", username);
        User user = userDao.findByUsername(username);
        if (user == null || !user.isActive()) {
            LOG.warn("BookSphere :: Login failed — user not found or inactive: {}", username);
            return null;
        }
        if (!BCrypt.checkpw(rawPassword, user.getPassword())) {
            LOG.warn("BookSphere :: Login failed — wrong password for: {}", username);
            return null;
        }
        LOG.info("BookSphere :: Login success for: {}", username);
        return new AuthenticatedUser(user.getId(), user.getUsername(), user.getFullName(), user.getRole());
    }

    @Override
    @Transactional(readOnly = true)
    public User findByUsername(String username) {
        return userDao.findByUsername(username);
    }

    @Override
    public void save(User user) {
        LOG.info("BookSphere :: Saving user: {}", user.getUsername());
        // Hash the password if it looks like a raw plaintext (does not start with $2a$)
        if (!user.getPassword().startsWith("$2a$")) {
            user.setPassword(BCrypt.hashpw(user.getPassword(), BCrypt.gensalt(bcryptStrength)));
        }
        userDao.save(user);
    }
}
