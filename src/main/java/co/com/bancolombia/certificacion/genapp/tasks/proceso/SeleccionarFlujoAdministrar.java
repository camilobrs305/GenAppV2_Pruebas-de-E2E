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

/**
 * Selecciona la categoría por defecto en SeleccionFlujoScreen.
 * El paso siguiente del Background seleccionará el flujo dropdown,
 * luego "Ir a configurar" y "Configurar flujo" en pasos independientes.
 */
public class SeleccionarFlujoAdministrar implements Task {

    private static final Logger log = LoggerFactory.getLogger(SeleccionarFlujoAdministrar.class);

    @Override
    @Step("{0} selecciona la categoría por defecto en Administrar Flujo")
    public <T extends Actor> void performAs(T actor) {
        log.info("[SeleccionarFlujoAdministrar] Seleccionando categoría por defecto.");

        WebDriver facade = BrowseTheWeb.as(actor).getDriver();
        WebDriver raw = facade instanceof net.thucydides.core.webdriver.WebDriverFacade
            ? ((net.thucydides.core.webdriver.WebDriverFacade) facade).getProxiedDriver() : facade;
        JavascriptExecutor js = (JavascriptExecutor) raw;

        // Asegurar contexto en iframe
        raw.switchTo().defaultContent();
        log.info("[SeleccionarFlujoAdministrar] Esperando iframe fullscreen-app-host (60s)...");
        try {
            new WebDriverWait(raw, Duration.ofSeconds(60))
                .until(d -> !d.findElements(By.cssSelector("iframe[name='fullscreen-app-host']")).isEmpty());
        } catch (Exception timeoutEx) {
            String url = "?";
            try { url = raw.getCurrentUrl(); } catch (Exception ignored) {}
            throw new IllegalStateException(
                "[SeleccionarFlujoAdministrar] iframe no encontrado en 60s. URL=" + url, timeoutEx);
        }
        log.info("[SeleccionarFlujoAdministrar] iframe encontrado. Entrando.");
        raw.switchTo().frame(raw.findElement(By.cssSelector("iframe[name='fullscreen-app-host']")));

        // Esperar que el dropdown de categoría esté presente
        new WebDriverWait(raw, Duration.ofSeconds(45))
            .until(d -> !d.findElements(By.cssSelector("[aria-label='input_FilterStatus_Example']")).isEmpty());
        log.info("[SeleccionarFlujoAdministrar] Dropdown categoría visible.");

        // PointerEvent (no click() nativo/JS) — Power Apps Canvas solo reacciona a
        // pointerdown/pointerup; un MouseEvent 'click' simple no abre el combobox
        // y las opciones role='option' nunca aparecen (causa del timeout de 20s aquí).
        org.openqa.selenium.WebElement combo = raw.findElement(By.cssSelector("[aria-label='input_FilterStatus_Example']"));
        js.executeScript(
            "var el=arguments[0],opt={bubbles:true,cancelable:true,view:window,pointerType:'mouse',isPrimary:true,button:0,buttons:1};" +
            "el.dispatchEvent(new PointerEvent('pointerover',opt));" +
            "el.dispatchEvent(new PointerEvent('pointerdown',opt));" +
            "el.dispatchEvent(new MouseEvent('mousedown',{bubbles:true,cancelable:true,view:window,button:0,buttons:1}));" +
            "el.dispatchEvent(new PointerEvent('pointerup',opt));" +
            "el.dispatchEvent(new MouseEvent('mouseup',{bubbles:true,cancelable:true,view:window,button:0,buttons:0}));" +
            "el.dispatchEvent(new MouseEvent('click',{bubbles:true,cancelable:true,view:window,button:0,buttons:0}));", combo);

        clickFirstDropdownOption(actor, "CATEGORÍA");
        log.info("[SeleccionarFlujoAdministrar] Categoría seleccionada.");
    }

    /**
     * JS click atómico en la primera opción del dropdown para evitar
     * StaleElementReferenceException causado por el re-render de Power Apps Canvas.
     * Usa raw driver (sin facade) para no perder contexto de iframe.
     */
    private void clickFirstDropdownOption(Actor actor, String dropdownName) {
        WebDriver facade = BrowseTheWeb.as(actor).getDriver();
        WebDriver raw = facade;
        if (facade instanceof net.thucydides.core.webdriver.WebDriverFacade) {
            raw = ((net.thucydides.core.webdriver.WebDriverFacade) facade).getProxiedDriver();
        }
        JavascriptExecutor js = (JavascriptExecutor) raw;
        final WebDriver rd = raw;

        // Re-entrar al iframe — Serenity Click.on() pudo resetear el contexto de frame
        rd.switchTo().defaultContent();
        new WebDriverWait(rd, Duration.ofSeconds(30))
            .until(d -> !d.findElements(By.cssSelector("iframe[name='fullscreen-app-host']")).isEmpty());
        rd.switchTo().frame(rd.findElement(By.cssSelector("iframe[name='fullscreen-app-host']")));

        new WebDriverWait(rd, Duration.ofSeconds(20))
            .until(d -> !d.findElements(By.xpath("//*[@role='option']")).isEmpty());

        try { Thread.sleep(400); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        Boolean clicked = (Boolean) js.executeScript(
            "var opt = document.querySelector('[role=\"option\"]'); if(opt){opt.click(); return true;} return false;"
        );
        if (!Boolean.TRUE.equals(clicked)) {
            throw new IllegalStateException("[SeleccionarFlujoAdministrar] No se encontró ninguna opción con role='option' para dropdown " + dropdownName);
        }
        log.info("[SeleccionarFlujoAdministrar] JS click en primera opción de dropdown {}.", dropdownName);

        new WebDriverWait(rd, Duration.ofSeconds(5))
            .until(d -> d.findElements(By.xpath("//*[@role='option']")).isEmpty());

        // Esperar a que Power Apps termine de cargar la pantalla después de seleccionar categoría.
        // El combo de flujo (aria-label='input_FilterStatus_Example') debe aparecer y estabilizarse.
        new WebDriverWait(rd, Duration.ofSeconds(30))
            .until(d -> !d.findElements(
                By.cssSelector("[aria-label='input_FilterStatus_Example']")).isEmpty());
        // Pausa adicional para que el datasource del flujo cargue sus opciones
        try { Thread.sleep(1500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        log.info("[SeleccionarFlujoAdministrar] Combo flujo detectado — página estabilizada tras selección de categoría.");

        // Re-sincronizar facade al iframe para que los pasos siguientes de Serenity funcionen
        try {
            facade.switchTo().defaultContent();
            new WebDriverWait(facade, Duration.ofSeconds(10))
                .until(d -> !d.findElements(By.cssSelector("iframe[name='fullscreen-app-host']")).isEmpty());
            facade.switchTo().frame(facade.findElement(By.cssSelector("iframe[name='fullscreen-app-host']")));
        } catch (Exception e) {
            log.warn("[SeleccionarFlujoAdministrar] Error re-syncing facade al iframe: {}", e.getMessage());
        }
    }

    public static SeleccionarFlujoAdministrar categoriaDefault() {
        return Tasks.instrumented(SeleccionarFlujoAdministrar.class);
    }
}
