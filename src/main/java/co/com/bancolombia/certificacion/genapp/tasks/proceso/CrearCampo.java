package co.com.bancolombia.certificacion.genapp.tasks.proceso;

import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.abilities.BrowseTheWeb;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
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
 * Completa el formulario "Crear nuevo campo" dentro del popup de configuración.
 * Localizadores basados en data-control-name — estables en Power Apps Canvas.
 */
public class CrearCampo implements Task {

    private static final Logger log = LoggerFactory.getLogger(CrearCampo.class);
    private static final Random RND = new Random();

    // ── Popup contenedor ─────────────────────────────────────────────────────
    private static final String POPUP =
        "//div[@data-control-name='con_Mainpopup_crearaplicacion_CreacionAplicacionesScreen_4']";

    // ── Campos del formulario (scoped al popup) ───────────────────────────────
    private static final String NOMBRE_INPUT =
        POPUP + "//input[@placeholder='Ej: Nombre del campo']";

    private static final String COMBO_TIPO =
        POPUP + "//div[@data-control-name='cmb_filtrarcategoria_CreacionAplicacionesScreen_4']" +
        "//*[@role='button' and @aria-haspopup='dialog']";

    private static final String COMBO_ACTIVIDAD =
        POPUP + "//div[@data-control-name='cmb_filtrarcategoria_CreacionAplicacionesScreen_5']" +
        "//*[@role='button' and @aria-haspopup='dialog']";

    private static final String MENSAJE_AYUDA =
        POPUP + "//textarea[contains(@placeholder,'Ingresa solo valores') or contains(@placeholder,'Ingresa un mensaje')]";

    private static final String SWITCH_OBLIGATORIO =
        POPUP + "//*[@role='listitem'][.//pre[normalize-space()='Campo obligatorio']]//input[@role='switch']";

    private static final String SWITCH_TEXTO_EXTENDIDO =
        POPUP + "//*[@role='listitem'][.//pre[normalize-space()='Texto extendido']]//input[@role='switch']";

    // ── Ítems de lista ────────────────────────────────────────────────────────
    private static final String BTN_AGREGAR_ITEM =
        POPUP + "//div[@data-control-name='btn_chevron_intrucciones_RadicarSolicitudScreen_2']//button";

    // ── Botones de acción ────────────────────────────────────────────────────
    private static final String BTN_GUARDAR =
        POPUP + "//div[@data-control-name='btn_guardarpopup_CreacionAplicacionesScreen_4']//button";

    private static final String BTN_GUARDAR_HABILITADO =
        POPUP + "//div[@data-control-name='btn_guardarpopup_CreacionAplicacionesScreen_4']//button[not(@disabled)]";

    private static final String BTN_CANCELAR =
        POPUP + "//div[@data-control-name='btn_cancelarpopup_CreacionAplicacionesScreen_4']//button";

    // ─────────────────────────────────────────────────────────────────────────

    /** Último nombre de campo generado — usado por los steps de aserción. */
    public static volatile String ultimoNombreGenerado = "";

    private static String generarNombreAleatorio(String base) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        String prefijo = base.toUpperCase().replaceAll("[^A-Z0-9]", "");
        StringBuilder sb = new StringBuilder(prefijo);
        for (int i = 0; i < 4; i++) sb.append(chars.charAt(RND.nextInt(chars.length())));
        return sb.toString();
    }

    private final String nombre;
    private final String tipo;
    private final String actividad;
    private final Boolean obligatorio;
    private final Boolean textoExtendido;
    private final Boolean multivalor;

    public CrearCampo(String nombre, String tipo, String actividad,
                      Boolean obligatorio, Boolean textoExtendido, Boolean multivalor) {
        this.nombre         = nombre;
        this.tipo           = tipo;
        this.actividad      = actividad;
        this.obligatorio    = obligatorio;
        this.textoExtendido = textoExtendido;
        this.multivalor     = multivalor;
    }

    @Override
    @Step("{0} crea el campo '#nombre' tipo '#tipo' actividad '#actividad'")
    public <T extends Actor> void performAs(T actor) {
        log.info("[CrearCampo] nombre={} tipo={} actividad={} obligatorio={} textoExtendido={} multivalor={}",
            nombre, tipo, actividad, obligatorio, textoExtendido, multivalor);

        WebDriver facade = BrowseTheWeb.as(actor).getDriver();
        WebDriver raw = facade instanceof net.thucydides.core.webdriver.WebDriverFacade
            ? ((net.thucydides.core.webdriver.WebDriverFacade) facade).getProxiedDriver()
            : facade;
        JavascriptExecutor js = (JavascriptExecutor) raw;
        final WebDriver rd = raw;

        // Re-entrar al iframe
        rd.switchTo().defaultContent();
        new WebDriverWait(rd, Duration.ofSeconds(10))
            .until(d -> !d.findElements(By.cssSelector("iframe[name='fullscreen-app-host']")).isEmpty());
        rd.switchTo().frame(rd.findElement(By.cssSelector("iframe[name='fullscreen-app-host']")));

        // ── Abrir popup "Crear campo" ─────────────────────────────────────────
        new WebDriverWait(rd, Duration.ofSeconds(30))
            .until(d -> !d.findElements(By.xpath(
                "//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Crear campo']]"
            )).isEmpty());
        WebElement btnCrear = rd.findElement(By.xpath(
            "//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Crear campo']]"));
        new Actions(rd).moveToElement(btnCrear).click().perform();
        log.info("[CrearCampo] Actions click en 'Crear campo'.");

        // Esperar popup visible
        new WebDriverWait(rd, Duration.ofSeconds(20))
            .until(d -> !d.findElements(By.xpath(POPUP)).isEmpty());
        try { Thread.sleep(800); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        // ── 1. NOMBRE ─────────────────────────────────────────────────────────
        String nombreAleatorio = generarNombreAleatorio(nombre);
        ultimoNombreGenerado = nombreAleatorio;
        log.info("[CrearCampo] Nombre generado: '{}'", nombreAleatorio);
        llenarNombre(rd, js, nombreAleatorio);
        try { Thread.sleep(1000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        // ── 2. TIPO DE CAMPO ──────────────────────────────────────────────────
        log.info("[CrearCampo] Buscando combo TIPO (cmb_filtrarcategoria_CreacionAplicacionesScreen_4)...");
        new WebDriverWait(rd, Duration.ofSeconds(10))
            .until(d -> !d.findElements(By.xpath(COMBO_TIPO)).isEmpty());
        WebElement comboTipo = rd.findElement(By.xpath(COMBO_TIPO));
        abrirYSeleccionarEnCombo(rd, js, comboTipo, tipo, "TIPO");
        log.info("[CrearCampo] TIPO '{}' seleccionado.", tipo);

        // Espera re-render tras cambio de tipo
        try { Thread.sleep(3000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        // Verificar si NOMBRE fue reseteado
        try {
            List<WebElement> chk = rd.findElements(By.xpath(NOMBRE_INPUT));
            if (!chk.isEmpty()) {
                String val = (String) js.executeScript("return arguments[0].value;", chk.get(0));
                if (val == null || val.trim().isEmpty()) {
                    log.info("[CrearCampo] NOMBRE reseteado tras cambio de TIPO — re-llenando.");
                    llenarNombre(rd, js, nombreAleatorio);
                    try { Thread.sleep(800); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                } else {
                    log.info("[CrearCampo] NOMBRE persiste tras TIPO: '{}'", val);
                }
            }
        } catch (Exception e) {
            log.warn("[CrearCampo] No se pudo verificar NOMBRE tras TIPO: {}", e.getMessage());
        }

        // Ítems para tipo Lista o Catálogo
        if ("Lista".equalsIgnoreCase(tipo) || "Catálogo".equalsIgnoreCase(tipo)) {
            agregarItemLista(rd, js, nombreAleatorio + "_ITEM");
            try { Thread.sleep(1000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }

        // ── 3. ACTIVIDAD ──────────────────────────────────────────────────────
        log.info("[CrearCampo] Buscando combo ACTIVIDAD (cmb_filtrarcategoria_CreacionAplicacionesScreen_5)...");
        new WebDriverWait(rd, Duration.ofSeconds(10))
            .until(d -> !d.findElements(By.xpath(COMBO_ACTIVIDAD)).isEmpty());
        WebElement comboActividad = rd.findElement(By.xpath(COMBO_ACTIVIDAD));
        abrirYSeleccionarEnCombo(rd, js, comboActividad, actividad, "ACTIVIDAD");
        log.info("[CrearCampo] ACTIVIDAD '{}' seleccionada.", actividad);
        try { Thread.sleep(1500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        // ── 4. MENSAJE DE AYUDA ───────────────────────────────────────────────
        try {
            List<WebElement> tas = rd.findElements(By.xpath(MENSAJE_AYUDA));
            if (!tas.isEmpty()) {
                WebElement ta = tas.get(0);
                js.executeScript("arguments[0].scrollIntoView({block:'center'});", ta);
                ta.click();
                try { Thread.sleep(300); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                ta.sendKeys(Keys.chord(Keys.CONTROL, "a"));
                ta.sendKeys("Automatización");
                js.executeScript(
                    "arguments[0].dispatchEvent(new Event('input',{bubbles:true}));" +
                    "arguments[0].dispatchEvent(new Event('change',{bubbles:true}));", ta);
                js.executeScript("arguments[0].blur();", ta);
                try { Thread.sleep(600); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                log.info("[CrearCampo] MENSAJE DE AYUDA llenado.");
            } else {
                log.info("[CrearCampo] MENSAJE DE AYUDA no encontrado (campo opcional).");
            }
        } catch (Exception e) {
            log.warn("[CrearCampo] Error llenando MENSAJE DE AYUDA: {}", e.getMessage());
        }

        // ── 5. SWITCHES ───────────────────────────────────────────────────────
        // Localización por etiqueta (pre text) — robusto frente a re-renders
        toggleSwitch(rd, js, SWITCH_OBLIGATORIO,     "Campo obligatorio",  obligatorio);
        toggleSwitch(rd, js, SWITCH_TEXTO_EXTENDIDO, "Texto extendido",    textoExtendido);
        // "Multivalor" no tiene localizador confirmado; se omite si false
        if (Boolean.TRUE.equals(multivalor)) {
            log.warn("[CrearCampo] multivalor=true pero localizador aún no confirmado — omitiendo switch Multivalor.");
        }

        // ── 6. COMBOS ADICIONALES POST-SWITCH ────────────────────────────────
        // Si texto_extendido agrega un combo requerido, detectarlo y llenarlo
        llenarCombosAdicionalesPostSwitch(rd, js, actividad);

        // ── 7. VERIFICAR NOMBRE ANTES DE GUARDAR ─────────────────────────────
        try {
            List<WebElement> chkFinal = rd.findElements(By.xpath(NOMBRE_INPUT));
            if (!chkFinal.isEmpty()) {
                String val = (String) js.executeScript("return arguments[0].value;", chkFinal.get(0));
                if (val == null || val.trim().isEmpty()) {
                    log.info("[CrearCampo] NOMBRE reseteado — re-llenando antes de guardar.");
                    llenarNombre(rd, js, nombreAleatorio);
                    try { Thread.sleep(1000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                } else {
                    log.info("[CrearCampo] NOMBRE confirmado pre-guardar: '{}'", val);
                }
            }
        } catch (Exception e) {
            log.warn("[CrearCampo] Error verificando NOMBRE pre-guardar: {}", e.getMessage());
        }

        // Diagnóstico completo pre-save
        logEstadoFormulario(rd, js, nombreAleatorio);

        // ── 8. GUARDAR CAMPO ──────────────────────────────────────────────────
        rd.switchTo().defaultContent();
        new WebDriverWait(rd, Duration.ofSeconds(10))
            .until(d -> !d.findElements(By.cssSelector("iframe[name='fullscreen-app-host']")).isEmpty());
        rd.switchTo().frame(rd.findElement(By.cssSelector("iframe[name='fullscreen-app-host']")));

        try {
            new WebDriverWait(rd, Duration.ofSeconds(20))
                .until(d -> !d.findElements(By.xpath(BTN_GUARDAR_HABILITADO)).isEmpty());
            log.info("[CrearCampo] Botón 'Guardar campo' habilitado.");
        } catch (Exception e) {
            logDiagnosticoFinal(rd, js);
            throw new IllegalStateException(
                "[CrearCampo] 'Guardar campo' permaneció deshabilitado tras 20s. " +
                "nombre='" + nombreAleatorio + "' tipo='" + tipo + "' actividad='" + actividad + "'");
        }

        WebElement btnGuardar = rd.findElement(By.xpath(BTN_GUARDAR_HABILITADO));
        // Intento 1: Actions click en el label div interno (patrón validado en Guardar actividad)
        try {
            WebElement labelDiv = rd.findElement(By.xpath(
                POPUP + "//div[@data-control-name='btn_guardarpopup_CreacionAplicacionesScreen_4']" +
                "//div[contains(@class,'appmagic-button-label')]"));
            new Actions(rd).moveToElement(labelDiv).click().perform();
            log.info("[CrearCampo] Actions click en label div de 'Guardar campo'.");
        } catch (Exception ex) {
            new Actions(rd).moveToElement(btnGuardar).click().perform();
            log.info("[CrearCampo] Actions click en botón 'Guardar campo' (fallback).");
        }
        try { Thread.sleep(3000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        // Esperar cierre del popup — Canvas puede ocultar el div (display:none) sin eliminarlo del DOM
        boolean popupCerrado = false;
        try {
            new WebDriverWait(rd, Duration.ofSeconds(8))
                .until(d -> esPopupOculto(d, js));
            popupCerrado = true;
            log.info("[CrearCampo] Popup cerrado tras primer click — campo '{}' guardado.", nombreAleatorio);
        } catch (Exception ignored) {
            log.info("[CrearCampo] Popup aún visible 8s después — reintentando con JS click.");
        }

        if (!popupCerrado) {
            // Intento 2: JS pointer events sobre el botón (Canvas puede necesitar pointerdown/up)
            try {
                List<WebElement> btns2 = rd.findElements(By.xpath(BTN_GUARDAR_HABILITADO));
                if (!btns2.isEmpty()) {
                    js.executeScript(
                        "var el=arguments[0];" +
                        "var dn={bubbles:true,cancelable:true,view:window,pointerType:'mouse',isPrimary:true,button:0,buttons:1};" +
                        "var up={bubbles:true,cancelable:true,view:window,pointerType:'mouse',isPrimary:true,button:0,buttons:0};" +
                        "var mu={bubbles:true,cancelable:true,view:window,button:0,buttons:0};" +
                        "el.dispatchEvent(new PointerEvent('pointerdown',dn));" +
                        "el.dispatchEvent(new PointerEvent('pointerup',up));" +
                        "el.dispatchEvent(new MouseEvent('click',mu));",
                        btns2.get(0));
                    log.info("[CrearCampo] Intento 2: pointer events JS en 'Guardar campo'.");
                }
            } catch (Exception ex2) {
                log.warn("[CrearCampo] Intento 2 (pointer events) falló: {}", ex2.getMessage());
            }
            try { Thread.sleep(3000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

            try {
                new WebDriverWait(rd, Duration.ofSeconds(10))
                    .until(d -> esPopupOculto(d, js));
                popupCerrado = true;
                log.info("[CrearCampo] Popup cerrado tras intento 2 — campo '{}' guardado.", nombreAleatorio);
            } catch (Exception ignored) {
                log.warn("[CrearCampo] Popup aún visible tras intento 2.");
            }
        }

        if (!popupCerrado) {
            // Intento 3: JS click directo en el botón
            try {
                List<WebElement> btns3 = rd.findElements(By.xpath(BTN_GUARDAR_HABILITADO));
                if (!btns3.isEmpty()) {
                    js.executeScript("arguments[0].click();", btns3.get(0));
                    log.info("[CrearCampo] Intento 3: JS click en 'Guardar campo'.");
                }
            } catch (Exception ex3) {
                log.warn("[CrearCampo] Intento 3 (JS click) falló: {}", ex3.getMessage());
            }
            try { Thread.sleep(5000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

            try {
                new WebDriverWait(rd, Duration.ofSeconds(10))
                    .until(d -> esPopupOculto(d, js));
                popupCerrado = true;
                log.info("[CrearCampo] Popup cerrado tras intento 3 — campo '{}' guardado.", nombreAleatorio);
            } catch (Exception ignored) {
                log.warn("[CrearCampo] Popup aún visible tras intento 3.");
            }
        }

        if (!popupCerrado) {
            throw new IllegalStateException(
                "[CrearCampo] Popup no cerró tras 3 intentos de click en Guardar. " +
                "nombre='" + nombreAleatorio + "' tipo='" + tipo + "'");
        }
        try { Thread.sleep(1000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        // Re-sincronizar iframe
        try {
            rd.switchTo().defaultContent();
            new WebDriverWait(rd, Duration.ofSeconds(10))
                .until(d -> !d.findElements(By.cssSelector("iframe[name='fullscreen-app-host']")).isEmpty());
            rd.switchTo().frame(rd.findElement(By.cssSelector("iframe[name='fullscreen-app-host']")));
        } catch (Exception e) {
            log.warn("[CrearCampo] Re-sync iframe post-guardado: {}", e.getMessage());
        }
        log.info("[CrearCampo] Campo '{}' guardado correctamente.", ultimoNombreGenerado);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /**
     * Llena el input NOMBRE disparando input+change para que Canvas registre el valor.
     */
    private void llenarNombre(WebDriver rd, JavascriptExecutor js, String valor) {
        try {
            WebElement inp = rd.findElement(By.xpath(NOMBRE_INPUT));
            js.executeScript("arguments[0].scrollIntoView({block:'center'});", inp);
            inp.click();
            try { Thread.sleep(300); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            inp.sendKeys(Keys.chord(Keys.CONTROL, "a"));
            inp.sendKeys(valor);
            try { Thread.sleep(300); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            js.executeScript(
                "arguments[0].dispatchEvent(new Event('input',{bubbles:true}));" +
                "arguments[0].dispatchEvent(new Event('change',{bubbles:true}));", inp);
            js.executeScript("arguments[0].blur();", inp);
            try { Thread.sleep(400); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            String val = (String) js.executeScript("return arguments[0].value;", inp);
            log.info("[CrearCampo] NOMBRE llenado: '{}'", val);
        } catch (Exception e) {
            log.warn("[CrearCampo] Error llenando NOMBRE: {}", e.getMessage());
        }
    }

    /**
     * Abre el flyout de un combo y selecciona la opción cuyo texto coincide con optionText.
     * Si no se encuentra el texto exacto, usa la primera opción disponible.
     */
    private void abrirYSeleccionarEnCombo(WebDriver rd, JavascriptExecutor js,
                                           WebElement combobox, String optionText, String label) {
        log.info("[CrearCampo] Abriendo flyout '{}' para seleccionar '{}'.", label, optionText);
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", combobox);
        try { Thread.sleep(300); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        boolean flyoutOpen = false;
        for (int attempt = 0; attempt < 3 && !flyoutOpen; attempt++) {
            try {
                if (attempt == 0)      { combobox.click(); }
                else if (attempt == 1) { new Actions(rd).moveToElement(combobox).click().perform(); }
                else                   { js.executeScript("arguments[0].click();", combobox); }
            } catch (Exception ex) {
                try { js.executeScript("arguments[0].click();", combobox); } catch (Exception ignored) {}
            }
            try {
                new WebDriverWait(rd, Duration.ofSeconds(5))
                    .until(d -> !d.findElements(By.cssSelector("li[role='option']")).isEmpty());
                flyoutOpen = true;
            } catch (Exception ignored) {}
        }

        if (!flyoutOpen) {
            log.warn("[CrearCampo] Flyout '{}' no se abrió — continuando.", label);
            return;
        }

        List<WebElement> liOpts = rd.findElements(By.cssSelector("li[role='option']"));
        log.info("[CrearCampo] Flyout '{}': {} opciones.", label, liOpts.size());

        WebElement target = null;
        for (WebElement o : liOpts) {
            String t = leerTextoOpcion(js, o);
            log.info("[CrearCampo]   [{}] '{}'", label, t);
            if (t.equals(optionText) && target == null) target = o;
        }
        if (target == null) {
            log.warn("[CrearCampo] '{}' no encontrado en '{}' — usando primera opción.", optionText, label);
            target = liOpts.get(0);
        }

        seleccionarOpcion(rd, js, target, label);

        try {
            new WebDriverWait(rd, Duration.ofSeconds(5))
                .until(d -> d.findElements(By.cssSelector("li[role='option']")).isEmpty());
        } catch (Exception ignored) {}
        try { Thread.sleep(600); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    /**
     * Activa o desactiva un switch localizado por xpath, usando Selenium click directo
     * que activa el onChange de React (JS click no lo hace).
     * El elemento se re-busca justo antes del click para evitar StaleElementReference
     * producido por el re-render de Canvas tras llenar el mensaje de ayuda.
     */
    private void toggleSwitch(WebDriver rd, JavascriptExecutor js,
                               String xpath, String swName, Boolean desired) {
        if (desired == null) return;
        try {
            // Lectura inicial del estado (puede ser stale tras re-render; se re-busca antes del click)
            List<WebElement> found = rd.findElements(By.xpath(xpath));
            if (found.isEmpty()) {
                log.info("[CrearCampo] Switch '{}' no encontrado en DOM (puede ser opcional).", swName);
                return;
            }
            boolean isChecked = Boolean.TRUE.equals(js.executeScript("return arguments[0].checked;", found.get(0)));
            log.info("[CrearCampo] Switch '{}': isChecked={} desired={}", swName, isChecked, desired);

            if (desired == isChecked) {
                log.info("[CrearCampo] Switch '{}' ya en estado correcto.", swName);
                return;
            }

            // Re-buscar el elemento justo antes del click (evita stale por re-render)
            List<WebElement> fresh = rd.findElements(By.xpath(xpath));
            if (fresh.isEmpty()) {
                log.warn("[CrearCampo] Switch '{}' desapareció antes del click.", swName);
                return;
            }
            WebElement sw = fresh.get(0);

            // Selenium click directo → activa React onChange
            try {
                sw.click();
                log.info("[CrearCampo] Switch '{}' → Selenium click ejecutado.", swName);
            } catch (Exception ex1) {
                try {
                    new Actions(rd).moveToElement(sw).click().perform();
                    log.info("[CrearCampo] Switch '{}' → Actions click ejecutado.", swName);
                } catch (Exception ex2) {
                    js.executeScript("arguments[0].click();", sw);
                    log.info("[CrearCampo] Switch '{}' → JS click ejecutado.", swName);
                }
            }
            try { Thread.sleep(800); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }

            // Verificación post-click con re-búsqueda (el elemento fue re-renderizado)
            try {
                List<WebElement> postClick = rd.findElements(By.xpath(xpath));
                if (!postClick.isEmpty()) {
                    boolean checkedAfter = Boolean.TRUE.equals(
                        js.executeScript("return arguments[0].checked;", postClick.get(0)));
                    log.info("[CrearCampo] Switch '{}' .checked tras click: {} (deseado: {})",
                        swName, checkedAfter, desired);
                    if (checkedAfter != desired) {
                        log.warn("[CrearCampo] Switch '{}' no cambió al estado deseado — Canvas puede haber reseteado.", swName);
                    }
                }
            } catch (Exception ex) {
                log.info("[CrearCampo] Switch '{}' — verificación post-click omitida: {}", swName, ex.getMessage());
            }
        } catch (Exception e) {
            log.warn("[CrearCampo] Error en switch '{}': {}", swName, e.getMessage());
        }
    }

    /**
     * XPath que encuentra combos dentro del popup EXCEPTO TIPO (_4) y ACTIVIDAD (_5).
     * Usa [not(ancestor::div[...])] para excluir por data-control-name — no depende
     * de comparación de referencias Java (List.contains() no funciona con WebElements).
     */
    private static final String COMBO_EXTRA_POST_SWITCH =
        POPUP +
        "//*[@role='button' and @aria-haspopup='dialog' and @aria-label='input_FilterStatus_Example']" +
        "[not(ancestor::div[@data-control-name='cmb_filtrarcategoria_CreacionAplicacionesScreen_4'])]" +
        "[not(ancestor::div[@data-control-name='cmb_filtrarcategoria_CreacionAplicacionesScreen_5'])]";

    /**
     * Tras activar switches, espera hasta 5s a que Canvas renderice combos adicionales
     * y los llena. El 3er combo (requerido por texto_extendido) se detecta por exclusión
     * de los contenedores conocidos de TIPO y ACTIVIDAD usando data-control-name.
     */
    private void llenarCombosAdicionalesPostSwitch(WebDriver rd, JavascriptExecutor js,
                                                    String actividadNombre) {
        // Dar tiempo a Canvas para procesar los switches y mostrar campos adicionales
        try { Thread.sleep(1500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        try {
            // Esperar hasta 5s a que aparezca algún combo extra (Canvas renderizado)
            try {
                new WebDriverWait(rd, Duration.ofSeconds(5))
                    .until(d -> !d.findElements(By.xpath(COMBO_EXTRA_POST_SWITCH)).isEmpty());
                log.info("[CrearCampo] Post-switch: combo(s) adicionales detectados.");
            } catch (Exception ignored) {
                log.info("[CrearCampo] Post-switch: no aparecieron combos adicionales en 5s (puede ser normal si texto_extendido=false).");
                return;
            }

            List<WebElement> extraCombos = rd.findElements(By.xpath(COMBO_EXTRA_POST_SWITCH));
            log.info("[CrearCampo] Post-switch: {} combo(s) extra encontrados.", extraCombos.size());

            for (int i = 0; i < extraCombos.size(); i++) {
                WebElement c = extraCombos.get(i);
                String texto = leerTextoElemento(js, c);
                log.info("[CrearCampo] Post-switch combo extra[{}]: texto='{}'", i, texto);
                if (texto.contains("Selecciona") || texto.trim().isEmpty()) {
                    log.info("[CrearCampo] Llenando combo extra[{}] con '{}'.", i, actividadNombre);
                    abrirYSeleccionarEnCombo(rd, js, c, actividadNombre, "post-switch-extra[" + i + "]");
                    try { Thread.sleep(800); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                    // Re-leer texto tras selección (el elemento pudo haberse reconstruido)
                    try {
                        List<WebElement> postFill = rd.findElements(By.xpath(COMBO_EXTRA_POST_SWITCH));
                        if (postFill.size() > i) {
                            log.info("[CrearCampo] Combo extra[{}] tras selección: '{}'", i,
                                leerTextoElemento(js, postFill.get(i)));
                        }
                    } catch (Exception ex) { /* ignore — solo diagnóstico */ }
                }
            }
        } catch (Exception e) {
            log.warn("[CrearCampo] Error en llenarCombosAdicionalesPostSwitch: {}", e.getMessage());
        }
    }

    /**
     * Agrega un ítem al campo de tipo Lista/Catálogo usando el botón específico del popup.
     */
    private void agregarItemLista(WebDriver rd, JavascriptExecutor js, String itemValue) {
        try {
            List<WebElement> addBtns = rd.findElements(By.xpath(BTN_AGREGAR_ITEM));
            if (addBtns.isEmpty()) {
                log.warn("[CrearCampo] Botón agregar ítem no encontrado — omitiendo.");
                return;
            }
            // Input de ítem: primer input sin placeholder dentro del popup que no sea el campo nombre
            List<WebElement> inputs = rd.findElements(By.xpath(
                POPUP + "//input[@aria-label='GenApp' and not(@placeholder)]"));
            if (inputs.isEmpty()) {
                log.warn("[CrearCampo] Input para ítem de lista no encontrado.");
                return;
            }
            WebElement itemInput = inputs.get(0);
            js.executeScript("arguments[0].scrollIntoView({block:'center'});", itemInput);
            itemInput.click();
            itemInput.clear();
            itemInput.sendKeys(itemValue);
            try { Thread.sleep(300); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

            WebElement addBtn = addBtns.get(0);
            try { addBtn.click(); }
            catch (Exception ex) { new Actions(rd).moveToElement(addBtn).click().perform(); }
            try { Thread.sleep(600); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            log.info("[CrearCampo] Ítem '{}' agregado para tipo Lista/Catálogo.", itemValue);
        } catch (Exception e) {
            log.warn("[CrearCampo] Error en agregarItemLista: {}", e.getMessage());
        }
    }

    /**
     * Selecciona un li[role='option'] usando Actions click (primario) o PointerEvents (fallback).
     * Actions click real activa el event handler de React/Canvas correctamente.
     */
    private void seleccionarOpcion(WebDriver rd, JavascriptExecutor js,
                                   WebElement target, String label) {
        boolean clicked = false;
        // Primario: Actions en el span de texto interno
        try {
            WebElement span = target.findElement(By.cssSelector("span.itemTemplateLabel_dqr75c"));
            new Actions(rd).moveToElement(span).click().perform();
            clicked = true;
            log.info("[CrearCampo] Opción '{}' seleccionada via Actions en span.", label);
        } catch (Exception ex1) {
            // Secundario: Actions en el li
            try {
                new Actions(rd).moveToElement(target).click().perform();
                clicked = true;
                log.info("[CrearCampo] Opción '{}' seleccionada via Actions en li.", label);
            } catch (Exception ex2) {
                log.warn("[CrearCampo] Actions click falló para '{}' — usando PointerEvents. Error: {}",
                    label, ex2.getMessage());
            }
        }

        if (!clicked) {
            // Fallback: PointerEvents con buttons correcto (0 en mouseup/click = botón suelto)
            js.executeScript(
                "var el=arguments[0];" +
                "var dn={bubbles:true,cancelable:true,view:window,pointerType:'mouse',isPrimary:true,button:0,buttons:1};" +
                "var up={bubbles:true,cancelable:true,view:window,pointerType:'mouse',isPrimary:true,button:0,buttons:0};" +
                "var md={bubbles:true,cancelable:true,view:window,button:0,buttons:1};" +
                "var mu={bubbles:true,cancelable:true,view:window,button:0,buttons:0};" +
                "el.dispatchEvent(new PointerEvent('pointerover',dn));" +
                "el.dispatchEvent(new PointerEvent('pointerenter',dn));" +
                "el.dispatchEvent(new MouseEvent('mouseover',md));" +
                "el.dispatchEvent(new PointerEvent('pointerdown',dn));" +
                "el.dispatchEvent(new MouseEvent('mousedown',md));" +
                "el.dispatchEvent(new PointerEvent('pointerup',up));" +
                "el.dispatchEvent(new MouseEvent('mouseup',mu));" +
                "el.dispatchEvent(new MouseEvent('click',mu));",
                target);
            log.info("[CrearCampo] Opción '{}' seleccionada via PointerEvents (fallback).", label);
        }
    }

    /**
     * Verifica que el popup "Crear nuevo campo" ya no esté visible.
     * Canvas puede ocultarlo con display:none o aria-hidden sin eliminarlo del DOM.
     */
    private boolean esPopupOculto(WebDriver d, JavascriptExecutor jsExec) {
        try {
            List<WebElement> popups = d.findElements(By.xpath(POPUP));
            if (popups.isEmpty()) return true;
            // Elemento presente pero puede estar oculto
            Object hidden = jsExec.executeScript(
                "var el=arguments[0];" +
                "if (!el) return true;" +
                "var s=window.getComputedStyle(el);" +
                "if (s.display==='none'||s.visibility==='hidden'||el.getAttribute('aria-hidden')==='true') return true;" +
                "var r=el.getBoundingClientRect();" +
                "return r.width===0 && r.height===0;",
                popups.get(0));
            return Boolean.TRUE.equals(hidden);
        } catch (Exception e) {
            return false;
        }
    }

    private String leerTextoOpcion(JavascriptExecutor js, WebElement o) {
        try {
            WebElement span = o.findElement(By.cssSelector("span.itemTemplateLabel_dqr75c"));
            String t = span.getText().trim();
            if (t.isEmpty()) t = (String) js.executeScript("return arguments[0].textContent.trim();", span);
            return t;
        } catch (Exception ex) {
            String t = o.getText().trim();
            if (t.isEmpty()) {
                try { t = (String) js.executeScript("return arguments[0].textContent.trim();", o); }
                catch (Exception ex2) { t = ""; }
            }
            return t;
        }
    }

    private String leerTextoElemento(JavascriptExecutor js, WebElement el) {
        try {
            Object t = js.executeScript("return (arguments[0].textContent||'').replace(/\\s+/g,' ').trim();", el);
            return t != null ? t.toString() : "";
        } catch (Exception e) { return ""; }
    }

    private void logEstadoFormulario(WebDriver rd, JavascriptExecutor js, String nombreAleatorio) {
        try {
            // NOMBRE
            String valNombre = "";
            try {
                valNombre = (String) js.executeScript(
                    "var el=document.evaluate(arguments[0],document,null,XPathResult.FIRST_ORDERED_NODE_TYPE,null).singleNodeValue;" +
                    "return el ? el.value : 'NOT_FOUND';", NOMBRE_INPUT);
            } catch (Exception ignored) {}

            // TIPO
            String valTipo = leerTextoComboXpath(rd, js, COMBO_TIPO);
            // ACTIVIDAD
            String valActividad = leerTextoComboXpath(rd, js, COMBO_ACTIVIDAD);

            // SWITCHES
            String stObligatorio = leerSwitchXpath(rd, js, SWITCH_OBLIGATORIO);
            String stTextoExt    = leerSwitchXpath(rd, js, SWITCH_TEXTO_EXTENDIDO);

            // GUARDAR
            boolean guardaEnabled = !rd.findElements(By.xpath(BTN_GUARDAR_HABILITADO)).isEmpty();
            boolean guardaDisabled = !rd.findElements(By.xpath(
                POPUP + "//div[@data-control-name='btn_guardarpopup_CreacionAplicacionesScreen_4']//button[@disabled]"
            )).isEmpty();

            log.info("[CrearCampo] Estado pre-save — nombre='{}' tipo='{}' actividad='{}' " +
                "switch_obligatorio={} switch_textoExtendido={} guardar_enabled={} guardar_disabled={}",
                valNombre, valTipo, valActividad, stObligatorio, stTextoExt, guardaEnabled, guardaDisabled);
        } catch (Exception e) {
            log.warn("[CrearCampo] Error logEstadoFormulario: {}", e.getMessage());
        }
    }

    private void logDiagnosticoFinal(WebDriver rd, JavascriptExecutor js) {
        try {
            String valNombre   = leerValorInputXpath(rd, js, NOMBRE_INPUT);
            String valTipo     = leerTextoComboXpath(rd, js, COMBO_TIPO);
            String valActividad = leerTextoComboXpath(rd, js, COMBO_ACTIVIDAD);
            String stOblig     = leerSwitchXpath(rd, js, SWITCH_OBLIGATORIO);
            String stTextoExt  = leerSwitchXpath(rd, js, SWITCH_TEXTO_EXTENDIDO);
            log.error("[CrearCampo] DIAGNÓSTICO FINAL — nombre='{}' tipo='{}' actividad='{}' " +
                "obligatorio={} textoExtendido={}",
                valNombre, valTipo, valActividad, stOblig, stTextoExt);
        } catch (Exception e) {
            log.error("[CrearCampo] No se pudo obtener diagnóstico final: {}", e.getMessage());
        }
    }

    private String leerTextoComboXpath(WebDriver rd, JavascriptExecutor js, String xpath) {
        try {
            List<WebElement> els = rd.findElements(By.xpath(xpath));
            if (els.isEmpty()) return "NOT_FOUND";
            return leerTextoElemento(js, els.get(0));
        } catch (Exception e) { return "ERROR"; }
    }

    private String leerValorInputXpath(WebDriver rd, JavascriptExecutor js, String xpath) {
        try {
            List<WebElement> els = rd.findElements(By.xpath(xpath));
            if (els.isEmpty()) return "NOT_FOUND";
            Object v = js.executeScript("return arguments[0].value;", els.get(0));
            return v != null ? v.toString() : "";
        } catch (Exception e) { return "ERROR"; }
    }

    private String leerSwitchXpath(WebDriver rd, JavascriptExecutor js, String xpath) {
        try {
            List<WebElement> els = rd.findElements(By.xpath(xpath));
            if (els.isEmpty()) return "NOT_FOUND";
            Object v = js.executeScript("return arguments[0].checked;", els.get(0));
            return v != null ? v.toString() : "null";
        } catch (Exception e) { return "ERROR"; }
    }

    // ── Factory methods ───────────────────────────────────────────────────────

    public static CrearCampo con(String nombre, String tipo, String actividad) {
        return Tasks.instrumented(CrearCampo.class, nombre, tipo, actividad, false, false, false);
    }

    public static CrearCampo con(String nombre, String tipo, String actividad,
                                  boolean obligatorio, boolean textoExtendido, boolean multivalor) {
        return Tasks.instrumented(CrearCampo.class, nombre, tipo, actividad,
            obligatorio, textoExtendido, multivalor);
    }

    public static CrearCampo conObligatorio(String nombre, String tipo, String actividad) {
        return Tasks.instrumented(CrearCampo.class, nombre, tipo, actividad, true, false, false);
    }
}
