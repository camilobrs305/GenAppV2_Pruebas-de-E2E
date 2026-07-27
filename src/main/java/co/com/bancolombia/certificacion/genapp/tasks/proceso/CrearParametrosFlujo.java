package co.com.bancolombia.certificacion.genapp.tasks.proceso;

import co.com.bancolombia.certificacion.genapp.utils.EnvironmentReader;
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
 * Espera el popup "Crear parámetros" y completa nombre + dropdowns obligatorios.
 * Usa raw driver + eventos JS porque Power Apps Canvas no reacciona a sendKeys solo.
 */
public class CrearParametrosFlujo implements Task {

    private static final Logger log = LoggerFactory.getLogger(CrearParametrosFlujo.class);
    private static final String IFRAME = "fullscreen-app-host";

    private final String nombreFlujo;
    private final String descripcion;

    public CrearParametrosFlujo(String nombreFlujo, String descripcion) {
        this.nombreFlujo = nombreFlujo;
        this.descripcion = descripcion;
    }

    @Override
    @Step("{0} completa el formulario de parámetros del flujo '#nombreFlujo'")
    public <T extends Actor> void performAs(T actor) {
        log.info("[CrearParametrosFlujo] Llenando formulario con nombre: {}", nombreFlujo);

        WebDriver facade = BrowseTheWeb.as(actor).getDriver();
        WebDriver raw = facade instanceof net.thucydides.core.webdriver.WebDriverFacade
            ? ((net.thucydides.core.webdriver.WebDriverFacade) facade).getProxiedDriver()
            : facade;
        JavascriptExecutor js = (JavascriptExecutor) raw;
        final WebDriver rd = raw;

        // elUsuarioIniciaLaCreacionDe ya verificó que el popup está abierto.
        // Asegurar que el driver esté dentro del iframe (Serenity puede haber reiniciado contexto).
        boolean insideIframe = false;
        try {
            insideIframe = Boolean.TRUE.equals(js.executeScript("return window !== window.top;"));
        } catch (Exception e) {
            log.warn("[CrearParametrosFlujo] No se pudo verificar contexto iframe: {}", e.getMessage());
        }
        if (!insideIframe) {
            log.info("[CrearParametrosFlujo] Driver en defaultContent — re-entrando iframe.");
            rd.switchTo().defaultContent();
            new WebDriverWait(rd, Duration.ofSeconds(10))
                .until(d -> !d.findElements(By.cssSelector("iframe[name='" + IFRAME + "']")).isEmpty());
            rd.switchTo().frame(rd.findElement(By.cssSelector("iframe[name='" + IFRAME + "']")));
        }

        // Esperar que el popup (input NOMBRE o botón Guardar) esté visible
        new WebDriverWait(rd, Duration.ofSeconds(20))
            .until(d -> {
                try {
                    Long n = (Long) js.executeScript(
                        "var c=0;" +
                        "c+=document.querySelectorAll('input[placeholder=\"Ej: Flujo Bancolombia\"]').length;" +
                        "var btns=document.querySelectorAll('button.appmagic-button-container');" +
                        "for(var i=0;i<btns.length;i++){" +
                        "  if((btns[i].textContent||'').replace(/\\s+/g,' ').trim()==='Guardar parámetros'){c++;break;}" +
                        "}" +
                        "return c;");
                    return n != null && n > 0;
                } catch (Exception e) { return false; }
            });
        log.info("[CrearParametrosFlujo] Popup visible — llenando formulario.");
        // Esperar animación del popup antes de interactuar (igual que CrearActividad)
        try { Thread.sleep(1500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        // Obtener todos los inputs de texto del popup (excluir checkboxes)
        List<WebElement> allInputs = rd.findElements(By.xpath(
            "//input[@aria-label='GenApp' and (@type='text' or not(@type))]"));
        log.info("[CrearParametrosFlujo] Inputs de texto encontrados: {}", allInputs.size());

        // ── NOMBRE DEL FLUJO (placeholder='Ej: Flujo Bancolombia') ──
        WebElement inputNombre = rd.findElement(By.xpath(
            "//input[@aria-label='GenApp' and @placeholder='Ej: Flujo Bancolombia']"));
        js.executeScript("arguments[0].focus();", inputNombre);
        inputNombre.sendKeys(nombreFlujo);
        log.info("[CrearParametrosFlujo] Nombre del flujo ingresado.");

        // ── DESCRIPCIÓN (placeholder contiene 'Mensaje') ──
        try {
            WebElement inputDesc = rd.findElement(By.xpath(
                "//input[@aria-label='GenApp' and contains(@placeholder,'Mensaje')]"));
            js.executeScript("arguments[0].focus();", inputDesc);
            String desc = (descripcion == null || descripcion.isEmpty()) ? "Descripción automática" : descripcion;
            inputDesc.sendKeys(desc);
            log.info("[CrearParametrosFlujo] Descripción ingresada.");
        } catch (Exception e) {
            log.warn("[CrearParametrosFlujo] No se encontró input descripción: {}", e.getMessage());
        }

        // ── VALOR (placeholder='0') ──
        try {
            WebElement inputValor = rd.findElement(By.xpath(
                "//input[@aria-label='GenApp' and @placeholder='0']"));
            js.executeScript("arguments[0].focus();", inputValor);
            inputValor.sendKeys("1");
            log.info("[CrearParametrosFlujo] VALOR ingresado.");
        } catch (Exception e) {
            log.warn("[CrearParametrosFlujo] No se encontró input valor: {}", e.getMessage());
        }

        // ── 5 DROPDOWNS OBLIGATORIOS ──
        clickFirstDropdownOption(rd, js, "CATEGORÍA");
        clickFirstDropdownOption(rd, js, "SUBCATEGORÍA");
        clickFirstDropdownOption(rd, js, "TIPO DE EJECUCIÓN");
        clickFirstDropdownOption(rd, js, "CÓDIGO DE PROCESO");
        clickFirstDropdownOption(rd, js, "GENERACIÓN DE VALOR");

        // ── DIAGNÓSTICO PRE-GUARDAR: estado del botón y valores de inputs ──
        try {
            String preSave = (String) js.executeScript(
                "var inps=Array.from(document.querySelectorAll('input[aria-label=\"GenApp\"]'))" +
                "  .map(function(i){return '[ph='+i.getAttribute('placeholder')+' val='+i.value+']';}).join(' ');" +
                "var btn=Array.from(document.querySelectorAll('button.appmagic-button-container'))" +
                "  .find(function(b){return (b.textContent||'').replace(/\\s+/g,' ').trim()==='Guardar parámetros';});" +
                "var btnState=btn?('disabled='+btn.getAttribute('disabled')+' aria-disabled='+btn.getAttribute('aria-disabled')):'NOT_FOUND';" +
                "return 'INPUTS:'+inps+' GUARDAR:'+btnState;");
            log.info("[CrearParametrosFlujo] PRE-SAVE: {}", preSave);
        } catch (Exception e) {
            log.warn("[CrearParametrosFlujo] Error diagnóstico pre-save: {}", e.getMessage());
        }

        log.info("[CrearParametrosFlujo] Formulario completado.");

        // Re-sync facade
        facade.switchTo().defaultContent();
        new WebDriverWait(facade, Duration.ofSeconds(10))
            .until(d -> !d.findElements(By.cssSelector("iframe[name='" + IFRAME + "']")).isEmpty());
        facade.switchTo().frame(facade.findElement(By.cssSelector("iframe[name='" + IFRAME + "']")));
    }

    /**
     * Hace click en el PRIMER input_FilterStatus_Example disponible y selecciona
     * la primera opción. Tras cada selección Power Apps cambia el aria-label del
     * dropdown seleccionado, por lo que siempre se ataca el índice 0.
     */
    private static final String JS_POINTER_CLICK_FIRST_DROPDOWN =
        "var el=document.querySelector('[aria-label=\"input_FilterStatus_Example\"]');" +
        "if(el){var opt={bubbles:true,cancelable:true,view:window,pointerType:'mouse',isPrimary:true,button:0,buttons:1};" +
        "el.dispatchEvent(new PointerEvent('pointerover',opt));" +
        "el.dispatchEvent(new PointerEvent('pointerdown',opt));" +
        "el.dispatchEvent(new MouseEvent('mousedown',{bubbles:true,cancelable:true,view:window,button:0,buttons:1}));" +
        "el.dispatchEvent(new PointerEvent('pointerup',opt));" +
        "el.dispatchEvent(new MouseEvent('mouseup',{bubbles:true,cancelable:true,view:window,button:0,buttons:0}));" +
        "el.dispatchEvent(new MouseEvent('click',{bubbles:true,cancelable:true,view:window,button:0,buttons:0}));}";

    private void clickFirstDropdownOption(WebDriver rd, JavascriptExecutor js, String label) {
        try {
            new WebDriverWait(rd, Duration.ofSeconds(10))
                .until(d -> !d.findElements(By.cssSelector("[aria-label='input_FilterStatus_Example']")).isEmpty());

            // PointerEvent — un click() plano abre el combobox de forma intermitente
            // en Power Apps Canvas (funcionó para CATEGORÍA/SUBCATEGORÍA pero falló
            // en los 3 dropdowns siguientes en la misma corrida).
            js.executeScript(JS_POINTER_CLICK_FIRST_DROPDOWN);

            boolean optVisible = false;
            for (int attempt = 0; attempt < 3 && !optVisible; attempt++) {
                try {
                    new WebDriverWait(rd, Duration.ofSeconds(7))
                        .until(d -> !d.findElements(By.xpath("//*[@role='option']")).isEmpty());
                    optVisible = true;
                } catch (Exception ex) {
                    js.executeScript(JS_POINTER_CLICK_FIRST_DROPDOWN);
                }
            }
            if (!optVisible) {
                log.warn("[CrearParametrosFlujo] No aparecieron opciones para {}, continuando.", label);
                return;
            }
            try { Thread.sleep(300); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

            js.executeScript(
                "var opt=document.querySelector('[role=\"option\"]');" +
                "if(opt){var o={bubbles:true,cancelable:true,view:window,pointerType:'mouse',isPrimary:true,button:0,buttons:1};" +
                "opt.dispatchEvent(new PointerEvent('pointerdown',o));" +
                "opt.dispatchEvent(new PointerEvent('pointerup',o));" +
                "opt.dispatchEvent(new MouseEvent('click',{bubbles:true,cancelable:true,view:window,button:0,buttons:0}));}");
            new WebDriverWait(rd, Duration.ofSeconds(5))
                .until(d -> d.findElements(By.xpath("//*[@role='option']")).isEmpty());
            log.info("[CrearParametrosFlujo] {} seleccionado.", label);
        } catch (Exception e) {
            log.warn("[CrearParametrosFlujo] Error seleccionando {}: {}", label, e.getMessage());
        }
    }

    public static CrearParametrosFlujo conDatosValidos() {
        String base   = EnvironmentReader.getProperty("flujo.nombre", "Flujo Auto");
        String nombre = base + " " + System.currentTimeMillis();
        String desc   = EnvironmentReader.getProperty("flujo.descripcion", "Descripción generada por automatización");
        return Tasks.instrumented(CrearParametrosFlujo.class, nombre, desc);
    }

    public static CrearParametrosFlujo conNombre(String nombre) {
        return Tasks.instrumented(CrearParametrosFlujo.class, nombre, "");
    }
}
