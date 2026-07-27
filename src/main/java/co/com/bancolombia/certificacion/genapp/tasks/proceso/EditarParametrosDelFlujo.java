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

public class EditarParametrosDelFlujo implements Task {

    private static final Logger log = LoggerFactory.getLogger(EditarParametrosDelFlujo.class);
    private static final String IFRAME = "fullscreen-app-host";

    private final Map<String, String> datos;

    public EditarParametrosDelFlujo(Map<String, String> datos) {
        this.datos = datos;
    }

    public static EditarParametrosDelFlujo con(Map<String, String> datos) {
        return Tasks.instrumented(EditarParametrosDelFlujo.class, datos);
    }

    @Override
    @Step("{0} edita los parámetros del flujo")
    public <T extends Actor> void performAs(T actor) {
        WebDriver facade = BrowseTheWeb.as(actor).getDriver();
        WebDriver raw = facade instanceof net.thucydides.core.webdriver.WebDriverFacade
            ? ((net.thucydides.core.webdriver.WebDriverFacade) facade).getProxiedDriver() : facade;
        JavascriptExecutor js = (JavascriptExecutor) raw;

        reentrarIframe(raw);

        // Click en botón Editar
        clickBoton(raw, js, "Editar");
        log.info("[EditarParametrosDelFlujo] Click en Editar.");

        // Esperar que el formulario sea editable (botón Guardar parámetros aparece)
        new WebDriverWait(raw, Duration.ofSeconds(15))
            .until(d -> !d.findElements(By.xpath(
                "//button[contains(@class,'appmagic-button-container') and .//*[contains(normalize-space(.),'Guardar')]]"
            )).isEmpty());

        // Modificar nombre si se provee
        if (datos.containsKey("nombre")) {
            llenarInput(raw, js, "Ej: Flujo Bancolombia", datos.get("nombre"));
        }

        // Modificar mensaje de bienvenida si se provee
        if (datos.containsKey("mensaje_bienvenida")) {
            llenarTextarea(raw, js, datos.get("mensaje_bienvenida"));
        }

        log.info("[EditarParametrosDelFlujo] Campos modificados. Guardando.");
        clickBoton(raw, js, "Guardar parámetros");

        // Esperar que la pantalla vuelva al modo lectura (botón Editar reaparece)
        new WebDriverWait(raw, Duration.ofSeconds(20))
            .until(d -> !d.findElements(By.xpath(
                "//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Editar']]"
            )).isEmpty());
        log.info("[EditarParametrosDelFlujo] Parámetros guardados.");

        resyncFacade(facade);
    }

    private void llenarInput(WebDriver raw, JavascriptExecutor js, String placeholder, String valor) {
        try {
            WebElement inp = raw.findElement(By.xpath(
                "//input[@aria-label='GenApp' and @placeholder='" + placeholder + "']"));
            js.executeScript("arguments[0].scrollIntoView({block:'center'});", inp);
            inp.click();
            inp.clear();
            inp.sendKeys(valor);
            js.executeScript("arguments[0].blur();", inp);
            log.info("[EditarParametrosDelFlujo] Campo '{}' llenado con '{}'.", placeholder, valor);
        } catch (Exception e) {
            log.warn("[EditarParametrosDelFlujo] No se pudo llenar input '{}': {}", placeholder, e.getMessage());
        }
    }

    private void llenarTextarea(WebDriver raw, JavascriptExecutor js, String valor) {
        try {
            WebElement ta = raw.findElement(By.xpath(
                "//textarea[@aria-label='GenApp'] | //input[@aria-label='GenApp' and @placeholder='Mensaje que verá al ingresar al flujo...']"));
            js.executeScript("arguments[0].scrollIntoView({block:'center'});", ta);
            ta.click();
            ta.clear();
            ta.sendKeys(valor);
            js.executeScript("arguments[0].blur();", ta);
            log.info("[EditarParametrosDelFlujo] Mensaje bienvenida llenado.");
        } catch (Exception e) {
            log.warn("[EditarParametrosDelFlujo] No se pudo llenar textarea: {}", e.getMessage());
        }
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
            log.warn("[EditarParametrosDelFlujo] Error re-sync facade: {}", e.getMessage());
        }
    }
}
