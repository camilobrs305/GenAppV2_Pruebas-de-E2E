package co.com.bancolombia.certificacion.genapp.tasks;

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
import java.util.HashMap;
import java.util.Map;

public class AccederAlModulo implements Task {

    private static final Logger log = LoggerFactory.getLogger(AccederAlModulo.class);
    private static final String IFRAME_NAME = "fullscreen-app-host";

    /**
     * URLs directas de cada módulo — evita la navegación por el portal
     * y el click en "Navegar" que es frágil en Power Apps Canvas.
     * Usar la URL base sin parámetros de sesión (sourcetime, psid, ts).
     */
    private static final Map<String, String> DIRECT_URLS = new HashMap<>();
    static {
        // Las URLs directas de módulo requieren re-autenticación Microsoft (Conditional Access Bancolombia
        // bloquea el agente CI Linux). Se usa accederViaPortal para todos los módulos.
        // Dejar este mapa vacío obliga a usar la ruta portal en todos los casos.
    }

    private final String nombreModulo;

    public AccederAlModulo(String nombreModulo) {
        this.nombreModulo = nombreModulo;
    }

    @Override
    @Step("{0} accede al módulo '#nombreModulo'")
    public <T extends Actor> void performAs(T actor) {
        log.info("[AccederAlModulo] Accediendo al módulo: {}", nombreModulo);

        WebDriver driver = BrowseTheWeb.as(actor).getDriver();

        // ── 1. Unwrap Serenity facade ────────────────────────────────────────
        WebDriver raw = driver;
        try {
            if (driver instanceof net.thucydides.core.webdriver.WebDriverFacade) {
                raw = ((net.thucydides.core.webdriver.WebDriverFacade) driver).getProxiedDriver();
                log.info("[AccederAlModulo] Usando driver desenvuelto: {}", raw.getClass().getSimpleName());
            }
        } catch (Exception e) {
            log.warn("[AccederAlModulo] No se pudo desenvuelver facade: {}", e.getMessage());
        }
        final WebDriver d = raw;

        String directUrl = DIRECT_URLS.get(nombreModulo);

        if (directUrl != null) {
            // ── RUTA DIRECTA: navegar a la URL del módulo sin pasar por el portal ──
            accederDirecto(d, driver, directUrl);
        } else {
            // ── RUTA PORTAL: entrar al portal y hacer click en Navegar ───────────
            accederViaPortal(d, driver);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Ruta directa
    // ─────────────────────────────────────────────────────────────────────────

    private void accederDirecto(WebDriver d, WebDriver facade, String url) {
        log.info("[AccederAlModulo] Navegando directamente a URL del módulo.");

        // Desde defaultContent navegar a la URL directa
        d.switchTo().defaultContent();
        d.navigate().to(url);

        // Esperar readyState antes de inspeccionar URL
        try {
            new WebDriverWait(d, Duration.ofSeconds(30))
                .until(dr -> "complete".equals(((JavascriptExecutor) dr).executeScript("return document.readyState")));
        } catch (Exception e) {
            log.warn("[AccederAlModulo] readyState no completó en 30s tras navegar al módulo.");
        }

        String currentUrl = d.getCurrentUrl();
        log.info("[AccederAlModulo] URL tras navegar al módulo: {}", currentUrl);

        // Manejar MCAS si volvió a interceptar la navegación al módulo
        if (currentUrl.contains("certificate-checker") || currentUrl.contains("mcas-proxyweb")) {
            log.warn("[AccederAlModulo] MCAS detectado en módulo. Buscando enlace de continuación.");
            try {
                var links = d.findElements(By.xpath(
                    "//a[contains(@href,'powerapps.com') or contains(text(),'Continuar')" +
                    " or contains(text(),'Continue') or contains(text(),'Proceed')]"));
                if (links.isEmpty()) {
                    links = d.findElements(By.cssSelector("a.redirect-link, a[class*='redirect'], main a"));
                }
                if (!links.isEmpty()) {
                    log.info("[AccederAlModulo] Clic MCAS módulo: {}", links.get(0).getText());
                    links.get(0).click();
                    new WebDriverWait(d, Duration.ofSeconds(30))
                        .until(dr -> !dr.getCurrentUrl().contains("certificate-checker"));
                    currentUrl = d.getCurrentUrl();
                    log.info("[AccederAlModulo] URL post-MCAS módulo: {}", currentUrl);
                } else {
                    log.error("[AccederAlModulo] No se encontró enlace de continuación MCAS en módulo.");
                }
            } catch (Exception e) {
                log.warn("[AccederAlModulo] Error manejando MCAS en módulo: {}", e.getMessage());
                currentUrl = d.getCurrentUrl();
            }
        }

        // Manejar login Microsoft si la app del módulo requiere autenticación propia
        if (currentUrl.contains("login.microsoftonline.com") || currentUrl.contains("login.microsoft.com")) {
            log.info("[AccederAlModulo] Login Microsoft detectado en módulo. Autenticando.");
            manejarLoginMicrosoft(d);
            currentUrl = d.getCurrentUrl();
            log.info("[AccederAlModulo] URL post-login módulo: {}", currentUrl);
        }

        // ── 2. Esperar iframe ────────────────────────────────────────────────
        enterIframe(d, 180);

        // ── 3. Diálogo de permisos ───────────────────────────────────────────
        handlePermissionsDialog(d);

        // ── 4. Esperar que cargue SeleccionFlujoScreen ───────────────────────
        waitForModuleScreen(d);

        // ── 5. Sincronizar facade ────────────────────────────────────────────
        syncFacade(facade);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Ruta portal
    // ─────────────────────────────────────────────────────────────────────────

    private void accederViaPortal(WebDriver d, WebDriver facade) {
        // ── 2. Entrar al iframe ──────────────────────────────────────────────
        d.switchTo().defaultContent();
        String urlAntes = "?";
        try { urlAntes = d.getCurrentUrl(); } catch (Exception ignored) {}
        log.info("[AccederAlModulo] accederViaPortal — URL antes de entrar iframe: {}", urlAntes);
        enterIframe(d, 120);

        // ── 3. Diálogo de permisos ───────────────────────────────────────────
        handlePermissionsDialog(d);

        // ── 3b. Si Power Apps muestra "Sign in" dentro del iframe, autenticar ─
        // MSAL abre un POPUP de login; hay que cambiarse a él, autenticar y esperar
        // que se cierre para que el portal cargue autenticado.
        manejarSignInEnIframe(d);

        // ── 4. Esperar tiles del portal ──────────────────────────────────────
        // El portal Power Apps puede tardar 2-3 minutos en carga fría.
        boolean portalVisible = false;
        try {
            new WebDriverWait(d, Duration.ofSeconds(180))
                .until(dr -> {
                    try {
                        Long n = (Long) ((JavascriptExecutor) dr).executeScript(
                            "return document.querySelectorAll('[aria-label=\"btn_NavCopy\"]').length");
                        if (n != null && n >= 1) return true;
                        // También aceptar si ya hay un botón "Navegar" por texto
                        String txt = (String) ((JavascriptExecutor) dr).executeScript(
                            "var btns=document.querySelectorAll('button');" +
                            "for(var i=0;i<btns.length;i++){" +
                            "  if((btns[i].textContent||'').replace(/\\s+/g,' ').trim()==='Navegar') return 'found';" +
                            "}" +
                            "return null;");
                        return "found".equals(txt);
                    } catch (Exception ex) { return false; }
                });
            portalVisible = true;
            log.info("[AccederAlModulo] Tiles del portal detectados.");
        } catch (Exception e) {
            // Log diagnóstico: primeros 500 chars del innerText del iframe
            try {
                String innerText = (String) ((JavascriptExecutor) d).executeScript(
                    "return (document.body.innerText||'').substring(0,500)");
                log.warn("[AccederAlModulo] btn_NavCopy no detectado en 180s. innerText[0..500]: {}", innerText);
            } catch (Exception ex2) {
                log.warn("[AccederAlModulo] btn_NavCopy no detectado en 180s. No se pudo leer innerText.");
            }
        }

        // ── 5. Click Navegar con PointerEvents (Power Apps Canvas usa pointerdown/pointerup) ──
        // Selenium element.click() solo genera MouseEvent — Power Apps lo ignora.
        // Se disparan PointerEvent(pointerdown) + PointerEvent(pointerup) + MouseEvent(click).
        boolean clickOk = false;
        long deadline = System.currentTimeMillis() + 45_000;
        while (System.currentTimeMillis() < deadline && !clickOk) {
            try {
                WebElement btnNavegar = encontrarBotonNavegar(d, nombreModulo);
                if (btnNavegar != null) {
                    dispararClicPowerApps((JavascriptExecutor) d, btnNavegar);
                    log.info("[AccederAlModulo] Clic PointerEvent en 'Navegar' para '{}'.", nombreModulo);
                    clickOk = true;
                } else {
                    try { Thread.sleep(500); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                }
            } catch (Exception e) {
                try { Thread.sleep(500); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            }
        }

        if (!clickOk) {
            // Diagnóstico: volcar innerText del iframe y lista de btn_NavCopy
            try {
                String innerText = (String) ((JavascriptExecutor) d).executeScript(
                    "return (document.body && document.body.innerText || '').substring(0,1500)");
                log.error("[AccederAlModulo] No se encontró 'Navegar' para '{}'. innerText[1500]: {}", nombreModulo, innerText);
                // También listar aria-labels de todos los btn_NavCopy encontrados
                String navLabels = (String) ((JavascriptExecutor) d).executeScript(
                    "var els=document.querySelectorAll('[aria-label]');" +
                    "var out=[];" +
                    "for(var i=0;i<Math.min(els.length,50);i++){" +
                    "  var l=els[i].getAttribute('aria-label')||'';" +
                    "  if(l) out.push(l);" +
                    "}" +
                    "return out.join('|')");
                log.error("[AccederAlModulo] aria-labels en DOM: {}", navLabels);
            } catch (Exception ignored) {}
            throw new IllegalStateException("No se encontró el botón Navegar para módulo: " + nombreModulo);
        }

        // ── 6. Localizar la pestaña donde cargó el módulo ───────────────────
        // Canvas Launch() puede abrir nueva pestaña o navegar en la misma pestaña.
        // Estrategia: durante 30s, buscar nueva pestaña O url cambiada en la actual.
        String originalHandle  = d.getWindowHandle();
        String originalUrl     = d.getCurrentUrl();
        // Capturar todos los handles existentes ANTES del clic (incluye DevTools, etc.)
        java.util.Set<String> handlesAntesDelClic = new java.util.HashSet<>(d.getWindowHandles());
        String moduloHandle    = null;

        long waitDeadline = System.currentTimeMillis() + 30_000;
        while (System.currentTimeMillis() < waitDeadline) {
            try {
                // ¿Nueva pestaña que no existía antes y no es DevTools?
                for (String h : d.getWindowHandles()) {
                    if (!handlesAntesDelClic.contains(h)) {
                        // Cambiar temporalmente para leer su URL
                        d.switchTo().window(h);
                        String tabUrl = d.getCurrentUrl();
                        d.switchTo().window(originalHandle);
                        if (tabUrl != null && !tabUrl.startsWith("devtools://") && !tabUrl.startsWith("chrome://")) {
                            moduloHandle = h;
                            break;
                        }
                        // Si es devtools u otra pestaña del sistema, ignorarla
                        log.debug("[AccederAlModulo] Pestaña ignorada (sistema): {}", tabUrl);
                    }
                }
                if (moduloHandle != null) break;

                // ¿Navegó la misma pestaña?
                String curUrl = d.getCurrentUrl();
                if (!curUrl.equals(originalUrl)) {
                    log.info("[AccederAlModulo] Misma pestaña navegó de '{}' a '{}'.", originalUrl, curUrl);
                    break;
                }

                Thread.sleep(500);
            } catch (Exception ex) {
                try { Thread.sleep(500); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            }
        }

        if (moduloHandle != null) {
            d.switchTo().window(moduloHandle);
            log.info("[AccederAlModulo] Cambiado a nueva pestaña del módulo '{}'.", nombreModulo);
            // Esperar a que la nueva pestaña deje de estar en blank/about:blank
            new WebDriverWait(d, Duration.ofSeconds(30))
                .until(dr -> {
                    String u = dr.getCurrentUrl();
                    return u != null && !u.equals("about:blank") && !u.isEmpty();
                });
            String newTabUrl = d.getCurrentUrl();
            log.info("[AccederAlModulo] URL nueva pestaña: {}", newTabUrl);
            // Manejar MCAS en la nueva pestaña si aplica
            if (newTabUrl.contains("certificate-checker") || newTabUrl.contains("mcas-proxyweb")) {
                log.warn("[AccederAlModulo] MCAS detectado en nueva pestaña. Buscando enlace de continuación.");
                try {
                    new WebDriverWait(d, Duration.ofSeconds(15))
                        .until(dr -> !dr.findElements(By.xpath(
                            "//a[contains(@href,'powerapps.com') or contains(text(),'Continuar') or contains(text(),'Continue')]")).isEmpty());
                    d.findElements(By.xpath(
                        "//a[contains(@href,'powerapps.com') or contains(text(),'Continuar') or contains(text(),'Continue')]"))
                        .get(0).click();
                    new WebDriverWait(d, Duration.ofSeconds(30))
                        .until(dr -> !dr.getCurrentUrl().contains("certificate-checker"));
                    log.info("[AccederAlModulo] Post-MCAS nueva pestaña: {}", d.getCurrentUrl());
                } catch (Exception e) {
                    log.warn("[AccederAlModulo] No se pudo resolver MCAS en nueva pestaña: {}", e.getMessage());
                }
            }
            // Volver a defaultContent antes de buscar el iframe
            d.switchTo().defaultContent();
        } else {
            // Misma pestaña — asegurarse de estar en defaultContent
            d.switchTo().defaultContent();
            log.info("[AccederAlModulo] Módulo '{}' cargó en la misma pestaña.", nombreModulo);
        }

        // ── 7. Entrar al iframe del módulo ───────────────────────────────────
        enterIframe(d);

        // ── 7b. Manejar diálogo de permisos del módulo destino ───────────────
        handlePermissionsDialog(d);

        // ── 8. Esperar módulo ────────────────────────────────────────────────
        waitForModuleScreen(d);

        // ── 9. Sincronizar facade ────────────────────────────────────────────
        if (moduloHandle != null) {
            facade.switchTo().window(moduloHandle);
        }
        syncFacade(facade);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Utilidades comunes
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Dentro del iframe del portal, Power Apps MSAL puede mostrar "Sign in" antes de cargar
     * los tiles. Si se detecta ese botón, se hace clic — MSAL puede usar redirect (en el iframe)
     * o popup (nueva ventana). En ambos casos se maneja el login de Microsoft y se vuelve al iframe.
     */
    private void manejarSignInEnIframe(WebDriver d) {
        try {
            // Verificar si hay botón/link de Sign in dentro del iframe (máx 5s)
            boolean signInVisible = false;
            try {
                new WebDriverWait(d, Duration.ofSeconds(5))
                    .until(dr -> !dr.findElements(By.xpath(
                        "//*[normalize-space(text())='Sign in' or normalize-space(.)='Sign in']")).isEmpty());
                signInVisible = true;
            } catch (Exception ignored) {}

            if (!signInVisible) {
                log.debug("[AccederAlModulo] Sin pantalla 'Sign in' en iframe del portal.");
                return;
            }

            log.info("[AccederAlModulo] Pantalla 'Sign in' detectada en portal. Iniciando autenticación.");
            String mainHandle = d.getWindowHandle();
            java.util.Set<String> handlesBefore = new java.util.HashSet<>(d.getWindowHandles());

            // Clic en "Sign in"
            WebElement signInEl = d.findElement(By.xpath(
                "//*[normalize-space(text())='Sign in' or normalize-space(.)='Sign in']"));
            try { signInEl.click(); } catch (Exception ex) {
                ((JavascriptExecutor) d).executeScript("arguments[0].click();", signInEl);
            }
            log.info("[AccederAlModulo] Clic en 'Sign in' del portal.");

            // Esperar hasta 10s para ver si abre un popup
            String popupHandle = null;
            long popupDeadline = System.currentTimeMillis() + 10_000;
            while (System.currentTimeMillis() < popupDeadline) {
                for (String h : d.getWindowHandles()) {
                    if (!handlesBefore.contains(h)) { popupHandle = h; break; }
                }
                if (popupHandle != null) break;
                try { Thread.sleep(500); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            }

            if (popupHandle != null) {
                // POPUP: cambiar a él, hacer login, esperar que se cierre
                log.info("[AccederAlModulo] Popup de login detectado.");
                d.switchTo().window(popupHandle);
                manejarLoginMicrosoft(d);
                // Esperar que el popup se cierre (máx 90s)
                final String ph = popupHandle;
                try {
                    new WebDriverWait(d, Duration.ofSeconds(90))
                        .until(dr -> !dr.getWindowHandles().contains(ph));
                    log.info("[AccederAlModulo] Popup cerrado. Volviendo a ventana principal.");
                } catch (Exception ex) {
                    log.warn("[AccederAlModulo] Popup no se cerró en 90s, cerrando manualmente.");
                    try { d.close(); } catch (Exception ignored2) {}
                }
                d.switchTo().window(mainHandle);
                d.switchTo().defaultContent();
                // Re-entrar al iframe (portal debería estar autenticado ahora)
                enterIframe(d, 60);
            } else {
                // REDIRECT: el iframe (o la página) fue redirigida a Microsoft login
                // Salir del iframe para ver qué página tiene Chrome
                d.switchTo().defaultContent();
                String currentUrl = d.getCurrentUrl();
                log.info("[AccederAlModulo] Sin popup. URL tras clic Sign in: {}", currentUrl);
                if (currentUrl.contains("login.microsoftonline.com") || currentUrl.contains("login.microsoft.com")) {
                    manejarLoginMicrosoft(d);
                    // Re-entrar al iframe
                    enterIframe(d, 60);
                }
            }
            log.info("[AccederAlModulo] Autenticación en portal completada.");
        } catch (Exception e) {
            log.warn("[AccederAlModulo] Error en manejarSignInEnIframe: {}", e.getMessage());
        }
    }

    /**
     * Power Apps puede superponer un iframe de consentimiento de conector
     * (name^='consentService-iFrame', src en /consent/e/...) directamente sobre
     * fullscreen-app-host, a nivel de documento principal. Bloquea cualquier clic
     * por coordenadas (ElementClickInterceptedException) hasta que se descarte.
     * Se revisa en defaultContent, ANTES de entrar a fullscreen-app-host.
     */
    private void dismissConsentOverlay(WebDriver d) {
        try {
            d.switchTo().defaultContent();
            var overlays = d.findElements(By.cssSelector("iframe[name^='consentService-iFrame']"));
            if (overlays.isEmpty()) return;

            log.warn("[AccederAlModulo] iframe de consentimiento detectado — intentando descartar.");
            d.switchTo().frame(overlays.get(0));
            try {
                new WebDriverWait(d, Duration.ofSeconds(10))
                    .until(dr -> !dr.findElements(By.xpath(
                        "//button[normalize-space(.)='Permitir' or normalize-space(.)='Allow' " +
                        "or normalize-space(.)='Aceptar' or normalize-space(.)='Accept']")).isEmpty());
                var btn = d.findElements(By.xpath(
                    "//button[normalize-space(.)='Permitir' or normalize-space(.)='Allow' " +
                    "or normalize-space(.)='Aceptar' or normalize-space(.)='Accept']"));
                if (!btn.isEmpty()) {
                    btn.get(0).click();
                    log.info("[AccederAlModulo] Clic en botón de consentimiento '{}'.", btn.get(0).getText());
                }
            } catch (Exception e) {
                log.warn("[AccederAlModulo] Sin botón de consentimiento reconocible: {}", e.getMessage());
            }
            d.switchTo().defaultContent();

            new WebDriverWait(d, Duration.ofSeconds(15))
                .until(dr -> dr.findElements(By.cssSelector("iframe[name^='consentService-iFrame']")).isEmpty());
            log.info("[AccederAlModulo] iframe de consentimiento descartado.");
        } catch (Exception e) {
            log.warn("[AccederAlModulo] Error descartando iframe de consentimiento: {}", e.getMessage());
            try { d.switchTo().defaultContent(); } catch (Exception ignored) {}
        }
    }

    private void enterIframe(WebDriver d) {
        enterIframe(d, 120);
    }

    private void enterIframe(WebDriver d, int timeoutSeconds) {
        dismissConsentOverlay(d);
        try {
            new WebDriverWait(d, Duration.ofSeconds(timeoutSeconds))
                .until(dr -> !dr.findElements(By.cssSelector("iframe[name='" + IFRAME_NAME + "']")).isEmpty());
            d.switchTo().frame(d.findElement(By.cssSelector("iframe[name='" + IFRAME_NAME + "']")));
            log.info("[AccederAlModulo] Dentro del iframe '{}'.", IFRAME_NAME);
        } catch (Exception e) {
            String diagUrl = "?";
            String diagTitle = "?";
            String diagBody = "?";
            try { diagUrl   = d.getCurrentUrl(); } catch (Exception ignored) {}
            try { diagTitle = d.getTitle(); } catch (Exception ignored) {}
            try {
                diagBody = (String) ((JavascriptExecutor) d)
                    .executeScript("return (document.body && document.body.innerText || '').trim().substring(0,400)");
            } catch (Exception ignored) {}
            log.error("[AccederAlModulo] iframe no encontrado en {}s. URL={} | title='{}' | body[400]='{}'",
                timeoutSeconds, diagUrl, diagTitle, diagBody);
            throw new IllegalStateException(
                "No se encontró el iframe '" + IFRAME_NAME + "' en " + timeoutSeconds +
                "s. URL=" + diagUrl + " | title=" + diagTitle, e);
        }
    }

    private void manejarLoginMicrosoft(WebDriver d) {
        String username = EnvironmentReader.getAutomationUsername();
        String password = EnvironmentReader.getAutomationPassword();

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            log.error("[AccederAlModulo] AUTOMATION_USERNAME/PASSWORD no configurados. Login omitido.");
            return;
        }
        try {
            new WebDriverWait(d, Duration.ofSeconds(30))
                .until(dr -> !dr.findElements(By.cssSelector("input[type='email'], #i0116")).isEmpty());
            WebElement emailInput = d.findElement(By.cssSelector("input[type='email'], #i0116"));
            emailInput.clear();
            emailInput.sendKeys(username);
            d.findElement(By.cssSelector("#idSIButton9, input[type='submit']")).click();
            log.info("[AccederAlModulo] Email ingresado en login módulo.");

            new WebDriverWait(d, Duration.ofSeconds(30))
                .until(dr -> !dr.findElements(By.cssSelector("input[type='password'], #i0118")).isEmpty());
            WebElement passwordInput = d.findElement(By.cssSelector("input[type='password'], #i0118"));
            passwordInput.clear();
            passwordInput.sendKeys(password);
            d.findElement(By.cssSelector("#idSIButton9, input[type='submit']")).click();
            log.info("[AccederAlModulo] Password ingresado en login módulo.");

            try {
                new WebDriverWait(d, Duration.ofSeconds(15))
                    .until(dr -> !dr.findElements(By.cssSelector("#idBtn_Back, #declineButton")).isEmpty());
                d.findElement(By.cssSelector("#idBtn_Back, #declineButton")).click();
            } catch (Exception e) {
                log.debug("[AccederAlModulo] Pantalla 'mantener sesión' no apareció en módulo.");
            }

            new WebDriverWait(d, Duration.ofSeconds(60))
                .until(dr -> !dr.getCurrentUrl().contains("login.microsoftonline.com")
                          && !dr.getCurrentUrl().contains("login.microsoft.com"));
            log.info("[AccederAlModulo] Login Microsoft módulo completado. URL: {}", d.getCurrentUrl());
        } catch (Exception e) {
            log.error("[AccederAlModulo] Error durante login Microsoft en módulo: {}", e.getMessage());
        }
    }

    private void handlePermissionsDialog(WebDriver d) {
        try {
            new WebDriverWait(d, Duration.ofSeconds(10))
                .until(dr -> !dr.findElements(
                    By.xpath("//*[normalize-space(.)='Permitir' and (@role='button' or self::button)]")).isEmpty());
            var permitir = d.findElements(
                By.xpath("//*[normalize-space(.)='Permitir' and (@role='button' or self::button)]"));
            if (!permitir.isEmpty()) {
                log.info("[AccederAlModulo] Diálogo de permisos detectado. Clic en 'Permitir'.");
                permitir.get(0).click();
            }
        } catch (Exception e) {
            log.debug("[AccederAlModulo] Sin diálogo de permisos.");
        }
    }

    private void waitForModuleScreen(WebDriver d) {
        // Detecta pantallas de cualquier módulo GenApp:
        //   - SeleccionFlujoScreen / input_FilterStatus_Example  → Administrar Flujo / Radicar selección
        //   - CreacionActividadesScreen                          → Administrar Flujo (Actividades)
        //   - textarea[aria-label="GenApp"]                      → Formulario Radicar ya cargado (sesión cacheada)
        //   - botones específicos por módulo (incluye Informes)
        try {
            new WebDriverWait(d, Duration.ofSeconds(120))
                .until(dr -> {
                    try {
                        Long n = (Long) ((JavascriptExecutor) dr).executeScript(
                            "var c=0;" +
                            "c+=document.querySelectorAll('[aria-label=\"input_FilterStatus_Example\"]').length;" +
                            "c+=document.querySelectorAll('[aria-label=\"CreacionActividadesScreen\"]').length;" +
                            "c+=document.querySelectorAll('[aria-label=\"SeleccionFlujoScreen\"]').length;" +
                            "c+=document.querySelectorAll('[aria-label=\"RadicarSolicitudesScreen\"]').length;" +
                            "c+=document.querySelectorAll('textarea[aria-label=\"GenApp\"]').length;" +
                            "c+=document.querySelectorAll('[data-control-name=\"cnt_SplitContent_Template\"]').length;" +
                            "var btns=document.querySelectorAll('button');" +
                            "for(var i=0;i<btns.length;i++){" +
                            "  var t=(btns[i].textContent||'').replace(/\\s+/g,' ').trim();" +
                            "  if(t==='Crear parámetros'||t==='Crear actividad'||t==='Ir a Radicar'" +
                            "     ||t==='Enviar solicitud'||t==='Importar'){c++;break;}" +
                            "}" +
                            "return c;");
                        return n != null && n > 0;
                    } catch (Exception e) { return false; }
                });
            log.info("[AccederAlModulo] Módulo '{}' cargado.", nombreModulo);
        } catch (Exception e) {
            try {
                String txt = (String) ((JavascriptExecutor) d).executeScript(
                    "return (document.body && document.body.innerText || '').replace(/\\s+/g,' ').trim().substring(0,600)");
                log.warn("[AccederAlModulo] Módulo no cargó en 120s. innerText[0..600]: {}", txt);
            } catch (Exception ex2) {
                log.warn("[AccederAlModulo] Módulo no cargó en 120s. No se pudo leer innerText.");
            }
        }
    }

    private void syncFacade(WebDriver facade) {
        try {
            facade.switchTo().defaultContent();
            new WebDriverWait(facade, Duration.ofSeconds(15))
                .until(dd -> !dd.findElements(By.cssSelector("iframe[name='" + IFRAME_NAME + "']")).isEmpty());
            facade.switchTo().frame(facade.findElement(By.cssSelector("iframe[name='" + IFRAME_NAME + "']")));
            log.info("[AccederAlModulo] Facade sincronizado al iframe '{}'.", IFRAME_NAME);
        } catch (Exception e) {
            log.warn("[AccederAlModulo] Error sincronizando facade: {}", e.getMessage());
        }
    }

    /**
     * Localiza el botón "Navegar" del tile que contiene el nombre del módulo.
     */
    private WebElement encontrarBotonNavegar(WebDriver d, String modulo) {
        // Estrategia 1: selector preciso basado en el DOM real de Power Apps Canvas.
        // Sube al grupo vertical del tile por título y baja al control btn_Navegador.
        String xpathPreciso = "(//*[@title='" + modulo + "']" +
            "/ancestor::div[contains(@class,'appmagic-group') and contains(@class,'vertical')][1]" +
            "//*[@data-control-name='btn_Navegador']//button)[1]";
        var hits = d.findElements(By.xpath(xpathPreciso));
        if (!hits.isEmpty()) return hits.get(0);

        // Estrategia 2: btn_NavCopy aria-label → sube al tile → botón "Navegar"
        for (WebElement nb : d.findElements(By.xpath("//*[@aria-label='btn_NavCopy']"))) {
            try {
                WebElement anc = nb;
                for (int j = 0; j < 20; j++) {
                    anc = anc.findElement(By.xpath(".."));
                    if (anc.getText().replace("\n", " ").contains(modulo)) {
                        for (WebElement btn : anc.findElements(By.tagName("button"))) {
                            String t = btn.getText().replace("\n", " ").trim();
                            if (t.equals("Navegar") || t.isEmpty()) return btn;
                        }
                        return nb;
                    }
                }
            } catch (Exception ignore) {}
        }

        // Estrategia 3: botón con texto "Navegar" en tile que contiene el módulo
        for (WebElement btn : d.findElements(By.xpath("//button[normalize-space(.)='Navegar']"))) {
            try {
                WebElement anc = btn;
                for (int j = 0; j < 20; j++) {
                    anc = anc.findElement(By.xpath(".."));
                    if (anc.getText().contains(modulo)) return btn;
                }
            } catch (Exception ignore) {}
        }
        return null;
    }

    /**
     * Dispara la secuencia de eventos que Power Apps Canvas requiere para procesar un clic:
     * PointerEvent(pointerdown) → PointerEvent(pointerup) → MouseEvent(click).
     * Selenium element.click() solo genera MouseEvent — Power Apps usa pointerdown/pointerup.
     */
    private void dispararClicPowerApps(JavascriptExecutor js, WebElement el) {
        js.executeScript(
            "var el = arguments[0];" +
            "var opt = {bubbles:true, cancelable:true, view:window, pointerType:'mouse', isPrimary:true, button:0, buttons:1};" +
            "el.dispatchEvent(new PointerEvent('pointerover',  opt));" +
            "el.dispatchEvent(new PointerEvent('pointerenter', opt));" +
            "el.dispatchEvent(new PointerEvent('pointerdown',  opt));" +
            "el.dispatchEvent(new MouseEvent('mousedown',      {bubbles:true, cancelable:true, view:window, button:0, buttons:1}));" +
            "el.dispatchEvent(new PointerEvent('pointerup',    opt));" +
            "el.dispatchEvent(new MouseEvent('mouseup',        {bubbles:true, cancelable:true, view:window, button:0, buttons:0}));" +
            "el.dispatchEvent(new MouseEvent('click',          {bubbles:true, cancelable:true, view:window, button:0, buttons:0}));",
            el
        );
    }

    public static AccederAlModulo llamado(String nombreModulo) {
        return Tasks.instrumented(AccederAlModulo.class, nombreModulo);
    }
}
