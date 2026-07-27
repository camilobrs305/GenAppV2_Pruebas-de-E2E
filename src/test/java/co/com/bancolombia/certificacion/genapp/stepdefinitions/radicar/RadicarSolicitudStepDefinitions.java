package co.com.bancolombia.certificacion.genapp.stepdefinitions.radicar;

import co.com.bancolombia.certificacion.genapp.interactions.ClickPowerApps;
import co.com.bancolombia.certificacion.genapp.questions.ElElementoEsVisible;
import co.com.bancolombia.certificacion.genapp.questions.ElNumeroDeCaso;
import co.com.bancolombia.certificacion.genapp.tasks.radicar.AdjuntarSoportesDeLaSolicitud;
import co.com.bancolombia.certificacion.genapp.tasks.radicar.DiligenciarFormularioDeRadicacion;
import co.com.bancolombia.certificacion.genapp.userinterfaces.RadicarPage;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Entonces;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.actors.OnStage;
import net.serenitybdd.screenplay.abilities.BrowseTheWeb;
import net.serenitybdd.screenplay.matchers.WebElementStateMatchers;
import net.serenitybdd.screenplay.questions.Text;
import net.serenitybdd.screenplay.waits.WaitUntil;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Year;

import static net.serenitybdd.screenplay.GivenWhenThen.seeThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;

public class RadicarSolicitudStepDefinitions {

    private static final Logger log = LoggerFactory.getLogger(RadicarSolicitudStepDefinitions.class);

    // ─── Compartido RC04 Background ──────────────────────────────────────────

    @Cuando("el usuario selecciona la categoría en el módulo Radicar")
    public void elUsuarioSeleccionaLaCategoriaEnElModuloRadicar() {
        Actor actor = OnStage.theActorInTheSpotlight();
        if (elementoVisible(actor, "(//*[@aria-label='input_FilterStatus_Example'])[1]", 20)) {
            actor.attemptsTo(ClickPowerApps.en(RadicarPage.DDL_CATEGORIA_RADICAR));
            log.info("[Radicar] Clic en combo Categoría.");
            var opcionTarget = net.serenitybdd.screenplay.targets.Target.the("primera opción categoría")
                .locatedBy("(//*[@role='option'])[1]");
            actor.attemptsTo(
                WaitUntil.the(opcionTarget, WebElementStateMatchers.isVisible())
                    .forNoMoreThan(15).seconds()
            );
            actor.attemptsTo(ClickPowerApps.en(opcionTarget));
            log.info("[Radicar] Primera categoría seleccionada.");
        } else {
            log.info("[Radicar] Combo Categoría no visible — ya seleccionada en sesión.");
        }
    }

    @Cuando("el usuario selecciona el flujo en el módulo Radicar")
    public void elUsuarioSeleccionaElFlujoEnElModuloRadicar() {
        Actor actor = OnStage.theActorInTheSpotlight();
        String xpathFlujo = null;
        if (elementoVisible(actor, "(//*[@aria-label='input_FilterStatus_Example'])[2]", 5)) {
            xpathFlujo = "(//*[@aria-label='input_FilterStatus_Example'])[2]";
            log.info("[Radicar] Combo Flujo detectado en índice [2].");
        } else if (elementoVisible(actor, "(//*[@aria-label='input_FilterStatus_Example'])[1]", 15)) {
            xpathFlujo = "(//*[@aria-label='input_FilterStatus_Example'])[1]";
            log.info("[Radicar] Combo Flujo detectado en índice [1] (único combo tras renderizar Categoría).");
        }

        if (xpathFlujo != null) {
            var flujoTarget = net.serenitybdd.screenplay.targets.Target.the("combo Flujo Radicar")
                .locatedBy(xpathFlujo);
            actor.attemptsTo(ClickPowerApps.en(flujoTarget));
            log.info("[Radicar] Clic en combo Flujo.");
            var opcionTarget = net.serenitybdd.screenplay.targets.Target.the("primera opción flujo")
                .locatedBy("(//*[@role='option'])[1]");
            actor.attemptsTo(
                WaitUntil.the(opcionTarget, WebElementStateMatchers.isVisible())
                    .forNoMoreThan(15).seconds()
            );
            actor.attemptsTo(ClickPowerApps.en(opcionTarget));
            log.info("[Radicar] Primer flujo seleccionado.");
        } else {
            log.warn("[Radicar] Combo Flujo no encontrado — el botón 'Ir a Radicar' permanecerá inactivo.");
        }
    }

    @Cuando("el usuario inicia el proceso de radicación")
    public void elUsuarioIniciaElProcesoDeRadicacion() {
        Actor actor = OnStage.theActorInTheSpotlight();
        if (elementoVisible(actor, "//textarea[@aria-label='GenApp']", 5)) {
            log.info("[Radicar] Formulario ya cargado — 'Ir a Radicar' omitido.");
            return;
        }
        WebDriver driver = BrowseTheWeb.as(actor).getDriver();
        long deadline = System.currentTimeMillis() + 30_000L;
        boolean habilitado = false;
        while (System.currentTimeMillis() < deadline) {
            try {
                var btns = driver.findElements(By.xpath("//button[contains(normalize-space(.),'Ir a Radicar')]"));
                if (!btns.isEmpty()) {
                    String disabled = btns.get(0).getAttribute("disabled");
                    String ariaDisabled = btns.get(0).getAttribute("aria-disabled");
                    if (disabled == null && !"true".equals(ariaDisabled)) {
                        habilitado = true;
                        break;
                    }
                }
            } catch (Exception ignored) {}
            try { Thread.sleep(500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }
        if (habilitado) {
            actor.attemptsTo(ClickPowerApps.en(RadicarPage.BTN_IR_A_RADICAR));
            log.info("[Radicar] Clic en 'Ir a Radicar' (botón habilitado).");
        } else {
            throw new IllegalStateException("[Radicar] 'Ir a Radicar' no se habilitó en 30s — verificar que Categoría y Flujo estén seleccionados.");
        }
    }

    // ─── Compartido RC04 E2E ─────────────────────────────────────────────────

    @Cuando("el usuario envía la solicitud")
    public void elUsuarioEnviaLaSolicitud() {
        Actor actor = OnStage.theActorInTheSpotlight();
        actor.attemptsTo(
            WaitUntil.the(RadicarPage.BTN_ENVIAR_SOLICITUD, WebElementStateMatchers.isVisible())
                     .forNoMoreThan(30).seconds()
        );
        actor.attemptsTo(ClickPowerApps.en(RadicarPage.BTN_ENVIAR_SOLICITUD));
    }

    @Cuando("el usuario confirma la creación de la solicitud")
    public void elUsuarioConfirmaLaCreacionDeLaSolicitud() {
        Actor actor = OnStage.theActorInTheSpotlight();
        actor.attemptsTo(
            WaitUntil.the(RadicarPage.BTN_CONFIRMAR, WebElementStateMatchers.isVisible())
                     .forNoMoreThan(20).seconds()
        );
        actor.attemptsTo(ClickPowerApps.en(RadicarPage.BTN_CONFIRMAR));
    }

    @Entonces("el popup de éxito muestra el número de caso generado con formato {string}")
    public void elPopupDeExitoMuestraElNumeroDeCasoGeneradoConFormato(String formato) {
        Actor actor = OnStage.theActorInTheSpotlight();
        boolean popupVisible;
        try {
            popupVisible = ElElementoEsVisible.el(RadicarPage.POPUP_EXITO, 30).answeredBy(actor);
        } catch (Exception e) {
            log.error("[Radicar] Error esperando popup de éxito: {}", e.getMessage());
            popupVisible = false;
        }
        if (!popupVisible) {
            try {
                WebDriver driver = BrowseTheWeb.as(actor).getDriver();
                String innerText = (String) ((org.openqa.selenium.JavascriptExecutor) driver)
                    .executeScript("return (document.body && document.body.innerText || '').replace(/\\s+/g,' ').trim().substring(0,800)");
                log.error("[Radicar] POPUP_EXITO no encontrado. innerText actual (800 chars): {}", innerText);
            } catch (Exception ex) {
                log.error("[Radicar] No se pudo leer innerText para diagnóstico: {}", ex.getMessage());
            }
        }
        final boolean resultado = popupVisible;
        actor.should(seeThat(a -> resultado, is(true)));
    }

    @Entonces("el número de caso tiene el año actual")
    public void elNumeroDeCasoTieneElAnioActual() {
        int anioActual = Year.now().getValue();
        OnStage.theActorInTheSpotlight().should(seeThat(
            Text.of(RadicarPage.LBL_NUMERO_CASO),
            containsString(String.valueOf(anioActual))));
    }

    // ─── RC04-E2E ────────────────────────────────────────────────────────────

    @Cuando("el usuario diligencia todos los campos obligatorios del formulario con el usuario de atención {string}")
    public void elUsuarioDiligenciaTodosLosCamposObligatoriosDelFormulario(String usuarioAtencion) {
        OnStage.theActorInTheSpotlight().attemptsTo(
            DiligenciarFormularioDeRadicacion.conDatosAleatoriosY(usuarioAtencion)
        );
    }

    @Cuando("adjunta los soportes requeridos para la radicación")
    public void adjuntaLosSoportesRequeridosParaLaRadicacion() {
        OnStage.theActorInTheSpotlight().attemptsTo(
            AdjuntarSoportesDeLaSolicitud.conArchivoPermitido()
        );
    }

    @Entonces("el número de caso queda almacenado para su posterior consulta")
    public void elNumeroDeCasoQuedaAlmacenadoParaSuPosteriorConsulta() {
        Actor actor = OnStage.theActorInTheSpotlight();
        String numeroCaso = ElNumeroDeCaso.mostrado().answeredBy(actor);
        actor.remember("NUMERO_CASO", numeroCaso);
    }

    // ─── Helper interno ───────────────────────────────────────────────────────

    private boolean elementoVisible(Actor actor, String xpath, int segundos) {
        try {
            WebDriver driver = BrowseTheWeb.as(actor).getDriver();
            long deadline = System.currentTimeMillis() + (segundos * 1000L);
            while (System.currentTimeMillis() < deadline) {
                if (!driver.findElements(By.xpath(xpath)).isEmpty()
                        && driver.findElement(By.xpath(xpath)).isDisplayed()) {
                    return true;
                }
                try { Thread.sleep(500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }
}
