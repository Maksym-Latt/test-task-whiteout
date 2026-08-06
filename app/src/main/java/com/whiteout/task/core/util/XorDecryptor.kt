package com.whiteout.task.core.util

import android.util.Base64

internal object XorDecryptor {

    fun decrypt(encryptedText: String, key: String): String {
        val encryptedBytes = Base64.decode(encryptedText, Base64.DEFAULT)
        val keyBytes = key.toByteArray(Charsets.UTF_8)
        val decryptedBytes = ByteArray(encryptedBytes.size) { i ->
            (encryptedBytes[i].toInt() xor keyBytes[i % keyBytes.size].toInt()).toByte()
        }
        return String(decryptedBytes, Charsets.UTF_8)
    }
}
