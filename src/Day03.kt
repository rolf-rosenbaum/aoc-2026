typealias Forest = Set<Point>

fun main() {
    fun part1(input: List<String>): Int {
        val forest = input.toForest()
        return forest.sumOf { tree ->
            forest.countSquaresFor(tree)
        }
    }

    fun part2(input: List<String>): Int {
        val forest = input.toForest()
        val totalSquares = mutableSetOf<Set<Point>>()
        forest.forEach { tree ->
            totalSquares.addAll(forest.rotatedSquaresFor(tree))
        }
        return totalSquares.size
    }

    val testInput = readInput("Day03_test")
    val part2 = part2(testInput)
    println("Part 2: $part2")
    check(part2 == 196)

    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day03")
    part1(input).writeToConsole()
    part2(input).writeToConsole()
}

private fun Forest.countSquaresFor(tree: Point): Int {
    return this.filter { it.y == tree.y && it.x > tree.x }.count { candidate ->
        val distance = candidate.x - tree.x
        contains(Point(tree.x, tree.y + distance)) &&
                contains(Point(tree.x + distance, tree.y + distance))
    }
}

private fun Forest.rotatedSquaresFor(tree: Point): Set<Set<Point>> {

    val squares = mutableSetOf<Set<Point>>()

    (1..maxX()).forEach { size ->
        (0..size).forEach { rotation ->
            val topRight = Point(tree.x + size- rotation, tree.y + rotation)
            val bottomRight = Point(topRight.x - rotation, topRight.y + size - rotation)
            val bottomLeft = Point(bottomRight.x - size + rotation, bottomRight.y - rotation)
            if (containsAll(listOf(topRight, bottomRight, bottomLeft))) {
                squares.add(setOf(tree, topRight, bottomRight, bottomLeft))
            }
        }
    }
    return squares
}

private fun List<String>.toForest(): Forest {
    val forest = mutableSetOf<Point>()
    this.forEachIndexed { y, line ->
        line.forEachIndexed { x, c ->
            if (c == '#') forest.add(Point(x, y))
        }
    }
    return forest
}
