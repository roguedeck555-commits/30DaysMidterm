package com.example.myapplication.data

import com.example.myapplication.R

data class SudokuLesson(
    val day: Int,
    val title: String,
    val subtitle: String,
    val description: String,
    val tip: String,
    val difficulty: Int,
    val icon: String,
    val imageRes: Int,
    val lessonIcon: String
)

object MasterclassData {
    private val techniques = listOf(
        "The Basics" to "Master the fundamental rules of rows, columns, and 3x3 boxes.",
        "Scanning Rows" to "Learn how to scan horizontal lines to identify missing digits.",
        "Scanning Columns" to "Focus on vertical scanning to cross-reference potential placements.",
        "The 3x3 Rule" to "Deep dive into small subgrids to solve mini-logic puzzles.",
        "Naked Singles" to "Identify cells where only one number is mathematically possible.",
        "Hidden Singles" to "Find numbers that can only fit in one cell within a group.",
        "Pointing Pairs" to "Use logic where a digit is restricted to a row/col in a block.",
        "Box-Line Reduction" to "Eliminate candidates in a block using row/column restrictions.",
        "Naked Pairs" to "Spot two cells in a group with the same two candidates only.",
        "Hidden Pairs" to "Identify two numbers that only appear in two cells of a group.",
        "Naked Triples" to "Advanced elimination using three cells with three shared candidates.",
        "Hidden Triples" to "Look for three numbers limited to three specific cells.",
        "X-Wing Pattern" to "Master the rectangle logic for row and column elimination.",
        "Singles Chains" to "Connect logic chains between cells with only two candidates.",
        "Swordfish Tech" to "An extension of X-Wing across three interconnected rows.",
        "XY-Wing Mastery" to "Use a pivot cell to eliminate candidates in the 'wings'.",
        "XYZ-Wing Logic" to "A specialized wing technique for three-candidate cells.",
        "W-Wing Links" to "Connect identical pairs through a common group relationship.",
        "Medusa Coloring" to "Use multi-value coloring to solve complex logic patterns.",
        "Jellyfish Pattern" to "The ultimate row/column logic spanning four sectors.",
        "Skyscraper Logic" to "Advanced vertical and horizontal height-based elimination.",
        "2-String Kite" to "Link row and column logic to pop candidate bubbles.",
        "Empty Rectangles" to "Identify logic traps within the 3x3 subgrid intersections.",
        "Unique Rectangles" to "Use the uniqueness rule to prevent multiple-solution traps.",
        "Finned X-Wing" to "Solve almost-perfect X-Wing patterns with logic 'fins'.",
        "Sashimi X-Wing" to "Advanced X-Wing variations for the most difficult grids.",
        "BUG Technique" to "Identify 'Bivalue Universal Grave' patterns to force a win.",
        "Remote Pairs" to "Create long-distance logic chains across the entire board.",
        "XY-Chain Mastery" to "Master the most advanced chaining technique in the game.",
        "Ultimate Master" to "The final exam: use every tool to achieve perfect mastery."
    )

    private val tips = listOf(
        "Focus on groups with 5 or more filled cells.",
        "Don't guess! Sudoku is a game of 100% pure logic.",
        "Cross-reference with the adjacent 3x3 blocks.",
        "Try to complete one full subgrid to gain momentum.",
        "Look at what a cell CANNOT be to find what it MUST be.",
        "Check every empty cell for a unique possibility.",
        "If a number is locked in a line inside a box, it's not anywhere else.",
        "This simplifies complex intersections significantly.",
        "Naked pairs allow you to delete those numbers elsewhere in the row.",
        "Hidden pairs are harder to see but just as powerful.",
        "Check rows or columns that are nearly full.",
        "Triples narrow down difficult middle-sections.",
        "X-Wings form a perfect logic rectangle.",
        "Linking cells helps visualize the path forward.",
        "Study the connection between three rows/cols.",
        "The pivot cell is the key to the entire pattern.",
        "Watch for cells that share a box with the pivot.",
        "Look for identical pairs in different sectors.",
        "Coloring helps map out the entire board's logic.",
        "This is rare but incredibly satisfying to find.",
        "Focus on row and column parity.",
        "The 'kite' connects a row and a column through a box.",
        "Logical traps often hide in plain sight.",
        "Modern puzzles always have a unique solution.",
        "The fin adds a layer of depth to the X-Wing.",
        "Sashimi is the most elite version of the X-Wing.",
        "This technique forces a digit into a specific cell.",
        "Remote pairs bridge the gap between distant boxes.",
        "Chain your logic step-by-step through bivalue cells.",
        "Trust yourself. You are now a Sudoku Dragon Master."
    )

    val lessons = (1..30).map { day ->
        val tech = techniques[day - 1]
        SudokuLesson(
            day = day,
            title = tech.first.uppercase(),
            subtitle = if (day <= 10) "BEGINNER RANK" else if (day <= 20) "EXPERT RANK" else "MASTER RANK",
            description = tech.second,
            tip = tips[day - 1],
            difficulty = 30 + (day * 0.8).toInt(),
            icon = if (day <= 10) "🌱" else if (day <= 20) "🚀" else "👑",
            imageRes = R.drawable.dragoon,
            lessonIcon = if (day <= 10) "🏮" else if (day <= 20) "⚔️" else "📖"
        )
    }
}
