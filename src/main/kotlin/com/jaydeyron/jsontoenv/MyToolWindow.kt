package com.jaydeyron.jsontoenv

import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.content.ContentFactory
import java.awt.BorderLayout
import javax.swing.*

class MyToolWindow : ToolWindowFactory {

    override fun shouldBeAvailable(project: Project) = true

    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        val mainPanel = JPanel(BorderLayout(8, 8))

        // Input: JSON
        val jsonInputArea = JTextArea()
        jsonInputArea.lineWrap = true
        jsonInputArea.wrapStyleWord = true

        // Output: ENV
        val envOutputArea = JTextArea()
        envOutputArea.isEditable = false
        envOutputArea.lineWrap = true
        envOutputArea.wrapStyleWord = true

        val splitPane = JSplitPane(
            JSplitPane.VERTICAL_SPLIT,
            JScrollPane(jsonInputArea),
            JScrollPane(envOutputArea)
        )
        splitPane.resizeWeight = 0.65

        val convertButton = JButton("Convert JSON → ENV")
        convertButton.addActionListener {
            envOutputArea.text = Converter.jsonToEnv(jsonInputArea.text)
        }

        mainPanel.add(splitPane, BorderLayout.CENTER)
        mainPanel.add(convertButton, BorderLayout.SOUTH)

        val content = ContentFactory.getInstance()
            .createContent(mainPanel, null, false)

        toolWindow.contentManager.addContent(content)
    }
}