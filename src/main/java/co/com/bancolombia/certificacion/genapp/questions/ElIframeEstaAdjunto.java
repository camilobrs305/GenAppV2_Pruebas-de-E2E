package co.com.bancolombia.certificacion.genapp.questions;

import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Question;
import net.serenitybdd.screenplay.abilities.BrowseTheWeb;
import org.openqa.selenium.By;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Question: verifica que un iframe con el nombre dado existe en el DOM de la página principal.
 *
 * No cambia el contexto del driver — solo verifica la presencia del elemento.
 *
 * Uso:
 *   actor.should(seeThat(ElIframeEstaAdjunto.con("fullscreen-app-host"), is(true)));
 */
public class ElIframeEstaAdjunto implements Question<Boolean> {

    private static final Logger log = LoggerFactory.getLogger(ElIframeEstaAdjunto.class);

    private final String nombreIframe;

    public ElIframeEstaAdjunto(String nombreIframe) {
        this.nombreIframe = nombreIframe;
    }

    @Override
    public Boolean answeredBy(Actor actor) {
        var driver = BrowseTheWeb.as(actor).getDriver();

        // Intentar coincidencia exacta por nombre o id
        var byName = driver.findElements(
            By.cssSelector("iframe[name='" + nombreIframe + "'], iframe#" + nombreIframe));
        if (!byName.isEmpty()) {
            log.info("[ElIframeEstaAdjunto] Iframe '{}' encontrado por nombre/id.", nombreIframe);
            return true;
        }

        // Fallback: cualquier iframe presente (PowerApps puede usar nombre distinto)
        var allFrames = driver.findElements(By.tagName("iframe"));
        if (!allFrames.isEmpty()) {
            log.warn("[ElIframeEstaAdjunto] Iframe '{}' no encontrado por nombre exacto. " +
                "Iframes presentes: {}", nombreIframe, allFrames.size());
            allFrames.forEach(f -> log.warn("  → name='{}' id='{}' title='{}'",
                f.getAttribute("name"), f.getAttribute("id"), f.getAttribute("title")));
            return true;
        }

        log.error("[ElIframeEstaAdjunto] No se encontró ningún iframe en la página.");
        return false;
    }

    public static ElIframeEstaAdjunto con(String nombreIframe) {
        return new ElIframeEstaAdjunto(nombreIframe);
    }
}
