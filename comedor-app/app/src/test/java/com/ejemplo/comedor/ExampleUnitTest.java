package com.ejemplo.comedor;

import com.android.volley.NetworkResponse;
import com.android.volley.VolleyError;
import com.ejemplo.comedor.core.network.ApiResponseParser;
import com.ejemplo.comedor.core.network.Utf8StringRequest;
import com.ejemplo.comedor.core.utils.NumberUtils;
import com.ejemplo.comedor.core.utils.PasswordValidator;
import com.ejemplo.comedor.data.model.TicketCompraEstado;
import com.ejemplo.comedor.data.model.TurnosConfig;

import org.junit.Test;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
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

    @Test
    public void numberUtils_parseaYFormateaMontosDecimalesCorrectamente() {
        assertEquals(new BigDecimal("12.50"), NumberUtils.parseDecimalOrNull("12.5"));
        assertEquals(new BigDecimal("12.50"), NumberUtils.parseDecimalOrNull("12,50"));
        assertEquals(new BigDecimal("0.00"), NumberUtils.parseDecimalOrNull("0"));
        assertNull(NumberUtils.parseDecimalOrNull("12.345"));
        assertNull(NumberUtils.parseDecimalOrNull("abc"));
        assertNull(NumberUtils.parseDecimalOrNull(""));

        assertEquals("12.50", NumberUtils.formatDecimalPlain(12.5));
        assertEquals("S/ 12.50", NumberUtils.formatMoney(12.5));
        assertEquals("S/ 2.50", NumberUtils.formatMoney("2.5"));
    }

    @Test
    public void turnosEstadoYCompraEstado_formateanPreciosDecimalesCorrectamente() {
        TurnosConfig.TurnoEstado turno = new TurnosConfig.TurnoEstado(true, "07:00", "09:30", 2.50, "");
        assertEquals(2.50, turno.getPrecio(), 0.001);
        assertEquals("S/ 2.50", turno.getPrecioLabel());

        TicketCompraEstado estadoCompra = TicketCompraEstado.ready(15, 5.50);
        assertEquals(5.50, estadoCompra.getPrecioTurno(), 0.001);
        assertEquals("S/ 5.50", estadoCompra.getPrecioLabel());
    }

    @Test
    public void passwordValidator_validaCambioYRecuperacionConOtpYUnicode() {
        assertNull(PasswordValidator.validatePasswordChange("0000000001", "Mañana#2026", "Mañana#2026"));
        assertTrue(PasswordValidator.validatePasswordChange("123456", "12345", "12345") != null);
        assertTrue(PasswordValidator.validatePasswordChange("123456", "NuevaClave", "OtraClave") != null);
        assertTrue(PasswordValidator.validatePasswordChange("123456", "123456", "123456") != null);

        assertNull(PasswordValidator.validateRecovery("0000000001", "482917", "ClaveSegura1", "ClaveSegura1"));
        assertTrue(PasswordValidator.validateRecovery("0000000001", "12345", "ClaveSegura1", "ClaveSegura1") != null);
        assertTrue(PasswordValidator.validateRecovery("0000000001", "abc123", "ClaveSegura1", "ClaveSegura1") != null);
    }
}
