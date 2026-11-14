/// SwiftUI host view bridging UIKit and the Compose Multiplatform `MainViewController`.
import UIKit
import SwiftUI
import ComposeApp

/// `UIViewControllerRepresentable` adapter wrapping the Kotlin Multiplatform `MainViewController`.
struct ComposeView: UIViewControllerRepresentable {
    /// Creates and returns the root Compose Multiplatform `UIViewController`.
    ///
    /// - Parameter context: The SwiftUI representable coordinator and environment context.
    /// - Returns: Initialized `UIViewController` hosting the PulseQuery Compose UI.
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }

    /// Synchronizes SwiftUI state updates with the underlying `UIViewController`.
    ///
    /// - Parameters:
    ///   - uiViewController: Active `UIViewController` instance managed by Compose Multiplatform.
    ///   - context: The SwiftUI representable coordinator and environment context.
    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

/// Root SwiftUI view embedding ``ComposeView`` edge-to-edge across safe areas.
struct ContentView: View {
    /// View body rendering ``ComposeView`` across the full device viewport.
    var body: some View {
        ComposeView()
            .ignoresSafeArea()
    }
}
