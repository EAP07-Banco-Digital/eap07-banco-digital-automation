package co.edu.udea.eap07.certificacion.bancodigital.stepdefinitions.cuentas;

import co.edu.udea.eap07.certificacion.bancodigital.models.autenticacion.SolicitudInicioSesion;
import co.edu.udea.eap07.certificacion.bancodigital.models.autenticacion.SolicitudRegistro;
import co.edu.udea.eap07.certificacion.bancodigital.models.cuentas.SolicitudAperturaCuenta;
import co.edu.udea.eap07.certificacion.bancodigital.models.cuentas.SolicitudDeposito;
import co.edu.udea.eap07.certificacion.bancodigital.tasks.autenticacion.IniciarSesion;
import co.edu.udea.eap07.certificacion.bancodigital.tasks.autenticacion.RegistrarUsuario;
import co.edu.udea.eap07.certificacion.bancodigital.tasks.cuentas.AbrirCuenta;
import co.edu.udea.eap07.certificacion.bancodigital.tasks.cuentas.ConsultarSaldo;
import co.edu.udea.eap07.certificacion.bancodigital.tasks.cuentas.FondearCuenta;
import co.edu.udea.eap07.certificacion.bancodigital.utils.ClavesMemoria;
import co.edu.udea.eap07.certificacion.bancodigital.utils.ImportesRespuesta;
import co.edu.udea.eap07.certificacion.bancodigital.utils.datos.DatosCuentas;
import co.edu.udea.eap07.certificacion.bancodigital.utils.datos.DatosRegistro;
import io.restassured.response.Response;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.rest.questions.LastResponse;

import java.math.BigDecimal;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.comparesEqualTo;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Precondiciones verificadas del dominio cuentas. Cada paso valida su propia respuesta
 * antes de la siguiente petición; los datos se generan por escenario y nunca se comparten.
 * No crea actores: siempre recibe el actor inicializado por la Step Definition.
 */
final class PreparacionCuentas {

    private PreparacionCuentas() {
    }

    static void registrarYAutenticar(Actor cliente) {
        SolicitudRegistro registro = DatosRegistro.solicitudValida();
        cliente.attemptsTo(RegistrarUsuario.conDatos(registro));
        assertThat("Registro del cliente de prueba", ultimaRespuesta(cliente).statusCode(), equalTo(201));

        cliente.attemptsTo(IniciarSesion.conCredenciales(
                new SolicitudInicioSesion(registro.getEmail(), registro.getPassword())));
        assertThat("Inicio de sesión del cliente de prueba", ultimaRespuesta(cliente).statusCode(), equalTo(200));
        String token = cliente.recall(ClavesMemoria.JWT);
        assertThat("El cliente quedó autenticado", token != null && !token.isBlank(), equalTo(true));
    }

    /**
     * Abre una cuenta, verifica que quede ACTIVA y del tipo pedido y devuelve la respuesta capturada.
     */
    static Response abrirCuentaActiva(Actor cliente, SolicitudAperturaCuenta solicitud) {
        cliente.attemptsTo(AbrirCuenta.conDatos(solicitud));
        Response apertura = ultimaRespuesta(cliente);
        assertThat("Apertura de cuenta de preparación", apertura.statusCode(), equalTo(201));
        String numeroCuenta = apertura.path("numeroCuenta");
        assertThat("Número de la cuenta abierta", numeroCuenta != null && !numeroCuenta.isBlank(), equalTo(true));
        assertThat(apertura.path("tipoCuenta"), equalTo(solicitud.getTipoCuenta()));
        assertThat(apertura.path("estado"), equalTo(DatosCuentas.ESTADO_CUENTA_ACTIVA));
        return apertura;
    }

    static void depositar(Actor cliente, String numeroCuenta, SolicitudDeposito solicitud) {
        cliente.attemptsTo(FondearCuenta.en(numeroCuenta, solicitud));
        Response deposito = ultimaRespuesta(cliente);
        assertThat("Depósito de preparación", deposito.statusCode(), equalTo(201));
        assertThat(deposito.path("numeroCuenta"), equalTo(numeroCuenta));
        assertThat(ImportesRespuesta.importe(deposito, "monto"), comparesEqualTo(solicitud.getMonto()));
    }

    /**
     * Consulta el saldo vigente de una cuenta propia y lo devuelve como BigDecimal.
     */
    static BigDecimal saldoActual(Actor cliente, String numeroCuenta) {
        cliente.attemptsTo(ConsultarSaldo.deLaCuenta(numeroCuenta));
        Response saldo = ultimaRespuesta(cliente);
        assertThat("Consulta de saldo de la cuenta", saldo.statusCode(), equalTo(200));
        assertThat(saldo.path("numeroCuenta"), equalTo(numeroCuenta));
        BigDecimal saldoDisponible = ImportesRespuesta.importe(saldo, "saldoDisponible");
        assertThat("Saldo disponible informado", saldoDisponible, notNullValue());
        return saldoDisponible;
    }

    static Response ultimaRespuesta(Actor cliente) {
        return cliente.asksFor(LastResponse.received());
    }
}
