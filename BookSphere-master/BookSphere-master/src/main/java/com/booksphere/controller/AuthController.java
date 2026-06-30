package com.booksphere.controller;

import com.booksphere.dto.AuthenticatedUser;
import com.booksphere.interceptor.AuthInterceptor;
import com.booksphere.model.User;
import com.booksphere.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private static final Logger LOG = LoggerFactory.getLogger(AuthController.class);

    @Autowired private UserService userService;

    @GetMapping("/login")
    public String showLoginPage(@RequestParam(name = "error", required = false) String error, Model model) {
        if (error != null) model.addAttribute("loginError", "Invalid username or password.");
        return "redirect:/";
    }

    @PostMapping("/login")
    public String processLogin(@RequestParam(name = "username") String username,
                               @RequestParam(name = "password") String password,
                               @RequestParam(name = "from", required = false) String from,
                               HttpSession session) {

        LOG.info("BookSphere :: Login attempt for user: {}", username);
        AuthenticatedUser user = userService.authenticate(username, password);

        if (user == null) {
            // If the request came from the landing page, redirect back there with the error flag
            return "home".equals(from) ? "redirect:/?loginError=true" : "redirect:/login?error";
        }

        session.setAttribute(AuthInterceptor.SESSION_KEY, user);
        session.setMaxInactiveInterval(3600);
        LOG.info("BookSphere :: Session created for: {}", user.getUsername());
        return "redirect:/dashboard";
    }

    @PostMapping("/register")
    public String register(@RequestParam(name = "username")        String username,
                           @RequestParam(name = "fullName")        String fullName,
                           @RequestParam(name = "password")        String password,
                           @RequestParam(name = "confirmPassword") String confirmPassword) {

        LOG.info("BookSphere :: Registration attempt for username: {}", username);

        if (!password.equals(confirmPassword)) {
            return "redirect:/?regError=PASSWORD_MISMATCH";
        }
        if (userService.findByUsername(username) != null) {
            LOG.warn("BookSphere :: Registration failed — username already taken: {}", username);
            return "redirect:/?regError=USERNAME_TAKEN";
        }

        try {
            User newUser = new User();
            newUser.setUsername(username);
            newUser.setFullName(fullName);
            newUser.setPassword(password);  // UserServiceImpl.save() hashes it with BCrypt
            newUser.setRole("LIBRARIAN");
            userService.save(newUser);
            LOG.info("BookSphere :: New user registered: {}", username);
        } catch (Exception e) {
            LOG.error("BookSphere :: Registration failed for {}: {}", username, e.getMessage(), e);
            return "redirect:/?regError=SAVE_FAILED";
        }

        return "redirect:/?registered=true";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        String username = "";
        AuthenticatedUser user = (AuthenticatedUser) session.getAttribute(AuthInterceptor.SESSION_KEY);
        if (user != null) username = user.getUsername();
        session.invalidate();
        LOG.info("BookSphere :: User logged out: {}", username);
        return "redirect:/";
    }
}
