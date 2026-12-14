import Foundation
import ShapesModels
import ShapesUtil

public protocol SearchClient: Sendable {
  var id: String { get }
  var name: String { get }
  func search(query: String) async throws -> [Book]
}

/// Shape: a protocol extension adding a method.
extension SearchClient {
  public func uid() -> String {
    "\(id)::uid"
  }
}

/// Shape: a conformer.
/// Gap: jextract prints a protocol extension's members into the Java interface as abstract methods, so a
/// conformer's Java class doesn't compile unless the conformer declares them itself. And an extension
/// member implementing a requirement is printed twice. So the mock declares `name` and `uid()`, and the
/// extension doesn't implement `name`.
public final class SearchClientMock: SearchClient {
  public let id: String
  public var name: String { "search \(id)" }
  private let books: [Book]

  public init(id: String, books: [Book]) {
    self.id = id
    self.books = books
  }

  public func search(query: String) async throws -> [Book] {
    guard !query.isEmpty else {
      throw LibraryError.notFound(id: query)
    }
    return books.filter { $0.title.localizedCaseInsensitiveContains(query) }
  }

  public func uid() -> String {
    "\(id)::uid"
  }
}
