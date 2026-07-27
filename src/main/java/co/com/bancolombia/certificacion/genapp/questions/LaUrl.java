package co.com.bancolombia.certificacion.genapp.questions;

import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Question;
import net.serenitybdd.screenplay.abilities.BrowseTheWeb;

/**
 * Question: retorna la URL actual del navegador.
 *
 * Uso:
 *   actor.should(seeThat(LaUrl.actual(), containsString("apps.powerapps.com")));
 */
public class LaUrl implements Question<String> {

    @Override
    public String answeredBy(Actor actor) {
        return BrowseTheWeb.as(actor).getDriver().getCurrentUrl();
    }

    public static LaUrl actual() {
        return new LaUrl();
    }
}
