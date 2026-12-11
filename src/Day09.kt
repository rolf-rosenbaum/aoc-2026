fun main() {
    fun part1(input: List<String>, positions: Map<Int, Point> = emptyMap()): Int {
        val board = input.toMutableList().toMainboard()

        val finishedBoard = generateSequence(board to true) { putTraces(board) }.takeWhile { it.second }.last()

        return 0
    }

    fun part2(input: List<String>): Int {
        return 0
    }

    val testInput = readInput("Day09_test")
    val part1 = part1(testInput)
    println(part1)


    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day09")
    part1(input).writeToConsole()
    part2(input).writeToConsole()
}

private fun putTraces(board: Map<Point, Element>): Pair<Map<Point, Element>, Boolean> {
    
    fun top(p: Point) = board[p.top()]
    fun bottom(p: Point) = board[p.bottom()]
    fun left(p: Point) = board[p.left()]
    fun right(p: Point) = board[p.right()]
    val newBoard = buildMap {
        
        board.forEach { (p, element) ->
            when (element) {
                Element.BROKEN -> {
                    if (top(p) == null) {
                        if (left(p) == null) {
                            put(p, Element.BOTTOM_RIGHT)
                        }
                        if (right(p) == null) {
                            put(p, Element.BOTTOM_LEFT)
                        }
                        if (left(p) in listOf(Element.BOTTOM_RIGHT, Element.HORIZONTAL)) {
                            put(p, Element.HORIZONTAL)
                        }
                    }
                    if (bottom(p) == null) {
                        if (right(p) == null) {
                            put(p, Element.TOP_LEFT)
                        }
                        if (left(p) == null) {
                            put(p, Element.TOP_RIGHT)
                        }
                    }
                }
                else -> put(p, element)
            }
            
            
        }
    }
    return newBoard to (board == newBoard)
}

private fun List<String>.toMainboard(): Map<Point, Element> = buildMap {
    forEachIndexed { y, line ->
        line.forEachIndexed { x, c ->
            put(Point(x, y), Element.fromChar(c))
        }
    }
}

enum class Element(val timeToPrint: Int) {
    VERTICAL(2), // | 
    HORIZONTAL(3), // -
    BOTTOM_RIGHT(5), // F
    BOTTOM_LEFT(7), // 7
    TOP_RIGHT(11), // L
    TOP_LEFT(13), // J
    BROKEN(0),
    OBSTRUCTION(0);

    companion object {
        fun fromChar(c: Char): Element = when (c) {
            '|' -> VERTICAL
            '-' -> HORIZONTAL
            'L' -> TOP_RIGHT
            'F' -> BOTTOM_RIGHT
            'J' -> TOP_LEFT
            '7' -> BOTTOM_LEFT
            '.' -> BROKEN
            '#' -> OBSTRUCTION
            else -> error("Invalid character '$c'")
        }
    }
}