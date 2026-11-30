
package co.edu.udea.eap07.certificacion.bancodigital.stepdefinitions.historial;

import co.edu.udea.eap07.certificacion.bancodigital.stepdefinitions.transferencias.PreparacionTransferencias;
import co.edu.udea.eap07.certificacion.bancodigital.tasks.historial.ConsultarHistorialTransacciones;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.And;
import io.restassured.response.Response;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.actors.OnStage;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.empty;

public class HistorialTransaccionesStepDefinitions {

    private Actor cliente;
    private String numeroCuenta;
    private BigDecimal montoDeposito;
    private Response respuestaHistorial;

    @Given("I am a signed-in customer with an account containing transactions")
    public void tengoUnaCuentaConTransacciones() {

        cliente = OnStage.theActorCalled("ClienteHistorial");

        PreparacionTransferencias.registrarYAutenticar(cliente);

        numeroCuenta =
                PreparacionTransferencias.abrirCuentaActiva(cliente);

        montoDeposito = new BigDecimal("250000.50");

        PreparacionTransferencias.depositar(
                cliente,
                numeroCuenta,
                montoDeposito
        );
    }

    @When("I consult my account transaction history without filters")
    public void consultoElHistorialSinFiltros() {

        cliente.attemptsTo(
                ConsultarHistorialTransacciones.deLaCuenta(numeroCuenta)
        );

        respuestaHistorial =
                PreparacionTransferencias.ultimaRespuesta(cliente);
    }

    @Then("the transaction history should be returned successfully")
    public void elHistorialDebeConsultarseCorrectamente() {

        assertThat(
                "La consulta debe responder HTTP 200",
                respuestaHistorial.statusCode(),
                equalTo(200)
        );

        assertThat(
                "Debe existir el campo content",
                respuestaHistorial.jsonPath().get("content"),
                not(empty())
        );

        assertThat(
                "Debe existir el total de elementos",
                respuestaHistorial.jsonPath().get("totalElements") != null,
                equalTo(true)
        );

        assertThat(
                "Debe existir la información de paginación",
                respuestaHistorial.jsonPath().get("pageable"),
                not(equalTo(null))
        );
    }




    @And("the history should contain the previously generated transactions")
    public void elHistorialDebeContenerLosMovimientosGenerados() {
        List<BigDecimal> montos = respuestaHistorial.jsonPath()
                .getList("content.monto", BigDecimal.class);

        boolean contieneDeposito = montos.stream()
                .anyMatch(monto -> monto.compareTo(montoDeposito) == 0);

        assertThat(
                "El historial debe contener el depósito realizado",
                contieneDeposito,
                equalTo(true)
        );
    }

}
