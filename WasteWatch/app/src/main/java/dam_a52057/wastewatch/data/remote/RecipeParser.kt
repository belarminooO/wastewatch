package dam_a52057.wastewatch.data.remote

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParseException

// Le a resposta do Gemini. A resposta pode vir incompleta, por isso tudo e verificado
object RecipeParser {

    private val gson = Gson()

    fun parse(texto: String?): List<RecipeAi> {
        if (texto.isNullOrBlank()) return emptyList()

        val json = texto.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")

        return try {
            val receitas = gson.fromJson(json, JsonObject::class.java)
                ?.get("recipes")
                ?.takeIf { it.isJsonArray }
                ?.asJsonArray
                ?: return emptyList()

            receitas.filter { it.isJsonObject }.mapNotNull { lerReceita(it.asJsonObject) }
        } catch (e: JsonParseException) {
            emptyList()
        }
    }

    // Uma receita sem titulo ou sem ingredientes nao serve
    private fun lerReceita(receita: JsonObject): RecipeAi? {
        val titulo = lerTexto(receita, "title")
        val ingredientes = lerLista(receita, "ingredients")
        if (titulo.isBlank() || ingredientes.isEmpty()) return null

        return RecipeAi(
            title = titulo,
            description = lerTexto(receita, "description"),
            ingredients = ingredientes,
            instructions = lerLista(receita, "instructions"),
            preparationTime = lerTexto(receita, "preparationTime"),
            difficulty = lerTexto(receita, "difficulty")
        )
    }

    private fun lerTexto(objeto: JsonObject, campo: String): String =
        objeto.get(campo)?.takeIf { it.isJsonPrimitive }?.asString ?: ""

    private fun lerLista(objeto: JsonObject, campo: String): List<String> =
        objeto.get(campo)
            ?.takeIf { it.isJsonArray }
            ?.asJsonArray
            ?.filter { it.isJsonPrimitive }
            ?.map { it.asString }
            ?: emptyList()
}
