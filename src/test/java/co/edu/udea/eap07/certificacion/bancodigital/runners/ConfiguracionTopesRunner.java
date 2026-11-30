package co.edu.udea.eap07.certificacion.bancodigital.runners;

import io.cucumber.junit.CucumberOptions;
import net.serenitybdd.cucumber.CucumberWithSerenity;
import org.junit.runner.RunWith;

/**
 * Ejecución aislada de HU18. Los topes son globales: este runner debe usarse en una
 * ventana exclusiva y el escenario restaura los valores originales en su hook @After.
 */
@RunWith(CucumberWithSerenity.class)
@CucumberOptions(
        features = "src/test/resources/features/topes/hu18_transfer_limit_configuration.feature",
        glue = {
                "co.edu.udea.eap07.certificacion.bancodigital.hooks",
                "co.edu.udea.eap07.certificacion.bancodigital.stepdefinitions.topes"
        },
        snippets = CucumberOptions.SnippetType.CAMELCASE
)
public class ConfiguracionTopesRunner {
}
