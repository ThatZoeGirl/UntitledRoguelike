plugins {
    id("java")
    id("application")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

application {
    mainClass.set("io.github.ThatZoeGirl.untitledroguelike.Main")

    applicationDefaultJvmArgs = listOf(
        "--enable-native-access=ALL-UNNAMED",
        "--add-opens=java.base/java.lang=ALL-UNNAMED",
        "--add-opens=java.base/sun.nio.ch=ALL-UNNAMED",
        "--add-opens=java.base/java.nio=ALL-UNNAMED"
    )
}

tasks.jar {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    manifest {
        attributes["Main-Class"] = "io.github.ThatZoeGirl.untitledroguelike.Main"
    }

    from({configurations.runtimeClasspath.get()
        .filter { it.name.endsWith("jar") }
        .map { zipTree(it) }
    })
}

group = "com.thatzoegirl"
version = "0.1-ALPHA"

val lwjglVersion = "3.3.0"
val lwjglNatives = "natives-linux"

repositories {
    mavenCentral()
}

dependencies {
    implementation(platform("org.lwjgl:lwjgl-bom:$lwjglVersion"))

    implementation("org.joml:joml:1.10.5")
    implementation ("org.lwjgl:lwjgl")
    implementation ("org.lwjgl:lwjgl-glfw")
    implementation ("org.lwjgl:lwjgl-stb")
    implementation ("org.lwjgl:lwjgl-opengl")
    implementation ("org.lwjgl:lwjgl-assimp")
    runtimeOnly ("org.lwjgl:lwjgl::$lwjglNatives")
    runtimeOnly ("org.lwjgl:lwjgl-glfw::$lwjglNatives")
    runtimeOnly ("org.lwjgl:lwjgl-stb::$lwjglNatives")
    runtimeOnly ("org.lwjgl:lwjgl-opengl::$lwjglNatives")
    implementation ("org.lwjgl:lwjgl-assimp::$lwjglNatives")
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.release.set(17)
}