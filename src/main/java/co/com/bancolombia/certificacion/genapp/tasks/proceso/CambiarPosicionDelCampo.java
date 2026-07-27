package co.com.bancolombia.certificacion.genapp.tasks.proceso;

import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.abilities.BrowseTheWeb;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.List;

public class CambiarPosicionDelCampo implements Task {

    private static final Logger log = LoggerFactory.getLogger(CambiarPosicionDelCampo.class);
    private static final String IFRAME = "fullscreen-app-host";

    public static CambiarPosicionDelCampo delPrimero() {
        return Tasks.instrumented(CambiarPosicionDelCampo.class);
    }

    @Override
    @Step("{0} cambia la posición del primer campo")
    public <T extends Actor> void performAs(T actor) {
        WebDriver facade = BrowseTheWeb.as(actor).getDriver();
        WebDriver raw = facade instanceof net.thucydides.core.webdriver.WebDriverFacade
            ? ((net.thucydides.core.webdriver.WebDriverFacade) facade).getProxiedDriver() : facade;
        JavascriptExecutor js = (JavascriptExecutor) raw;

        reentrarIframe(raw);

        // Seleccionar primer campo
        new WebDriverWait(raw, Duration.ofSeconds(20))
            .until(d -> !d.findElements(By.xpath("//*[@role='listitem']")).isEmpty());
        try { Thread.sleep(400); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        js.executeScript(
            "var items = document.querySelectorAll('[role=\"listitem\"]');" +
            "if(items.length > 0) items[0].click();");
        log.info("[CambiarPosicionDelCampo] Primer campo seleccionado.");

        // Intentar botón de bajar posición (mover el primer campo hacia abajo)
        // Power Apps puede usar aria-label='btn_Down', data-testid='ChevronDown' u otros patrones
        boolean movido = false;

        // Intento 1: aria-label con patrones conocidos
        String[] xpathsBajar = {
            "//*[@aria-label='btn_Down']",
            "//*[.//*[@data-testid='ChevronDownFilled']]",
            "//*[.//*[@data-testid='ArrowDownFilled']]",
            "//button[contains(@aria-label,'Down') or contains(@aria-label,'Bajar') or contains(@aria-label,'down')]"
        };

        for (String xpath : xpathsBajar) {
            List<WebElement> btns = raw.findElements(By.xpath(xpath));
            if (!btns.isEmpty()) {
                try {
                    js.executeScript("arguments[0].click();", btns.get(0));
                    log.info("[CambiarPosicionDelCampo] Click en botón bajar posición (xpath={}).", xpath);
                    movido = true;
                    break;
                } catch (Exception e) {
                    log.warn("[CambiarPosicionDelCampo] Fallo en xpath {}: {}", xpath, e.getMessage());
                }
            }
        }

        if (!movido) {
            log.warn("[CambiarPosicionDelCampo] No se encontró botón de cambio de posición. Verificar DOM de la app.");
        }

        try { Thread.sleep(1000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        resyncFacade(facade);
    }

    private void reentrarIframe(WebDriver raw) {
        raw.switchTo().defaultContent();
        new WebDriverWait(raw, Duration.ofSeconds(10))
            .until(d -> !d.findElements(By.cssSelector("iframe[name='" + IFRAME + "']")).isEmpty());
        raw.switchTo().frame(raw.findElement(By.cssSelector("iframe[name='" + IFRAME + "']")));
    }

    private void resyncFacade(WebDriver facade) {
        try {
            facade.switchTo().defaultContent();
            new WebDriverWait(facade, Duration.ofSeconds(10))
                .until(d -> !d.findElements(By.cssSelector("iframe[name='" + IFRAME + "']")).isEmpty());
            facade.switchTo().frame(facade.findElement(By.cssSelector("iframe[name='" + IFRAME + "']")));
        } catch (Exception e) {
            log.warn("[CambiarPosicionDelCampo] Error re-sync facade: {}", e.getMessage());
        }
    }
}
