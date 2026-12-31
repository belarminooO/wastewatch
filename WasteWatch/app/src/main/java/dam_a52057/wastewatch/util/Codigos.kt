package dam_a52057.wastewatch.util

import java.security.SecureRandom

// Codigos de barras e codigos de convite
object Codigos {

    // Sem letras e numeros parecidos (0 e O, 1 e I)
    private const val LETRAS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    private const val TAMANHO_CONVITE = 6
    private val random = SecureRandom()

    fun novoConvite(): String =
        (1..TAMANHO_CONVITE).map { LETRAS[random.nextInt(LETRAS.length)] }.joinToString("")

    fun limparConvite(texto: String): String = texto.trim().uppercase()

    // So aceita os tamanhos usados em produtos: EAN-8, UPC-A, EAN-13 e GTIN-14
    fun codigoBarrasValido(codigo: String): Boolean =
        codigo.length in listOf(8, 12, 13, 14) && codigo.all { it in '0'..'9' }
}
