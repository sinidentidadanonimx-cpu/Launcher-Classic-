import bb.cascades 1.4

Page {
    Container {
        background: Color.create("#000000")
        horizontalAlignment: HorizontalAlignment.Fill
        verticalAlignment: VerticalAlignment.Fill
        layout: StackLayout {
            orientation: LayoutOrientation.TopToBottom
        }

        Container {
            leftPadding: 18
            rightPadding: 18
            topPadding: 16
            bottomPadding: 12
            background: Color.create("#000000")
            layout: StackLayout {
                orientation: LayoutOrientation.LeftToRight
            }

            TextField {
                id: searchField
                hintText: "Buscar con Google"
                inputMode: TextFieldInputMode.Text
                layoutProperties: StackLayoutProperties {
                    spaceQuota: 1
                }
                onTextChanging: appCatalog.setFilter(text)
                onSubmitted: appCatalog.searchGoogle(text)
            }

            Button {
                text: "Buscar"
                onClicked: appCatalog.searchGoogle(searchField.text)
            }
        }

        Container {
            leftPadding: 18
            rightPadding: 18
            bottomPadding: 8
            layout: StackLayout {
                orientation: LayoutOrientation.LeftToRight
            }

            TextField {
                id: targetIdField
                hintText: "ID de app (p. ej. sys.browser)"
                inputMode: TextFieldInputMode.Text
                layoutProperties: StackLayoutProperties {
                    spaceQuota: 1
                }
            }

            Button {
                text: "Añadir app por ID"
                onClicked: {
                    appCatalog.addTargetId(targetIdField.text)
                    targetIdField.text = ""
                }
            }
        }

        Label {
            text: "Apps compatibles"
            textStyle.color: Color.create("#FFFFFF")
            textStyle.fontSize: FontSize.Large
            leftMargin: 18
            topMargin: 8
            bottomMargin: 4
        }

        ListView {
            id: appsGrid
            dataModel: appCatalog.targetsModel
            layout: GridListLayout {
                columnCount: 4
            }
            horizontalAlignment: HorizontalAlignment.Fill
            verticalAlignment: VerticalAlignment.Fill

            listItemComponents: [
                ListItemComponent {
                    type: "item"
                    Container {
                        preferredWidth: 150
                        preferredHeight: 142
                        horizontalAlignment: HorizontalAlignment.Fill
                        verticalAlignment: VerticalAlignment.Fill
                        layout: StackLayout {
                            orientation: LayoutOrientation.TopToBottom
                        }

                        Container {
                            preferredWidth: 88
                            preferredHeight: 88
                            layout: DockLayout {}
                            horizontalAlignment: HorizontalAlignment.Center
                            verticalAlignment: VerticalAlignment.Center
                            background: Color.create("#DCE8F7")
                            topMargin: 6
                            bottomMargin: 4

                            ImageView {
                                imageSource: ListItemData.icon
                                scalingMethod: ScalingMethod.AspectFit
                                preferredWidth: 76
                                preferredHeight: 76
                                horizontalAlignment: HorizontalAlignment.Center
                                verticalAlignment: VerticalAlignment.Center
                            }

                            Label {
                                visible: !ListItemData.icon || ListItemData.icon.length === 0
                                text: ListItemData.label.length > 0
                                        ? ListItemData.label.substring(0, 1).toUpperCase() : "?"
                                textStyle.color: Color.create("#26384D")
                                textStyle.fontSize: FontSize.XXLarge
                                horizontalAlignment: HorizontalAlignment.Center
                                verticalAlignment: VerticalAlignment.Center
                            }
                        }

                        Label {
                            text: ListItemData.label
                            textStyle.color: Color.create("#FFFFFF")
                            textStyle.fontSize: FontSize.Small
                            multiline: true
                            horizontalAlignment: HorizontalAlignment.Center
                            verticalAlignment: VerticalAlignment.Top
                        }
                    }
                }
            ]

            onTriggered: {
                var target = dataModel.data(indexPath)
                appCatalog.openTarget(target.id, target.action)
            }
        }

        Label {
            text: appCatalog.status
            textStyle.color: Color.create("#B8C0CC")
            textStyle.fontSize: FontSize.XSmall
            multiline: true
            leftMargin: 18
            rightMargin: 18
            bottomMargin: 12
        }

        Button {
            text: "Actualizar apps"
            horizontalAlignment: HorizontalAlignment.Center
            onClicked: appCatalog.refreshTargets()
        }
    }
}
