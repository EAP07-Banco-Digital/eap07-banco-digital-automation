
package co.edu.udea.eap07.certificacion.bancodigital.tasks.historial;

import co.edu.udea.eap07.certificacion.bancodigital.config.ConfiguracionEntorno;
import co.edu.udea.eap07.certificacion.bancodigital.config.ConfiguracionRest;
import co.edu.udea.eap07.certificacion.bancodigital.utils.ClavesMemoria;
import co.edu.udea.eap07.certificacion.bancodigital.utils.Endpoints;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.rest.interactions.Get;

import java.util.Objects;

public final class ConsultarHistorialTransacciones implements Task {

    private final String numeroCuenta;

    private ConsultarHistorialTransacciones(String numeroCuenta) {
        this.numeroCuenta = Objects.requireNonNull(
                numeroCuenta,
                "El número de cuenta es obligatorio"
        );
    }

    public static ConsultarHistorialTransacciones deLaCuenta(String numeroCuenta) {
        return new ConsultarHistorialTransacciones(numeroCuenta);
    }

    @Override
    public <T extends Actor> void performAs(T actor) {

        ConfiguracionEntorno entorno = ConfiguracionEntorno.desdeEntorno();

        String token = actor.recall(ClavesMemoria.JWT);

        actor.attemptsTo(
                Get.resource(Endpoints.TRANSACCIONES)
                        .withNoReporting()
                        .withRequest(ConfiguracionRest.conToken(entorno, token))
                        .withRequest(especificacion ->
                                especificacion.pathParam("numeroCuenta", numeroCuenta))
        );
    }
}
