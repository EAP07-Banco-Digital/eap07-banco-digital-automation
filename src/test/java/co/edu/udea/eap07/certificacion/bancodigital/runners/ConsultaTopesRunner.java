package co.edu.udea.eap07.certificacion.bancodigital.runners;

import io.cucumber.junit.CucumberOptions;
import net.serenitybdd.cucumber.CucumberWithSerenity;
import org.junit.runner.RunWith;

/** Ejecución aislada de HU17 (consulta de topes aplicables al cliente). */
@RunWith(CucumberWithSerenity.class)
@CucumberOptions(
        features = "src/test/resources/features/topes/hu17_transfer_limit_consultation.feature",
        glue = {
                "co.edu.udea.eap07.certificacion.bancodigital.hooks",
                "co.edu.udea.eap07.certificacion.bancodigital.stepdefinitions.topes"
        },
        snippets = CucumberOptions.SnippetType.CAMELCASE
)
public class ConsultaTopesRunner {
}
