package co.com.bancolombia.certificacion.genapp.tasks.proceso;

import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.abilities.BrowseTheWeb;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

public class EliminarCampoDelFlujo implements Task {

    private static final Logger log = LoggerFactory.getLogger(EliminarCampoDelFlujo.class);
    private static final String IFRAME = "fullscreen-app-host";

    public static EliminarCampoDelFlujo elPrimero() {
        return Tasks.instrumented(EliminarCampoDelFlujo.class);
    }

    @Override
    @Step("{0} elimina el primer campo del listado")
    public <T extends Actor> void performAs(T actor) {
        WebDriver facade = BrowseTheWeb.as(actor).getDriver();
        WebDriver raw = facade instanceof net.thucydides.core.webdriver.WebDriverFacade
            ? ((net.thucydides.core.webdriver.WebDriverFacade) facade).getProxiedDriver() : facade;
        JavascriptExecutor js = (JavascriptExecutor) raw;

        reentrarIframe(raw);

        int itemsAntes = raw.findElements(By.xpath("//*[@role='listitem']")).size();
        log.info("[EliminarCampoDelFlujo] Items antes: {}", itemsAntes);

        // Seleccionar primer campo
        new WebDriverWait(raw, Duration.ofSeconds(20))
            .until(d -> !d.findElements(By.xpath("//*[@role='listitem']")).isEmpty());
        try { Thread.sleep(400); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        js.executeScript(
            "var items = document.querySelectorAll('[role=\"listitem\"]');" +
            "if(items.length > 0) items[0].click();");

        // Click en Eliminar
        new WebDriverWait(raw, Duration.ofSeconds(15))
            .until(d -> !d.findElements(By.xpath(
                "//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Eliminar']]"
            )).isEmpty());
        js.executeScript(
            "var btns=document.querySelectorAll('button.appmagic-button-container');" +
            "for(var i=0;i<btns.length;i++){" +
            "  if((btns[i].textContent||'').replace(/\\s+/g,' ').trim()==='Eliminar'){btns[i].click();break;}" +
            "}");
        log.info("[EliminarCampoDelFlujo] Click en Eliminar campo.");

        // Confirmar si hay diálogo
        confirmarEliminacion(raw, js);

        // Esperar reducción del listado
        new WebDriverWait(raw, Duration.ofSeconds(15))
            .until(d -> d.findElements(By.xpath("//*[@role='listitem']")).size() < itemsAntes);
        log.info("[EliminarCampoDelFlujo] Campo eliminado.");

        resyncFacade(facade);
    }

    private void confirmarEliminacion(WebDriver raw, JavascriptExecutor js) {
        try {
            new WebDriverWait(raw, Duration.ofSeconds(5))
                .until(d -> !d.findElements(By.xpath(
                    "//button[contains(@class,'appmagic-button-container') and " +
                    "(.//div[normalize-space(text())='Confirmar'] or .//div[normalize-space(text())='Aceptar'] or .//div[normalize-space(text())='Sí'])]"
                )).isEmpty() == false);
            js.executeScript(
                "var btns=document.querySelectorAll('button.appmagic-button-container');" +
                "for(var i=0;i<btns.length;i++){" +
                "  var t=(btns[i].textContent||'').replace(/\\s+/g,' ').trim();" +
                "  if(t==='Confirmar'||t==='Aceptar'||t==='Sí'){btns[i].click();break;}" +
                "}");
            log.info("[EliminarCampoDelFlujo] Eliminación confirmada.");
        } catch (Exception e) {
            log.info("[EliminarCampoDelFlujo] Sin diálogo de confirmación.");
        }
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
            log.warn("[EliminarCampoDelFlujo] Error re-sync facade: {}", e.getMessage());
        }
    }
}
