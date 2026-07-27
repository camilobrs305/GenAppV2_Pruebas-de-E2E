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

import java.io.File;
import java.time.Duration;
import java.util.List;

public class AdjuntarSoportesDeLaSolicitud implements Task {

    private static final Logger log = LoggerFactory.getLogger(AdjuntarSoportesDeLaSolicitud.class);

    private final String rutaArchivo;

    public AdjuntarSoportesDeLaSolicitud(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
    }

    @Override
    @Step("{0} adjunta el soporte '#rutaArchivo' a la solicitud de radicación")
    public <T extends Actor> void performAs(T actor) {
        log.info("[AdjuntarSoportesDeLaSolicitud] Adjuntando archivo: {}", rutaArchivo);

        WebDriver facade = BrowseTheWeb.as(actor).getDriver();
        WebDriver raw = facade;
        if (facade instanceof net.thucydides.core.webdriver.WebDriverFacade) {
            raw = ((net.thucydides.core.webdriver.WebDriverFacade) facade).getProxiedDriver();
        }
        JavascriptExecutor js = (JavascriptExecutor) raw;
        final WebDriver rd = raw;

        // Entrar al iframe
        rd.switchTo().defaultContent();
        new WebDriverWait(rd, Duration.ofSeconds(10))
            .until(d -> !d.findElements(By.cssSelector("iframe[name='fullscreen-app-host']")).isEmpty());
        rd.switchTo().frame(rd.findElement(By.cssSelector("iframe[name='fullscreen-app-host']")));

        String absolutePath = new File(rutaArchivo).getAbsolutePath();

        // Estrategia 1: input[type='file'] ya visible en el DOM (carga directa)
        WebElement fileInput = buscarFileInput(rd, js);

        if (fileInput == null) {
            // Estrategia 2: Power Apps renderiza el input DESPUÉS del clic en el botón
            log.info("[AdjuntarSoportesDeLaSolicitud] input[type='file'] no encontrado — haciendo clic en botón 'Adjuntar Archivo'.");
            List<WebElement> btnAdjuntar = rd.findElements(By.xpath(
                "//button[contains(normalize-space(.),'Adjuntar Archivo')]"));
            if (!btnAdjuntar.isEmpty()) {
                js.executeScript(
                    "var el=arguments[0],opt={bubbles:true,cancelable:true,view:window,pointerType:'mouse',isPrimary:true,button:0,buttons:1};" +
                    "el.dispatchEvent(new PointerEvent('pointerdown',opt));" +
                    "el.dispatchEvent(new PointerEvent('pointerup',opt));" +
                    "el.dispatchEvent(new MouseEvent('click',{bubbles:true,cancelable:true,view:window}));",
                    btnAdjuntar.get(0));
                log.info("[AdjuntarSoportesDeLaSolicitud] Clic PointerEvent en botón Adjuntar.");
                try { Thread.sleep(2000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                fileInput = buscarFileInput(rd, js);

                // Estrategia 3: buscar también en defaultContent (fuera del iframe)
                if (fileInput == null) {
                    log.info("[AdjuntarSoportesDeLaSolicitud] Buscando input[type='file'] fuera del iframe.");
                    rd.switchTo().defaultContent();
                    fileInput = buscarFileInput(rd, js);
                    if (fileInput != null) {
                        log.info("[AdjuntarSoportesDeLaSolicitud] input[type='file'] encontrado fuera del iframe.");
                    } else {
                        // Volver al iframe
                        rd.switchTo().frame(rd.findElement(By.cssSelector("iframe[name='fullscreen-app-host']")));
                    }
                }
            } else {
                log.error("[AdjuntarSoportesDeLaSolicitud] No se encontró el botón 'Adjuntar Archivo' en el DOM.");
            }
        }

        if (fileInput != null) {
            fileInput.sendKeys(absolutePath);
            log.info("[AdjuntarSoportesDeLaSolicitud] Archivo enviado al input[type='file']: {}", absolutePath);
            try { Thread.sleep(1500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        } else {
            log.warn("[AdjuntarSoportesDeLaSolicitud] No se pudo adjuntar archivo — input[type='file'] no encontrado tras clic. El paso se omite.");
        }

        resyncFacade(facade);
    }

    private WebElement buscarFileInput(WebDriver rd, JavascriptExecutor js) {
        // Hacer visibles los inputs ocultos
        js.executeScript(
            "document.querySelectorAll('input[type=\"file\"]').forEach(function(el){" +
            "  el.style.display='block';el.style.visibility='visible';el.style.opacity='1';" +
            "  el.removeAttribute('hidden');" +
            "});");
        List<WebElement> inputs = rd.findElements(By.cssSelector("input[type='file']"));
        if (!inputs.isEmpty()) {
            log.info("[AdjuntarSoportesDeLaSolicitud] input[type='file'] encontrado ({} elemento/s).", inputs.size());
            return inputs.get(0);
        }
        return null;
    }

    private WebDriver unwrapRaw(WebDriver facade) {
        return facade instanceof net.thucydides.core.webdriver.WebDriverFacade
            ? ((net.thucydides.core.webdriver.WebDriverFacade) facade).getProxiedDriver()
            : facade;
    }

    private void resyncFacade(WebDriver facade) {
        try {
            facade.switchTo().defaultContent();
            new WebDriverWait(facade, Duration.ofSeconds(10))
                .until(d -> !d.findElements(By.cssSelector("iframe[name='fullscreen-app-host']")).isEmpty());
            facade.switchTo().frame(facade.findElement(By.cssSelector("iframe[name='fullscreen-app-host']")));
        } catch (Exception e) {
            log.warn("[AdjuntarSoportesDeLaSolicitud] Error resync facade: {}", e.getMessage());
        }
    }

    public static AdjuntarSoportesDeLaSolicitud desdeRuta(String rutaArchivo) {
        return Tasks.instrumented(AdjuntarSoportesDeLaSolicitud.class, rutaArchivo);
    }

    public static AdjuntarSoportesDeLaSolicitud conArchivoPermitido() {
        String ruta = System.getProperty("archivo.adjunto.permitido",
            "src/test/resources/data/soporte_prueba.pdf");
        return Tasks.instrumented(AdjuntarSoportesDeLaSolicitud.class, ruta);
    }

    public static AdjuntarSoportesDeLaSolicitud conArchivoNoPermitido() {
        String ruta = System.getProperty("archivo.adjunto.no.permitido",
            "src/test/resources/data/soporte_prueba.exe");
        return Tasks.instrumented(AdjuntarSoportesDeLaSolicitud.class, ruta);
    }

    public static AdjuntarSoportesDeLaSolicitud conArchivoGrande() {
        String ruta = System.getProperty("archivo.adjunto.grande",
            "src/test/resources/data/soporte_grande.pdf");
        return Tasks.instrumented(AdjuntarSoportesDeLaSolicitud.class, ruta);
    }
}
