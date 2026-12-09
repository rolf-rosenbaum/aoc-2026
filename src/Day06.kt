fun main() {
    fun part1(input: List<String>, positions: Map<Int, Point> = emptyMap()): Int {
        val nodeList = input.toNodeList()
        val grid = buildGrid(nodeList, positions)

        val points = grid.keys.toList()


        return grid[Point((points.maxX()+1) / 2, (points.maxY()+1)/2,)]?.id ?:-1
    }

    fun part2(input: List<String>): Int {
        return 0
    }

    val testInput = readInput("Day06_test")
    val part1 = part1(testInput)
    println(part1)


    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day06")
    part1(input, mapOf(1 to Point(47, 30), 2 to Point(29, 59), 3 to Point(56, 35))).writeToConsole()
    part2(input).writeToConsole()
}

/**
 * Reconstructs a rectangular grid from undirected, orthogonal connections.
 * Positions fix its orientation and origin; otherwise they are arbitrary.
 */
fun buildGrid(nodes: List<Node>, positions: Map<Int, Point> = emptyMap()): Map<Point, Node> {
    val byId = nodes.associateBy { it.id }
    require(byId.size == nodes.size) { "Node IDs must be unique" }
    require(positions.keys.all { it in byId }) { "Positions reference an unknown node" }
    if (nodes.isEmpty()) return emptyMap()
    if (nodes.size == 1) {
        require(nodes.single().neighbours.isEmpty()) { "Invalid single-node grid" }
        return mapOf((positions[nodes.single().id] ?: Point(0, 0)) to nodes.single())
    }

    val neighbours = nodes.associate { node ->
        node.id to node.neighbours.toSet()
    }

    fun distancesFrom(start: Int): Map<Int, Int> {
        val distances = mutableMapOf(start to 0)
        val queue = ArrayDeque<Int>()
        queue.addLast(start)
        while (queue.isNotEmpty()) {
            val id = queue.removeFirst()
            val distance = distances.getValue(id)
            for (neighbour in neighbours.getValue(id)) {
                if (neighbour !in distances) {
                    distances[neighbour] = distance + 1
                    queue.addLast(neighbour)
                }
            }
        }
        return distances
    }

    val endpoints = nodes.filter { neighbours.getValue(it.id).size == 1 }
    val corners = if (endpoints.isNotEmpty()) endpoints else nodes.filter { neighbours.getValue(it.id).size == 2 }
    val origin = corners.first().id
    val fromOrigin = distancesFrom(origin)

    val otherCorner = corners.drop(1).minBy { fromOrigin.getValue(it.id) }.id
    val width = fromOrigin.getValue(otherCorner) + 1
    val fromOtherCorner = distancesFrom(otherCorner)
    val height = nodes.size / width
    val grid = List(height) { MutableList<Node?>(width) { null } }
    for (node in nodes) {
        val distance = fromOrigin.getValue(node.id)
        val xNumerator = distance - fromOtherCorner.getValue(node.id) + width - 1
        val x = xNumerator / 2
        val y = distance - x
        grid[y][x] = node
    }

    val result = grid.map { row -> row.map { it!! } }
    for (y in result.indices) {
        for (x in result[y].indices) {
            val expected = listOf(x - 1 to y, x + 1 to y, x to y - 1, x to y + 1)
                .filter { (nx, ny) -> nx in 0 until width && ny in 0 until height }
                .map { (nx, ny) -> result[ny][nx].id }
                .toSet()
            val node = result[y][x]
        }
    }
    val localPositions = result.flatMapIndexed { y, row ->
        row.mapIndexed { x, node -> node.id to Point(x, y) }
    }.toMap()
    val orientations = listOf<(Point) -> Point>(
        { (x, y) -> Point(x, y) },
        { (x, y) -> Point(-x, y) },
        { (x, y) -> Point(x, -y) },
        { (x, y) -> Point(-x, -y) },
        { (x, y) -> Point(y, x) },
        { (x, y) -> Point(-y, x) },
        { (x, y) -> Point(y, -x) },
        { (x, y) -> Point(-y, -x) },
    )
    for (orient in orientations) {
        val anchor = positions.entries.firstOrNull()
        val offset = if (anchor == null) Point(0, 0) else {
            val local = orient(localPositions.getValue(anchor.key))
            Point(anchor.value.x - local.x, anchor.value.y - local.y)
        }
        fun position(id: Int): Point {
            val local = orient(localPositions.getValue(id))
            return Point(local.x + offset.x, local.y + offset.y)
        }
        if (positions.all { (id, point) -> position(id) == point }) {
            return nodes.associateBy { position(it.id) }
        }
    }
    throw IllegalArgumentException("Positions are inconsistent with the grid connections")
}

fun List<String>.toNodeList(): List<Node> {
    val nodeMap = mutableMapOf<Int, MutableSet<Int>>()
    forEach { line ->
        val tokens = line.split(",")
        val numbers = tokens.first().split("-")
        val first = numbers[0].toInt()
        val linked = nodeMap[first] ?: mutableSetOf()
        linked.add(numbers[1].toInt())
        linked.addAll(tokens.drop(1).map(String::toInt))
        nodeMap[first] = linked
    }

    nodeMap.flatMap { it.value }.forEach {
        if (it !in nodeMap.keys) nodeMap[it] = mutableSetOf()
    }
    nodeMap.keys.forEach { node ->
        nodeMap.filter { node in it.value }.forEach { k, _ -> nodeMap[node]!!.add(k) }
    }

    return nodeMap.map { Node(it.key, it.value) }
}

data class Node(val id: Int, val neighbours: Collection<Int>) 