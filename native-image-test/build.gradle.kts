plugins {
    kotlin("jvm")
    id("dev.detekt")
    alias(libs.plugins.graalvm.native)
}

dependencies {
    testImplementation(project(":"))
    testImplementation(kotlin("test"))
    testImplementation(libs.kotlinx.coroutines.test)
    testRuntimeOnly(libs.junit.platform.launcher)
}

detekt {
    buildUponDefaultConfig = true
    config.setFrom(rootProject.file("config/detekt/detekt.yml"))
}

tasks.test {
    useJUnitPlatform()
}

// native-image 取自 GRAALVM_HOME。不用 Gradle 自动下载 JDK：它解压时把 bin/native-image 这个符号链接写成空文件，
// 构建什么也不做却照样“成功”。
graalvmNative {
    // JNA 的 JAR 没有自带可达性元数据，这部分由 GraalVM 社区仓库提供。
    metadataRepository {
        enabled = true
    }
    // 插件会把项目依赖里的资源全部登记进测试镜像，6 个平台的 libzzu 都在其中。
    // 关掉后才和经 Maven 引入本库的应用一致，测试也才能发现 libzzu 没有进镜像。
    binaries.named("test") {
        resources {
            autodetection {
                enabled = false
            }
        }
    }
}
