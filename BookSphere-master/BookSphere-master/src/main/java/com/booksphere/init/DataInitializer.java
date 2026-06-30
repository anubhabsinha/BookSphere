package com.booksphere.init;

import com.booksphere.model.User;
import com.booksphere.service.UserService;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Creates the default admin user on first startup if no users exist yet.
 *
 * <p>Default credentials: admin / admin123 (change immediately in production!)</p>
 *
 * <p>{@code @PostConstruct} runs once after all dependencies are injected.
 * Because this bean depends on {@code UserService} → {@code UserDao} →
 * {@code SessionFactory}, Spring guarantees the SessionFactory (and
 * therefore the database schema via hbm2ddl.auto=update) is ready before
 * this method fires.</p>
 */
@Component
@Order(1)
public class DataInitializer {

    private static final Logger LOG = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired private UserService userService;

    @PostConstruct
    public void init() {
        if (userService.findByUsername("admin") == null) {
            LOG.info("BookSphere :: Creating default admin user");
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword("admin123");   // UserServiceImpl.save() hashes this with BCrypt
            admin.setFullName("System Administrator");
            admin.setRole("ADMIN");
            admin.setActive(true);
            userService.save(admin);
            LOG.info("BookSphere :: Default admin created (username=admin, password=admin123)");
        }
    }
}
