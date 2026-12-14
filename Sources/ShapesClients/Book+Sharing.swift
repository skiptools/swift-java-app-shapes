import Foundation
import ShapesModels
import ShapesUtil

/// Shape: an extension, in this module, of another module's type.
/// Gap: jextract wraps `Book` again as `com.example.shapes.clients.Book`, and with `enableJavaCallbacks`
/// wrap-java then fails: both Java classes map to the Swift type `JavaBook`. This file isn't extracted
/// (`swiftFilterExclude`).
extension Book {
  public func shareText() -> String {
    "\(title) (\(pages) pages)"
  }
}
