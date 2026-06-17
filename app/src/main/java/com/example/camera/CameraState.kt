package com.example.camera

data class CameraState(
    // Mode
    val activeMode: CameraMode = CameraMode.PHOTO, // PHOTO, PORTRAIT, PRO, VIDEO, NIGHT
    
    // Lens / Zoom
    val zoomFactor: Float = 1.0f,
    val selectedLensPreset: LensPreset = LensPreset.MAIN_1X,
    
    // Pro Settings
    val iso: Int = 100,
    val shutterSpeed: String = "1/125",
    val whiteBalance: Int = 5500, // Kelvin
    val exposureCompensation: Float = 0.0f,
    val focusDistance: Float = 1.0f, // 0f (macro) to 1f (infinity)
    val isProManualFocus: Boolean = false,
    val isProManualIso: Boolean = false,
    val isProManualShutter: Boolean = false,
    val isProManualWb: Boolean = false,
    
    // Capture Preferences
    val fileFormat: FileFormat = FileFormat.JPEG, // JPEG, RAW, HEIF
    val isHdrEnabled: Boolean = true,
    val isGridEnabled: Boolean = false,
    val isLevelEnabled: Boolean = false,
    val flashMode: FlashMode = FlashMode.AUTO,
    val timerSeconds: Int = 0, // 0 = Instant, 3, 10
    
    // Video Customization
    val videoResolution: VideoResolution = VideoResolution.FHD_1080P,
    val videoFps: Int = 30,
    val isEisStabilizationEnabled: Boolean = true,
    val isHighBitrateEnabled: Boolean = false,
    
    // Portrait/Bokeh Attributes
    val portraitAperture: Float = 2.8f, // f/1.2 to f/16
    val activeBokehStyle: BokehStyle = BokehStyle.NATURAL_DSLR,
    val blurStrength: Float = 0.5f,
    
    // AI Pipeline settings
    val isAiEnhancementEnabled: Boolean = true,
    val isAiNoiseReductionEnabled: Boolean = true,
    val isAiSceneDetectionEnabled: Boolean = true,
    
    // Runtime Hardware Status
    val hasHardwareCamera: Boolean = false,
    val isCameraPermissionGranted: Boolean = false,
    val isRecording: Boolean = false,
    val recordingDurationSecs: Int = 0,
    
    // Capture Stack states
    val isProcessingCapture: Boolean = false,
    val captureProcessingStage: String = "",
    val activeDetectedScene: String = "Standard"
)

enum class CameraMode(val label: String) {
    PHOTO("PHOTO"),
    PORTRAIT("PORTRAIT"),
    PRO("PRO"),
    NIGHT("NIGHT"),
    VIDEO("VIDEO")
}

enum class LensPreset(val label: String, val magnification: Float, val focalLengthMm: String, val subText: String) {
    ULTRA_WIDE_0_5X("0.5x", 0.5f, "13mm", "ULTRA-WIDE"),
    MAIN_1X("1x", 1.0f, "24mm", "MAIN"),
    TELE_2X("2x", 2.0f, "50mm", "TELEPHOTO"),
    TELE_3X("3x", 3.0f, "75mm", "OPTICAL 3x"),
    TELE_5X("5x", 5.0f, "120mm", "PERISCOPE 5x"),
    TELE_10X("10x", 10.0f, "240mm", "SUPER ZOOM"),
    AI_SUPER_ZOOM("AI 30x", 30.0f, "720mm", "AI SUPER ZOOM")
}

enum class FileFormat(val label: String) {
    JPEG("JPEG"),
    RAW("RAW+DNG"),
    HEIF("HEIF")
}

enum class FlashMode(val label: String) {
    OFF("OFF"),
    ON("ON"),
    AUTO("AUTO")
}

enum class VideoResolution(val label: String) {
    HD_720P("720p"),
    FHD_1080P("1080p"),
    UHD_4K("4K")
}

enum class BokehStyle(val label: String, val description: String) {
    NATURAL_DSLR("Natural DSLR", "Realistic circular bokeh depth rendering"),
    CINEMATIC("Cinematic", "Anamorphic oval flares with warm golden hues"),
    SWIRL("Swirl", "Vintage Petzval lens swirly peripheral distortion"),
    HEXAGON("Hexagon", "Mechanical six-blade aperture geometry"),
    HEART("Heart Shape", "Playful romantic light leak reflections"),
    NEON_GLOW("Neon Glow", "Radiant ring flares on ambient background elements"),
    DREAMY_SOFT("Dreamy Soft", "Ethereal misty glowing glow over out-of-focus zones")
}
