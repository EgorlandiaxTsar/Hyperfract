plugins {
    id("java")
    id("application")
    id("com.gradleup.shadow") version "9.0.0-beta4"
}

val lwjglVersion = "3.4.3"
val jomlVersion = "1.10.9"
val lombokVersion = "1.18.48"
val slf4jVersion = "2.0.20"
val log4jVersion = "2.26.1"

val lwjglNatives = Pair(
    System.getProperty("os.name")!!,
    System.getProperty("os.arch")!!
).let { (name, arch) ->
    when {
        arrayOf("Linux", "SunOS", "Unix").any { name.startsWith(it) } ->
            if (arrayOf("arm", "aarch64").any { arch.startsWith(it) })
                "natives-linux${if (arch.contains("64") || arch.startsWith("armv8")) "-arm64" else "-arm32"}"
            else if (arch.startsWith("ppc"))
                "natives-linux-ppc64le"
            else if (arch.startsWith("riscv"))
                "natives-linux-riscv64"
            else
                "natives-linux"

        arrayOf("Mac OS X", "Darwin").any { name.startsWith(it) } ->
            "natives-macos${if (arch.startsWith("aarch64")) "-arm64" else ""}"

        arrayOf("Windows").any { name.startsWith(it) } ->
            if (arch.contains("64"))
                "natives-windows${if (arch.startsWith("aarch64")) "-arm64" else ""}"
            else
                "natives-windows-x86"

        else ->
            throw Error("Unrecognized or unsupported platform. Please set \"lwjglNatives\" manually")
    }
}

application {
    mainClass = "com.egorgoncharov.hyperfract.Main"
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation(platform("org.lwjgl:lwjgl-bom:$lwjglVersion"))

    implementation("org.lwjgl:lwjgl")
    implementation("org.lwjgl:lwjgl-assimp")
    implementation("org.lwjgl:lwjgl-glfw")
    implementation("org.lwjgl:lwjgl-openal")
    implementation("org.lwjgl:lwjgl-shaderc")
    implementation("org.lwjgl:lwjgl-stb")
    implementation("org.lwjgl:lwjgl-vma")
    implementation("org.lwjgl:lwjgl-vulkan")
    implementation("org.lwjgl:lwjgl::$lwjglNatives")
    implementation("org.lwjgl:lwjgl-assimp::$lwjglNatives")
    implementation("org.lwjgl:lwjgl-glfw::$lwjglNatives")
    implementation("org.lwjgl:lwjgl-openal::$lwjglNatives")
    implementation("org.lwjgl:lwjgl-shaderc::$lwjglNatives")
    implementation("org.lwjgl:lwjgl-stb::$lwjglNatives")
    implementation("org.lwjgl:lwjgl-vma::$lwjglNatives")
    if (lwjglNatives == "natives-macos" || lwjglNatives == "natives-macos-arm64") implementation("org.lwjgl:lwjgl-vulkan::$lwjglNatives")

    implementation("org.joml:joml:${jomlVersion}")

    implementation("org.slf4j:slf4j-api:$slf4jVersion")
    implementation(platform("org.apache.logging.log4j:log4j-bom:$log4jVersion"))
    implementation("org.apache.logging.log4j:log4j-api")
    implementation("org.apache.logging.log4j:log4j-core")
    runtimeOnly("org.apache.logging.log4j:log4j-slf4j2-impl")

    runtimeOnly("com.lmax:disruptor:4.0.0")
    runtimeOnly("com.fasterxml.jackson.dataformat:jackson-dataformat-yaml:2.18.2")
    implementation("com.fasterxml.jackson.dataformat:jackson-dataformat-yaml:2.18.2")

    compileOnly("org.projectlombok:lombok:$lombokVersion")
    annotationProcessor("org.projectlombok:lombok:$lombokVersion")
    testCompileOnly("org.projectlombok:lombok:$lombokVersion")
    testAnnotationProcessor("org.projectlombok:lombok:$lombokVersion")
}

tasks.run {
    val mac = listOf("mac os x", "darwin").contains(System.getProperty("os.name").lowercase())
    jvmArgs(
        listOf("--enable-native-access=ALL-UNNAMED") +
                if (mac) listOf(
                    "-Dorg.lwjgl.vulkan.libname=/usr/local/lib/libvulkan.1.dylib",
                    "-XstartOnFirstThread"
                ) else emptyList()
    )
}

val allReleaseNatives = listOf(
    "natives-windows",
    "natives-linux",
    "natives-macos-arm64",
    "natives-macos"
)

dependencies {
    allReleaseNatives.forEach { nativeClassifier ->
        runtimeOnly("org.lwjgl:lwjgl::$nativeClassifier")
        runtimeOnly("org.lwjgl:lwjgl-assimp::$nativeClassifier")
        runtimeOnly("org.lwjgl:lwjgl-glfw::$nativeClassifier")
        runtimeOnly("org.lwjgl:lwjgl-openal::$nativeClassifier")
        runtimeOnly("org.lwjgl:lwjgl-shaderc::$nativeClassifier")
        runtimeOnly("org.lwjgl:lwjgl-stb::$nativeClassifier")
        runtimeOnly("org.lwjgl:lwjgl-vma::$nativeClassifier")
    }
    runtimeOnly("org.lwjgl:lwjgl-vulkan::natives-macos-arm64")
    runtimeOnly("org.lwjgl:lwjgl-vulkan::natives-macos")
}

tasks.shadowJar {
    archiveClassifier.set("all")
    mergeServiceFiles()
    manifest {
        attributes["Main-Class"] = "com.egorgoncharov.hyperfract.Main"
        attributes["Multi-Release"] = "true"
    }
}
