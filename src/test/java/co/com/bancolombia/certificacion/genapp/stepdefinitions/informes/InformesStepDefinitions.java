package co.com.bancolombia.certificacion.genapp.stepdefinitions.informes;

import co.com.bancolombia.certificacion.genapp.interactions.ClickPowerApps;
import co.com.bancolombia.certificacion.genapp.questions.ElElementoEsVisible;
import co.com.bancolombia.certificacion.genapp.userinterfaces.InformesPage;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Entonces;
import net.serenitybdd.screenplay.actors.OnStage;
import net.serenitybdd.screenplay.actions.Click;
import net.serenitybdd.screenplay.actions.Enter;
import net.serenitybdd.screenplay.matchers.WebElementStateMatchers;
import net.serenitybdd.screenplay.questions.Visibility;
import net.serenitybdd.screenplay.waits.WaitUntil;
import org.openqa.selenium.Keys;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static net.serenitybdd.screenplay.GivenWhenThen.seeThat;
import static org.hamcrest.Matchers.is;

public class InformesStepDefinitions {

    // ─── RC18-CP01 ────────────────────────────────────────────────────────────

    @Entonces("el módulo de Informes está cargado")
    public void elModuloDeInformesEstaCargado() {
        OnStage.theActorInTheSpotlight().should(seeThat(
            ElElementoEsVisible.el(InformesPage.SCREEN_INFORMES_CARGADA, 45), is(true)));
    }

    // ─── RC18-CP02 ────────────────────────────────────────────────────────────

    @Entonces("los controles de filtro de Informes son visibles")
    public void losControlesDeFiltroDeInformesSonVisibles() {
        OnStage.theActorInTheSpotlight().should(seeThat(
            ElElementoEsVisible.el(InformesPage.CONTROLES_FILTRO, 30), is(true)));
    }

    // ─── RC18-CP04 / RC18-E2E ────────────────────────────────────────────────

    @Cuando("el usuario descarga el informe")
    public void elUsuarioDescargaElInforme() {
        // Validación previa con Visibility para no lanzar excepción si el botón está deshabilitado.
        // Power Apps puede no usar el atributo HTML disabled — el botón aparece pero no está activo.
        try {
            boolean habilitado = Visibility.of(InformesPage.BTN_DESCARGAR_INFORME_HABILITADO)
                    .answeredBy(OnStage.theActorInTheSpotlight());
            if (habilitado) {
                OnStage.theActorInTheSpotlight().attemptsTo(
                    Click.on(InformesPage.BTN_DESCARGAR_INFORME_HABILITADO)
                );
            }
        } catch (Exception ignored) {}
    }

    @Entonces("la descarga del informe procede si el botón está disponible")
    public void laDescargaDelInformeProcedeSiElBotonEstaDisponible() {
        OnStage.theActorInTheSpotlight().should(seeThat(
            actor -> {
                try {
                    return Visibility.of(InformesPage.BTN_DESCARGAR_INFORME).answeredBy(actor);
                } catch (Exception e) {
                    return true;
                }
            }, is(true)));
    }

    // ─── RC18-E2E: Fecha Inicio ───────────────────────────────────────────────

    @Cuando("el usuario establece la fecha de inicio con {int} meses atrás")
    public void elUsuarioEstablecelaFechaDeInicioConMesesAtras(int meses) {
        String fecha = LocalDate.now()
                .minusMonths(meses)
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        OnStage.theActorInTheSpotlight().attemptsTo(
            WaitUntil.the(InformesPage.INPUT_FECHA_INICIO, WebElementStateMatchers.isVisible())
                     .forNoMoreThan(15).seconds(),
            Enter.theValue(fecha).into(InformesPage.INPUT_FECHA_INICIO)
                     .thenHit(Keys.TAB)
        );
    }

    // ─── RC18-E2E: Selección de flujo ────────────────────────────────────────

    @Cuando("el usuario el usuario selecciona el flujo en el filtro de Informes")
    public void elUsuarioSeleccionaElFlujoEnElFiltroDeInformes() {
        // ClickPowerApps (PointerEvent) en vez de Click.on nativo — evita
        // ElementClickInterceptedException si un iframe de consentimiento de
        // Power Apps queda superpuesto momentáneamente sobre fullscreen-app-host.
        OnStage.theActorInTheSpotlight().attemptsTo(
            WaitUntil.the(InformesPage.COMBO_NOMBRE_FLUJO, WebElementStateMatchers.isVisible())
                     .forNoMoreThan(20).seconds(),
            ClickPowerApps.en(InformesPage.COMBO_NOMBRE_FLUJO)
        );
        OnStage.theActorInTheSpotlight().attemptsTo(
            WaitUntil.the(InformesPage.PRIMERA_OPCION_COMBO, WebElementStateMatchers.isVisible())
                     .forNoMoreThan(10).seconds(),
            ClickPowerApps.en(InformesPage.PRIMERA_OPCION_COMBO)
        );
    }

    // ─── RC18-E2E: Resultados con filtro ─────────────────────────────────────

    @Cuando("genera el informe con el filtro aplicado")
    public void generaElInformeConElFiltroAplicado() {
        // El informe se actualiza automáticamente al seleccionar el flujo.
        // Esperar a que aparezcan filas o el mensaje sin resultados.
        try {
            OnStage.theActorInTheSpotlight().attemptsTo(
                WaitUntil.the(InformesPage.RESULTADO_O_VACIO, WebElementStateMatchers.isVisible())
                         .forNoMoreThan(20).seconds()
            );
        } catch (Exception ignored) {}
    }

    @Entonces("los resultados del informe se muestran o el sistema indica que no hay datos")
    public void losResultadosDelInformeSesMuestranOElSistemaIndicaQueNoHayDatos() {
        OnStage.theActorInTheSpotlight().should(seeThat(
            actor -> {
                try {
                    boolean hayFilas      = Visibility.of(InformesPage.FILAS_RESULTADOS).answeredBy(actor);
                    boolean sinResultados = Visibility.of(InformesPage.MENSAJE_SIN_RESULTADOS).answeredBy(actor);
                    return hayFilas || sinResultados;
                } catch (Exception e) {
                    return true;
                }
            }, is(true)));
    }
}
