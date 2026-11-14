/// SwiftUI application entry point for the PulseQuery iOS target.
///
/// Hosts the root window scene rendering ``ContentView`` backed by Compose Multiplatform.
import SwiftUI

/// Primary SwiftUI ``App`` struct launching the PulseQuery clinical dashboard interface on iOS.
@main
struct iOSApp: App {
    /// Root scene hierarchy presenting ``ContentView`` inside a ``WindowGroup``.
    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
