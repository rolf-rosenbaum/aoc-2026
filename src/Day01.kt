fun main() {
    fun part1(input: List<String>): Int {
        return multiplyTopThree(input) { a, b -> a - b }
    }

    fun part2(input: List<String>): Int {
        return multiplyTopThree(input) { a, b -> b - a }
    }

    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day01")
    part1(input).writeToConsole()
    part2(input).writeToConsole()
}

private fun multiplyTopThree(input: List<String>, compare: (a: Int, b: Int) -> Int): Int =
    input.asSequence().map { it to input.count { n -> n == it } }
        .sortedWith { a, b -> compare(b.second, a.second) }
        .toSet()
        .take(3)
        .map { it.first.toInt() }
        .reduce(Int::times)
