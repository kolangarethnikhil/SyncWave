package com.syncwave.app.util

import java.util.zip.CRC32

object SessionCodeUtil {
    fun create(hostIp: String, mode: String): String {
        val raw = "$hostIp|$mode|SYNCWAVE"
        val crc = CRC32()
        crc.update(raw.toByteArray())
        return java.lang.Long.toHexString(crc.value)
            .uppercase()
            .takeLast(6)
            .padStart(6, '0')
    }
}