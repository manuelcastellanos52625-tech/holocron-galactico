package com.mpepe.holocron

import com.mpepe.holocron.data.mapper.aDoubleONull
import com.mpepe.holocron.data.mapper.idDesdeUrl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Verificaciones del Checkpoint 3.4. */
class MappersTest {
    @Test
    fun idDesdeUrl_extraeElId() {
        assertEquals(1, "https://swapi.dev/api/people/1/".idDesdeUrl())
        assertEquals(10, "https://swapi.dev/api/planets/10/".idDesdeUrl())
    }

    @Test
    fun aDoubleONull_limpiaLosDatos() {
        assertEquals(1358.0, "1,358".aDoubleONull())
        assertNull("unknown".aDoubleONull())
    }
}
