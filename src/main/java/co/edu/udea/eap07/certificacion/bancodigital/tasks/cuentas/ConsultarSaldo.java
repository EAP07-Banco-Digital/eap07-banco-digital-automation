package co.edu.udea.eap07.certificacion.bancodigital.tasks.cuentas;

import co.edu.udea.eap07.certificacion.bancodigital.config.ConfiguracionEntorno;
import co.edu.udea.eap07.certificacion.bancodigital.config.ConfiguracionRest;
import co.edu.udea.eap07.certificacion.bancodigital.utils.ClavesMemoria;
import co.edu.udea.eap07.certificacion.bancodigital.utils.Endpoints;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.rest.interactions.Get;

import java.util.Objects;

/**
 * Consulta el saldo y el estado de una cuenta con el JWT del actor (HU6).
 * La cuenta se recibe explícitamente; la respuesta se lee con {@code LastResponse} en la capa de pruebas.
 */
public final class ConsultarSaldo implements Task {
    private final String numeroCuenta;

    private ConsultarSaldo(String numeroCuenta) {
        this.numeroCuenta = Objects.requireNonNull(numeroCuenta, "El número de cuenta es obligatorio");
    }

    public static ConsultarSaldo deLaCuenta(String numeroCuenta) {
        return new ConsultarSaldo(numeroCuenta);
    }

    @Override
    public <T extends Actor> void performAs(T actor) {
        ConfiguracionEntorno entorno = ConfiguracionEntorno.desdeEntorno();
        String token = actor.recall(ClavesMemoria.JWT);
        actor.attemptsTo(Get.resource(Endpoints.SALDO_CUENTA)
                .withNoReporting()
                .withRequest(ConfiguracionRest.conToken(entorno, token))
                .withRequest(especificacion -> especificacion.pathParam("numeroCuenta", numeroCuenta)));
    }
}
