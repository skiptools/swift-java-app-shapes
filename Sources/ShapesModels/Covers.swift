import Foundation
import ShapesUtil

/// Shape: overloads whose Java signatures differ but whose native ones don't (both take a pointer).
public struct Cover: Sendable {
  public let summary: String

  public init(image: ImageCover) {
    summary = "image \(image.url.absoluteString)"
  }

  /// Gap: jextract gives this and `init(image:)` the same native symbol, and the Swift doesn't compile.
  package init(text: TextCover) {
    summary = "text \(text.title)"
  }

  /// Shape: no type annotation, a property read off a new value.
  public static let placeholderTitle = TextCover(title: "Untitled").title
}

public struct ImageCover: Sendable {
  public let url: URL

  public init(url: URL) {
    self.url = url
  }
}

public struct TextCover: Sendable {
  public let title: String

  public init(title: String) {
    self.title = title
  }
}
