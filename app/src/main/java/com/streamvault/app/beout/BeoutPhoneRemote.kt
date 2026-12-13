package com.streamvault.app.beout

import android.app.Instrumentation
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.view.KeyEvent
import java.io.BufferedInputStream
import java.net.Inet4Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import java.security.SecureRandom
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * beOUT: control the app from a phone on the same Wi-Fi. A small page on the TV (plain HTTP on the local
 * network, a random secret in the address shown as a QR code) sends remote keys and typed text into the
 * app. Keys only reach beOUT's own window, so it works while beOUT is open. Stops when turned off or the
 * app process ends.
 */
object BeoutPhoneRemote {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val instrumentation by lazy { Instrumentation() }
    private var server: ServerSocket? = null
    private var job: Job? = null
    private var secret = ""

    private val _url = MutableStateFlow<String?>(null)
    /** The address to open on the phone, or null when the remote is off. */
    val url: StateFlow<String?> = _url.asStateFlow()

    /** Starts the remote; returns false when the TV is not on Wi-Fi or Ethernet. */
    @Synchronized
    fun start(context: Context): Boolean {
        if (server != null) return true
        val address = lanAddress(context.applicationContext) ?: return false
        val socket = runCatching {
            ServerSocket().apply { bind(InetSocketAddress(InetAddress.getByName(address), 0), 8) }
        }.getOrNull() ?: return false
        secret = randomSecret()
        server = socket
        _url.value = "http://$address:${socket.localPort}/$secret"
        job = scope.launch {
            while (isActive && !socket.isClosed) {
                val client = runCatching { socket.accept() }.getOrNull() ?: break
                launch { runCatching { handle(client) }; runCatching { client.close() } }
            }
        }
        return true
    }

    @Synchronized
    fun stop() {
        job?.cancel()
        job = null
        runCatching { server?.close() }
        server = null
        _url.value = null
    }

    private fun handle(client: Socket) {
        client.soTimeout = 5_000
        val input = BufferedInputStream(client.getInputStream())
        val requestLine = readLine(input) ?: return
        while (true) {
            val line = readLine(input) ?: break
            if (line.isEmpty()) break
        }
        val target = requestLine.split(' ').getOrNull(1).orEmpty()
        val path = target.substringBefore('?')
        val query = target.substringAfter('?', "")
        val params = query.split('&').filter { it.contains('=') }.associate {
            it.substringBefore('=') to URLDecoder.decode(it.substringAfter('='), "UTF-8")
        }
        when (path) {
            "/$secret" -> respond(client, 200, "text/html; charset=utf-8", PAGE)
            "/$secret/k" -> {
                val code = KEYS[params["c"]]
                if (code != null) runCatching { instrumentation.sendKeyDownUpSync(code) }
                respond(client, if (code != null) 204 else 400, "text/plain", "")
            }
            "/$secret/t" -> {
                val text = params["s"].orEmpty().take(200)
                if (text.isNotEmpty()) runCatching { instrumentation.sendStringSync(text) }
                respond(client, 204, "text/plain", "")
            }
            else -> respond(client, 404, "text/plain", "")
        }
    }

    private val KEYS = mapOf(
        "up" to KeyEvent.KEYCODE_DPAD_UP,
        "down" to KeyEvent.KEYCODE_DPAD_DOWN,
        "left" to KeyEvent.KEYCODE_DPAD_LEFT,
        "right" to KeyEvent.KEYCODE_DPAD_RIGHT,
        "ok" to KeyEvent.KEYCODE_DPAD_CENTER,
        "back" to KeyEvent.KEYCODE_BACK,
        "menu" to KeyEvent.KEYCODE_MENU,
        "play" to KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
        "rew" to KeyEvent.KEYCODE_MEDIA_REWIND,
        "ff" to KeyEvent.KEYCODE_MEDIA_FAST_FORWARD,
        "chup" to KeyEvent.KEYCODE_CHANNEL_UP,
        "chdown" to KeyEvent.KEYCODE_CHANNEL_DOWN,
        "del" to KeyEvent.KEYCODE_DEL,
        "guide" to KeyEvent.KEYCODE_GUIDE,
        "info" to KeyEvent.KEYCODE_INFO
    )

    private fun respond(client: Socket, status: Int, type: String, body: String) {
        val bytes = body.toByteArray(StandardCharsets.UTF_8)
        val reason = when (status) { 200 -> "OK"; 204 -> "No Content"; 400 -> "Bad Request"; else -> "Not Found" }
        val header = "HTTP/1.1 $status $reason\r\nContent-Type: $type\r\nContent-Length: ${bytes.size}\r\n" +
            "Cache-Control: no-store\r\nReferrer-Policy: no-referrer\r\nX-Content-Type-Options: nosniff\r\n" +
            "Content-Security-Policy: default-src 'none'; style-src 'unsafe-inline'; script-src 'unsafe-inline'; connect-src 'self'; frame-ancestors 'none'\r\n" +
            "Connection: close\r\n\r\n"
        val out = client.getOutputStream()
        out.write(header.toByteArray(StandardCharsets.US_ASCII))
        out.write(bytes)
        out.flush()
    }

    private fun readLine(input: BufferedInputStream): String? {
        val sb = StringBuilder()
        while (true) {
            val b = input.read()
            if (b == -1) return if (sb.isEmpty()) null else sb.toString()
            if (b == '\n'.code) return sb.toString().trimEnd('\r')
            if (sb.length > 4096) return null
            sb.append(b.toChar())
        }
    }

    private fun randomSecret(): String {
        val chars = "abcdefghijkmnpqrstuvwxyz23456789"
        val random = SecureRandom()
        return (1..12).map { chars[random.nextInt(chars.length)] }.joinToString("")
    }

    private fun lanAddress(context: Context): String? {
        val connectivity = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val active = connectivity?.activeNetwork
        val caps = active?.let(connectivity::getNetworkCapabilities)
        if (caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) != true &&
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) != true) return null
        return connectivity.getLinkProperties(active)?.linkAddresses?.mapNotNull { it.address as? Inet4Address }
            ?.firstOrNull { !it.isLoopbackAddress && !it.isLinkLocalAddress }?.hostAddress
            ?: NetworkInterface.getNetworkInterfaces()?.toList()?.asSequence()
                ?.filter { it.name.startsWith("wlan") || it.name.startsWith("eth") }
                ?.flatMap { it.inetAddresses.toList().asSequence() }
                ?.filterIsInstance<Inet4Address>()
                ?.firstOrNull { !it.isLoopbackAddress && !it.isLinkLocalAddress }?.hostAddress
    }

    private val PAGE = """<!DOCTYPE html><html><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1,user-scalable=no">
<title>beOUT Remote</title><style>
*{box-sizing:border-box;-webkit-tap-highlight-color:transparent}
body{margin:0;min-height:100vh;background:#0B0817;color:#F5F3FF;font-family:system-ui,sans-serif;display:flex;flex-direction:column;align-items:center;padding:18px}
h1{font-size:22px;margin:6px 0 18px;font-weight:400}h1 b{font-weight:700}h1 span{color:#B87BF4}
.pad{display:grid;grid-template-columns:repeat(3,84px);grid-template-rows:repeat(3,84px);gap:10px;margin-bottom:18px}
button{border:0;border-radius:18px;background:#201A3A;color:#F5F3FF;font-size:22px;font-weight:600}
button:active{background:#7552D2}
.ok{background:#7552D2;border-radius:50%}
.row{display:flex;gap:10px;margin-bottom:10px;width:272px}.row button{flex:1;height:56px;font-size:15px}
.t{display:flex;gap:8px;width:272px;margin-top:8px}.t input{flex:1;height:48px;border-radius:14px;border:1px solid #3A2F66;background:#18132D;color:#F5F3FF;padding:0 12px;font-size:16px}
.t button{width:72px;font-size:15px}
</style></head><body>
<h1><span>be</span><b>OUT</b> Remote</h1>
<div class="pad"><i></i><button data-k="up">&#9650;</button><i></i>
<button data-k="left">&#9664;</button><button class="ok" data-k="ok">OK</button><button data-k="right">&#9654;</button>
<i></i><button data-k="down">&#9660;</button><i></i></div>
<div class="row"><button data-k="back">&#8617;</button><button data-k="menu">&#9776;</button><button data-k="info">i</button></div>
<div class="row"><button data-k="rew">&#9194;</button><button data-k="play">&#9199;</button><button data-k="ff">&#9193;</button></div>
<div class="row"><button data-k="chdown">CH &#8722;</button><button data-k="guide">EPG</button><button data-k="chup">CH +</button></div>
<div class="t"><input id="s" placeholder="Type / &#1575;&#1603;&#1578;&#1576;"><button id="g">&#10148;</button></div>
<div class="row" style="margin-top:8px"><button data-k="del">&#9003;</button></div>
<script>
const base=location.pathname;
function k(c){fetch(base+'/k?c='+c).catch(()=>{});if(navigator.vibrate)navigator.vibrate(12)}
document.querySelectorAll('[data-k]').forEach(b=>b.addEventListener('click',()=>k(b.dataset.k)));
document.getElementById('g').addEventListener('click',()=>{const i=document.getElementById('s');if(!i.value)return;fetch(base+'/t?s='+encodeURIComponent(i.value)).catch(()=>{});i.value=''});
</script></body></html>"""
}
