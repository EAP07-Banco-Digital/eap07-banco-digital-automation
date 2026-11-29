package co.edu.udea.eap07.certificacion.bancodigital.stepdefinitions.cuentas;

import co.edu.udea.eap07.certificacion.bancodigital.models.cuentas.SolicitudDeposito;
import co.edu.udea.eap07.certificacion.bancodigital.models.cuentas.SolicitudRetiro;
import co.edu.udea.eap07.certificacion.bancodigital.tasks.cuentas.FondearCuenta;
import co.edu.udea.eap07.certificacion.bancodigital.tasks.cuentas.RetirarFondos;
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
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.notNullValue;

/**
 * HU14 — Créditos y débitos sobre una cuenta propia activa.
 * saldoFinal = saldoInicial + montoDeposito y saldoFinal = saldoInicial - montoRetiro, en BigDecimal.
 * El saldo inicial se consulta siempre al backend; nunca se presupone.
 */
public class MovimientosCuentaStepDefinitions {
    private Actor cliente;
    private String numeroCuenta;
    private BigDecimal saldoInicial;
    private BigDecimal montoOperacion;
    private Response respuestaOperacion;

    @Given("I am a signed-in customer with an active account and a known current balance")
    public void soyUnClienteConCuentaActivaYSaldoConocido() {
        prepararCuentaActiva();
        this.saldoInicial = PreparacionCuentas.saldoActual(cliente, numeroCuenta);
    }

    @Given("I am a signed-in customer with an active account that has sufficient funds")
    public void soyUnClienteConCuentaActivaYFondosSuficientes() {
        prepararCuentaActiva();
        PreparacionCuentas.depositar(cliente, numeroCuenta, DatosCuentas.fondeoParaRetiro());
        this.saldoInicial = PreparacionCuentas.saldoActual(cliente, numeroCuenta);
        assertThat("La cuenta tiene fondos suficientes para el retiro",
                saldoInicial, greaterThanOrEqualTo(DatosCuentas.retiroValido().getMonto()));
    }

    @When("I deposit a valid amount into my account")
    public void depositoUnMontoValido() {
        SolicitudDeposito deposito = DatosCuentas.depositoValido();
        this.montoOperacion = deposito.getMonto();
        cliente.attemptsTo(FondearCuenta.en(numeroCuenta, deposito));
        this.respuestaOperacion = ultimaRespuesta(cliente);
    }

    @When("I withdraw a valid amount from my account")
    public void retiroUnMontoValido() {
        SolicitudRetiro retiro = DatosCuentas.retiroValido();
        this.montoOperacion = retiro.getMonto();
        cliente.attemptsTo(RetirarFondos.de(numeroCuenta, retiro));
        this.respuestaOperacion = ultimaRespuesta(cliente);
    }

    @Then("the deposit should be registered successfully")
    public void elDepositoQuedaRegistrado() {
        verificarOperacionExitosa(saldoInicial.add(montoOperacion));
    }

    @Then("the withdrawal should be registered successfully")
    public void elRetiroQuedaRegistrado() {
        verificarOperacionExitosa(saldoInicial.subtract(montoOperacion));
    }

    @And("my account balance should increase by exactly the deposited amount")
    public void miSaldoAumentaEnElMontoDepositado() {
        BigDecimal saldoFinal = PreparacionCuentas.saldoActual(cliente, numeroCuenta);
        assertThat("saldoFinal = saldoInicial + montoDeposito",
                saldoFinal, comparesEqualTo(saldoInicial.add(montoOperacion)));
    }

    @And("my account balance should decrease by exactly the withdrawn amount")
    public void miSaldoDisminuyeEnElMontoRetirado() {
        BigDecimal saldoFinal = PreparacionCuentas.saldoActual(cliente, numeroCuenta);
        assertThat("saldoFinal = saldoInicial - montoRetiro",
                saldoFinal, comparesEqualTo(saldoInicial.subtract(montoOperacion)));
        assertThat("El saldo no queda negativo", saldoFinal, greaterThanOrEqualTo(BigDecimal.ZERO));
    }

    private void prepararCuentaActiva() {
        this.cliente = OnStage.theActorCalled("Cliente");
        PreparacionCuentas.registrarYAutenticar(cliente);
        this.numeroCuenta = PreparacionCuentas
                .abrirCuentaActiva(cliente, DatosCuentas.aperturaAhorros()).path("numeroCuenta");
    }

    private void verificarOperacionExitosa(BigDecimal saldoNuevoEsperado) {
        assertThat(respuestaOperacion.statusCode(), equalTo(201));
        assertThat(respuestaOperacion.path("transaccionId"), notNullValue());
        assertThat("La operación afecta la cuenta indicada",
                respuestaOperacion.path("numeroCuenta"), equalTo(numeroCuenta));
        assertThat(respuestaOperacion.path("estado"), equalTo(DatosCuentas.ESTADO_TRANSACCION_EXITOSA));
        assertThat(respuestaOperacion.path("fechaHora"), notNullValue());
        assertThat("Monto procesado",
                ImportesRespuesta.importe(respuestaOperacion, "monto"), comparesEqualTo(montoOperacion));
        assertThat("Saldo nuevo informado por la operación",
                ImportesRespuesta.importe(respuestaOperacion, "saldoNuevo"), comparesEqualTo(saldoNuevoEsperado));
    }
}
