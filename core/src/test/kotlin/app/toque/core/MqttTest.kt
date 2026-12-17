package app.toque.core

import app.toque.core.json.Json
import app.toque.core.json.obj
import app.toque.core.machine.JobState
import app.toque.core.machine.LinkState
import app.toque.core.machine.Snapshot
import app.toque.core.mqtt.MiniMqtt
import app.toque.core.mqtt.RobotStatus
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.DataInputStream
import java.net.ServerSocket
import kotlin.concurrent.thread

class MqttTest {
    /** Courtier factice : accepte la connexion, puis note les paquets reçus (type, contenu). */
    private fun broker(code: Int, packets: MutableList<Pair<Int, ByteArray>>, count: Int): Pair<Int, Thread> {
        val server = ServerSocket(0)
        val t = thread {
            server.use { srv ->
                srv.accept().use { s ->
                    val input = DataInputStream(s.getInputStream())
                    fun read(): Pair<Int, ByteArray> {
                        val type = input.readUnsignedByte()
                        var len = 0; var mul = 1
                        while (true) { val d = input.readUnsignedByte(); len += (d and 0x7F) * mul; if (d and 0x80 == 0) break; mul *= 128 }
                        return type to ByteArray(len).also { input.readFully(it) }
                    }
                    packets += read()
                    s.getOutputStream().apply { write(byteArrayOf(0x20, 2, 0, code.toByte())); flush() }
                    repeat(count) { packets += read() }
                }
            }
        }
        return server.localPort to t
    }

    @Test fun connectsWithWillAndCredentialsThenPublishesRetained() {
        val packets = java.util.Collections.synchronizedList(ArrayList<Pair<Int, ByteArray>>())
        val (port, t) = broker(0, packets, 2)
        val m = MiniMqtt("127.0.0.1", port, "camybrith-test", "ha", "secret", "camybrith/availability")
        m.connect()
        m.publish("camybrith/weight", "195")
        m.ping()
        t.join(5_000)
        m.close()
        val connect = String(packets[0].second, Charsets.ISO_8859_1)
        assertEquals(0x10, packets[0].first)
        assertTrue(connect.contains("MQTT") && connect.contains("camybrith/availability") && connect.contains("offline"))
        assertTrue(connect.contains("ha") && connect.contains("secret"))
        assertEquals(0xE6, packets[0].second[7].toInt() and 0xFF) // nom, mot de passe, testament conservé, session propre
        assertEquals(0x31, packets[1].first) // PUBLISH conservé
        assertTrue(String(packets[1].second).endsWith("camybrith/weight195"))
        assertEquals(0xC0, packets[2].first)
    }

    @Test(expected = java.io.IOException::class) fun refusedCredentialsFail() {
        val (port, _) = broker(5, ArrayList(), 0)
        MiniMqtt("127.0.0.1", port, "x", "bad", "bad").connect()
    }

    @Test fun longPayloadUsesMultiByteLength() {
        val p = MiniMqtt.packet(0x30, ByteArray(300))
        assertEquals(0x30, p[0].toInt())
        assertEquals(0xAC, p[1].toInt() and 0xFF)
        assertEquals(0x02, p[2].toInt())
        assertEquals(303, p.size)
    }

    /** Une photo de 400 px en base64 dépasse 16 Ko : l'entête doit passer à trois octets. */
    @Test fun photoPayloadUsesThreeByteLength() {
        val body = ByteArray(100_000) { (it % 251).toByte() }
        val p = MiniMqtt.packet(0x30, body)
        assertEquals(0x30, p[0].toInt())
        assertEquals(0xA0, p[1].toInt() and 0xFF)
        assertEquals(0x8D, p[2].toInt() and 0xFF)
        assertEquals(0x06, p[3].toInt() and 0xFF)
        assertEquals(100_004, p.size)
        assertArrayEquals(body, p.copyOfRange(4, p.size))
    }

    @Test fun publishesPhotoLargerThan16KB() {
        val packets = java.util.Collections.synchronizedList(ArrayList<Pair<Int, ByteArray>>())
        val (port, t) = broker(0, packets, 1)
        val m = MiniMqtt("127.0.0.1", port, "camybrith-test")
        m.connect()
        val photo = "A".repeat(100_000)
        m.publish("camybrith/recipe_image", photo)
        t.join(5_000)
        m.close()
        assertEquals(0x31, packets[1].first) // PUBLISH conservé
        assertTrue(String(packets[1].second).endsWith("camybrith/recipe_image$photo"))
    }

    @Test fun statusFollowsTheMachine() {
        val ready = Snapshot(link = LinkState.READY, weightG = 195, actualTempC = 42, lidOpen = true)
        assertEquals("idle", RobotStatus.status(ready))
        assertEquals("disconnected", RobotStatus.status(Snapshot()))
        assertEquals("fault", RobotStatus.status(ready.copy(faultCode = "ECHO_MISMATCH")))
        assertEquals("paused", RobotStatus.status(ready.copy(jobState = JobState.PAUSED.name)))
        val running = ready.copy(jobState = JobState.RUNNING.name, jobLabel = "Cuisson", speedLevel = 2, targetTempC = 90, remainingMs = 61_500)
        val v = RobotStatus.values(running)
        assertEquals("running", v["status"])
        assertEquals("Cuisson", v["program"])
        assertEquals("62", v["remaining"])
        assertEquals("195", v["weight"])
        assertEquals("ON", v["lid"])
        assertEquals("0", RobotStatus.values(ready)["speed"])
    }

    @Test fun discoveryDescribesEverySensor() {
        val d = RobotStatus.discovery("camybrith", "1.4.0", "Monsieur Cuisine Smart")
        assertEquals(15, d.size)
        val lid = Json.parse(d.getValue("homeassistant/binary_sensor/camybrith_camybrith/lid/config")).obj()
        assertEquals("camybrith/lid", lid["state_topic"])
        assertEquals("opening", lid["device_class"])
        val w = Json.parse(d.getValue("homeassistant/sensor/camybrith_camybrith/weight/config")).obj()
        assertEquals("g", w["unit_of_measurement"])
        assertEquals("camybrith/availability", w["availability_topic"])
    }

    @Test fun recipeStateFollowsTheGuidedRecipe() {
        val ready = Snapshot(link = LinkState.READY)
        val r = RobotStatus.ActiveRecipe("Risotto", 2, 12, "Ajoutez  le\nriz")
        val none = RobotStatus.recipeValues(null, ready)
        assertEquals("none", none["recipe"])
        assertEquals("none", none["recipe_state"])
        assertEquals("none", none["recipe_step"])
        assertEquals("none", none["recipe_step_text"])
        val waiting = RobotStatus.recipeValues(r, ready)
        assertEquals("Risotto", waiting["recipe"])
        assertEquals("waiting", waiting["recipe_state"])
        assertEquals("3/12", waiting["recipe_step"])
        assertEquals("Ajoutez le riz", waiting["recipe_step_text"])
        assertEquals("running", RobotStatus.recipeState(r, ready.copy(jobState = JobState.RUNNING.name)))
        assertEquals("paused", RobotStatus.recipeState(r, ready.copy(jobState = JobState.PAUSED.name)))
        assertEquals("waiting", RobotStatus.recipeState(r, null))
        val long = RobotStatus.recipeValues(r.copy(title = "x".repeat(400)), ready)
        assertEquals(RobotStatus.MAX_STATE, long.getValue("recipe").length)
    }

    @Test fun recipePhotoIsAnImageEntity() {
        val d = RobotStatus.discovery("camybrith", "1.5.0", "Monsieur Cuisine Smart")
        val img = Json.parse(d.getValue("homeassistant/image/camybrith_camybrith/recipe_image/config")).obj()
        assertEquals("camybrith/recipe_image", img["image_topic"])
        assertEquals("b64", img["image_encoding"])
        assertEquals("image/jpeg", img["content_type"])
        assertEquals(null, img["state_topic"])
        val state = Json.parse(d.getValue("homeassistant/sensor/camybrith_camybrith/recipe_state/config")).obj()
        assertEquals("camybrith/recipe_state", state["state_topic"])
    }

    @Test fun shoppingListIsASensorWithItemsAsAttributes() {
        val d = RobotStatus.discovery("camybrith", "1.6.0", "Monsieur Cuisine Smart")
        val cfg = Json.parse(d.getValue("homeassistant/sensor/camybrith_camybrith/shopping_list/config")).obj()
        assertEquals("camybrith/shopping_list", cfg["state_topic"])
        assertEquals("camybrith/shopping_list_items", cfg["json_attributes_topic"])
        val v = RobotStatus.shoppingValues(listOf("500 g farine", "5 œufs"))
        assertEquals("2", v.getValue("shopping_list"))
        assertEquals(listOf("500 g farine", "5 œufs"), Json.parse(v.getValue("shopping_list_items")).obj()["items"])
    }
}
