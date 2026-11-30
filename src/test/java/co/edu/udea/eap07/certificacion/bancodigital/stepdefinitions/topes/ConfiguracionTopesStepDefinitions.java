package co.edu.udea.eap07.certificacion.bancodigital.stepdefinitions.topes;

import co.edu.udea.eap07.certificacion.bancodigital.config.ConfiguracionEntorno;
import co.edu.udea.eap07.certificacion.bancodigital.models.autenticacion.SolicitudInicioSesion;
import co.edu.udea.eap07.certificacion.bancodigital.models.autenticacion.SolicitudRegistro;
import co.edu.udea.eap07.certificacion.bancodigital.models.topes.SolicitudConfiguracionTopes;
import co.edu.udea.eap07.certificacion.bancodigital.tasks.autenticacion.IniciarSesion;
import co.edu.udea.eap07.certificacion.bancodigital.tasks.autenticacion.RegistrarUsuario;
import co.edu.udea.eap07.certificacion.bancodigital.tasks.topes.ConfigurarTopesGlobales;
import co.edu.udea.eap07.certificacion.bancodigital.tasks.topes.ConsultarTopesGlobales;
import co.edu.udea.eap07.certificacion.bancodigital.tasks.topes.ConsultarTopesTransferencia;
import co.edu.udea.eap07.certificacion.bancodigital.utils.ClavesMemoria;
import co.edu.udea.eap07.certificacion.bancodigital.utils.ImportesRespuesta;
import co.edu.udea.eap07.certificacion.bancodigital.utils.datos.DatosRegistro;
import co.edu.udea.eap07.certificacion.bancodigital.utils.datos.DatosTopes;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.actors.OnStage;
import net.serenitybdd.screenplay.rest.questions.LastResponse;

import java.math.BigDecimal;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.comparesEqualTo;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class ConfiguracionTopesStepDefinitions {

    private static final String ROL_ADMIN = "ADMIN";
    private static final String MENSAJE_SIN_TOPES =
            "No fue posible respaldar los topes globales; la prueba se aborta antes de modificarlos";

    private Actor administrador;
    private Actor cliente;
    private Response respuestaConfiguracion;
    private SolicitudConfiguracionTopes nuevaConfiguracion;
    private BigDecimal topeIndividualOriginal;
    private BigDecimal topeAcumuladoOriginal;
    private String periodoOriginal;

    @Given("an administrator is signed in with a backup of the current global limits")
    public void unAdministradorHaIniciadoSesionYRespaldoLosTopesGlobales() {
        autenticarAdministrador();

        administrador.attemptsTo(ConsultarTopesGlobales.actuales());
        Response respaldo = ultimaRespuesta(administrador);
        assertThat(MENSAJE_SIN_TOPES, respaldo.statusCode(), equalTo(200));
        assertThat(MENSAJE_SIN_TOPES, respaldo.path("esPersonalizado"), equalTo(false));

        this.topeIndividualOriginal = ImportesRespuesta.importe(respaldo, "montoMaximoPorTransferencia");
        this.topeAcumuladoOriginal = ImportesRespuesta.importe(respaldo, "montoMaximoAcumuladoPeriodo");
        this.periodoOriginal = respaldo.path("periodo");

        assertThat(MENSAJE_SIN_TOPES, topeIndividualOriginal, notNullValue());
        assertThat(MENSAJE_SIN_TOPES, topeAcumuladoOriginal, notNullValue());
        assertThat(topeIndividualOriginal.compareTo(BigDecimal.ZERO) > 0, equalTo(true));
        assertThat(topeAcumuladoOriginal.compareTo(BigDecimal.ZERO) > 0, equalTo(true));
        assertThat(topeAcumuladoOriginal.compareTo(topeIndividualOriginal) >= 0, equalTo(true));
        assertThat(MENSAJE_SIN_TOPES, periodoOriginal != null && !periodoOriginal.isBlank(), equalTo(true));
    }

    @When("the administrator configures new valid global transfer limits")
    public void elAdministradorConfiguraNuevosTopesGlobalesValidos() {
        this.nuevaConfiguracion = DatosTopes.nuevosValidosDistintos(
                topeIndividualOriginal, topeAcumuladoOriginal);

        administrador.attemptsTo(ConfigurarTopesGlobales.con(nuevaConfiguracion));
        this.respuestaConfiguracion = ultimaRespuesta(administrador);

        assertThat("Configuración de los topes globales", respuestaConfiguracion.statusCode(), equalTo(200));
        verificarImportes(respuestaConfiguracion,
                nuevaConfiguracion.getMontoMaximoPorTransferencia(),
                nuevaConfiguracion.getMontoMaximoAcumuladoPeriodo());
        assertThat(respuestaConfiguracion.path("esPersonalizado"), equalTo(false));
        assertThat(respuestaConfiguracion.path("periodo"), equalTo(periodoOriginal));
    }

    @Then("the new global limits should be active for customers")
    public void losNuevosTopesDebenEstarActivosParaLosClientes() {
        BigDecimal individualEsperado = nuevaConfiguracion.getMontoMaximoPorTransferencia();
        BigDecimal acumuladoEsperado = nuevaConfiguracion.getMontoMaximoAcumuladoPeriodo();

        administrador.attemptsTo(ConsultarTopesGlobales.actuales());
        Response persistencia = ultimaRespuesta(administrador);
        assertThat("Persistencia de los topes globales", persistencia.statusCode(), equalTo(200));
        verificarImportes(persistencia, individualEsperado, acumuladoEsperado);

        this.cliente = OnStage.theActorCalled("ClienteTopes");
        SolicitudRegistro registro = DatosRegistro.solicitudValida();
        cliente.attemptsTo(RegistrarUsuario.conDatos(registro));
        assertThat("Registro del cliente de verificación", ultimaRespuesta(cliente).statusCode(), equalTo(201));

        cliente.attemptsTo(IniciarSesion.conCredenciales(
                new SolicitudInicioSesion(registro.getEmail(), registro.getPassword())));
        assertThat("Inicio de sesión del cliente de verificación", ultimaRespuesta(cliente).statusCode(), equalTo(200));

        cliente.attemptsTo(ConsultarTopesTransferencia.actual());
        Response topesCliente = ultimaRespuesta(cliente);
        assertThat("Consulta de topes del cliente", topesCliente.statusCode(), equalTo(200));
        verificarImportes(topesCliente, individualEsperado, acumuladoEsperado);
        assertThat(topesCliente.path("esPersonalizado"), equalTo(false));
        assertThat(topesCliente.path("periodo"), equalTo(periodoOriginal));
    }

    /** Equivalente a un finally: restaura los topes aunque falle una aserción del escenario. */
    @After(order = 20_000)
    public void restaurarTopesGlobalesOriginales() {
        if (respuestaConfiguracion == null || respuestaConfiguracion.statusCode() != 200) {
            return;
        }
        if (topeIndividualOriginal == null || topeAcumuladoOriginal == null || periodoOriginal == null) {
            throw new AssertionError("No fue posible restaurar los topes: el respaldo no está disponible");
        }

        autenticarAdministrador();
        administrador.attemptsTo(ConfigurarTopesGlobales.con(new SolicitudConfiguracionTopes(
                topeIndividualOriginal, topeAcumuladoOriginal)));
        Response restauracion = ultimaRespuesta(administrador);
        assertThat("Restauración de los topes globales", restauracion.statusCode(), equalTo(200));
        verificarImportes(restauracion, topeIndividualOriginal, topeAcumuladoOriginal);
        assertThat(restauracion.path("periodo"), equalTo(periodoOriginal));

        administrador.attemptsTo(ConsultarTopesGlobales.actuales());
        Response verificacion = ultimaRespuesta(administrador);
        assertThat("Verificación de la restauración", verificacion.statusCode(), equalTo(200));
        verificarImportes(verificacion, topeIndividualOriginal, topeAcumuladoOriginal);
        assertThat(verificacion.path("periodo"), equalTo(periodoOriginal));
    }

    private void autenticarAdministrador() {
        ConfiguracionEntorno entorno = ConfiguracionEntorno.desdeEntorno();
        this.administrador = OnStage.theActorCalled("Administrador");
        administrador.attemptsTo(IniciarSesion.conCredenciales(new SolicitudInicioSesion(
                entorno.adminEmail(), entorno.adminPassword())));
        Response respuesta = ultimaRespuesta(administrador);
        assertThat("Inicio de sesión del administrador", respuesta.statusCode(), equalTo(200));
        assertThat("Rol del administrador", respuesta.path("rol"), equalTo(ROL_ADMIN));
        String token = administrador.recall(ClavesMemoria.JWT);
        assertThat("Token del administrador", token != null && !token.isBlank(), equalTo(true));
    }

    private void verificarImportes(Response respuesta,
                                   BigDecimal individualEsperado, BigDecimal acumuladoEsperado) {
        BigDecimal individual = ImportesRespuesta.importe(respuesta, "montoMaximoPorTransferencia");
        BigDecimal acumulado = ImportesRespuesta.importe(respuesta, "montoMaximoAcumuladoPeriodo");
        assertThat("Tope individual informado", individual, notNullValue());
        assertThat("Tope acumulado informado", acumulado, notNullValue());
        assertThat(individual, comparesEqualTo(individualEsperado));
        assertThat(acumulado, comparesEqualTo(acumuladoEsperado));
    }

    private Response ultimaRespuesta(Actor actor) {
        return actor.asksFor(LastResponse.received());
    }
}
