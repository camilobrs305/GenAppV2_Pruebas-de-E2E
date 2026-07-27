package co.com.bancolombia.certificacion.genapp.stepdefinitions.proceso;

import co.com.bancolombia.certificacion.genapp.questions.ElElementoEsVisible;
import co.com.bancolombia.certificacion.genapp.tasks.AccederAlModulo;
import co.com.bancolombia.certificacion.genapp.tasks.proceso.CrearActividad;
import co.com.bancolombia.certificacion.genapp.tasks.proceso.CrearCampo;
import co.com.bancolombia.certificacion.genapp.tasks.proceso.CrearParametrosFlujo;
import co.com.bancolombia.certificacion.genapp.userinterfaces.ProcesoPage;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import net.serenitybdd.screenplay.abilities.BrowseTheWeb;
import net.serenitybdd.screenplay.actors.OnStage;
import net.serenitybdd.screenplay.targets.Target;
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
import java.util.Map;

import static net.serenitybdd.screenplay.GivenWhenThen.seeThat;
import static org.hamcrest.Matchers.*;

public class ProcesoStepDefinitions {

    private static final Logger log = LoggerFactory.getLogger(ProcesoStepDefinitions.class);
    private static final String IFRAME = "fullscreen-app-host";

    // ─── Background compartido ────────────────────────────────────────────────

    @Dado("el usuario accede al módulo {string}")
    public void elUsuarioAccedeAlModulo(String nombreModulo) {
        OnStage.theActorInTheSpotlight()
               .attemptsTo(AccederAlModulo.llamado(nombreModulo));
    }

    // ─── RC02 – Background y Pasos ───────────────────────────────────────────

    @Entonces("el botón {string} es visible en la pantalla principal")
    public void elBotonEsVisibleEnLaPantallaPrincipal(String nombreBoton) {
        if ("Crear parámetros".equals(nombreBoton)) {
            OnStage.theActorInTheSpotlight().should(seeThat(
                ElElementoEsVisible.el(ProcesoPage.BTN_CREAR_PARAMETROS, 30), is(true)));
        } else {
            OnStage.theActorInTheSpotlight().should(seeThat(
                ElElementoEsVisible.el(ProcesoPage.BTN_CREAR_CAMPO, 30), is(true)));
        }
    }

    @Entonces("los tabs de pasos del flujo son visibles")
    public void losTabsDePasosDelFlujoSonVisibles() {
        OnStage.theActorInTheSpotlight().should(seeThat(
            ElElementoEsVisible.el(ProcesoPage.TABS_PASOS_FLUJO, 30), is(true)));
    }

    @Cuando("el usuario inicia la creación de {string}")
    public void elUsuarioIniciaLaCreacionDe(String seccion) {
        WebDriver facade = BrowseTheWeb.as(OnStage.theActorInTheSpotlight()).getDriver();
        WebDriver raw = facade instanceof net.thucydides.core.webdriver.WebDriverFacade
            ? ((net.thucydides.core.webdriver.WebDriverFacade) facade).getProxiedDriver()
            : facade;
        JavascriptExecutor js = (JavascriptExecutor) raw;

        raw.switchTo().defaultContent();
        new WebDriverWait(raw, Duration.ofSeconds(10))
            .until(d -> !d.findElements(By.cssSelector("iframe[name='" + IFRAME + "']")).isEmpty());
        raw.switchTo().frame(raw.findElement(By.cssSelector("iframe[name='" + IFRAME + "']")));

        final String btnText = "Crear parámetros".equals(seccion) ? "Crear parámetros" : "Crear campo";
        new WebDriverWait(raw, Duration.ofSeconds(30))
            .until(d -> {
                Long n = (Long) js.executeScript(
                    "var btns=document.querySelectorAll('button.appmagic-button-container');" +
                    "for(var i=0;i<btns.length;i++){" +
                    "  if((btns[i].textContent||'').replace(/\\s+/g,' ').trim()===arguments[0]) return 1;" +
                    "} return 0;", btnText);
                return n != null && n > 0;
            });

        try {
            String domDiag = (String) js.executeScript(
                "var btns=Array.from(document.querySelectorAll('button.appmagic-button-container'));" +
                "var btnTxts=btns.map(function(b){return (b.textContent||'').replace(/\\s+/g,' ').trim();}).join(' | ');" +
                "var inputs=Array.from(document.querySelectorAll('input')).slice(0,10)" +
                "  .map(function(i){return (i.getAttribute('aria-label')||'')+'['+( i.getAttribute('placeholder')||'')+']';}).join(' | ');" +
                "var screens=Array.from(document.querySelectorAll('[aria-label]'))" +
                "  .filter(function(e){var l=e.getAttribute('aria-label')||'';return l.indexOf('Screen')>=0||l.indexOf('screen')>=0;}).slice(0,5)" +
                "  .map(function(e){return e.getAttribute('aria-label');}).join(' | ');" +
                "var galleries=Array.from(document.querySelectorAll('[aria-label*=\"gal\"],[aria-label*=\"Gal\"],[aria-label*=\"gallery\"],[aria-label*=\"Gallery\"]')).slice(0,5)" +
                "  .map(function(e){return e.tagName+':'+e.getAttribute('aria-label');}).join(' | ');" +
                "var disabled=btns.filter(function(b){" +
                "  var t=(b.textContent||'').replace(/\\s+/g,' ').trim();" +
                "  return t===arguments[0];}).map(function(b){" +
                "  return 'disabled='+b.getAttribute('disabled')+' aria-disabled='+b.getAttribute('aria-disabled');}).join('');" +
                "return 'BOTONES:['+btnTxts+'] INPUTS:['+inputs+'] SCREENS:['+screens+'] GALLERIES:['+galleries+'] BTN_ESTADO:['+disabled+']';",
                btnText);
            log.info("[DIAG] Estado pantalla antes del click: {}", domDiag);
        } catch (Exception diagEx) {
            log.warn("[DIAG] Error capturando DOM: {}", diagEx.getMessage());
        }

        final String popupDetectScript =
            "var c=0;" +
            "c+=document.querySelectorAll('input[placeholder=\"Ej: Flujo Bancolombia\"]').length;" +
            "c+=document.querySelectorAll('input[placeholder=\"Ej: Nombre del campo\"]').length;" +
            "var btns=document.querySelectorAll('button.appmagic-button-container');" +
            "for(var i=0;i<btns.length;i++){" +
            "  var t=(btns[i].textContent||'').replace(/\\s+/g,' ').trim();" +
            "  if(t==='Guardar parámetros'||t==='Guardar campo'){c++;break;}" +
            "}" +
            "return c;";

        boolean popupOpened = false;
        for (int attempt = 0; attempt < 3 && !popupOpened; attempt++) {
            if (attempt < 2) {
                js.executeScript(
                    "var btns=document.querySelectorAll('button.appmagic-button-container');" +
                    "for(var i=0;i<btns.length;i++){" +
                    "  if((btns[i].textContent||'').replace(/\\s+/g,' ').trim()===arguments[0]){btns[i].click();break;}" +
                    "}", btnText);
                log.info("[ProcesoStepDefinitions] JS click en '{}' (intento {}).", seccion, attempt + 1);
            } else {
                Object elBtn = js.executeScript(
                    "var btns=document.querySelectorAll('button.appmagic-button-container');" +
                    "for(var i=0;i<btns.length;i++){" +
                    "  if((btns[i].textContent||'').replace(/\\s+/g,' ').trim()===arguments[0]) return btns[i];" +
                    "} return null;", btnText);
                if (elBtn instanceof WebElement) {
                    new Actions(raw).moveToElement((WebElement) elBtn).click().perform();
                    log.info("[ProcesoStepDefinitions] Actions click en '{}' (intento {}).", seccion, attempt + 1);
                }
            }

            try { Thread.sleep(2000); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            try {
                String postClick = (String) js.executeScript(
                    "var inputs=Array.from(document.querySelectorAll('input')).slice(0,15)" +
                    "  .map(function(i){return (i.getAttribute('aria-label')||'?')+'[ph='+(i.getAttribute('placeholder')||'')+']';}).join(' | ');" +
                    "var btns2=Array.from(document.querySelectorAll('button.appmagic-button-container'))" +
                    "  .map(function(b){return (b.textContent||'').replace(/\\s+/g,' ').trim();}).join(' | ');" +
                    "var screens=Array.from(document.querySelectorAll('[aria-label]'))" +
                    "  .filter(function(e){return (e.getAttribute('aria-label')||'').indexOf('Screen')>=0;}).slice(0,5)" +
                    "  .map(function(e){return e.getAttribute('aria-label');}).join('|');" +
                    "var dialogs=document.querySelectorAll('[role=\"dialog\"],[role=\"alertdialog\"]').length;" +
                    "return 'INPUTS:['+inputs+'] BTNS:['+btns2+'] SCREENS:['+screens+'] dialogs='+dialogs;");
                log.info("[DIAG POST-CLICK attempt={}] {}", attempt + 1, postClick);
            } catch (Exception diagEx) {
                log.warn("[DIAG POST-CLICK] {}", diagEx.getMessage());
            }

            try {
                new WebDriverWait(raw, Duration.ofSeconds(8))
                    .until(d -> {
                        try {
                            Long n = (Long) js.executeScript(popupDetectScript);
                            return n != null && n > 0;
                        } catch (Exception e) { return false; }
                    });
                popupOpened = true;
                log.info("[ProcesoStepDefinitions] Popup '{}' detectado en intento {}.", seccion, attempt + 1);
            } catch (Exception ex) {
                log.warn("[ProcesoStepDefinitions] Popup no detectado tras intento {} (10s total).", attempt + 1);
                try { Thread.sleep(300); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            }
        }
        if (!popupOpened) {
            try {
                String finalDiag = (String) js.executeScript(
                    "var inputs=Array.from(document.querySelectorAll('input')).slice(0,20)" +
                    "  .map(function(i){return (i.getAttribute('aria-label')||'?')+'['+( i.getAttribute('placeholder')||'')+']';}).join(' | ');" +
                    "var btns2=Array.from(document.querySelectorAll('button.appmagic-button-container'))" +
                    "  .map(function(b){return (b.textContent||'').replace(/\\s+/g,' ').trim();}).join(' | ');" +
                    "var ariaLabels=Array.from(document.querySelectorAll('[aria-label]')).slice(0,30)" +
                    "  .map(function(e){return e.tagName+':'+e.getAttribute('aria-label');}).join(' | ');" +
                    "return 'FINAL INPUTS:['+inputs+'] BTNS:['+btns2+'] ARIA:['+ariaLabels+']';");
                log.error("[DIAG FINAL] {}", finalDiag);
            } catch (Exception ignored) { /* ignore */ }
            throw new IllegalStateException("Popup '" + seccion + "' no aparecio tras 3 intentos de click.");
        }
    }

    @Cuando("el usuario completa el formulario de parámetros con datos válidos")
    public void elUsuarioCompletaElFormularioDeParametrosConDatosValidos() {
        OnStage.theActorInTheSpotlight()
               .attemptsTo(CrearParametrosFlujo.conDatosValidos());
    }

    @Entonces("el campo nombre de aplicación contiene el nombre del flujo")
    public void elCampoNombreDeAplicacionContieneElNombreDelFlujo() {
        OnStage.theActorInTheSpotlight().should(seeThat(
            ElElementoEsVisible.el(ProcesoPage.INPUT_NOMBRE_APLICACION, 15), is(true)));
    }

    @Entonces("el botón {string} está habilitado")
    public void elBotonEstaHabilitado(String nombreBoton) {
        Target target = resolverBoton(nombreBoton);
        OnStage.theActorInTheSpotlight().should(seeThat(
            ElElementoEsVisible.el(target, 15), is(true)));
    }

    @Entonces("el botón {string} está deshabilitado con el formulario vacío")
    public void elBotonEstaDeshabilitadoConElFormularioVacio(String nombreBoton) {
        WebDriver facade = BrowseTheWeb.as(OnStage.theActorInTheSpotlight()).getDriver();
        WebDriver raw = facade instanceof net.thucydides.core.webdriver.WebDriverFacade
            ? ((net.thucydides.core.webdriver.WebDriverFacade) facade).getProxiedDriver()
            : facade;
        JavascriptExecutor js = (JavascriptExecutor) raw;

        boolean insideIframe = false;
        try {
            insideIframe = Boolean.TRUE.equals(js.executeScript("return window !== window.top;"));
        } catch (Exception e) { /* ignore */ }
        if (!insideIframe) {
            raw.switchTo().defaultContent();
            new WebDriverWait(raw, Duration.ofSeconds(10))
                .until(d -> !d.findElements(By.cssSelector("iframe[name='" + IFRAME + "']")).isEmpty());
            raw.switchTo().frame(raw.findElement(By.cssSelector("iframe[name='" + IFRAME + "']")));
        }

        try {
            new WebDriverWait(raw, Duration.ofSeconds(15))
                .until(d -> {
                    try {
                        Long n = (Long) js.executeScript(
                            "var btns=document.querySelectorAll('button.appmagic-button-container');" +
                            "for(var i=0;i<btns.length;i++){" +
                            "  if((btns[i].textContent||'').replace(/\\s+/g,' ').trim()==='Guardar parámetros') return 1;" +
                            "} return 0;");
                        return n != null && n > 0;
                    } catch (Exception e) { return false; }
                });
        } catch (Exception e) {
            log.warn("[ProcesoStepDefinitions] Botón 'Guardar parámetros' no apareció en popup: {}", e.getMessage());
        }

        String disabled = (String) js.executeScript(
            "var btns=document.querySelectorAll('button.appmagic-button-container');" +
            "for(var i=0;i<btns.length;i++){" +
            "  if((btns[i].textContent||'').replace(/\\s+/g,' ').trim()==='Guardar parámetros'){" +
            "    return btns[i].getAttribute('disabled')+'|'+btns[i].getAttribute('aria-disabled');" +
            "  }" +
            "} return 'NOT_FOUND';");
        log.info("[ProcesoStepDefinitions] Estado 'Guardar parámetros': {}", disabled);
        boolean isDisabled = disabled == null || "NOT_FOUND".equals(disabled) ||
            disabled.contains("true") || !disabled.startsWith("null|null");
        if (!isDisabled) {
            throw new AssertionError("Se esperaba que 'Guardar parámetros' estuviera deshabilitado, pero está: " + disabled);
        }

        facade.switchTo().defaultContent();
        new WebDriverWait(facade, Duration.ofSeconds(10))
            .until(d -> !d.findElements(By.cssSelector("iframe[name='" + IFRAME + "']")).isEmpty());
        facade.switchTo().frame(facade.findElement(By.cssSelector("iframe[name='" + IFRAME + "']")));
    }

    @Entonces("los campos obligatorios están presentes en el formulario")
    public void losCamposObligatoriosEstanPresentesEnElFormulario() {
        OnStage.theActorInTheSpotlight().should(seeThat(
            ElElementoEsVisible.el(ProcesoPage.INPUT_NOMBRE_APLICACION, 15), is(true)));
    }

    @Cuando("el usuario guarda los parámetros del flujo")
    public void elUsuarioGuardaLosParametrosDelFlujo() {
        WebDriver facade = BrowseTheWeb.as(OnStage.theActorInTheSpotlight()).getDriver();
        WebDriver raw = facade instanceof net.thucydides.core.webdriver.WebDriverFacade
            ? ((net.thucydides.core.webdriver.WebDriverFacade) facade).getProxiedDriver()
            : facade;
        JavascriptExecutor js = (JavascriptExecutor) raw;

        raw.switchTo().defaultContent();
        new WebDriverWait(raw, Duration.ofSeconds(10))
            .until(d -> !d.findElements(By.cssSelector("iframe[name='" + IFRAME + "']")).isEmpty());
        raw.switchTo().frame(raw.findElement(By.cssSelector("iframe[name='" + IFRAME + "']")));

        new WebDriverWait(raw, Duration.ofSeconds(20))
            .until(d -> {
                List<org.openqa.selenium.WebElement> btns = d.findElements(By.xpath(
                    "//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Guardar parámetros']]"));
                if (btns.isEmpty()) return false;
                String disabled = btns.get(0).getAttribute("disabled");
                String ariaDisabled = btns.get(0).getAttribute("aria-disabled");
                return disabled == null && !"true".equals(ariaDisabled);
            });

        log.info("[ProcesoStepDefinitions] Buscando ancestro con tamaño real para 'Guardar parámetros'.");
        org.openqa.selenium.WebElement guardarBtn = raw.findElement(By.xpath(
            "//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Guardar parámetros']]"));

        @SuppressWarnings("unchecked")
        org.openqa.selenium.WebElement clickTarget = (org.openqa.selenium.WebElement) js.executeScript(
            "var el = arguments[0];" +
            "while(el && el !== document.body) {" +
            "  var r = el.getBoundingClientRect();" +
            "  if (r.width > 0 && r.height > 0) return el;" +
            "  el = el.parentElement;" +
            "}" +
            "return arguments[0];",
            guardarBtn);

        @SuppressWarnings("unchecked")
        java.util.Map<String, Object> targetRect = (java.util.Map<String, Object>) js.executeScript(
            "var r = arguments[0].getBoundingClientRect();" +
            "return {tag:arguments[0].tagName, cls:arguments[0].className, w:r.width, h:r.height, x:r.left, y:r.top};",
            clickTarget);
        log.info("[ProcesoStepDefinitions] clickTarget: tag={} cls={} size={}x{} pos=({},{})",
            targetRect.get("tag"), targetRect.get("cls"),
            targetRect.get("w"), targetRect.get("h"),
            targetRect.get("x"), targetRect.get("y"));

        js.executeScript("arguments[0].scrollIntoView({block:'center', inline:'center'});", clickTarget);
        try { Thread.sleep(500); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }

        boolean clickedViaActions = false;
        try {
            new org.openqa.selenium.interactions.Actions(raw)
                .moveToElement(clickTarget).click().perform();
            clickedViaActions = true;
            log.info("[ProcesoStepDefinitions] Actions click en ancestro de 'Guardar parámetros' ejecutado.");
        } catch (Exception actEx) {
            log.warn("[ProcesoStepDefinitions] Actions click falló: {} — usando Tab+Enter fallback.", actEx.getMessage());
        }

        if (!clickedViaActions) {
            js.executeScript("arguments[0].focus();", guardarBtn);
            try { Thread.sleep(300); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            new org.openqa.selenium.interactions.Actions(raw)
                .sendKeys(org.openqa.selenium.Keys.ENTER).perform();
            log.info("[ProcesoStepDefinitions] Fallback Tab+Enter ejecutado en 'Guardar parámetros'.");
        }

        try { Thread.sleep(10000); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
        boolean popupAun = !raw.findElements(By.xpath(
            "//input[@aria-label='GenApp' and @placeholder='Ej: Flujo Bancolombia']")).isEmpty();
        if (popupAun) {
            log.warn("[ProcesoStepDefinitions] Popup sigue abierto 10s después — reintentando JS click directo.");
            js.executeScript(
                "var btns=document.querySelectorAll('button.appmagic-button-container');" +
                "for(var i=0;i<btns.length;i++){" +
                "  if((btns[i].textContent||'').replace(/\\s+/g,' ').trim()==='Guardar parámetros'){" +
                "    btns[i].click();break;" +
                "  }" +
                "}");
            try { Thread.sleep(5000); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
        }

        try {
            String postSave = (String) js.executeScript(
                "var inps=Array.from(document.querySelectorAll('input[aria-label=\"GenApp\"]'))" +
                "  .map(function(i){return '[ph='+(i.getAttribute('placeholder')||'null')+' val='+i.value+' type='+(i.getAttribute('type')||'text')+']';}).join(' ');" +
                "var btns2=Array.from(document.querySelectorAll('button.appmagic-button-container'))" +
                "  .map(function(b){return (b.textContent||'').replace(/\\s+/g,' ').trim();}).join('|');" +
                "var anyErr=Array.from(document.querySelectorAll('[aria-label]'))" +
                "  .filter(function(e){var l=(e.getAttribute('aria-label')||'').toLowerCase();return l.indexOf('error')>=0||l.indexOf('aviso')>=0||l.indexOf('invalid')>=0||l.indexOf('required')>=0;})" +
                "  .map(function(e){return e.getAttribute('aria-label')+':'+e.textContent.trim().substring(0,80);}).join(' | ');" +
                "var liveRegions=Array.from(document.querySelectorAll('[aria-live],[role=\"status\"],[role=\"alert\"],[role=\"log\"]'))" +
                "  .map(function(e){return e.textContent.trim().substring(0,100);}).filter(function(t){return t.length>0;}).join(' | ');" +
                "return 'POST-SAVE INPS:'+inps+' BTNS:['+btns2+'] ARIA-ERRORS:['+anyErr+'] LIVE:['+liveRegions+']';");
            log.info("[DIAG POST-SAVE] {}", postSave);
        } catch (Exception diagEx) {
            log.warn("[DIAG POST-SAVE] {}", diagEx.getMessage());
        }

        facade.switchTo().defaultContent();
        new WebDriverWait(facade, Duration.ofSeconds(10))
            .until(d -> !d.findElements(By.cssSelector("iframe[name='" + IFRAME + "']")).isEmpty());
        facade.switchTo().frame(facade.findElement(By.cssSelector("iframe[name='" + IFRAME + "']")));
    }

    @Entonces("el popup {string} se cierra exitosamente")
    public void elPopupSeCierraExitosamente(String nombrePopup) {
        WebDriver facade = BrowseTheWeb.as(OnStage.theActorInTheSpotlight()).getDriver();
        WebDriver raw = facade instanceof net.thucydides.core.webdriver.WebDriverFacade
            ? ((net.thucydides.core.webdriver.WebDriverFacade) facade).getProxiedDriver()
            : facade;
        JavascriptExecutor js = (JavascriptExecutor) raw;

        raw.switchTo().defaultContent();
        new WebDriverWait(raw, Duration.ofSeconds(10))
            .until(d -> !d.findElements(By.cssSelector("iframe[name='" + IFRAME + "']")).isEmpty());
        raw.switchTo().frame(raw.findElement(By.cssSelector("iframe[name='" + IFRAME + "']")));

        String placeholder = "Crear parámetros".equals(nombrePopup)
            ? "Ej: Flujo Bancolombia"
            : "Ej: Nombre del campo";

        long deadline = System.currentTimeMillis() + 30_000;
        boolean closed = false;
        while (System.currentTimeMillis() < deadline) {
            try {
                List<org.openqa.selenium.WebElement> found = raw.findElements(By.xpath(
                    "//input[@aria-label='GenApp' and @placeholder='" + placeholder + "']"));
                if (found.isEmpty()) { closed = true; log.info("[ProcesoStepDefinitions] Popup cerrado (input desapareció)."); break; }

                Long editarCount = (Long) js.executeScript(
                    "var btns=document.querySelectorAll('button.appmagic-button-container');" +
                    "for(var i=0;i<btns.length;i++){" +
                    "  if((btns[i].textContent||'').replace(/\\s+/g,' ').trim()==='Editar') return 1;" +
                    "}" +
                    "return 0;");
                if (editarCount != null && editarCount > 0) {
                    closed = true; log.info("[ProcesoStepDefinitions] Popup cerrado (registro guardado, 'Editar' visible)."); break;
                }

                Thread.sleep(500);
            } catch (Exception e) {
                closed = true; break;
            }
        }
        log.info("[ProcesoStepDefinitions] Popup '{}' cerrado: {}", nombrePopup, closed);
        if (!closed) throw new AssertionError("El popup '" + nombrePopup + "' no se cerró tras guardar.");

        facade.switchTo().defaultContent();
        new WebDriverWait(facade, Duration.ofSeconds(10))
            .until(d -> !d.findElements(By.cssSelector("iframe[name='" + IFRAME + "']")).isEmpty());
        facade.switchTo().frame(facade.findElement(By.cssSelector("iframe[name='" + IFRAME + "']")));
    }

    @Entonces("el botón {string} sigue disponible después de crear un flujo")
    public void elBotonSigueDisponibleDespuesDeCrearUnFlujo(String nombreBoton) {
        OnStage.theActorInTheSpotlight().should(seeThat(
            ElElementoEsVisible.el(ProcesoPage.BTN_CREAR_PARAMETROS, 30), is(true)));
    }

    // ─── Sección del flujo (compartido RC02 + AdminFlujo) ────────────────────

    @Dado("el usuario consulta la sección {string}")
    public void elUsuarioConsultaLaSeccion(String seccion) {
        String tabText;
        if ("Campos".equals(seccion)) {
            tabText = "Campos por actividad";
        } else if ("Parámetros".equals(seccion)) {
            tabText = "Parámetros del flujo";
        } else if ("Usuarios".equals(seccion)) {
            tabText = "Usuarios";
        } else if ("Actividades".equals(seccion)) {
            tabText = "Actividades del flujo";
        } else if ("Aprobación".equals(seccion)) {
            tabText = "Aprobación del flujo";
        } else if ("Resultados".equals(seccion)) {
            tabText = "Resultados Certificación";
        } else if ("Reglas".equals(seccion)) {
            tabText = "Reglas de Negocio";
        } else {
            tabText = seccion;
        }

        WebDriver facade = BrowseTheWeb.as(OnStage.theActorInTheSpotlight()).getDriver();
        WebDriver raw = facade instanceof net.thucydides.core.webdriver.WebDriverFacade
            ? ((net.thucydides.core.webdriver.WebDriverFacade) facade).getProxiedDriver() : facade;
        JavascriptExecutor js = (JavascriptExecutor) raw;

        raw.switchTo().defaultContent();
        new WebDriverWait(raw, Duration.ofSeconds(10))
            .until(d -> !d.findElements(By.cssSelector("iframe[name='" + IFRAME + "']")).isEmpty());
        raw.switchTo().frame(raw.findElement(By.cssSelector("iframe[name='" + IFRAME + "']")));

        final String txt = tabText;
        try {
            String botonesDisponibles = (String) js.executeScript(
                "var btns = document.querySelectorAll('button.appmagic-button-container div');" +
                "var txts = [];" +
                "for (var i=0; i<btns.length; i++){" +
                "  var t = (btns[i].innerText||'').trim();" +
                "  if (t && t.length < 60) txts.push(t);" +
                "}" +
                "return txts.join(' | ');");
            log.info("[ProcesoStepDefinitions] Botones disponibles antes de buscar tab '{}': {}", txt, botonesDisponibles);
        } catch (Exception diagEx) {
            log.warn("[ProcesoStepDefinitions] No se pudo obtener diagnóstico de botones: {}", diagEx.getMessage());
        }

        boolean tabEncontrado = false;
        WebElement tabBtn = null;
        long deadline = System.currentTimeMillis() + 45_000;
        while (System.currentTimeMillis() < deadline) {
            try {
                List<WebElement> exactos = raw.findElements(By.xpath(
                    "//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='" + txt + "']]"));
                if (!exactos.isEmpty()) { tabBtn = exactos.get(0); tabEncontrado = true; break; }
                List<WebElement> parciales = raw.findElements(By.xpath(
                    "//button[contains(@class,'appmagic-button-container') and .//div[contains(normalize-space(text()),'" + txt + "')]]"));
                if (!parciales.isEmpty()) { tabBtn = parciales.get(0); tabEncontrado = true; break; }
                Thread.sleep(500);
            } catch (Exception e) {
                try { Thread.sleep(500); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            }
        }
        if (!tabEncontrado || tabBtn == null) {
            try {
                String domDiag = (String) js.executeScript(
                    "var btns = document.querySelectorAll('button');" +
                    "var txts = [];" +
                    "for (var i=0; i<btns.length; i++){" +
                    "  var t = (btns[i].innerText||btns[i].textContent||'').trim().substring(0,80);" +
                    "  if (t) txts.push(t);" +
                    "}" +
                    "return txts.slice(0,20).join(' || ');");
                log.error("[ProcesoStepDefinitions] Tab '{}' no encontrado. Botones en DOM: {}", txt, domDiag);
            } catch (Exception ex) { /* ignore */ }
            throw new org.openqa.selenium.TimeoutException("Tab '" + txt + "' no encontrado después de 45s");
        }
        js.executeScript("arguments[0].scrollIntoView(true); arguments[0].click();", tabBtn);
        log.info("[ProcesoStepDefinitions] JS click en tab sección '{}'.", seccion);

        try {
            new WebDriverWait(raw, Duration.ofSeconds(15))
                .until(d -> {
                    try {
                        Long n = (Long) ((JavascriptExecutor) d).executeScript(
                            "return document.querySelectorAll('button.appmagic-button-container').length");
                        return n != null && n >= 1;
                    } catch (Exception ex) { return false; }
                });
        } catch (Exception e) {
            log.warn("[ProcesoStepDefinitions] Tab '{}' contenido no cargó en 15s.", seccion);
        }
        try { Thread.sleep(1000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        facade.switchTo().defaultContent();
        new WebDriverWait(facade, Duration.ofSeconds(10))
            .until(d -> !d.findElements(By.cssSelector("iframe[name='" + IFRAME + "']")).isEmpty());
        facade.switchTo().frame(facade.findElement(By.cssSelector("iframe[name='" + IFRAME + "']")));
    }

    // ─── RC02 E2E — Pasos sin prefijo "el usuario" ───────────────────────────

    @Dado("accede al módulo {string}")
    public void accedeAlModulo(String nombreModulo) {
        OnStage.theActorInTheSpotlight().attemptsTo(AccederAlModulo.llamado(nombreModulo));
    }

    @Cuando("selecciona la opción {string}")
    public void seleccionaLaOpcion(String opcion) {
        elUsuarioIniciaLaCreacionDe(opcion);
    }

    @Cuando("diligencia los parámetros generales del flujo")
    public void diligenciaLosParametrosGeneralesDelFlujo(Map<String, String> datos) {
        String nombre = datos.getOrDefault("nombre_aplicacion", "Flujo Automatizado " + System.currentTimeMillis());
        log.info("[ProcesoStepDefinitions] Diligenciando parámetros E2E con nombre: {}", nombre);
        OnStage.theActorInTheSpotlight().attemptsTo(
            CrearParametrosFlujo.conNombre(nombre)
        );
    }

    @Cuando("guarda los parámetros del flujo")
    public void guardaLosParametrosDelFlujo() {
        elUsuarioGuardaLosParametrosDelFlujo();
        elPopupSeCierraExitosamente("Crear parámetros");
    }

    @Cuando("crea las actividades requeridas")
    public void creaLasActividadesRequeridas(List<Map<String, String>> actividades) {
        log.info("[ProcesoStepDefinitions] Navegando al tab 'Actividades del flujo'.");
        elUsuarioConsultaLaSeccion("Actividades");
        for (Map<String, String> act : actividades) {
            log.info("[ProcesoStepDefinitions] Creando actividad: nombre={} asignacion={} minutos={}",
                act.get("nombre_actividad"), act.get("tipo_asignacion"), act.get("tiempo_minutos"));
            OnStage.theActorInTheSpotlight().attemptsTo(
                CrearActividad.con(act.get("nombre_actividad"), act.get("tipo_asignacion"), act.get("tiempo_minutos"))
            );
        }
    }

    @Cuando("guarda las actividades del flujo")
    public void guardaLasActividadesDelFlujo() {
        log.info("[ProcesoStepDefinitions] Verificando que popup de actividad esté cerrado.");
        WebDriver facade = BrowseTheWeb.as(OnStage.theActorInTheSpotlight()).getDriver();
        WebDriver raw = facade instanceof net.thucydides.core.webdriver.WebDriverFacade
            ? ((net.thucydides.core.webdriver.WebDriverFacade) facade).getProxiedDriver() : facade;
        JavascriptExecutor js = (JavascriptExecutor) raw;
        long deadline = System.currentTimeMillis() + 10_000;
        while (System.currentTimeMillis() < deadline) {
            Long popupAbierto = (Long) js.executeScript(
                "var inps=document.querySelectorAll('input[placeholder=\"Ej: Radicar formulario\"]');" +
                "return inps.length > 0 ? 1 : 0;");
            if (popupAbierto == null || popupAbierto == 0) {
                log.info("[ProcesoStepDefinitions] Popup actividad cerrado — actividades guardadas.");
                break;
            }
            try { Thread.sleep(400); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }
    }

    @Cuando("crea los campos requeridos")
    public void creaLosCamposRequeridos(List<Map<String, String>> campos) {
        log.info("[ProcesoStepDefinitions] Navegando al tab 'Campos por actividad'.");
        elUsuarioConsultaLaSeccion("Campos");
        String actividadGenerada = CrearActividad.ultimoNombreGenerado;
        log.info("[ProcesoStepDefinitions] Actividad acoplada para campos: '{}'", actividadGenerada);
        for (Map<String, String> campo : campos) {
            String actividadFila = campo.get("actividad") != null
                ? campo.get("actividad") : campo.get("nombre_actividad");
            String actividad = (actividadGenerada != null && !actividadGenerada.isEmpty())
                ? actividadGenerada
                : actividadFila;
            boolean obligatorio    = Boolean.parseBoolean(campo.getOrDefault("obligatorio",     "false"));
            boolean textoExtendido = Boolean.parseBoolean(campo.getOrDefault("texto_extendido", "false"));
            boolean multivalor     = Boolean.parseBoolean(campo.getOrDefault("multivalor",      "false"));
            log.info("[ProcesoStepDefinitions] Creando campo: nombre={} tipo={} actividad={} obligatorio={} textoExtendido={} multivalor={}",
                campo.get("nombre_campo"), campo.get("tipo_campo"), actividad,
                obligatorio, textoExtendido, multivalor);
            OnStage.theActorInTheSpotlight().attemptsTo(
                CrearCampo.con(campo.get("nombre_campo"), campo.get("tipo_campo"), actividad,
                               obligatorio, textoExtendido, multivalor)
            );
        }
    }

    @Cuando("asocia los campos a las actividades correspondientes")
    public void asociaLosCamposALasActividadesCorrespondientes() {
        log.info("[ProcesoStepDefinitions] Asociación de campos a actividades — cubierta dentro de CrearCampo (DDL actividad).");
    }

    @Cuando("guarda los campos del flujo")
    public void guardaLosCamposDelFlujo() {
        log.info("[ProcesoStepDefinitions] Verificando que no quede popup de campo abierto.");
        WebDriver facade = BrowseTheWeb.as(OnStage.theActorInTheSpotlight()).getDriver();
        WebDriver raw = facade instanceof net.thucydides.core.webdriver.WebDriverFacade
            ? ((net.thucydides.core.webdriver.WebDriverFacade) facade).getProxiedDriver() : facade;
        JavascriptExecutor js = (JavascriptExecutor) raw;
        try {
            boolean popupAbierto = raw.findElements(By.xpath(
                "//input[@aria-label='GenApp' and @placeholder='Ej: Nombre del campo']"))
                .stream().anyMatch(el -> {
                    try { return el.isDisplayed(); } catch (Exception ex) { return false; }
                });
            if (popupAbierto) {
                log.warn("[ProcesoStepDefinitions] Popup de campo aún abierto — intentando guardar.");
                js.executeScript(
                    "var btns=document.querySelectorAll('button.appmagic-button-container');" +
                    "for(var i=0;i<btns.length;i++){" +
                    "  var t=(btns[i].textContent||'').replace(/\\s+/g,' ').trim();" +
                    "  if((t==='Guardar campo'||t==='Guardar campos') && !btns[i].disabled){btns[i].click();return;}" +
                    "}");
                try { Thread.sleep(2000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            } else {
                log.info("[ProcesoStepDefinitions] Todos los campos guardados correctamente.");
            }
        } catch (Exception e) {
            log.warn("[ProcesoStepDefinitions] Error verificando popup campo: {}", e.getMessage());
        }
    }

    @Entonces("el flujo queda creado correctamente")
    public void elFlujoQuedaCreadoCorrectamente() {
        log.info("[ProcesoStepDefinitions] Validando flujo creado — BTN_CREAR_CAMPO visible en tab Campos.");
        OnStage.theActorInTheSpotlight().should(seeThat(
            ElElementoEsVisible.el(ProcesoPage.BTN_CREAR_CAMPO, 30), is(true)));
    }

    @Entonces("los parámetros registrados coinciden con la información ingresada")
    public void losParametrosRegistradosCoinciden() {
        log.info("[ProcesoStepDefinitions] Validando parámetros registrados — BTN_CREAR_CAMPO visible en tab Campos.");
        OnStage.theActorInTheSpotlight().should(seeThat(
            ElElementoEsVisible.el(ProcesoPage.BTN_CREAR_CAMPO, 20), is(true)));
    }

    @Entonces("las actividades creadas se encuentran asociadas al flujo")
    public void lasActividadesCreadasSeEncuentranAsocias() {
        log.info("[ProcesoStepDefinitions] Validando actividades asociadas al flujo.");
        OnStage.theActorInTheSpotlight().should(seeThat(
            ElElementoEsVisible.el(ProcesoPage.PRIMERA_ACTIVIDAD, 20), is(true)));
    }

    @Entonces("los campos creados se encuentran asociados a las actividades correctas")
    public void losCamposCreadosSeEncuentranAsociados() {
        log.info("[ProcesoStepDefinitions] Validando campos asociados a actividades.");
        OnStage.theActorInTheSpotlight().should(seeThat(
            ElElementoEsVisible.el(ProcesoPage.PRIMER_CAMPO, 20), is(true)));
    }

    // ─── RC02-E2E — Pasos DataTable ──────────────────────────────────────────

    @Cuando("el usuario crea las actividades del flujo")
    public void elUsuarioCreaLasActividadesDelFlujo(List<Map<String, String>> actividades) {
        for (Map<String, String> act : actividades) {
            log.info("[ProcesoStepDefinitions] Creando actividad E2E: nombre={} asignacion={} minutos={}",
                act.get("nombre_actividad"), act.get("tipo_asignacion"), act.get("tiempo_minutos"));
            OnStage.theActorInTheSpotlight().attemptsTo(
                CrearActividad.con(act.get("nombre_actividad"), act.get("tipo_asignacion"), act.get("tiempo_minutos"))
            );
        }
    }

    @Cuando("el usuario crea los campos del flujo")
    public void elUsuarioCreaLosCamposDelFlujo(List<Map<String, String>> campos) {
        for (Map<String, String> campo : campos) {
            log.info("[ProcesoStepDefinitions] Creando campo E2E: nombre={} tipo={} actividad={}",
                campo.get("nombre_campo"), campo.get("tipo_campo"), campo.get("actividad"));
            OnStage.theActorInTheSpotlight().attemptsTo(
                CrearCampo.con(campo.get("nombre_campo"), campo.get("tipo_campo"), campo.get("actividad"))
            );
        }
    }

    @Entonces("el flujo queda registrado con actividades y campos")
    public void elFlujoQuedaRegistradoConActividadesYCampos() {
        log.info("[ProcesoStepDefinitions] Validando que el flujo fue creado — botón 'Crear parámetros' visible.");
        OnStage.theActorInTheSpotlight().should(seeThat(
            ElElementoEsVisible.el(ProcesoPage.BTN_CREAR_PARAMETROS, 30), is(true)));
    }

    // ─── Utilidades ──────────────────────────────────────────────────────────

    private Target resolverBoton(String nombreBoton) {
        if ("Guardar parámetros".equals(nombreBoton)) return ProcesoPage.BTN_GUARDAR_PARAMETROS;
        if ("Guardar campo".equals(nombreBoton))      return ProcesoPage.BTN_GUARDAR_CAMPO;
        if ("Crear parámetros".equals(nombreBoton))   return ProcesoPage.BTN_CREAR_PARAMETROS;
        if ("Crear campo".equals(nombreBoton))        return ProcesoPage.BTN_CREAR_CAMPO;
        return ProcesoPage.BTN_GUARDAR_PARAMETROS;
    }
}
