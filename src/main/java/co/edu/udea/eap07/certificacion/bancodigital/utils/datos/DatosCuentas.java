package co.edu.udea.eap07.certificacion.bancodigital.utils.datos;

import co.edu.udea.eap07.certificacion.bancodigital.models.cuentas.SolicitudAperturaCuenta;
import co.edu.udea.eap07.certificacion.bancodigital.models.cuentas.SolicitudDeposito;
import co.edu.udea.eap07.certificacion.bancodigital.models.cuentas.SolicitudRetiro;

import java.math.BigDecimal;

/**
 * Datos sintéticos del dominio cuentas (HU5, HU6, HU11, HU14).
 * Tipos y estados según /v3/api-docs: tipoCuenta AHORROS|CORRIENTE, cuenta ACTIVA, transacción EXITOSA.
 * Los montos llevan centavos para comprobar la precisión decimal y cumplen las reglas del contrato:
 * depósito mayor que cero; retiro mayor que cero y menor o igual al saldo disponible.
 */
public final class DatosCuentas {

    public static final String TIPO_AHORROS = "AHORROS";
    public static final String TIPO_CORRIENTE = "CORRIENTE";
    public static final String ESTADO_CUENTA_ACTIVA = "ACTIVA";
    public static final String ESTADO_TRANSACCION_EXITOSA = "EXITOSA";

    private static final BigDecimal MONTO_DEPOSITO = new BigDecimal("250000.50");
    private static final BigDecimal MONTO_FONDEO_RETIRO = new BigDecimal("500000.00");
    private static final BigDecimal MONTO_RETIRO = new BigDecimal("120000.25");

    private DatosCuentas() {
    }

    public static SolicitudAperturaCuenta aperturaAhorros() {
        return new SolicitudAperturaCuenta(TIPO_AHORROS);
    }

    public static SolicitudAperturaCuenta aperturaCorriente() {
        return new SolicitudAperturaCuenta(TIPO_CORRIENTE);
    }

    public static SolicitudDeposito depositoValido() {
        return new SolicitudDeposito(MONTO_DEPOSITO);
    }

    public static SolicitudDeposito fondeoParaRetiro() {
        return new SolicitudDeposito(MONTO_FONDEO_RETIRO);
    }

    public static SolicitudRetiro retiroValido() {
        return new SolicitudRetiro(MONTO_RETIRO);
    }
}
