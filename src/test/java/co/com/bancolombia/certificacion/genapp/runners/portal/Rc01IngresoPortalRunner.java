package co.com.bancolombia.certificacion.genapp.runners.portal;

import io.cucumber.junit.CucumberOptions;
import net.serenitybdd.cucumber.CucumberWithSerenity;
import org.junit.runner.RunWith;

@RunWith(CucumberWithSerenity.class)
@CucumberOptions(
    features = "src/test/resources/features/portal/RC01_IngresoPortalGenApps.feature",
    glue = "co.com.bancolombia.certificacion.genapp.stepdefinitions",
    snippets = CucumberOptions.SnippetType.CAMELCASE
)
public class Rc01IngresoPortalRunner {
}
