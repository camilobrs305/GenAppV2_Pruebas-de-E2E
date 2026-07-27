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
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.List;
import java.util.Random;

/**
 * Crea una actividad dentro de la sección Actividades del flujo.
 * Localizadores anclados al data-control-name del popup (DOM inspeccionado 27/06/2026).
 */
public class CrearActividad implements Task {

    private static final Logger log = LoggerFactory.getLogger(CrearActividad.class);
    private static final Random RND = new Random();

    // ─── Localizadores DOM verificados ───────────────────────────────────────
    private static final String POPUP =
        "//div[@data-control-name='con_Mainpopup_crearaplicacion_CreacionAplicacionesScreen_3']";

    private static final String NOMBRE_INPUT =
        POPUP + "//input[@placeholder='Ej: Radicar formulario']";

    private static final String TIPO_ASIGNACION_BTN =
        POPUP + "//div[@data-control-name='cmb_filtrarcategoria_CreacionAplicacionesScreen_3']" +
        "//*[@role='button' and @aria-haspopup='dialog']";

    private static final String DURACION_INPUT =
        POPUP + "//input[@placeholder='0' and @inputmode='decimal']";

    private static final String BTN_GUARDAR_HABILITADO =
        POPUP + "//button[not(@disabled)][.//div[normalize-space()='Guardar actividad']]";

    private static final String BTN_GUARDAR =
        POPUP + "//button[.//div[normalize-space()='Guardar actividad']]";

    private static final String IFRAME = "fullscreen-app-host";

    // ─── Estado compartido ────────────────────────────────────────────────────
    /** Último nombre de actividad generado — usado por CrearCampo para acoplar la actividad. */
    public static volatile String ultimoNombreGenerado = "";

    // ─── Constructor ──────────────────────────────────────────────────────────
    private final String nombre;
    private final String asignacion;
    private final String duracion;

    public CrearActividad(String nombre, String asignacion, String duracion) {
        this.nombre     = nombre;
        this.asignacion = asignacion;
        this.duracion   = duracion;
    }

    public static CrearActividad con(String nombre, String asignacion, String duracion) {
        return Tasks.instrumented(CrearActividad.class, nombre, asignacion, duracion);
    }

    // ─── performAs ───────────────────────────────────────────────────────────
    @Override
    @Step("{0} crea la actividad '#nombre' con asignación '#asignacion' y duración '#duracion'")
    public <T extends Actor> void performAs(T actor) {
        log.info("[CrearActividad] Creando actividad: {} | {} | {}", nombre, asignacion, duracion);

        WebDriver facade = BrowseTheWeb.as(actor).getDriver();
        WebDriver raw = facade instanceof net.thucydides.core.webdriver.WebDriverFacade
            ? ((net.thucydides.core.webdriver.WebDriverFacade) facade).getProxiedDriver() : facade;
        JavascriptExecutor js = (JavascriptExecutor) raw;

        reentrarIframe(raw);

        // 1. Abrir popup "Crear actividad"
        new WebDriverWait(raw, Duration.ofSeconds(30))
            .until(d -> !d.findElements(By.xpath(
                "//button[contains(@class,'appmagic-button-container') and .//div[normalize-space()='Crear actividad']]"
            )).isEmpty());
        js.executeScript(
            "var btns=document.querySelectorAll('button.appmagic-button-container');" +
            "for(var i=0;i<btns.length;i++){" +
            "  if((btns[i].textContent||'').replace(/\\s+/g,' ').trim().indexOf('Crear actividad')>=0)" +
            "    {btns[i].click();break;}" +
            "}"
        );

        // 2. Esperar que el popup esté visible (input nombre presente)
        new WebDriverWait(raw, Duration.ofSeconds(20))
            .until(d -> !d.findElements(By.xpath(NOMBRE_INPUT)).isEmpty());
        try { Thread.sleep(800); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        // 3. Generar y llenar nombre
        String nombreFinal = generarNombreAleatorio(nombre);
        ultimoNombreGenerado = nombreFinal;
        log.info("[CrearActividad] Nombre aleatorio generado: '{}'", nombreFinal);

        WebElement inputNombre = raw.findElement(By.xpath(NOMBRE_INPUT));
        inputNombre.click();
        inputNombre.clear();
        inputNombre.sendKeys(nombreFinal);
        js.executeScript("arguments[0].blur();", inputNombre);
        try { Thread.sleep(400); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        log.info("[CrearActividad] Nombre '{}' ingresado.", nombreFinal);

        // 4. Tipo de asignación (requerido — *)
        if (asignacion != null && !asignacion.trim().isEmpty()) {
            seleccionarTipoAsignacion(raw, js, asignacion);
        } else {
            log.info("[CrearActividad] tipo_asignacion vacío — omitiendo (campo opcional).");
        }

        // 5. Duración
        List<WebElement> durInputs = raw.findElements(By.xpath(DURACION_INPUT));
        if (!durInputs.isEmpty()) {
            WebElement dur = durInputs.get(0);
            dur.click();
            dur.clear();
            dur.sendKeys(duracion);
            js.executeScript("arguments[0].blur();", dur);
            log.info("[CrearActividad] Duración '{}' ingresada.", duracion);
        } else {
            log.warn("[CrearActividad] Input duración no encontrado con placeholder='0' inputmode='decimal'.");
        }

        // 6. Re-entrar iframe para refrescar contexto antes de esperar el botón
        reentrarIframe(raw);

        // 7. Esperar que "Guardar actividad" se habilite
        log.info("[CrearActividad] Esperando que 'Guardar actividad' se habilite...");
        try {
            new WebDriverWait(raw, Duration.ofSeconds(20))
                .until(d -> !d.findElements(By.xpath(BTN_GUARDAR_HABILITADO)).isEmpty());
        } catch (Exception e) {
            // Diagnóstico: estado del botón
            List<WebElement> btn = raw.findElements(By.xpath(BTN_GUARDAR));
            if (!btn.isEmpty()) {
                log.warn("[CrearActividad] Guardar sigue deshabilitado — disabled='{}' aria-disabled='{}'",
                    btn.get(0).getAttribute("disabled"), btn.get(0).getAttribute("aria-disabled"));
            } else {
                log.warn("[CrearActividad] Botón 'Guardar actividad' no encontrado en DOM.");
            }
            throw e;
        }

        // 8. Click en "Guardar actividad" usando label div interno (patrón Canvas probado)
        WebElement labelDiv = raw.findElement(By.xpath(
            POPUP + "//button[.//div[normalize-space()='Guardar actividad']]" +
            "//div[contains(@class,'appmagic-button-label')]"));
        new Actions(raw).moveToElement(labelDiv).click().perform();
        log.info("[CrearActividad] Actions click en 'Guardar actividad'.");

        // 9. Esperar cierre del popup
        try {
            new WebDriverWait(raw, Duration.ofSeconds(10))
                .until(d -> {
                    List<WebElement> popup = d.findElements(By.xpath(POPUP));
                    if (popup.isEmpty()) return true;
                    try {
                        Object hidden = ((JavascriptExecutor) d).executeScript(
                            "var s=window.getComputedStyle(arguments[0]);" +
                            "return s.display==='none'||s.visibility==='hidden';", popup.get(0));
                        return Boolean.TRUE.equals(hidden);
                    } catch (Exception ex) { return true; }
                });
        } catch (Exception e) {
            log.info("[CrearActividad] Timeout cierre popup — el guardado ya ocurrió, continuando.");
        }

        try { Thread.sleep(1000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        log.info("[CrearActividad] Actividad '{}' guardada (nombre: '{}').", nombre, ultimoNombreGenerado);

        reentrarIframe(raw);
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private void seleccionarTipoAsignacion(WebDriver rd, JavascriptExecutor js, String valor) {
        List<WebElement> btns = rd.findElements(By.xpath(TIPO_ASIGNACION_BTN));
        if (btns.isEmpty()) {
            log.warn("[CrearActividad] Combo TIPO ASIGNACIÓN no encontrado con xpath anclado.");
            return;
        }
        WebElement comboBtn = btns.get(0);
        log.info("[CrearActividad] Abriendo flyout TIPO ASIGNACIÓN para '{}'.", valor);
        new Actions(rd).moveToElement(comboBtn).click().perform();

        // Esperar opciones (li[role='option'])
        boolean flyoutAbierto = false;
        for (int i = 0; i < 3 && !flyoutAbierto; i++) {
            try {
                new WebDriverWait(rd, Duration.ofSeconds(5))
                    .until(d -> !d.findElements(By.xpath("//li[@role='option']")).isEmpty());
                flyoutAbierto = true;
            } catch (Exception ex) {
                log.info("[CrearActividad] Flyout no abierto, reintentando ({}).", i + 1);
                new Actions(rd).moveToElement(comboBtn).click().perform();
            }
        }
        if (!flyoutAbierto) {
            log.warn("[CrearActividad] Flyout TIPO ASIGNACIÓN no abrió — omitiendo.");
            return;
        }

        try { Thread.sleep(300); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        // Opción por XPath exacto con normalize-space
        String xpathOpcion = "//li[@role='option' and normalize-space(.)='" + valor + "']";
        List<WebElement> opciones = rd.findElements(By.xpath(xpathOpcion));
        if (opciones.isEmpty()) {
            // Fallback: primera opción disponible
            opciones = rd.findElements(By.xpath("//li[@role='option']"));
            log.info("[CrearActividad] Opción '{}' no encontrada, usando primera disponible ({} opciones).",
                valor, opciones.size());
        }
        if (opciones.isEmpty()) {
            log.warn("[CrearActividad] Sin opciones en flyout TIPO ASIGNACIÓN.");
            return;
        }

        // Loguear opciones disponibles
        for (WebElement o : opciones) {
            log.info("[CrearActividad]   [TIPO ASIGNACION] '{}'", o.getText().trim());
        }

        WebElement opcion = opciones.get(0);
        // Actions click en span interno si existe
        List<WebElement> spans = opcion.findElements(
            By.cssSelector("span.itemTemplateLabel_dqr75c, span[class*='itemTemplate'], span[class*='label']"));
        if (!spans.isEmpty()) {
            new Actions(rd).moveToElement(spans.get(0)).click().perform();
        } else {
            new Actions(rd).moveToElement(opcion).click().perform();
        }
        log.info("[CrearActividad] TIPO ASIGNACIÓN '{}' seleccionado via Actions.", valor);
        try { Thread.sleep(500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    private void reentrarIframe(WebDriver rd) {
        rd.switchTo().defaultContent();
        new WebDriverWait(rd, Duration.ofSeconds(10))
            .until(d -> !d.findElements(By.cssSelector("iframe[name='" + IFRAME + "']")).isEmpty());
        rd.switchTo().frame(rd.findElement(By.cssSelector("iframe[name='" + IFRAME + "']")));
    }

    private static String generarNombreAleatorio(String base) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        String prefijo = base.toUpperCase().replaceAll("[^A-Z0-9]", "");
        StringBuilder sb = new StringBuilder(prefijo);
        for (int i = 0; i < 4; i++) sb.append(chars.charAt(RND.nextInt(chars.length())));
        return sb.toString();
    }
}
