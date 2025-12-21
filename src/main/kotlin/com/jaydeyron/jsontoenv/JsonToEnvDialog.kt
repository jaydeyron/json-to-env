package com.jaydeyron.jsontoenv

import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.components.JBTextArea
import com.intellij.ui.dsl.builder.panel
import com.intellij.util.ui.JBUI
import com.intellij.util.ui.UIUtil
import java.awt.Dimension
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import javax.swing.JComponent
import javax.swing.SwingConstants
import javax.swing.Timer

class JsonToEnvDialog(project: Project) : DialogWrapper(project) {

    private val jsonInputArea = JBTextArea(12, 65).apply {
        lineWrap = true
        wrapStyleWord = true
        font = JBUI.Fonts.create("JetBrains Mono", 13)
        emptyText.text = "Paste Vault JSON here..."
        margin = JBUI.insets(5)
    }

    private val envOutputArea = JBTextArea(8, 65).apply {
        isEditable = false
        lineWrap = true
        wrapStyleWord = true
        font = JBUI.Fonts.create("JetBrains Mono", 13)
        background = UIUtil.getTextFieldBackground()
        margin = JBUI.insets(5)
    }

    // Status label for "Successfully Copied" feedback
    private val statusLabel = JBLabel("").apply {
        foreground = UIUtil.getInactiveTextColor()
        horizontalAlignment = SwingConstants.RIGHT
    }

    init {
        title = "Vault JSON to ENV"
        setOKButtonText("Convert")
        setCancelButtonText("Close")
        init()
    }

    override fun createCenterPanel(): JComponent {
        return panel {
            // Grouping makes it look organized without extra code
            group("Input") {
                row {
                    cell(JBScrollPane(jsonInputArea))
                }
            }

            group("Output") {
                row {
                    label("Generated ENV").bold()
                    // Simple button placement next to label
                    button("Copy to Clipboard") {
                        copyToClipboard(envOutputArea.text)
                    }
                }
                row {
                    cell(JBScrollPane(envOutputArea))
                }
                row {
                    // This label shows the success message
                    cell(statusLabel)
                }
            }

            row {
                comment("Algorithm: Alphabetical Sort | Semicolon (;) Delimited")
            }
        }.apply {
            preferredSize = Dimension(750, 550)
        }
    }

    override fun doOKAction() {
        val result = Converter.jsonToEnv(jsonInputArea.text)
        envOutputArea.text = result

        if (result.isNotBlank() && !result.startsWith("#")) {
            copyToClipboard(result)
            showStatus("✓ Successfully converted and copied!")
        }
    }

    private fun copyToClipboard(text: String) {
        if (text.isNotBlank() && !text.startsWith("#")) {
            val selection = StringSelection(text)
            Toolkit.getDefaultToolkit().systemClipboard.setContents(selection, selection)
            showStatus("✓ Copied to clipboard!")
        }
    }

    private fun showStatus(message: String) {
        statusLabel.text = message
        // Simple timer to hide the message after 3 seconds
        Timer(3000) {
            statusLabel.text = ""
        }.apply {
            isRepeats = false
            start()
        }
    }
}