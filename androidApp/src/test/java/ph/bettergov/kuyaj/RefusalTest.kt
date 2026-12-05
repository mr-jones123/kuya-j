package ph.bettergov.kuyaj

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ph.bettergov.kuyaj.chat.Orchestrator
import ph.bettergov.kuyaj.chat.Reply
import ph.bettergov.kuyaj.kb.KbRecord
import ph.bettergov.kuyaj.kb.KnowledgeStore
import ph.bettergov.kuyaj.llm.LlmEngine
import java.io.File

/**
 * A model handed the right records sometimes refuses in words no phrase list knows ("Wala ko kahibalo.").
 * For a fee or hotline question, a reply that states none of the records' amounts or numbers is no answer:
 * it must not reach the screen as an answer with source cards.
 */
class RefusalTest {
    private val records = File("src/main/assets/kb").listFiles()!!.filter { it.name.endsWith(".json") }
        .flatMap { KbRecord.parseArray(it.readText()) }

    /** Searches [keywords] in tool mode, then says [reply]; the context-mode retry gets the same reply. */
    private fun ask(question: String, keywords: String, reply: String): Reply = runBlocking {
        val model = object : LlmEngine {
            override val isReady = true
            override suspend fun generate(system: String, user: String, image: ByteArray?, onText: (String) -> Unit) = reply
            override suspend fun generateWithSearch(system: String, user: String, search: (String) -> String, onText: (String) -> Unit): String {
                search(keywords); return reply
            }
        }
        Orchestrator(KnowledgeStore(records), llm = { model }).reply(question)
    }

    @Test
    fun aHotlineRefusalShowsNoSources() {
        val r = ask("Ano ang hotline ng PhilHealth?", "PhilHealth hotline", "Wala akong nakasaad na hotline ng PhilHealth.")
        assertNotEquals(r.text, Reply.Kind.MODEL, r.kind)
        assertTrue(r.sources.map { it.id }.toString(), r.sources.isEmpty())
    }

    @Test
    fun aFeeRefusalShowsNoSources() {
        val r = ask("Pila ang bayad sa passport?", "passport fee", "Wala ko kahibalo.")
        assertNotEquals(r.text, Reply.Kind.MODEL, r.kind)
        assertTrue(r.sources.map { it.id }.toString(), r.sources.isEmpty())
    }

    @Test
    fun aHowManyQuestionIsNotAFeeQuestion() {
        // Cebuano "pila" asks "how much" and "how many": "pila ka adlaw" wants days, not pesos. Seen in the Bisaya eval,
        // where the correct "10 working days" answer was turned into the offer list.
        val r = ask("Pila ka adlaw mahuman ang passport?", "passport processing time",
            "Ang passport mahuman sulod sa 10 working days sa Metro Manila (NCR) o 12 working days sa gawas sa NCR.")
        assertEquals(r.text, Reply.Kind.MODEL, r.kind)
        assertTrue(r.sources.map { it.id }.toString(), r.sources.isNotEmpty())
    }

    @Test
    fun aFeeAnswerKeepsItsSources() {
        val r = ask("Pila ang bayad sa passport?", "passport fee", "Ang bayad sa passport kay ₱950 sa regular processing.")
        assertEquals(r.text, Reply.Kind.MODEL, r.kind)
        assertEquals("bg-guide-passport-what-it-costs", r.sources.firstOrNull()?.id)
    }
}
