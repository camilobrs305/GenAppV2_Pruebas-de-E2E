package co.com.bancolombia.certificacion.genapp.runners.e2e;

import io.cucumber.junit.CucumberOptions;
import net.serenitybdd.cucumber.CucumberWithSerenity;
import org.junit.runner.RunWith;


@RunWith(CucumberWithSerenity.class)
@CucumberOptions(
    features = "src/test/resources/features",
    glue = "co.com.bancolombia.certificacion.genapp.stepdefinitions",
    tags = "@E2E",
    snippets = CucumberOptions.SnippetType.CAMELCASE
)
public class GenAppE2ERunner {
}
