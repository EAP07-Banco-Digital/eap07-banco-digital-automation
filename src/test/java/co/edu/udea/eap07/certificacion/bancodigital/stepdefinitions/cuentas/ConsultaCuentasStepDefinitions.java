package co.edu.udea.eap07.certificacion.bancodigital.stepdefinitions.cuentas;

import co.edu.udea.eap07.certificacion.bancodigital.tasks.cuentas.ConsultarCuentas;
import co.edu.udea.eap07.certificacion.bancodigital.utils.datos.DatosCuentas;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.actors.OnStage;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static co.edu.udea.eap07.certificacion.bancodigital.stepdefinitions.cuentas.PreparacionCuentas.ultimaRespuesta;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;

/**
 * HU11 — Consulta de las cuentas del cliente autenticado.
 * Se preparan dos cuentas de tipos distintos (un cliente no puede tener dos activas del mismo tipo)
 * y una cuenta de un segundo cliente independiente para comprobar que no se filtra en el listado.
 */
public class ConsultaCuentasStepDefinitions {
    private Actor cliente;
    private Actor otroCliente;
    private String numeroCuentaAhorros;
    private String numeroCuentaCorriente;
    private String numeroCuentaAjena;
    private Response respuestaCuentas;

    @Given("I am a signed-in customer with an active savings account and an active checking account")
    public void soyUnClienteConCuentaDeAhorrosYCorrienteActivas() {
        this.cliente = OnStage.theActorCalled("Cliente");
        PreparacionCuentas.registrarYAutenticar(cliente);
        this.numeroCuentaAhorros = PreparacionCuentas
                .abrirCuentaActiva(cliente, DatosCuentas.aperturaAhorros()).path("numeroCuenta");
        this.numeroCuentaCorriente = PreparacionCuentas
                .abrirCuentaActiva(cliente, DatosCuentas.aperturaCorriente()).path("numeroCuenta");
        assertThat("Las dos cuentas preparadas son distintas",
                numeroCuentaAhorros.equals(numeroCuentaCorriente), equalTo(false));
    }

    @And("another customer also has an active account in the bank")
    public void otroClienteTieneUnaCuentaActiva() {
        this.otroCliente = OnStage.theActorCalled("OtroCliente");
        PreparacionCuentas.registrarYAutenticar(otroCliente);
        this.numeroCuentaAjena = PreparacionCuentas
                .abrirCuentaActiva(otroCliente, DatosCuentas.aperturaAhorros()).path("numeroCuenta");
    }

    @When("I request to view my accounts")
    public void solicitoConsultarMisCuentas() {
        cliente.attemptsTo(ConsultarCuentas.delClienteAutenticado());
        this.respuestaCuentas = ultimaRespuesta(cliente);
    }

    @Then("I should see exactly my savings and checking accounts as active")
    public void veoExactamenteMisCuentasActivas() {
        assertThat(respuestaCuentas.statusCode(), equalTo(200));
        List<Map<String, Object>> cuentas = respuestaCuentas.jsonPath().getList("$");
        assertThat("Cantidad de cuentas del cliente nuevo", cuentas, hasSize(2));
        assertThat(numerosDeCuenta(), containsInAnyOrder(numeroCuentaAhorros, numeroCuentaCorriente));

        Map<String, Map<String, Object>> porNumero = cuentas.stream()
                .collect(Collectors.toMap(cuenta -> (String) cuenta.get("numeroCuenta"), Function.identity()));
        verificarCuenta(porNumero.get(numeroCuentaAhorros), DatosCuentas.TIPO_AHORROS);
        verificarCuenta(porNumero.get(numeroCuentaCorriente), DatosCuentas.TIPO_CORRIENTE);
    }

    @And("I should not see accounts that belong to other customers")
    public void noVeoCuentasDeOtrosClientes() {
        assertThat("El listado no incluye la cuenta del otro cliente",
                numerosDeCuenta(), not(hasItem(numeroCuentaAjena)));
    }

    private List<String> numerosDeCuenta() {
        return respuestaCuentas.jsonPath().getList("numeroCuenta", String.class);
    }

    private static void verificarCuenta(Map<String, Object> cuenta, String tipoEsperado) {
        assertThat(cuenta, notNullValue());
        assertThat(cuenta.get("id"), notNullValue());
        assertThat(cuenta.get("tipoCuenta"), equalTo(tipoEsperado));
        assertThat(cuenta.get("estado"), equalTo(DatosCuentas.ESTADO_CUENTA_ACTIVA));
        assertThat(cuenta.get("fechaApertura"), notNullValue());
    }
}
