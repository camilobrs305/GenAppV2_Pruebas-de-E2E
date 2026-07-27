package co.com.bancolombia.certificacion.genapp.stepdefinitions.login;

import co.com.bancolombia.certificacion.genapp.tasks.NavegaAlPortal;
import io.cucumber.java.es.Dado;
import net.serenitybdd.screenplay.actors.OnStage;

import static net.serenitybdd.screenplay.GivenWhenThen.seeThat;

public class LoginStepDefinitions {

    @Dado("el usuario {string} ingresa al Portal GenApps")
    public void elUsuarioIngresaAlPortalGenApps(String nombreActor) {
        OnStage.theActorCalled(nombreActor)
                .attemptsTo(NavegaAlPortal.genApps());
    }
}
