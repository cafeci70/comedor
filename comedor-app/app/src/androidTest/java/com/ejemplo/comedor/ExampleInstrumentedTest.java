package com.ejemplo.comedor;

import android.content.Context;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

/**
 * Prueba instrumentada, que se ejecuta en un dispositivo o emulador Android.
 *
 * @see <a href="http://d.android.com/tools/testing">Documentación de pruebas</a>
 */
@RunWith(AndroidJUnit4.class)
public class ExampleInstrumentedTest {
    @Test
    public void useAppContext() {
        // Contexto de la aplicación bajo prueba.
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();

        assertEquals("com.ejemplo.comedor", appContext.getPackageName());
    }
}
