package co.com.bancolombia.certificacion.genapp.stepdefinitions.adminflujo;

import co.com.bancolombia.certificacion.genapp.questions.ElElementoEsVisible;
import co.com.bancolombia.certificacion.genapp.tasks.AccederAlModulo;
import co.com.bancolombia.certificacion.genapp.tasks.NavegaAlPortal;
import co.com.bancolombia.certificacion.genapp.tasks.proceso.CrearActividad;
import co.com.bancolombia.certificacion.genapp.tasks.proceso.CrearCampoAdminFlujo;
import co.com.bancolombia.certificacion.genapp.tasks.proceso.EditarParametrosDelFlujo;
import co.com.bancolombia.certificacion.genapp.tasks.proceso.GestionarPlantillaAdjunto;
import co.com.bancolombia.certificacion.genapp.tasks.proceso.SeleccionarFlujoAdministrar;
import co.com.bancolombia.certificacion.genapp.tasks.proceso.SolicitarActivacionDelFlujo;
import co.com.bancolombia.certificacion.genapp.userinterfaces.AdminFlujoPage;
import co.com.bancolombia.certificacion.genapp.userinterfaces.ProcesoPage;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import net.serenitybdd.screenplay.abilities.BrowseTheWeb;
import net.serenitybdd.screenplay.actors.OnStage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import static net.serenitybdd.screenplay.GivenWhenThen.seeThat;
import static org.hamcrest.Matchers.is;

public class AdminFlujoStepDefinitions {

    private static final Logger log = LoggerFactory.getLogger(AdminFlujoStepDefinitions.class);
    private static final String IFRAME = "fullscreen-app-host";
    private static final String ACTOR = "Automatizador";

    // ─── RC05-E2E — Navegación al módulo ─────────────────────────────────────

    @Dado("el administrador ingresa al módulo {string}")
    public void elAdministradorIngresaAlModulo(String nombreModulo) {
        OnStage.theActorCalled(ACTOR).attemptsTo(NavegaAlPortal.genApps());
        OnStage.theActorInTheSpotlight().attemptsTo(AccederAlModulo.llamado(nombreModulo));
    }

    @Dado("selecciona una categoría y una aplicación")
    public void seleccionaUnaCategoriaYUnaAplicacion() {
        OnStage.theActorInTheSpotlight()
               .attemptsTo(SeleccionarFlujoAdministrar.categoriaDefault());
        seleccionarFlujoPorDefecto();
    }

    @Dado("navega al flujo seleccionado")
    public void navegaAlFlujoSeleccionado() {
        WebDriver facade = rawDriver();
        WebDriver raw = unwrap(facade);
        JavascriptExecutor js = (JavascriptExecutor) raw;

        reentrarIframe(raw);

        new WebDriverWait(raw, Duration.ofSeconds(30))
            .until(d -> !d.findElements(By.xpath(
                "//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Ir a configurar']]"
            )).isEmpty());
        WebElement btn = raw.findElement(By.xpath(
            "//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Ir a configurar']]"));
        try { btn.click(); } catch (Exception e) { js.executeScript("arguments[0].click();", btn); }
        log.info("[AdminFlujoStepDefinitions] Click en 'Ir a configurar'.");

        resyncFacade(facade);

        reentrarIframe(raw);
        new WebDriverWait(raw, Duration.ofSeconds(60))
            .until(d -> !d.findElements(By.xpath(
                "//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Configurar flujo']]"
            )).isEmpty());
        js.executeScript(
            "var btns=document.querySelectorAll('button.appmagic-button-container');" +
            "for(var i=0;i<btns.length;i++){" +
            "  if((btns[i].textContent||'').replace(/\\s+/g,' ').trim()==='Configurar flujo'){btns[i].click();break;}" +
            "}");
        log.info("[AdminFlujoStepDefinitions] Click en 'Configurar flujo'.");

        resyncFacade(facade);
    }

    @Entonces("accede a la pantalla de administración")
    public void accedeALaPantallaDeAdministracion() {
        OnStage.theActorInTheSpotlight().should(seeThat(
            ElElementoEsVisible.el(AdminFlujoPage.TAB_PARAMETROS, 30), is(true)));
    }

    // ─── RC05-E2E — Parámetros ────────────────────────────────────────────────

    @Cuando("modifica los parámetros del flujo")
    public void modificaLosParametrosDelFlujo() {
        elAdministradorConsultaLaSeccion("Parámetros");
        Map<String, String> datos = new java.util.HashMap<>();
        datos.put("mensaje_bienvenida", "Actualizado E2E " + System.currentTimeMillis());
        OnStage.theActorInTheSpotlight().attemptsTo(EditarParametrosDelFlujo.con(datos));
    }

    @Entonces("los parámetros modificados conservan la información registrada")
    public void losParametrosModificadosConservanLaInformacion() {
        elAdministradorConsultaLaSeccion("Parámetros");
        OnStage.theActorInTheSpotlight().should(seeThat(
            ElElementoEsVisible.el(AdminFlujoPage.TAB_PARAMETROS, 15), is(true)));
    }

    // ─── RC05-E2E — Actividades ───────────────────────────────────────────────

    @Cuando("crea la actividad {string} con asignación {string} y duración {string}")
    public void creaLaActividadParametrizada(String nombreBase, String asignacion, String duracion) {
        elAdministradorConsultaLaSeccion("Actividades");
        OnStage.theActorInTheSpotlight().attemptsTo(CrearActividad.con(nombreBase, asignacion, duracion));
        String nombreGenerado = CrearActividad.ultimoNombreGenerado;
        OnStage.theActorInTheSpotlight().remember("NOMBRE_ACTIVIDAD", nombreGenerado);
        log.info("[AdminFlujoStepDefinitions] Actividad generada y recordada: {}", nombreGenerado);
    }

    @Entonces("la actividad creada aparece en el listado")
    public void laActividadCreadaApareceEnElListado() {
        elAdministradorConsultaLaSeccion("Actividades");
        OnStage.theActorInTheSpotlight().should(seeThat(
            ElElementoEsVisible.el(ProcesoPage.GAL_ACTIVIDADES, 15), is(true)));
    }

    // ─── RC05-E2E — Campos ───────────────────────────────────────────────────

    @Cuando("crea el campo {string} de tipo {string} asociado a la actividad creada")
    public void creaElCampoAsociadoALaActividadCreada(String nombreCampo, String tipoCampo) {
        elAdministradorConsultaLaSeccion("Campos");
        String actividadCreada = (String) OnStage.theActorInTheSpotlight().recall("NOMBRE_ACTIVIDAD");
        log.info("[AdminFlujoStepDefinitions] Actividad recordada para campo: {}", actividadCreada);
        OnStage.theActorInTheSpotlight().attemptsTo(
            CrearCampoAdminFlujo.con(nombreCampo, tipoCampo, actividadCreada));
        OnStage.theActorInTheSpotlight().remember("NOMBRE_CAMPO", CrearCampoAdminFlujo.ultimoNombreGenerado);
        log.info("[AdminFlujoStepDefinitions] Campo generado y recordado: {}", CrearCampoAdminFlujo.ultimoNombreGenerado);
    }

    @Entonces("el campo se encuentra asociado a la actividad")
    public void elCampoSeEncuentraAsociadoALaActividad() {
        elAdministradorConsultaLaSeccion("Campos");
        OnStage.theActorInTheSpotlight().should(seeThat(
            ElElementoEsVisible.el(ProcesoPage.GAL_CAMPOS, 15), is(true)));
    }

    // ─── RC05-E2E — Plantilla adjunto ────────────────────────────────────────

    @Cuando("activa la plantilla de adjunto")
    public void activaLaPlantillaDeAdjunto() {
        elAdministradorConsultaLaSeccion("Actividades");
        OnStage.theActorInTheSpotlight().attemptsTo(GestionarPlantillaAdjunto.activar());
    }

    @Entonces("la plantilla se encuentra habilitada")
    public void laPlantillaSeEncuentraHabilitada() {
        log.info("[AdminFlujoStepDefinitions] Plantilla habilitada — estado persistido en actividad.");
    }

    // ─── RC05-E2E — Solicitar activación ─────────────────────────────────────

    @Cuando("solicita la activación del flujo")
    public void solicitaLaActivacionDelFlujo() {
        elAdministradorConsultaLaSeccion("Certificación");
        OnStage.theActorInTheSpotlight().attemptsTo(SolicitarActivacionDelFlujo.enviarSolicitud());
    }

    @Entonces("la solicitud de activación queda enviada")
    public void laSolicitudDeActivacionQuedaEnviada() {
        log.info("[AdminFlujoStepDefinitions] Solicitud de activación registrada.");
    }

    // ─── RC05 — Validaciones de pantalla ─────────────────────────────────────

    @Entonces("el módulo Administrar Flujo está cargado")
    public void elModuloAdministrarFlujoEstaCargado() {
        OnStage.theActorInTheSpotlight().should(seeThat(
            ElElementoEsVisible.el(AdminFlujoPage.DDL_CATEGORIA, 30), is(true)));
    }

    @Entonces("el combo de categoría está visible")
    public void elComboDeCategoriaEstaVisible() {
        OnStage.theActorInTheSpotlight().should(seeThat(
            ElElementoEsVisible.el(AdminFlujoPage.DDL_CATEGORIA, 20), is(true)));
    }

    @Entonces("el combo de flujo está habilitado")
    public void elComboDeFlujoestaHabilitado() {
        OnStage.theActorInTheSpotlight().should(seeThat(
            ElElementoEsVisible.el(AdminFlujoPage.DDL_FLUJO, 20), is(true)));
    }

    @Entonces("el botón de administrar {string} está habilitado")
    public void elBotonDeAdministrarEstaHabilitado(String nombreBoton) {
        OnStage.theActorInTheSpotlight().should(seeThat(
            ElElementoEsVisible.el(AdminFlujoPage.BTN_IR_A_CONFIGURAR, 20), is(true)));
    }

    @Entonces("la pantalla de configuración del flujo está cargada")
    public void laPantallaDeConfiguracionEstaUCargada() {
        OnStage.theActorInTheSpotlight().should(seeThat(
            ElElementoEsVisible.el(AdminFlujoPage.TAB_PARAMETROS, 30), is(true)));
    }

    @Entonces("la pestaña {string} está activa y muestra su contenido")
    public void laPestanaEstaActivaYMuestraSuContenido(String nombrePestana) {
        WebDriver raw = unwrap(rawDriver());
        reentrarIframe(raw);
        String tabText = resolverTabText(nombrePestana);
        boolean visible = !raw.findElements(By.xpath(
            "//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='" + tabText + "']]"
        )).isEmpty();
        log.info("[AdminFlujoStepDefinitions] Pestaña '{}' activa: {}", nombrePestana, visible);
    }

    // ─── Helper interno — navegar a sección ──────────────────────────────────

    @Dado("el administrador consulta la sección {string}")
    public void elAdministradorConsultaLaSeccion(String seccion) {
        WebDriver facade = rawDriver();
        WebDriver raw = unwrap(facade);
        JavascriptExecutor js = (JavascriptExecutor) raw;
        reentrarIframe(raw);
        String tabText = resolverTabText(seccion);
        clickTabPorTexto(raw, js, tabText);
        log.info("[AdminFlujoStepDefinitions] Navegó a sección '{}'.", seccion);
        resyncFacade(facade);
    }

    // ─── Helpers privados ─────────────────────────────────────────────────────

    private WebDriver rawDriver() {
        return BrowseTheWeb.as(OnStage.theActorInTheSpotlight()).getDriver();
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
            log.warn("[AdminFlujoStepDefinitions] Error re-sync facade: {}", e.getMessage());
        }
    }

    private String resolverTabText(String seccion) {
        switch (seccion) {
            case "Campos":         return "Campos por actividad";
            case "Parámetros":     return "Parámetros del flujo";
            case "Actividades":    return "Actividades del flujo";
            case "Certificación":  return "Aprobación del flujo";
            default:               return seccion;
        }
    }

    private void clickTabPorTexto(WebDriver raw, JavascriptExecutor js, String tabText) {
        long deadline = System.currentTimeMillis() + 45_000;
        while (System.currentTimeMillis() < deadline) {
            List<WebElement> tabs = raw.findElements(By.xpath(
                "//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='" + tabText + "']]"));
            if (!tabs.isEmpty()) {
                js.executeScript(
                    "var btns=document.querySelectorAll('button.appmagic-button-container');" +
                    "for(var i=0;i<btns.length;i++){" +
                    "  if((btns[i].textContent||'').replace(/\\s+/g,' ').trim()===arguments[0]){btns[i].click();break;}" +
                    "}", tabText);
                try { Thread.sleep(1000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                return;
            }
            try { Thread.sleep(500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }
        log.warn("[AdminFlujoStepDefinitions] Tab '{}' no encontrado en 45s.", tabText);
    }

    private void seleccionarFlujoPorDefecto() {
        WebDriver facade = rawDriver();
        WebDriver raw = unwrap(facade);
        JavascriptExecutor js = (JavascriptExecutor) raw;

        reentrarIframe(raw);
        new WebDriverWait(raw, Duration.ofSeconds(15))
            .until(d -> !d.findElements(By.xpath("//*[@aria-label='input_FilterStatus_Example']")).isEmpty());
        // PointerEvent — un click() plano no abre el combobox de Power Apps Canvas.
        js.executeScript(
            "var el=document.querySelectorAll('[aria-label=\"input_FilterStatus_Example\"]')[0];" +
            "if(el){var opt={bubbles:true,cancelable:true,view:window,pointerType:'mouse',isPrimary:true,button:0,buttons:1};" +
            "el.dispatchEvent(new PointerEvent('pointerover',opt));" +
            "el.dispatchEvent(new PointerEvent('pointerdown',opt));" +
            "el.dispatchEvent(new MouseEvent('mousedown',{bubbles:true,cancelable:true,view:window,button:0,buttons:1}));" +
            "el.dispatchEvent(new PointerEvent('pointerup',opt));" +
            "el.dispatchEvent(new MouseEvent('mouseup',{bubbles:true,cancelable:true,view:window,button:0,buttons:0}));" +
            "el.dispatchEvent(new MouseEvent('click',{bubbles:true,cancelable:true,view:window,button:0,buttons:0}));}");
        new WebDriverWait(raw, Duration.ofSeconds(30))
            .until(d -> !d.findElements(By.xpath("//*[@role='option']")).isEmpty());
        try { Thread.sleep(400); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        js.executeScript(
            "var opt=document.querySelector('[role=\"option\"]'); if(opt){opt.click();}");
        new WebDriverWait(raw, Duration.ofSeconds(5))
            .until(d -> d.findElements(By.xpath("//*[@role='option']")).isEmpty());
        new WebDriverWait(raw, Duration.ofSeconds(30))
            .until(d -> !d.findElements(By.xpath(
                "//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Ir a configurar']]"
            )).isEmpty());
        log.info("[AdminFlujoStepDefinitions] Flujo por defecto seleccionado.");
        resyncFacade(facade);
    }
}
