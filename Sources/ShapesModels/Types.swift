import Foundation
import ShapesUtil

public typealias VoidCallback = @MainActor () -> Void

/// Shape: a type used only from Swift. Public, not exported.
public struct CacheEntry {
  public let key: String
}
