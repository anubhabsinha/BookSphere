package com.booksphere.config;

import com.booksphere.interceptor.AuthInterceptor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Controller;
import org.springframework.web.servlet.config.annotation.DefaultServletHandlerConfigurer;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.view.freemarker.FreeMarkerConfigurer;
import org.springframework.web.servlet.view.freemarker.FreeMarkerViewResolver;

import java.util.Properties;

/**
 * Servlet (child) ApplicationContext — web-tier beans.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Enable Spring MVC ({@code @EnableWebMvc})</li>
 *   <li>Configure FreeMarker as the view engine</li>
 *   <li>Register the {@link AuthInterceptor} for session-based auth</li>
 *   <li>Serve static files and delegate unknown paths to Tomcat's default servlet</li>
 * </ul>
 * </p>
 *
 * <p>{@code @EnableWebMvc} MUST be in the servlet context only.  Placing it in
 * {@link AppConfig} (root context) activates MVC infrastructure there and causes
 * duplicated {@code HandlerMapping} beans with unpredictable routing results.</p>
 */
@Configuration
@EnableWebMvc
@ComponentScan(
        basePackages = "com.booksphere.controller",
        includeFilters = @ComponentScan.Filter(Controller.class)
)
public class WebConfig implements WebMvcConfigurer {

    private static final Logger LOG = LoggerFactory.getLogger(WebConfig.class);

    /**
     * AuthInterceptor lives in the ROOT context (scanned by AppConfig).
     * The servlet context is a child of the root context, so @Autowired here
     * resolves by searching the servlet context first, then the parent — it
     * finds AuthInterceptor in the root context.  This parent-child lookup is
     * automatic and requires no special configuration.
     */
    @Autowired
    private AuthInterceptor authInterceptor;

    // ── FreeMarker Configuration ─────────────────────────────────────────────

    /**
     * FreeMarkerConfigurer — registers FreeMarker with Spring and sets the
     * directory where template files (.ftlh) are stored.
     *
     * <p>Template loader paths:
     * <ol>
     *   <li>{@code "/WEB-INF/views/"} — our application templates (relative to
     *       the Servlet context root, i.e. the webapp/ directory)</li>
     *   <li>{@code "classpath:/"} — the classpath root, which includes
     *       {@code spring.ftl} bundled inside {@code spring-webmvc.jar}.
     *       This makes {@code <#import "/spring.ftl" as spring/>} work in
     *       form templates for data binding and error display.</li>
     * </ol>
     * </p>
     *
     * <p>FreeMarker settings:
     * <ul>
     *   <li>{@code default_encoding} — source encoding of template files</li>
     *   <li>{@code output_encoding}  — encoding of the rendered HTML response</li>
     *   <li>{@code template_exception_handler=rethrow} — surfaces template errors
     *       as exceptions (rather than silently writing an error comment into the
     *       page), which lets our {@code GlobalExceptionHandler} catch them.</li>
     *   <li>{@code number_format=computer} — prevents FreeMarker from formatting
     *       numbers with locale-specific grouping separators (e.g. 1,234 vs 1234),
     *       which would break numeric form field values.</li>
     * </ul>
     * </p>
     */
    @Bean
    public FreeMarkerConfigurer freeMarkerConfigurer() {
        LOG.info("BookSphere :: Configuring FreeMarker template engine");

        FreeMarkerConfigurer configurer = new FreeMarkerConfigurer();
        configurer.setTemplateLoaderPaths("/WEB-INF/views/", "classpath:/");

        Properties settings = new Properties();
        settings.setProperty("default_encoding", "UTF-8");
        settings.setProperty("output_encoding", "UTF-8");
        settings.setProperty("template_exception_handler", "rethrow");
        settings.setProperty("number_format", "computer");
        configurer.setFreemarkerSettings(settings);

        return configurer;
    }

    /**
     * FreeMarkerViewResolver — maps a controller's return String to a .ftlh file.
     *
     * <p>Example: controller returns {@code "students/list"} →
     * resolver prepends nothing (path already includes sub-folder) and appends
     * {@code ".ftlh"} → FreeMarker loads {@code /WEB-INF/views/students/list.ftlh}
     * from the loader path configured above.</p>
     *
     * <p>{@code setExposeSpringMacroHelpers(true)} (the default) exposes
     * {@code springMacroRequestContext} which is used internally by spring.ftl
     * for form binding and message resolution.</p>
     */
    @Bean
    public FreeMarkerViewResolver freeMarkerViewResolver() {
        FreeMarkerViewResolver resolver = new FreeMarkerViewResolver();
        resolver.setSuffix(".ftlh");
        resolver.setContentType("text/html;charset=UTF-8");
        // Do NOT call setExposeSessionAttributes(true).
        // AuthInterceptor.postHandle() already adds loggedInUser (and ctx) to
        // every ModelAndView explicitly.  Enabling session exposure would cause
        // AbstractTemplateView to copy the session attribute into the model a
        // second time and throw:
        //   "Cannot expose session attribute 'loggedInUser' because of an
        //    existing model object of the same name"


        /*
        *
        * The Purpose: It makes a special object called springMacroRequestContext available inside your .ftlh templates.

Why you need it: Without this, you couldn't use the standard Spring Form Macros. In your templates, you might want to do something like this:*/
        resolver.setExposeSpringMacroHelpers(true);
        resolver.setOrder(1);
        return resolver;
    }

    // ── Interceptors ─────────────────────────────────────────────────────────

    /**
     * Registers the authentication interceptor.
     *
     * <p>The interceptor is applied to ALL paths ({@code /**}) except:
     * <ul>
     *   <li>{@code /login}, {@code /login/**} — the login page and POST handler</li>
     *   <li>{@code /static/**} — CSS, JS, and image files</li>
     * </ul>
     * Tomcat's default servlet handles {@code /index.jsp} directly (it's a JSP
     * file in the webapp root, not routed through DispatcherServlet), so no
     * exclusion is needed for the landing page.
     * </p>
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/", "/login", "/login/**", "/register", "/static/**");
    }

    // ── Static Resources ─────────────────────────────────────────────────────

    /**
     * Serves files from {@code /static/} without going through any controller.
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/static/**")
                .addResourceLocations("/static/");
    }

    /**
     * Enables Tomcat's default servlet as a fallback for paths that no Spring
     * handler claims.  Without this, a request for {@code /index.jsp} would hit
     * DispatcherServlet, find no {@code @RequestMapping}, and return HTTP 404.
     * With it, the request is forwarded to Tomcat's {@code DefaultServlet} which
     * serves static files and JSPs from the webapp root.
     */
    @Override
    public void configureDefaultServletHandling(DefaultServletHandlerConfigurer configurer) {
        configurer.enable();
    }
}
