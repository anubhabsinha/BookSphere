package com.booksphere.init;

import jakarta.annotation.PostConstruct;
import org.hibernate.SessionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Runs {@code data.sql} from the classpath when {@code seed.data.enabled=true}
 * in {@code application.properties}.
 *
 * <p>Toggle in application.properties (no env-var or code change needed):
 * <pre>
 *   seed.data.enabled=true   # run data.sql on next startup
 *   seed.data.enabled=false  # skip (default)
 * </pre>
 *
 * <p>The script is <strong>idempotent</strong>: it TRUNCATEs all sample-data
 * tables (with FK checks disabled) before re-inserting, so running it multiple
 * times always produces the same final state.  The {@code users} table is
 * intentionally left untouched — the admin account created by
 * {@link DataInitializer} must survive re-seeding.</p>
 *
 * <p>{@code @Order(2)} ensures this runs <em>after</em> {@link DataInitializer}
 * ({@code @Order(1)}), so Hibernate schema + admin user are both ready.</p>
 *
 * <p>Injecting {@link SessionFactory} creates an explicit Spring dependency on
 * {@code LocalSessionFactoryBean}, guaranteeing {@code hbm2ddl.auto=update}
 * has finished (all tables exist) before {@code @PostConstruct} fires.</p>
 */
@Component
@Order(2)
public class DataSeeder {

    private static final Logger LOG = LoggerFactory.getLogger(DataSeeder.class);

    private static final String SCRIPT_PATH = "data.sql";

    /**
     * Read from application.properties via AppConfig's @PropertySource.
     * Defaults to false if the key is absent.
     */
    @Value("${seed.data.enabled:false}")
    private boolean seedEnabled;

    /**
     * Forces Spring to fully initialise LocalSessionFactoryBean
     * (hbm2ddl.auto=update) before this bean's @PostConstruct runs.
     * Never used directly — the dependency is the point.
     */
    @Autowired
    @SuppressWarnings("unused")
    private SessionFactory sessionFactory;

    @Autowired
    private DataSource dataSource;

    @PostConstruct
    public void seed() {
        LOG.info("BookSphere :: DataSeeder — seed.data.enabled={}", seedEnabled);

        if (!seedEnabled) {
            LOG.info("BookSphere :: DataSeeder skipped (set seed.data.enabled=true in application.properties to enable)");
            return;
        }

        LOG.info("BookSphere :: DataSeeder starting — loading {}", SCRIPT_PATH);

        ClassPathResource resource = new ClassPathResource(SCRIPT_PATH);
        if (!resource.exists()) {
            LOG.warn("BookSphere :: DataSeeder — {} not found on classpath, skipping", SCRIPT_PATH);
            return;
        }

        List<String> statements = parseStatements(resource);
        if (statements.isEmpty()) {
            LOG.warn("BookSphere :: DataSeeder — no executable statements found in {}", SCRIPT_PATH);
            return;
        }

        int executed = 0;
        int skipped  = 0;

        try (Connection conn = dataSource.getConnection();
             Statement  stmt = conn.createStatement()) {

            conn.setAutoCommit(false);

            for (String sql : statements) {
                try {
                    stmt.execute(sql);
                    executed++;
                } catch (SQLException e) {
                    LOG.warn("BookSphere :: DataSeeder — skipping statement ({}): {}",
                             e.getMessage(), abbreviate(sql, 80));
                    skipped++;
                }
            }

            conn.commit();
            LOG.info("BookSphere :: DataSeeder complete — {} executed, {} skipped", executed, skipped);

        } catch (Exception e) {
            LOG.error("BookSphere :: DataSeeder failed — {}", e.getMessage(), e);
        }
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    /**
     * Reads the SQL file and splits on {@code ;} into individual statements.
     * Strips {@code --} line comments and blank lines.
     */
    private List<String> parseStatements(ClassPathResource resource) {
        List<String> statements = new ArrayList<>();
        StringBuilder current   = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {

            String line;
            while ((line = reader.readLine()) != null) {
                int commentIdx = line.indexOf("--");
                if (commentIdx >= 0) {
                    line = line.substring(0, commentIdx);
                }
                line = line.strip();
                if (line.isEmpty()) continue;

                current.append(line).append(' ');

                if (line.endsWith(";")) {
                    String sql = current.toString().strip();
                    statements.add(sql.substring(0, sql.length() - 1).strip());
                    current.setLength(0);
                }
            }

            String leftover = current.toString().strip();
            if (!leftover.isEmpty()) {
                statements.add(leftover);
            }

        } catch (Exception e) {
            LOG.error("BookSphere :: DataSeeder — could not read {}: {}", SCRIPT_PATH, e.getMessage(), e);
        }

        return statements;
    }

    private static String abbreviate(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max) + "…";
    }
}
