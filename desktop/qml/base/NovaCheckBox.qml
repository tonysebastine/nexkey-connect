import QtQuick
import QtQuick.Controls
import NexKey

CheckBox {
    id: control
    
    indicator: Rectangle {
        implicitWidth: 22
        implicitHeight: 22
        x: control.leftPadding
        y: parent.height / 2 - height / 2
        radius: 6
        color: Theme.cardBackground
        border.color: control.checked ? Theme.primary : Theme.cardBorder
        border.width: Theme.borderWidth
        
        Behavior on border.color {
            ColorAnimation { duration: 150 }
        }
        
        Rectangle {
            width: 12
            height: 12
            anchors.centerIn: parent
            radius: 3
            color: Theme.primary
            opacity: control.checked ? 1.0 : 0.0
            
            Behavior on opacity {
                NumberAnimation { duration: 150 }
            }
        }
    }
    
    contentItem: Text {
        text: control.text
        font.pixelSize: 13
        color: control.checked ? Theme.textPrimary : Theme.textSecondary
        verticalAlignment: Text.AlignVCenter
        leftPadding: control.indicator.width + control.spacing
    }
}

