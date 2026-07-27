package co.com.bancolombia.certificacion.genapp.runners.atender;

import io.cucumber.junit.CucumberOptions;
import net.serenitybdd.cucumber.CucumberWithSerenity;
import org.junit.runner.RunWith;

@RunWith(CucumberWithSerenity.class)
@CucumberOptions(
    features = "src/test/resources/features/atender/rc14_e2e_atender_solicitud.feature",
    glue = "co.com.bancolombia.certificacion.genapp.stepdefinitions",
    tags = "@RC14-E2E",
    snippets = CucumberOptions.SnippetType.CAMELCASE
)
public class Rc14E2EAtenderSolicitudRunner {
}
