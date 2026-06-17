package com.example.camera

import android.graphics.Color

data class SimulatedScene(
    val name: String,
    val description: String,
    val classification: String,
    val backgroundBaseColor: String,
    val targetColors: List<String>,
    val subjectType: String, // "Face", "Pet", "Macro Flower", "Ramen Bowl", "Race Car"
    val subjectCoordinates: List<SimulatedSubject>,
    val suggestedWb: Int,
    val suggestedIso: Int,
    val suggestedShutter: String
)

data class SimulatedSubject(
    val label: String,
    val relativeX: Float, // 0f to 1f
    val relativeY: Float, // 0f to 1f
    val width: Float,
    val height: Float,
    val eyeX: Float? = null,
    val eyeY: Float? = null,
    val motionDx: Float = 0f,
    val motionDy: Float = 0f
)

object SceneDatabase {
    val scenes = listOf(
        SimulatedScene(
            name = "Flagship Portrait (Sora)",
            description = "Simulating a high contrast studio portrait of a subject with fine-grained hair and wireframes spectacles.",
            classification = "PORTRAIT",
            backgroundBaseColor = "#121A21", // Dark Slate Blue
            targetColors = listOf("#FF6A00", "#FFB500"), // Warm Studio spotlamps
            subjectType = "Face",
            suggestedIso = 100,
            suggestedShutter = "1/160s",
            suggestedWb = 3200, // Studio halogen lamp temperature
            subjectCoordinates = listOf(
                SimulatedSubject(
                    label = "Subject: Portrait",
                    relativeX = 0.50f,
                    relativeY = 0.45f,
                    width = 0.48f,
                    height = 0.65f,
                    eyeX = 0.46f,
                    eyeY = 0.38f
                )
            )
        ),
        SimulatedScene(
            name = "Starlit Neo-Tokyo Cyberpunk",
            description = "A sweeping view of fluorescent skyscrapers, neon banners, and heavy night shadows.",
            classification = "NIGHT",
            backgroundBaseColor = "#050914", // Deep Abyss Dark Navy
            targetColors = listOf("#00FFFF", "#FF007F", "#3B00FF"), // Cyan and Magenta neon glow
            subjectType = "City Lights",
            suggestedIso = 1600,
            suggestedShutter = "1/15s",
            suggestedWb = 6500, // Daylight sky balance
            subjectCoordinates = listOf(
                SimulatedSubject(
                    label = "Skyline Neon Tower",
                    relativeX = 0.35f,
                    relativeY = 0.40f,
                    width = 0.20f,
                    height = 0.70f
                ),
                SimulatedSubject(
                    label = "Hologram billboard",
                    relativeX = 0.75f,
                    relativeY = 0.55f,
                    width = 0.25f,
                    height = 0.40f
                )
            )
        ),
        SimulatedScene(
            name = "Super Macro Honeybee",
            description = "A close-up of a honeybee gathering nectar inside a vibrant sunflower at 3.5cm focus distance.",
            classification = "MACRO",
            backgroundBaseColor = "#141505", // Moss Green
            targetColors = listOf("#E1D419", "#7D6A06"), // Flower petaling
            subjectType = "Macro Flower",
            suggestedIso = 200,
            suggestedShutter = "1/400s",
            suggestedWb = 5200, // Sunny daylight
            subjectCoordinates = listOf(
                SimulatedSubject(
                    label = "Macro: Honeybee",
                    relativeX = 0.48f,
                    relativeY = 0.50f,
                    width = 0.16f,
                    height = 0.14f,
                    motionDx = 0.08f,
                    motionDy = -0.04f
                )
            )
        ),
        SimulatedScene(
            name = "Gourmet Tonkotsu Ramen",
            description = "Steaming bowl of delicious rich pork broth, soft egg yolk, and sliced chashu.",
            classification = "FOOD / DETAIL",
            backgroundBaseColor = "#1B1713", // Warm mahogany timber deck
            targetColors = listOf("#FBC707", "#763A04", "#B35412"), // Broth color space
            subjectType = "Ramen Bowl",
            suggestedIso = 400,
            suggestedShutter = "1/80s",
            suggestedWb = 4000, // Warm culinary spots
            subjectCoordinates = listOf(
                SimulatedSubject(
                    label = "Main Bowl boundary",
                    relativeX = 0.50f,
                    relativeY = 0.55f,
                    width = 0.65f,
                    height = 0.50f
                )
            )
        ),
        SimulatedScene(
            name = "F1 Monzan Grand Prix",
            description = "A racing chassis accelerating through a chicane at over 280km/h with motion blur tails.",
            classification = "ACTION",
            backgroundBaseColor = "#222425", // Carbon tarmac grey
            targetColors = listOf("#E50914", "#FFFFFF"), // Scuderia sporting colors
            subjectType = "Race Car",
            suggestedIso = 6400,
            suggestedShutter = "1/1250s",
            suggestedWb = 5800, // Overcast track conditions
            subjectCoordinates = listOf(
                SimulatedSubject(
                    label = "Scuderia Bolide",
                    relativeX = 0.60f,
                    relativeY = 0.52f,
                    width = 0.55f,
                    height = 0.30f,
                    motionDx = -0.30f,
                    motionDy = 0.05f
                )
            )
        )
    )
}
