import ShovelFindingInstruction.At
import ShovelFindingInstruction.Between
import ShovelFindingInstruction.From

fun main() {
    fun part1(input: List<String>, positions: Map<Int, Point> = emptyMap()): String {

        val instructions = input.map { it.toShovelFindingInstruction() }.associateBy { it.id }
        val shovel = instructions["SHOVEL"]
        val foo = findShovel(shovel!!, instructions.toMutableMap())
        return foo.location.toString()
    }


    fun part2(input: List<String>): String {
        val instructions = input.map { it.toShovelFindingInstruction() }.associateBy { it.id }.toMutableMap()
        val allFromReversed = instructions.values.filterIsInstance<From>().map { it.reverse() }
        allFromReversed.forEach {
//            instructions[it.id] = it
        }

        val x = instructions["X"]
        val foo = findShovel(x!!, instructions.toMutableMap())
        return foo.location.toString()
    }

//    val testInput = readInput("Day07_test")
//    val part1 = part1(testInput)
//    println(part1)


    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day07")
//    part1(input).writeToConsole()
    part2(input).writeToConsole()
}

fun From.reverse(): From {
    return copy(
        id = otherPositionId,
        otherPositionId = id,
        distance = Vector(distance.x * (-1), distance.y * (-1))
    )
}

fun findShovel(
    current: ShovelFindingInstruction,
    instructions: MutableMap<String, ShovelFindingInstruction>,
    visited: List<String> = emptyList()
): At {
    if (current is At) return current
    if (current is Between) {
        val posA = instructions[current.positionA]!!
        val posB = instructions[current.positionB]!!
        val positionA = findShovel(posA, instructions, visited + current.id)
        instructions[current.positionA] = positionA
        val positionB = findShovel(posB, instructions, visited + current.id)
        instructions[current.positionB] = positionB
        return At(
            current.id,
            Point(
                (positionA.location.x + positionB.location.x) / 2,
                (positionA.location.y + positionB.location.y) / 2
            )
        )
    }
    if (current is From) {
        val other = instructions[current.otherPositionId]!!
        val position = findShovel(other, instructions, visited + current.id)
        instructions[position.id] = position
        return At(
            current.id, Point(
                position.location.x + current.distance.x,
                position.location.y + current.distance.y
            )
        )
    }
    error("Invalid Instruction Type $current")
}


sealed class ShovelFindingInstruction {
    abstract val id: String

    data class At(override val id: String, val location: Point) : ShovelFindingInstruction()
    data class Between(
        override val id: String,
        val positionA: String,
        val positionB: String
    ) : ShovelFindingInstruction()

    data class From(
        override val id: String,
        val otherPositionId: String,
        val distance: Vector
    ) : ShovelFindingInstruction()
}

fun String.toShovelFindingInstruction(): ShovelFindingInstruction {
    if (contains(" at ")) {
        val tokens = split(" ")
        val loc = tokens[3].split(",")
        return At(id = tokens[0], location = Point(loc[0].toInt(), loc[1].toInt()))
    } else if (contains(" from ")) {
        val tokens = split(" ")
        val dist = tokens[2].split(",")
        return From(
            id = tokens[0], distance = Vector(dist[0].toInt(), dist[1].toInt()), otherPositionId = tokens.last()
        )

    } else if (contains(" between ")) {
        val tokens = split(" ")
        val dist = tokens[2].split(",")
        return Between(
            id = tokens[0], positionA = tokens[3], positionB = tokens[5]
        )

    } else error("Invalid shovel finding instruction: $this")

}