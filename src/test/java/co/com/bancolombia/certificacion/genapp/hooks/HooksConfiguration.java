package co.com.bancolombia.certificacion.genapp.hooks;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import net.serenitybdd.screenplay.actors.OnStage;
import net.serenitybdd.screenplay.actors.OnlineCast;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Hooks globales de Cucumber.
 * Gestiona el ciclo de vida del Stage (escenario Screenplay) y el Actor.
 *
 * OnlineCast conecta automáticamente el WebDriver gestionado por Serenity
 * con la Ability BrowseTheWeb de cada Actor — sin @Managed explícito aquí.
 */
public class HooksConfiguration {

    private static final Logger log = LoggerFactory.getLogger(HooksConfiguration.class);

    @Before(order = 0)
    public void configurarEscenario(Scenario scenario) {
        log.info("▶ Iniciando escenario: [{}] {}", scenario.getId(), scenario.getName());
        OnStage.setTheStage(new OnlineCast());
    }

    @After(order = 0)
    public void limpiarEscenario(Scenario scenario) {
        if (scenario.isFailed()) {
            log.error("✖ Escenario FALLIDO: {}", scenario.getName());
        } else {
            log.info("✔ Escenario EXITOSO: {}", scenario.getName());
        }
        OnStage.drawTheCurtain();
    }
}
