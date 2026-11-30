
package co.edu.udea.eap07.certificacion.bancodigital.utils.datos;

import co.edu.udea.eap07.certificacion.bancodigital.models.transferencias.SolicitudTransferencia;

import java.math.BigDecimal;

public final class DatosTransferencias {

    public static final String DESCRIPCION_TRANSFERENCIA =
            "Transferencia de prueba automatizada";

    private static final BigDecimal MONTO_TRANSFERENCIA =
            new BigDecimal("100000.00");

    private DatosTransferencias() {
    }

    public static SolicitudTransferencia transferenciaValida(
            String numeroCuentaOrigen,
            String numeroCuentaDestino) {

        return new SolicitudTransferencia(
                numeroCuentaOrigen,
                numeroCuentaDestino,
                MONTO_TRANSFERENCIA,
                DESCRIPCION_TRANSFERENCIA
        );
    }

    public static SolicitudTransferencia transferenciaConMonto(
            String numeroCuentaOrigen,
            String numeroCuentaDestino,
            BigDecimal monto) {

        return new SolicitudTransferencia(
                numeroCuentaOrigen,
                numeroCuentaDestino,
                monto,
                DESCRIPCION_TRANSFERENCIA
        );
    }
}
