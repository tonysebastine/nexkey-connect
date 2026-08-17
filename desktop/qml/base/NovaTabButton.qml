import QtQuick
import QtQuick.Controls
import NexKey

TabButton {
    id: control
    
    background: Rectangle {
        color: "transparent"
        
        Rectangle {
            anchors.bottom: parent.bottom
            anchors.horizontalCenter: parent.horizontalCenter
            width: parent.width * 0.8
            height: 3
            color: Theme.primary
            visible: control.checked
            radius: 1.5
        }
    }
    
    contentItem: Text {
        text: control.text
        font.bold: control.checked
        font.pixelSize: 13
        color: control.checked ? Theme.textPrimary : Theme.textSecondary
        horizontalAlignment: Text.AlignHCenter
        verticalAlignment: Text.AlignVCenter
        elide: Text.ElideRight
    }
}

