import QtQuick
import QtQuick.Controls
import NexKey

NovaInputField {
    id: control
    color: Theme.textPrimary
    placeholderTextColor: Theme.textMuted
    selectByMouse: true
    
    background: Rectangle {
        implicitWidth: 250
        implicitHeight: 40
        color: Theme.cardBackground
        radius: Theme.cornerRadius
        border.color: control.activeFocus ? Theme.primary : Theme.cardBorder
        border.width: Theme.borderWidth
        
        Behavior on border.color {
            ColorAnimation { duration: 150 }
        }
    }
}

