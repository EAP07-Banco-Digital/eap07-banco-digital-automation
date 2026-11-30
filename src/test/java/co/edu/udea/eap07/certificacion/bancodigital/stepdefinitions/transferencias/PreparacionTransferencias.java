
package co.edu.udea.eap07.certificacion.bancodigital.stepdefinitions.transferencias;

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

public final class PreparacionTransferencias {

    private PreparacionTransferencias() {
    }

    public static void registrarYAutenticar(Actor cliente) {

        SolicitudRegistro registro = DatosRegistro.solicitudValida();

        cliente.attemptsTo(RegistrarUsuario.conDatos(registro));

        assertThat(
                "Registro del cliente",
                ultimaRespuesta(cliente).statusCode(),
                equalTo(201)
        );

        cliente.attemptsTo(
                IniciarSesion.conCredenciales(
                        new SolicitudInicioSesion(
                                registro.getEmail(),
                                registro.getPassword()
                        )
                )
        );

        assertThat(
                "Inicio de sesión",
                ultimaRespuesta(cliente).statusCode(),
                equalTo(200)
        );

        String token = cliente.recall(ClavesMemoria.JWT);

        assertThat(
                "El cliente debe quedar autenticado",
                token != null && !token.isBlank(),
                equalTo(true)
        );
    }

    public static String abrirCuentaActiva(Actor cliente) {

        SolicitudAperturaCuenta solicitud = DatosCuentas.aperturaAhorros();

        cliente.attemptsTo(AbrirCuenta.conDatos(solicitud));

        Response respuesta = ultimaRespuesta(cliente);

        assertThat(
                "Apertura de cuenta",
                respuesta.statusCode(),
                equalTo(201)
        );

        String numeroCuenta = respuesta.path("numeroCuenta");

        assertThat(
                "La cuenta debe tener número",
                numeroCuenta,
                notNullValue()
        );

        assertThat(
                "La cuenta debe estar activa",
                respuesta.path("estado"),
                equalTo(DatosCuentas.ESTADO_CUENTA_ACTIVA)
        );

        return numeroCuenta;
    }

    public static void depositar(
            Actor cliente,
            String numeroCuenta,
            BigDecimal monto
    ) {

        SolicitudDeposito deposito = new SolicitudDeposito(monto);

        cliente.attemptsTo(
                FondearCuenta.en(numeroCuenta, deposito)
        );

        Response respuesta = ultimaRespuesta(cliente);

        assertThat(
                "El depósito de preparación debe ser exitoso",
                respuesta.statusCode(),
                equalTo(201)
        );

        assertThat(
                ImportesRespuesta.importe(respuesta, "monto"),
                comparesEqualTo(monto)
        );
    }

    public static BigDecimal saldoActual(
            Actor cliente,
            String numeroCuenta
    ) {

        cliente.attemptsTo(
                ConsultarSaldo.deLaCuenta(numeroCuenta)
        );

        Response respuesta = ultimaRespuesta(cliente);

        assertThat(
                "La consulta de saldo debe ser exitosa",
                respuesta.statusCode(),
                equalTo(200)
        );

        BigDecimal saldo = ImportesRespuesta.importe(
                respuesta,
                "saldoDisponible"
        );

        assertThat(
                "El saldo debe estar disponible",
                saldo,
                notNullValue()
        );

        return saldo;
    }

    public static Response ultimaRespuesta(Actor cliente) {
        return cliente.asksFor(LastResponse.received());
    }
}

