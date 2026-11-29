package co.edu.udea.eap07.certificacion.bancodigital.utils;

import io.restassured.path.json.config.JsonPathConfig;
import io.restassured.response.Response;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Objects;

/**
 * Lee importes monetarios de una respuesta ya capturada sin pasar por {@code float} ni {@code double}.
 * Por defecto JsonPath convierte los decimales JSON a Float; aquí se fuerza BigDecimal.
 */
public final class ImportesRespuesta {

    private static final JsonPathConfig DECIMALES_EXACTOS =
            JsonPathConfig.jsonPathConfig().numberReturnType(JsonPathConfig.NumberReturnType.BIG_DECIMAL);

    private ImportesRespuesta() {
    }

    /**
     * @return el importe del campo o {@code null} si el campo no existe o es nulo.
     * @throws IllegalStateException si el campo existe pero no es un número JSON.
     */
    public static BigDecimal importe(Response respuesta, String ruta) {
        Objects.requireNonNull(respuesta, "La respuesta es obligatoria");
        Object valor = respuesta.jsonPath(DECIMALES_EXACTOS).get(ruta);
        if (valor == null) {
            return null;
        }
        if (valor instanceof BigDecimal decimal) {
            return decimal;
        }
        if (valor instanceof Integer || valor instanceof Long || valor instanceof BigInteger) {
            return new BigDecimal(valor.toString());
        }
        throw new IllegalStateException("El campo '" + ruta + "' no es un importe numérico exacto: "
                + valor.getClass().getSimpleName());
    }
}
