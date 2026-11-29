package co.edu.udea.eap07.certificacion.bancodigital.stepdefinitions.cuentas;

import co.edu.udea.eap07.certificacion.bancodigital.models.cuentas.SolicitudDeposito;
import co.edu.udea.eap07.certificacion.bancodigital.tasks.cuentas.ConsultarSaldo;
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

import static co.edu.udea.eap07.certificacion.bancodigital.stepdefinitions.cuentas.PreparacionCuentas.ultimaRespuesta;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.comparesEqualTo;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

/**
 * HU6 — Consulta de saldo de una cuenta propia activa.
 * El saldo esperado se construye con el saldo informado en la apertura más un depósito conocido,
 * sin presuponer que la cuenta comienza en cero.
 */
public class ConsultaSaldoStepDefinitions {
    private Actor cliente;
    private String numeroCuenta;
    private Object clienteIdApertura;
    private BigDecimal saldoEsperado;
    private Response respuestaSaldo;

    @Given("I am a signed-in customer with an active account holding a known balance")
    public void soyUnClienteConCuentaActivaYSaldoConocido() {
        this.cliente = OnStage.theActorCalled("Cliente");
        PreparacionCuentas.registrarYAutenticar(cliente);

        Response apertura = PreparacionCuentas.abrirCuentaActiva(cliente, DatosCuentas.aperturaAhorros());
        this.numeroCuenta = apertura.path("numeroCuenta");
        this.clienteIdApertura = apertura.path("clienteId");
        BigDecimal saldoApertura = ImportesRespuesta.importe(apertura, "saldoDisponible");
        assertThat("Saldo informado en la apertura", saldoApertura, notNullValue());
        assertThat("Cliente asociado a la cuenta abierta", clienteIdApertura, notNullValue());

        SolicitudDeposito deposito = DatosCuentas.depositoValido();
        PreparacionCuentas.depositar(cliente, numeroCuenta, deposito);
        this.saldoEsperado = saldoApertura.add(deposito.getMonto());
    }

    @When("I request the balance of my account")
    public void solicitoElSaldoDeMiCuenta() {
        cliente.attemptsTo(ConsultarSaldo.deLaCuenta(numeroCuenta));
        this.respuestaSaldo = ultimaRespuesta(cliente);
    }

    @Then("I should see the available balance of my account")
    public void veoElSaldoDisponibleDeMiCuenta() {
        assertThat(respuestaSaldo.statusCode(), equalTo(200));
        assertThat("Saldo disponible = saldo de apertura + depósito",
                ImportesRespuesta.importe(respuestaSaldo, "saldoDisponible"), comparesEqualTo(saldoEsperado));
    }

    @And("the balance should correspond to my own active account")
    public void elSaldoCorrespondeAMiCuentaActiva() {
        assertThat(respuestaSaldo.path("numeroCuenta"), equalTo(numeroCuenta));
        assertThat(respuestaSaldo.path("tipoCuenta"), equalTo(DatosCuentas.TIPO_AHORROS));
        assertThat(respuestaSaldo.path("estado"), equalTo(DatosCuentas.ESTADO_CUENTA_ACTIVA));
        assertThat("La cuenta consultada pertenece al cliente autenticado",
                respuestaSaldo.path("clienteId"), equalTo(clienteIdApertura));
    }
}
