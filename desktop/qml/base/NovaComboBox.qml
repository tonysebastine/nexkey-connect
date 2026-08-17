import QtQuick
import QtQuick.Controls
import NexKey

ComboBox {
    id: control
    
    delegate: ItemDelegate {
        width: control.width
        contentItem: Text {
            text: control.textRole ? (model[control.textRole] !== undefined ? model[control.textRole] : modelData) : modelData
            color: Theme.textPrimary
            elide: Text.ElideRight
            verticalAlignment: Text.AlignVCenter
            leftPadding: 12
        }
        background: Rectangle {
            color: highlighted ? Theme.primary : "transparent"
            opacity: highlighted ? 0.3 : 1.0
            radius: 6
        }
        highlighted: control.highlightedIndex === index
    }
    
    background: Rectangle {
        implicitWidth: 160
        implicitHeight: 40
        color: Theme.cardBackground
        border.color: control.visualFocus ? Theme.primary : Theme.cardBorder
        border.width: Theme.borderWidth
        radius: Theme.cornerRadius
    }
    
    contentItem: Text {
        leftPadding: 12
        rightPadding: control.indicator.width + control.spacing
        text: control.displayText
        color: Theme.textPrimary
        verticalAlignment: Text.AlignVCenter
        elide: Text.ElideRight
    }
}

