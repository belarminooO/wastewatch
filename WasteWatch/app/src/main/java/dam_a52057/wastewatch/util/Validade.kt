package dam_a52057.wastewatch.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit

// Regras das datas de validade, usadas nos ecras e nas notificacoes
object Validade {

    // Conta dias do calendario e nao blocos de 24 horas
    fun diasRestantes(
        validade: Long,
        hoje: LocalDate = LocalDate.now(),
        zona: ZoneId = ZoneId.systemDefault()
    ): Long {
        val data = Instant.ofEpochMilli(validade).atZone(zona).toLocalDate()
        return ChronoUnit.DAYS.between(hoje, data)
    }

    // O calendario do Android devolve a meia-noite em UTC, aqui passa a ser a do telemovel
    fun dataEscolhida(millisUtc: Long, zona: ZoneId = ZoneId.systemDefault()): Long {
        val data = Instant.ofEpochMilli(millisUtc).atZone(ZoneOffset.UTC).toLocalDate()
        return data.atStartOfDay(zona).toInstant().toEpochMilli()
    }

    fun mensagem(nome: String, dias: Long): String = when {
        dias < 0 -> "$nome expirou há ${-dias} dia(s)!"
        dias == 0L -> "$nome expira hoje!"
        dias == 1L -> "$nome expira amanhã!"
        else -> "$nome expira em $dias dias!"
    }
}
