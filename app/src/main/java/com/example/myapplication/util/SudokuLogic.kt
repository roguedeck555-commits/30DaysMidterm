package com.example.myapplication.util

import kotlin.random.Random

object SudokuLogic {
    fun generateBoard(): Array<IntArray> {
        val board = Array(9) { IntArray(9) { 0 } }
        fillBoard(board)
        return board
    }

    private fun fillBoard(board: Array<IntArray>): Boolean {
        for (row in 0 until 9) {
            for (col in 0 until 9) {
                if (board[row][col] == 0) {
                    val numbers = (1..9).shuffled()
                    for (num in numbers) {
                        if (isValid(board, row, col, num)) {
                            board[row][col] = num
                            if (fillBoard(board)) return true
                            board[row][col] = 0
                        }
                    }
                    return false
                }
            }
        }
        return true
    }

    fun isValid(board: Array<IntArray>, row: Int, col: Int, num: Int): Boolean {
        for (i in 0 until 9) if (board[row][i] == num) return false
        for (i in 0 until 9) if (board[i][col] == num) return false
        val startRow = (row / 3) * 3
        val startCol = (col / 3) * 3
        for (i in 0 until 3) for (j in 0 until 3) if (board[startRow + i][startCol + j] == num) return false
        return true
    }

    fun createPuzzle(solvedBoard: Array<IntArray>, difficulty: Int): Pair<Array<IntArray>, Array<BooleanArray>> {
        val puzzle = Array(9) { r -> solvedBoard[r].copyOf() }
        val isEditable = Array(9) { BooleanArray(9) { false } }
        var removed = 0
        while (removed < difficulty) {
            val r = Random.nextInt(9); val c = Random.nextInt(9)
            if (puzzle[r][c] != 0) {
                puzzle[r][c] = 0; isEditable[r][c] = true; removed++
            }
        }
        return puzzle to isEditable
    }
}
