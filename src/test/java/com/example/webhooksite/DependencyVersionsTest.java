package com.example.webhooksite;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/** Guards against known-vulnerable dependency versions (WHSITE-2) by checking the resolved jars. */
class DependencyVersionsTest {

    private static final Pattern VERSION = Pattern.compile("-(\\d+(?:\\.\\d+)*)(?:-[A-Za-z0-9]+)?\\.jar$");

    private static int[] jarVersion(String className) throws Exception {
        String file = new File(Class.forName(className).getProtectionDomain().getCodeSource().getLocation().toURI())
                .getName();
        Matcher m = VERSION.matcher(file);
        assertTrue(m.find(), "cannot parse version from " + file);
        String[] parts = m.group(1).split("\\.");
        int[] v = new int[parts.length];
        for (int i = 0; i < parts.length; i++) v[i] = Integer.parseInt(parts[i]);
        return v;
    }

    private static boolean atLeast(int[] actual, int... min) {
        for (int i = 0; i < min.length; i++) {
            int a = i < actual.length ? actual[i] : 0;
            if (a != min[i]) return a > min[i];
        }
        return true;
    }

    @Test
    void dependenciesAreAtFixedVersions() throws Exception {
        List<String> bad = new ArrayList<>();
        check(bad, "org.postgresql.Driver", "postgresql", 42, 7, 11);
        check(bad, "org.apache.catalina.startup.Tomcat", "tomcat-embed-core", 10, 1, 58);
        check(bad, "org.springframework.web.servlet.DispatcherServlet", "spring-webmvc", 6, 1, 14);
        check(bad, "org.springframework.web.client.RestClient", "spring-web", 6, 1, 21);
        check(bad, "org.springframework.context.ApplicationContext", "spring-context", 6, 1, 20);
        check(bad, "com.fasterxml.jackson.databind.ObjectMapper", "jackson-databind", 2, 18, 11);
        check(bad, "com.fasterxml.jackson.core.JsonParser", "jackson-core", 2, 18, 11);
        check(bad, "ch.qos.logback.core.Appender", "logback-core", 1, 5, 34);
        check(bad, "org.apache.commons.lang3.StringUtils", "commons-lang3", 3, 18, 0);
        check(bad, "org.apache.logging.log4j.Logger", "log4j-api", 2, 25, 5);
        check(bad, "com.vaadin.flow.server.VaadinServlet", "flow-server", 24, 9, 8);
        assertTrue(bad.isEmpty(), "Vulnerable dependency versions on classpath: " + bad);
    }

    private static void check(List<String> bad, String cls, String name, int... min) throws Exception {
        try {
            int[] v = jarVersion(cls);
            if (!atLeast(v, min)) bad.add(name + " " + java.util.Arrays.toString(v) + " < " + java.util.Arrays.toString(min));
        } catch (ClassNotFoundException e) {
            // not on the classpath: nothing vulnerable to check
        }
    }
}
