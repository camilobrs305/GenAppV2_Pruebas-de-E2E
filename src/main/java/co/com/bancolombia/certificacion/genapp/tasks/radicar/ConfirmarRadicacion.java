package co.com.bancolombia.certificacion.genapp.tasks.radicar;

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

public class ConfirmarRadicacion implements Task {

    private static final Logger log = LoggerFactory.getLogger(ConfirmarRadicacion.class);
    private static final String IFRAME = "fullscreen-app-host";
    private static final String XPATH_BTN_CONFIRMAR =
        "//button[contains(normalize-space(.),'Confirmar')]";

    @Override
    @Step("{0} confirma el envío de la solicitud de radicación")
    public <T extends Actor> void performAs(T actor) {
        WebDriver facade = BrowseTheWeb.as(actor).getDriver();
        WebDriver raw = unwrap(facade);
        JavascriptExecutor js = (JavascriptExecutor) raw;

        reentrarIframe(raw);

        new WebDriverWait(raw, Duration.ofSeconds(20))
            .until(d -> !d.findElements(By.xpath(XPATH_BTN_CONFIRMAR)).isEmpty());

        List<WebElement> botones = raw.findElements(By.xpath(XPATH_BTN_CONFIRMAR));
        if (botones.isEmpty()) {
            throw new IllegalStateException("[ConfirmarRadicacion] Botón 'Confirmar' no encontrado en el popup.");
        }

        WebElement btn = botones.get(0);
        try {
            btn.click();
        } catch (Exception e) {
            js.executeScript("arguments[0].click();", btn);
        }
        log.info("[ConfirmarRadicacion] Clic en 'Confirmar'.");

        // Esperar popup de éxito: "Solicitud creada exitosamente"
        new WebDriverWait(raw, Duration.ofSeconds(30))
            .until(d -> !d.findElements(By.xpath(
                "//*[contains(normalize-space(.),'Solicitud creada exitosamente') or contains(normalize-space(.),'PRG_')]"
            )).isEmpty());
        log.info("[ConfirmarRadicacion] Popup de éxito detectado.");

        resyncFacade(facade);
    }

    private WebDriver unwrap(WebDriver facade) {
        return facade instanceof net.thucydides.core.webdriver.WebDriverFacade
            ? ((net.thucydides.core.webdriver.WebDriverFacade) facade).getProxiedDriver()
            : facade;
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
            log.warn("[ConfirmarRadicacion] Error resync facade: {}", e.getMessage());
        }
    }

    public static ConfirmarRadicacion delPopup() {
        return Tasks.instrumented(ConfirmarRadicacion.class);
    }
}
