package com.dam.showstream

import com.dam.showstream.data.network.ShowDto
import com.dam.showstream.data.toEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class ShowMapperTest {
    @Test fun nullNameUsesReadableFallback() {
        val dto = ShowDto(1, null, null, null, null, null, null, null, null, null, null, null)
        assertEquals("Título no disponible", dto.toEntity().name)
    }
}
