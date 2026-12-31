package dam_a52057.wastewatch

import dam_a52057.wastewatch.util.Codigos
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CodigosTest {

    @Test
    fun conviteTemSeisCaracteresFaceisDeLer() {
        val codigos = List(2000) { Codigos.novoConvite() }
        assertTrue(codigos.all { it.matches(Regex("[A-HJ-NP-Z2-9]{6}")) })
        assertTrue(codigos.toSet().size > 1990)
    }

    @Test
    fun conviteEscritoComEspacosOuMinusculasEAceite() {
        assertEquals("AB23CD", Codigos.limparConvite(" ab23cd "))
    }

    @Test
    fun soAceitaCodigosDeProdutos() {
        listOf("12345678", "123456789012", "5601009974764", "12345678901231").forEach {
            assertTrue(it, Codigos.codigoBarrasValido(it))
        }
        listOf("", "123", "https://exemplo.pt", "56010099747a4", "../../usuario", "1234567&").forEach {
            assertFalse(it, Codigos.codigoBarrasValido(it))
        }
    }
}
