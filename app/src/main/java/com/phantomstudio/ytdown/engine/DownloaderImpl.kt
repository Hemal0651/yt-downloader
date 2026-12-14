package com.phantomstudio.ytdown.engine

import org.schabi.newpipe.extractor.downloader.Downloader
import org.schabi.newpipe.extractor.downloader.Request
import org.schabi.newpipe.extractor.downloader.Response
import org.schabi.newpipe.extractor.exceptions.ReCaptchaException
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

class DownloaderImpl private constructor() : Downloader() {

    override fun execute(request: Request): Response {
        val httpMethod = request.httpMethod()
        val urlString = request.url()
        val headers = request.headers()
        val dataToSend = request.dataToSend()

        val url = URL(urlString)
        val conn = url.openConnection() as HttpURLConnection
        conn.requestMethod = httpMethod
        conn.connectTimeout = 10000
        conn.readTimeout = 10000

        for ((headerName, headerValueList) in headers) {
            if (headerValueList.isNotEmpty()) {
                conn.setRequestProperty(headerName, headerValueList[0])
            }
        }

        if ("GET" != httpMethod && dataToSend != null) {
            conn.doOutput = true
            conn.outputStream.use { os ->
                os.write(dataToSend)
            }
        }

        val responseCode = conn.responseCode
        if (responseCode == 429) {
            throw ReCaptchaException("ReCaptcha challenge", urlString)
        }

        val responseBody = try {
            conn.inputStream.bufferedReader().use { it.readText() }
        } catch (e: IOException) {
            conn.errorStream?.bufferedReader()?.use { it.readText() } ?: ""
        }

        val responseHeaders = mutableMapOf<String, List<String>>()
        for ((key, value) in conn.headerFields) {
            if (key != null) {
                responseHeaders[key] = value
            }
        }

        return Response(responseCode, conn.responseMessage, responseHeaders, responseBody, urlString)
    }

    companion object {
        private var instance: DownloaderImpl? = null

        fun getInstance(): DownloaderImpl {
            if (instance == null) {
                instance = DownloaderImpl()
            }
            return instance!!
        }
    }
}
