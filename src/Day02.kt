fun main() {
    fun part1(input: List<String>): Int {
        return solve(input.first())
    }

    fun part2(input: List<String>): Int {
        val programs = input.first().groupBy { it }
        val rearranged = "rvbgyo".map { programs[it]?.joinToString("") ?: "" }.joinToString("")
        return solve(rearranged)
      
    }

    // Test if implementation meets criteria from the description, like:
    val testPart1 = part1(listOf("vvvvvv"))
    println(testPart1)
    check(testPart1 == 35)

    val testPart2 = part2(listOf("vrvbvg"))
    println(testPart2)
    check(testPart2 == 33)
    
    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day02")
    part1(input).writeToConsole()
    part2(input).writeToConsole()
}

private fun solve(input: String): Int =
    "r${input}".zipWithNext().toList().map { (first, second) -> first.distanceToNext(second) }.sum()

private val waypoints = listOf('r', 'o', 'y', 'g', 'b', 'v')

private fun Char.distanceToNext(c: Char): Int =
    if (waypoints.indexOf(this) < waypoints.indexOf(c)) waypoints.indexOf(c) - waypoints.indexOf(this)
    else waypoints.indexOf(c) - waypoints.indexOf(this) + 6

