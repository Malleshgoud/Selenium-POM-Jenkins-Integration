package utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

public class ConfigReader {

    private static final Properties commonProps =
            new Properties();

    private static final Properties envProps =
            new Properties();

    static {

        try {

            loadProperties();

        } catch (IOException e) {

            throw new RuntimeException(
                    "Unable to load property files",
                    e);
        }
    }

    private static void loadProperties()
            throws IOException {

        commonProps.load(
                new FileInputStream(
                        "src/test/resources/config.properties"));

        String env =
                System.getProperty(
                        "env",
                        "qa");

        env = env.toLowerCase();

        validateEnvironment(env);

        List<String> validEnvironments =
                Arrays.asList(
                        "qa",
                        "uat",
                        "prod");

        if (!validEnvironments.contains(env)) {

            throw new IllegalArgumentException(
                    "Invalid environment : "
                            + env
                            + "\nSupported environments are : "
                            + validEnvironments);
        }

        envProps.load(
                new FileInputStream(
                        "src/test/resources/"
                                + env
                                + ".properties"));

        System.out.println(
                "Environment Loaded : "
                        + env.toUpperCase());
    }

    public static String getProperty(
            String key) {

        String value =
                envProps.getProperty(key);

        if (value != null
                && !value.trim().isEmpty()) {

            return value;
        }

        value =
                commonProps.getProperty(key);

        if (value != null
                && !value.trim().isEmpty()) {

            return value;
        }

        throw new RuntimeException(
                "Property not found : "
                        + key);
    }
    private static void validateEnvironment(
            String env) {

        List<String> validEnvironments =
                Arrays.asList(
                        "qa",
                        "uat",
                        "prod");

        if (!validEnvironments.contains(
                env.toLowerCase())) {

            System.err.println(
                    "\n========================================");

            System.err.println(
                    "Invalid Environment : "
                            + env);

            System.err.println(
                    "Supported Environments :");

            validEnvironments.forEach(
                    System.err::println);

            System.err.println(
                    "========================================\n");

            throw new IllegalArgumentException(
                    "Invalid Environment : "
                            + env);
        }
    }

}