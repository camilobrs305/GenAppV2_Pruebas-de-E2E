package co.com.bancolombia.certificacion.genapp.interactions;

import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Interaction;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.abilities.BrowseTheWeb;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

public class CambiarAlIframe implements Interaction {

    private static final Logger log = LoggerFactory.getLogger(CambiarAlIframe.class);

    private final String nombreIframe;
    private final boolean volverAlPrincipal;

    public CambiarAlIframe(String nombreIframe, boolean volverAlPrincipal) {
        this.nombreIframe      = nombreIframe;
        this.volverAlPrincipal = volverAlPrincipal;
    }

    @Override
    @Step("{0} cambia al iframe '#nombreIframe'")
    public <T extends Actor> void performAs(T actor) {
        var driver = BrowseTheWeb.as(actor).getDriver();

        if (volverAlPrincipal) {
            driver.switchTo().defaultContent();
            return;
        }

        driver.switchTo().defaultContent();

        // Esperar hasta 30s a que el iframe esté en el DOM
        try {
            new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(d -> !d.findElements(
                    By.cssSelector("iframe[name='" + nombreIframe + "'], iframe#" + nombreIframe)).isEmpty());
            log.info("[CambiarAlIframe] iframe '{}' encontrado.", nombreIframe);
        } catch (Exception e) {
            log.warn("[CambiarAlIframe] iframe '{}' no encontrado en 30s: {}", nombreIframe, e.getMessage());
        }

        var byName = driver.findElements(
            By.cssSelector("iframe[name='" + nombreIframe + "'], iframe#" + nombreIframe));

        if (!byName.isEmpty()) {
            driver.switchTo().frame(byName.get(0));
        } else {
            var all = driver.findElements(By.tagName("iframe"));
            if (all.isEmpty()) throw new IllegalStateException("No hay iframes en la página.");
            log.warn("[CambiarAlIframe] Usando primer iframe (fallback).");
            driver.switchTo().frame(all.get(0));
        }

        // Si el iframe es fullscreen-app-host, manejar consentimiento y esperar galería
        if ("fullscreen-app-host".equals(nombreIframe)) {
            // Manejar diálogo "¿Permitir a GenApp Portal el acceso a los datos?" (dentro del iframe)
            try {
                new WebDriverWait(driver, Duration.ofSeconds(15))
                    .until(d -> !d.findElements(
                        By.xpath("//*[normalize-space(.)='Permitir' and (@role='button' or self::button)]")).isEmpty());
                var permitir = driver.findElements(
                    By.xpath("//*[normalize-space(.)='Permitir' and (@role='button' or self::button)]"));
                if (!permitir.isEmpty()) {
                    log.info("[CambiarAlIframe] Diálogo de permisos detectado. Haciendo clic en 'Permitir'.");
                    permitir.get(0).click();
                    new WebDriverWait(driver, Duration.ofSeconds(15))
                        .until(d -> d.findElements(
                            By.xpath("//*[normalize-space(.)='Permitir' and (@role='button' or self::button)]")).isEmpty());
                    log.info("[CambiarAlIframe] Permisos concedidos.");
                }
            } catch (Exception e) {
                log.debug("[CambiarAlIframe] Sin diálogo de permisos (normal en sesiones ya autorizadas).");
            }

            // Esperar a que los tiles estén renderizados — Power Apps usa <div role="button">
            try {
                new WebDriverWait(driver, Duration.ofSeconds(60))
                    .until(d -> {
                        try {
                            Long n = (Long) ((JavascriptExecutor) d).executeScript(
                                "return document.querySelectorAll('[role=\"button\"]').length");
                            return n != null && n >= 5;
                        } catch (Exception ex) { return false; }
                    });
                log.info("[CambiarAlIframe] Tiles del portal renderizados (role=button detectados).");
            } catch (Exception e) {
                log.warn("[CambiarAlIframe] Tiles no renderizados después de 60s.");
            }
        }
    }

    public static CambiarAlIframe con(String nombreIframe) {
        return Tasks.instrumented(CambiarAlIframe.class, nombreIframe, false);
    }

    public static CambiarAlIframe alContextoPrincipal() {
        return Tasks.instrumented(CambiarAlIframe.class, "main", true);
    }
}
