package com.example.webhooksite;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Properties;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * WHSITE-1: DB credentials must come from the environment via a placeholder with
 * no default, so the prod profile fails fast when they are unset.
 */
class DatasourceCredentialsConfigTest {

    private static final String PLACEHOLDER = "\\$\\{[A-Za-z0-9_.]+\\}"; // no ":default"

    @ParameterizedTest
    @ValueSource(strings = {
        "src/main/resources/application.properties",
        "src/main/resources/application-prod.properties"})
    void datasourceCredentialsArePlaceholdersWithoutDefault(String file) throws Exception {
        Properties p = new Properties();
        try (InputStream in = new FileInputStream(file)) {
            p.load(in);
        }
        for (String key : new String[] {"spring.datasource.username", "spring.datasource.password"}) {
            String v = p.getProperty(key);
            assertTrue(v != null && v.trim().matches(PLACEHOLDER),
                file + ": " + key + " must be a ${ENV} placeholder with no default (literal value found)");
        }
    }
}
