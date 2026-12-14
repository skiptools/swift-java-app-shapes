import Foundation
import ShapesUtil

/// Shape: an enum with payloads, one of which carries the error that caused it.
/// Gap: jextract skips the `any Error` payload but `getCase` still passes it an arena, and the Java
/// doesn't compile. This file isn't extracted (`swiftFilterExclude`).
public enum LibraryError: Error, Sendable {
  case notFound(id: String)
  case failed(underlying: any Error)
  case offline
}
