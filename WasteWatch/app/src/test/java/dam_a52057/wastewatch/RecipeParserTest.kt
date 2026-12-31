package dam_a52057.wastewatch

import dam_a52057.wastewatch.data.remote.RecipeParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeParserTest {

    private val receita = """{"title":"Sopa","ingredients":["Couve [Stock]"],"instructions":["Cozer"],"difficulty":"Fácil"}"""

    @Test
    fun leUmaRespostaNormal() {
        val receitas = RecipeParser.parse("""{"recipes":[$receita]}""")
        assertEquals("Sopa", receitas.single().title)
        assertEquals("", receitas.single().preparationTime)
    }

    @Test
    fun aceitaBlocoDeCodigo() {
        assertEquals(1, RecipeParser.parse("```json\n{\"recipes\":[$receita]}\n```").size)
    }

    @Test
    fun ignoraReceitasIncompletas() {
        val json = """{"recipes":[$receita, {}, null, 3, {"title":"X"}, {"title":null,"ingredients":["a"]}, {"title":"Y","ingredients":"a"}]}"""
        assertEquals(1, RecipeParser.parse(json).size)
    }

    @Test
    fun respostaInvalidaNaoFechaAAplicacao() {
        listOf(null, "", "ola", "[]", "{}", "{\"recipes\":null}", "{\"recipes\":3}", "{\"recipes\":[").forEach {
            assertTrue(it.toString(), RecipeParser.parse(it).isEmpty())
        }
    }
}
