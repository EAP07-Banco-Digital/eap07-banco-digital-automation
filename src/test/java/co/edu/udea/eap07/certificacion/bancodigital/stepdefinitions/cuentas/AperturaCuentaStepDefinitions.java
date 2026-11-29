package co.edu.udea.eap07.certificacion.bancodigital.stepdefinitions.cuentas;

import co.edu.udea.eap07.certificacion.bancodigital.tasks.cuentas.AbrirCuenta;
import co.edu.udea.eap07.certificacion.bancodigital.tasks.cuentas.ConsultarCuentas;
import co.edu.udea.eap07.certificacion.bancodigital.utils.ClavesMemoria;
import co.edu.udea.eap07.certificacion.bancodigital.utils.ImportesRespuesta;
import co.edu.udea.eap07.certificacion.bancodigital.utils.datos.DatosCuentas;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.actors.OnStage;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static co.edu.udea.eap07.certificacion.bancodigital.stepdefinitions.cuentas.PreparacionCuentas.ultimaRespuesta;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.comparesEqualTo;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;

/**
 * HU5 — Apertura de cuentas: apertura exitosa y apertura duplicada del mismo tipo.
 */
public class AperturaCuentaStepDefinitions {
    private static final String ERROR_CUENTA_DUPLICADA = "ACCOUNT_TYPE_ALREADY_EXISTS";

    private Actor cliente;
    private String numeroCuentaOriginal;
    private Response respuestaApertura;

    @Given("I am a signed-in customer without a savings account")
    public void soyUnClienteAutenticadoSinCuentaDeAhorros() {
        this.cliente = OnStage.theActorCalled("Cliente");
        PreparacionCuentas.registrarYAutenticar(cliente);

        cliente.attemptsTo(ConsultarCuentas.delClienteAutenticado());
        Response cuentas = ultimaRespuesta(cliente);
        assertThat("Consulta de cuentas previa a la apertura", cuentas.statusCode(), equalTo(200));
        assertThat("El cliente nuevo no tiene cuentas de ahorros",
                cuentasActivasDelTipo(cuentas, DatosCuentas.TIPO_AHORROS), empty());
    }

    @Given("I am a signed-in customer who already has an active savings account")
    public void soyUnClienteAutenticadoConCuentaDeAhorrosActiva() {
        this.cliente = OnStage.theActorCalled("Cliente");
        PreparacionCuentas.registrarYAutenticar(cliente);
        Response apertura = PreparacionCuentas.abrirCuentaActiva(cliente, DatosCuentas.aperturaAhorros());
        this.numeroCuentaOriginal = apertura.path("numeroCuenta");
    }

    @When("I request to open a savings account")
    public void solicitoAbrirUnaCuentaDeAhorros() {
        cliente.attemptsTo(AbrirCuenta.conDatos(DatosCuentas.aperturaAhorros()));
        this.respuestaApertura = ultimaRespuesta(cliente);
    }

    @When("I request to open another savings account")
    public void solicitoAbrirOtraCuentaDeAhorros() {
        cliente.attemptsTo(AbrirCuenta.conDatos(DatosCuentas.aperturaAhorros()));
        this.respuestaApertura = ultimaRespuesta(cliente);
    }

    @Then("my savings account should be opened as active with a zero balance")
    public void miCuentaDeAhorrosQuedaActivaConSaldoCero() {
        assertThat(respuestaApertura.statusCode(), equalTo(201));
        String numeroCuenta = respuestaApertura.path("numeroCuenta");
        assertThat("Número de cuenta asignado", numeroCuenta != null && !numeroCuenta.isBlank(), equalTo(true));
        assertThat(respuestaApertura.path("id"), notNullValue());
        assertThat(respuestaApertura.path("clienteId"), notNullValue());
        assertThat(respuestaApertura.path("tipoCuenta"), equalTo(DatosCuentas.TIPO_AHORROS));
        assertThat(respuestaApertura.path("estado"), equalTo(DatosCuentas.ESTADO_CUENTA_ACTIVA));
        assertThat(respuestaApertura.path("fechaApertura"), notNullValue());
        assertThat("Saldo inicial de la cuenta nueva",
                ImportesRespuesta.importe(respuestaApertura, "saldoDisponible"), comparesEqualTo(BigDecimal.ZERO));
        assertThat("La Task recuerda la cuenta abierta",
                cliente.recall(ClavesMemoria.NUMERO_CUENTA), equalTo(numeroCuenta));
    }

    @And("the new savings account should appear among my accounts")
    public void laNuevaCuentaApareceEntreMisCuentas() {
        String numeroCuenta = respuestaApertura.path("numeroCuenta");
        cliente.attemptsTo(ConsultarCuentas.delClienteAutenticado());
        Response cuentas = ultimaRespuesta(cliente);

        assertThat(cuentas.statusCode(), equalTo(200));
        List<Map<String, Object>> ahorrosActivas = cuentasActivasDelTipo(cuentas, DatosCuentas.TIPO_AHORROS);
        assertThat(ahorrosActivas, hasSize(1));
        assertThat(ahorrosActivas.get(0).get("numeroCuenta"), equalTo(numeroCuenta));
        assertThat(ahorrosActivas.get(0).get("id"), equalTo(respuestaApertura.path("id")));
    }

    @Then("my account opening request should be rejected as a duplicate")
    public void miAperturaEsRechazadaPorDuplicada() {
        assertThat(respuestaApertura.statusCode(), equalTo(409));
        assertThat(respuestaApertura.path("errorCode"), equalTo(ERROR_CUENTA_DUPLICADA));
        assertThat("El rechazo no asigna un número de cuenta",
                respuestaApertura.path("numeroCuenta"), nullValue());
        assertThat("Una apertura fallida conserva la cuenta original en memoria",
                cliente.recall(ClavesMemoria.NUMERO_CUENTA), equalTo(numeroCuentaOriginal));
    }

    @And("I should see the duplicate account message {string}")
    public void veoElMensajeDeCuentaDuplicada(String mensaje) {
        assertThat(respuestaApertura.path("message"), equalTo(mensaje));
    }

    @And("I should still have only my original active savings account")
    public void conservoSoloMiCuentaDeAhorrosOriginal() {
        cliente.attemptsTo(ConsultarCuentas.delClienteAutenticado());
        Response cuentas = ultimaRespuesta(cliente);

        assertThat(cuentas.statusCode(), equalTo(200));
        List<Map<String, Object>> ahorrosActivas = cuentasActivasDelTipo(cuentas, DatosCuentas.TIPO_AHORROS);
        assertThat("No se creó una segunda cuenta de ahorros activa", ahorrosActivas, hasSize(1));
        assertThat(ahorrosActivas.get(0).get("numeroCuenta"), equalTo(numeroCuentaOriginal));
    }

    private static List<Map<String, Object>> cuentasActivasDelTipo(Response cuentas, String tipoCuenta) {
        List<Map<String, Object>> todas = cuentas.jsonPath().getList("$");
        return todas.stream()
                .filter(cuenta -> tipoCuenta.equals(cuenta.get("tipoCuenta")))
                .filter(cuenta -> DatosCuentas.ESTADO_CUENTA_ACTIVA.equals(cuenta.get("estado")))
                .toList();
    }
}
