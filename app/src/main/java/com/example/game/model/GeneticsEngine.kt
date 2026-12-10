package com.example.game.model

import kotlin.random.Random

object GeneticsEngine {

    data class BreedingPrediction(
        val morphOrVariantId: String,
        val displayName: String,
        val probabilityPercent: Int,
        val isRareMutation: Boolean
    )

    /**
     * Computes realistic Mendelian + Sex-Linked + Mutation cross probabilities for birds.
     */
    fun predictBirdOffspring(
        parentAMorphId: String,
        parentACarrierId: String,
        parentBMorphId: String,
        parentBCarrierId: String
    ): List<BreedingPrediction> {
        val pool = mutableMapOf<String, Int>()
        val allelesA = listOf(parentAMorphId, parentACarrierId)
        val allelesB = listOf(parentBMorphId, parentBCarrierId)

        for (a in allelesA) {
            for (b in allelesB) {
                val mA = SpeciesCatalog.morphById(a)
                val mB = SpeciesCatalog.morphById(b)
                val resolved = when {
                    a == b -> a
                    mA.dominance == DominanceType.DOMINANT && mB.dominance != DominanceType.DOMINANT -> a
                    mB.dominance == DominanceType.DOMINANT && mA.dominance != DominanceType.DOMINANT -> b
                    mA.dominance == DominanceType.CO_DOMINANT && mB.dominance == DominanceType.CO_DOMINANT -> {
                        // Co-dominant special combos!
                        when {
                            setOf(a, b) == setOf("sky_blue", "cobalt") -> "violet"
                            setOf(a, b) == setOf("cobalt", "violet") -> "starlight"
                            setOf(a, b) == setOf("opaline", "lutino") -> "rainbow"
                            else -> if (Random.nextBoolean()) a else b
                        }
                    }
                    else -> if (Random.nextBoolean()) a else b
                }
                pool[resolved] = (pool[resolved] ?: 0) + 23
            }
        }
        // Small 8% chance of spontaneous rare mutation (Albino, Rainbow, Starlight, Violet)
        val spontaneous = listOf("rainbow", "violet", "albino", "starlight", "pastel").random()
        pool[spontaneous] = (pool[spontaneous] ?: 0) + 8

        val total = pool.values.sum().coerceAtLeast(1)
        return pool.entries
            .map { (id, weight) ->
                val morph = SpeciesCatalog.morphById(id)
                BreedingPrediction(
                    morphOrVariantId = id,
                    displayName = morph.name,
                    probabilityPercent = ((weight * 100f) / total).toInt().coerceAtLeast(1),
                    isRareMutation = morph.isMutation
                )
            }
            .sortedByDescending { it.probabilityPercent }
    }

    fun rollBirdOffspring(
        parentAMorphId: String,
        parentACarrierId: String,
        parentBMorphId: String,
        parentBCarrierId: String
    ): Pair<String, String> {
        val predictions = predictBirdOffspring(parentAMorphId, parentACarrierId, parentBMorphId, parentBCarrierId)
        val roll = Random.nextInt(100)
        var acc = 0
        var chosen = predictions.first().morphOrVariantId
        for (p in predictions) {
            acc += p.probabilityPercent
            if (roll < acc) {
                chosen = p.morphOrVariantId
                break
            }
        }
        val carrier = listOf(parentAMorphId, parentACarrierId, parentBMorphId, parentBCarrierId).random()
        return chosen to carrier
    }

    fun predictFishOffspring(
        variantA: String,
        carrierA: String,
        variantB: String,
        carrierB: String
    ): List<BreedingPrediction> {
        val pool = mutableMapOf<String, Int>()
        val allelesA = listOf(variantA, carrierA)
        val allelesB = listOf(variantB, carrierB)
        for (a in allelesA) {
            for (b in allelesB) {
                val chosen = if (a == b) a else if (Random.nextBoolean()) a else b
                pool[chosen] = (pool[chosen] ?: 0) + 22
            }
        }
        val rareCross = when {
            setOf(variantA, variantB).contains("kohaku") && setOf(variantA, variantB).contains("black_velvet") -> "showa"
            setOf(variantA, variantB).contains("neon_electric") -> "aurora_mystic"
            else -> listOf("galaxy_koi", "rainbow_prism", "aurora_mystic", "albino_gold").random()
        }
        pool[rareCross] = (pool[rareCross] ?: 0) + 12
        val total = pool.values.sum().coerceAtLeast(1)
        return pool.entries
            .map { (id, w) ->
                val v = SpeciesCatalog.variantById(id)
                BreedingPrediction(id, v.name, ((w * 100f) / total).toInt().coerceAtLeast(1), v.hasMetallicGlow)
            }
            .sortedByDescending { it.probabilityPercent }
    }

    fun rollFishOffspring(variantA: String, carrierA: String, variantB: String, carrierB: String): Pair<String, String> {
        val preds = predictFishOffspring(variantA, carrierA, variantB, carrierB)
        val roll = Random.nextInt(100)
        var acc = 0
        var chosen = preds.first().morphOrVariantId
        for (p in preds) {
            acc += p.probabilityPercent
            if (roll < acc) {
                chosen = p.morphOrVariantId
                break
            }
        }
        val carrier = listOf(variantA, carrierA, variantB, carrierB).random()
        return chosen to carrier
    }
}
