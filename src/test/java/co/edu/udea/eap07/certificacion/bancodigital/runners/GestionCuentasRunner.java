package co.edu.udea.eap07.certificacion.bancodigital.runners;

import io.cucumber.junit.CucumberOptions;
import net.serenitybdd.cucumber.CucumberWithSerenity;
import org.junit.runner.RunWith;

/** Ejecución consolidada de HU5, HU6, HU11 y HU14 (solo el dominio cuentas). */
@RunWith(CucumberWithSerenity.class)
@CucumberOptions(
        features = "src/test/resources/features/cuentas",
        glue = {
                "co.edu.udea.eap07.certificacion.bancodigital.hooks",
                "co.edu.udea.eap07.certificacion.bancodigital.stepdefinitions.cuentas"
        },
        snippets = CucumberOptions.SnippetType.CAMELCASE
)
public class GestionCuentasRunner {
}
