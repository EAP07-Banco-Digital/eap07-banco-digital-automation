package co.edu.udea.eap07.certificacion.bancodigital.tasks.cuentas;

import co.edu.udea.eap07.certificacion.bancodigital.config.ConfiguracionEntorno;
import co.edu.udea.eap07.certificacion.bancodigital.config.ConfiguracionRest;
import co.edu.udea.eap07.certificacion.bancodigital.models.cuentas.SolicitudRetiro;
import co.edu.udea.eap07.certificacion.bancodigital.utils.ClavesMemoria;
import co.edu.udea.eap07.certificacion.bancodigital.utils.Endpoints;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.rest.interactions.Post;

import java.util.Objects;

/**
 * Registra un débito en una cuenta del actor autenticado (HU14).
 * No valida la respuesta, no modifica memoria y no reintenta: un reintento podría duplicar el retiro.
 */
public final class RetirarFondos implements Task {
    private final String numeroCuenta;
    private final SolicitudRetiro solicitud;

    private RetirarFondos(String numeroCuenta, SolicitudRetiro solicitud) {
        this.numeroCuenta = Objects.requireNonNull(numeroCuenta, "El número de cuenta es obligatorio");
        this.solicitud = Objects.requireNonNull(solicitud, "La solicitud de retiro es obligatoria");
    }

    public static RetirarFondos de(String numeroCuenta, SolicitudRetiro solicitud) {
        return new RetirarFondos(numeroCuenta, solicitud);
    }

    @Override
    public <T extends Actor> void performAs(T actor) {
        ConfiguracionEntorno entorno = ConfiguracionEntorno.desdeEntorno();
        String token = actor.recall(ClavesMemoria.JWT);
        actor.attemptsTo(Post.to(Endpoints.RETIROS)
                .withNoReporting()
                .withRequest(ConfiguracionRest.conTokenJson(entorno, token))
                .withRequest(especificacion -> especificacion.pathParam("numeroCuenta", numeroCuenta))
                .withRequest(especificacion -> especificacion.body(solicitud)));
    }
}
