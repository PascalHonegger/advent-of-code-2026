import kotlin.random.Random

fun main() {
    class Light(val id: Int) {
        val connectedTo: Set<Light>
            field = mutableSetOf()

        var position: Position? = null

        fun connectTo(other: Light) {
            connectedTo.add(other)
            other.connectedTo.add(this)
        }

        fun unconnectFrom(other: Light) {
            connectedTo.remove(other)
            other.connectedTo.remove(this)
        }

        fun destroy() {
            for (other in connectedTo.toList()) {
                unconnectFrom(other)
            }
        }

        private val chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"

        override fun toString(): String =
            chars[id % chars.length].toString()
    }

    fun part1(input: List<String>): Int {
        val lights = mutableMapOf<Int, Light>()
        fun getLight(id: Int) = lights.getOrPut(id) { Light(id) }
        for (line in input) {
            val [source, targets] = line.split("-")
            val sourceLight = getLight(source.toInt())
            val targetLights = targets.split(",").map { getLight(it.toInt()) }
            targetLights.forEach { sourceLight.connectTo(it) }
        }
        while (lights.size > 1) {
            val outerLayer = lights.values.filter { it.connectedTo.size < 4 }
            for (light in outerLayer) {
                light.destroy()
                lights.remove(light.id)
            }
        }
        return lights.values.single().id
    }

    val initialCoordinatesInput = Triple(
        Position(47, 30), // i=1
        Position(29, 59), // i=2
        Position(56, 35), // i=3
    )

    val initialCoordinatesTestInput = Triple(
        Position(11, 20), // i=1
        Position(10, 22), // i=2
        Position(12, 20), // i=3
    )

    fun dijkstra(start: Light) = dijkstraPaths(start) {
        it.connectedTo.asSequence().map { connected -> connected to Weight(1) }
    }

    fun part2(input: List<String>, initialCoordinates: Triple<Position, Position, Position>, targetId: Int): String {
        val lights = mutableMapOf<Int, Light>()
        val visited = mutableSetOf<Light>()
        fun getLight(id: Int) = lights.getOrPut(id) { Light(id) }
        for (line in input) {
            val [source, targets] = line.split("-")
            val sourceLight = getLight(source.toInt())
            val targetLights = targets.split(",").map { getLight(it.toInt()) }
            targetLights.forEach { sourceLight.connectTo(it) }
        }

        fun determineCornerPosition(light: Light, occupied: Set<Position>) {
            check(light.position == null)

            val positions = light.connectedTo.mapNotNull { it.position }

            check(positions.size == 2) {
                "Unexpected surrounding positions: $positions"
            }

            val [a, b] = positions

            check(a.x != b.x && a.y != b.y) {
                "Expected diagonally positioned neighbours: $positions"
            }

            val candidates = listOf(
                Position(a.x, b.y),
                Position(b.x, a.y)
            )

            val available = candidates.filterNot { it in occupied }

            check(available.size == 1) {
                "Cannot uniquely determine position for ${light.id}: " +
                        "neighbours=$positions, candidates=$candidates, occupied=$occupied"
            }

            light.position = available.single()
        }

        fun connect(start: Light, end: Light, direction: Direction, paths: List<Light>) {
            var current = checkNotNull(start.position)
            check(paths.first() == start)
            check(paths.last() == end)
            for (l in paths) {
                check(l.position == null || l.position == current) { "Expected null or $current but got ${l.position}" }
                l.position = current
                current += direction
            }
        }

        fun checkUniquePositions(stage: String) {
            val duplicates = lights.values
                .filter { it.position != null }
                .groupBy { it.position!! }
                .filterValues { it.size > 1 }

            if (duplicates.isNotEmpty()) {
                println("Duplicate positions at $stage:")
                duplicates.forEach { [pos, occupants] ->
                    println("$pos: ${occupants.map { it.id }}")
                }
                error("abort")
            }
        }

        while ((lights.size - visited.size) > 1) {
            val corners = lights.values.filter { it.connectedTo.subtract(visited).size == 2 }
            check(corners.size == 4)
            val outerEdges = lights.values.filter { it.connectedTo.subtract(visited).size == 3 }

            val topLeft: Light
            var topRight: Light
            var bottomLeft: Light
            val bottomRight: Light

            if (visited.isEmpty()) {
                val [c1, c2, c3, c4] = corners
                // very first corner
                topLeft = c1
                topLeft.position = Position(0, 0)

                val [topLeftDistances] = dijkstra(topLeft)

                val distanceToC2 = topLeftDistances.getValue(c2)
                val distanceToC3 = topLeftDistances.getValue(c3)
                val distanceToC4 = topLeftDistances.getValue(c4)

                if (distanceToC2 > distanceToC3) {
                    check(distanceToC3 == distanceToC4)
                    topRight = c3
                    bottomLeft = c4
                    bottomRight = c2
                } else if (distanceToC3 > distanceToC4) {
                    check(distanceToC2 == distanceToC4)
                    topRight = c2
                    bottomLeft = c4
                    bottomRight = c3
                } else {
                    check(distanceToC4 > distanceToC2)
                    check(distanceToC2 == distanceToC3)
                    topRight = c2
                    bottomLeft = c3
                    bottomRight = c4
                }
            } else {
                val occupied = lights.values.mapNotNull { it.position }.toSet()
                corners.forEach { determineCornerPosition(it, occupied) }
                checkUniquePositions("after determining corners")
                val [c1, c2, c3, c4] = corners.sortedBy { checkNotNull(it.position) }
                topLeft = c1
                bottomLeft = c2
                topRight = c3
                bottomRight = c4
            }

            val [_, topLeftPaths] = dijkstra(topLeft)
            connect(topLeft, topRight, Direction.RIGHT, topLeftPaths.getValue(topRight))
            checkUniquePositions("after connection 1")
            connect(topLeft, bottomLeft, Direction.DOWN, topLeftPaths.getValue(bottomLeft))
            checkUniquePositions("after connection 2")
            val [_, topRightPaths] = dijkstra(topRight)
            connect(topRight, bottomRight, Direction.DOWN, topRightPaths.getValue(bottomRight))
            checkUniquePositions("after connection 3")
            val [_, bottomLeftPaths] = dijkstra(bottomLeft)
            connect(bottomLeft, bottomRight, Direction.RIGHT, bottomLeftPaths.getValue(bottomRight))
            checkUniquePositions("after connection 4")

            visited += corners
            visited += outerEdges
            checkUniquePositions("after loop")
        }
        val centerLight = lights.values.single { it.position == null }
        centerLight.position = centerLight.connectedTo.minOf { checkNotNull(it.position) } + Direction.RIGHT
        checkUniquePositions("after init")

        fun getActualCoordinates() = Triple(
            checkNotNull(lights.getValue(1).position),
            checkNotNull(lights.getValue(2).position),
            checkNotNull(lights.getValue(3).position)
        )
        lights.values.associateBy { checkNotNull(it.position) }.printMap()
        // error("foo")

        var attempts = 0
        while (initialCoordinates != getActualCoordinates()) {
            println("didn't match")
            checkUniquePositions("check didn't match")
            lights.values.associateBy { checkNotNull(it.position) }.printMap()

            // let's try rotate and flip until it works 🙈
            if (Random.nextBoolean()) {
                println("rotate!")
                for (l in lights.values) {
                    val toCenter = l.position!! - centerLight.position!!
                    l.position = centerLight.position!! + toCenter.clockwise()
                }
                checkUniquePositions("post rotate")
            } else {
                println("flip!")
                val topLeft = lights.values.minBy { it.position!! }
                val origin = checkNotNull(topLeft.position)

                for ([light, p] in lights.values.map { it to checkNotNull(it.position) }) {
                    val dx = p.x - origin.x
                    val dy = p.y - origin.y
                    light.position = Position(origin.x + dy, origin.y + dx)
                }
                checkUniquePositions("post flip")


                /*val topLeft = lights.values.minBy { it.position!! }
                val bottomRight = lights.values.maxBy { it.position!! }
                val width = bottomRight.position!!.x - topLeft.position!!.x
                val height = bottomRight.position!!.y - topLeft.position!!.y
                check(width == height)

                fun Light.isDiagonal() = (position!! - topLeft.position!!).let { (val x, val y) -> x == y }

                val toVisit = lights.values.toMutableList()
                while (toVisit.isNotEmpty()) {
                    val start = toVisit.removeFirst()
                    if (start.isDiagonal()) continue

                    var current = start
                    var moves = 0
                    while (true) {
                        moves++
                        current = current.connectedTo.singleOrNull { it.position!!.y < current.position!!.y } ?: break
                        if (current.isDiagonal()) {
                            val targetPosition = start.position!! + Direction(moves, -moves)
                            println("Flipping ${start.position!!} with diagonal at ${current.position!!} to $targetPosition")
                            val target = lights.values.first { it.position!! == targetPosition }
                            target.position = start.position
                            start.position = targetPosition
                            toVisit.remove(target)
                            break
                        }
                    }
                }*/
            }

            // Align coordinates
            val offset = initialCoordinates.first - getActualCoordinates().first
            for (l in lights.values) {
                l.position = l.position!! + offset
            }
            attempts++
            check(attempts < 20)
        }

        println("IT MATCHED!")
        lights.values.associateBy { checkNotNull(it.position) }.printMap()

        return lights.getValue(targetId).position!!.let { (val x, val y) -> "$x,$y" }
    }

    val testInput = readInput("Day06_test")
    // check(part1(testInput) == 6)
    // check(part2(testInput, initialCoordinatesTestInput, 7) == "12,22")

    val input = readInput("Day06")
    // part1(input).println()
    part2(input, initialCoordinatesInput, 2026).println()
}
