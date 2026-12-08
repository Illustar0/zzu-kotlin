package com.illustar0.zzu.internal

import org.graalvm.nativeimage.hosted.Feature
import org.graalvm.nativeimage.hosted.RuntimeResourceAccess

/**
 * 构建 GraalVM 原生镜像时，只打包当前平台的 libzzu 动态库。
 *
 * JAR 带有全部 6 个桌面平台的动态库，用通配符登记会让镜像多出约 50 MB。
 * native-image 不能交叉编译，镜像只会在构建它的平台上运行。
 * 由 `META-INF/native-image/com.illustar0/zzu-jvm/native-image.properties` 启用。
 */
internal class LibZzuNativeImageFeature : Feature {
    override fun beforeAnalysis(access: Feature.BeforeAnalysisAccess) {
        val resourcePath = libzzuResourcePath(System.getProperty("os.name"), System.getProperty("os.arch"))
        checkNotNull(javaClass.classLoader.getResource(resourcePath)) { "zzu-kotlin 的 JAR 中缺少 $resourcePath" }
        RuntimeResourceAccess.addResource(javaClass.module, resourcePath)
    }
}

/**
 * 返回 JNA 在类路径上查找 libzzu 时使用的资源路径，例如 `darwin-aarch64/libzzu.dylib`。
 *
 * 平台与文件名和 `build.gradle.kts` 中的 `desktopTargets` 一一对应。
 */
internal fun libzzuResourcePath(osName: String, osArch: String): String {
    val arch = when (osArch) {
        "aarch64", "arm64" -> "aarch64"
        "amd64", "x86_64" -> "x86-64"
        else -> error("libzzu 没有 $osArch 架构的桌面发布包")
    }
    return when {
        osName.startsWith("Mac") -> "darwin-$arch/libzzu.dylib"
        osName.startsWith("Linux") -> "linux-$arch/libzzu.so"
        osName.startsWith("Windows") -> "win32-$arch/zzu.dll"
        else -> error("libzzu 没有 $osName 系统的桌面发布包")
    }
}
