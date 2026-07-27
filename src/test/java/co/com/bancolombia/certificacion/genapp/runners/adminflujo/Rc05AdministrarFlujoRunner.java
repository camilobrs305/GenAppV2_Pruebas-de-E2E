package co.com.bancolombia.certificacion.genapp.runners.adminflujo;

import io.cucumber.junit.CucumberOptions;
import net.serenitybdd.cucumber.CucumberWithSerenity;
import org.junit.runner.RunWith;

@RunWith(CucumberWithSerenity.class)
@CucumberOptions(
    features = "src/test/resources/features/adminflujo/rc05_administrar_flujo.feature",
    glue = "co.com.bancolombia.certificacion.genapp.stepdefinitions",
    snippets = CucumberOptions.SnippetType.CAMELCASE
)
public class Rc05AdministrarFlujoRunner {
}
