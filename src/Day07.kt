import io.ksmt.KContext
import io.ksmt.expr.KExpr
import io.ksmt.expr.KRealNumExpr
import io.ksmt.sort.KRealSort
import io.ksmt.solver.KSolverStatus
import io.ksmt.solver.z3.KZ3Solver
import io.ksmt.utils.mkConst

data class PointExpr(val x: KExpr<KRealSort>, val y: KExpr<KRealSort>)

sealed class LocationInstruction(val id: String) {
    context(ctx: KContext)
    abstract fun addConstraints(
        solver: KZ3Solver,
        coordinates: Map<String, PointExpr>
    )

    class Exact(id: String, val position: Position) : LocationInstruction(id) {
        context(ctx: KContext)
        override fun addConstraints(
            solver: KZ3Solver,
            coordinates: Map<String, PointExpr>
        ) = with(ctx) {
            (val x, val y) = coordinates.getValue(id)
            solver.assert(x eq mkRealNum(position.x))
            solver.assert(y eq mkRealNum(position.y))
        }
    }

    class Relative(id: String, val offset: Direction, val relativeTo: String) : LocationInstruction(id) {
        context(ctx: KContext)
        override fun addConstraints(
            solver: KZ3Solver,
            coordinates: Map<String, PointExpr>
        ) = with(ctx) {
            (val x, val y) = coordinates.getValue(id)
            (val xrel = x, val yrel = y) = coordinates.getValue(relativeTo)
            solver.assert(x eq (xrel + mkRealNum(offset.x)))
            solver.assert(y eq (yrel + mkRealNum(offset.y)))
        }
    }

    class Between(id: String, val a: String, val b: String) : LocationInstruction(id) {
        context(ctx: KContext)
        override fun addConstraints(
            solver: KZ3Solver,
            coordinates: Map<String, PointExpr>
        ) = with(ctx) {
            (val x, val y) = coordinates.getValue(id)
            (val xa = x, val ya = y) = coordinates.getValue(a)
            (val xb = x, val yb = y) = coordinates.getValue(b)
            solver.assert((x + x) eq (xa + xb))
            solver.assert((y + y) eq (ya + yb))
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

                else -> error("Unknown instruction $instruction")
            }
        }
    }
}

fun main() {
    fun solve(input: List<String>, forWhat: String): String {
        val locations = input.map(LocationInstruction::parse)
        val ids = locations.flatMap { instruction ->
            when (instruction) {
                is LocationInstruction.Exact -> listOf(instruction.id)
                is LocationInstruction.Relative -> listOf(instruction.id, instruction.relativeTo)
                is LocationInstruction.Between -> listOf(instruction.id, instruction.a, instruction.b)
            }
        }.toSet()
        require(forWhat in ids) { "No location named $forWhat" }

        val connectedIds = mutableSetOf(forWhat)
        var previousSize: Int
        do {
            previousSize = connectedIds.size
            for (instruction in locations) {
                val relatedIds = when (instruction) {
                    is LocationInstruction.Exact -> listOf(instruction.id)
                    is LocationInstruction.Relative -> listOf(instruction.id, instruction.relativeTo)
                    is LocationInstruction.Between -> listOf(instruction.id, instruction.a, instruction.b)
                }
                if (relatedIds.any { it in connectedIds }) connectedIds.addAll(relatedIds)
            }
        } while (connectedIds.size != previousSize)

        KContext().use { ctx ->
            KZ3Solver(ctx).use { solver ->
                val coordinates = with(ctx) {
                    connectedIds.associateWith { id ->
                        PointExpr(realSort.mkConst("${id}x"), realSort.mkConst("${id}y"))
                    }
                }
                for (instruction in locations) {
                    if (instruction.id !in connectedIds) continue
                    context(ctx) {
                        instruction.addConstraints(solver, coordinates)
                    }
                }

                val status = solver.check()
                check(status == KSolverStatus.SAT) {
                    "Solver returned $status for $forWhat" +
                        if (status == KSolverStatus.UNKNOWN) ": ${solver.reasonOfUnknown()}" else ""
                }
                val model = solver.model()
                val [targetX, targetY] = coordinates.getValue(forWhat)
                fun formatCoordinate(value: KRealNumExpr): String {
                    val numerator = value.numerator.toString()
                    val denominator = value.denominator.toString()
                    return if (denominator == "1") numerator else "$numerator/$denominator"
                }

                val x = formatCoordinate(model.eval(targetX) as KRealNumExpr)
                val y = formatCoordinate(model.eval(targetY) as KRealNumExpr)
                println("$forWhat = $x,$y")
                return "$x,$y"
            }
        }
    }

    fun part1(input: List<String>): String = solve(input, "SHOVEL")
    fun part2(input: List<String>): String = solve(input, "X")

    val testInput = readInput("Day07_test")
    check(part1(testInput) == "10185,13797")

    val input = readInput("Day07")
    part1(input)
    part2(input)
}
