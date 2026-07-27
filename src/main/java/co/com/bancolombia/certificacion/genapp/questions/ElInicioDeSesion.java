package co.com.bancolombia.certificacion.genapp.questions;

import co.com.bancolombia.certificacion.genapp.userinterfaces.LoginPage;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Question;
import net.serenitybdd.screenplay.questions.Visibility;
import net.serenitybdd.screenplay.waits.WaitUntil;
import net.serenitybdd.screenplay.matchers.WebElementStateMatchers;

/**
 * Question que responde si el inicio de sesión fue exitoso.
 * Verifica la visibilidad del mensaje de bienvenida en el DOM.
 *
 * Uso:
 *   actor.should(seeThat(ElInicioDeSesion.fueExitoso(), is(true)));
 */
public class ElInicioDeSesion implements Question<Boolean> {

    @Override
    public Boolean answeredBy(Actor actor) {
        // Espera a que cargue el iframe de PowerApps (indica login exitoso)
        actor.attemptsTo(
                WaitUntil.the(LoginPage.WELCOME_MESSAGE, WebElementStateMatchers.isPresent())
                        .forNoMoreThan(30).seconds()
        );
        return actor.asksFor(Visibility.of(LoginPage.WELCOME_MESSAGE));
    }

    public static ElInicioDeSesion fueExitoso() {
        return new ElInicioDeSesion();
    }
}
