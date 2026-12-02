package ru.stellarburgers.utils;

import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import org.junit.rules.TestRule;
import org.junit.runner.Description;
import org.junit.runners.model.Statement;
import ru.stellarburgers.client.ApiClient;

public final class AllureEnvironmentWriter implements TestRule {

    public static final AllureEnvironmentWriter INSTANCE = new AllureEnvironmentWriter();
    private static final Path RESULTS_DIR = Path.of("target", "allure-results");

    private static boolean written = false;

    private AllureEnvironmentWriter() { }

    public static void write() {
        Properties props = new Properties();
        props.setProperty("Base URL", ApiClient.BASE_URL);
        props.setProperty("Java version", System.getProperty("java.version"));
        props.setProperty("OS", String.join(" ",
                System.getProperty("os.name"),
                System.getProperty("os.version")));

        try {
            Files.createDirectories(RESULTS_DIR);
            try (OutputStream out = new FileOutputStream(
                    RESULTS_DIR.resolve("environment.properties").toFile())) {
                props.store(out, null);
            }
        } catch (Exception e) {
            // не валим тесты из-за проблем с отчётом
        }
    }

    @Override
    public Statement apply(Statement base, Description description) {
        return new Statement() {
            @Override
            public void evaluate() throws Throwable {
                if (!written) {
                    write();
                    written = true;
                }
                base.evaluate();
            }
        };
    }
}
