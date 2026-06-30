package com.booksphere.interceptor;

import com.booksphere.dto.AuthenticatedUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

/**
 * Authentication interceptor — guards every route except the login page.
 *
 * <p>Spring MVC interceptors wrap every controller method the same way that
 * Servlet filters wrap every HTTP request, except interceptors have access to
 * the Spring handler (controller method) and the resolved {@link ModelAndView}.
 * Three hook points are available:
 * <ol>
 *   <li>{@code preHandle}  — runs BEFORE the controller.  Return {@code false}
 *       to abort the request (redirect to login).</li>
 *   <li>{@code postHandle} — runs AFTER the controller but BEFORE the view is
 *       rendered.  We use this to inject the logged-in user into every model so
 *       templates can display {@code ${loggedInUser.fullName}} without each
 *       controller having to add it manually.</li>
 *   <li>{@code afterCompletion} — runs after the view is rendered.  Good for
 *       cleanup and logging.</li>
 * </ol>
 * </p>
 *
 * <p>This interceptor is a {@code @Component} so it lives in the root
 * ApplicationContext (scanned by {@code AppConfig}).  {@code WebConfig}
 * autowires it from the parent context and registers it with the interceptor
 * registry.</p>
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private static final Logger LOG = LoggerFactory.getLogger(AuthInterceptor.class);

    /** Session attribute key where the authenticated user is stored after login. */
    public static final String SESSION_KEY = "loggedInUser";

    /**
     * Gate-checks every request before the controller runs.
     *
     * @return {@code true}  — let the request proceed to the controller.
     *         {@code false} — abort here; the response has already been redirected.
     */
    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        HttpSession session = request.getSession(false);  // false = don't create a new session
        boolean loggedIn = (session != null && session.getAttribute(SESSION_KEY) != null);

        if (!loggedIn) {
            LOG.warn("BookSphere :: Unauthenticated access attempt → {} — redirecting to login",
                     request.getRequestURI());
            response.sendRedirect(request.getContextPath() + "/login");
            return false;  // ← stops the request here; controller is NOT called
        }

        return true;  // ← request proceeds normally
    }

    /**
     * Injects shared model attributes after the controller runs but before the
     * FreeMarker template is rendered.
     *
     * <p>Every FreeMarker template in BookSphere can reference:
     * <ul>
     *   <li>{@code ${loggedInUser.fullName}} — logged-in user's display name</li>
     *   <li>{@code ${ctx}} — the Tomcat context path (e.g. {@code /booksphere})</li>
     * </ul>
     * Without this hook every controller method would need to add these attributes
     * manually, duplicating boilerplate across 30+ handler methods.</p>
     */
    @Override
    public void postHandle(HttpServletRequest request,
                           HttpServletResponse response,
                           Object handler,
                           ModelAndView modelAndView) {

        if (modelAndView == null) return;  // redirects have no ModelAndView

        HttpSession session = request.getSession(false);
        if (session != null) {
            AuthenticatedUser user = (AuthenticatedUser) session.getAttribute(SESSION_KEY);
            // loggedInUser is also exposed via FreeMarkerViewResolver.setExposeSessionAttributes(true),
            // but we add it here explicitly so controllers can also reference it via the Model.
            modelAndView.addObject("loggedInUser", user);
        }

        // Convenience: context path available in every template as ${ctx}
        modelAndView.addObject("ctx", request.getContextPath());
    }

    @Override
    public void afterCompletion(HttpServletRequest request,
                                HttpServletResponse response,
                                Object handler,
                                Exception ex) {
        if (ex != null) {
            LOG.error("BookSphere :: Exception during request {} — {}",
                      request.getRequestURI(), ex.getMessage(), ex);
        }
    }
}
