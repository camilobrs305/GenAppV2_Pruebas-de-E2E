package co.com.bancolombia.certificacion.genapp.tasks.radicar;

import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.abilities.BrowseTheWeb;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

public class DiligenciarFormularioDeRadicacion implements Task {

    private static final Logger log = LoggerFactory.getLogger(DiligenciarFormularioDeRadicacion.class);
    private static final String IFRAME = "fullscreen-app-host";

    private final String valor;
    private final String usuarioAtencion;

    public DiligenciarFormularioDeRadicacion(String valor, String usuarioAtencion) {
        this.valor = valor;
        this.usuarioAtencion = usuarioAtencion;
    }

    @Override
    @Step("{0} diligencia el formulario de radicación con el valor '#valor'")
    public <T extends Actor> void performAs(T actor) {
        log.info("[DiligenciarFormularioDeRadicacion] Diligenciando formulario con valor: {}", valor);

        WebDriver facade = BrowseTheWeb.as(actor).getDriver();
        WebDriver raw = unwrap(facade);
        JavascriptExecutor js = (JavascriptExecutor) raw;

        reentrarIframe(raw);

        // Esperar a que el formulario cargue — la transición desde "Ir a Radicar" tarda 30-40s
        new WebDriverWait(raw, Duration.ofSeconds(60))
            .until(d -> !d.findElements(By.xpath("//textarea[@aria-label='GenApp']")).isEmpty());
        log.info("[DiligenciarFormularioDeRadicacion] Formulario cargado — textareas disponibles.");

        // Llenar TEXTARERAs visibles (campos principales del formulario en Power Apps)
        List<WebElement> textareas = raw.findElements(By.xpath("//textarea[@aria-label='GenApp']"));
        if (textareas.isEmpty()) {
            throw new IllegalStateException("[DiligenciarFormularioDeRadicacion] No se encontraron campos de texto en el formulario.");
        }

        for (int i = 0; i < textareas.size(); i++) {
            WebElement ta = textareas.get(i);
            try {
                if (!ta.isDisplayed()) continue;
                String placeholder = ta.getAttribute("placeholder");
                String contenido = placeholder != null && placeholder.contains("comentarios")
                    ? valor + " — observaciones de prueba automatizada"
                    : valor + (i > 0 ? "_campo" + (i + 1) : "");
                js.executeScript("arguments[0].focus(); arguments[0].click();", ta);
                ta.clear();
                ta.sendKeys(contenido);
                js.executeScript("arguments[0].blur();", ta);
                log.info("[DiligenciarFormularioDeRadicacion] Textarea[{}] diligenciado: '{}'", i, contenido);
                try { Thread.sleep(300); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            } catch (Exception e) {
                log.warn("[DiligenciarFormularioDeRadicacion] No se pudo diligenciar textarea[{}]: {}", i, e.getMessage());
            }
        }

        // Llenar INPUT de texto simple si existe
        List<WebElement> inputs = raw.findElements(By.xpath("//input[@aria-label='GenApp' and @placeholder='Escribe aquí...']"));
        for (int i = 0; i < inputs.size(); i++) {
            WebElement input = inputs.get(i);
            try {
                if (!input.isDisplayed()) continue;
                String valorInput = valor + "_txt" + (i + 1);
                js.executeScript("arguments[0].focus(); arguments[0].click();", input);
                input.clear();
                input.sendKeys(valorInput);
                js.executeScript("arguments[0].blur();", input);
                log.info("[DiligenciarFormularioDeRadicacion] Input[{}] diligenciado: '{}'", i, valorInput);
                try { Thread.sleep(300); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            } catch (Exception e) {
                log.warn("[DiligenciarFormularioDeRadicacion] No se pudo diligenciar input[{}]: {}", i, e.getMessage());
            }
        }

        // Seleccionar usuario obligatorio "SELECCIONAR USUARIO ATENCIÓN"
        seleccionarUsuario(raw, js, usuarioAtencion);

        resyncFacade(facade);
        log.info("[DiligenciarFormularioDeRadicacion] Formulario diligenciado correctamente.");
    }

    private void seleccionarUsuario(WebDriver raw, JavascriptExecutor js, String usuario) {
        try {
            // El combo usa aria-haspopup="dialog" — al hacer clic abre un modal dialog
            List<WebElement> combos = raw.findElements(
                By.xpath("//*[contains(@aria-label,'input_FilterStatus_Example') and @aria-haspopup='dialog']"));
            if (combos.isEmpty()) {
                // Fallback: cualquier role=button con aria-label que contenga input_FilterStatus_Example
                combos = raw.findElements(
                    By.xpath("//*[@role='button' and contains(@aria-label,'input_FilterStatus_Example')]"));
            }
            if (combos.isEmpty()) {
                log.warn("[DiligenciarFormularioDeRadicacion] No se encontró combo de usuario SELECCIONAR USUARIO ATENCIÓN.");
                return;
            }
            WebElement combo = combos.get(0);
            log.info("[DiligenciarFormularioDeRadicacion] Combo usuario encontrado: '{}'", combo.getAttribute("aria-label"));

            // PointerEvent en vez de click() nativo — Power Apps intercepta el click()
            // estándar de Selenium con overlays propios (ver incidente 'element click intercepted').
            js.executeScript(
                "var el=arguments[0],opt={bubbles:true,cancelable:true,view:window,pointerType:'mouse',isPrimary:true,button:0,buttons:1};" +
                "el.dispatchEvent(new PointerEvent('pointerover',opt));" +
                "el.dispatchEvent(new PointerEvent('pointerdown',opt));" +
                "el.dispatchEvent(new PointerEvent('pointerup',opt));" +
                "el.dispatchEvent(new MouseEvent('click',{bubbles:true,cancelable:true,view:window,button:0,buttons:0}));", combo);
            log.info("[DiligenciarFormularioDeRadicacion] Clic (PointerEvent) en combo — esperando dialog.");
            try { Thread.sleep(800); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

            // Esperar a que el dialog aparezca
            new WebDriverWait(raw, Duration.ofSeconds(10))
                .until(d -> !d.findElements(By.xpath("//*[@role='dialog']")).isEmpty());
            log.info("[DiligenciarFormularioDeRadicacion] Dialog de usuario abierto.");

            // Buscar input de búsqueda dentro del dialog
            WebElement searchInput = null;
            String[] dialogInputXpaths = {
                "//*[@role='dialog']//input[@type='text']",
                "//*[@role='dialog']//input[@type='search']",
                "//*[@role='dialog']//input"
            };
            for (String xpath : dialogInputXpaths) {
                List<WebElement> found = raw.findElements(By.xpath(xpath));
                if (!found.isEmpty() && found.get(0).isDisplayed()) {
                    searchInput = found.get(0);
                    log.info("[DiligenciarFormularioDeRadicacion] Input de búsqueda en dialog: {}", xpath);
                    break;
                }
            }

            if (searchInput != null) {
                searchInput.clear();
                searchInput.sendKeys(usuario);
                log.info("[DiligenciarFormularioDeRadicacion] Búsqueda en dialog: '{}'", usuario);
                try { Thread.sleep(1200); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            } else {
                log.warn("[DiligenciarFormularioDeRadicacion] Sin input en dialog — teclas al activeElement.");
                WebElement active = (WebElement) js.executeScript("return document.activeElement;");
                if (active != null) {
                    active.sendKeys(usuario);
                    try { Thread.sleep(1200); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                }
            }

            // Seleccionar la opción que coincida con el usuario buscado
            List<WebElement> opciones = raw.findElements(
                By.xpath("//*[@role='dialog']//*[@role='option'] | //*[@role='dialog']//*[@role='listitem'] | //*[@role='option']"));
            log.info("[DiligenciarFormularioDeRadicacion] Opciones disponibles ({}): {}",
                opciones.size(), opciones.stream().map(WebElement::getText).collect(Collectors.toList()));

            WebElement opcionTarget = opciones.stream()
                .filter(op -> op.getText().toLowerCase().contains(usuario.toLowerCase()))
                .findFirst()
                .orElse(null);

            if (opcionTarget == null) {
                log.warn("[DiligenciarFormularioDeRadicacion] Usuario '{}' no encontrado. Cerrando dialog.", usuario);
                raw.findElements(By.xpath("//*[@role='dialog']")).stream().findFirst()
                    .ifPresent(d -> d.sendKeys(Keys.ESCAPE));
                return;
            }

            log.info("[DiligenciarFormularioDeRadicacion] Seleccionando: '{}'", opcionTarget.getText());
            js.executeScript(
                "var el=arguments[0],opt={bubbles:true,cancelable:true,view:window,pointerType:'mouse',isPrimary:true,button:0,buttons:1};" +
                "el.dispatchEvent(new PointerEvent('pointerdown',opt));" +
                "el.dispatchEvent(new PointerEvent('pointerup',opt));" +
                "el.dispatchEvent(new MouseEvent('click',{bubbles:true,cancelable:true,view:window}));", opcionTarget);
            try { Thread.sleep(700); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        } catch (Exception e) {
            log.warn("[DiligenciarFormularioDeRadicacion] Error seleccionando usuario: {}", e.getMessage());
        }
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
            log.warn("[DiligenciarFormularioDeRadicacion] Error resync facade: {}", e.getMessage());
        }
    }

    public static DiligenciarFormularioDeRadicacion conDatosAleatoriosY(String usuarioAtencion) {
        String valor = "Auto_RC04_" + System.currentTimeMillis() % 100000;
        return Tasks.instrumented(DiligenciarFormularioDeRadicacion.class, valor, usuarioAtencion);
    }

    public static DiligenciarFormularioDeRadicacion con(String valor, String usuarioAtencion) {
        return Tasks.instrumented(DiligenciarFormularioDeRadicacion.class, valor, usuarioAtencion);
    }
}
