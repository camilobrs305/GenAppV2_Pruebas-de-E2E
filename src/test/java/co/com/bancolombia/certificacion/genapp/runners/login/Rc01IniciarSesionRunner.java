package co.com.bancolombia.certificacion.genapp.runners.login;

import io.cucumber.junit.CucumberOptions;
import net.serenitybdd.cucumber.CucumberWithSerenity;
import org.junit.runner.RunWith;

@RunWith(CucumberWithSerenity.class)
@CucumberOptions(
    features = "src/test/resources/features/login/RC01_IniciarSesion.feature",
    glue = "co.com.bancolombia.certificacion.genapp.stepdefinitions",
    snippets = CucumberOptions.SnippetType.CAMELCASE
)
public class Rc01IniciarSesionRunner {
}
