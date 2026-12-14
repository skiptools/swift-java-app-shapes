import Foundation
import ShapesUtil

/// Shape: a case with an unlabeled closure payload. Java creates the cases, tells them apart, and calls the
/// enum's methods; it doesn't read the closure back.
/// Gap: the generated Java names the closure's interface differently where it declares and uses it, and
/// doesn't compile (fixed by swiftlang/swift-java#985). This file isn't extracted (`swiftFilterExclude`).
public enum SortPolicy {
  case custom((Book, Book) -> Bool)
  case byTitle

  public func areInIncreasingOrder(_ lhs: Book, _ rhs: Book) -> Bool {
    switch self {
    case .custom(let areInIncreasingOrder): areInIncreasingOrder(lhs, rhs)
    case .byTitle: lhs.title < rhs.title
    }
  }
}
