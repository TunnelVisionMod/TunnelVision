package io.github.tunnelvisionmod.tunnelvision.data.value

/**
 * The mining stats a value calculation runs on. Gemstone Spread is the chance, in percent, that
 * breaking a gemstone breaks a second one for free; [boostShare] is the part of the time Mining
 * Speed Boost is running.
 */
data class MiningStats(
	val miningFortune: Double,
	val gemstoneFortune: Double,
	val pristine: Double,
	val miningSpeed: Double,
	val gemstoneSpread: Double,
	val boostShare: Double = 0.0,
)

/**
 * We rate a mineshaft for a maxed player instead of reading the real stats: Hypixel does not expose
 * Pristine or Gemstone Spread anywhere the client can see them, and the stats that are readable
 * differ inside and outside a mineshaft. Rating everyone as maxed keeps the gemstone ranking right
 * and only shifts how much a corpse is worth relative to mining, which is a deliberate trade-off.
 *
 * Mining Speed is the speed on gemstones: the stat as read, plus what it leaves out - Flowstate
 * once you chain blocks (+600), Professional (+755) and Lapidary (+100).
 */
object MiningProfile {
	private const val GEM_ONLY_SPEED = 600.0 + 755.0 + 100.0

	/** Pickobulus takes the ability slot outside, so there is no Mining Speed Boost. */
	val outside = MiningStats(
		miningFortune = 2090.5,
		gemstoneFortune = 319.0,
		pristine = 14.8,
		miningSpeed = 8711.0 + GEM_ONLY_SPEED,
		gemstoneSpread = 5.0,
	)

	/**
	 * Mining Speed Boost runs 20 s of every ~97 s cooldown, pressed 1.5 s late on average, with the
	 * Mineshaft Mayhem and Sky Mall cooldown buffs averaged in.
	 */
	val inside = MiningStats(
		miningFortune = 2257.0,
		gemstoneFortune = 194.0,
		pristine = 15.05,
		miningSpeed = 9140.0 + GEM_ONLY_SPEED,
		gemstoneSpread = 20.6,
		boostShare = 0.228,
	)
}
