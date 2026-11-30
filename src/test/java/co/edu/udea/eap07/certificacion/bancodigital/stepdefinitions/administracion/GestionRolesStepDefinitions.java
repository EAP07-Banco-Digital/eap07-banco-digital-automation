package co.edu.udea.eap07.certificacion.bancodigital.stepdefinitions.administracion;

import co.edu.udea.eap07.certificacion.bancodigital.config.ConfiguracionEntorno;
import co.edu.udea.eap07.certificacion.bancodigital.models.administracion.SolicitudCambioRol;
import co.edu.udea.eap07.certificacion.bancodigital.models.autenticacion.SolicitudInicioSesion;
import co.edu.udea.eap07.certificacion.bancodigital.models.autenticacion.SolicitudRegistro;
import co.edu.udea.eap07.certificacion.bancodigital.tasks.administracion.CambiarRolUsuario;
import co.edu.udea.eap07.certificacion.bancodigital.tasks.autenticacion.IniciarSesion;
import co.edu.udea.eap07.certificacion.bancodigital.tasks.autenticacion.RegistrarUsuario;
import co.edu.udea.eap07.certificacion.bancodigital.utils.ClavesMemoria;
import co.edu.udea.eap07.certificacion.bancodigital.utils.datos.DatosRegistro;
import io.cucumber.java.After;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.actors.OnStage;
import net.serenitybdd.screenplay.rest.questions.LastResponse;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class GestionRolesStepDefinitions {

    private static final String ROL_CLIENTE = "CLIENTE";
    private static final String ROL_ADMIN = "ADMIN";
    private static final String MENSAJE_EXITO = "El rol del usuario fue actualizado.";
    private static final String MENSAJE_FORBIDDEN = "No tienes permisos para realizar esta operación";

    private Actor administrador;
    private Actor cliente;
    private Actor objetivo;
    private SolicitudRegistro registroCliente;
    private SolicitudRegistro registroObjetivo;
    private long idObjetivo;
    private String rolSolicitado;
    private Response respuestaCambio;

    @Given("an administrator is signed in")
    public void unAdministradorHaIniciadoSesion() {
        autenticarAdministrador();
    }

    @Given("a disposable customer has been registered")
    public void unClienteDesechableHaSidoRegistrado() {
        registrarObjetivo();
    }

    @When("the administrator changes the customer's role to {string}")
    public void elAdministradorCambiaElRolDelCliente(String rol) {
        cambiarRol(administrador, rol);
    }

    @Then("the role change should be confirmed for that customer")
    public void elCambioDeRolDebeSerConfirmadoParaElCliente() {
        assertThat("Estado del cambio de rol", respuestaCambio.statusCode(), equalTo(200));
        assertThat(respuestaCambio.path("message"), equalTo(MENSAJE_EXITO));
        assertThat(((Number) respuestaCambio.path("usuarioId")).longValue(), equalTo(idObjetivo));
        assertThat(respuestaCambio.path("email"), equalTo(registroObjetivo.getEmail()));
        assertThat(respuestaCambio.path("rol"), equalTo(ROL_ADMIN));
    }

    @And("the customer should be identified with the new role when signing in again")
    public void elClienteDebeSerIdentificadoConElNuevoRolAlIniciarSesion() {
        objetivo.attemptsTo(IniciarSesion.conCredenciales(credenciales(registroObjetivo)));
        Response respuesta = ultimaRespuesta(objetivo);
        assertThat("Nuevo inicio de sesión del cliente", respuesta.statusCode(), equalTo(200));
        assertThat(respuesta.path("rol"), equalTo(ROL_ADMIN));
    }

    @Given("a signed-in customer without administration permissions")
    public void unClienteAutenticadoSinPermisosDeAdministracion() {
        this.cliente = OnStage.theActorCalled("ClienteSinPermisos");
        this.registroCliente = DatosRegistro.solicitudValida();
        registrar(cliente, registroCliente);
        autenticar(cliente, registroCliente, ROL_CLIENTE);
    }

    @And("another disposable customer has been registered")
    public void otroClienteDesechableHaSidoRegistrado() {
        registrarObjetivo();
    }

    @When("the customer tries to change the other customer's role to {string}")
    public void elClienteIntentaCambiarElRolDelOtroCliente(String rol) {
        cambiarRol(cliente, rol);
    }

    @Then("the role change should be rejected with a forbidden error")
    public void elCambioDeRolDebeSerRechazadoConErrorDePermisos() {
        assertThat("Estado del cambio de rol sin permisos", respuestaCambio.statusCode(), equalTo(403));
        assertThat(respuestaCambio.path("errorCode"), equalTo("FORBIDDEN"));
        assertThat(respuestaCambio.path("message"), equalTo(MENSAJE_FORBIDDEN));
        assertThat(respuestaCambio.path("traceId"), notNullValue());
    }

    @And("the target customer should still be identified as a customer when signing in")
    public void elClienteObjetivoSigueSiendoIdentificadoComoCliente() {
        objetivo.attemptsTo(IniciarSesion.conCredenciales(credenciales(registroObjetivo)));
        Response respuesta = ultimaRespuesta(objetivo);
        assertThat("Inicio de sesión del cliente objetivo", respuesta.statusCode(), equalTo(200));
        assertThat(respuesta.path("rol"), equalTo(ROL_CLIENTE));
    }

    /** Equivalente a un finally: se ejecuta aunque falle una aserción del escenario. */
    @After(order = 20_000)
    public void restaurarRolDelUsuarioDePrueba() {
        if (respuestaCambio == null || respuestaCambio.statusCode() != 200
                || !ROL_ADMIN.equals(rolSolicitado)) {
            return;
        }
        if (administrador == null) {
            throw new AssertionError("No fue posible restaurar el rol: no hay sesión administrativa disponible");
        }

        administrador.attemptsTo(CambiarRolUsuario.deUsuario(
                idObjetivo, new SolicitudCambioRol(ROL_CLIENTE)));
        Response restauracion = ultimaRespuesta(administrador);
        assertThat("Restauración del rol del usuario de prueba", restauracion.statusCode(), equalTo(200));
        assertThat(restauracion.path("rol"), equalTo(ROL_CLIENTE));

        objetivo.attemptsTo(IniciarSesion.conCredenciales(credenciales(registroObjetivo)));
        Response verificacion = ultimaRespuesta(objetivo);
        assertThat("Verificación del rol restaurado", verificacion.statusCode(), equalTo(200));
        assertThat(verificacion.path("rol"), equalTo(ROL_CLIENTE));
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

    private void registrarObjetivo() {
        this.objetivo = OnStage.theActorCalled("UsuarioObjetivo");
        this.registroObjetivo = DatosRegistro.solicitudValida();
        registrar(objetivo, registroObjetivo);
        this.idObjetivo = ((Number) ultimaRespuesta(objetivo).path("usuarioId")).longValue();
    }

    private void registrar(Actor actor, SolicitudRegistro registro) {
        actor.attemptsTo(RegistrarUsuario.conDatos(registro));
        Response respuesta = ultimaRespuesta(actor);
        assertThat("Registro del usuario de prueba", respuesta.statusCode(), equalTo(201));
        assertThat("Identificador del usuario de prueba", respuesta.path("usuarioId"), notNullValue());
    }

    private void autenticar(Actor actor, SolicitudRegistro registro, String rolEsperado) {
        actor.attemptsTo(IniciarSesion.conCredenciales(credenciales(registro)));
        Response respuesta = ultimaRespuesta(actor);
        assertThat("Inicio de sesión del usuario de prueba", respuesta.statusCode(), equalTo(200));
        assertThat(respuesta.path("rol"), equalTo(rolEsperado));
    }

    private void cambiarRol(Actor actor, String rol) {
        this.rolSolicitado = rol;
        actor.attemptsTo(CambiarRolUsuario.deUsuario(idObjetivo, new SolicitudCambioRol(rol)));
        this.respuestaCambio = ultimaRespuesta(actor);
    }

    private static SolicitudInicioSesion credenciales(SolicitudRegistro registro) {
        return new SolicitudInicioSesion(registro.getEmail(), registro.getPassword());
    }

    private static Response ultimaRespuesta(Actor actor) {
        return actor.asksFor(LastResponse.received());
    }
}
