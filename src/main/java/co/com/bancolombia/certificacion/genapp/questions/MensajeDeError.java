package co.com.bancolombia.certificacion.genapp.questions;

import co.com.bancolombia.certificacion.genapp.userinterfaces.LoginPage;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Question;
import net.serenitybdd.screenplay.questions.Text;
import net.serenitybdd.screenplay.waits.WaitUntil;
import net.serenitybdd.screenplay.matchers.WebElementStateMatchers;

/**
 * Question que retorna el texto del mensaje de error visible en pantalla.
 *
 * Uso:
 *   actor.should(seeThat(MensajeDeError.enPantalla(), containsString("credenciales")));
 */
public class MensajeDeError implements Question<String> {

    @Override
    public String answeredBy(Actor actor) {
        actor.attemptsTo(
                WaitUntil.the(LoginPage.ERROR_MESSAGE, WebElementStateMatchers.isVisible())
                        .forNoMoreThan(5).seconds()
        );
        return actor.asksFor(Text.of(LoginPage.ERROR_MESSAGE));
    }

    public static MensajeDeError enPantalla() {
        return new MensajeDeError();
    }
}
