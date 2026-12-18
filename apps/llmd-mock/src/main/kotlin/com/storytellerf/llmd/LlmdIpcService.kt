package com.storytellerf.llmd

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.os.RemoteException
import com.storytellerf.llmd.ipc.ILlmdChatCallback
import com.storytellerf.llmd.ipc.ILlmdService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.json.JSONException
import org.json.JSONObject

class LlmdIpcService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val binder = object : ILlmdService.Stub() {
        override fun healthAsync(callback: ILlmdChatCallback) = respond(callback) {
            """{"status":"ok","provider":"mock","transport":"binder_ipc","selectedModel":"mock-model",
                "serviceState":"ready","serviceEnabled":true,"activeModel":"mock-model",
                "engineReady":true,"engineState":"ready"}"""
        }

        override fun listModelsAsync(callback: ILlmdChatCallback) = respond(callback) {
            """{"object":"list","data":[{"id":"mock-model","object":"model","created":0,"owned_by":"mock"}]}"""
        }

        override fun chatCompletionAsync(requestJson: String, callback: ILlmdChatCallback) = respond(callback) {
            val request = JSONObject(requestJson)
            if (request.getString("model") != "mock-model" || request.getJSONArray("messages").length() == 0) {
                INVALID_REQUEST
            } else {
                """{"object":"chat.completion","model":"mock-model","choices":[{"index":0,
                    "message":{"role":"assistant","content":"[\"mock translation\"]"},"finish_reason":"stop"}]}"""
            }
        }
    }

    override fun onBind(intent: Intent): IBinder? =
        binder.takeIf { intent.action == "com.storytellerf.llmd.action.BIND_IPC" }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun respond(callback: ILlmdChatCallback, response: () -> String) {
        scope.launch {
            val json = try {
                response()
            } catch (_: JSONException) {
                INVALID_REQUEST
            }
            try {
                callback.onComplete(json)
            } catch (_: RemoteException) {
                // The requesting process has gone away.
            }
        }
    }

    private companion object {
        const val INVALID_REQUEST = """{"error":{"message":"Expected mock-model and chat messages"}}"""
    }
}
