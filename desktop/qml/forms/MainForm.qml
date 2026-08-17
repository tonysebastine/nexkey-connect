import QtQuick
import QtQuick.Controls
import QtQuick.Layouts
import QtQuick.Controls.Material

import NexKey
import 'qrc:/ui/base'

Form {
    id: mainForm
    
    background: Rectangle {
        color: "transparent"
    }

    RowLayout {
        id: mainRowLayout
        anchors.fill: parent
        spacing: 20

        NovaCard {
            Layout.preferredWidth: parent.width / 3.5
            Layout.preferredHeight: parent.height / 1.5
            padding: 20
            
            ColumnLayout {
                anchors.fill: parent
                spacing: 16

                Label {
                    text: QI18n.Get('service_module')
                    font.bold: true
                    font.pointSize: 16
                    color: Theme.textPrimary
                }
                
                Rectangle {
                    Layout.fillWidth: true
                    height: 1
                    color: Theme.cardBorder
                }

                Label {
                    text: '%1: %2'.arg(QI18n.Get('status')).arg(MainWindow.IsInstalled() ? QI18n.Get('installed') : QI18n.Get('not_installed'))
                    color: Theme.textSecondary
                }
                Label {
                    text: '%1: %2'.arg(QI18n.Get('installed_version')).arg(MainWindow.GetInstalledVersion())
                    color: Theme.textSecondary
                }
                
                Item { Layout.fillHeight: true }

                NovaButton {
                    Layout.fillWidth: true
                    text: MainWindow.IsInstalled() ? QI18n.Get('uninstall') : QI18n.Get('install')
                    onClicked: MainWindow.OnInstallClicked(window)
                }
                NovaButton {
                    Layout.fillWidth: true
                    text: QI18n.Get('reinstall')
                    enabled: MainWindow.IsInstalled()
                    onClicked: MainWindow.OnReinstallClicked(window)
                }
                NovaButton {
                    Layout.fillWidth: true
                    text: QI18n.Get('settings')
                    enabled: MainWindow.IsInstalled()
                    onClicked: SettingsForm.Show(viewLoader)
                }
            }
        }

        NovaCard {
            Layout.preferredWidth: parent.width / 1.8
            Layout.preferredHeight: parent.height / 1.4
            Layout.alignment: Qt.AlignRight
            padding: 20
            
            ColumnLayout {
                anchors.fill: parent
                spacing: 16

                RowLayout {
                    Layout.fillWidth: true
                    Label {
                        text: QI18n.Get('devices')
                        font.bold: true
                        font.pointSize: 16
                        color: Theme.textPrimary
                    }
                    Item { Layout.fillWidth: true }
                    Label {
                        text: '%1: %2'.arg(QI18n.Get('status')).arg(MainWindow.IsPaired() ? QI18n.Get('paired') : QI18n.Get('not_paired'))
                        color: Theme.textSecondary
                    }
                }
                
                Rectangle {
                    Layout.fillWidth: true
                    height: 1
                    color: Theme.cardBorder
                }

                DevicesTableModel {
                    id: devicesTableModel
                }
                
                HorizontalHeaderView {
                    Layout.fillWidth: true
                    id: devicesTableHeader
                    syncView: devicesTableView
                    model: [QI18n.Get('device_name'), QI18n.Get('user'), QI18n.Get('method')]
                    clip: true
                    delegate: Rectangle {
                        color: Theme.cardBackground
                        border.color: Theme.cardBorder
                        border.width: 1
                        implicitHeight: 40
                        Label {
                            color: Theme.textPrimary
                            text: modelData
                            anchors.centerIn: parent
                            font.bold: true
                        }
                    }
                }
                
                TableView {
                    Layout.fillWidth: true
                    Layout.fillHeight: true
                    id: devicesTableView
                    boundsBehavior: Flickable.StopAtBounds
                    columnWidthProvider: function(column) { return devicesTableView.width / 3; }
                    model: devicesTableModel

                    property int selectedRow: -1
                    delegate: ItemDelegate {
                        highlighted: row === devicesTableView.selectedRow
                        onClicked: {
                            devicesTableView.selectedRow = row
                            deviceRemoveBtn.enabled = row !== -1;
                            deviceTestUnlockBtn.enabled = row !== -1;
                        }
                        text: model.tableData
                        
                        background: Rectangle {
                            color: highlighted ? Theme.primary : "transparent"
                            opacity: highlighted ? 0.3 : 1.0
                            radius: 4
                        }
                        
                        contentItem: Text {
                            text: parent.text
                            color: Theme.textPrimary
                            font.pixelSize: 14
                            verticalAlignment: Text.AlignVCenter
                        }
                    }
                }
                
                RowLayout {
                    spacing: 10
                    NovaButton {
                        Layout.fillWidth: true
                        text: QI18n.Get('pair_device')
                        enabled: MainWindow.IsInstalled()
                        onClicked: PairingForm.Show(viewLoader, window)
                    }
                    NovaButton {
                        Layout.fillWidth: true
                        id: deviceRemoveBtn
                        text: QI18n.Get('remove_device')
                        enabled: false
                        onClicked: {
                            showConfirmMessage(QI18n.Get('confirm_remove_device'), function () {
                                let selDevice = devicesTableModel.get(devicesTableView.selectedRow);
                                MainWindow.OnRemoveDeviceClicked(viewLoader, selDevice[0]);
                            });
                        }
                    }
                    NovaButton {
                        Layout.fillWidth: true
                        id: deviceTestUnlockBtn
                        text: QI18n.Get('unlock_test')
                        enabled: false
                        onClicked: {
                            let selDevice = devicesTableModel.get(devicesTableView.selectedRow);
                            let unlockWin = Qt.createComponent("qrc:/ui/UnlockTestWindow.qml").createObject(window, {deviceId: selDevice[0]});
                            unlockWin.show();
                        }
                    }
                }
            }
        }
    }
    
    ColumnLayout {
        anchors.bottom: parent.bottom
        anchors.horizontalCenter: parent.horizontalCenter
        spacing: 8
        width: parent.width
        
        RowLayout {
            Layout.alignment: Qt.AlignHCenter
            spacing: 12
            
            NovaButton {
                text: QI18n.Get('about')
                onClicked: {
                    let aboutWin = Qt.createComponent("qrc:/ui/AboutWindow.qml").createObject(window);
                    aboutWin.show();
                }
            }
            NovaButton {
                text: QI18n.Get('logs')
                onClicked: {
                    let logsWin = Qt.createComponent("qrc:/ui/LogsWindow.qml").createObject(window);
                    logsWin.show();
                }
            }
        }
        
        Label {
            Layout.alignment: Qt.AlignHCenter
            horizontalAlignment: Text.AlignHCenter
            text: 'Version %1'.arg(UpdaterWindow.GetAppVersion())
            color: Theme.textMuted
            font.pixelSize: 11
        }
    }
}

