
package co.edu.udea.eap07.certificacion.bancodigital.stepdefinitions.transferencias;

import co.edu.udea.eap07.certificacion.bancodigital.models.transferencias.SolicitudTransferencia;
import co.edu.udea.eap07.certificacion.bancodigital.tasks.transferencias.TransferirFondos;
import co.edu.udea.eap07.certificacion.bancodigital.utils.ImportesRespuesta;
import co.edu.udea.eap07.certificacion.bancodigital.utils.datos.DatosTransferencias;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.actors.OnStage;

import java.math.BigDecimal;

import static co.edu.udea.eap07.certificacion.bancodigital.stepdefinitions.transferencias.PreparacionTransferencias.ultimaRespuesta;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.comparesEqualTo;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class TransferenciasStepDefinitions {

    private Actor clienteOrigen;
    private Actor clienteDestino;

    private String numeroCuentaOrigen;
    private String numeroCuentaDestino;

    private BigDecimal saldoInicialOrigen;
    private BigDecimal saldoInicialDestino;
    private BigDecimal montoTransferencia;

    private Response respuestaTransferencia;


    // ESCENARIO 1: TRANSFERENCIA EXITOSA
    @Given("I have two customers with active bank accounts")
    public void tengoDosClientesConCuentasActivas() {

        clienteOrigen = OnStage.theActorCalled("ClienteOrigen");
        PreparacionTransferencias.registrarYAutenticar(clienteOrigen);

        numeroCuentaOrigen =
                PreparacionTransferencias.abrirCuentaActiva(clienteOrigen);

        clienteDestino = OnStage.theActorCalled("ClienteDestino");
        PreparacionTransferencias.registrarYAutenticar(clienteDestino);

        numeroCuentaDestino =
                PreparacionTransferencias.abrirCuentaActiva(clienteDestino);
    }

    @And("the source account has sufficient funds")
    public void laCuentaOrigenTieneFondosSuficientes() {

        PreparacionTransferencias.depositar(
                clienteOrigen,
                numeroCuentaOrigen,
                new BigDecimal("250000.00")
        );

        saldoInicialOrigen = PreparacionTransferencias.saldoActual(
                clienteOrigen,
                numeroCuentaOrigen
        );

        saldoInicialDestino = PreparacionTransferencias.saldoActual(
                clienteDestino,
                numeroCuentaDestino
        );

        montoTransferencia = new BigDecimal("100000.00");

        assertThat(
                "La cuenta origen tiene fondos suficientes",
                saldoInicialOrigen.compareTo(montoTransferencia) >= 0,
                equalTo(true)
        );
    }

    @When("I transfer a valid amount to the destination account")
    public void realizoUnaTransferenciaValida() {

        SolicitudTransferencia solicitud =
                DatosTransferencias.transferenciaValida(
                        numeroCuentaOrigen,
                        numeroCuentaDestino
                );

        clienteOrigen.attemptsTo(
                TransferirFondos.conDatos(solicitud)
        );

        respuestaTransferencia = ultimaRespuesta(clienteOrigen);
    }

    @Then("the transfer should be registered successfully")
    public void laTransferenciaDebeRegistrarseCorrectamente() {

        assertThat(
                "La transferencia debe responder HTTP 201",
                respuestaTransferencia.statusCode(),
                equalTo(201)
        );

        assertThat(
                respuestaTransferencia.path("transaccionId"),
                notNullValue()
        );

        assertThat(
                respuestaTransferencia.path("numeroCuentaOrigen"),
                equalTo(numeroCuentaOrigen)
        );

        assertThat(
                respuestaTransferencia.path("numeroCuentaDestino"),
                equalTo(numeroCuentaDestino)
        );

        assertThat(
                ImportesRespuesta.importe(respuestaTransferencia, "monto"),
                comparesEqualTo(montoTransferencia)
        );

        assertThat(
                respuestaTransferencia.path("estado"),
                notNullValue()
        );

        assertThat(
                respuestaTransferencia.path("fechaHora"),
                notNullValue()
        );
    }

    @And("both account balances should be updated correctly")
    public void ambosSaldosDebenActualizarseCorrectamente() {

        BigDecimal saldoFinalOrigen =
                PreparacionTransferencias.saldoActual(
                        clienteOrigen,
                        numeroCuentaOrigen
                );

        BigDecimal saldoFinalDestino =
                PreparacionTransferencias.saldoActual(
                        clienteDestino,
                        numeroCuentaDestino
                );

        assertThat(
                "El saldo de origen debe disminuir",
                saldoFinalOrigen,
                comparesEqualTo(
                        saldoInicialOrigen.subtract(montoTransferencia)
                )
        );

        assertThat(
                "El saldo de destino debe aumentar",
                saldoFinalDestino,
                comparesEqualTo(
                        saldoInicialDestino.add(montoTransferencia)
                )
        );
    }


    // ESCENARIO 2: SALDO INSUFICIENTE
    @Given("I am a signed-in customer with an account balance lower than the transfer amount")
    public void tengoUnaCuentaConSaldoInsuficiente() {

        clienteOrigen = OnStage.theActorCalled("ClienteOrigen");
        PreparacionTransferencias.registrarYAutenticar(clienteOrigen);

        numeroCuentaOrigen =
                PreparacionTransferencias.abrirCuentaActiva(clienteOrigen);

        clienteDestino = OnStage.theActorCalled("ClienteDestino");
        PreparacionTransferencias.registrarYAutenticar(clienteDestino);

        numeroCuentaDestino =
                PreparacionTransferencias.abrirCuentaActiva(clienteDestino);

        PreparacionTransferencias.depositar(
                clienteOrigen,
                numeroCuentaOrigen,
                new BigDecimal("50000.00")
        );

        saldoInicialOrigen = PreparacionTransferencias.saldoActual(
                clienteOrigen,
                numeroCuentaOrigen
        );

        saldoInicialDestino = PreparacionTransferencias.saldoActual(
                clienteDestino,
                numeroCuentaDestino
        );

        // Se solicita un peso más que el saldo disponible.
        montoTransferencia = saldoInicialOrigen.add(
                new BigDecimal("1.00")
        );
    }

    @When("I attempt to transfer more money than my available balance")
    public void intentoTransferirMasDineroDelDisponible() {

        SolicitudTransferencia solicitud =
                DatosTransferencias.transferenciaConMonto(
                        numeroCuentaOrigen,
                        numeroCuentaDestino,
                        montoTransferencia
                );

        clienteOrigen.attemptsTo(
                TransferirFondos.conDatos(solicitud)
        );

        respuestaTransferencia = ultimaRespuesta(clienteOrigen);
    }

    @Then("the transfer should be rejected")
    public void laTransferenciaDebeSerRechazada() {

        assertThat(
                "El backend debe rechazar la transferencia por datos inválidos",
                respuestaTransferencia.statusCode(),
                equalTo(400)
        );
    }

    @And("the account balances should remain unchanged")
    public void losSaldosDebenPermanecerIguales() {

        BigDecimal saldoFinalOrigen =
                PreparacionTransferencias.saldoActual(
                        clienteOrigen,
                        numeroCuentaOrigen
                );

        BigDecimal saldoFinalDestino =
                PreparacionTransferencias.saldoActual(
                        clienteDestino,
                        numeroCuentaDestino
                );

        assertThat(
                "El saldo de origen no debe cambiar",
                saldoFinalOrigen,
                comparesEqualTo(saldoInicialOrigen)
        );

        assertThat(
                "El saldo de destino no debe cambiar",
                saldoFinalDestino,
                comparesEqualTo(saldoInicialDestino)
        );
    }


    // ESCENARIO 3: CUENTA DE OTRO USUARIO
    @Given("I am a signed-in customer and another customer owns a funded account")
    public void soyUnClienteYOtroClienteTieneUnaCuentaConFondos() {

        // Usuario A: será quien intente realizar la transferencia.
        clienteOrigen = OnStage.theActorCalled("ClienteA");
        PreparacionTransferencias.registrarYAutenticar(clienteOrigen);

        numeroCuentaDestino =
                PreparacionTransferencias.abrirCuentaActiva(clienteOrigen);

        // Usuario B: es el verdadero propietario de la cuenta origen.
        clienteDestino = OnStage.theActorCalled("ClienteB");
        PreparacionTransferencias.registrarYAutenticar(clienteDestino);

        numeroCuentaOrigen =
                PreparacionTransferencias.abrirCuentaActiva(clienteDestino);

        PreparacionTransferencias.depositar(
                clienteDestino,
                numeroCuentaOrigen,
                new BigDecimal("200000.00")
        );

        saldoInicialOrigen = PreparacionTransferencias.saldoActual(
                clienteDestino,
                numeroCuentaOrigen
        );

        saldoInicialDestino = PreparacionTransferencias.saldoActual(
                clienteOrigen,
                numeroCuentaDestino
        );
    }

    @When("I attempt to transfer money using the other customer's source account")
    public void intentoTransferirDesdeLaCuentaDeOtroCliente() {

        SolicitudTransferencia solicitud =
                DatosTransferencias.transferenciaConMonto(
                        numeroCuentaOrigen,
                        numeroCuentaDestino,
                        new BigDecimal("50000.00")
                );

        // La petición se realiza con el token del usuario A.
        clienteOrigen.attemptsTo(
                TransferirFondos.conDatos(solicitud)
        );

        respuestaTransferencia = ultimaRespuesta(clienteOrigen);
    }

    @Then("the transfer should be rejected due to insufficient authorization")
    public void laTransferenciaDebeRechazarsePorAutorizacion() {

        assertThat(
                "El backend debe impedir el uso de una cuenta ajena",
                respuestaTransferencia.statusCode(),
                equalTo(403)
        );
    }

    @And("no transfer should be registered")
    public void noDebeRegistrarseLaTransferencia() {

        BigDecimal saldoFinalOrigen =
                PreparacionTransferencias.saldoActual(
                        clienteDestino,
                        numeroCuentaOrigen
                );

        BigDecimal saldoFinalDestino =
                PreparacionTransferencias.saldoActual(
                        clienteOrigen,
                        numeroCuentaDestino
                );

        assertThat(
                "La cuenta del otro usuario debe conservar su saldo",
                saldoFinalOrigen,
                comparesEqualTo(saldoInicialOrigen)
        );

        assertThat(
                "La cuenta destino debe conservar su saldo",
                saldoFinalDestino,
                comparesEqualTo(saldoInicialDestino)
        );
    }
}
