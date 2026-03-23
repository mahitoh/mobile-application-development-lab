package org.example.ui

import javafx.application.Application
import javafx.beans.property.SimpleDoubleProperty
import javafx.beans.property.SimpleIntegerProperty
import javafx.beans.property.SimpleStringProperty
import javafx.collections.FXCollections
import javafx.collections.transformation.FilteredList
import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.geometry.Side
import javafx.scene.Scene
import javafx.scene.chart.PieChart
import javafx.scene.chart.BarChart
import javafx.scene.chart.CategoryAxis
import javafx.scene.chart.NumberAxis
import javafx.scene.chart.XYChart
import javafx.scene.control.*
import javafx.scene.control.cell.PropertyValueFactory
import javafx.scene.control.cell.TextFieldTableCell
import javafx.scene.layout.*
import javafx.scene.paint.Color
import javafx.scene.text.Font
import javafx.scene.text.FontWeight
import javafx.stage.FileChooser
import javafx.stage.Modality
import javafx.stage.Stage
import javafx.stage.StageStyle
import javafx.util.StringConverter
import org.example.io.ExcelReader
import org.example.io.ExcelWriter
import org.example.io.PdfWriter
import org.example.model.Student
import org.example.service.GradeCalculator
import org.example.service.ResultProcessor
import java.awt.Desktop
import java.net.URI
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * MainUI - Modern Black/Gray Theme JavaFX Desktop GUI Application
 * Features: Search, Sort Options, Inline Edit Sheet, Analytics, Rankings
 */
class MainUI : Application() {

    // ════════════════════════════════════════════════════════════════
    // THEME COLORS - BLACK/GRAY
    // ════════════════════════════════════════════════════════════════
    companion object {
        const val BG_DARK = "#000000"
        const val BG_CARD = "#0A0A0A"
        const val BG_SECONDARY = "#141414"
        const val BG_HOVER = "#1C1C1C"
        const val BORDER_COLOR = "#2A2A2A"
        const val ACCENT_BLUE = "#3B82F6"
        const val ACCENT_GREEN = "#22C55E"
        const val ACCENT_GOLD = "#FBBF24"
        const val ACCENT_RED = "#EF4444"
        const val TEXT_PRIMARY = "#FFFFFF"
        const val TEXT_PRIMARY_LIGHT = "#000000"
        const val TEXT_SECONDARY = "#9CA3AF"
        const val TEXT_MUTED = "#6B7280"

        const val GRADE_A = "#22C55E"
        const val GRADE_B = "#4ADE80"
        const val GRADE_C = "#FBBF24"
        const val GRADE_D = "#F97316"
        const val GRADE_F = "#EF4444"

        fun launch() {
            Application.launch(MainUI::class.java)
        }


        fun toggleTheme(isDarkMode: Boolean) {

            val newTheme = if (isDarkMode) BG_DARK else "#FFFFFF"
            val newTextColor = if (isDarkMode) TEXT_PRIMARY else "#000000"
            // Update theme logic here (placeholder for now)
        }


    }


    // ════════════════════════════════════════════════════════════════
    // STATE
    // ════════════════════════════════════════════════════════════════
    private val students = FXCollections.observableArrayList<StudentTableRow>()
    private val displayStudents by lazy { FilteredList<StudentTableRow>(students) }
    private val rankedStudents = FXCollections.observableArrayList<RankedStudentRow>()
    private lateinit var tableView: TableView<StudentTableRow>
    private lateinit var rankingTableView: TableView<RankedStudentRow>
    private lateinit var statusLabel: Label
    private lateinit var tabPane: TabPane
    private lateinit var pieChart: PieChart
    private lateinit var barChart: BarChart<String, Number>
    private lateinit var totalStudentsLabel: Label
    private lateinit var classAverageLabel: Label
    private lateinit var passRateLabel: Label
    private lateinit var highestScoreLabel: Label
    private lateinit var lowestScoreLabel: Label
    private lateinit var failedCountLabel: Label
    private lateinit var searchField: TextField
    private lateinit var sortByCombo: ComboBox<String>
    private lateinit var sortOrderCombo: ComboBox<String>
    private lateinit var gradingSchemeCombo: ComboBox<String>
    private lateinit var countLabel: Label
    private lateinit var topPerformersBox: VBox
    private lateinit var histogramChart: BarChart<String, Number>
    private var loadedFilePath: String? = null
    private var processedStudents: List<Student> = emptyList()
    private var currentSortBy = "Name"
    private var currentSortAscending = true
    private lateinit var mainStage: Stage

    // ════════════════════════════════════════════════════════════════
    // MAIN ENTRY POINT
    // ════════════════════════════════════════════════════════════════
    override fun start(primaryStage: Stage) {
        mainStage = primaryStage
        primaryStage.initStyle(StageStyle.DECORATED) // Explicitly ensure decoration
        primaryStage.title = "Grade Calculator - Pro Analytics"
        primaryStage.isResizable = true
        primaryStage.minWidth = 800.0
        primaryStage.minHeight = 600.0
        primaryStage.scene = createMainScene(primaryStage)
        primaryStage.show()
    }

    // ════════════════════════════════════════════════════════════════
    // CREATE MAIN SCENE
    // ════════════════════════════════════════════════════════════════
    private fun createMainScene(stage: Stage): Scene {
        val layout = createMainLayout(stage)
        return Scene(layout, 1000.0, 700.0).apply {
            stylesheets.add(getActiveStylesheet())
        }
    }

    private var isDarkMode = true

    private fun getActiveStylesheet(): String = if (isDarkMode) createDarkThemeCSS() else createLightThemeCSS()

    // ════════════════════════════════════════════════════════════════
    // THEME MANAGEMENT
    // ════════════════════════════════════════════════════════════════
    private fun applyTheme(stage: Stage) {
        val stylesheets = stage.scene.stylesheets
        stylesheets.clear()
        stylesheets.add(getActiveStylesheet())
        // Force refresh layout
        (stage.scene.root as? VBox)?.style = if (isDarkMode) "-fx-background-color: $BG_DARK;" else "-fx-background-color: #F9FAFB;"
    }

    private fun createLightThemeCSS(): String {
        val css = """
            .root {
                -fx-base: #F3F4F6;
                -fx-background: #F3F4F6;
                -fx-control-inner-background: #FFFFFF;
                -fx-accent: $ACCENT_BLUE;
                
                /* Custom Variables for Light Mode */
                -fx-bg-main: #F3F4F6;
                -fx-bg-card: #FFFFFF;
                -fx-bg-secondary: #E5E7EB;
                -fx-bg-hover: #D1D5DB;
                -fx-border-item: #D1D5DB;
                -fx-text-base: #111827;
                -fx-text-sub: #4B5563;
                -fx-text-mute: #9CA3AF;
            }
            .label {
                -fx-text-fill: -fx-text-base;
            }
            .table-view {
                -fx-background-color: -fx-bg-card;
                -fx-table-cell-border-color: -fx-border-item;
                -fx-border-color: -fx-border-item;
            }
            .table-view .column-header {
                -fx-background-color: -fx-bg-secondary;
                -fx-border-color: -fx-border-item;
            }
            .table-view .column-header .label {
                -fx-text-fill: $ACCENT_BLUE;
                -fx-font-weight: bold;
            }
            .table-row-cell {
                -fx-background-color: -fx-bg-card;
                -fx-text-fill: -fx-text-base;
            }
            .table-row-cell:odd {
                -fx-background-color: #F9FAFB;
            }
            .table-row-cell:selected {
                -fx-background-color: -fx-bg-hover;
                -fx-text-fill: #000000;
            }
            .tab-pane .tab-header-area .tab-header-background {
                -fx-background-color: -fx-bg-secondary;
            }
            .tab {
                -fx-background-color: -fx-bg-secondary;
                -fx-background-radius: 8 8 0 0;
                -fx-padding: 10 25;
            }
            .tab:selected {
                -fx-background-color: $ACCENT_BLUE;
            }
            .tab .tab-label {
                -fx-text-fill: -fx-text-sub;
                -fx-font-weight: bold;
            }
            .tab:selected .tab-label {
                -fx-text-fill: #FFFFFF;
            }
            .text-field {
                -fx-background-color: -fx-bg-card;
                -fx-text-fill: -fx-text-base;
                -fx-border-color: -fx-border-item;
                -fx-border-radius: 6;
                -fx-background-radius: 6;
                -fx-padding: 8;
            }
            .combo-box {
                -fx-background-color: -fx-bg-card;
                -fx-border-color: -fx-border-item;
                -fx-border-radius: 6;
                -fx-background-radius: 6;
            }
            .combo-box .list-cell {
                -fx-text-fill: -fx-text-base;
            }
            .chart-pie-label { -fx-fill: -fx-text-sub; }
            .chart-legend-item { -fx-text-fill: -fx-text-sub; }
            .chart-title { -fx-text-fill: -fx-text-base; -fx-font-size: 14px; }
            .axis { -fx-tick-label-fill: -fx-text-mute; }
            .axis-label { -fx-text-fill: -fx-text-sub; }
            .chart-plot-background { -fx-background-color: -fx-bg-card; }
        """.trimIndent()
        
        val tempFile = java.io.File.createTempFile("light-theme", ".css")
        tempFile.deleteOnExit()
        tempFile.writeText(css)
        return tempFile.toURI().toString()
    }

    private fun createDarkThemeCSS(): String {
        val css = """
            .root {
                -fx-base: $BG_DARK;
                -fx-background: $BG_DARK;
                -fx-control-inner-background: $BG_CARD;
                -fx-accent: $ACCENT_BLUE;
                
                /* Custom Variables for Dark Mode */
                -fx-bg-main: $BG_DARK;
                -fx-bg-card: $BG_CARD;
                -fx-bg-secondary: $BG_SECONDARY;
                -fx-bg-hover: $BG_HOVER;
                -fx-border-item: $BORDER_COLOR;
                -fx-text-base: $TEXT_PRIMARY;
                -fx-text-sub: $TEXT_SECONDARY;
                -fx-text-mute: $TEXT_MUTED;
            }
            .label {
                -fx-text-fill: -fx-text-base;
            }
            .table-view {
                -fx-background-color: -fx-bg-card;
                -fx-table-cell-border-color: -fx-border-item;
                -fx-border-color: -fx-border-item;
                -fx-border-radius: 8;
                -fx-background-radius: 8;
            }
            .table-view .column-header {
                -fx-background-color: -fx-bg-secondary;
                -fx-border-color: -fx-border-item;
            }
            .table-view .column-header .label {
                -fx-text-fill: $ACCENT_BLUE;
                -fx-font-weight: bold;
                -fx-font-size: 11px;
            }
            .table-row-cell {
                -fx-background-color: -fx-bg-card;
                -fx-text-fill: -fx-text-base;
                -fx-border-color: transparent transparent -fx-border-item transparent;
            }
            .table-row-cell:selected {
                -fx-background-color: -fx-bg-hover;
            }
            .table-row-cell:hover {
                -fx-background-color: -fx-bg-secondary;
            }
            .table-row-cell:odd {
                -fx-background-color: -fx-bg-secondary;
            }
            .tab-pane .tab-header-area .tab-header-background {
                -fx-background-color: -fx-bg-main;
            }
            .tab-pane .tab-header-area {
                -fx-padding: 5 0 0 10;
            }
            .tab {
                -fx-background-color: -fx-bg-secondary;
                -fx-background-radius: 8 8 0 0;
                -fx-padding: 10 25;
            }
            .tab:selected {
                -fx-background-color: $ACCENT_BLUE;
            }
            .tab .tab-label {
                -fx-text-fill: -fx-text-base;
                -fx-font-weight: bold;
                -fx-font-size: 12px;
            }
            .scroll-pane, .scroll-pane .viewport {
                -fx-background-color: -fx-bg-main;
            }
            .text-field {
                -fx-background-color: -fx-bg-secondary;
                -fx-text-fill: -fx-text-base;
                -fx-border-color: -fx-border-item;
                -fx-border-radius: 6;
                -fx-background-radius: 6;
                -fx-padding: 8;
            }
            .text-field:focused {
                -fx-border-color: $ACCENT_BLUE;
            }
            .combo-box {
                -fx-background-color: -fx-bg-secondary;
                -fx-border-color: -fx-border-item;
                -fx-border-radius: 6;
                -fx-background-radius: 6;
            }
            .combo-box .list-cell {
                -fx-text-fill: -fx-text-base;
                -fx-background-color: -fx-bg-secondary;
            }
            .combo-box-popup .list-view {
                -fx-background-color: -fx-bg-card;
            }
            .combo-box-popup .list-cell {
                -fx-background-color: -fx-bg-card;
                -fx-text-fill: -fx-text-base;
            }
            .combo-box-popup .list-cell:hover {
                -fx-background-color: -fx-bg-hover;
            }
            .chart-pie-label {
                -fx-fill: -fx-text-base;
            }
            .chart-legend {
                -fx-background-color: transparent;
            }
            .chart-legend-item {
                -fx-text-fill: -fx-text-base;
            }
            .chart-title {
                -fx-text-fill: -fx-text-base;
                -fx-font-size: 14px;
            }
            .chart-plot-background {
                -fx-background-color: -fx-bg-card;
            }
            .axis {
                -fx-tick-label-fill: -fx-text-sub;
            }
            .axis-label {
                -fx-text-fill: -fx-text-sub;
            }
        """.trimIndent()

        val tempFile = java.io.File.createTempFile("dark-theme", ".css")
        tempFile.deleteOnExit()
        tempFile.writeText(css)
        return tempFile.toURI().toString()
    }


    fun createMainLayout(stage: Stage): VBox {
        return VBox(0.0).apply {
            style = "-fx-background-color: -fx-bg-main;"
            
            val header = createHeader()
            val toolbar = createToolbar(stage)
            val searchBar = createSearchAndSortBar()
            tabPane = createTabPane()
            val statusBar = createStatusBar()

            children.addAll(header, toolbar, searchBar, tabPane, statusBar)
            VBox.setVgrow(tabPane, Priority.ALWAYS)
        }
    }


    // ════════════════════════════════════════════════════════════════
    // HEADER
    // ════════════════════════════════════════════════════════════════
    private fun createHeader(): HBox {
        return HBox().apply {
            alignment = Pos.CENTER_LEFT
            padding = Insets(20.0, 30.0, 15.0, 30.0)
            spacing = 20.0
            style = "-fx-background-color: linear-gradient(to right, -fx-bg-main, -fx-bg-secondary);"

            // Logo area
            val logoBox = HBox(15.0).apply {
                alignment = Pos.CENTER_LEFT

                val iconBox = VBox().apply {
                    alignment = Pos.CENTER
                    padding = Insets(10.0)
                    style = "-fx-background-color: $ACCENT_BLUE; -fx-background-radius: 12;"
                    children.add(Label("📊").apply { font = Font.font(20.0) })
                }

                val titleBox = VBox(2.0).apply {
                    children.addAll(
                        Label("GradePro Analytical").apply {
                            font = Font.font("Segoe UI", FontWeight.BOLD, 22.0)
                            // textFill is handled by CSS .label
                        },
                        Label("Intelligent Result & Performance Processor").apply {
                            font = Font.font("Segoe UI", 11.0)
                            style = "-fx-text-fill: -fx-text-sub;"
                        }
                    )
                }
                children.addAll(iconBox, titleBox)
            }

            children.add(logoBox)

            // Spacer
            val spacer = Region()
            HBox.setHgrow(spacer, Priority.ALWAYS)
            children.add(spacer)

            // Theme Toggle
            val themeBtn = Button("🌙").apply {
                style = "-fx-background-color: -fx-bg-secondary; -fx-text-fill: -fx-text-base; -fx-background-radius: 20; -fx-cursor: hand;"
                padding = Insets(8.0, 12.0, 8.0, 12.0)
                setOnAction {
                    isDarkMode = !isDarkMode
                    text = if (isDarkMode) "🌙" else "☀️"
                    applyTheme(mainStage)
                    updateStatus("Switched to ${if (isDarkMode) "Dark" else "Light"} Mode")
                }
            }

            // File info badge
            countLabel = Label("No file loaded").apply {
                font = Font.font("Segoe UI", 12.0)
                padding = Insets(8.0, 16.0, 8.0, 16.0)
                style = "-fx-background-color: -fx-bg-secondary; -fx-background-radius: 20; -fx-text-fill: -fx-text-sub;"
            }

            // Grading Scheme Badge
            val schemeLabel = Label("Scheme:").apply {
                font = Font.font("Segoe UI", 11.0)
                textFill = Color.web(TEXT_MUTED)
            }
            gradingSchemeCombo = ComboBox(FXCollections.observableArrayList(
                "Standard (A–F)", "GPA (4.0 Scale)"
            )).apply {
                value = "Standard (A–F)"
                style = """
                    -fx-background-color: -fx-bg-secondary;
                    -fx-text-fill: -fx-text-base;
                    -fx-border-color: -fx-border-item;
                    -fx-border-radius: 20;
                    -fx-background-radius: 20;
                    -fx-padding: 2 10;
                """.trimIndent()
                
                setOnAction { 
                    applyGradingScheme(value)
                    if (processedStudents.isNotEmpty()) {
                        handleProcess() // Re-process with new scheme
                    }
                }
            }
            
            children.addAll(schemeLabel, gradingSchemeCombo, countLabel, themeBtn)
        }
    }

    // ════════════════════════════════════════════════════════════════
    // TOOLBAR
    // ════════════════════════════════════════════════════════════════
    private fun createToolbar(stage: Stage): HBox {
        return HBox(10.0).apply {
            alignment = Pos.CENTER_LEFT
            padding = Insets(12.0, 30.0, 12.0, 30.0)
            style = "-fx-background-color: -fx-bg-card; -fx-border-color: -fx-border-item; -fx-border-width: 0 0 1 0;"

            val uploadBtn = createToolbarButton("Upload", ACCENT_BLUE) { handleUpload(stage) }
            val processBtn = createToolbarButton("Process", ACCENT_GREEN) { handleProcess() }
            val exportBtn = createToolbarButton("Export All", ACCENT_GOLD) { handleExport(stage) }
            val pdfBtn = createToolbarButton("Export PDF", ACCENT_BLUE) { handleExportPdf(stage) }
            val shareBtn = createToolbarButton("Share Results", ACCENT_BLUE) { handleShareMenu(stage) }
            val clearBtn = createToolbarButton("Clear All", ACCENT_RED) { handleClear() }

            children.addAll(uploadBtn, processBtn, exportBtn, pdfBtn, shareBtn, clearBtn)


        }
    }

    private fun createToolbarButton(text: String, color: String, action: () -> Unit): Button {
        return Button(text).apply {
            style = """
                -fx-background-color: ${color}20;
                -fx-text-fill: $color;
                -fx-font-size: 12px;
                -fx-font-weight: bold;
                -fx-padding: 10 20;
                -fx-cursor: hand;
                -fx-background-radius: 6;
                -fx-border-color: ${color}40;
                -fx-border-radius: 6;
            """.trimIndent()
            prefWidth = 110.0
            setOnAction { action() }

            setOnMouseEntered {
                style = """
                    -fx-background-color: ${color}40;
                    -fx-text-fill: $color;
                    -fx-font-size: 12px;
                    -fx-font-weight: bold;
                    -fx-padding: 10 20;
                    -fx-cursor: hand;
                    -fx-background-radius: 6;
                    -fx-border-color: $color;
                    -fx-border-radius: 6;
                """.trimIndent()
            }
            setOnMouseExited {
                style = """
                    -fx-background-color: ${color}20;
                    -fx-text-fill: $color;
                    -fx-font-size: 12px;
                    -fx-font-weight: bold;
                    -fx-padding: 10 20;
                    -fx-cursor: hand;
                    -fx-background-radius: 6;
                    -fx-border-color: ${color}40;
                    -fx-border-radius: 6;
                """.trimIndent()
            }
        }
    }

    // ════════════════════════════════════════════════════════════════
    // SEARCH & SORT BAR
    // ════════════════════════════════════════════════════════════════
    private fun createSearchAndSortBar(): HBox {
        return HBox(15.0).apply {
            alignment = Pos.CENTER_LEFT
            padding = Insets(12.0, 30.0, 12.0, 30.0)
            style = "-fx-background-color: -fx-bg-secondary;"

            // Search field
            searchField = TextField().apply {
                promptText = "Search students by name, course..."
                prefWidth = 350.0
                style = """
                    -fx-background-color: -fx-bg-card;
                    -fx-text-fill: -fx-text-base;
                    -fx-prompt-text-fill: -fx-text-mute;
                    -fx-border-color: -fx-border-item;
                    -fx-border-radius: 6;
                    -fx-background-radius: 6;
                    -fx-padding: 10;
                    -fx-font-size: 13px;
                """.trimIndent()

                textProperty().addListener { _, _, newValue ->
                    applySearch(newValue)
                }
            }

            // Search icon label
            val searchIcon = Label("🔍").apply {
                font = Font.font(14.0)
            }

            val searchBox = HBox(8.0).apply {
                alignment = Pos.CENTER_LEFT
                children.addAll(searchIcon, searchField)
            }

            // Spacer
            val spacer = Region()
            HBox.setHgrow(spacer, Priority.ALWAYS)

            // Grading Scheme combo
            val schemeLabel = Label("Scheme:").apply {
                font = Font.font("Segoe UI", 12.0)
                style = "-fx-text-fill: -fx-text-sub;"
            }

            gradingSchemeCombo = ComboBox(
                FXCollections.observableArrayList(
                    "Standard (A-F)", "GPA (4.0 Scale)"
                )
            ).apply {
                value = "Standard (A-F)"
                prefWidth = 160.0
                style = """
                    -fx-background-color: -fx-bg-card;
                    -fx-border-color: -fx-border-item;
                    -fx-border-radius: 6;
                    -fx-background-radius: 6;
                """.trimIndent()

                setOnAction { 
                    applyGradingScheme(value)
                    if (students.isNotEmpty()) handleProcess() // Re-process if data exists
                }
            }

            // Sort By combo
            val sortLabel = Label("Sort by:").apply {
                font = Font.font("Segoe UI", 12.0)
                textFill = Color.web(TEXT_SECONDARY)
            }

            sortByCombo = ComboBox(
                FXCollections.observableArrayList(
                    "Name", "Course Code", "Attendance", "CA", "Exam", "Total", "Grade"
                )
            ).apply {
                value = "Name"
                prefWidth = 140.0
                style = """
                    -fx-background-color: -fx-bg-card;
                    -fx-border-color: -fx-border-item;
                    -fx-border-radius: 6;
                    -fx-background-radius: 6;
                """.trimIndent()

                setOnAction { applySort() }
            }

            // Sort Order combo
            sortOrderCombo = ComboBox(
                FXCollections.observableArrayList(
                    "Ascending (A→Z, 0→100)", "Descending (Z→A, 100→0)"
                )
            ).apply {
                value = "Ascending (A→Z, 0→100)"
                prefWidth = 180.0
                style = """
                    -fx-background-color: -fx-bg-card;
                    -fx-border-color: -fx-border-item;
                    -fx-border-radius: 6;
                    -fx-background-radius: 6;
                """.trimIndent()

                setOnAction { applySort() }
            }

            children.addAll(searchBox, spacer, schemeLabel, gradingSchemeCombo, sortLabel, sortByCombo, sortOrderCombo)
        }
    }

    private fun applySearch(query: String) {
        val lowerQuery = query.lowercase().trim()
        displayStudents.setPredicate { row ->
            if (lowerQuery.isEmpty()) true
            else {
                row.name.lowercase().contains(lowerQuery) ||
                        row.courseCode.lowercase().contains(lowerQuery) ||
                        row.courseName.lowercase().contains(lowerQuery) ||
                        row.grade.lowercase().contains(lowerQuery)
            }
        }
        updateCountLabel()
    }

    private fun applySort() {
        val sortBy = sortByCombo.value ?: "Name"
        val ascending = sortOrderCombo.value?.startsWith("Ascending") ?: true

        // Use proper comparator for sorting
        val comparator: Comparator<Student> = when (sortBy) {
            "Name" -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.name }
            "Course Code" -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.courseCode }
            "Attendance" -> compareBy { it.attendance }
            "CA" -> compareBy { it.ca }
            "Exam" -> compareBy { it.exam }
            "Total" -> compareBy { it.total }
            "Grade" -> compareBy {
                // Get rank from active strategy (lower value = better grade)
                GradeCalculator.strategy.gradeLabels.indexOf(it.grade).let { idx ->
                    if (idx == -1) 99 else idx
                }
            }

            else -> compareBy { it.name }
        }

        val finalComparator = if (ascending) comparator else comparator.reversed()

        processedStudents = processedStudents.sortedWith(finalComparator)
        students.clear()
        processedStudents.forEach { students.add(StudentTableRow(it)) }

        // Re-apply search filter
        applySearch(searchField.text)
        updateRankings()

        val order = if (ascending) "↑" else "↓"
        updateStatus("Sorted by $sortBy $order")
    }

    private fun getGradeColor(grade: String): Color {
        return when {
            grade.startsWith("A") || grade == "4.0" -> Color.web(GRADE_A)
            grade.startsWith("B") || grade == "3.0" -> Color.web(GRADE_B)
            grade.startsWith("C") || grade == "2.0" -> Color.web(GRADE_C)
            grade.startsWith("D") || grade == "1.0" -> Color.web(GRADE_D)
            grade == "F" || grade == "0.0" -> Color.web(GRADE_F)
            else -> Color.web(TEXT_MUTED)
        }
    }

    private fun getGradeHexColor(grade: String): String {
        return when {
            grade.startsWith("A") || grade == "4.0" -> GRADE_A
            grade.startsWith("B") || grade == "3.0" -> GRADE_B
            grade.startsWith("C") || grade == "2.0" -> GRADE_C
            grade.startsWith("D") || grade == "1.0" -> GRADE_D
            grade == "F" || grade == "0.0" -> GRADE_F
            else -> BG_SECONDARY
        }
    }

    private fun updateCountLabel() {
        val filtered = displayStudents.size
        val total = students.size
        countLabel.text = if (total == 0) "No file loaded"
        else if (filtered == total) "$total students"
        else "$filtered of $total students"
    }

    // ════════════════════════════════════════════════════════════════
    // TAB PANE
    // ════════════════════════════════════════════════════════════════
    private fun createTabPane(): TabPane {
        tabPane = TabPane().apply {
            tabClosingPolicy = TabPane.TabClosingPolicy.UNAVAILABLE
            side = Side.TOP
            style = "-fx-background-color: -fx-bg-main;"

            tabs.addAll(
                createStudentsTab(),
                createAnalyticsTab(),
                createRankingsTab(),
                createInsightsTab()
            )
        }
        return tabPane
    }

    // ════════════════════════════════════════════════════════════════
    // TAB 1: STUDENTS DATA (with inline edit)
    // ════════════════════════════════════════════════════════════════
    private fun createStudentsTab(): Tab {
        return Tab("Students").apply {
            content = VBox(10.0).apply {
                padding = Insets(15.0, 20.0, 15.0, 20.0)
                style = "-fx-background-color: -fx-bg-main;"

                // Info bar
                val infoBar = HBox(15.0).apply {
                    alignment = Pos.CENTER_LEFT
                    padding = Insets(10.0, 15.0, 10.0, 15.0)
                    style = "-fx-background-color: -fx-bg-card; -fx-background-radius: 8; -fx-border-color: -fx-border-item; -fx-border-radius: 8;"

                    children.addAll(
                        Label("💡").apply { font = Font.font(14.0) },
                        Label("Double-click a row to edit student data").apply {
                            font = Font.font("Segoe UI", 12.0)
                            textFill = Color.web(TEXT_SECONDARY)
                        }
                    )
                }

                children.add(infoBar)
                children.add(createStudentTable())
                VBox.setVgrow(children[1], Priority.ALWAYS)
            }
        }
    }

    private fun createStudentTable(): TableView<StudentTableRow> {
        tableView = TableView<StudentTableRow>().apply {
            items = displayStudents
            style =
                "-fx-background-color: -fx-bg-card; -fx-border-color: -fx-border-item; -fx-border-radius: 8; -fx-background-radius: 8;"

            // Double-click to edit
            setRowFactory { tv ->
                TableRow<StudentTableRow>().apply {
                    setOnMouseClicked { event ->
                        if (event.clickCount == 2 && !isEmpty) {
                            showEditDialog(item)
                        }
                    }
                }
            }

            // Make table fill width
            columnResizePolicy = TableView.CONSTRAINED_RESIZE_POLICY

            columns.addAll(
                createTextColumn<StudentTableRow>("NAME", "name", 200.0),
                createTextColumn<StudentTableRow>("COURSE", "courseCode", 100.0),
                createTextColumn<StudentTableRow>("SUBJECT", "courseName", 220.0),
                createNumericColumn<StudentTableRow>("ATT (10)", "attendance", 80.0),
                createNumericColumn<StudentTableRow>("CA (20)", "ca", 80.0),
                createNumericColumn<StudentTableRow>("EXAM (70)", "exam", 80.0),
                createNumericColumn<StudentTableRow>("TOTAL", "total", 90.0),
                createGradeColumn()
            )
        }
        return tableView
    }

    // ════════════════════════════════════════════════════════════════
    // EDIT DIALOG (In-Editor Sheet) - Non-blocking popup
    // ════════════════════════════════════════════════════════════════
    private fun showEditDialog(row: StudentTableRow) {
        // Find original student
        val originalIndex = students.indexOf(row)

        // Form fields
        val nameField = createEditField(row.name)
        val courseCodeField = createEditField(row.courseCode)
        val courseNameField = createEditField(row.courseName)
        val attField = createEditField(row.attendance.toString())
        val caField = createEditField(row.ca.toString())
        val examField = createEditField(row.exam.toString())

        val dialog = Stage().apply {
            initOwner(mainStage)
            initModality(Modality.WINDOW_MODAL)
            initStyle(StageStyle.DECORATED)
            title = "Edit Student - ${row.name}"
            isResizable = false
        }

        val content = VBox(0.0).apply {
            style = "-fx-background-color: -fx-bg-card;"

            // Header
            val header = HBox().apply {
                alignment = Pos.CENTER_LEFT
                padding = Insets(15.0, 20.0, 15.0, 20.0)
                style = "-fx-background-color: -fx-bg-secondary;"

                children.addAll(
                    Label("Edit Student").apply {
                        font = Font.font("Segoe UI", FontWeight.BOLD, 16.0)
                        style = "-fx-text-fill: -fx-text-base;"
                    }
                )
            }

            // Form
            val form = VBox(12.0).apply {
                padding = Insets(20.0)

                children.addAll(
                    createEditRow("Student Name", nameField),
                    HBox(10.0).apply {
                        children.addAll(
                            createEditRow("Course Code", courseCodeField).apply {
                                HBox.setHgrow(
                                    this,
                                    Priority.ALWAYS
                                )
                            },
                            createEditRow("Course Name", courseNameField).apply { HBox.setHgrow(this, Priority.ALWAYS) }
                        )
                    },
                    HBox(10.0).apply {
                        children.addAll(
                            createEditRow("Attendance (0-10)", attField).apply { HBox.setHgrow(this, Priority.ALWAYS) },
                            createEditRow("CA (0-20)", caField).apply { HBox.setHgrow(this, Priority.ALWAYS) },
                            createEditRow("Exam (0-70)", examField).apply { HBox.setHgrow(this, Priority.ALWAYS) }
                        )
                    }
                )
            }

            // Buttons
            val buttons = HBox(10.0).apply {
                alignment = Pos.CENTER_RIGHT
                padding = Insets(10.0, 20.0, 20.0, 20.0)

                val cancelBtn = Button("Cancel").apply {
                    prefWidth = 90.0
                    style =
                        "-fx-background-color: -fx-bg-secondary; -fx-text-fill: -fx-text-sub; -fx-padding: 8 16; -fx-background-radius: 4; -fx-cursor: hand;"
                    setOnAction { dialog.close() }
                }

                val saveBtn = Button("Save").apply {
                    prefWidth = 90.0
                    style =
                        "-fx-background-color: $ACCENT_BLUE; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 16; -fx-background-radius: 4; -fx-cursor: hand;"
                    setOnAction {
                        try {
                            val updatedStudent = Student(
                                name = nameField.text,
                                courseCode = courseCodeField.text,
                                courseName = courseNameField.text,
                                scores = mapOf(
                                    "Attendance" to (attField.text.toDoubleOrNull() ?: 0.0),
                                    "CA" to (caField.text.toDoubleOrNull() ?: 0.0),
                                    "Exam" to (examField.text.toDoubleOrNull() ?: 0.0)
                                )
                            )

                            ResultProcessor.process(listOf(updatedStudent))

                            if (originalIndex >= 0) {
                                processedStudents = processedStudents.toMutableList().apply {
                                    set(originalIndex, updatedStudent)
                                }
                                students[originalIndex] = StudentTableRow(updatedStudent)
                            }

                            updateAnalytics()
                            updateRankings()
                            updateStatus("Student '${updatedStudent.name}' updated")
                            dialog.close()
                        } catch (e: Exception) {
                            updateStatus("Error: ${e.message}")
                        }
                    }
                }

                children.addAll(cancelBtn, saveBtn)
            }

            children.addAll(header, form, buttons)
        }

        dialog.scene = Scene(content, 480.0, 320.0).apply {
            stylesheets.add(getActiveStylesheet())
        }

        // Center on parent
        dialog.setOnShown {
            dialog.x = mainStage.x + (mainStage.width - dialog.width) / 2
            dialog.y = mainStage.y + (mainStage.height - dialog.height) / 2
        }

        dialog.show()
    }

    private fun createEditField(value: String): TextField {
        return TextField(value).apply {
            style = """
                -fx-background-color: -fx-bg-main;
                -fx-text-fill: -fx-text-base;
                -fx-border-color: -fx-border-item;
                -fx-border-radius: 6;
                -fx-background-radius: 6;
                -fx-padding: 10;
                -fx-font-size: 13px;
            """.trimIndent()
        }
    }

    private fun createEditRow(label: String, field: TextField): VBox {
        return VBox(6.0).apply {
            children.addAll(
                Label(label).apply {
                    font = Font.font("Segoe UI", 11.0)
                    style = "-fx-text-fill: -fx-text-sub;"
                },
                field
            )
        }
    }

    private inline fun <reified T> createTextColumn(
        title: String,
        property: String,
        width: Double
    ): TableColumn<T, String> {
        return TableColumn<T, String>(title).apply {
            cellValueFactory = PropertyValueFactory(property)
            prefWidth = width
            style = "-fx-alignment: CENTER-LEFT;"

            setCellFactory {
                object : TableCell<T, String>() {
                    override fun updateItem(value: String?, empty: Boolean) {
                        super.updateItem(value, empty)
                        text = if (empty || value == null) null else value
                        style = "-fx-text-fill: -fx-text-base; -fx-padding: 8;"
                    }
                }
            }
        }
    }

    private inline fun <reified T> createNumericColumn(
        title: String,
        property: String,
        width: Double
    ): TableColumn<T, Double> {
        return TableColumn<T, Double>(title).apply {
            cellValueFactory = PropertyValueFactory(property)
            prefWidth = width

            setCellFactory {
                object : TableCell<T, Double>() {
                    override fun updateItem(value: Double?, empty: Boolean) {
                        super.updateItem(value, empty)
                        text = if (empty || value == null) null else "%.1f".format(value)
                        style = "-fx-alignment: CENTER; -fx-text-fill: -fx-text-base; -fx-padding: 8;"
                    }
                }
            }
        }
    }

    private fun createGradeColumn(): TableColumn<StudentTableRow, String> {
        return TableColumn<StudentTableRow, String>("GRADE").apply {
            cellValueFactory = PropertyValueFactory("grade")
            prefWidth = 80.0

            setCellFactory {
                object : TableCell<StudentTableRow, String>() {
                    override fun updateItem(grade: String?, empty: Boolean) {
                        super.updateItem(grade, empty)
                        if (empty || grade.isNullOrEmpty()) {
                            text = null
                            graphic = null
                        } else {
                            text = null
                            graphic = Label(grade).apply {
                                prefWidth = 45.0
                                alignment = Pos.CENTER
                                font = Font.font("Segoe UI", FontWeight.BOLD, 13.0)
                                val bgColor = getGradeHexColor(grade)
                                val txtColor = if (bgColor == GRADE_C) "#000" else "#fff"
                                style = "-fx-background-color: $bgColor; -fx-background-radius: 6; -fx-padding: 4 12; -fx-text-fill: $txtColor;"
                            }
                        }
                    }
                }
            }
        }
    }

    // ════════════════════════════════════════════════════════════════
    // TAB 2: ANALYTICS
    // ════════════════════════════════════════════════════════════════
    private fun createAnalyticsTab(): Tab {
        return Tab("Analytics").apply {
            content = ScrollPane().apply {
                isFitToWidth = true
                style = "-fx-background-color: -fx-bg-main;"

                content = VBox(25.0).apply {
                    padding = Insets(20.0, 30.0, 30.0, 30.0)
                    style = "-fx-background-color: -fx-bg-main;"

                    topPerformersBox = VBox(10.0).apply {
                        alignment = Pos.CENTER_LEFT
                        padding = Insets(15.0)
                        style = "-fx-background-color: -fx-bg-card; -fx-background-radius: 12; -fx-border-color: -fx-border-item; -fx-border-radius: 12;"
                        children.add(Label("🏆 Top Performers").apply {
                            font = Font.font("Segoe UI", FontWeight.BOLD, 16.0)
                            textFill = Color.web(ACCENT_GOLD)
                        })
                    }

                    children.addAll(
                        createStatsCards(),
                        topPerformersBox,
                        createChartsRow()
                    )
                }
            }
        }
    }

    private fun createStatsCards(): HBox {
        return HBox(12.0).apply {
            alignment = Pos.CENTER

            val card1 = createStatCard("Total Students", "0", ACCENT_BLUE)
            totalStudentsLabel = card1.second

            val card2 = createStatCard("Class Average", "0.0", ACCENT_GREEN)
            classAverageLabel = card2.second

            val card3 = createStatCard("Pass Rate", "0%", "#10B981")
            passRateLabel = card3.second

            val card4 = createStatCard("Highest Score", "0.0", ACCENT_GOLD)
            highestScoreLabel = card4.second

            val card5 = createStatCard("Lowest Score", "0.0", "#F97316")
            lowestScoreLabel = card5.second

            val card6 = createStatCard("Failed Count", "0", ACCENT_RED)
            failedCountLabel = card6.second

            children.addAll(card1.first, card2.first, card3.first, card4.first, card5.first, card6.first)
        }
    }

    private fun createStatCard(title: String, value: String, color: String): Pair<VBox, Label> {
        val valueLabel = Label(value).apply {
            font = Font.font("Segoe UI", FontWeight.BOLD, 28.0)
            textFill = Color.web(color)
        }

        val card = VBox(8.0).apply {
            alignment = Pos.CENTER
            padding = Insets(20.0, 15.0, 20.0, 15.0)
            prefWidth = 150.0
            style = """
                -fx-background-color: -fx-bg-card;
                -fx-background-radius: 10;
                -fx-border-color: -fx-border-item;
                -fx-border-width: 1;
                -fx-border-radius: 10;
            """.trimIndent()

            // Colored indicator bar
            val indicator = Region().apply {
                prefHeight = 3.0
                prefWidth = 60.0
                style = "-fx-background-color: $color; -fx-background-radius: 2;"
            }


            children.addAll(
                indicator,
                valueLabel,
                Label(title).apply {
                    font = Font.font("Segoe UI", 11.0)
                    style = "-fx-text-fill: -fx-text-mute;"
                }
            )
        }

        return Pair(card, valueLabel)
    }

    private fun createChartsRow(): HBox {
        return HBox(20.0).apply {
            alignment = Pos.CENTER

            // Pie Chart
            pieChart = PieChart().apply {
                title = "Grade Distribution"
                prefWidth = 420.0
                prefHeight = 320.0
                labelsVisible = true
                legendSide = Side.BOTTOM
                style = "-fx-background-color: transparent;"
            }

            // Bar Chart
            val xAxis = CategoryAxis().apply { label = "Grade" }
            val yAxis = NumberAxis().apply { label = "Count" }


            barChart = BarChart(xAxis, yAxis).apply {

                title = "Students per Grade"

                prefWidth = 420.0

                prefHeight = 300.0
                isLegendVisible = false

                style = "-fx-background-color: transparent;"

                data.forEach { series ->
                    series.data.forEach { data ->
                        Tooltip.install(data.node, Tooltip("${data.xValue}: ${data.yValue} students"))
                    }
                }
            }


            children.addAll(
                VBox(pieChart).apply {
                    padding = Insets(15.0)
                    style =
                        "-fx-background-color: -fx-bg-card; -fx-background-radius: 10; -fx-border-color: -fx-border-item; -fx-border-radius: 10;"
                },
                VBox(barChart).apply {
                    padding = Insets(15.0)
                    style =
                        "-fx-background-color: -fx-bg-card; -fx-background-radius: 10; -fx-border-color: -fx-border-item; -fx-border-radius: 10;"
                }
            )
        }
    }

    // ════════════════════════════════════════════════════════════════
    // TAB 3: RANKINGS
    // ════════════════════════════════════════════════════════════════
    private fun createRankingsTab(): Tab {
        return Tab("Rankings").apply {
            content = VBox(15.0).apply {
                padding = Insets(15.0, 20.0, 15.0, 20.0)
                style = "-fx-background-color: -fx-bg-main;"

                // Legend
                children.add(HBox(15.0).apply {
                    alignment = Pos.CENTER
                    children.addAll(
                        createLegendItem("🥇", "1st Place", ACCENT_GOLD),
                        createLegendItem("🥈", "2nd Place", "#C0C0C0"),
                        createLegendItem("🥉", "3rd Place", "#CD7F32"),
                        createLegendItem("⭐", "Top 10%", ACCENT_GREEN),
                        createLegendItem("⚠️", "At Risk", ACCENT_RED)
                    )
                })

                children.add(createRankingTable())
                VBox.setVgrow(children[1], Priority.ALWAYS)
            }
        }
    }

    private fun createLegendItem(icon: String, text: String, color: String): HBox {
        return HBox(6.0).apply {
            alignment = Pos.CENTER
            padding = Insets(8.0, 16.0, 8.0, 16.0)
            style =
                "-fx-background-color: -fx-bg-card; -fx-background-radius: 20; -fx-border-color: -fx-border-item; -fx-border-radius: 20;"

            children.addAll(
                Label(icon).apply { font = Font.font(14.0) },
                Label(text).apply {
                    font = Font.font("Segoe UI", 11.0)
                    style = "-fx-text-fill: -fx-text-sub;"
                }
            )
        }
    }

    private fun createRankingTable(): TableView<RankedStudentRow> {
        rankingTableView = TableView<RankedStudentRow>().apply {
            items = rankedStudents
            style =
                "-fx-background-color: -fx-bg-card; -fx-border-color: -fx-border-item; -fx-border-radius: 8; -fx-background-radius: 8;"
            columnResizePolicy = TableView.CONSTRAINED_RESIZE_POLICY

            columns.addAll(
                TableColumn<RankedStudentRow, Int>("RANK").apply {
                    cellValueFactory = PropertyValueFactory("rank")
                    prefWidth = 80.0
                    setCellFactory {
                        object : TableCell<RankedStudentRow, Int>() {
                            override fun updateItem(rank: Int?, empty: Boolean) {
                                super.updateItem(rank, empty)
                                if (empty || rank == null) {
                                    text = null
                                    graphic = null
                                } else {
                                    text = null
                                    val display = when (rank) {
                                        1 -> "🥇"
                                        2 -> "🥈"
                                        3 -> "🥉"
                                        else -> "#$rank"
                                    }
                                    graphic = Label(display).apply {
                                        font = Font.font("Segoe UI", FontWeight.BOLD, if (rank <= 3) 18.0 else 13.0)
                                        style = "-fx-text-fill: -fx-text-base;"
                                    }
                                }
                            }
                        }
                    }
                },
                createTextColumn<RankedStudentRow>("STUDENT NAME", "name", 180.0),
                createTextColumn<RankedStudentRow>("COURSE", "courseCode", 100.0),
                createNumericColumn<RankedStudentRow>("TOTAL", "total", 100.0),
                TableColumn<RankedStudentRow, String>("GRADE").apply {
                    cellValueFactory = PropertyValueFactory("grade")
                    prefWidth = 80.0
                    setCellFactory {
                        object : TableCell<RankedStudentRow, String>() {
                            override fun updateItem(grade: String?, empty: Boolean) {
                                super.updateItem(grade, empty)
                                if (empty || grade.isNullOrEmpty()) {
                                    text = null
                                    graphic = null
                                } else {
                                    text = null
                                    graphic = Label(grade).apply {
                                        prefWidth = 40.0
                                        alignment = Pos.CENTER
                                        font = Font.font("Segoe UI", FontWeight.BOLD, 12.0)
                                        val bgColor = when (grade) {
                                            "A" -> GRADE_A; "B" -> GRADE_B; "C" -> GRADE_C
                                            "D" -> GRADE_D; "F" -> GRADE_F; else -> "-fx-bg-card"
                                        }
                                        val txtColor = if (grade == "C") "#000" else "#fff"
                                        style =
                                            "-fx-background-color: $bgColor; -fx-background-radius: 6; -fx-padding: 4 10; -fx-text-fill: $txtColor;"
                                    }
                                }
                            }
                        }
                    }
                },
                TableColumn<RankedStudentRow, String>("STATUS").apply {
                    cellValueFactory = PropertyValueFactory("status")
                    prefWidth = 140.0
                    setCellFactory {
                        object : TableCell<RankedStudentRow, String>() {
                            override fun updateItem(status: String?, empty: Boolean) {
                                super.updateItem(status, empty)
                                if (empty || status.isNullOrEmpty()) {
                                    text = null
                                    graphic = null
                                } else {
                                    text = null
                                    graphic = Label(status).apply {
                                        padding = Insets(4.0, 10.0, 4.0, 10.0)
                                        font = Font.font("Segoe UI", 11.0)
                                        val statusColor = when {
                                            status.contains("Excellent") -> GRADE_A
                                            status.contains("Top") -> ACCENT_BLUE
                                            status.contains("Good") -> GRADE_B
                                            status.contains("Average") -> GRADE_C
                                            status.contains("Risk") -> ACCENT_RED
                                            status.contains("Failed") -> GRADE_F
                                            else -> BG_SECONDARY
                                        }
                                        val txtColor = if (status.contains("Average")) "#000" else "#fff"
                                        style =
                                            "-fx-background-color: $statusColor; -fx-background-radius: 6; -fx-text-fill: $txtColor;"
                                    }
                                }
                            }
                        }
                    }
                }
            )
        }
        return rankingTableView
    }

    // ================================================================
    // STATUS BAR
    // ================================================================
    private fun createStatusBar(): HBox {
        statusLabel = Label("Ready. Upload an Excel file to begin.").apply {
            font = Font.font("Segoe UI", 12.0)
            style = "-fx-text-fill: -fx-text-sub;"
        }

        return HBox().apply {
            alignment = Pos.CENTER_LEFT
            padding = Insets(10.0, 30.0, 10.0, 30.0)
            style = "-fx-background-color: -fx-bg-card; -fx-border-color: -fx-border-item; -fx-border-width: 1 0 0 0;"

            val statusDot = Region().apply {
                prefWidth = 8.0
                prefHeight = 8.0
                style = "-fx-background-color: $ACCENT_GREEN; -fx-background-radius: 4;"
            }

            children.addAll(statusDot, Region().apply { prefWidth = 10.0 }, statusLabel)
        }
    }

    // ================================================================
    // EVENT HANDLERS
    // ================================================================
    private fun handleUpload(stage: Stage) {
        val fileChooser = FileChooser().apply {
            title = "Select Excel File"
            extensionFilters.addAll(
                FileChooser.ExtensionFilter("Excel Files", "*.xlsx", "*.xls"),
                FileChooser.ExtensionFilter("All Files", "*.*")
            )
        }

        val file = fileChooser.showOpenDialog(stage) ?: return

        try {
            if (!file.name.endsWith(".xlsx") && !file.name.endsWith(".xls")) {
                showErrorWithSuggestion(
                    "Invalid File Type",
                    "The file '${file.name}' is not a valid Excel file.",
                    listOf("Use .xlsx or .xls files only", "Convert CSV to Excel first")
                )
                return
            }

            val (isValid, message) = ExcelReader.validateFormat(file.absolutePath)
            if (!isValid) {
                showErrorWithSuggestion(
                    "Invalid File Format",
                    message,
                    listOf(
                        "Ensure row 1 contains headers",
                        "Required: Name, Course Code, Course Name, Attendance, CA, Exam",
                        "Check for empty cells"
                    )
                )
                return
            }

            val loadedStudents = ExcelReader.readExcel(file.absolutePath)

            if (loadedStudents.isEmpty()) {
                showErrorWithSuggestion(
                    "No Data Found",
                    "The file appears to be empty.",
                    listOf("Ensure data starts from row 2", "Check student names are not empty")
                )
                return
            }

            loadedFilePath = file.absolutePath
            students.clear()
            loadedStudents.forEach { students.add(StudentTableRow(it)) }
            processedStudents = loadedStudents

            updateCountLabel()
            updateStatus("Loaded ${loadedStudents.size} students from '${file.name}'")
            showSuccess(
                "File Loaded",
                "Loaded ${loadedStudents.size} students.\n\nClick 'Process' to calculate grades."
            )

        } catch (e: Exception) {
            showErrorWithSuggestion(
                "Error Reading File",
                e.message ?: "Unknown error",
                listOf("Make sure file is not open elsewhere", "Check file permissions")
            )
            updateStatus("Error: ${e.message}")
        }
    }

    private fun handleProcess() {
        if (students.isEmpty()) {
            showErrorWithSuggestion(
                "No Data",
                "Please upload an Excel file first.",
                listOf("Click 'Upload' to select a file", "Use sample files from 'sample-data' folder")
            )
            return
        }

        processedStudents = students.map { row ->
            Student(
                row.name, row.courseCode, row.courseName,
                mapOf("Attendance" to row.attendance, "CA" to row.ca, "Exam" to row.exam)
            )
        }

        ResultProcessor.process(processedStudents)

        students.clear()
        processedStudents.forEach { students.add(StudentTableRow(it)) }

        updateAnalytics()
        updateRankings()
        updateCountLabel()

        // Apply current sort
        applySort()

        updateStatus("Processed ${processedStudents.size} students - grades calculated")
        // Stay on Students tab to show processed data
        tabPane.selectionModel.select(0)
    }

    private fun handleExportPdf(stage: Stage) {
        if (processedStudents.isEmpty()) {
            showErrorWithSuggestion("No Data", "Please process results before exporting to PDF.", listOf("Upload Excel", "Click Process"))
            return
        }

        val fileChooser = FileChooser().apply {
            title = "Export PDF Report"
            initialFileName = "grade_report_${System.currentTimeMillis()}.pdf"
            extensionFilters.add(FileChooser.ExtensionFilter("PDF Files", "*.pdf"))
        }

        fileChooser.showSaveDialog(stage)?.let { file ->
            try {
                PdfWriter.exportToPdf(processedStudents, file.absolutePath)
                showSuccess("PDF Exported", "Professional report generated at:\n${file.absolutePath}")
                updateStatus("PDF Report saved: ${file.name}")
            } catch (e: Exception) {
                showErrorWithSuggestion("PDF Error", e.message ?: "Failed to generate PDF", listOf("Check if file is open", "Verify permissions"))
            }
        }
    }

    private fun MenuItem.setAction(action: () -> Unit) {
        setOnAction { action() }
    }

    private fun handleShareMenu(stage: Stage) {
        if (processedStudents.isEmpty()) {
            showErrorWithSuggestion("No Data", "Nothing to share yet.", listOf("Process some results first"))
            return
        }

        val menu = ContextMenu().apply {
            items.addAll(
                MenuItem("Share Summary Text").apply { 
                    setOnAction { shareToPlatform("WhatsApp") }
                },
                SeparatorMenuItem(),
                Menu("Share PDF Report").apply {
                    items.addAll(
                        MenuItem("via WhatsApp").apply { setAction { handleShareFile("PDF", "WhatsApp") } },
                        MenuItem("via Telegram").apply { setAction { handleShareFile("PDF", "Telegram") } }
                    )
                },
                Menu("Share Excel Results").apply {
                    items.addAll(
                        MenuItem("via WhatsApp").apply { setAction { handleShareFile("Excel", "WhatsApp") } },
                        MenuItem("via Telegram").apply { setAction { handleShareFile("Excel", "Telegram") } }
                    )
                },
                MenuItem("Copy Summary to Clipboard").apply { 
                    setOnAction { copyToClipboard() }
                }
            )
        }
        
        // Show below the mouse or button
        menu.show(stage)
    }

    private fun generateSharingText(): String {
        val sb = StringBuilder()
        sb.append("📊 *GradePro Analytics Report Summary*\n")
        sb.append("--------------------------------\n")
        sb.append("Student count: ${processedStudents.size}\n")
        val stats = ResultProcessor.generateStatistics(processedStudents)
        sb.append("Class Average: %.2f\n".format(stats["classAverage"]))
        sb.append("Pass Rate: %.1f%%\n".format(stats["passRate"]))
        sb.append("Scheme: ${GradeCalculator.strategy.schemeName}\n")
        sb.append("\n_Sent from GradePro Analytics App_")
        return sb.toString()
    }

    private fun handleShareFile(type: String, platform: String?) {
        if (processedStudents.isEmpty()) {
            showErrorWithSuggestion("No Data", "Please process results first.", listOf("Upload file", "Process Data"))
            return
        }

        val fileName = if (type == "PDF") {
            "grade_report_${System.currentTimeMillis()}.pdf"
        } else {
            "grade_results_${System.currentTimeMillis()}.xlsx"
        }

        val file = java.io.File(fileName)
        val absolutePath = file.absolutePath

        try {
            if (type == "PDF") {
                PdfWriter.exportToPdf(processedStudents, absolutePath)
            } else {
                ExcelWriter.writeResults(processedStudents, absolutePath)
            }

            // Copy file to clipboard for easy pasting
            val clipboard = javafx.scene.input.Clipboard.getSystemClipboard()
            val content = javafx.scene.input.ClipboardContent()
            content.putFiles(listOf(file))
            clipboard.setContent(content)

            // Launch platform (Desktop App preferred if possible via URI scheme)
            platform?.let {
                val uri = if (it == "WhatsApp") "whatsapp://" else "tg://"
                try {
                    if (System.getProperty("os.name").lowercase().contains("win")) {
                        // Use shell start for better URI handling on Windows
                        Runtime.getRuntime().exec(arrayOf("cmd", "/c", "start", uri))
                    } else if (Desktop.isDesktopSupported()) {
                        Desktop.getDesktop().browse(URI(uri))
                    }
                } catch (e: Exception) {
                    // Fallback to web if desktop app URI fails
                    val webUrl = if (it == "WhatsApp") "https://web.whatsapp.com/" else "https://web.telegram.org/"
                    if (Desktop.isDesktopSupported()) {
                        Desktop.getDesktop().browse(URI(webUrl))
                    }
                }
            }

            // Show instruction
            val alert = Alert(Alert.AlertType.INFORMATION).apply {
                title = "Report Ready to Paste"
                headerText = "$type Report Copied to Clipboard"
                contentText = "The $type file has been copied to your clipboard.\n\n" +
                              "I'm launching $platform... simply click the chat and press CTRL+V (Paste) to send it!\n\n" +
                              "(No need to browse files!)"
                
                buttonTypes.setAll(ButtonType.OK)
            }
            alert.showAndWait()
            updateStatus("$type report ready for $platform (Copied to Clipboard)")
        } catch (e: Exception) {
            showErrorWithSuggestion("Share Error", "Failed to prepare sharing: ${e.message}", listOf("Check if file is open", "Try sharing summary instead"))
        }
    }

    private fun shareToPlatform(platform: String) {
        val text = generateSharingText()
        val url = when(platform) {
            "WhatsApp" -> "https://api.whatsapp.com/send?text=" + URLEncoder.encode(text, "UTF-8")
            "Telegram" -> "https://t.me/share/url?url=&text=" + URLEncoder.encode(text, "UTF-8")
            else -> ""
        }
        if (url.isNotEmpty() && Desktop.isDesktopSupported()) {
            try {
                Desktop.getDesktop().browse(URI(url))
            } catch (e: Exception) {
                copyToClipboard()
                showSuccess("Share", "Sharing failed, summary copied to clipboard instead.")
            }
        } else {
             copyToClipboard()
             showSuccess("Share", "Sharing not possible, summary copied to clipboard instead.")
        }
    }

    private fun copyToClipboard() {
        val text = generateSharingText()
        val content = javafx.scene.input.ClipboardContent()
        content.putString(text)
        javafx.scene.input.Clipboard.getSystemClipboard().setContent(content)
        showSuccess("Copied", "Report summary copied to clipboard!")
        updateStatus("Summary copied to clipboard")
    }

    // ════════════════════════════════════════════════════════════════
    // ANALYTICS UPDATE (Consolidated)
    // ════════════════════════════════════════════════════════════════
    private fun updateAnalytics() {
        if (processedStudents.isEmpty()) return

        val stats = ResultProcessor.generateStatistics(processedStudents)
        val distribution = GradeCalculator.getGradeDistribution(processedStudents)

        // Update Stat Cards
        totalStudentsLabel.text = stats["totalStudents"].toString()
        classAverageLabel.text = "%.2f".format(stats["classAverage"])
        passRateLabel.text = "%.1f%%".format(stats["passRate"])
        highestScoreLabel.text = "%.1f".format(stats["highestScore"])
        lowestScoreLabel.text = "%.1f".format(stats["lowestScore"])
        failedCountLabel.text = stats["failedCount"].toString()

        // Update Pie Chart using Strategy labels
        val pieData = GradeCalculator.strategy.gradeLabels.mapNotNull { label ->
            val count = distribution[label] ?: 0
            if (count > 0) PieChart.Data("$label ($count)", count.toDouble()) else null
        }
        pieChart.data.setAll(pieData)
        
        pieChart.data.forEach { data ->
            val label = data.name.substringBefore(" (")
            val color = getGradeHexColor(label)
            data.node?.style = "-fx-pie-color: $color;"
        }

        // Update Bar Chart
        barChart.data.clear()
        val series = XYChart.Series<String, Number>()
        GradeCalculator.strategy.gradeLabels.forEach { label ->
            series.data.add(XYChart.Data(label, distribution[label] ?: 0))
        }
        barChart.data.add(series)

        series.data.forEach { data ->
            val color = getGradeHexColor(data.xValue)
            data.node?.style = "-fx-bar-fill: $color;"
        }

        // Update Histogram (Pro Insights tab)
        if (::histogramChart.isInitialized) {
            val histSeries = XYChart.Series<String, Number>()
            val bracketSize = 20
            for (i in 0 until 100 step bracketSize) {
                val start = i
                val end = i + bracketSize - 1
                val label = if (end >= 99) "80-100" else "$start-$end"
                val count = processedStudents.count { it.total >= start && it.total <= end }
                histSeries.data.add(XYChart.Data(label, count))
            }
            histogramChart.data.setAll(histSeries)
        }

        // Update Top Performers UI
        topPerformersBox.children.removeIf { it is HBox } // Clear old rows
        processedStudents.sortedByDescending { it.total }.take(3).forEachIndexed { i, student ->
            val emoji = when(i) { 0 -> "🥇"; 1 -> "🥈"; else -> "🥉" }
            val rankRow = HBox(15.0).apply {
                alignment = Pos.CENTER_LEFT
                padding = Insets(5.0, 10.0, 5.0, 10.0)
                children.addAll(
                    Label(emoji).apply { font = Font.font(18.0) },
                    Label("${student.name} (${student.courseCode})").apply { 
                        style = "-fx-text-fill: -fx-text-base;"
                        prefWidth = 250.0
                    },
                    Label("Score: ${"%.1f".format(student.total)}").apply { 
                        textFill = Color.web(ACCENT_GREEN)
                        font = Font.font(Font.getDefault().family, FontWeight.BOLD, 13.0)
                    },
                    Label("Grade: ${student.grade}").apply { 
                        textFill = getGradeColor(student.grade)
                        font = Font.font(Font.getDefault().family, FontWeight.BOLD, 13.0)
                    }
                )
            }
            topPerformersBox.children.add(rankRow)
        }
    }

    // ================================================================
    // RANKINGS UPDATE
    // ================================================================
    private fun updateRankings() {
        rankedStudents.clear()

        val sorted = processedStudents.sortedByDescending { it.total }
        val topTenPercent = (sorted.size * 0.1).toInt().coerceAtLeast(1)

        sorted.forEachIndexed { index, student ->
            val rank = index + 1
            val isPassing = GradeCalculator.strategy.isPassing(student.grade)
            
            val status = when {
                rank == 1 -> "Excellent!"
                rank <= 3 -> "Top 3"
                rank <= topTenPercent -> "Top 10%"
                student.grade.startsWith("A") || student.grade == "4.0" -> "Good Standing"
                student.grade.startsWith("B") || student.grade == "3.0" -> "Above Average"
                isPassing -> "Passing"
                else -> "Failed"
            }
            rankedStudents.add(RankedStudentRow(rank, student, status))
        }
    }

    // ================================================================
    // DIALOGS
    // ================================================================
    private fun showErrorWithSuggestion(title: String, message: String, suggestions: List<String>) {
        Alert(Alert.AlertType.ERROR).apply {
            this.title = title
            headerText = message
            contentText = "Suggestions:\n" + suggestions.joinToString("\n") { "• $it" }
            dialogPane.minWidth = 400.0
            dialogPane.style = "-fx-background-color: -fx-bg-card; -fx-text-fill: -fx-text-base;"
            dialogPane.scene?.stylesheets?.add(getActiveStylesheet())
        }.showAndWait()
    }

    private fun showSuccess(title: String, message: String) {
        Alert(Alert.AlertType.INFORMATION).apply {
            this.title = title
            headerText = null
            contentText = message
            dialogPane.style = "-fx-background-color: -fx-bg-card; -fx-text-fill: -fx-text-base;"
            dialogPane.scene?.stylesheets?.add(getActiveStylesheet())
        }.showAndWait()
    }

    private fun updateStatus(message: String) {
        statusLabel.text = message
        statusLabel.textFill = when {
            message.contains("Error") || message.contains("error") -> Color.web(ACCENT_RED)
            message.contains("success") || message.contains("Loaded") || message.contains("Exported") || message.contains(
                "Processed"
            ) -> Color.web(ACCENT_GREEN)

            else -> Color.web(TEXT_SECONDARY)
        }
    }

    // ════════════════════════════════════════════════════════════════
    // TAB 4: PRO INSIGHTS (NEW FEATURE)
    // ════════════════════════════════════════════════════════════════
    private fun createInsightsTab(): Tab {
        return Tab("Pro Insights").apply {
            content = ScrollPane().apply {
                isFitToWidth = true
                style = "-fx-background-color: -fx-bg-main; -fx-padding: 0;"
                
                content = VBox(25.0).apply {
                    padding = Insets(30.0)
                    style = "-fx-background-color: -fx-bg-main;"
                    
                    // Prediction Tool Section
                    children.add(createPredictionTool())
                    
                    // Class Distribution Histogram Section
                    children.add(VBox(15.0).apply {
                        padding = Insets(20.0)
                        style = "-fx-background-color: -fx-bg-card; -fx-background-radius: 12; -fx-border-color: -fx-border-item; -fx-border-radius: 12;"
                        
                        children.add(Label("📊 Class Performance Histogram").apply {
                            font = Font.font("Segoe UI", FontWeight.BOLD, 18.0)
                            style = "-fx-text-fill: $ACCENT_BLUE;"
                        })
                        
                        val xAxis = CategoryAxis().apply { label = "Score Range"; style = "-fx-text-fill: -fx-text-sub;" }
                        val yAxis = NumberAxis().apply { label = "Number of Students"; style = "-fx-text-fill: -fx-text-sub;" }
                        histogramChart = BarChart(xAxis, yAxis).apply {
                            isLegendVisible = false
                            prefHeight = 350.0
                            verticalGridLinesVisible = false
                        }
                        children.add(histogramChart)
                    })
                }
            }
        }
    }

    private fun createPredictionTool(): VBox {
        return VBox(15.0).apply {
            padding = Insets(20.0)
            style = "-fx-background-color: -fx-bg-card; -fx-background-radius: 12; -fx-border-color: -fx-border-item; -fx-border-radius: 12;"
            
            children.add(Label("🎯 Grade Target Predictor").apply {
                font = Font.font("Segoe UI", FontWeight.BOLD, 18.0)
                style = "-fx-text-fill: $ACCENT_BLUE;"
            })
            
            val content = HBox(15.0).apply {
                alignment = Pos.CENTER_LEFT
                
                val currentCA = TextField().apply { 
                    promptText = "Current Score"; prefWidth = 100.0
                    style = "-fx-background-color: -fx-bg-main; -fx-text-fill: -fx-text-base;"
                }
                
                // POPULATE DYNAMICALLY FROM STRATEGY
                val labels = GradeCalculator.strategy.gradeLabels.filter { it != "F" && it != "0.0" }
                val targetGrade = ComboBox(FXCollections.observableArrayList(labels)).apply { 
                    value = labels.firstOrNull() ?: "A"; prefWidth = 100.0
                    style = "-fx-background-color: -fx-bg-main;"
                }
                
                val resultLabel = Label("Enter scores for prediction").apply { 
                    style = "-fx-text-fill: -fx-text-sub;"; font = Font.font(13.0) 
                }
                
                val calcBtn = Button("Predict Exam Score").apply {
                    style = "-fx-background-color: $ACCENT_BLUE; -fx-text-fill: white; -fx-background-radius: 8;"
                    setOnAction {
                        val caValue = currentCA.text.toDoubleOrNull() ?: 0.0
                        val minScore = GradeCalculator.strategy.getMinScore(targetGrade.value)
                        val needed = minScore - caValue
                        
                        if (needed <= 0) {
                            resultLabel.text = "You've already achieved target!"
                            resultLabel.textFill = Color.web(ACCENT_GREEN)
                        } else if (needed > 70) {
                            resultLabel.text = "Target impossible (Need %.1f in Exam)".format(needed)
                            resultLabel.textFill = Color.web(ACCENT_RED)
                        } else {
                            resultLabel.text = "You need %.1f in your Exam for grade %s".format(needed, targetGrade.value)
                            resultLabel.textFill = Color.web(ACCENT_GREEN)
                        }
                    }
                }
                
                children.addAll(Label("With CA Score:"), currentCA, Label("Target Grade:"), targetGrade, calcBtn, resultLabel)
            }
            children.add(content)
        }
    }

    private fun handleExport(stage: Stage) {
        if (processedStudents.isEmpty()) {
            showErrorWithSuggestion("No Data", "Process the grades first.", listOf("Upload a file", "Click 'Process'", "Then export"))
            return
        }

        val fileChooser = FileChooser().apply {
            title = "Save Results (Excel)"
            initialFileName = "grade_results_${System.currentTimeMillis()}.xlsx"
            extensionFilters.add(FileChooser.ExtensionFilter("Excel Files", "*.xlsx"))
        }

        fileChooser.showSaveDialog(stage)?.let { file ->
            try {
                ExcelWriter.writeResults(processedStudents, file.absolutePath)
                showSuccess("Export Successful", "Results saved to:\n${file.absolutePath}")
                updateStatus("Exported to ${file.name}")
            } catch (e: Exception) {
                showErrorWithSuggestion("Export Error", e.message ?: "Failed to export", listOf("Check write permissions", "Close file if open elsewhere"))
            }
        }
    }

    private fun applyGradingScheme(name: String) {
        val strategy = when(name) {
            "GPA (4.0 Scale)" -> org.example.strategy.GpaGradingStrategy
            else -> org.example.strategy.StandardGradingStrategy
        }
        GradeCalculator.setStrategy(strategy)
        updateStatus("Grading scheme set to: $name")
    }

    private fun handleClear() {
        students.clear()
        rankedStudents.clear()
        processedStudents = emptyList()
        loadedFilePath = null
        searchField.clear()

        pieChart.data.clear()
        barChart.data.clear()

        totalStudentsLabel.text = "0"
        classAverageLabel.text = "0.0"
        passRateLabel.text = "0%"
        highestScoreLabel.text = "0.0"
        lowestScoreLabel.text = "0.0"
        failedCountLabel.text = "0"
        countLabel.text = "No file loaded"

        updateStatus("All data cleared. Ready for new file.")
    }
}

// ================================================================
// DATA CLASSES
// ================================================================
class StudentTableRow(student: Student) {
    private val nameProperty = SimpleStringProperty(student.name)
    private val courseCodeProperty = SimpleStringProperty(student.courseCode)
    private val courseNameProperty = SimpleStringProperty(student.courseName)
    private val attendanceProperty = SimpleDoubleProperty(student.attendance)
    private val caProperty = SimpleDoubleProperty(student.ca)
    private val examProperty = SimpleDoubleProperty(student.exam)
    private val totalProperty = SimpleDoubleProperty(student.total)
    private val gradeProperty = SimpleStringProperty(student.grade)
    private val gpaProperty = SimpleDoubleProperty(student.gpa)

    fun nameProperty() = nameProperty
    fun courseCodeProperty() = courseCodeProperty
    fun courseNameProperty() = courseNameProperty
    fun attendanceProperty() = attendanceProperty
    fun caProperty() = caProperty
    fun examProperty() = examProperty
    fun totalProperty() = totalProperty
    fun gradeProperty() = gradeProperty
    fun gpaProperty() = gpaProperty

    val name: String get() = nameProperty.get()
    val courseCode: String get() = courseCodeProperty.get()
    val courseName: String get() = courseNameProperty.get()
    val attendance: Double get() = attendanceProperty.get()
    val ca: Double get() = caProperty.get()
    val exam: Double get() = examProperty.get()
    val total: Double get() = totalProperty.get()
    val grade: String get() = gradeProperty.get()
    val gpa: Double get() = gpaProperty.get()
}

class RankedStudentRow(rank: Int, student: Student, status: String) {
    private val rankProperty = SimpleIntegerProperty(rank)
    private val nameProperty = SimpleStringProperty(student.name)
    private val courseCodeProperty = SimpleStringProperty(student.courseCode)
    private val totalProperty = SimpleDoubleProperty(student.total)
    private val gradeProperty = SimpleStringProperty(student.grade)
    private val statusProperty = SimpleStringProperty(status)

    fun rankProperty() = rankProperty
    fun nameProperty() = nameProperty
    fun courseCodeProperty() = courseCodeProperty
    fun totalProperty() = totalProperty
    fun gradeProperty() = gradeProperty
    fun statusProperty() = statusProperty

    val rank: Int get() = rankProperty.get()
    val name: String get() = nameProperty.get()
    val courseCode: String get() = courseCodeProperty.get()
    val total: Double get() = totalProperty.get()
    val grade: String get() = gradeProperty.get()
    val status: String get() = statusProperty.get()
}
