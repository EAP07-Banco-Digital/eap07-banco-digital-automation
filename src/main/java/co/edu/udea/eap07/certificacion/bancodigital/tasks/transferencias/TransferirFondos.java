
package co.edu.udea.eap07.certificacion.bancodigital.tasks.transferencias;

import co.edu.udea.eap07.certificacion.bancodigital.config.ConfiguracionEntorno;
import co.edu.udea.eap07.certificacion.bancodigital.config.ConfiguracionRest;
import co.edu.udea.eap07.certificacion.bancodigital.models.transferencias.SolicitudTransferencia;
import co.edu.udea.eap07.certificacion.bancodigital.utils.ClavesMemoria;
import co.edu.udea.eap07.certificacion.bancodigital.utils.Endpoints;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.rest.interactions.Post;

import java.util.Objects;

public final class TransferirFondos implements Task {

    private final SolicitudTransferencia solicitud;

    private TransferirFondos(SolicitudTransferencia solicitud) {
        this.solicitud = Objects.requireNonNull(
                solicitud,
                "La solicitud de transferencia es obligatoria"
        );
    }

    public static TransferirFondos conDatos(SolicitudTransferencia solicitud) {
        return new TransferirFondos(solicitud);
    }

    @Override
    public <T extends Actor> void performAs(T actor) {

        ConfiguracionEntorno entorno = ConfiguracionEntorno.desdeEntorno();

        String token = actor.recall(ClavesMemoria.JWT);

        actor.attemptsTo(
                Post.to(Endpoints.TRANSFERENCIAS)
                        .withNoReporting()
                        .withRequest(ConfiguracionRest.conTokenJson(entorno, token))
                        .withRequest(especificacion ->
                                especificacion.body(solicitud))
        );
    }
}
