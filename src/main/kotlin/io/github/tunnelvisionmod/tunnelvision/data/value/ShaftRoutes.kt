package io.github.tunnelvisionmod.tunnelvision.data.value

import io.github.tunnelvisionmod.tunnelvision.data.mineshaft.MineshaftType

/** Every gem block in a bundled route, Gemstone Spread ones included, and the veins they sit in. */
data class RouteSize(val blocks: Int, val veins: Int) {
	val blocksPerVein: Double get() = blocks.toDouble() / veins
}

/**
 * Sizes of the bundled gemstone routes, which is how long a shaft can last before the route runs out.
 * Kept in step with the route files by a test. Every crystal layout shares one route, and a layout
 * without its own route takes the first one of its gem.
 */
object ShaftRoutes {
	private const val CRYSTAL_SUFFIX = "_C"

	val sizes: Map<String, RouteSize> = mapOf(
		"AMBE_1" to RouteSize(1729, 59),
		"AMET_1" to RouteSize(1607, 70),
		"AQUA_1" to RouteSize(1968, 82),
		"AQUA_2" to RouteSize(1062, 87),
		"CITR_1" to RouteSize(1636, 60),
		"CITR_2" to RouteSize(1472, 60),
		"CRYSTAL" to RouteSize(1769, 78),
		"JADE_1" to RouteSize(1833, 52),
		"JASP_1" to RouteSize(2151, 80),
		"ONYX_1" to RouteSize(1410, 77),
		"ONYX_2" to RouteSize(1209, 56),
		"OPAL_1" to RouteSize(1837, 80),
		"PERI_1" to RouteSize(1752, 80),
		"PERI_2" to RouteSize(1502, 61),
		"RUBY_1" to RouteSize(2244, 63),
		"RUBY_2" to RouteSize(1897, 83),
		"SAPP_1" to RouteSize(1770, 60),
		"TOPA_1" to RouteSize(2316, 75),
	)

	fun of(type: MineshaftType): RouteSize? {
		if (type.code.endsWith(CRYSTAL_SUFFIX)) return sizes["CRYSTAL"]
		sizes[type.code]?.let { return it }
		val prefix = type.code.substringBefore('_')
		return sizes.entries.firstOrNull { it.key.startsWith("${prefix}_") }?.value
	}
}
