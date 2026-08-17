pragma Singleton
import QtQuick

QtObject {
    // Colors
    readonly property color background: "#0F172A"       // Slate 900
    readonly property color cardBackground: "#1E293B"   // Slate 800
    readonly property color cardBorder: "#334155"       // Slate 700
    readonly property color glassBackground: "#1E293BCC" // Glassmorphism container
    
    // Accents
    readonly property color primary: "#06B6D4"          // Cyan 500
    readonly property color primaryHover: "#22D3EE"     // Cyan 400
    readonly property color secondary: "#8B5CF6"        // Violet 500
    readonly property color accent: "#EC4899"           // Neon Pink
    
    // Text
    readonly property color textPrimary: "#F8FAFC"      // Slate 50
    readonly property color textSecondary: "#94A3B8"    // Slate 400
    readonly property color textMuted: "#64748B"        // Slate 500
    
    // Layout
    readonly property real cornerRadius: 12
    readonly property real borderWidth: 1
}

