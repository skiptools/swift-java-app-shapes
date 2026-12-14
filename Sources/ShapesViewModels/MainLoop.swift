import Foundation
import Observation
import ShapesClients
import ShapesDependencies
import ShapesModels
import ShapesUtil

/// For the tests: runs the main run loop briefly, as Android's main looper would, so main-actor work
/// scheduled by async calls can run while the JVM main thread waits.
public enum MainLoop {
  /// Not `@MainActor`: jextract's thunk would call it from a nonisolated context, which doesn't compile.
  public static func run(seconds: Double) {
    _ = RunLoop.main.run(mode: .default, before: Date(timeIntervalSinceNow: seconds))
  }
}
