import Foundation
import ShapesUtil

/// Shape: a hashable key used in dictionaries across modules.
public struct ShelfID: Hashable, Sendable {
  public let rawValue: String

  public init(_ rawValue: String) {
    self.rawValue = rawValue
  }
}

/// Shape: collections of entities: nested arrays, sets, optional primitive arrays.
public struct Shelf: Sendable {
  public let id: ShelfID
  public let books: [Book]
  public let tags: Set<String>
  /// Gap: the generated Java returns `Optional<Long[]>` from a `long[]`, and doesn't compile.
  package let pageCounts: [Int64]?
  /// Shape: an optional array of entities, set through the initializer and the property.
  public var featured: [Book]?

  public init(id: ShelfID, books: [Book], tags: Set<String> = [], featured: [Book]? = nil) {
    self.id = id
    self.books = books
    self.tags = tags
    self.pageCounts = nil
    self.featured = featured
  }

  private init(_ shelf: Shelf, pageCounts: [Int64]?) {
    id = shelf.id
    books = shelf.books
    tags = shelf.tags
    featured = shelf.featured
    self.pageCounts = pageCounts
  }

  /// Shape: an optional array of primitives as a parameter.
  public func withPageCounts(_ pageCounts: [Int64]?) -> Shelf {
    Shelf(self, pageCounts: pageCounts)
  }

  /// Shape: rows of entities.
  /// Gap: jextract stops with an assertion on arrays of arrays of jextracted types.
  package func sections(size: Int64) -> [[Book]] {
    stride(from: 0, to: books.count, by: Int(size)).map {
      Array(books[$0..<min($0 + Int(size), books.count)])
    }
  }

  package static func merge(_ sections: [[Book]], id: ShelfID) -> Shelf {
    Shelf(id: id, books: sections.flatMap { $0 })
  }
}
