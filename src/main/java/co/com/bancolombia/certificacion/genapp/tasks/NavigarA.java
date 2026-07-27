package co.com.bancolombia.certificacion.genapp.tasks;

import co.com.bancolombia.certificacion.genapp.utils.EnvironmentReader;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.actions.Open;
import net.serenitybdd.annotations.Step;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Task de navegación a URLs definidas en serenity.conf (por ambiente).
 * La URL base nunca se hardcodea — siempre proviene de EnvironmentReader.
 */
public class NavigarA implements Task {

    private static final Logger log = LoggerFactory.getLogger(NavigarA.class);

    private final String url;

    public NavigarA(String url) {
        this.url = url;
    }

    @Override
    @Step("{0} navega a '#url'")
    public <T extends Actor> void performAs(T actor) {
        log.debug("[NavigarA] URL destino: {}", url);
        actor.attemptsTo(Open.url(url));
    }

    /** Navega a la URL base del ambiente activo (PowerApps redirige a Microsoft SSO automáticamente). */
    public static NavigarA laPaginaDeLogin() {
        return Tasks.instrumented(NavigarA.class, EnvironmentReader.getBaseUrl());
    }

    /** Navega a una ruta relativa a la URL base del ambiente activo. */
    public static NavigarA laRuta(String path) {
        String baseUrl = EnvironmentReader.getBaseUrl();
        return Tasks.instrumented(NavigarA.class, baseUrl + path);
    }
}
