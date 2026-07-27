package co.com.bancolombia.certificacion.genapp.runners.radicar;

import io.cucumber.junit.CucumberOptions;
import net.serenitybdd.cucumber.CucumberWithSerenity;
import org.junit.runner.RunWith;

@RunWith(CucumberWithSerenity.class)
@CucumberOptions(
    features = "src/test/resources/features/radicar/rc04_radicar_solicitud.feature",
    glue = "co.com.bancolombia.certificacion.genapp.stepdefinitions",
    snippets = CucumberOptions.SnippetType.CAMELCASE
)
public class Rc04RadicarSolicitudRunner {
}
