package co.com.bancolombia.certificacion.genapp.questions;

import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Question;
import net.serenitybdd.screenplay.questions.Visibility;
import net.serenitybdd.screenplay.targets.Target;
import net.serenitybdd.screenplay.waits.WaitUntil;
import net.serenitybdd.screenplay.matchers.WebElementStateMatchers;

/**
 * Question genérica: verifica visibilidad de cualquier Target en pantalla.
 *
 * Uso:
 *   actor.should(seeThat(ElElementoEsVisible.el(PortalGenAppsPage.TILE_MODULO.of("GenApp Radicar")), is(true)));
 */
public class ElElementoEsVisible implements Question<Boolean> {

    private final Target target;
    private final int timeoutSegundos;

    public ElElementoEsVisible(Target target, int timeoutSegundos) {
        this.target          = target;
        this.timeoutSegundos = timeoutSegundos;
    }

    @Override
    public Boolean answeredBy(Actor actor) {
        actor.attemptsTo(
                WaitUntil.the(target, WebElementStateMatchers.isVisible())
                        .forNoMoreThan(timeoutSegundos).seconds()
        );
        return actor.asksFor(Visibility.of(target));
    }

    /** Verifica visibilidad con timeout estándar de 10 segundos. */
    public static ElElementoEsVisible el(Target target) {
        return new ElElementoEsVisible(target, 10);
    }

    /** Verifica visibilidad con timeout personalizado. */
    public static ElElementoEsVisible el(Target target, int timeoutSegundos) {
        return new ElElementoEsVisible(target, timeoutSegundos);
    }
}
