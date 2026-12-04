package com.vip.chat

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.*
import java.io.BufferedInputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket

class MainActivity : Activity() {
    private lateinit var web: WebView
    private val port = 18734

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        startServer()
        web = WebView(this)
        setContentView(web)
        val s = web.settings
        s.javaScriptEnabled = true
        s.domStorageEnabled = true
        s.databaseEnabled = true
        s.mediaPlaybackRequiresUserGesture = false
        s.allowFileAccess = false
        web.webChromeClient = object : WebChromeClient() {
            override fun onPermissionRequest(r: PermissionRequest) {
                runOnUiThread { r.grant(r.resources) }
            }
        }
        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(v: WebView, req: WebResourceRequest): Boolean {
                val u = req.url
                if (u.host == "localhost" && u.port == port) return false
                try { startActivity(Intent(Intent.ACTION_VIEW, u)) } catch (e: Exception) {}
                return true
            }
        }
        web.loadUrl("http://localhost:$port/index.html")
        val p = getSharedPreferences("vc", 0)
        if (!p.getBoolean("notice", false)) {
            AlertDialog.Builder(this)
                .setTitle("VIP Chat")
                .setMessage("Unofficial client. This app uses the Telegram API and is based on the open-source Telegram Web K (GPL v3). It is not made or endorsed by Telegram.")
                .setPositiveButton("OK") { _, _ -> p.edit().putBoolean("notice", true).apply() }
                .show()
        }
    }

    override fun onBackPressed() {
        if (web.canGoBack()) web.goBack() else super.onBackPressed()
    }

    private fun mime(n: String): String {
        val e = n.substringAfterLast('.', "").lowercase()
        return when (e) {
            "html" -> "text/html; charset=utf-8"
            "js", "mjs" -> "application/javascript; charset=utf-8"
            "css" -> "text/css; charset=utf-8"
            "json", "webmanifest" -> "application/json"
            "wasm" -> "application/wasm"
            "png" -> "image/png"
            "jpg", "jpeg" -> "image/jpeg"
            "svg" -> "image/svg+xml"
            "webp" -> "image/webp"
            "woff2" -> "font/woff2"
            "woff" -> "font/woff"
            "ttf" -> "font/ttf"
            "mp3" -> "audio/mpeg"
            "ogg" -> "audio/ogg"
            "wav" -> "audio/wav"
            "xml" -> "application/xml"
            "ico" -> "image/x-icon"
            "tgs", "mesh" -> "application/octet-stream"
            else -> "application/octet-stream"
        }
    }

    private fun startServer() {
        val ss = ServerSocket(port, 50, InetAddress.getByName("127.0.0.1"))
        Thread {
            while (true) {
                val c = try { ss.accept() } catch (e: Exception) { break }
                Thread { handle(c) }.start()
            }
        }.start()
    }

    private fun handle(c: Socket) {
        try {
            c.soTimeout = 15000
            val inp = BufferedInputStream(c.getInputStream())
            val sb = StringBuilder()
            var prev = 0
            var n = 0
            while (true) {
                val ch = inp.read()
                if (ch < 0) break
                sb.append(ch.toChar())
                if (sb.endsWith("\r\n\r\n")) break
                if (++n > 16384) break
            }
            val first = sb.lineSequence().firstOrNull() ?: return
            val parts = first.split(" ")
            if (parts.size < 2) return
            val method = parts[0]
            var path = Uri.decode(parts[1].substringBefore('?').substringBefore('#')).trimStart('/')
            if (path.isEmpty()) path = "index.html"
            if (path.contains("..")) path = "index.html"
            val out = c.getOutputStream()
            var stream = try { assets.open("web/$path") } catch (e: Exception) { null }
            if (stream == null) {
                out.write("HTTP/1.1 404 Not Found\r\nContent-Length: 0\r\nConnection: close\r\n\r\n".toByteArray())
                out.flush(); c.close(); return
            }
            var data = stream.readBytes()
            stream.close()
            if (path == "index.html") {
                val h = String(data, Charsets.UTF_8)
                data = h.replace("</head>", "<link rel=\"stylesheet\" href=\"/toon.css\"></head>").toByteArray(Charsets.UTF_8)
            }
            val isWebp = data.size > 12 && data[0] == 'R'.code.toByte() && data[1] == 'I'.code.toByte() && data[8] == 'W'.code.toByte() && data[9] == 'E'.code.toByte()
            val ctype = if (isWebp) "image/webp" else mime(path)
            val hdr = "HTTP/1.1 200 OK\r\nContent-Type: $ctype\r\nContent-Length: ${data.size}\r\n" +
                "Cache-Control: no-cache\r\nConnection: close\r\n\r\n"
            out.write(hdr.toByteArray())
            if (method != "HEAD") out.write(data)
            out.flush()
            c.close()
        } catch (e: Exception) {
            try { c.close() } catch (x: Exception) {}
        }
    }
}
