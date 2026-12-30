plugins {
    `java-library`
    `maven-publish`
}

java.toolchain.languageVersion = JavaLanguageVersion.of(25)

dependencies {
    api("dev.dominion.ecs:dominion-ecs-api:0.9.0")
    compileOnlyApi("dev.lumenmp.paper:paper-api:0.0.1")
    compileOnly("io.papermc.paper:paper-api:26.3.build.+")
}

publishing {
    publications {
        create<MavenPublication>("api") {
            from(components["java"])
            groupId = project.group.toString() + ".game"
            artifactId = "game-api"
        }
    }
}
