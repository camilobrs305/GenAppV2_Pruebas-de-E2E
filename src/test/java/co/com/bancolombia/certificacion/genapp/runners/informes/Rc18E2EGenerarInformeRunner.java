package co.com.bancolombia.certificacion.genapp.runners.informes;

import io.cucumber.junit.CucumberOptions;
import net.serenitybdd.cucumber.CucumberWithSerenity;
import org.junit.runner.RunWith;

@RunWith(CucumberWithSerenity.class)
@CucumberOptions(
    features = "src/test/resources/features/informes/rc18_e2e_generar_informe.feature",
    glue = "co.com.bancolombia.certificacion.genapp.stepdefinitions",
    tags = "@RC18-E2E",
    snippets = CucumberOptions.SnippetType.CAMELCASE
)
public class Rc18E2EGenerarInformeRunner {
}
