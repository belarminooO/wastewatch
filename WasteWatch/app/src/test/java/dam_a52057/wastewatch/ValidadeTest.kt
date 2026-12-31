package dam_a52057.wastewatch

import dam_a52057.wastewatch.util.Validade
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset

class ValidadeTest {

    private val lisboa = ZoneId.of("Europe/Lisbon")
    private val hoje = LocalDate.of(2026, 7, 10)

    private fun millis(data: LocalDateTime) = data.atZone(lisboa).toInstant().toEpochMilli()

    @Test
    fun ontemJaExpirou() {
        val ontem = millis(LocalDateTime.of(2026, 7, 9, 23, 0))
        assertEquals(-1, Validade.diasRestantes(ontem, hoje, lisboa))
    }

    @Test
    fun hojeEAmanhaContamPeloCalendario() {
        assertEquals(0, Validade.diasRestantes(millis(LocalDateTime.of(2026, 7, 10, 0, 0)), hoje, lisboa))
        assertEquals(1, Validade.diasRestantes(millis(LocalDateTime.of(2026, 7, 11, 0, 0)), hoje, lisboa))
    }

    @Test
    fun mudancaDaHoraNaoAlteraOsDias() {
        val antes = LocalDate.of(2026, 10, 24)
        val depois = millis(LocalDateTime.of(2026, 10, 26, 0, 0))
        assertEquals(2, Validade.diasRestantes(depois, antes, lisboa))
    }

    @Test
    fun aDataEscolhidaFicaNoDiaCertoEmTodosOsFusos() {
        val utc = LocalDate.of(2026, 7, 15).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
        for (nome in listOf("Europe/Lisbon", "Atlantic/Azores", "America/Sao_Paulo", "Asia/Tokyo")) {
            val zona = ZoneId.of(nome)
            assertEquals(nome, 5, Validade.diasRestantes(Validade.dataEscolhida(utc, zona), hoje, zona))
        }
    }

    @Test
    fun mensagens() {
        assertEquals("Leite expirou há 2 dia(s)!", Validade.mensagem("Leite", -2))
        assertEquals("Leite expira hoje!", Validade.mensagem("Leite", 0))
        assertEquals("Leite expira amanhã!", Validade.mensagem("Leite", 1))
        assertEquals("Leite expira em 2 dias!", Validade.mensagem("Leite", 2))
    }
}
