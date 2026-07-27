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

public class EditarCampoDelFlujo implements Task {

    private static final Logger log = LoggerFactory.getLogger(EditarCampoDelFlujo.class);
    private static final String IFRAME = "fullscreen-app-host";
    private static final String PLACEHOLDER_NOMBRE_CAMPO = "Ej: Nombre del campo";

    public static EditarCampoDelFlujo elPrimero() {
        return Tasks.instrumented(EditarCampoDelFlujo.class);
    }

    @Override
    @Step("{0} edita el primer campo del listado")
    public <T extends Actor> void performAs(T actor) {
        WebDriver facade = BrowseTheWeb.as(actor).getDriver();
        WebDriver raw = facade instanceof net.thucydides.core.webdriver.WebDriverFacade
            ? ((net.thucydides.core.webdriver.WebDriverFacade) facade).getProxiedDriver() : facade;
        JavascriptExecutor js = (JavascriptExecutor) raw;

        reentrarIframe(raw);

        // Seleccionar primer campo y hacer click en Editar
        seleccionarPrimerItem(raw, js);
        clickBoton(raw, js, "Editar");
        log.info("[EditarCampoDelFlujo] Click en Editar campo.");

        // Esperar popup edición
        new WebDriverWait(raw, Duration.ofSeconds(15))
            .until(d -> !d.findElements(By.xpath(
                "//input[@aria-label='GenApp' and @placeholder='" + PLACEHOLDER_NOMBRE_CAMPO + "']"
            )).isEmpty());

        // Modificar nombre con sufijo "_EDIT"
        try {
            WebElement inp = raw.findElement(By.xpath(
                "//input[@aria-label='GenApp' and @placeholder='" + PLACEHOLDER_NOMBRE_CAMPO + "']"));
            String valorActual = inp.getAttribute("value");
            String nuevoValor = (valorActual != null && !valorActual.isEmpty())
                ? valorActual + "_EDIT" : "CAMPO_EDITADO";
            js.executeScript("arguments[0].scrollIntoView({block:'center'});", inp);
            inp.click();
            inp.clear();
            inp.sendKeys(nuevoValor);
            js.executeScript("arguments[0].blur();", inp);
            log.info("[EditarCampoDelFlujo] Nombre campo editado a: {}", nuevoValor);
        } catch (Exception e) {
            log.warn("[EditarCampoDelFlujo] No se pudo editar nombre campo: {}", e.getMessage());
        }

        // Guardar
        clickBoton(raw, js, "Guardar campo");
        log.info("[EditarCampoDelFlujo] Campo guardado.");

        // Esperar cierre del popup
        new WebDriverWait(raw, Duration.ofSeconds(15))
            .until(d -> d.findElements(By.xpath(
                "//input[@aria-label='GenApp' and @placeholder='" + PLACEHOLDER_NOMBRE_CAMPO + "']"
            )).isEmpty());

        resyncFacade(facade);
    }

    private void seleccionarPrimerItem(WebDriver raw, JavascriptExecutor js) {
        new WebDriverWait(raw, Duration.ofSeconds(20))
            .until(d -> !d.findElements(By.xpath("//*[@role='listitem']")).isEmpty());
        try { Thread.sleep(400); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        js.executeScript(
            "var items = document.querySelectorAll('[role=\"listitem\"]');" +
            "if(items.length > 0) items[0].click();");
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
            log.warn("[EditarCampoDelFlujo] Error re-sync facade: {}", e.getMessage());
        }
    }
}
