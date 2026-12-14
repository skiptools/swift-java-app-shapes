import Foundation
import ShapesClients
import ShapesModels
import ShapesUtil

/// Shape: configuration read lazily through `@autoclosure` closures, one returning another module's enum.
public struct System: @unchecked Sendable {
  public let scheme: () -> Scheme
  public let appName: () -> String

  /// Gap: jextract treats `@autoclosure` parameters as ordinary closures, and the Swift doesn't compile.
  package init(
    scheme: @autoclosure @escaping () -> Scheme, appName: @autoclosure @escaping () -> String
  ) {
    self.scheme = scheme
    self.appName = appName
  }
}
