import SwiftUI

// MARK: - Dark Zen Design Tokens

public enum DarkZen {
    public static let background = Color(red: 0.06, green: 0.08, blue: 0.14)
    public static let accent = Color(red: 0.859, green: 0.204, blue: 0.949)
    public static let textPrimary = Color.white
    public static let textSecondary = Color.white.opacity(0.60)
    public static let card = Color.white.opacity(0.06)
    public static let panel = Color.white.opacity(0.05)
    // Same fill as DarkZenPalette.Field on Android (0x1CFFFFFF).
    public static let field = Color.white.opacity(0.11)
    public static let toolbar = Color.white.opacity(0.10)
    public static let divider = Color.white.opacity(0.10)
    public static let danger = Color.red.opacity(0.80)
    public static let warning = Color.orange.opacity(0.75)
    public static let fieldRadius: CGFloat = 8
    public static let cardRadius: CGFloat = 12
    public static let panelRadius: CGFloat = 16
}

// MARK: - Dark Zen Background with Starfield

public struct DarkZenBackground: View {
    @State private var stars: [UnitPoint]

    public init() {
        // Generated once per view instance so navigation and redraws never move them.
        _stars = State(initialValue: (0..<40).map { _ in
            UnitPoint(x: CGFloat.random(in: 0...1), y: CGFloat.random(in: 0...1))
        })
    }

    public var body: some View {
        ZStack {
            Color(red: 0.06, green: 0.08, blue: 0.14)
                .ignoresSafeArea()

            Canvas { context, size in
                for point in stars {
                    let rect = CGRect(x: point.x * size.width, y: point.y * size.height, width: 2, height: 2)
                    context.fill(Path(ellipseIn: rect), with: .color(.white.opacity(0.08)))
                }
            }
            .accessibilityHidden(true)
            .allowsHitTesting(false)
        }
    }
}

// MARK: - Dark Zen TextField Style

public struct DarkZenTextFieldStyle: TextFieldStyle {
    public func _body(configuration: TextField<_Label>) -> some View {
        configuration
            .padding(10)
            .background(
                DarkZen.field,
                in: RoundedRectangle(cornerRadius: DarkZen.fieldRadius)
            )
            .overlay(
                RoundedRectangle(cornerRadius: DarkZen.fieldRadius)
                    .stroke(DarkZen.divider, lineWidth: 2)
                    .foregroundColor(.white.opacity(0.10))
                    .padding(.init(top: 1, leading: 1, bottom: 1, trailing: 1))
            )
    }
}

// MARK: - Dark Zen Primary Button Style

public struct DarkZenPrimaryButtonStyle: ButtonStyle {
    let cornerRadius: CGFloat

    public init(cornerRadius: CGFloat = DarkZen.cardRadius) {
        self.cornerRadius = cornerRadius
    }

    public func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .font(.headline)
            .foregroundColor(DarkZen.textPrimary)
            .frame(maxWidth: .infinity, minHeight: 50)
            .background(
                RoundedRectangle(cornerRadius: cornerRadius)
                    .fill(DarkZen.accent)
            )
            .opacity(configuration.isPressed ? 0.85 : 1.0)
    }
}

// MARK: - Dark Zen Secondary Button Style

public struct DarkZenSecondaryButtonStyle: ButtonStyle {
    public func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .font(.headline)
            .foregroundColor(DarkZen.textPrimary)
            .frame(maxWidth: .infinity, minHeight: 50)
            .background(
                RoundedRectangle(cornerRadius: DarkZen.cardRadius)
                    .fill(DarkZen.panel)
            )
            .overlay(
                RoundedRectangle(cornerRadius: DarkZen.cardRadius)
                    .stroke(DarkZen.divider, lineWidth: 1)
            )
            .opacity(configuration.isPressed ? 0.85 : 1.0)
    }
}

// MARK: - Dark Zen Danger Button Style

public struct DarkZenDangerButtonStyle: ButtonStyle {
    public func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .font(.headline)
            .foregroundColor(DarkZen.danger)
            .frame(maxWidth: .infinity, minHeight: 50)
            .opacity(configuration.isPressed ? 0.85 : 1.0)
    }
}

// MARK: - Dark Zen Tab Bar (Liquid Glass)

public struct DarkZenTabBar: View {
    @Binding var screen: String

    private let tabs: [(id: String, label: String, icon: String)] = [
        ("vault", "Vault", "lock.fill"),
        ("devices", "Devices", "iphone.gen3.radiowaves.left.and.right"),
        ("settings", "Settings", "gearshape.fill"),
    ]

    public var body: some View {
        HStack(spacing: 0) {
            ForEach(tabs, id: \.id) { tab in
                let selected = screen == tab.id
                Button {
                    screen = tab.id
                } label: {
                    VStack(spacing: 2) {
                        Image(systemName: tab.icon)
                            .font(.system(size: 22))
                        Text(tab.label)
                            .font(.system(size: 10, weight: selected ? .medium : .regular))
                    }
                    .foregroundColor(selected ? DarkZen.accent : DarkZen.textSecondary)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 5)
                    .background(
                        selected
                            ? RoundedRectangle(cornerRadius: 16)
                                .fill(Color(red: 0.227, green: 0.239, blue: 0.278, opacity: 0.80))
                            : nil
                    )
                }
                .buttonStyle(.plain)
                .accessibilityElement(children: .combine)
                .accessibilityLabel(tab.label)
                .accessibilityAddTraits(selected ? [.isSelected] : [])
            }
        }
        .padding(4)
        .background(tabBarBackground)
        .overlay(
            RoundedRectangle(cornerRadius: 24)
                .stroke(Color.white.opacity(0.08), lineWidth: 1)
        )
        .padding(.horizontal, 10)
        .padding(.bottom, 6)
    }

    // Android mirror: DarkZenTabBar in AppRoot.kt uses the same geometry,
    // selected-pill color (0xCC3A3D47) and edge (0x14FFFFFF).
    @ViewBuilder
    private var tabBarBackground: some View {
        if #available(iOS 26.0, *) {
            Color.clear.glassEffect(.regular, in: RoundedRectangle(cornerRadius: 24))
        } else {
            Color(red: 0.11, green: 0.125, blue: 0.161, opacity: 0.70)
                .clipShape(RoundedRectangle(cornerRadius: 24))
        }
    }
}

// MARK: - Dark Zen Auth Shell

public struct DarkZenAuthShell<Content: View>: View {
    let title: String
    let content: Content

    public init(title: String, @ViewBuilder content: () -> Content) {
        self.title = title
        self.content = content()
    }

    public var body: some View {
        ScrollView {
            VStack(alignment: .center, spacing: 12) {
                Text(title)
                    .font(.title)
                    .bold()
                content
                    .frame(maxWidth: .infinity, alignment: .center)
            }
            .padding(24)
        }
    }
}

// MARK: - Preview

#Preview {
    DarkZenBackground()
        .previewLayout(.sizeThatFits)
}