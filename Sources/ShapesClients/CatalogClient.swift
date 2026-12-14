import Foundation
import ShapesModels
import ShapesUtil

/// Shape: dictionaries and sets of another module's types.
public struct CatalogClient: Sendable {
  private let shelves: [ShelfID: Shelf]

  public init(shelves: [Shelf]) {
    self.shelves = Dictionary(uniqueKeysWithValues: shelves.map { ($0.id, $0) })
  }

  /// Gap: the thunks of a dictionary or set of another module's types use that module's type bridges,
  /// which aren't public, and the Swift doesn't compile.
  package func all() -> [ShelfID: Shelf] {
    shelves
  }

  /// Gap: see `all()`.
  package func ids() -> Set<ShelfID> {
    Set(shelves.keys)
  }
}
