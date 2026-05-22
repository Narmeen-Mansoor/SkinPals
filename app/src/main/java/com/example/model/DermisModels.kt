package com.example.model

import com.example.database.SkinAnalysisResult

data class SkinConcern(
    val id: String,
    val name: String,
    val icon: String
)

data class SkincareProduct(
    val id: String,
    val name: String,
    val brand: String,
    val category: String, // e.g. "Cleanser", "Moisturizer", "Serum", "Sunscreen"
    val imageUrl: String, // We will draw procedural custom vector placeholder icons or colors to avoid loading broken URLs!
    val price: String,
    val benefits: List<String>,
    val targetType: List<String>, // Suitable types: Combination, Oily, Sensitive, Dry, Normal
    val suitableConcerns: List<String>, // Suitable concerns: Acne, Aging, Redness, Dehydration, Dullness
    val deepLinkUrl: String
)

object PresetData {
    val concerns = listOf(
        SkinConcern("acne", "Acne & Blemishes", "🧼"),
        SkinConcern("aging", "Anti-Aging & Fine Lines", "✨"),
        SkinConcern("dehydration", "Dryness & Dehydration", "💧"),
        SkinConcern("redness", "Redness & Inflammation", "🍊"),
        SkinConcern("sensitivity", "Barrier Recovery", "🛡️")
    )

    // A collection of highly curated dermal products matching "1000195629.jpg" aesthetic styling
    val products = listOf(
        SkincareProduct(
            id = "cerave_cleanser",
            name = "Hydrating Facial Cleanser",
            brand = "CeraVe",
            category = "Cleanser",
            imageUrl = "0xFF10B981", // Teal procedural color
            price = "$14.99",
            benefits = listOf("Non-foaming", "Ceramides & Hyaluronic Acid", "Barrier Safe"),
            targetType = listOf("Dry", "Combination", "Normal", "Sensitive"),
            suitableConcerns = listOf("dehydration", "sensitivity"),
            deepLinkUrl = "https://www.amazon.com/CeraVe-Hydrating-Cleanser"
        ),
        SkincareProduct(
            id = "laroche_effaclar",
            name = "Effaclar Purifying Foam",
            brand = "La Roche-Posay",
            category = "Cleanser",
            imageUrl = "0xFF3B82F6", // Blue procedural color
            price = "$22.99",
            benefits = listOf("Zinc PCA", "Deeply Purifying", "Removes Excess Sebum"),
            targetType = listOf("Oily", "Combination"),
            suitableConcerns = listOf("acne"),
            deepLinkUrl = "https://www.laroche-posay.us"
        ),
        SkincareProduct(
            id = "paulas_bha",
            name = "2% BHA Liquid Exfoliant",
            brand = "Paula's Choice",
            category = "Exfoliant",
            imageUrl = "0xFF8B5CF6", // Purple procedural color
            price = "$34.00",
            benefits = listOf("Salicylic Acid", "Unclogs Pores", "Evens Out Texture"),
            targetType = listOf("Oily", "Combination", "Normal"),
            suitableConcerns = listOf("acne", "aging"),
            deepLinkUrl = "https://www.paulaschoice.com"
        ),
        SkincareProduct(
            id = "neutrogena_hydro",
            name = "Hydro Boost Water Gel",
            brand = "Neutrogena",
            category = "Moisturizer",
            imageUrl = "0xFF06B6D4", // Cyan procedural color
            price = "$18.49",
            benefits = listOf("Hyaluronic Acid", "Intense Hydration", "Ultra Light Gel"),
            targetType = listOf("Oily", "Combination", "Dry", "Normal"),
            suitableConcerns = listOf("dehydration"),
            deepLinkUrl = "https://www.neutrogena.com"
        ),
        SkincareProduct(
            id = "krave_gbr",
            name = "Great Barrier Relief Serum",
            brand = "KraveBeauty",
            category = "Serum",
            imageUrl = "0xFF10B981", // Teal procedural color
            price = "$28.00",
            benefits = listOf("Tamanu Oil", "Safflower Oil", "Barrier Repairing"),
            targetType = listOf("Sensitive", "Dry", "Combination"),
            suitableConcerns = listOf("sensitivity", "redness"),
            deepLinkUrl = "https://kravebeauty.com"
        ),
        SkincareProduct(
            id = "skin1004_centella",
            name = "Madagascar Centella Ampoule",
            brand = "SKIN1004",
            category = "Serum",
            imageUrl = "0xFFF59E0B", // Orange procedural color
            price = "$19.00",
            benefits = listOf("100% Centella Asiatica", "Soothes Irritation", "Deep Calming"),
            targetType = listOf("Sensitive", "Normal", "Dry", "Oily", "Combination"),
            suitableConcerns = listOf("redness", "sensitivity"),
            deepLinkUrl = "https://skin1004.com"
        )
    )

    // Preset skins to select for testing scan locally
    val sampleScans = listOf(
        SkinAnalysisResult(
            id = 1,
            skinType = "Combination",
            skinTone = "Fitzpatrick Type III (Medium Olive)",
            hydrationScore = 72,
            textureGrade = "A-",
            barrierScore = 85,
            scannedNotes = "Mild sebum production in the T-zone with dry outer cheeks. Barrier is healthy but needs antioxidant reinforcement.",
            foodsToOptimize = "Kale, Salmon, Avocados, Walnuts, Berries, Green Tea",
            foodsToAvoid = "Refined Sugars, High-Glycemic Carbs, High-fat Dairy, Processed Meats",
            supplements = "Vitamin D3 (2000 IU), Zinc Citrate (15mg), Omega-3 Fish Oil (1000mg)"
        ),
        SkinAnalysisResult(
            id = 2,
            skinType = "Sensitive",
            skinTone = "Fitzpatrick Type II (Fair/Light)",
            hydrationScore = 54,
            textureGrade = "B",
            barrierScore = 60,
            scannedNotes = "Compromised stratum corneum barrier. Redness present in the nasal fold valleys and cheek bone zones.",
            foodsToOptimize = "Turmeric, Sweet Potato, Pumpkin, Fresh Berries, Flaxseeds",
            foodsToAvoid = "Spicy Dishes, Alcohol, Excess Caffeine, Gluten-heavy treats",
            supplements = "L-Carotene, Evening Primrose Oil, Collagen Peptides, Probiotics"
        ),
        SkinAnalysisResult(
            id = 3,
            skinType = "Oily",
            skinTone = "Fitzpatrick Type IV (Brown/Dark)",
            hydrationScore = 65,
            textureGrade = "C+",
            barrierScore = 78,
            scannedNotes = "Overactive sebaceous glands with enlarged pores. Slight micro-congestion in forehead area.",
            foodsToOptimize = "Cucumber, Watermelon, Citrus, Lentils, Pumpkin seeds, Zinc-dense oats",
            foodsToAvoid = "Processed Cheese, Vegetable Oils, High-Sugar Ice Cream, Deep-fried items",
            supplements = "Zinc Gluconate (25mg), Niacinamide (B3), Pantothenic Acid (B5)"
        ),
        SkinAnalysisResult(
            id = 4,
            skinType = "Dry",
            skinTone = "Fitzpatrick Type I (Very Fair)",
            hydrationScore = 38,
            textureGrade = "B-",
            barrierScore = 64,
            scannedNotes = "Evident transepidermal water loss. Fine dry lines visible in the eye perimeter.",
            foodsToOptimize = "Fatty Fish, Olive Oil, Eggs, Avocados, Almonds, Coconut",
            foodsToAvoid = "Refined Table Salt, Dehydrating Sodas, Concentrated Alcohol",
            supplements = "Hyaluronic Acid Capsules, Ceramide Phytoceramides, Vitamin E (400 IU)"
        )
    )
}
