import java.util.PriorityQueue

fun main() {
    fun part1(input: List<String>, positions: Map<Int, Point> = emptyMap()): Long {

        val labyrinth = input.toLabyrinth()

        return labyrinth.filter { (_, v) -> v == '@' }.keys.groupBy { it.y }.values
            .map { region ->
                region.sumOf { start ->
                    labyrinth.shortestPath(start).toLong()
                }
            }.reduce { a, b -> a * b }
    }

    fun part2(input: List<String>): Int {
        val labyrinth = input.toLabyrinth()
        val startingPositions = labyrinth.filter { (_, v) -> v == '@' }.keys

        val byRegion = startingPositions.groupBy { it.y }.values
        
        

        return 0
    }

    val testInput = readInput("Day10_test")
    val part1 = part1(testInput)
    println(part1)
    // 830276224

    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day10")
    part1(input).writeToConsole()
    part2(input).writeToConsole()
}

fun Map<Point, Char>.shortestPath(start: Point): Int {
    val visited = mutableSetOf<Point>()
    val queue = PriorityQueue<Pair<Point, Int>>(compareBy { it.second })
    queue.add(start to 0)
    while (queue.isNotEmpty()) {
        val (current, steps) = queue.poll()
        if (current !in visited) {
            visited.add(current)
            if (this[current] == 'S')
                return steps
            queue.addAll(
                current.neighbours().filter { it !in visited && this[it] in listOf('.', 'S') }.map { it to steps + 1 })
        }
    }
    error("S not found")
}


fun List<String>.toLabyrinth(): Map<Point, Char> = buildMap {
    forEachIndexed { y, line ->
        line.forEachIndexed { x, c ->
            put(Point(x, y), c)
        }
    }
}

