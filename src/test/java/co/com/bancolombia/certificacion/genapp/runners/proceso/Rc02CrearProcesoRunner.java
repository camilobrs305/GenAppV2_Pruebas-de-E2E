package co.com.bancolombia.certificacion.genapp.runners.proceso;

import io.cucumber.junit.CucumberOptions;
import net.serenitybdd.cucumber.CucumberWithSerenity;
import org.junit.runner.RunWith;

@RunWith(CucumberWithSerenity.class)
@CucumberOptions(
    features = "src/test/resources/features/proceso/rc02_crear_proceso.feature",
    glue = "co.com.bancolombia.certificacion.genapp.stepdefinitions",
    snippets = CucumberOptions.SnippetType.CAMELCASE
)
public class Rc02CrearProcesoRunner {
}
