package ph.bettergov.kuyaj

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ph.bettergov.kuyaj.chat.Orchestrator
import ph.bettergov.kuyaj.chat.Reply
import ph.bettergov.kuyaj.kb.KbRecord
import ph.bettergov.kuyaj.kb.KnowledgeStore
import ph.bettergov.kuyaj.llm.LlmEngine
import java.io.File

/**
 * v4 calls search_kb for everything, greetings included ("turuan moko" got DTI registration steps). A message the
 * records have nothing on and that asks for no fact goes to the chat prompt without the search tool; a question the
 * records can answer still searches. Turns from src/test/resources/conversations.jsonl and kuya-j-evals cebuano_v4.
 */
class RouterTest {
    private val records = File("src/main/assets/kb").listFiles()!!.filter { it.name.endsWith(".json") }
        .flatMap { KbRecord.parseArray(it.readText()) }

    private class Model : LlmEngine {
        var searches = 0
        var chats = 0
        override val isReady = true
        override suspend fun generate(system: String, user: String, image: ByteArray?, onText: (String) -> Unit): String {
            if (system == Orchestrator.CHAT_SYSTEM_PROMPT) { chats++; return "Sige! Unsa imong gusto masayran?" }
            return "Ang bayad sa NBI clearance kay ₱160."
        }
        override suspend fun generateWithSearch(system: String, user: String, search: (String) -> String, onText: (String) -> Unit): String {
            searches++
            search(user.substringAfterLast("QUESTION: "))
            return "Ang bayad sa NBI clearance kay ₱160."
        }
    }

    private fun run(vararg turns: String): Pair<Model, Reply> = runBlocking {
        val model = Model()
        val o = Orchestrator(KnowledgeStore(records), llm = { model })
        var last: Reply? = null
        turns.forEach { last = o.reply(it) }
        model to last!!
    }

    @Test
    fun chatTurnsSkipTheSearchTool() {
        for (t in listOf("turuan moko", "tell me a joke", "ano kaya mong gawin?")) {
            val (model, reply) = run(t)
            assertEquals("$t searched", 0, model.searches)
            assertEquals(t, 1, model.chats)
            assertEquals(t, Reply.Kind.SYSTEM, reply.kind)
        }
        // "kumusta ka" has a fixed reply (Orchestrator.PERSONAL) and never reaches the model.
        val (model, reply) = run("kumusta ka kuya j")
        assertEquals(0, model.searches + model.chats)
        assertEquals(Orchestrator.SMALL_TALK_REPLY, reply.text)
    }

    @Test
    fun bisayaSmallTalkSkipsTheSearchTool() {
        // "imong" is one letter from "among" (a marker title), "naa" from "nea"; "pila" asks "how many" as often as "how much".
        for (t in listOf("Unsa imong mahimo?", "Unsa imong ganahan?", "Naa ka ba diha?", "Pila na imong edad?", "Kapoy kaayo ang pila sa munisipyo")) {
            assertEquals("$t searched", 0, run(t).first.searches)
        }
    }

    @Test
    fun aChatFollowUpSkipsItToo() {
        val (model, _) = run("turuan moko", "ng bisaya")
        assertEquals(0, model.searches)
    }

    @Test
    fun realQuestionsStillSearch() {
        for (t in listOf("Pila ang bayad sa NBI clearance?", "Unsa ang hotline sa MMDA?", "Kinsa ang presidente karon?")) {
            assertEquals(t, 1, run(t).first.searches)
        }
    }

    @Test
    fun followUpsAfterAnAnswerStillSearch() {
        // Alone, "what if it already expired?" matches no record; after a licence answer it is a licence question.
        val (model, _) = run("How do I renew my driver's license?", "what if it already expired?")
        assertEquals(2, model.searches)
        val (m2, _) = run("Pila ang bayad sa passport?", "unsa may requirements?")
        assertEquals(2, m2.searches)
    }
}
