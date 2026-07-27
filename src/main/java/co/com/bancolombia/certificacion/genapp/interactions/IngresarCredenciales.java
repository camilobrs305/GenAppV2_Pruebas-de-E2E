package co.com.bancolombia.certificacion.genapp.interactions;

import co.com.bancolombia.certificacion.genapp.userinterfaces.LoginPage;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Interaction;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.actions.Enter;
import net.serenitybdd.annotations.Step;

/**
 * Interacción de bajo nivel: escribe usuario y contraseña en los campos del formulario.
 * Es el nivel más granular de Screenplay — sólo interactúa directamente con el UI.
 * Compone la Task IniciarSesion.
 */
public class IngresarCredenciales implements Interaction {

    private final String usuario;
    private final String clave;

    public IngresarCredenciales(String usuario, String clave) {
        this.usuario = usuario;
        this.clave   = clave;
    }

    @Override
    @Step("{0} ingresa usuario '#usuario' y su contraseña")
    public <T extends Actor> void performAs(T actor) {
        actor.attemptsTo(
                Enter.theValue(usuario).into(LoginPage.USERNAME_FIELD),
                Enter.theValue(clave).into(LoginPage.PASSWORD_FIELD)
        );
    }

    public static IngresarCredenciales con(String usuario, String clave) {
        return Tasks.instrumented(IngresarCredenciales.class, usuario, clave);
    }
}
