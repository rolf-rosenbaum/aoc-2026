fun main() {
    fun part1(input: List<String>): Int {
        return input.sumOf { countMinInstructions(it) }
    }

    fun part2(input: List<String>): Int {
        return countMinInstructions(input.joinToString(""))
    }

    val testInput = readInput("Day04_test")
    val part1 = part1(testInput)
    println(part1)
    check(part1 == 16)

    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day04")
    part1(input).writeToConsole()
    part2(input).writeToConsole()
}

fun countMinInstructions(barCode: String): Int {
    var pattern = charArrayOf('?')
    loop@ while (pattern.size < barCode.length) {
        for (index in barCode.indices) {
            val color = barCode[index]
            val patternIndex = index % pattern.size
            val patternColor = pattern[patternIndex]
            when {
                color == '?' || color == patternColor -> continue
                patternColor == '?' -> pattern[patternIndex] = color
                else -> {
                    pattern = CharArray(pattern.size + 1) { '?' }
                    pattern[index % pattern.size] = color
                    continue@loop
                }
            }
        }
        return pattern.size
    }
    return barCode.length
}