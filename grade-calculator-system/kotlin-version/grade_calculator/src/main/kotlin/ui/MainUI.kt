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
import org.example.model.Student
import org.example.service.GradeCalculator
import org.example.service.ResultProcessor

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
    }

    // ════════════════════════════════════════════════════════════════
    // STATE
    // ════════════════════════════════════════════════════════════════
    private val students = FXCollections.observableArrayList<StudentTableRow>()
    private lateinit var filteredStudents: FilteredList<StudentTableRow>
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
    private lateinit var countLabel: Label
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
        primaryStage.title = "Grade Calculator Pro"

        val root = createMainLayout(primaryStage)
        val scene = Scene(root, 1300.0, 850.0)
        scene.stylesheets.add(createDarkThemeCSS())
        
        primaryStage.scene = scene
        primaryStage.isMaximized = true
        primaryStage.show()
    }

    // ════════════════════════════════════════════════════════════════
    // DARK THEME CSS
    // ════════════════════════════════════════════════════════════════
    private fun createDarkThemeCSS(): String {
        val css = """
            .root {
                -fx-base: $BG_DARK;
                -fx-background: $BG_DARK;
                -fx-control-inner-background: $BG_CARD;
                -fx-accent: $ACCENT_BLUE;
            }
            .table-view {
                -fx-background-color: $BG_CARD;
                -fx-table-cell-border-color: $BORDER_COLOR;
                -fx-border-color: $BORDER_COLOR;
                -fx-border-radius: 8;
                -fx-background-radius: 8;
            }
            .table-view .column-header {
                -fx-background-color: $BG_SECONDARY;
                -fx-border-color: $BORDER_COLOR;
            }
            .table-view .column-header .label {
                -fx-text-fill: $ACCENT_BLUE;
                -fx-font-weight: bold;
                -fx-font-size: 11px;
            }
            .table-row-cell {
                -fx-background-color: $BG_CARD;
                -fx-text-fill: $TEXT_PRIMARY;
                -fx-border-color: transparent transparent $BORDER_COLOR transparent;
            }
            .table-row-cell:selected {
                -fx-background-color: $BG_HOVER;
            }
            .table-row-cell:hover {
                -fx-background-color: $BG_SECONDARY;
            }
            .table-row-cell:odd {
                -fx-background-color: $BG_SECONDARY;
            }
            .tab-pane .tab-header-area .tab-header-background {
                -fx-background-color: $BG_DARK;
            }
            .tab-pane .tab-header-area {
                -fx-padding: 5 0 0 10;
            }
            .tab {
                -fx-background-color: $BG_SECONDARY;
                -fx-background-radius: 8 8 0 0;
                -fx-padding: 10 25;
            }
            .tab:selected {
                -fx-background-color: $ACCENT_BLUE;
            }
            .tab .tab-label {
                -fx-text-fill: $TEXT_PRIMARY;
                -fx-font-weight: bold;
                -fx-font-size: 12px;
            }
            .scroll-pane, .scroll-pane .viewport {
                -fx-background-color: $BG_DARK;
            }
            .text-field {
                -fx-background-color: $BG_SECONDARY;
                -fx-text-fill: $TEXT_PRIMARY;
                -fx-border-color: $BORDER_COLOR;
                -fx-border-radius: 6;
                -fx-background-radius: 6;
                -fx-padding: 8;
            }
            .text-field:focused {
                -fx-border-color: $ACCENT_BLUE;
            }
            .combo-box {
                -fx-background-color: $BG_SECONDARY;
                -fx-border-color: $BORDER_COLOR;
                -fx-border-radius: 6;
                -fx-background-radius: 6;
            }
            .combo-box .list-cell {
                -fx-text-fill: $TEXT_PRIMARY;
                -fx-background-color: $BG_SECONDARY;
            }
            .combo-box-popup .list-view {
                -fx-background-color: $BG_CARD;
            }
            .combo-box-popup .list-cell {
                -fx-background-color: $BG_CARD;
                -fx-text-fill: $TEXT_PRIMARY;
            }
            .combo-box-popup .list-cell:hover {
                -fx-background-color: $BG_HOVER;
            }
            .chart-pie-label {
                -fx-fill: $TEXT_PRIMARY;
            }
            .chart-legend {
                -fx-background-color: transparent;
            }
            .chart-legend-item {
                -fx-text-fill: $TEXT_PRIMARY;
            }
            .chart-title {
                -fx-text-fill: $TEXT_PRIMARY;
                -fx-font-size: 14px;
            }
            .chart-plot-background {
                -fx-background-color: $BG_CARD;
            }
            .axis {
                -fx-tick-label-fill: $TEXT_SECONDARY;
            }
            .axis-label {
                -fx-text-fill: $TEXT_SECONDARY;
            }
        """.trimIndent()
        
        val tempFile = java.io.File.createTempFile("dark-theme", ".css")
        tempFile.deleteOnExit()
        tempFile.writeText(css)
        return tempFile.toURI().toString()
    }

    // ════════════════════════════════════════════════════════════════
    // MAIN LAYOUT
    // ════════════════════════════════════════════════════════════════
    private fun createMainLayout(stage: Stage): VBox {
        filteredStudents = FilteredList(students) { true }
        
        return VBox(0.0).apply {
            style = "-fx-background-color: $BG_DARK;"
            
            children.addAll(
                createHeader(),
                createToolbar(stage),
                createSearchAndSortBar(),
                createTabPane(),
                createStatusBar()
            )
            
            VBox.setVgrow(children[3], Priority.ALWAYS)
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
            style = "-fx-background-color: linear-gradient(to right, $BG_DARK, $BG_SECONDARY);"

            // Logo area
            val logoBox = HBox(12.0).apply {
                alignment = Pos.CENTER_LEFT
                
                val iconBox = VBox().apply {
                    alignment = Pos.CENTER
                    padding = Insets(10.0)
                    style = "-fx-background-color: $ACCENT_BLUE; -fx-background-radius: 10;"
                    children.add(Label("GC").apply {
                        font = Font.font("Segoe UI", FontWeight.BOLD, 18.0)
                        textFill = Color.WHITE
                    })
                }
                
                val titleBox = VBox(2.0).apply {
                    children.add(Label("Grade Calculator Pro").apply {
                        font = Font.font("Segoe UI", FontWeight.BOLD, 22.0)
                        textFill = Color.web(TEXT_PRIMARY)
                    })
                    children.add(Label("Student Performance Analytics • Kotlin JVM").apply {
                        font = Font.font("Segoe UI", 11.0)
                        textFill = Color.web(TEXT_MUTED)
                    })
                }
                
                children.addAll(iconBox, titleBox)
            }
            
            children.add(logoBox)
            
            // Spacer
            val spacer = Region()
            HBox.setHgrow(spacer, Priority.ALWAYS)
            children.add(spacer)
            
            // File info badge
            countLabel = Label("No file loaded").apply {
                font = Font.font("Segoe UI", 12.0)
                textFill = Color.web(TEXT_SECONDARY)
                padding = Insets(8.0, 16.0, 8.0, 16.0)
                style = "-fx-background-color: $BG_SECONDARY; -fx-background-radius: 20;"
            }
            children.add(countLabel)
        }
    }

    // ════════════════════════════════════════════════════════════════
    // TOOLBAR
    // ════════════════════════════════════════════════════════════════
    private fun createToolbar(stage: Stage): HBox {
        return HBox(10.0).apply {
            alignment = Pos.CENTER_LEFT
            padding = Insets(12.0, 30.0, 12.0, 30.0)
            style = "-fx-background-color: $BG_CARD; -fx-border-color: $BORDER_COLOR; -fx-border-width: 0 0 1 0;"

            val uploadBtn = createToolbarButton("Upload", ACCENT_BLUE) { handleUpload(stage) }
            val processBtn = createToolbarButton("Process", ACCENT_GREEN) { handleProcess() }
            val exportBtn = createToolbarButton("Export All", ACCENT_GOLD) { handleExport(stage) }
            val clearBtn = createToolbarButton("Clear", TEXT_MUTED) { handleClear() }

            children.addAll(uploadBtn, processBtn, exportBtn, clearBtn)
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
            style = "-fx-background-color: $BG_SECONDARY;"

            // Search field
            searchField = TextField().apply {
                promptText = "Search students by name, course..."
                prefWidth = 350.0
                style = """
                    -fx-background-color: $BG_CARD;
                    -fx-text-fill: $TEXT_PRIMARY;
                    -fx-prompt-text-fill: $TEXT_MUTED;
                    -fx-border-color: $BORDER_COLOR;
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
            
            // Sort By combo
            val sortLabel = Label("Sort by:").apply {
                font = Font.font("Segoe UI", 12.0)
                textFill = Color.web(TEXT_SECONDARY)
            }
            
            sortByCombo = ComboBox(FXCollections.observableArrayList(
                "Name", "Course Code", "Attendance", "CA", "Exam", "Total", "Grade"
            )).apply {
                value = "Name"
                prefWidth = 140.0
                style = """
                    -fx-background-color: $BG_CARD;
                    -fx-border-color: $BORDER_COLOR;
                    -fx-border-radius: 6;
                    -fx-background-radius: 6;
                """.trimIndent()
                
                setOnAction { applySort() }
            }
            
            // Sort Order combo
            sortOrderCombo = ComboBox(FXCollections.observableArrayList(
                "Ascending (A→Z, 0→100)", "Descending (Z→A, 100→0)"
            )).apply {
                value = "Ascending (A→Z, 0→100)"
                prefWidth = 180.0
                style = """
                    -fx-background-color: $BG_CARD;
                    -fx-border-color: $BORDER_COLOR;
                    -fx-border-radius: 6;
                    -fx-background-radius: 6;
                """.trimIndent()
                
                setOnAction { applySort() }
            }
            
            children.addAll(searchBox, spacer, sortLabel, sortByCombo, sortOrderCombo)
        }
    }

    private fun applySearch(query: String) {
        val lowerQuery = query.lowercase().trim()
        filteredStudents.setPredicate { row ->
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
                // Sort grades by rank: A=1, B=2, C=3, D=4, F=5
                when (it.grade) {
                    "A" -> 1
                    "B" -> 2
                    "C" -> 3
                    "D" -> 4
                    "F" -> 5
                    else -> 6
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

    private fun updateCountLabel() {
        val filtered = filteredStudents.size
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
            style = "-fx-background-color: $BG_DARK;"
            
            tabs.addAll(
                createStudentsTab(),
                createAnalyticsTab(),
                createRankingsTab()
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
                style = "-fx-background-color: $BG_DARK;"
                
                // Info bar
                val infoBar = HBox(15.0).apply {
                    alignment = Pos.CENTER_LEFT
                    padding = Insets(10.0, 15.0, 10.0, 15.0)
                    style = "-fx-background-color: $BG_CARD; -fx-background-radius: 8;"
                    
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
            items = filteredStudents
            style = "-fx-background-color: $BG_CARD; -fx-border-color: $BORDER_COLOR; -fx-border-radius: 8; -fx-background-radius: 8;"
            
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
            style = "-fx-background-color: $BG_CARD;"
            
            // Header
            val header = HBox().apply {
                alignment = Pos.CENTER_LEFT
                padding = Insets(15.0, 20.0, 15.0, 20.0)
                style = "-fx-background-color: $BG_SECONDARY;"
                
                children.addAll(
                    Label("Edit Student").apply {
                        font = Font.font("Segoe UI", FontWeight.BOLD, 16.0)
                        textFill = Color.web(TEXT_PRIMARY)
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
                            createEditRow("Course Code", courseCodeField).apply { HBox.setHgrow(this, Priority.ALWAYS) },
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
                    style = "-fx-background-color: $BG_SECONDARY; -fx-text-fill: $TEXT_SECONDARY; -fx-padding: 8 16; -fx-background-radius: 4; -fx-cursor: hand;"
                    setOnAction { dialog.close() }
                }
                
                val saveBtn = Button("Save").apply {
                    prefWidth = 90.0
                    style = "-fx-background-color: $ACCENT_BLUE; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 16; -fx-background-radius: 4; -fx-cursor: hand;"
                    setOnAction {
                        try {
                            val updatedStudent = Student(
                                name = nameField.text,
                                courseCode = courseCodeField.text,
                                courseName = courseNameField.text,
                                attendance = attField.text.toDoubleOrNull() ?: 0.0,
                                ca = caField.text.toDoubleOrNull() ?: 0.0,
                                exam = examField.text.toDoubleOrNull() ?: 0.0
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
            stylesheets.add(createDarkThemeCSS())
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
                -fx-background-color: $BG_DARK;
                -fx-text-fill: $TEXT_PRIMARY;
                -fx-border-color: $BORDER_COLOR;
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
                    textFill = Color.web(TEXT_SECONDARY)
                },
                field
            )
        }
    }

    private inline fun <reified T> createTextColumn(title: String, property: String, width: Double): TableColumn<T, String> {
        return TableColumn<T, String>(title).apply {
            cellValueFactory = PropertyValueFactory(property)
            prefWidth = width
            style = "-fx-alignment: CENTER-LEFT;"
            
            setCellFactory {
                object : TableCell<T, String>() {
                    override fun updateItem(value: String?, empty: Boolean) {
                        super.updateItem(value, empty)
                        text = if (empty || value == null) null else value
                        style = "-fx-text-fill: $TEXT_PRIMARY; -fx-padding: 8;"
                    }
                }
            }
        }
    }

    private inline fun <reified T> createNumericColumn(title: String, property: String, width: Double): TableColumn<T, Double> {
        return TableColumn<T, Double>(title).apply {
            cellValueFactory = PropertyValueFactory(property)
            prefWidth = width
            
            setCellFactory {
                object : TableCell<T, Double>() {
                    override fun updateItem(value: Double?, empty: Boolean) {
                        super.updateItem(value, empty)
                        text = if (empty || value == null) null else "%.1f".format(value)
                        style = "-fx-alignment: CENTER; -fx-text-fill: $TEXT_PRIMARY; -fx-padding: 8;"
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
                                val bgColor = when (grade) {
                                    "A" -> GRADE_A
                                    "B" -> GRADE_B
                                    "C" -> GRADE_C
                                    "D" -> GRADE_D
                                    "F" -> GRADE_F
                                    else -> BG_CARD
                                }
                                val txtColor = if (grade == "C") "#000" else "#fff"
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
                style = "-fx-background-color: $BG_DARK;"
                
                content = VBox(20.0).apply {
                    padding = Insets(20.0, 25.0, 20.0, 25.0)
                    style = "-fx-background-color: $BG_DARK;"
                    
                    children.addAll(
                        createStatsCards(),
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
                -fx-background-color: $BG_CARD;
                -fx-background-radius: 10;
                -fx-border-color: $BORDER_COLOR;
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
                    textFill = Color.web(TEXT_MUTED)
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
                prefHeight = 320.0
                isLegendVisible = false
                style = "-fx-background-color: transparent;"
            }
            
            children.addAll(
                VBox(pieChart).apply {
                    padding = Insets(15.0)
                    style = "-fx-background-color: $BG_CARD; -fx-background-radius: 10; -fx-border-color: $BORDER_COLOR; -fx-border-radius: 10;"
                },
                VBox(barChart).apply {
                    padding = Insets(15.0)
                    style = "-fx-background-color: $BG_CARD; -fx-background-radius: 10; -fx-border-color: $BORDER_COLOR; -fx-border-radius: 10;"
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
                style = "-fx-background-color: $BG_DARK;"
                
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
            style = "-fx-background-color: $BG_CARD; -fx-background-radius: 20; -fx-border-color: $BORDER_COLOR; -fx-border-radius: 20;"
            
            children.addAll(
                Label(icon).apply { font = Font.font(14.0) },
                Label(text).apply {
                    font = Font.font("Segoe UI", 11.0)
                    textFill = Color.web(color)
                }
            )
        }
    }

    private fun createRankingTable(): TableView<RankedStudentRow> {
        rankingTableView = TableView<RankedStudentRow>().apply {
            items = rankedStudents
            style = "-fx-background-color: $BG_CARD; -fx-border-color: $BORDER_COLOR; -fx-border-radius: 8; -fx-background-radius: 8;"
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
                                        textFill = Color.web(TEXT_PRIMARY)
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
                                            "D" -> GRADE_D; "F" -> GRADE_F; else -> BG_CARD
                                        }
                                        val txtColor = if (grade == "C") "#000" else "#fff"
                                        style = "-fx-background-color: $bgColor; -fx-background-radius: 6; -fx-padding: 4 10; -fx-text-fill: $txtColor;"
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
                                        style = "-fx-background-color: $statusColor; -fx-background-radius: 6; -fx-text-fill: $txtColor;"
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

    // ════════════════════════════════════════════════════════════════
    // STATUS BAR
    // ════════════════════════════════════════════════════════════════
    private fun createStatusBar(): HBox {
        statusLabel = Label("Ready. Upload an Excel file to begin.").apply {
            font = Font.font("Segoe UI", 12.0)
            textFill = Color.web(TEXT_SECONDARY)
        }

        return HBox().apply {
            alignment = Pos.CENTER_LEFT
            padding = Insets(10.0, 30.0, 10.0, 30.0)
            style = "-fx-background-color: $BG_CARD; -fx-border-color: $BORDER_COLOR; -fx-border-width: 1 0 0 0;"
            
            val statusDot = Region().apply {
                prefWidth = 8.0
                prefHeight = 8.0
                style = "-fx-background-color: $ACCENT_GREEN; -fx-background-radius: 4;"
            }
            
            children.addAll(statusDot, Region().apply { prefWidth = 10.0 }, statusLabel)
        }
    }

    // ════════════════════════════════════════════════════════════════
    // EVENT HANDLERS
    // ════════════════════════════════════════════════════════════════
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
            showSuccess("File Loaded", "Loaded ${loadedStudents.size} students.\n\nClick 'Process' to calculate grades.")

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
            Student(row.name, row.courseCode, row.courseName, row.attendance, row.ca, row.exam)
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

    private fun handleExport(stage: Stage) {
        if (processedStudents.isEmpty() || processedStudents.all { it.total == 0.0 }) {
            showErrorWithSuggestion("No Data", "Process the grades first.", 
                listOf("Upload a file", "Click 'Process'", "Then export"))
            return
        }

        val fileChooser = FileChooser().apply {
            title = "Save Results"
            initialFileName = "grade_results_${System.currentTimeMillis()}.xlsx"
            extensionFilters.add(FileChooser.ExtensionFilter("Excel Files", "*.xlsx"))
        }

        fileChooser.showSaveDialog(stage)?.let { file ->
            try {
                ExcelWriter.writeResults(processedStudents, file.absolutePath)
                showSuccess("Export Successful", "Results saved to:\n${file.absolutePath}")
                updateStatus("Exported to ${file.name}")
            } catch (e: Exception) {
                showErrorWithSuggestion("Export Error", e.message ?: "Failed to export", 
                    listOf("Check write permissions", "Close file if open elsewhere"))
            }
        }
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

    // ════════════════════════════════════════════════════════════════
    // ANALYTICS UPDATE
    // ════════════════════════════════════════════════════════════════
    private fun updateAnalytics() {
        if (processedStudents.isEmpty()) return

        val total = processedStudents.size
        val avg = GradeCalculator.calculateClassAverage(processedStudents)
        val passRate = GradeCalculator.calculatePassRate(processedStudents)
        val highest = processedStudents.maxOfOrNull { it.total } ?: 0.0
        val lowest = processedStudents.minOfOrNull { it.total } ?: 0.0
        val failed = processedStudents.count { it.grade == "F" }
        val distribution = GradeCalculator.getGradeDistribution(processedStudents)

        totalStudentsLabel.text = total.toString()
        classAverageLabel.text = "%.1f".format(avg)
        passRateLabel.text = "%.0f%%".format(passRate)
        highestScoreLabel.text = "%.1f".format(highest)
        lowestScoreLabel.text = "%.1f".format(lowest)
        failedCountLabel.text = failed.toString()

        // Update Pie Chart
        pieChart.data.clear()
        listOf("A", "B", "C", "D", "F").forEach { grade ->
            val count = distribution[grade] ?: 0
            if (count > 0) {
                pieChart.data.add(PieChart.Data("$grade ($count)", count.toDouble()))
            }
        }
        
        pieChart.data.forEach { data ->
            val color = when {
                data.name.startsWith("A") -> GRADE_A
                data.name.startsWith("B") -> GRADE_B
                data.name.startsWith("C") -> GRADE_C
                data.name.startsWith("D") -> GRADE_D
                else -> GRADE_F
            }
            data.node?.style = "-fx-pie-color: $color;"
        }

        // Update Bar Chart
        barChart.data.clear()
        val series = XYChart.Series<String, Number>()
        series.name = "Students"
        listOf("A", "B", "C", "D", "F").forEach { grade ->
            series.data.add(XYChart.Data(grade, distribution[grade] ?: 0))
        }
        barChart.data.add(series)
        
        series.data.forEach { data ->
            val color = when (data.xValue) {
                "A" -> GRADE_A; "B" -> GRADE_B; "C" -> GRADE_C
                "D" -> GRADE_D; else -> GRADE_F
            }
            data.node?.style = "-fx-bar-fill: $color;"
        }
    }

    // ════════════════════════════════════════════════════════════════
    // RANKINGS UPDATE
    // ════════════════════════════════════════════════════════════════
    private fun updateRankings() {
        rankedStudents.clear()
        
        val sorted = processedStudents.sortedByDescending { it.total }
        val topTenPercent = (sorted.size * 0.1).toInt().coerceAtLeast(1)
        
        sorted.forEachIndexed { index, student ->
            val rank = index + 1
            val status = when {
                rank == 1 -> "Excellent!"
                rank <= 3 -> "Top 3"
                rank <= topTenPercent -> "Top 10%"
                student.grade == "A" -> "Good Standing"
                student.grade == "B" -> "Above Average"
                student.grade == "C" -> "Average"
                student.grade == "D" -> "At Risk"
                else -> "Failed"
            }
            rankedStudents.add(RankedStudentRow(rank, student, status))
        }
    }

    // ════════════════════════════════════════════════════════════════
    // DIALOGS
    // ════════════════════════════════════════════════════════════════
    private fun showErrorWithSuggestion(title: String, message: String, suggestions: List<String>) {
        Alert(Alert.AlertType.ERROR).apply {
            this.title = title
            headerText = message
            contentText = "Suggestions:\n" + suggestions.joinToString("\n") { "• $it" }
            dialogPane.minWidth = 400.0
            dialogPane.style = "-fx-background-color: $BG_CARD;"
        }.showAndWait()
    }

    private fun showSuccess(title: String, message: String) {
        Alert(Alert.AlertType.INFORMATION).apply {
            this.title = title
            headerText = null
            contentText = message
            dialogPane.style = "-fx-background-color: $BG_CARD;"
        }.showAndWait()
    }

    private fun updateStatus(message: String) {
        statusLabel.text = message
        statusLabel.textFill = when {
            message.contains("Error") || message.contains("error") -> Color.web(ACCENT_RED)
            message.contains("success") || message.contains("Loaded") || message.contains("Exported") || message.contains("Processed") -> Color.web(ACCENT_GREEN)
            else -> Color.web(TEXT_SECONDARY)
        }
    }
}

// ════════════════════════════════════════════════════════════════
// DATA CLASSES
// ════════════════════════════════════════════════════════════════
class StudentTableRow(student: Student) {
    private val nameProperty = SimpleStringProperty(student.name)
    private val courseCodeProperty = SimpleStringProperty(student.courseCode)
    private val courseNameProperty = SimpleStringProperty(student.courseName)
    private val attendanceProperty = SimpleDoubleProperty(student.attendance)
    private val caProperty = SimpleDoubleProperty(student.ca)
    private val examProperty = SimpleDoubleProperty(student.exam)
    private val totalProperty = SimpleDoubleProperty(student.total)
    private val gradeProperty = SimpleStringProperty(student.grade)

    fun nameProperty() = nameProperty
    fun courseCodeProperty() = courseCodeProperty
    fun courseNameProperty() = courseNameProperty
    fun attendanceProperty() = attendanceProperty
    fun caProperty() = caProperty
    fun examProperty() = examProperty
    fun totalProperty() = totalProperty
    fun gradeProperty() = gradeProperty

    val name: String get() = nameProperty.get()
    val courseCode: String get() = courseCodeProperty.get()
    val courseName: String get() = courseNameProperty.get()
    val attendance: Double get() = attendanceProperty.get()
    val ca: Double get() = caProperty.get()
    val exam: Double get() = examProperty.get()
    val total: Double get() = totalProperty.get()
    val grade: String get() = gradeProperty.get()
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
