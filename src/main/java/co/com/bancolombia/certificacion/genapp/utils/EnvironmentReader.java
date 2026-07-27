package co.com.bancolombia.certificacion.genapp.utils;

import net.thucydides.model.environment.SystemEnvironmentVariables;
import net.thucydides.model.util.EnvironmentVariables;
import net.serenitybdd.model.environment.EnvironmentSpecificConfiguration;

/**
 * Centraliza la lectura de propiedades desde serenity.conf y variables de entorno.
 * La URL base se obtiene del ambiente activo (-Denvironment=qa), no de código.
 */
public final class EnvironmentReader {

    private static final EnvironmentVariables ENV_VARS =
            SystemEnvironmentVariables.createEnvironmentVariables();

    private EnvironmentReader() {
    }

    /**
     * URL base del ambiente activo definida en serenity.conf → environments.<env>.webdriver.base.url
     * Activar ambiente: -Denvironment=qa
     */
    public static String getBaseUrl() {
        return EnvironmentSpecificConfiguration.from(ENV_VARS)
                .getProperty("webdriver.base.url");
    }

    /**
     * Nombre de usuario de automatización — variable de entorno AUTOMATION_USERNAME.
     * Nunca hardcodeado en código ni en serenity.conf.
     */
    public static String getAutomationUsername() {
        String value = System.getenv("AUTOMATION_USERNAME");
        if (value == null || value.isBlank()) {
            // Propagado por build.gradle desde env var del SO
            value = System.getProperty("AUTOMATION_USERNAME", "");
        }
        return value;
    }

    /**
     * Contraseña de automatización — variable de entorno AUTOMATION_PASSWORD.
     */
    public static String getAutomationPassword() {
        String value = System.getenv("AUTOMATION_PASSWORD");
        if (value == null || value.isBlank()) {
            value = System.getProperty("AUTOMATION_PASSWORD", "");
        }
        return value;
    }

    /**
     * Lectura genérica de cualquier propiedad definida en serenity.conf
     * con soporte de multi-ambiente.
     */
    public static String getProperty(String key) {
        return EnvironmentSpecificConfiguration.from(ENV_VARS).getProperty(key);
    }

    /** Lectura con valor por defecto si la propiedad no está definida. */
    public static String getProperty(String key, String defaultValue) {
        try {
            String value = EnvironmentSpecificConfiguration.from(ENV_VARS).getProperty(key);
            return (value != null && !value.isBlank()) ? value : defaultValue;
        } catch (Exception e) {
            return defaultValue;
        }
    }
}
