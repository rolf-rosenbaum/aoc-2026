import java.util.ArrayDeque
import java.util.Queue

fun main() {
    fun part1(input: List<String>): Int {

        val numbers = (0..8).toList()
        val allCombinations = permutationsWithRepetition(numbers)
        
        val results = mutableSetOf<Int>()
        
        allCombinations.forEach { p ->
            var result = 0
            p.forEach { button ->
                result = pressButton(result, button)
            }
            results.add(result)
        }
        
        return results.sum()
    }

    fun part2(input: List<String>): Long {
        val possibleOutcomes: MutableSet<Int> = HashSet()
        val ops = (0..8)
        
        val queue: Queue<Int> = ArrayDeque()
        queue.offer(0)
        while (queue.isNotEmpty()) {
            val current = queue.poll()
            possibleOutcomes.add(current)
            for (op in ops) {
                val next = pressButton(current, op)
                if (next !in possibleOutcomes && next <= 9999) {
                    queue.offer(next)
                }
            }
        }

        return possibleOutcomes.sumOf { it.toLong() }
    }

    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day05")
    part1(input).writeToConsole()
    part2(input).writeToConsole()
}

private fun pressButton(display: Int, button: Int): Int {
    when (button) {
        0 -> return display.toString().replace("1", "9").toInt()
        1 -> return "${display}7".toInt()
        2 -> return "${display}9".toInt()
        3 -> return display * 5
        4 -> return display / 10
        5 -> return display* 9
        6 -> return display.decimalToOctal().toInt()
        7 -> return display / 3
        8 -> return display.toString().replace("0", "4").toInt()
        else -> error("Invalid button: $button")
    } 
}

private fun <T> permutationsWithRepetition(items: List<T>): List<List<T>> {
    val result = mutableListOf<List<T>>()
    val current = mutableListOf<T>()

    fun generate() {
        result.add(current.toList()) // Includes every length, starting with empty.
        if (current.size == 3) return

        for (item in items) {
            current.add(item)
            generate()
            current.removeAt(current.lastIndex)
        }
    }
    generate()
    return result
}

fun Int.decimalToOctal(): String {
    return Integer.toString(this, 8)
}