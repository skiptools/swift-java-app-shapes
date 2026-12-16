# swift-java app shapes

A small Swift package with the code shapes of a production app whose Swift code runs on iOS and Android,
and whose Android UI is Kotlin. [swift-java](https://github.com/swiftlang/swift-java)'s jextract (JNI mode)
generates the bindings, and Kotlin tests exercise them on the JVM and on an Android emulator.

The domain (a reading app) is made up; the shapes are the ones the app needs: how its modules depend on
each other, what it exports to Kotlin, and how its view models talk to the UI.

The package uses swift-java as an app would today: swiftlang/swift-java's `main` branch as a SwiftPM
dependency, `swiftkit-core` from the snapshots swift-java publishes, and only the options upstream has.
Where jextract can't handle a shape yet, the package works around it the way an app would, and
[Gaps](#gaps) lists each one.

The [`kotlin-output`](https://github.com/skiptools/swift-java-app-shapes/tree/kotlin-output) branch has the
same shapes built with [skiptools/swift-java](https://github.com/skiptools/swift-java)'s `skip/integration`
branch: upstream plus the fixes these gaps need, and a prototype of Kotlin-friendly output (`kotlinOutput`).

|  | Builds | Tests |
|---|---|---|
| iOS | `xcodebuild`, without swift-java | — |
| macOS | `swift build`, with or without jextract | `swift test` (Swift), `./gradlew :jvm:test` (Kotlin on the JVM) |
| Android | cross-compiled with the Swift SDK for Android | `scripts/android-tests.sh` (Kotlin on an emulator) |

`Tests/ShapesTests` exercises all of the Swift API; the Kotlin tests exercise what the bindings export.

## Layout

```
Package.swift            five Swift modules, linked into one library (ShapesApp)
Sources/<Module>/        about 20 source files, and each module's swift-java.config
Tests/ShapesTests/       the Swift tests
Tests/shared/            the Kotlin tests, the same on the JVM and on Android
jvm/, android/           the Gradle projects that build the package and run the tests
```

| Module | Shapes |
|---|---|
| `ShapesUtil` | static helpers, constants inferred from literals and array literals, `@autoclosure` arguments, Java keywords as names, a method named like `Object.wait()`, platform-specific API |
| `ShapesModels` | Codable entities with Foundation values, raw-value enums, enums with payloads (one carrying an `Error`, one with an optional dictionary payload, one a closure), nested arrays, sets, optional labeled tuples, overloads that differ only in pointer types, clashing accessor names, a parameter named `result` |
| `ShapesClients` | client protocols used as bare existentials, protocols Kotlin implements (one taking dictionaries of `Any`, one returned by a Kotlin closure, one with optional results and an `async` requirement), protocol extensions, a requirement taking a closure, an extension of another module's type, dictionaries and sets of another module's types, Combine state, an `AsyncStream`, a long-running `async` function that stops when cancelled |
| `ShapesDependencies` | a container of clients typed as another module's protocols, `@autoclosure @escaping` configuration, app state, `async` functions taking entities |
| `ShapesViewModels` | `@MainActor` `@Observable` view models with many kinds of callbacks |

## Running it

```bash
git clone https://github.com/skiptools/swift-java-app-shapes.git
swift test                          # Swift tests (SWIFT_JAVA_BUILD=1 swift test --disable-sandbox: with jextract)
./gradlew :jvm:test                 # macOS: Kotlin tests on the JVM (builds the package with jextract)
xcodebuild -scheme swift-java-app-shapes -destination 'generic/platform=iOS Simulator' build
scripts/android-tests.sh            # Kotlin tests on an Android emulator
```

**Android** needs the Android SDK with an arm64 emulator image, the Swift SDK for Android and the
swift.org toolchain of the same version (6.4.2 by default; `-PswiftToolchain=<path>` and
`-PswiftAndroidSdk=<path>` change them). Both are on [swift.org/install](https://www.swift.org/install/);
the SDK installs with `swift sdk install <artifact bundle URL>`.

The Android project cross-compiles the package, packages `libShapesApp.so` with the Swift runtime, and
runs `Tests/shared` as instrumented tests. Its test runner loads the Swift libraries on the main thread
before the tests run, as an app does at startup: libdispatch binds its main queue, which Swift's main
actor runs on, to the thread that loads it.

## What it takes to use swift-java

What this package sets up, and what an app would too:

- **swift-java** is a SwiftPM dependency on `main`: the JNI work since the last release (0.7.0) is only there.
- **`swiftkit-core`**, the Java runtime of the bindings, comes from swift-java's snapshot repository
  (`0.7.1-SNAPSHOT`): `main` publishes snapshots there, and no release is on Maven Central yet
  (`settings.gradle.kts`).
- **Apple platforms build without swift-java**: as in
  [swiftlang/swift-java#694](https://github.com/swiftlang/swift-java/issues/694), the package adds swift-java
  and the jextract plugin only when `SWIFT_JAVA_BUILD` is set (the Gradle builds set it).
- **Running jextract from Gradle**: swift-java's own Gradle helpers are internal to its repository, so
  `jvm/build.gradle.kts` and `android/build.gradle.kts` run `swift build` and add the generated Java themselves.
- **One library for all modules** (`nativeLibraryName` in each `swift-java.config`): with a library per
  module, each links its own copy of the modules it depends on, and Swift casts fail between the copies.
- **The Swift SDK for Android** needs the swift.org toolchain of its version first on `PATH`: swift-java's
  build plugins run `swift` themselves.
- **Kotlin implementations of Swift protocols** need `enableJavaCallbacks`, which runs Gradle, javac and
  wrap-java inside the SwiftPM build. Gradle downloads itself and its dependencies there, so the build
  needs `--disable-sandbox` and the network.
- **What isn't for Java** can only be left out by file or type (`swiftFilterExclude`) or by making it
  `package`: jextract exports every `public` declaration it can.

## What Kotlin writes today

From `Tests/shared`:

```kotlin
val message = Message.closed(1000, Optional.of("bye"))
when (val case = message.getCase(SwiftArena.ofAuto())) {
    is Message.ClosedCase -> case.reason.orElse("-")   // Optional<String>
    is Message.StringCase -> case.arg0
    else -> …
}

// async functions return a CompletableFuture; Swift errors arrive wrapped
state.connect(Optional.of(Reader.init("Ada"))).get()
val error = assertFailsWith<ExecutionException> { state.borrow(book).get() }
assertIs<SwiftErrorException>(error.cause)

// cancelling the future cancels the Swift task
progress.waitUntilComplete().cancel(true)

Formatting.percent(0.5, 0)   // no default arguments
```

## Gaps

Everything the package's Swift API does that Kotlin can't do yet with upstream swift-java. In the source,
each workaround has a `Gap:` comment. Run jextract with `--log-level trace` to see why it skips a
declaration.

### The build fails

The package works around each of these as an app would: the declaration is `package` (jextract exports
only `public` API), its file is in `swiftFilterExclude`, or its module builds in Swift 5 mode.

| Shape | What fails | Workaround | Upstream |
|---|---|---|---|
| `#if os(Android)` API (`Platform.androidOnly()`) | the thunks don't keep the condition, so a macOS build gets a thunk for Android-only API | `package` | |
| Arrays of arrays of entities (`Shelf.sections`, `Shelf.merge`) | jextract stops with an assertion | `package` | [#992](https://github.com/swiftlang/swift-java/pull/992) |
| A stored property and a computed one that map to the same Java name (`live` and `isLive`) | the same thunk twice | `package` | |
| A static and an instance property with the same name (`Availability.title`) | two `getTitle()` methods | `package` | |
| Overloads that differ only in pointer types (`Cover.init(image:)`, `Cover.init(text:)`) | the same native symbol twice | `package` | |
| A parameter named `result` (`Review.init(result:comment:)`) | clashes with the thunk's own local | `package` | [#986](https://github.com/swiftlang/swift-java/pull/986) |
| `[Int64]?` and optional labeled tuple results (`Shelf.pageCounts`, `Book.pageRange`) | the Java doesn't compile | `package` | [#987](https://github.com/swiftlang/swift-java/pull/987) |
| A protocol extension member implementing a requirement (`SearchClient.name`) | the conformer's Java class doesn't have it, so it doesn't compile | the mock declares `name` itself | [#948](https://github.com/swiftlang/swift-java/issues/948) |
| A requirement taking a closure (`NotificationsClient.onAuthError`) | the Swift calling a Kotlin implementation, and the conformer's Java class, don't compile | file excluded | |
| An extension of another module's type (`Book.shareText()`) | jextract wraps `Book` again in the extending module, and wrap-java maps both classes to `JavaBook` | file excluded | [#995](https://github.com/swiftlang/swift-java/pull/995), and wrap-java's name clash |
| Dictionaries and sets of another module's types (`CatalogClient.all()`, `ids()`, `AppState.shelves`) | the thunks use that module's type bridges, which aren't public | `package` | [#991](https://github.com/swiftlang/swift-java/pull/991) |
| Requirements taking `[String: Any]` or `[AnyHashable: Any]` (`AnalyticsClient`) | skipped, so the Swift wrapping a Kotlin implementation doesn't conform | file excluded | |
| An `async` requirement of a protocol Kotlin implements (`DeviceClient.verify`) | wrap-java generates no `verify`, and under Swift 6 the wrapper isn't `Sendable` | file excluded | |
| Another module's protocols as properties (`Clients`) | their box classes aren't public | file excluded | [#988](https://github.com/swiftlang/swift-java/pull/988) |
| An enum case with a closure payload (`SortPolicy.custom`) | the Java names the closure's interface two ways | file excluded | [#985](https://github.com/swiftlang/swift-java/pull/985) |
| An enum case with an `any Error` payload (`LibraryError.failed`) | `getCase` passes an arena to a method that takes none | file excluded | |
| `@autoclosure` parameters (`System.init`, `Formatting.describe(_:when:)`) | the thunk passes a closure where the call expects an expression | `package` | [#990](https://github.com/swiftlang/swift-java/pull/990) |
| `async` functions taking an entity (`AppState.connect`, `borrow`) | the thunks fail Swift 6's data-race checks | Swift 5 mode | [#967](https://github.com/swiftlang/swift-java/pull/967) |
| `@MainActor` API (`LoginViewModel`, `ShelfViewModel`, `MainLoop.run`) | called from nonisolated code | files excluded; `MainLoop.run`, a test helper, isn't `@MainActor` | [#961](https://github.com/swiftlang/swift-java/issues/961) |

So these aren't extracted at all: `LibraryError`, `SortPolicy`, `AnalyticsClient`, `AnalyticsInput`,
`AnalyticsRecorder`, `DeviceClient`, `DeviceSession`, `NotificationsClient`, `NotificationsClientMock`,
`AuthMonitor`, `Clients`, `Book.shareText()`, `LoginViewModel` and `ShelfViewModel`.

### jextract skips it

These build, but the Java has no method for them:

| Declaration | Why | Upstream |
|---|---|---|
| `Book.init(id:title:pages:genre:coverURL:)` | a `URL?` parameter | |
| `Shelf.init(id:books:tags:featured:)`, the `Shelf.featured` setter | a `[Book]?` parameter | |
| `Message.event(name:metadata:)` | a `[String: String]?` payload (the `EventCase` record is there) | |
| `DownloadProgress.updates()` | `AsyncStream` results | |
| `DownloadProgress.publisher` | Combine (expected: it's for Swift) | |
| `LifecycleObserverFactory.init(makeObserver:)` | a closure returning a protocol | |
| `System.scheme`, `System.appName` | properties holding closures | |
| `SearchClient.uid()` | a protocol extension member | [#948](https://github.com/swiftlang/swift-java/issues/948) |
| `AppState.launchCount`, `StateValue.init`, `StateValue.value` | a generic type | |
| `Formatting.dateFormatter()` | `DateFormatter` (expected: it's for Swift) | |
| `Dependencies.clients`, `Dependencies.init(clients:system:state:)` | `Clients` isn't extracted | |
| Trailing default arguments (`Formatting.percent(_:precision:)`, and the skipped initializers above) | no overloads without them: Kotlin passes every argument | [#976](https://github.com/swiftlang/swift-java/pull/976) |

### Exported, but Kotlin can't use it

- **`Book`**: no initializer, so Kotlin has only `Book.default` and the books Swift returns.
- **`Shelf`**: no initializer, and nothing exported returns one, so Kotlin never has a shelf; `CatalogClient`
  can only be created empty.
- **`Review`**, **`System`**, **`StateValue`**, **`LifecycleObserverFactory`**: no initializer or no members.
- **Protocols Kotlin implements**: none of the package's works. Three aren't extracted (above);
  Kotlin can implement `LifecycleObserver`, but nothing exported takes one; and `SearchClient`'s Java
  interface extends `JNISwiftInstance`, so only Swift values implement it.

### How the Java reads from Kotlin

These work, with Java's shapes rather than Kotlin's; the
[`kotlin-output`](https://github.com/skiptools/swift-java-app-shapes/tree/kotlin-output) branch shows the
Kotlin ones.

- Optionals are `Optional` and `OptionalLong`, not nullable types.
- `async` functions return a `CompletableFuture`, and Swift errors arrive wrapped in an
  `ExecutionException`. An error whose type isn't extracted is a generic `SwiftErrorException`.
  Cancelling the future cancels the Swift task (`ClientsTest.cancellingAFutureCancelsTheSwiftTask`).
- Enums without payloads are classes with factory methods (`Genre.fiction()`), not Java enums.
- `Message.getCase` needs an arena: it has no overload without one
  ([#994](https://github.com/swiftlang/swift-java/pull/994) adds one).
- Foundation values are classes jextract generates in the module's package (`URL`, `Date`, `Data`), and
  `URL.init` returns an `Optional`.
- Sets and dictionaries are `SwiftSet` and `SwiftDictionaryMap`: Kotlin reads them but can't create them.

### Behavior

- Swift API meant only for Swift (`Book.decode`, `Book.rawPayload`, `StateValue`) is exported too: there's
  no per-declaration opt-out yet ([#951](https://github.com/swiftlang/swift-java/pull/951) adds `@JavaIgnore`).
