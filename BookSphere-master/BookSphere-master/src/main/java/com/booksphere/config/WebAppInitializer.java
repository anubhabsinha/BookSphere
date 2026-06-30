package com.booksphere.config;

/**
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │  WebAppInitializer — The Entry Point for the Entire Web Application    │
 * │                                                                         │
 * │  In a traditional Spring MVC project you would configure the           │
 * │  DispatcherServlet inside web.xml like this:                           │
 * │                                                                         │
 * │    <servlet>                                                            │
 * │      <servlet-name>dispatcher</servlet-name>                           │
 * │      <servlet-class>                                                    │
 * │        org.springframework.web.servlet.DispatcherServlet               │
 * │      </servlet-class>                                                   │
 * │      <init-param>                                                       │
 * │        <param-name>contextConfigLocation</param-name>                  │
 * │        <param-value>/WEB-INF/dispatcher-servlet.xml</param-value>      │
 * │      </init-param>                                                      │
 * │      <load-on-startup>1</load-on-startup>                              │
 * │    </servlet>                                                           │
 * │    <servlet-mapping>                                                    │
 * │      <servlet-name>dispatcher</servlet-name>                           │
 * │      <url-pattern>/</url-pattern>                                      │
 * │    </servlet-mapping>                                                   │
 * │                                                                         │
 * │  This class replaces ALL of that XML.                                  │
 * │                                                                         │
 * │  HOW IT WORKS:                                                          │
 * │  Servlet 3.0 (Jakarta Servlet 5.0+) introduced the                     │
 * │  ServletContainerInitializer SPI.  When Tomcat starts, it scans the    │
 * │  WAR's classpath for implementations of that interface.  Spring ships   │
 * │  SpringServletContainerInitializer (in spring-web) which in turn        │
 * │  discovers all classes that implement WebApplicationInitializer and     │
 * │  calls their onStartup() method.                                        │
 * │                                                                         │
 * │  AbstractAnnotationConfigDispatcherServletInitializer is a convenient  │
 * │  base class that implements WebApplicationInitializer and handles all  │
 * │  the boilerplate of creating two Spring ApplicationContexts:           │
 * │                                                                         │
 * │    ROOT context  (AppConfig)  — infrastructure beans:                  │
 * │                                  DataSource, Hibernate, Services, DAOs │
 * │                                                                         │
 * │    SERVLET context (WebConfig) — web-tier beans:                       │
 * │                                  Controllers, View Resolvers, Handlers  │
 * │                                                                         │
 * │  The ROOT context is the parent of the SERVLET context, so web beans   │
 * │  can inject service beans but not the other way around.                │
 * └─────────────────────────────────────────────────────────────────────────┘
 */

import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

/**
 * Bootstraps the Spring MVC DispatcherServlet programmatically.
 *
 * <p>Tomcat discovers this class via the Servlet 3.0 SPI at startup —
 * no web.xml DispatcherServlet declaration is needed.</p>
 */
public class WebAppInitializer
        extends AbstractAnnotationConfigDispatcherServletInitializer {

    /**
     * Returns configuration classes for the ROOT ApplicationContext.
     *
     * <p>The root context holds infrastructure beans that are shared across
     * the entire application:  DataSource, SessionFactory, transaction manager,
     * service layer beans, and DAO beans.</p>
     *
     * <p>These beans outlive any single HTTP request and are created once
     * when the application starts.</p>
     */
    @Override
    protected Class<?>[] getRootConfigClasses() {
        // AppConfig defines DataSource, Hibernate, and @Service / @Repository beans.
        return new Class<?>[]{ AppConfig.class };
    }

    /**
     * Returns configuration classes for the SERVLET ApplicationContext.
     *
     * <p>The servlet context holds web-tier beans: controllers, view resolvers,
     * static resource handlers, etc.  It is a child of the root context, so
     * controllers can @Autowired services from the root context.</p>
     */
    @Override
    protected Class<?>[] getServletConfigClasses() {
        // WebConfig enables @EnableWebMvc and defines the view resolver.
        return new Class<?>[]{ WebConfig.class };
    }

    /**
     * Maps the DispatcherServlet to URL pattern(s).
     *
     * <p>{@code "/"} means "handle every request that no other servlet claims".
     * This is the standard mapping for a Spring MVC front-controller.
     * Static files (CSS, JS, images) need special handling — see
     * WebConfig.addResourceHandlers().</p>
     *
     * <p>DO NOT use "/*" — that would intercept JSP rendering requests, which
     * must be handled by Tomcat's built-in JspServlet, not DispatcherServlet.</p>
     */
    @Override
    protected String[] getServletMappings() {
        return new String[]{ "/" };
    }
}
