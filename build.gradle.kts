plugins {
    id("java")
    id("maven-publish")
}

group = "io.vacivor"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])
            groupId = project.group.toString()
            artifactId = project.name
            version = project.version.toString()
        }
    }
    repositories {
        maven {
            name = "example"
            val releasesUrl = uri("https://repo.example.com/repository/releases/")
            val snapshotsUrl = uri("https://repo.example.com/repository/snapshots/")
            url = if (version.toString().endsWith("SNAPSHOT")) snapshotsUrl else releasesUrl
            credentials {
                username = System.getenv("REPO_USER") ?: ""
                password = System.getenv("REPO_PASS") ?: ""
            }
        }
    }
}