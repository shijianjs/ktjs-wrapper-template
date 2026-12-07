import org.jetbrains.kotlin.gradle.ExperimentalJsTestDsl

plugins {
    kotlin("multiplatform")
    id("com.google.devtools.ksp")
}

// The demo shell (`ktjs-demo-kit`) is built from Vaadin's published wrapper, which ships the
// JavaScript side of `@vaadin/vaadin-lumo-styles` but not the CSS: that is a page-level `<link>`.
// The CSS package arrives as a transitive npm dependency, and npm decides where it lives: under the
// demo's own workspace package, or hoisted to the workspace root. Both are checked, and the copy
// still filters — a package's `dist/` is not always three files.
val lumoDist = providers.provider {
    listOf(
        rootProject.layout.buildDirectory.dir("js/packages/${rootProject.name}-${project.name}/node_modules/@vaadin/vaadin-lumo-styles/dist"),
        rootProject.layout.buildDirectory.dir("js/node_modules/@vaadin/vaadin-lumo-styles/dist"),
    ).map { it.get().asFile }
        .firstOrNull { it.resolve("lumo.css").isFile }
        ?: rootProject.layout.buildDirectory.dir("js/packages/${rootProject.name}-${project.name}/node_modules/@vaadin/vaadin-lumo-styles/dist").get().asFile
}

val copyLumoStyles = tasks.register<Copy>("copyLumoStyles") {
    description = "Copies the pre-built Lumo stylesheets into the demo resources."
    dependsOn(":kotlinNpmInstall")
    from(lumoDist) {
        include("lumo.css")
        include("utility.css")
    }
    into(layout.buildDirectory.dir("generated/lumo"))
    // `Copy` treats a missing source as nothing to copy, so a wrong path used to ship an empty
    // directory and an unstyled page with no error at all.
    doFirst {
        check(lumoDist.get().resolve("lumo.css").isFile) {
            "Lumo stylesheets not found under build/js — the npm install did not bring in " +
                "@vaadin/vaadin-lumo-styles, or npm moved it somewhere else: ${lumoDist.get()}"
        }
    }
}

// The brand image lives with the site's static files and is copied in here, so the demo and the
// documentation cannot drift apart. `srcDir(task)` only contributes the directory, not the
// dependency, hence the explicit wiring below.
val brandTarget = layout.buildDirectory.dir("generated/brand")

val brandAssets = tasks.register<Copy>("brandAssets") {
    from(rootProject.file("docs/src/jsMain/resources/static/img")) {
        // Keep the same `img/` layout the site uses, so both pages reference `img/<logo>.svg`.
        include("*.svg")
        into("img")
    }
    into(brandTarget)
    // A copy task leaves behind what the source no longer has, so a renamed brand asset would
    // survive in the demo resources and ship on Pages.
    doFirst {
        brandTarget.get().asFile.deleteRecursively()
    }
}

kotlin {
    js {
        useEsModules()

        // The demo's own components are real custom elements (`class X extends HTMLElement`). At the
        // default ES5 target Kotlin emits `function X() { HTMLElement.call(this) }`, and a DOM
        // constructor may only be invoked with `new` — the browser throws "Please use the 'new'
        // operator" and the tag never upgrades. ES2020 is the first target that can express a class.
        compilerOptions {
            target = "es2020"
        }

        // The demo is a standalone page, so the JS target needs an executable webpack bundle.
        binaries.executable()
        browser {
            // The demo's own tests are the JVM e2e suite; the JS target still needs a browser
            // environment. The Playwright runner replaces Karma, whose git dependency no longer
            // installs under npm 11.
            @OptIn(ExperimentalJsTestDsl::class)
            test {
                chromium()
            }
        }
    }

    // The JVM target carries only the Playwright end-to-end suite in `src/jvmTest`; the demo itself
    // stays a JS page.
    jvm()

    sourceSets {
        jsMain {
            resources.srcDir(brandAssets)
            resources.srcDir(copyLumoStyles)
        }
        jsMain.dependencies {
            implementation(libs.kotlin.browser)
            // dom-kit is what the pages themselves use for typed nodes and sheets: `HtmlTagName.a { … }`,
            // the `cssSheet` DSL and the class names a page ships with its own rules. Detekt forbids mixing
            // `web.*` with `org.w3c.dom.*` / `kotlinx.browser.*`.
            implementation(libs.ktjs.dom.kit)
            // The shared shell: layout, menu, router, i18n and the page blocks. Published to
            // `mavenLocal` by a working tree of the `ktjs-dom-kit` repository until the release batch.
            implementation(libs.ktjs.demo.kit.js)
            // The components the pages compose with (card, horizontal / vertical layout), and the icon
            // set the drawer marks come from.
            implementation(libs.ktjs.vaadin.web.components.js)
            implementation(libs.ktjs.iconify.icon.js)
            // The published module the demo demonstrates, one line per module.
            implementation(project(":ktjs-wrapper-template-core"))
        }

        jvmTest.dependencies {
            implementation(libs.playwright)
            implementation(libs.hutool.all)
            implementation(libs.junit.jupiter)
            implementation(libs.junit.pioneer)
            implementation(kotlin("test-junit5"))
            runtimeOnly(libs.junit.platform.launcher)
        }
    }
}

// `srcDir(task)` contributes the directory but not the task dependency; resource processing is what
// reads that directory, so the edge belongs there.
tasks.named("jsProcessResources") {
    dependsOn(brandAssets, copyLumoStyles)
}

// ---------------------------------------------------------------------------------------------
// End-to-end suite
//
// The suite lives in `src/jvmTest`, so the demo stays one KMP module instead of carrying a second
// Gradle project. It uses Playwright's official JUnit 5 integration plus Hutool's SimpleServer for
// the static bundle, and reuses the Chromium that `kotlinInstallPlaywrightBrowsers` installs for
// the Kotlin/JS browser tests (hence the pinned Playwright version in the dependencies).
// `jvmTest` itself is disabled to keep `build`/`check` browser-free; this dedicated task runs the
// same test compilation on demand.
// ---------------------------------------------------------------------------------------------
val jvmE2eCompilation = kotlin.targets.getByName("jvm").compilations.getByName("test")

tasks.register<Test>("e2eTest") {
    group = "verification"
    description = "Runs the Kotlin/JVM Playwright suite against the bundled demo page."
    useJUnitPlatform()
    dependsOn("jsBrowserDistribution")
    // The Chromium is installed for the Kotlin/JS browser tests of the wrapper module, and this suite
    // reuses it. A derived project points this at its own first published module.
    dependsOn(":ktjs-wrapper-template-core:kotlinInstallPlaywrightBrowsers")

    testClassesDirs = jvmE2eCompilation.output.classesDirs
    classpath = files(jvmE2eCompilation.output.allOutputs, jvmE2eCompilation.runtimeDependencyFiles)
    systemProperty("demo.dist", layout.buildDirectory.dir("dist/js/productionExecutable").get().asFile.absolutePath)
    systemProperty("e2e.output", layout.buildDirectory.dir("e2e-results").get().asFile.absolutePath)
    systemProperty("junit.jupiter.execution.timeout.default", "30 s")

    outputs.upToDateWhen { false }
}

tasks.named<Test>("jvmTest") { enabled = false }

/**
 * `ktjs-dom-kit-ksp` writes the `…DefaultReference` each element's companion extends — the tag and the
 * `observedAttributes` array — from the class's declarations, plus one `<prefix>CustomElements` object
 * listing all of them. The prefix spells the tags this demo already uses: `wrapper-template-`.
 */
dependencies {
    add("kspJs", libs.ktjs.dom.kit.ksp)
}

ksp {
    arg("ktjs.tagPrefix", "wrapper-template-")
}
