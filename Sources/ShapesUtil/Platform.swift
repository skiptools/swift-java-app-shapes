import Foundation

/// Shape: platform-specific API. Only Android builds have it.
public enum Platform {
  public static func name() -> String {
    #if os(Android)
      "android"
    #else
      "apple"
    #endif
  }

  #if os(Android)
    /// Gap: jextract extracts every `#if` branch unless given a static build configuration, and the
    /// thunks don't keep the condition, so a macOS build gets a thunk for Android-only API and fails.
    package static func androidOnly() -> String {
      "android"
    }
  #endif
}
