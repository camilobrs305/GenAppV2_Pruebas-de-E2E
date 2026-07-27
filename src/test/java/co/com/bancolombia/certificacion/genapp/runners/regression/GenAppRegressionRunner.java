package co.com.bancolombia.certificacion.genapp.runners.regression;

import io.cucumber.junit.CucumberOptions;
import net.serenitybdd.cucumber.CucumberWithSerenity;
import org.junit.runner.RunWith;

@RunWith(CucumberWithSerenity.class)
@CucumberOptions(
    features = "src/test/resources/features",
    glue = "co.com.bancolombia.certificacion.genapp.stepdefinitions",
    tags = "not @Ignore and not @Manual and not @Wip and not @Smoke",
    snippets = CucumberOptions.SnippetType.CAMELCASE
)
public class GenAppRegressionRunner {
}
