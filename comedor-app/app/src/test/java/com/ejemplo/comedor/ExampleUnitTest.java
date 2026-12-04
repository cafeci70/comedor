package com.ejemplo.comedor;

import com.android.volley.NetworkResponse;
import com.android.volley.VolleyError;
import com.ejemplo.comedor.core.network.ApiResponseParser;
import com.ejemplo.comedor.core.network.Utf8StringRequest;

import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas unitarias locales para utilidades de red y preservación UTF-8.
 *
 * @see <a href="http://d.android.com/tools/testing">Documentación de pruebas</a>
 */
public class ExampleUnitTest {

    @Test
    public void utf8Decode_preservaTildesEnieYUnicode4BytesSinHeaderCharset() {
        String esperado = "{\"ok\":false,\"mensaje\":\"Año académico inválido: menú finalizó, ¿desea reintentar mañana? ¡Atención! 🍽️\"}";
        byte[] utf8Bytes = esperado.getBytes(StandardCharsets.UTF_8);

        Map<String, String> headersSinCharset = new HashMap<>();
        headersSinCharset.put("Content-Type", "application/json");

        assertEquals(esperado, Utf8StringRequest.decodeResponse(utf8Bytes, headersSinCharset));
        assertEquals(esperado, Utf8StringRequest.decodeResponse(utf8Bytes, Collections.emptyMap()));
        assertEquals(esperado, Utf8StringRequest.decodeResponse(utf8Bytes, null));
    }

    @Test
    public void utf8Decode_respetaCharsetExplicitoYDetectaUnauthorized() {
        String esperado = "Sesión expirada: código o contraseña inválidos ¡Atención!";
        byte[] utf8Bytes = esperado.getBytes(StandardCharsets.UTF_8);

        Map<String, String> headersUtf8 = new HashMap<>();
        headersUtf8.put("Content-Type", "application/json; charset=utf-8");

        assertEquals(esperado, Utf8StringRequest.decodeResponse(utf8Bytes, headersUtf8));

        NetworkResponse response = new NetworkResponse(
                401,
                utf8Bytes,
                false,
                0L,
                Collections.emptyList()
        );
        assertTrue(ApiResponseParser.isUnauthorized(new VolleyError(response)));
    }
}
