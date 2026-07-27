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
import java.util.Map;

public class EditarActividadDelFlujo implements Task {

    private static final Logger log = LoggerFactory.getLogger(EditarActividadDelFlujo.class);
    private static final String IFRAME = "fullscreen-app-host";

    private final Map<String, String> datos;

    public EditarActividadDelFlujo(Map<String, String> datos) {
        this.datos = datos;
    }

    public static EditarActividadDelFlujo con(Map<String, String> datos) {
        return Tasks.instrumented(EditarActividadDelFlujo.class, datos);
    }

    @Override
    @Step("{0} edita la primera actividad del flujo")
    public <T extends Actor> void performAs(T actor) {
        WebDriver facade = BrowseTheWeb.as(actor).getDriver();
        WebDriver raw = facade instanceof net.thucydides.core.webdriver.WebDriverFacade
            ? ((net.thucydides.core.webdriver.WebDriverFacade) facade).getProxiedDriver() : facade;
        JavascriptExecutor js = (JavascriptExecutor) raw;

        reentrarIframe(raw);

        // Seleccionar la primera actividad en la galería
        seleccionarPrimeraActividad(raw, js);

        // Click en Editar
        clickBoton(raw, js, "Editar");
        log.info("[EditarActividadDelFlujo] Click en Editar actividad.");

        // Esperar popup de edición
        new WebDriverWait(raw, Duration.ofSeconds(15))
            .until(d -> !d.findElements(By.xpath(
                "//input[@aria-label='GenApp' and @placeholder='Ej: Radicar formulario']"
            )).isEmpty());

        // Modificar nombre si se provee
        if (datos.containsKey("nombre")) {
            try {
                WebElement inp = raw.findElement(By.xpath(
                    "//input[@aria-label='GenApp' and @placeholder='Ej: Radicar formulario']"));
                js.executeScript("arguments[0].scrollIntoView({block:'center'});", inp);
                inp.click();
                inp.clear();
                inp.sendKeys(datos.get("nombre"));
                js.executeScript("arguments[0].blur();", inp);
                log.info("[EditarActividadDelFlujo] Nombre actualizado: {}", datos.get("nombre"));
            } catch (Exception e) {
                log.warn("[EditarActividadDelFlujo] No se pudo editar nombre: {}", e.getMessage());
            }
        }

        // Guardar actividad
        clickBoton(raw, js, "Guardar actividad");
        log.info("[EditarActividadDelFlujo] Actividad guardada.");

        // Esperar cierre del popup
        new WebDriverWait(raw, Duration.ofSeconds(15))
            .until(d -> d.findElements(By.xpath(
                "//input[@aria-label='GenApp' and @placeholder='Ej: Radicar formulario']"
            )).isEmpty());

        resyncFacade(facade);
    }

    private void seleccionarPrimeraActividad(WebDriver raw, JavascriptExecutor js) {
        new WebDriverWait(raw, Duration.ofSeconds(20))
            .until(d -> !d.findElements(By.xpath("//*[@role='listitem']")).isEmpty());
        try { Thread.sleep(500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        js.executeScript(
            "var items = document.querySelectorAll('[role=\"listitem\"]');" +
            "if(items.length > 0) items[0].click();");
        log.info("[EditarActividadDelFlujo] Primera actividad seleccionada.");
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
            log.warn("[EditarActividadDelFlujo] Error re-sync facade: {}", e.getMessage());
        }
    }
}
