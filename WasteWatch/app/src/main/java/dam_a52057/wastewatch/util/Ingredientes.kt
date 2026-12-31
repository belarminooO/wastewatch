package dam_a52057.wastewatch.util

// Compara os ingredientes de uma receita com os produtos do inventario
object Ingredientes {

    // "Arroz Agulha (1 chávena) [Stock]" passa a "arroz", "agulha"
    private fun palavras(texto: String): List<String> =
        texto.lowercase()
            .replace(Regex("\\(.*?\\)|\\[.*?]"), " ")
            .split(Regex("[^\\p{L}\\p{N}]+"))
            .filter { it.isNotBlank() }

    // Compara palavras inteiras, para "Sal" nao ser igual a "Salmão"
    fun corresponde(ingrediente: String, produto: String): Boolean {
        if (ingrediente.contains("[Básico]", ignoreCase = true)) return false

        val a = palavras(ingrediente)
        val b = palavras(produto)
        if (a.isEmpty() || b.isEmpty()) return false

        return a.containsAll(b) || b.containsAll(a)
    }
}
