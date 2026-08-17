import QtQuick
import QtQuick.Controls
import NexKey

Button {
    id: control
    
    background: Rectangle {
        implicitWidth: 120
        implicitHeight: 40
        color: control.down ? Theme.secondary : (control.hovered ? Theme.primaryHover : Theme.primary)
        radius: Theme.cornerRadius
        border.color: Theme.cardBorder
        border.width: control.hovered ? Theme.borderWidth : 0
        
        Behavior on color {
            ColorAnimation { duration: 150 }
        }
        
        scale: control.pressed ? 0.96 : 1.0
        Behavior on scale {
            NumberAnimation { duration: 100 }
        }
    }
    
    contentItem: Text {
        text: control.text
        font.bold: true
        color: Theme.textPrimary
        horizontalAlignment: Text.AlignHCenter
        verticalAlignment: Text.AlignVCenter
        elide: Text.ElideRight
    }
}

