import Foundation
import ShapesUtil

/// Shape: accessors with clashing Java names.
public struct Availability: Sendable {
  /// `isLive()`, as is `isLive` below.
  public let live: Bool
  /// Gap: jextract gives `live` and `isLive` the same thunk, and the Swift doesn't compile.
  package var isLive: Bool { live }
  public var title: String
  /// `getTitle()`, as is the instance property.
  /// Gap: jextract prints both `getTitle()` methods, and the Java doesn't compile.
  package static var title: String { "Availability" }

  public init(live: Bool, title: String) {
    self.live = live
    self.title = title
  }
}

/// Shape: a default-argument overload that would be ambiguous: `init()` also matches the internal one.
public struct Quantity: Sendable {
  public let value: Double

  init(units: Int64 = 0) {
    value = Double(units)
  }

  public init(amount: Double = 0) {
    value = amount
  }
}

/// Shape: a parameter named like the thunk's own locals.
public struct Review: Sendable {
  public let summary: String

  /// Gap: the thunk declares its own `result$`, and the Swift doesn't compile.
  package init(result: Rating?, comment: String) {
    summary = "\(result?.stars ?? 0): \(comment)"
  }
}

public struct Rating: Sendable {
  public let stars: Int64

  public init(stars: Int64) {
    self.stars = stars
  }
}
