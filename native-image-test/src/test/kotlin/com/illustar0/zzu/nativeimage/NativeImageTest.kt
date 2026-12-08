package com.illustar0.zzu.nativeimage

import com.illustar0.zzu.TransportErrorKind
import com.illustar0.zzu.ZzuException
import com.illustar0.zzu.cas.CasClient
import com.illustar0.zzu.ecard.RoomId
import com.illustar0.zzu.network.SelfServiceClient
import java.net.InetAddress
import java.net.ServerSocket
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlinx.coroutines.test.runTest

/**
 * 在 GraalVM 原生镜像里调用 libzzu，检查 JNA 用到的反射、JNI 与资源是否都已登记。
 *
 * 同一组测试也在 JVM 上运行；只在原生镜像里失败，说明可达性元数据缺了条目。
 */
class NativeImageTest {
    @Test
    fun synchronousCallsReturnTheLibraryBuffer() {
        assertEquals("1-2--3-301", RoomId.parse("1-2--3-301").value)
    }

    @Test
    fun synchronousErrorsBecomeTypedExceptions() {
        assertFailsWith<ZzuException.InvalidInput> { RoomId.parse("invalid-room") }
    }

    @Test
    fun asyncResultsComeBackThroughTheCallback() = runTest {
        CasClient("", "", "test-device").use { cas ->
            assertFalse(cas.isLoggedIn())
        }
    }

    @Test
    fun asyncErrorsComeBackThroughTheCallback() = runTest {
        val loopback = InetAddress.getByName("127.0.0.1")
        val unusedPort = ServerSocket(0, 1, loopback).use { it.localPort }
        SelfServiceClient("http://127.0.0.1:$unusedPort").use { service ->
            val failure = assertFailsWith<ZzuException.Transport> { service.login("a", "b") }

            assertEquals(TransportErrorKind.CONNECTION, failure.kind)
        }
    }
}
