package co.com.bancolombia.certificacion.genapp.stepdefinitions.portal;

import co.com.bancolombia.certificacion.genapp.interactions.CambiarAlIframe;
import co.com.bancolombia.certificacion.genapp.userinterfaces.PortalGenAppsPage;
import co.com.bancolombia.certificacion.genapp.questions.ElElementoEsVisible;
import co.com.bancolombia.certificacion.genapp.questions.LaUrl;
import co.com.bancolombia.certificacion.genapp.tasks.NavegaAlPortal;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import net.serenitybdd.screenplay.actors.OnStage;

import static net.serenitybdd.screenplay.GivenWhenThen.seeThat;
import static org.hamcrest.Matchers.*;

public class PortalGenAppsStepDefinitions {

    private static final String ACTOR = "Automatizador";
    private static final String IFRAME = "fullscreen-app-host";

    @Dado("el usuario ingresa al Portal GenApps")
    public void elUsuarioIngresaAlPortalGenApps() {
        OnStage.theActorCalled(ACTOR)
               .attemptsTo(NavegaAlPortal.genApps());
    }

    @Entonces("la URL contiene {string}")
    public void laUrlContiene(String fragmento) {
        OnStage.theActorInTheSpotlight()
               .should(seeThat(LaUrl.actual(), containsString(fragmento)));
    }

    @Entonces("el título {string} es visible en el portal")
    public void elTituloEsVisibleEnElPortal(String titulo) {
        OnStage.theActorInTheSpotlight().attemptsTo(CambiarAlIframe.con(IFRAME));
        OnStage.theActorInTheSpotlight().should(seeThat(
            ElElementoEsVisible.el(PortalGenAppsPage.TITULO_PORTAL.of(titulo), 45), is(true)));
        OnStage.theActorInTheSpotlight().attemptsTo(CambiarAlIframe.alContextoPrincipal());
    }

    @Entonces("el tile {string} es visible en el portal")
    public void elTileEsVisibleEnElPortal(String nombreTile) {
        OnStage.theActorInTheSpotlight().attemptsTo(CambiarAlIframe.con(IFRAME));
        OnStage.theActorInTheSpotlight()
               .should(seeThat(
                   ElElementoEsVisible.el(PortalGenAppsPage.TILE_MODULO.of(nombreTile), 45),
                   is(true)
               ));
        OnStage.theActorInTheSpotlight().attemptsTo(CambiarAlIframe.alContextoPrincipal());
    }

    @Entonces("el botón Navegar del módulo {string} es visible")
    public void elBotonNavegarDelModuloEsVisible(String nombreModulo) {
        OnStage.theActorInTheSpotlight().attemptsTo(CambiarAlIframe.con(IFRAME));
        OnStage.theActorInTheSpotlight()
               .should(seeThat(
                   ElElementoEsVisible.el(PortalGenAppsPage.BOTON_NAVEGAR_MODULO.of(nombreModulo), 45),
                   is(true)
               ));
        OnStage.theActorInTheSpotlight().attemptsTo(CambiarAlIframe.alContextoPrincipal());
    }
}
