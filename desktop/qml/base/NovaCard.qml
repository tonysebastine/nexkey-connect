import QtQuick
import QtQuick.Controls
import QtQuick.Layouts
import NexKey

Rectangle {
    id: rootCard
    radius: Theme.cornerRadius
    color: Theme.glassBackground
    border.color: Theme.cardBorder
    border.width: Theme.borderWidth
    
    property real padding: 16
    property string title: ""
    
    default property alias content: innerContainer.children
    
    ColumnLayout {
        anchors.fill: parent
        anchors.margins: rootCard.padding
        spacing: 10
        
        Label {
            text: rootCard.title
            font.bold: true
            font.pointSize: 13
            color: Theme.textPrimary
            visible: rootCard.title !== ""
            Layout.fillWidth: true
        }
        
        Rectangle {
            Layout.fillWidth: true
            height: 1
            color: Theme.cardBorder
            visible: rootCard.title !== ""
        }
        
        Item {
            id: innerContainer
            Layout.fillWidth: true
            Layout.fillHeight: true
        }
    }
}

