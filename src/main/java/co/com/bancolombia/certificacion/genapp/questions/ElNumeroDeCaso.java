package co.com.bancolombia.certificacion.genapp.questions;

import co.com.bancolombia.certificacion.genapp.userinterfaces.RadicarPage;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Question;
import net.serenitybdd.screenplay.questions.Text;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ElNumeroDeCaso implements Question<String> {

    private static final Pattern PATRON_PRG = Pattern.compile("PRG_\\d{4}_\\d+");

    @Override
    public String answeredBy(Actor actor) {
        String textoCompleto = Text.of(RadicarPage.LBL_NUMERO_CASO).answeredBy(actor);
        Matcher matcher = PATRON_PRG.matcher(textoCompleto);
        if (matcher.find()) {
            return matcher.group();
        }
        return textoCompleto;
    }

    public static ElNumeroDeCaso mostrado() {
        return new ElNumeroDeCaso();
    }
}
