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
 * Crea un campo en el módulo Administrar Flujo (RC05).
 * Localizadores anclados al popup de Crear campo de AdminFlujo (DOM 27/06/2026).
 * NOTA: NO mezclar con CrearCampo.java (RC02 - Crear Flujo).
 */
public class CrearCampoAdminFlujo implements Task {

    private static final Logger log = LoggerFactory.getLogger(CrearCampoAdminFlujo.class);
    private static final Random RND = new Random();
    private static final String IFRAME = "fullscreen-app-host";

    // ── Localizadores DOM RC05 ────────────────────────────────────────────────
    // El popup de RC05 se detecta por el placeholder único del input nombre
    private static final String NOMBRE_INPUT =
        "//input[@placeholder='Ej: Nombre del solicitante']";

    // Combos scoped al contexto del popup activo (primer y segundo combo visible)
    // TIPO DE CAMPO — primer combo con aria-haspopup en el popup
    private static final String COMBO_TIPO =
        "(//div[.//input[@placeholder='Ej: Nombre del solicitante']]" +
        "/following::*[@role='button' and @aria-haspopup='dialog'])[1]";

    // NOMBRE DE ACTIVIDAD — segundo combo
    private static final String COMBO_ACTIVIDAD =
        "(//div[.//input[@placeholder='Ej: Nombre del solicitante']]" +
        "/following::*[@role='button' and @aria-haspopup='dialog'])[2]";

    private static final String MENSAJE_AYUDA =
        "//textarea[contains(@placeholder,'Ingresa solo valores') or contains(@placeholder,'Ingresa un mensaje')]";

    private static final String SWITCH_OBLIGATORIO =
        "//*[@role='listitem'][.//pre[normalize-space()='Campo obligatorio']]//input[@role='switch']";

    private static final String SWITCH_TEXTO_EXTENDIDO =
        "//*[@role='listitem'][.//pre[normalize-space()='Texto extendido']]//input[@role='switch']";

    private static final String BTN_GUARDAR_HABILITADO =
        "//button[not(@disabled)][.//div[normalize-space()='Guardar campo']]";

    private static final String BTN_GUARDAR =
        "//button[.//div[normalize-space()='Guardar campo']]";

    /** Último nombre de campo generado — usado por Scenario Outline via actor.recall(). */
    public static volatile String ultimoNombreGenerado = "";

    // ── Constructor ───────────────────────────────────────────────────────────
    private final String nombre;
    private final String tipo;
    private final String actividad;

    public CrearCampoAdminFlujo(String nombre, String tipo, String actividad) {
        this.nombre    = nombre;
        this.tipo      = tipo;
        this.actividad = actividad;
    }

    public static CrearCampoAdminFlujo con(String nombre, String tipo, String actividad) {
        return Tasks.instrumented(CrearCampoAdminFlujo.class, nombre, tipo, actividad);
    }

    // ── performAs ─────────────────────────────────────────────────────────────
    @Override
    @Step("{0} crea el campo AdminFlujo '#nombre' tipo '#tipo' actividad '#actividad'")
    public <T extends Actor> void performAs(T actor) {
        log.info("[CrearCampoAdminFlujo] nombre={} tipo={} actividad={}", nombre, tipo, actividad);

        WebDriver facade = BrowseTheWeb.as(actor).getDriver();
        WebDriver raw = facade instanceof net.thucydides.core.webdriver.WebDriverFacade
            ? ((net.thucydides.core.webdriver.WebDriverFacade) facade).getProxiedDriver() : facade;
        JavascriptExecutor js = (JavascriptExecutor) raw;

        reentrarIframe(raw);

        // 1. Click en "Crear campo"
        new WebDriverWait(raw, Duration.ofSeconds(20))
            .until(d -> !d.findElements(By.xpath(
                "//button[contains(@class,'appmagic-button-container') and .//div[normalize-space()='Crear campo']]"
            )).isEmpty());
        js.executeScript(
            "var btns=document.querySelectorAll('button.appmagic-button-container');" +
            "for(var i=0;i<btns.length;i++){" +
            "  if((btns[i].textContent||'').replace(/\\s+/g,' ').trim().indexOf('Crear campo')>=0)" +
            "    {btns[i].click();break;}" +
            "}"
        );
        log.info("[CrearCampoAdminFlujo] Click en 'Crear campo'.");

        // 2. Esperar que el popup esté visible
        new WebDriverWait(raw, Duration.ofSeconds(20))
            .until(d -> !d.findElements(By.xpath(NOMBRE_INPUT)).isEmpty());
        try { Thread.sleep(800); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        // 3. Nombre
        String nombreFinal = generarNombre(nombre);
        ultimoNombreGenerado = nombreFinal;
        log.info("[CrearCampoAdminFlujo] Nombre generado: '{}'", nombreFinal);
        WebElement inp = raw.findElement(By.xpath(NOMBRE_INPUT));
        inp.click();
        inp.clear();
        inp.sendKeys(nombreFinal);
        js.executeScript("arguments[0].blur();", inp);
        try { Thread.sleep(400); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        log.info("[CrearCampoAdminFlujo] NOMBRE llenado: '{}'", nombreFinal);

        // 4. TIPO DE CAMPO
        seleccionarCombo(raw, js, COMBO_TIPO, tipo, "TIPO");

        // 5. NOMBRE DE ACTIVIDAD
        seleccionarCombo(raw, js, COMBO_ACTIVIDAD, actividad, "ACTIVIDAD");

        // 6. MENSAJE DE AYUDA (opcional)
        try {
            List<WebElement> tas = raw.findElements(By.xpath(MENSAJE_AYUDA));
            if (!tas.isEmpty()) {
                WebElement ta = tas.get(0);
                ta.click();
                ta.sendKeys("Mensaje de ayuda automático");
                js.executeScript("arguments[0].blur();", ta);
                log.info("[CrearCampoAdminFlujo] MENSAJE DE AYUDA llenado.");
            }
        } catch (Exception e) {
            log.warn("[CrearCampoAdminFlujo] MENSAJE DE AYUDA omitido: {}", e.getMessage());
        }

        // 7. Re-entrar iframe antes de esperar botón
        reentrarIframe(raw);

        // 8. Esperar que "Guardar campo" se habilite
        log.info("[CrearCampoAdminFlujo] Esperando que 'Guardar campo' se habilite...");
        try {
            new WebDriverWait(raw, Duration.ofSeconds(20))
                .until(d -> !d.findElements(By.xpath(BTN_GUARDAR_HABILITADO)).isEmpty());
        } catch (Exception e) {
            List<WebElement> btn = raw.findElements(By.xpath(BTN_GUARDAR));
            log.warn("[CrearCampoAdminFlujo] Guardar sigue deshabilitado — disabled='{}' aria-disabled='{}'",
                btn.isEmpty() ? "NOT_FOUND" : btn.get(0).getAttribute("disabled"),
                btn.isEmpty() ? "N/A" : btn.get(0).getAttribute("aria-disabled"));
            throw e;
        }

        // 9. Click en "Guardar campo"
        WebElement btnGuardar = raw.findElement(By.xpath(BTN_GUARDAR_HABILITADO));
        try {
            WebElement label = btnGuardar.findElement(By.cssSelector("div.appmagic-button-label"));
            new Actions(raw).moveToElement(label).click().perform();
        } catch (Exception e) {
            new Actions(raw).moveToElement(btnGuardar).click().perform();
        }
        log.info("[CrearCampoAdminFlujo] Click en 'Guardar campo'.");

        // 10. Esperar cierre del popup
        try {
            new WebDriverWait(raw, Duration.ofSeconds(10))
                .until(d -> d.findElements(By.xpath(NOMBRE_INPUT)).isEmpty() ||
                    d.findElements(By.xpath(NOMBRE_INPUT)).stream()
                        .noneMatch(el -> { try { return el.isDisplayed(); } catch (Exception ex) { return false; } }));
        } catch (Exception e) {
            log.info("[CrearCampoAdminFlujo] Timeout cierre popup — continuando.");
        }

        try { Thread.sleep(800); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        log.info("[CrearCampoAdminFlujo] Campo '{}' guardado.", nombreFinal);
        reentrarIframe(raw);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void seleccionarCombo(WebDriver rd, JavascriptExecutor js,
                                   String xpathBtn, String valor, String label) {
        List<WebElement> btns = rd.findElements(By.xpath(xpathBtn));
        if (btns.isEmpty()) {
            log.warn("[CrearCampoAdminFlujo] Combo {} no encontrado.", label);
            return;
        }
        WebElement comboBtn = btns.get(0);
        log.info("[CrearCampoAdminFlujo] Abriendo flyout '{}' para '{}'.", label, valor);
        new Actions(rd).moveToElement(comboBtn).click().perform();

        // Esperar opciones
        boolean abierto = false;
        for (int i = 0; i < 3 && !abierto; i++) {
            try {
                new WebDriverWait(rd, Duration.ofSeconds(5))
                    .until(d -> !d.findElements(By.xpath("//li[@role='option']")).isEmpty());
                abierto = true;
            } catch (Exception ex) {
                log.info("[CrearCampoAdminFlujo] Flyout {} no abierto, reintento {}.", label, i + 1);
                new Actions(rd).moveToElement(comboBtn).click().perform();
            }
        }
        if (!abierto) {
            log.warn("[CrearCampoAdminFlujo] Flyout '{}' no abrió.", label);
            return;
        }

        try { Thread.sleep(300); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        // Buscar opción por texto exacto primero
        String xpathOpcion = "//li[@role='option' and normalize-space(.)='" + valor + "']";
        List<WebElement> opciones = rd.findElements(By.xpath(xpathOpcion));
        if (opciones.isEmpty()) {
            opciones = rd.findElements(By.xpath("//li[@role='option']"));
            log.info("[CrearCampoAdminFlujo] Opción '{}' no encontrada exacta — {} opciones disponibles.", valor, opciones.size());
        }
        if (opciones.isEmpty()) {
            log.warn("[CrearCampoAdminFlujo] Sin opciones en flyout '{}'.", label);
            return;
        }
        for (WebElement o : opciones) {
            log.info("[CrearCampoAdminFlujo]   [{}] '{}'", label, o.getText().trim());
        }

        WebElement opcion = opciones.get(0);
        List<WebElement> spans = opcion.findElements(
            By.cssSelector("span.itemTemplateLabel_dqr75c, span[class*='itemTemplate'], span[class*='label']"));
        if (!spans.isEmpty()) {
            new Actions(rd).moveToElement(spans.get(0)).click().perform();
        } else {
            new Actions(rd).moveToElement(opcion).click().perform();
        }
        log.info("[CrearCampoAdminFlujo] '{}' '{}' seleccionado via Actions.", label, valor);
        try { Thread.sleep(400); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    private void reentrarIframe(WebDriver rd) {
        rd.switchTo().defaultContent();
        new WebDriverWait(rd, Duration.ofSeconds(10))
            .until(d -> !d.findElements(By.cssSelector("iframe[name='" + IFRAME + "']")).isEmpty());
        rd.switchTo().frame(rd.findElement(By.cssSelector("iframe[name='" + IFRAME + "']")));
    }

    private static String generarNombre(String base) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        String prefijo = base.toUpperCase().replaceAll("[^A-Z0-9]", "");
        StringBuilder sb = new StringBuilder(prefijo);
        for (int i = 0; i < 4; i++) sb.append(chars.charAt(RND.nextInt(chars.length())));
        return sb.toString();
    }
}
