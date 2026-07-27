package co.com.bancolombia.certificacion.genapp.tasks;

import co.com.bancolombia.certificacion.genapp.userinterfaces.LoginPage;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.actions.Click;
import net.serenitybdd.screenplay.actions.Enter;
import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.waits.WaitUntil;
import net.serenitybdd.screenplay.matchers.WebElementStateMatchers;
import net.serenitybdd.screenplay.questions.Visibility;

/**
 * Task de negocio: realiza el flujo completo de inicio de sesión.
 * Compone interacciones de bajo nivel — nunca accede directamente a Selenium.
 *
 * Uso:
 *   actor.attemptsTo(IniciarSesion.con(usuario, clave));
 */
public class IniciarSesion implements Task {

    private final String usuario;
    private final String clave;

    public IniciarSesion(String usuario, String clave) {
        this.usuario = usuario;
        this.clave   = clave;
    }

    @Override
    @Step("{0} inicia sesión con usuario '#usuario' en Microsoft SSO")
    public <T extends Actor> void performAs(T actor) {
        // Paso 1: ingresar email y hacer clic en Siguiente
        actor.attemptsTo(
            WaitUntil.the(LoginPage.USERNAME_FIELD, WebElementStateMatchers.isVisible())
                .forNoMoreThan(20).seconds(),
            Enter.theValue(usuario).into(LoginPage.USERNAME_FIELD),
            Click.on(LoginPage.NEXT_BUTTON)
        );
        // Paso 2: ingresar contraseña y hacer clic en Iniciar sesión
        actor.attemptsTo(
            WaitUntil.the(LoginPage.PASSWORD_FIELD, WebElementStateMatchers.isVisible())
                .forNoMoreThan(15).seconds(),
            Enter.theValue(clave).into(LoginPage.PASSWORD_FIELD),
            Click.on(LoginPage.LOGIN_BUTTON)
        );
        // Paso 3: manejar "¿Mantener la sesión iniciada?" si aparece (diálogo opcional)
        try {
            boolean visible = Visibility.of(LoginPage.STAY_SIGNED_IN_NO_BUTTON).answeredBy(actor);
            if (visible) {
                actor.attemptsTo(Click.on(LoginPage.STAY_SIGNED_IN_NO_BUTTON));
            }
        } catch (Exception ignored) {}
    }

    /** Factory con credenciales explícitas (tests negativos, datos de prueba específicos). */
    public static IniciarSesion con(String usuario, String clave) {
        return Tasks.instrumented(IniciarSesion.class, usuario, clave);
    }
}
