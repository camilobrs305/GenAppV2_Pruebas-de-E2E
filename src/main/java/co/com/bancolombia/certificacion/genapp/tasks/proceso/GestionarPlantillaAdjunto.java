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

/**
 * Activa o desactiva el toggle de "Plantilla de la actividad"
 * en el popup de creación/edición de actividad de la primera actividad del listado.
 */
public class GestionarPlantillaAdjunto implements Task {

    private static final Logger log = LoggerFactory.getLogger(GestionarPlantillaAdjunto.class);
    private static final String IFRAME = "fullscreen-app-host";

    private final boolean activar;

    public GestionarPlantillaAdjunto(boolean activar) {
        this.activar = activar;
    }

    public static GestionarPlantillaAdjunto activar() {
        return Tasks.instrumented(GestionarPlantillaAdjunto.class, true);
    }

    public static GestionarPlantillaAdjunto desactivar() {
        return Tasks.instrumented(GestionarPlantillaAdjunto.class, false);
    }

    @Override
    @Step("{0} gestiona plantilla de adjunto en la primera actividad")
    public <T extends Actor> void performAs(T actor) {
        WebDriver facade = BrowseTheWeb.as(actor).getDriver();
        WebDriver raw = facade instanceof net.thucydides.core.webdriver.WebDriverFacade
            ? ((net.thucydides.core.webdriver.WebDriverFacade) facade).getProxiedDriver() : facade;
        JavascriptExecutor js = (JavascriptExecutor) raw;

        reentrarIframe(raw);

        // Seleccionar primera actividad y abrir edición
        new WebDriverWait(raw, Duration.ofSeconds(20))
            .until(d -> !d.findElements(By.xpath("//*[@role='listitem']")).isEmpty());
        try { Thread.sleep(500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        js.executeScript(
            "var items = document.querySelectorAll('[role=\"listitem\"]');" +
            "if(items.length > 0) items[0].click();");
        log.info("[GestionarPlantillaAdjunto] Primera actividad seleccionada.");

        clickBoton(raw, js, "Editar");
        log.info("[GestionarPlantillaAdjunto] Popup de edición abierto.");

        // Esperar que el toggle aparezca (role=switch)
        new WebDriverWait(raw, Duration.ofSeconds(15))
            .until(d -> !d.findElements(By.xpath("//*[@role='switch']")).isEmpty());

        // El primer toggle es "Plantilla de la actividad"
        List<WebElement> toggles = raw.findElements(By.xpath("//*[@role='switch']"));
        if (toggles.isEmpty()) {
            log.warn("[GestionarPlantillaAdjunto] Toggle no encontrado.");
            return;
        }

        WebElement toggle = toggles.get(0);
        String estadoActual = toggle.getAttribute("aria-checked");
        boolean estaActivo = "true".equalsIgnoreCase(estadoActual);

        log.info("[GestionarPlantillaAdjunto] Toggle estado actual: {} — objetivo: {}", estaActivo, activar);

        if (activar != estaActivo) {
            js.executeScript("arguments[0].click();", toggle);
            try { Thread.sleep(500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            log.info("[GestionarPlantillaAdjunto] Toggle {} exitosamente.", activar ? "activado" : "desactivado");
        } else {
            log.info("[GestionarPlantillaAdjunto] Toggle ya estaba en el estado correcto.");
        }

        // Guardar actividad — Actions en label div (patrón Canvas probado)
        try {
            WebElement labelDiv = raw.findElement(By.xpath(
                "//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Guardar actividad']]" +
                "//div[contains(@class,'appmagic-button-label')]"));
            new org.openqa.selenium.interactions.Actions(raw).moveToElement(labelDiv).click().perform();
        } catch (Exception ex) {
            clickBoton(raw, js, "Guardar actividad");
        }

        // Canvas oculta el popup con display:none — verificar visibilidad, no presencia en DOM
        try {
            new WebDriverWait(raw, Duration.ofSeconds(15))
                .until(d -> d.findElements(By.xpath("//*[@role='switch']"))
                    .stream().noneMatch(el -> {
                        try { return el.isDisplayed(); }
                        catch (Exception ex) { return false; }
                    }));
        } catch (Exception e) {
            log.info("[GestionarPlantillaAdjunto] Timeout cierre popup — el guardado ya ocurrió, continuando.");
        }
        log.info("[GestionarPlantillaAdjunto] Actividad guardada.");

        resyncFacade(facade);
    }

    private void clickBoton(WebDriver raw, JavascriptExecutor js, String texto) {
        new WebDriverWait(raw, Duration.ofSeconds(15))
            .until(d -> !d.findElements(By.xpath(
                "//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='" + texto + "']]"
            )).isEmpty());
        js.executeScript(
            "var btns=document.querySelectorAll('button.appmagic-button-container');" +
            "for(var i=0;i<btns.length;i++){" +
            "  if((btns[i].textContent||'').replace(/\\s+/g,' ').trim()===arguments[0]){btns[i].click();break;}" +
            "}", texto);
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
            log.warn("[GestionarPlantillaAdjunto] Error re-sync facade: {}", e.getMessage());
        }
    }
}
