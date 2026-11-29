package co.edu.udea.eap07.certificacion.bancodigital.models.cuentas;

import java.math.BigDecimal;

/**
 * Cuerpo de {@code POST /api/v1/cuentas/{numeroCuenta}/retiros} (OperacionCuentaRequest, HU14).
 * El número de cuenta viaja en la ruta, no en el body.
 */
public final class SolicitudRetiro {
    private final BigDecimal monto;

    public SolicitudRetiro(BigDecimal monto) {
        this.monto = monto;
    }

    public BigDecimal getMonto() {
        return monto;
    }
}
