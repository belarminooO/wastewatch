package dam_a52057.wastewatch

import dam_a52057.wastewatch.util.Ingredientes
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IngredientesTest {

    @Test
    fun encontraOProdutoDoInventario() {
        assertTrue(Ingredientes.corresponde("Arroz Agulha (1 chávena) [Stock]", "Arroz Agulha"))
        assertTrue(Ingredientes.corresponde("Arroz (200 g) [Stock]", "Arroz Agulha"))
        assertTrue(Ingredientes.corresponde("LEITE meio gordo (1 l) [Stock]", "Leite"))
    }

    @Test
    fun palavrasParecidasNaoSaoIguais() {
        assertFalse(Ingredientes.corresponde("Salmão (2 postas) [Stock]", "Sal"))
        assertFalse(Ingredientes.corresponde("Pão (1) [Stock]", "Pãozinho"))
    }

    @Test
    fun aQuantidadeNaoContaComoNome() {
        assertFalse(Ingredientes.corresponde("Frango (2 colheres de molho) [Stock]", "Molho"))
    }

    @Test
    fun ingredientesBasicosNaoGastamStock() {
        assertFalse(Ingredientes.corresponde("Azeite (2 colheres) [Básico]", "Azeite"))
        assertFalse(Ingredientes.corresponde("", "Azeite"))
    }
}
