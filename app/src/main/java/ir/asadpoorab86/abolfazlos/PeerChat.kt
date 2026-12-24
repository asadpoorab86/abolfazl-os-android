package ir.asadpoorab86.abolfazlos

import android.content.Context
import androidx.compose.runtime.*
import okhttp3.*
import org.json.JSONObject
import org.webrtc.*
import java.nio.ByteBuffer
import java.util.UUID
import java.util.concurrent.TimeUnit

/**
 * چت واقعی P2P سازگار با سایت: سیگنالینگ PeerJS Cloud + کانال داده WebRTC.
 * شناسه‌ها مثل سایت به شکل ABOL-XXXX هستند و پیام‌ها JSON با typeهای hello/msg/typing.
 */
class PeerChat(private val context: Context) {
    var myId by mutableStateOf(Prefs.getString("peer_id").ifBlank {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val id = "ABOL-" + (1..4).map { chars.random() }.joinToString("")
        Prefs.putString("peer_id", id); id
    })
    var status by mutableStateOf("قطع — برای اتصال دکمه شروع را بزن")
    var connectedPeer by mutableStateOf<String?>(null)
    var peerName by mutableStateOf("")
    var messages by mutableStateOf<List<ChatMsg>>(loadMessages())
    var typing by mutableStateOf(false)

    private var ws: WebSocket? = null
    private var factory: PeerConnectionFactory? = null
    private var pc: PeerConnection? = null
    private var channel: DataChannel? = null
    private var connectionId: String = ""
    private var remoteId: String = ""
    private var pendingCandidates = mutableListOf<IceCandidate>()
    private var remoteDescSet = false

    private fun loadMessages(): List<ChatMsg> {
        val saved = Prefs.getString("p2p_msgs")
        if (saved.isBlank()) return emptyList()
        return saved.split("\n").mapNotNull { line ->
            val p = line.split("|", limit = 4)
            if (p.size == 4) ChatMsg(p[0], p[1], p[2], p[3] == "1") else null
        }
    }
    private fun saveMessages() {
        Prefs.putString("p2p_msgs", messages.takeLast(200).joinToString("\n") {
            "${it.from}|${it.text.replace("\n", " ").replace("|", "/")}|${it.time}|${if (it.mine) 1 else 0}"
        })
    }
    private fun addMessage(m: ChatMsg) { messages = messages + m; saveMessages() }
    private fun now() = java.text.SimpleDateFormat("HH:mm", java.util.Locale.US).format(java.util.Date())
    private fun myName() = Prefs.getString("chat_name").ifBlank { "کاربر ابوالفضل" }

    fun start() {
        if (ws != null) return
        status = "در حال اتصال به شبکه P2P..."
        val token = UUID.randomUUID().toString().replace("-", "").take(16)
        val url = "wss://0.peerjs.com/peerjs?key=peerjs&id=$myId&token=$token"
        val client = OkHttpClient.Builder().pingInterval(20, TimeUnit.SECONDS).build()
        ws = client.newWebSocket(Request.Builder().url(url).build(), object : WebSocketListener() {
            override fun onMessage(webSocket: WebSocket, text: String) { handleSignal(text) }
            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                status = "خطا در اتصال به شبکه P2P؛ اینترنت را بررسی و دوباره تلاش کن"
                ws = null
            }
            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                if (status.contains("آنلاین")) status = "اتصال شبکه قطع شد؛ دوباره شروع کن"
                ws = null
            }
        })
    }

    fun stop() {
        try { channel?.close() } catch (_: Exception) {}
        try { pc?.close() } catch (_: Exception) {}
        try { ws?.close(1000, "bye") } catch (_: Exception) {}
        ws = null; pc = null; channel = null; connectedPeer = null
        status = "قطع — برای اتصال دکمه شروع را بزن"
    }

    private fun sendSignal(type: String, dst: String, payload: JSONObject) {
        val msg = JSONObject().put("type", type).put("src", myId).put("dst", dst).put("payload", payload)
        ws?.send(msg.toString())
    }

    private fun ensureFactory(): PeerConnectionFactory {
        factory?.let { return it }
        PeerConnectionFactory.initialize(
            PeerConnectionFactory.InitializationOptions.builder(context).createInitializationOptions()
        )
        val f = PeerConnectionFactory.builder().createPeerConnectionFactory()
        factory = f
        return f
    }

    private fun createPeerConnection(): PeerConnection? {
        val iceServers = listOf(
            PeerConnection.IceServer.builder("stun:stun.l.google.com:19302").createIceServer(),
            PeerConnection.IceServer.builder("turn:0.peerjs.com:3478")
                .setUsername("peerjs").setPassword("peerjsp").createIceServer()
        )
        val config = PeerConnection.RTCConfiguration(iceServers).apply {
            sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN
        }
        val observer = object : PeerConnection.Observer {
            override fun onIceCandidate(candidate: IceCandidate) {
                val payload = JSONObject()
                    .put("candidate", JSONObject()
                        .put("candidate", candidate.sdp)
                        .put("sdpMid", candidate.sdpMid)
                        .put("sdpMLineIndex", candidate.sdpMLineIndex))
                    .put("type", "data")
                    .put("connectionId", connectionId)
                sendSignal("CANDIDATE", remoteId, payload)
            }
            override fun onDataChannel(dc: DataChannel) { setupChannel(dc) }
            override fun onIceConnectionChange(state: PeerConnection.IceConnectionState) {
                when (state) {
                    PeerConnection.IceConnectionState.CONNECTED, PeerConnection.IceConnectionState.COMPLETED ->
                        status = "آنلاین // P2P READY — متصل به $remoteId 🔐"
                    PeerConnection.IceConnectionState.DISCONNECTED, PeerConnection.IceConnectionState.FAILED -> {
                        connectedPeer = null
                        status = "ارتباط با طرف مقابل قطع شد"
                    }
                    else -> {}
                }
            }
            override fun onSignalingChange(s: PeerConnection.SignalingState) {}
            override fun onIceConnectionReceivingChange(b: Boolean) {}
            override fun onIceGatheringChange(s: PeerConnection.IceGatheringState) {}
            override fun onIceCandidatesRemoved(c: Array<out IceCandidate>) {}
            override fun onAddStream(s: MediaStream) {}
            override fun onRemoveStream(s: MediaStream) {}
            override fun onRenegotiationNeeded() {}
            override fun onAddTrack(r: RtpReceiver, s: Array<out MediaStream>) {}
        }
        return ensureFactory().createPeerConnection(config, observer)
    }

    private fun setupChannel(dc: DataChannel) {
        channel = dc
        dc.registerObserver(object : DataChannel.Observer {
            override fun onBufferedAmountChange(amount: Long) {}
            override fun onStateChange() {
                if (dc.state() == DataChannel.State.OPEN) {
                    connectedPeer = remoteId
                    status = "آنلاین // P2P READY — متصل به $remoteId 🔐"
                    sendData(JSONObject().put("type", "hello").put("name", myName()))
                    addMessage(ChatMsg("سیستم", "اتصال رمزنگاری‌شده با $remoteId برقرار شد 🔐", now(), false))
                    Feedback.play(context)
                } else if (dc.state() == DataChannel.State.CLOSED) {
                    connectedPeer = null
                    status = "ارتباط طرف مقابل قطع شد"
                }
            }
            override fun onMessage(buffer: DataChannel.Buffer) {
                val bytes = ByteArray(buffer.data.remaining())
                buffer.data.get(bytes)
                val text = String(bytes, Charsets.UTF_8)
                try {
                    val obj = JSONObject(text)
                    when (obj.optString("type")) {
                        "hello" -> { peerName = obj.optString("name", remoteId) }
                        "msg" -> {
                            typing = false
                            val sender = peerName.ifBlank { remoteId }
                            addMessage(ChatMsg(sender, obj.optString("text"), obj.optString("time", now()), false))
                            Feedback.play(context)
                            Notifications.show(context, "پیام جدید از $sender 💬", obj.optString("text"))
                        }
                        "typing" -> typing = true
                    }
                } catch (_: Exception) {
                    addMessage(ChatMsg(peerName.ifBlank { remoteId }, text, now(), false))
                }
            }
        })
    }

    private fun sendData(obj: JSONObject) {
        val bytes = obj.toString().toByteArray(Charsets.UTF_8)
        channel?.send(DataChannel.Buffer(ByteBuffer.wrap(bytes), false))
    }

    fun connectTo(targetRaw: String) {
        val target = targetRaw.trim().uppercase()
        if (target.isBlank() || target == myId) { status = "شناسه معتبر طرف مقابل را وارد کن (نه شناسه خودت)"; return }
        if (ws == null) { start(); status = "اول به شبکه وصل می‌شوم؛ چند ثانیه بعد دوباره دکمه اتصال را بزن"; return }
        remoteId = target
        connectionId = "dc_" + UUID.randomUUID().toString().replace("-", "").take(12)
        remoteDescSet = false; pendingCandidates.clear()
        pc = createPeerConnection()
        val init = DataChannel.Init().apply { ordered = true }
        val dc = pc!!.createDataChannel("data", init)
        setupChannel(dc)
        status = "در حال برقراری ارتباط با $target..."
        pc!!.createOffer(object : SdpObserver {
            override fun onCreateSuccess(desc: SessionDescription) {
                pc!!.setLocalDescription(SimpleSdpObserver(), desc)
                val payload = JSONObject()
                    .put("sdp", JSONObject().put("type", "offer").put("sdp", desc.description))
                    .put("type", "data")
                    .put("connectionId", connectionId)
                    .put("label", "data")
                    .put("reliable", true)
                    .put("serialization", "json")
                    .put("browser", "android")
                sendSignal("OFFER", remoteId, payload)
            }
            override fun onCreateFailure(error: String) { status = "خطا در ساخت پیشنهاد اتصال: $error" }
            override fun onSetSuccess() {}
            override fun onSetFailure(error: String) {}
        }, MediaConstraints())
    }

    private fun handleSignal(text: String) {
        try {
            val msg = JSONObject(text)
            when (msg.optString("type")) {
                "OPEN" -> status = "آنلاین // P2P READY — شناسه تو: $myId"
                "ID-TAKEN" -> {
                    status = "این شناسه گرفته شده؛ شناسه جدید ساخته شد، دوباره شروع کن"
                    Prefs.putString("peer_id", "")
                    val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
                    myId = "ABOL-" + (1..4).map { chars.random() }.joinToString("")
                    Prefs.putString("peer_id", myId)
                    ws?.close(1000, "id-taken"); ws = null
                }
                "EXPIRE", "LEAVE" -> { connectedPeer = null; status = "طرف مقابل آنلاین نیست یا ارتباط قطع شد" }
                "OFFER" -> {
                    remoteId = msg.optString("src")
                    val payload = msg.getJSONObject("payload")
                    connectionId = payload.optString("connectionId")
                    val sdp = payload.getJSONObject("sdp").getString("sdp")
                    remoteDescSet = false; pendingCandidates.clear()
                    pc = createPeerConnection()
                    pc!!.setRemoteDescription(object : SdpObserver {
                        override fun onSetSuccess() {
                            remoteDescSet = true
                            pendingCandidates.forEach { pc!!.addIceCandidate(it) }
                            pendingCandidates.clear()
                            pc!!.createAnswer(object : SdpObserver {
                                override fun onCreateSuccess(desc: SessionDescription) {
                                    pc!!.setLocalDescription(SimpleSdpObserver(), desc)
                                    val answerPayload = JSONObject()
                                        .put("sdp", JSONObject().put("type", "answer").put("sdp", desc.description))
                                        .put("type", "data")
                                        .put("connectionId", connectionId)
                                        .put("browser", "android")
                                    sendSignal("ANSWER", remoteId, answerPayload)
                                }
                                override fun onCreateFailure(error: String) { status = "خطا در پاسخ اتصال: $error" }
                                override fun onSetSuccess() {}
                                override fun onSetFailure(error: String) {}
                            }, MediaConstraints())
                        }
                        override fun onSetFailure(error: String) { status = "خطا در دریافت پیشنهاد: $error" }
                        override fun onCreateSuccess(desc: SessionDescription) {}
                        override fun onCreateFailure(error: String) {}
                    }, SessionDescription(SessionDescription.Type.OFFER, sdp))
                    status = "درخواست اتصال از $remoteId رسید؛ در حال برقراری... 🔐"
                }
                "ANSWER" -> {
                    val sdp = msg.getJSONObject("payload").getJSONObject("sdp").getString("sdp")
                    pc?.setRemoteDescription(object : SdpObserver {
                        override fun onSetSuccess() {
                            remoteDescSet = true
                            pendingCandidates.forEach { pc!!.addIceCandidate(it) }
                            pendingCandidates.clear()
                        }
                        override fun onSetFailure(error: String) { status = "خطا در پاسخ طرف مقابل: $error" }
                        override fun onCreateSuccess(desc: SessionDescription) {}
                        override fun onCreateFailure(error: String) {}
                    }, SessionDescription(SessionDescription.Type.ANSWER, sdp))
                }
                "CANDIDATE" -> {
                    val cand = msg.getJSONObject("payload").getJSONObject("candidate")
                    val ice = IceCandidate(
                        cand.optString("sdpMid"),
                        cand.optInt("sdpMLineIndex"),
                        cand.getString("candidate")
                    )
                    if (remoteDescSet) pc?.addIceCandidate(ice) else pendingCandidates.add(ice)
                }
            }
        } catch (_: Exception) { }
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        if (connectedPeer == null) { status = "اول به طرف مقابل وصل شو، بعد پیام بفرست"; return }
        sendData(JSONObject().put("type", "msg").put("text", text).put("time", now()))
        addMessage(ChatMsg(myName(), text, now(), true))
    }

    fun sendTyping() {
        if (connectedPeer != null) sendData(JSONObject().put("type", "typing"))
    }

    fun clearMessages() { messages = emptyList(); Prefs.putString("p2p_msgs", "") }
}

class SimpleSdpObserver : SdpObserver {
    override fun onCreateSuccess(desc: SessionDescription) {}
    override fun onCreateFailure(error: String) {}
    override fun onSetSuccess() {}
    override fun onSetFailure(error: String) {}
}
