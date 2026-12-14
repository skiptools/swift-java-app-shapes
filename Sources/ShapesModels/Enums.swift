import Foundation
import ShapesUtil

/// Shape: a payloadless enum, a Java enum.
public enum Genre: String, Codable, CaseIterable, Sendable {
  case fiction
  case history
  case science
}

/// Shape: an app scheme, returned by closures in another module.
public enum Scheme: String, Sendable {
  case debug
  case release
}
