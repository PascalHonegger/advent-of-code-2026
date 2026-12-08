import kotlin.io.path.absolutePathString
import kotlin.io.path.createTempFile
import kotlin.io.path.writeText
import kotlin.math.absoluteValue

sealed class LocationInstruction(val id: String) {
    var location: Position? = null

    context(locations: Map<String, LocationInstruction>)
    abstract fun containsInvalidReference(): Boolean

    context(locations: Map<String, LocationInstruction>)
    abstract fun tryLocate(): Unit

    context(locations: Map<String, LocationInstruction>)
    abstract fun getPossibleValueRange(): Pair<IntRange, IntRange>?

    class Exact(id: String, location: Position) : LocationInstruction(id) {
        init {
            this.location = location
        }

        context(locations: Map<String, LocationInstruction>)
        override fun containsInvalidReference() = false

        context(locations: Map<String, LocationInstruction>)
        override fun tryLocate() {
            error("Not supported")
        }

        context(locations: Map<String, LocationInstruction>)
        override fun getPossibleValueRange(): Pair<IntRange, IntRange> {
            return location!!.x..location!!.x to location!!.y..location!!.y
        }
    }

    class Relative(id: String, val offset: Direction, val relativeTo: String) : LocationInstruction(id) {

        context(locations: Map<String, LocationInstruction>)
        override fun containsInvalidReference() = relativeTo !in locations

        context(locations: Map<String, LocationInstruction>)
        override fun tryLocate() {
            val anchor = locations[relativeTo]?.location ?: return
            location = anchor + offset
        }

        context(locations: Map<String, LocationInstruction>)
        override fun getPossibleValueRange(): Pair<IntRange, IntRange>? {
            val (first, second) = locations[relativeTo]?.getPossibleValueRange() ?: return null
            return (first.first + offset.x)..(first.last + offset.x) to (second.first + offset.y)..(second.last + offset.y)
        }
    }

    class Between(id: String, val a: String, val b: String) : LocationInstruction(id) {

        context(locations: Map<String, LocationInstruction>)
        override fun containsInvalidReference() = a !in locations || b !in locations

        context(locations: Map<String, LocationInstruction>)
        override fun tryLocate() {
            (val ax = x, val ay = y) = locations[a]?.location ?: return
            (val bx = x, val by = y) = locations[b]?.location ?: return
            location = Position((ax + bx) / 2, (ay + by) / 2)
        }

        context(locations: Map<String, LocationInstruction>)
        override fun getPossibleValueRange(): Pair<IntRange, IntRange>? {
            val aLocation = locations[a]?.getPossibleValueRange()
            val bLocation = locations[b]?.getPossibleValueRange()
            return when {
                aLocation != null && bLocation != null -> {
                    (val aXRange = first, val aYRange = second) = aLocation
                    (val bXRange = first, val bYRange = second) = bLocation
                    val minX = minOf(aXRange.first, bXRange.first)
                    val maxX = maxOf(aXRange.last, bXRange.last)
                    val minY = minOf(aYRange.first, bYRange.first)
                    val maxY = maxOf(aYRange.last, bYRange.last)
                    minX..maxX to minY..maxY
                }
                // aLocation != null -> aLocation
                // bLocation != null -> bLocation
                else -> {
                    null
                }
            }
        }
    }

    companion object {
        fun parse(input: String): LocationInstruction {
            val [id, instruction] = input.split(" is ")
            return when {
                instruction.startsWith("at") -> {
                    val location = instruction.removePrefix("at ").toPosition()
                    Exact(id, location)
                }

                instruction.startsWith("between") -> {
                    val [a, b] = instruction.removePrefix("between ").split(" and ")
                    Between(id, a, b)
                }

                instruction.contains("from") -> {
                    val [offset, relativeTo] = instruction.split(" from ")
                    val [dx, dy] = offset.split(',').map { it.toInt() }
                    Relative(id, Direction(dx, dy), relativeTo)
                }

                else -> {
                    error("Unkown instruction $instruction")
                }
            }
        }
    }
}

fun main() {
    context(locations: Map<String, LocationInstruction>)
    fun tryLocate() {
        var located = false
        do {
            located = false
            for (i in locations.values) {
                if (i.location == null) {
                    i.tryLocate()
                    located = located || i.location != null
                }
            }
        } while (located)
    }

    context(locations: Map<String, LocationInstruction>)
    fun getSHOVEL() = locations.getValue("SHOVEL")

    context(locations: Map<String, LocationInstruction>)
    fun getX() = locations.getValue("X")

    fun part1(input: List<String>): String {
        val locations = input.map { LocationInstruction.parse(it) }.associateBy { it.id }.toMutableMap()

        context(locations) {
            tryLocate()
            return getSHOVEL().location!!.let { (val x, val y) -> "$x,$y" }
        }
    }

    fun part2(input: List<String>): String {
        val locations = input.map { LocationInstruction.parse(it) }.associateBy { it.id }.toMutableMap()

        context(locations) {
            tryLocate()

            print(getX().getPossibleValueRange())
            // val map =
            //     locations.values.associate { it.location!! to it.id.hashCode().absoluteValue.toPrintableCharacter() }
            //         .printMapToString()
            // val f = createTempFile()
            // println(f.absolutePathString())
            // f.writeText(map.replace("[ ]+".toRegex(), " ").lines().filter { it.isNotBlank() }.joinToString("\n"))
            // val foo = locations.values.first { it.location == null }.getPossibleValueRange()
            // print(foo)
            return getX().location!!.let { (val x, val y) -> "$x,$y" }
        }
    }

    val testInput = readInput("Day07_test")
    check(part1(testInput) == "10185,13797")

    val input = readInput("Day07")
    part1(input).println()
    part2(input).println()
}
