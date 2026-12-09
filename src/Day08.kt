fun main() {
    fun part1(input: List<String>, positions: Map<Int, Point> = emptyMap()): String {
        val seed = input.first().split(": ").last()
        val pwStart = input[1].split(": ").last().toInt()
        val pwLength = input[2].split(": ").last().toInt()

        val expanded = expandPassword(seed, pwStart + pwLength)

        return expanded.substring(pwStart-1, pwStart -1 + pwLength)
    }


    fun part2(input: List<String>): String {
        return ""
    }
    100_000_000_000_000
    val testInput = readInput("Day08_test")
    val part1 = part1(testInput)
    println(part1)


    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day08")
    part1(input).writeToConsole()
    part2(input).writeToConsole()
}

fun expandPassword(seed: String, targetLength: Int, step: Int = 0): String {
    println(seed)
    if (seed.length > targetLength) return seed
    return expandPassword(seed + seed.substring(step, step + step + 1).reversed(), targetLength, step + 1)
}