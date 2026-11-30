package co.edu.udea.eap07.certificacion.bancodigital.stepdefinitions.administracion;

import co.edu.udea.eap07.certificacion.bancodigital.models.administracion.SolicitudCambioRol;
import co.edu.udea.eap07.certificacion.bancodigital.models.autenticacion.SolicitudRegistro;
import co.edu.udea.eap07.certificacion.bancodigital.stepdefinitions.PreparacionApi;
import co.edu.udea.eap07.certificacion.bancodigital.tasks.administracion.CambiarRolUsuario;
import co.edu.udea.eap07.certificacion.bancodigital.tasks.autenticacion.IniciarSesion;
import co.edu.udea.eap07.certificacion.bancodigital.utils.ClavesMemoria;
import io.cucumber.java.After;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.actors.OnStage;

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
    private SolicitudRegistro registroObjetivo;
    private long idObjetivo;
    private String rolSolicitado;
    private Response respuestaCambio;

    @Given("an administrator is signed in")
    public void unAdministradorHaIniciadoSesion() {
        this.administrador = OnStage.theActorCalled("Administrador");
        PreparacionApi.autenticarAdministrador(administrador);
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
        objetivo.attemptsTo(IniciarSesion.conCredenciales(PreparacionApi.credenciales(registroObjetivo)));
        Response respuesta = PreparacionApi.ultimaRespuesta(objetivo);
        assertThat("Nuevo inicio de sesión del cliente", respuesta.statusCode(), equalTo(200));
        assertThat(respuesta.path("rol"), equalTo(ROL_ADMIN));
    }

    @Given("a signed-in customer without administration permissions")
    public void unClienteAutenticadoSinPermisosDeAdministracion() {
        this.cliente = OnStage.theActorCalled("ClienteSinPermisos");
        PreparacionApi.registrarYAutenticarCliente(cliente);
        assertThat(PreparacionApi.ultimaRespuesta(cliente).path("rol"), equalTo(ROL_CLIENTE));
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
        objetivo.attemptsTo(IniciarSesion.conCredenciales(PreparacionApi.credenciales(registroObjetivo)));
        Response respuesta = PreparacionApi.ultimaRespuesta(objetivo);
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
        Response restauracion = PreparacionApi.ultimaRespuesta(administrador);
        assertThat("Restauración del rol del usuario de prueba", restauracion.statusCode(), equalTo(200));
        assertThat(restauracion.path("rol"), equalTo(ROL_CLIENTE));
    }

    private void registrarObjetivo() {
        this.objetivo = OnStage.theActorCalled("UsuarioObjetivo");
        this.registroObjetivo = PreparacionApi.registrarYAutenticarCliente(objetivo);
        this.idObjetivo = ((Number) objetivo.recall(ClavesMemoria.USUARIO_ID)).longValue();
    }

    private void cambiarRol(Actor actor, String rol) {
        this.rolSolicitado = rol;
        actor.attemptsTo(CambiarRolUsuario.deUsuario(idObjetivo, new SolicitudCambioRol(rol)));
        this.respuestaCambio = PreparacionApi.ultimaRespuesta(actor);
    }
}
