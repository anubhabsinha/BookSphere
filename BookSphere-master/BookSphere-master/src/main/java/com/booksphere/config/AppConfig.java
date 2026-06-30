package com.booksphere.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.hibernate.cfg.AvailableSettings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.PropertySource;
import org.springframework.orm.hibernate5.HibernateTransactionManager;
import org.springframework.orm.hibernate5.LocalSessionFactoryBean;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.Properties;

/**
 * Root ApplicationContext configuration — infrastructure beans only.
 *
 * <p>All environment-specific values (URLs, credentials, pool sizes) are read
 * from {@code application.properties} via {@code @Value}.  No hard-coded
 * strings appear in this class — changing environments means changing one file,
 * not recompiling Java code.</p>
 *
 * <p>Beans defined here are available application-wide.  @Controller classes
 * and @Configuration classes are excluded from the component scan so they
 * remain in the servlet (child) context managed by {@link WebConfig}.</p>
 */
@Configuration
@EnableTransactionManagement   // activates @Transactional AOP proxy
@PropertySource("classpath:application.properties")  // loads application.properties into Environment
@ComponentScan(
        basePackages = "com.booksphere",
        excludeFilters = {
                // Controllers belong in the servlet context (WebConfig), not here.
                @ComponentScan.Filter(type = FilterType.ANNOTATION, classes = Controller.class),
                // @Configuration classes would activate @EnableWebMvc in the root context
                // if not excluded — causing duplicate MVC setup and routing bugs.
                @ComponentScan.Filter(type = FilterType.ANNOTATION, classes = Configuration.class)
        }
)
public class AppConfig {

    private static final Logger LOG = LoggerFactory.getLogger(AppConfig.class);

    // ── Injected from application.properties ─────────────────────────────────
    // Spring reads these from the Environment populated by @PropertySource above.
    // ${placeholder} syntax resolves at bean creation time — not at compile time.

    @Value("${db.driver}")      private String dbDriver;
    @Value("${db.url}")         private String dbUrl;
    @Value("${db.username}")    private String dbUsername;
    @Value("${db.password}")    private String dbPassword;

    @Value("${hikari.pool-name}")          private String hikariPoolName;
    @Value("${hikari.maximum-pool-size}")  private int    hikariMaxPoolSize;
    @Value("${hikari.minimum-idle}")       private int    hikariMinIdle;
    @Value("${hikari.connection-timeout}") private long   hikariConnectionTimeout;
    @Value("${hikari.idle-timeout}")       private long   hikariIdleTimeout;
    @Value("${hikari.max-lifetime}")       private long   hikariMaxLifetime;

    @Value("${hibernate.dialect}")                    private String hibernateDialect;
    @Value("${hibernate.show_sql}")                   private String hibernateShowSql;
    @Value("${hibernate.format_sql}")                 private String hibernateFormatSql;
    @Value("${hibernate.hbm2ddl.auto}")               private String hibernateHbm2ddl;
    @Value("${hibernate.physical_naming_strategy}")   private String hibernateNamingStrategy;
    @Value("${hibernate.jdbc.batch_size}")            private String hibernateBatchSize;

    /**
     * HikariCP DataSource — production-grade connection pool.
     *
     * <p>Unlike {@code DriverManagerDataSource} (which opens a new physical TCP
     * connection on every {@code getConnection()} call), HikariCP maintains a pool
     * of pre-opened connections.  Each request picks up a connection from the pool
     * and returns it when done.  This reduces per-request latency from ~5–20 ms
     * (TCP handshake + MySQL auth) to ~0.1 ms (pool hand-off).</p>
     *
     * <p>HikariCP also monitors for stale connections and replaces them before
     * MySQL's {@code wait_timeout} closes them server-side — eliminating the
     * dreaded "Communications link failure" error on long-idle applications.</p>
     */
    @Bean
    public DataSource dataSource() {
        LOG.info("BookSphere :: Initialising HikariCP pool '{}' → {}", hikariPoolName, dbUrl);

        HikariConfig config = new HikariConfig();
        config.setPoolName(hikariPoolName);
        config.setDriverClassName(dbDriver);
        config.setJdbcUrl(dbUrl);
        config.setUsername(dbUsername);
        config.setPassword(dbPassword);
        config.setMaximumPoolSize(hikariMaxPoolSize);
        config.setMinimumIdle(hikariMinIdle);
        config.setConnectionTimeout(hikariConnectionTimeout);
        config.setIdleTimeout(hikariIdleTimeout);
        config.setMaxLifetime(hikariMaxLifetime);
        // Validates that a pooled connection is still alive before handing it out.
        config.setConnectionTestQuery("SELECT 1");

        return new HikariDataSource(config);
    }

    /**
     * Hibernate SessionFactory — the central Hibernate object.
     *
     * <p>{@code LocalSessionFactoryBean} is a Spring {@code FactoryBean} wrapper.
     * The method returns the wrapper, but Spring calls {@code getObject()} to
     * register the actual {@code SessionFactory} in the context.  When a DAO
     * autowires {@code SessionFactory}, it receives the unwrapped instance.</p>
     *
     * <p>{@code setPackagesToScan} points Hibernate's entity scanner at the model
     * package.  Every class annotated with {@code @Entity} is detected and mapped
     * without any XML hbm files.</p>
     */
    @Bean
    public LocalSessionFactoryBean sessionFactory() {
        LOG.info("BookSphere :: Building Hibernate SessionFactory");

        LocalSessionFactoryBean factory = new LocalSessionFactoryBean();
        factory.setDataSource(dataSource());
        factory.setPackagesToScan("com.booksphere.model");
        factory.setHibernateProperties(hibernateProperties());

        return factory;
    }

    /**
     * Transaction manager — integrates Hibernate with Spring {@code @Transactional}.
     *
     * <p>When a method annotated with {@code @Transactional} is called, Spring's
     * AOP proxy intercepts it, asks this manager to begin a transaction, calls the
     * method, then commits (success) or rolls back (exception).  The Hibernate
     * Session is bound to the current thread so that all DAO calls within the
     * same service method share the same database connection and transaction.</p>
     */
    @Bean
    public HibernateTransactionManager transactionManager() {
        LOG.info("BookSphere :: Wiring HibernateTransactionManager");

        HibernateTransactionManager txManager = new HibernateTransactionManager();
        txManager.setSessionFactory(sessionFactory().getObject());

        return txManager;
    }

    /** Assembles Hibernate properties from the injected @Value fields. */
    private Properties hibernateProperties() {
        Properties props = new Properties();
        props.setProperty(AvailableSettings.DIALECT,                    hibernateDialect);
        props.setProperty(AvailableSettings.SHOW_SQL,                   hibernateShowSql);
        props.setProperty(AvailableSettings.FORMAT_SQL,                 hibernateFormatSql);
        props.setProperty(AvailableSettings.HBM2DDL_AUTO,               hibernateHbm2ddl);
        props.setProperty(AvailableSettings.PHYSICAL_NAMING_STRATEGY,   hibernateNamingStrategy);
        props.setProperty(AvailableSettings.STATEMENT_BATCH_SIZE,       hibernateBatchSize);
        return props;
    }
}
