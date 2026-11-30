package co.edu.udea.eap07.certificacion.bancodigital.stepdefinitions;

import co.edu.udea.eap07.certificacion.bancodigital.config.ConfiguracionEntorno;
import co.edu.udea.eap07.certificacion.bancodigital.models.autenticacion.SolicitudInicioSesion;
import co.edu.udea.eap07.certificacion.bancodigital.models.autenticacion.SolicitudRegistro;
import co.edu.udea.eap07.certificacion.bancodigital.tasks.autenticacion.IniciarSesion;
import co.edu.udea.eap07.certificacion.bancodigital.tasks.autenticacion.RegistrarUsuario;
import co.edu.udea.eap07.certificacion.bancodigital.utils.ClavesMemoria;
import co.edu.udea.eap07.certificacion.bancodigital.utils.ImportesRespuesta;
import co.edu.udea.eap07.certificacion.bancodigital.utils.datos.DatosRegistro;
import io.restassured.response.Response;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.rest.questions.LastResponse;

import java.math.BigDecimal;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.comparesEqualTo;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

/** Precondiciones y aserciones compartidas por los HUs funcionales. */
public final class PreparacionApi {

    public static final String PERIODO_DIARIO = "DIARIO";

    private PreparacionApi() {
    }

    /** Registra un cliente desechable, lo autentica y guarda su identificador en memoria. */
    public static SolicitudRegistro registrarYAutenticarCliente(Actor cliente) {
        SolicitudRegistro registro = DatosRegistro.solicitudValida();
        cliente.attemptsTo(RegistrarUsuario.conDatos(registro));
        Response registroRespuesta = ultimaRespuesta(cliente);
        assertThat("Registro del cliente de prueba", registroRespuesta.statusCode(), equalTo(201));
        Number usuarioId = registroRespuesta.path("usuarioId");
        assertThat("Identificador del usuario de prueba", usuarioId, notNullValue());
        cliente.remember(ClavesMemoria.USUARIO_ID, usuarioId.longValue());

        cliente.attemptsTo(IniciarSesion.conCredenciales(credenciales(registro)));
        assertThat("Inicio de sesión del cliente de prueba", ultimaRespuesta(cliente).statusCode(), equalTo(200));
        String token = cliente.recall(ClavesMemoria.JWT);
        assertThat("El cliente quedó autenticado", token != null && !token.isBlank(), equalTo(true));
        return registro;
    }

    /** Autentica al administrador con las credenciales resueltas bajo demanda. */
    public static void autenticarAdministrador(Actor administrador) {
        ConfiguracionEntorno entorno = ConfiguracionEntorno.desdeEntorno();
        administrador.attemptsTo(IniciarSesion.conCredenciales(new SolicitudInicioSesion(
                entorno.adminEmail(), entorno.adminPassword())));
        Response respuesta = ultimaRespuesta(administrador);
        assertThat("Inicio de sesión del administrador", respuesta.statusCode(), equalTo(200));
        assertThat("Rol del administrador", respuesta.path("rol"), equalTo("ADMIN"));
        String token = administrador.recall(ClavesMemoria.JWT);
        assertThat("Token del administrador", token != null && !token.isBlank(), equalTo(true));
    }

    public static SolicitudInicioSesion credenciales(SolicitudRegistro registro) {
        return new SolicitudInicioSesion(registro.getEmail(), registro.getPassword());
    }

    public static Response ultimaRespuesta(Actor actor) {
        return actor.asksFor(LastResponse.received());
    }

    /** Verifica topes globales vigentes, sin conocer sus importes de antemano. */
    public static void verificarTopesActivos(Response respuesta, String periodo) {
        assertThat("Estado de la respuesta de topes", respuesta.statusCode(), equalTo(200));
        BigDecimal individual = ImportesRespuesta.importe(respuesta, "montoMaximoPorTransferencia");
        BigDecimal acumulado = ImportesRespuesta.importe(respuesta, "montoMaximoAcumuladoPeriodo");
        assertThat("Tope individual informado", individual, notNullValue());
        assertThat("Tope acumulado informado", acumulado, notNullValue());
        assertThat("Tope por transferencia positivo", individual.compareTo(BigDecimal.ZERO) > 0, equalTo(true));
        assertThat("Tope acumulado positivo", acumulado.compareTo(BigDecimal.ZERO) > 0, equalTo(true));
        assertThat("El tope acumulado no es inferior al individual",
                acumulado.compareTo(individual) >= 0, equalTo(true));
        assertThat(respuesta.path("periodo"), equalTo(periodo));
        assertThat(respuesta.path("esPersonalizado"), equalTo(false));
    }

    /** Verifica topes contra valores esperados exactos (BigDecimal, sin float). */
    public static void verificarTopes(Response respuesta, BigDecimal individual, BigDecimal acumulado,
                                      String periodo, boolean esPersonalizado) {
        assertThat("Estado de la respuesta de topes", respuesta.statusCode(), equalTo(200));
        BigDecimal individualObtenido = ImportesRespuesta.importe(respuesta, "montoMaximoPorTransferencia");
        BigDecimal acumuladoObtenido = ImportesRespuesta.importe(respuesta, "montoMaximoAcumuladoPeriodo");
        assertThat("Tope individual informado", individualObtenido, notNullValue());
        assertThat("Tope acumulado informado", acumuladoObtenido, notNullValue());
        assertThat(individualObtenido, comparesEqualTo(individual));
        assertThat(acumuladoObtenido, comparesEqualTo(acumulado));
        assertThat(respuesta.path("periodo"), equalTo(periodo));
        assertThat(respuesta.path("esPersonalizado"), equalTo(esPersonalizado));
    }
}
