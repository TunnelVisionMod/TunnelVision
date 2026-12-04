package io.github.tunnelvisionmod.tunnelvision.data.value

import kotlin.math.ceil
import kotlin.math.max

/**
 * Gemstones fall into four break-time classes, which also share an NPC price per Fine gem.
 * [hardness] is block strength times 30 and turns a
 * mining speed into the ticks one block takes: `ticks = max(4, ceil(hardness / speed - 0.5))`, which
 * reproduces Hypixel's speed-per-tick table (an exact .5 rounds down). Four ticks is the floor no
 * amount of mining speed gets past.
 */
enum class GemstoneGroup(val hardness: Int, val fineNpcPrice: Double) {
	RUBY(75_000, 19_200.0),
	SOFT(90_000, 25_600.0),
	TOPAZ(105_000, 32_000.0),
	HARD(120_000, 38_400.0);

	fun ticksPerBlock(miningSpeed: Double): Int = max(MIN_TICKS, ceil(hardness / miningSpeed - 0.5).toInt())

	companion object {
		const val MIN_TICKS = 4
	}
}

/**
 * Coins per second of gemstone mining.
 *
 * One block drops `4 * (1 + Pristine * 0.79) * (1 + (Mining Fortune + Gemstone Fortune) / 100)`
 * rough gemstones on average, Gemstone Spread adds a free second block, and 6400 rough make one
 * Fine gem, which is the tier we price off the Bazaar.
 */
object GemstoneIncome {
	const val BASE_DROP = 4.0
	const val ROUGH_PER_PRISTINE = 0.79
	const val ROUGH_PER_FINE = 80 * 80
	private const val TICKS_PER_SECOND = 20.0

	/** Mining Speed Boost at level 3 (Core of the Mountain 2 plus the Blue Cheese Omelette). */
	const val BOOST_MULTIPLIER = 4.0

	/**
	 * Ticks spent aiming at and stepping to the next block of the same vein, a bit fewer while boosted.
	 * Both come from a simulated miner on public routes (forenick's mineshaft sheet), not from the game.
	 */
	const val STEP_TICKS = 1.715
	const val BOOSTED_STEP_TICKS = 1.496

	/** Seconds walking from one vein to the next, fitted to the same simulated miner. */
	const val VEIN_SECONDS = 1.7

	fun roughPerBlock(stats: MiningStats, extraPristine: Double = 0.0): Double =
		BASE_DROP *
			(1 + (stats.pristine + extraPristine) * ROUGH_PER_PRISTINE) *
			(1 + (stats.miningFortune + stats.gemstoneFortune) / 100.0)

	/**
	 * Blocks broken per second. Without [blocksPerVein] it is pure swinging, the way you chain Jade
	 * outside. With it, every swing also pays a step to the next block and its share of the walk to
	 * the next vein; Gemstone Spread breaks part of each vein for free, so the walk is spread over
	 * fewer swings. [MiningStats.boostShare] of the time runs at boosted speed.
	 */
	fun blocksPerSecond(group: GemstoneGroup, stats: MiningStats, blocksPerVein: Double? = null): Double {
		val normal = group.ticksPerBlock(stats.miningSpeed).toDouble()
		blocksPerVein ?: return TICKS_PER_SECOND / normal
		val walk = VEIN_SECONDS * TICKS_PER_SECOND * (1 + stats.gemstoneSpread / 100.0) / blocksPerVein
		val boosted = group.ticksPerBlock(stats.miningSpeed * BOOST_MULTIPLIER) + BOOSTED_STEP_TICKS + walk
		return TICKS_PER_SECOND * (stats.boostShare / boosted + (1 - stats.boostShare) / (normal + STEP_TICKS + walk))
	}

	/** Blocks that come out of the ground per second, the free Gemstone Spread ones included. */
	fun routeBlocksPerSecond(group: GemstoneGroup, stats: MiningStats, blocksPerVein: Double): Double =
		blocksPerSecond(group, stats, blocksPerVein) * (1 + stats.gemstoneSpread / 100.0)

	/** Fine gems one broken block is worth, Gemstone Spread included. */
	fun finePerBlock(stats: MiningStats, extraPristine: Double = 0.0): Double =
		roughPerBlock(stats, extraPristine) * (1 + stats.gemstoneSpread / 100.0) / ROUGH_PER_FINE

	fun coinsPerSecond(
		group: GemstoneGroup,
		stats: MiningStats,
		finePrice: Double,
		extraPristine: Double = 0.0,
		blocksPerVein: Double? = null,
	): Double = blocksPerSecond(group, stats, blocksPerVein) * finePerBlock(stats, extraPristine) * finePrice
}
