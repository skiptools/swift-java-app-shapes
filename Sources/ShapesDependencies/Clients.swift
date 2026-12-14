import Foundation
import ShapesClients
import ShapesModels
import ShapesUtil

/// Gap: the Java for another module's protocol values uses that module's box classes, which aren't public,
/// and one of the protocols isn't extracted; the Java doesn't compile. This file isn't extracted
/// (`swiftFilterExclude`).
public struct Clients: Sendable {
  public let search: SearchClient
  public let notifications: NotificationsClient
  public let catalog: CatalogClient

  public init(search: SearchClient, notifications: NotificationsClient, catalog: CatalogClient) {
    self.search = search
    self.notifications = notifications
    self.catalog = catalog
  }
}
