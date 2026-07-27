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

public class SolicitarActivacionDelFlujo implements Task {

    private static final Logger log = LoggerFactory.getLogger(SolicitarActivacionDelFlujo.class);
    private static final String IFRAME = "fullscreen-app-host";

    public static SolicitarActivacionDelFlujo enviarSolicitud() {
        return Tasks.instrumented(SolicitarActivacionDelFlujo.class);
    }

    @Override
    @Step("{0} solicita la activación del flujo")
    public <T extends Actor> void performAs(T actor) {
        WebDriver facade = BrowseTheWeb.as(actor).getDriver();
        WebDriver raw = facade instanceof net.thucydides.core.webdriver.WebDriverFacade
            ? ((net.thucydides.core.webdriver.WebDriverFacade) facade).getProxiedDriver() : facade;
        JavascriptExecutor js = (JavascriptExecutor) raw;

        reentrarIframe(raw);

        // Buscar y hacer click en el botón de solicitar autorización/activación
        // En Power Apps el texto puede variar: "Solicitar autorización", "Solicitar activación"
        new WebDriverWait(raw, Duration.ofSeconds(20))
            .until(d -> {
                String txtBtns = (String) ((JavascriptExecutor) d).executeScript(
                    "var btns=document.querySelectorAll('button.appmagic-button-container');" +
                    "return Array.from(btns).map(b=>(b.textContent||'').trim()).join('|');");
                return txtBtns != null && (txtBtns.contains("Solicitar") || txtBtns.contains("Autorizar"));
            });

        js.executeScript(
            "var btns=document.querySelectorAll('button.appmagic-button-container');" +
            "for(var i=0;i<btns.length;i++){" +
            "  var t=(btns[i].textContent||'').replace(/\\s+/g,' ').trim();" +
            "  if(t.indexOf('Solicitar')>=0||t.indexOf('Autorizar')>=0){btns[i].click();break;}" +
            "}");
        log.info("[SolicitarActivacionDelFlujo] Click en botón Solicitar autorización/activación.");

        // Esperar confirmación (mensaje de éxito, cambio de estado, o desaparición del botón)
        try {
            new WebDriverWait(raw, Duration.ofSeconds(15))
                .until(d -> {
                    String contenido = (String) ((JavascriptExecutor) d).executeScript(
                        "return document.body.innerText;");
                    return contenido != null && (
                        contenido.contains("enviada") || contenido.contains("solicitada") ||
                        contenido.contains("éxito") || contenido.contains("exitosa") ||
                        contenido.contains("En proceso") || contenido.contains("pendiente")
                    );
                });
            log.info("[SolicitarActivacionDelFlujo] Solicitud enviada exitosamente.");
        } catch (Exception e) {
            log.warn("[SolicitarActivacionDelFlujo] No se detectó confirmación explícita: {}", e.getMessage());
        }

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
            log.warn("[SolicitarActivacionDelFlujo] Error re-sync facade: {}", e.getMessage());
        }
    }
}
