package com.example.data.model

object BuiltinThemes {

    val allThemes: List<VolumeTheme> = listOf(
        // === APPLE COLLECTION (1-4) ===
        VolumeTheme(
            id = "ios_18",
            name = "iOS 18 Volume Style",
            description = "Clean vertical frosted pill with crisp white indicator and smooth spring expansion.",
            category = ThemeCategory.IOS,
            osCollection = OsCollection.APPLE,
            stylePreset = ThemeStylePreset.IOS_18,
            config = VolumeThemeConfig(
                backgroundOpacity = 72, blurIntensity = 75, backgroundColorHex = "#1C1C1E",
                gradientStartHex = "#1C1C1E", gradientEndHex = "#2C2C2E", useGradient = false,
                glassTransparency = 65, borderOpacity = 40, borderThicknessDp = 1, borderColorHex = "#FFFFFF",
                sliderThicknessDp = 42, sliderShape = SliderShape.PILL, sliderFillHex = "#FFFFFF",
                sliderTrackHex = "#3A3A3C", sliderTrackOpacity = 55, iconColorHex = "#E5E5EA",
                textColorHex = "#FFFFFF", fontStyle = ThemeFontStyle.PLUS_JAKARTA,
                panelShape = PanelShape.CAPSULE, panelPosition = PanelPosition.RIGHT, panelSize = PanelSize.COMPACT
            )
        ),
        VolumeTheme(
            id = "ios_26_liquid_glass",
            name = "iOS 26 Liquid Glass",
            description = "Refractive liquid-glass acrylic capsule with specular rim highlights and airy depth.",
            category = ThemeCategory.IOS,
            osCollection = OsCollection.APPLE,
            stylePreset = ThemeStylePreset.IOS_LIQUID_GLASS,
            config = VolumeThemeConfig(
                backgroundOpacity = 42, blurIntensity = 95, backgroundColorHex = "#1A2438",
                gradientStartHex = "#243B55", gradientEndHex = "#141E30", useGradient = true,
                glassTransparency = 88, borderOpacity = 75, borderThicknessDp = 2, borderColorHex = "#B8E8FF",
                sliderThicknessDp = 44, sliderShape = SliderShape.PILL,
                sliderFillHex = "#E0F7FF", sliderTrackHex = "#64748B", sliderTrackOpacity = 35,
                iconColorHex = "#FFFFFF", textColorHex = "#F0F9FF", fontStyle = ThemeFontStyle.OUTFIT,
                panelShape = PanelShape.CAPSULE, panelPosition = PanelPosition.RIGHT, glassAppearance = true
            )
        ),
        VolumeTheme(
            id = "ios_27_concept",
            name = "iOS 27 Concept Edition",
            description = "Unofficial iOS 27 Liquid Glass capsule with smoked translucent upper housing, white lower fill, and crisp specular glass rim.",
            category = ThemeCategory.IOS,
            osCollection = OsCollection.APPLE,
            stylePreset = ThemeStylePreset.IOS_27_CONCEPT,
            conceptTheme = true,
            config = VolumeThemeConfig(
                backgroundOpacity = 30, blurIntensity = 98, backgroundColorHex = "#1A1816",
                gradientStartHex = "#2A241E", gradientEndHex = "#141312", useGradient = true,
                glassTransparency = 94, borderOpacity = 68, borderThicknessDp = 2, borderColorHex = "#FFFFFF",
                sliderThicknessDp = 50, sliderShape = SliderShape.PILL, sliderFillHex = "#FFFFFF",
                sliderTrackHex = "#1C1C1E", sliderTrackOpacity = 34, iconColorHex = "#7A7A80",
                textColorHex = "#FFFFFF", fontStyle = ThemeFontStyle.OUTFIT,
                panelShape = PanelShape.CAPSULE, panelPosition = PanelPosition.RIGHT,
                animationStyle = ThemeAnimationStyle.SPRING, glassAppearance = true
            )
        ),
        VolumeTheme(
            id = "macos_glass",
            name = "macOS Glass Style",
            description = "Desktop-inspired Control Center horizontal glass HUD with crisp micro-borders.",
            category = ThemeCategory.IOS,
            osCollection = OsCollection.APPLE,
            stylePreset = ThemeStylePreset.MACOS_GLASS,
            config = VolumeThemeConfig(
                backgroundOpacity = 62, blurIntensity = 85, backgroundColorHex = "#1E222A",
                gradientStartHex = "#232834", gradientEndHex = "#171A21", useGradient = true,
                glassTransparency = 72, borderOpacity = 55, borderThicknessDp = 1, borderColorHex = "#CBD5E1",
                sliderThicknessDp = 26, sliderShape = SliderShape.PILL, sliderFillHex = "#F8FAFC",
                sliderTrackHex = "#475569", sliderTrackOpacity = 40, iconColorHex = "#F8FAFC",
                textColorHex = "#F8FAFC", fontStyle = ThemeFontStyle.PLUS_JAKARTA,
                panelOrientation = PanelOrientation.HORIZONTAL, panelShape = PanelShape.ROUNDED, panelPosition = PanelPosition.TOP
            )
        ),

        // === SAMSUNG COLLECTION (5-7) ===
        VolumeTheme(
            id = "samsung_one_ui_7",
            name = "Samsung One UI 7",
            description = "Signature One UI rounded translucent pill with bold Galaxy blue slider accent.",
            category = ThemeCategory.SAMSUNG,
            osCollection = OsCollection.SAMSUNG,
            stylePreset = ThemeStylePreset.ONE_UI_7,
            config = VolumeThemeConfig(
                backgroundOpacity = 82, blurIntensity = 65, backgroundColorHex = "#171B26",
                gradientStartHex = "#171B26", gradientEndHex = "#1F2636", useGradient = false,
                glassTransparency = 50, borderOpacity = 35, borderThicknessDp = 1, borderColorHex = "#60A5FA",
                sliderThicknessDp = 38, sliderShape = SliderShape.PILL, sliderFillHex = "#3B82F6",
                sliderTrackHex = "#2D364A", sliderTrackOpacity = 45, iconColorHex = "#DBEAFE",
                textColorHex = "#F8FAFC", fontStyle = ThemeFontStyle.OUTFIT,
                panelShape = PanelShape.SQUIRCLE, panelPosition = PanelPosition.RIGHT
            )
        ),
        VolumeTheme(
            id = "samsung_one_ui_8",
            name = "Samsung One UI 8",
            description = "Refined One UI 8 frosted dual-card layout with smoother blur depth and crisp spacing.",
            category = ThemeCategory.SAMSUNG,
            osCollection = OsCollection.SAMSUNG,
            stylePreset = ThemeStylePreset.ONE_UI_8,
            config = VolumeThemeConfig(
                backgroundOpacity = 68, blurIntensity = 82, backgroundColorHex = "#131926",
                gradientStartHex = "#162038", gradientEndHex = "#0F172A", useGradient = true,
                glassTransparency = 70, borderOpacity = 55, borderThicknessDp = 1, borderColorHex = "#93C5FD",
                sliderThicknessDp = 40, sliderShape = SliderShape.PILL, sliderFillHex = "#60A5FA",
                sliderTrackHex = "#334155", sliderTrackOpacity = 40, iconColorHex = "#FFFFFF",
                textColorHex = "#F8FAFC", fontStyle = ThemeFontStyle.OUTFIT,
                panelShape = PanelShape.SQUIRCLE, panelPosition = PanelPosition.RIGHT, expandableByDefault = true
            )
        ),
        VolumeTheme(
            id = "samsung_one_ui_9_concept",
            name = "Samsung One UI 9 Concept",
            description = "Unofficial One UI 9 frosted glass card with thick vertical white pill sliders and bottom stream glyphs.",
            category = ThemeCategory.SAMSUNG,
            osCollection = OsCollection.SAMSUNG,
            stylePreset = ThemeStylePreset.ONE_UI_9_CONCEPT,
            conceptTheme = true,
            config = VolumeThemeConfig(
                backgroundOpacity = 78, blurIntensity = 88, backgroundColorHex = "#7B7D86",
                gradientStartHex = "#8E9099", gradientEndHex = "#686A73", useGradient = true,
                glassTransparency = 76, borderOpacity = 48, borderThicknessDp = 1, borderColorHex = "#E2E8F0",
                sliderThicknessDp = 36, sliderShape = SliderShape.PILL, sliderFillHex = "#FFFFFF",
                sliderTrackHex = "#4B4D54", sliderTrackOpacity = 58, iconColorHex = "#1E1F24",
                textColorHex = "#FFFFFF", fontStyle = ThemeFontStyle.OUTFIT,
                panelShape = PanelShape.SQUIRCLE, panelPosition = PanelPosition.RIGHT,
                animationStyle = ThemeAnimationStyle.SPRING, expandableByDefault = true
            )
        ),

        // === ANDROID AND GOOGLE COLLECTION (8-13) ===
        VolumeTheme(
            id = "stock_android",
            name = "Android 15 Stock",
            description = "Classic Android 15 capsule volume slider with rounded pill fill and clean dark surface.",
            category = ThemeCategory.ANDROID,
            osCollection = OsCollection.ANDROID_GOOGLE,
            stylePreset = ThemeStylePreset.STOCK_ANDROID,
            config = VolumeThemeConfig(
                backgroundOpacity = 96, blurIntensity = 12, backgroundColorHex = "#151519",
                useGradient = false, glassTransparency = 10, borderOpacity = 35, borderThicknessDp = 1,
                borderColorHex = "#2E2D36", sliderThicknessDp = 38, sliderShape = SliderShape.PILL,
                sliderFillHex = "#D6CFFF", sliderTrackHex = "#3A3942", sliderTrackOpacity = 85,
                iconColorHex = "#1E1B2E", textColorHex = "#F4F2FA", fontStyle = ThemeFontStyle.PLUS_JAKARTA,
                panelShape = PanelShape.CAPSULE, panelPosition = PanelPosition.RIGHT, glassAppearance = false
            )
        ),
        VolumeTheme(
            id = "android_16_modern",
            name = "Android 16 Modern",
            description = "Android 16 Material 3 Expressive split-track slider with horizontal bar handle and top stop dot.",
            category = ThemeCategory.ANDROID,
            osCollection = OsCollection.ANDROID_GOOGLE,
            stylePreset = ThemeStylePreset.ANDROID_16_MODERN,
            config = VolumeThemeConfig(
                backgroundOpacity = 98, blurIntensity = 18, backgroundColorHex = "#0E0D12",
                useGradient = false, glassTransparency = 12, borderOpacity = 40, borderThicknessDp = 1,
                borderColorHex = "#2D2B36", sliderThicknessDp = 38, sliderShape = SliderShape.EXPRESSIVE_SPLIT,
                sliderFillHex = "#BCB3FF", sliderTrackHex = "#35343D", sliderTrackOpacity = 90,
                iconColorHex = "#1C182B", textColorHex = "#F5F3FA", fontStyle = ThemeFontStyle.OUTFIT,
                animationStyle = ThemeAnimationStyle.SPRING,
                panelShape = PanelShape.CAPSULE, panelPosition = PanelPosition.RIGHT, glassAppearance = false
            )
        ),
        VolumeTheme(
            id = "android_17_concept",
            name = "Android 17 Concept",
            description = "Android 17 Concept edition featuring Material 3 Expressive split-track slider, crisp protruding handle, stop-indicator dot, and subtle glass finish.",
            category = ThemeCategory.ANDROID,
            osCollection = OsCollection.ANDROID_GOOGLE,
            stylePreset = ThemeStylePreset.ANDROID_17_CONCEPT,
            conceptTheme = true,
            exclusiveBadge = "FLAGSHIP",
            config = VolumeThemeConfig(
                backgroundOpacity = 90, blurIntensity = 64, backgroundColorHex = "#0F131E",
                gradientStartHex = "#141A29", gradientEndHex = "#10121C", useGradient = true,
                glassTransparency = 42, borderOpacity = 55, borderThicknessDp = 1, borderColorHex = "#67E8F9",
                sliderThicknessDp = 40, sliderShape = SliderShape.EXPRESSIVE_SPLIT, sliderFillHex = "#7CE0FF",
                sliderTrackHex = "#2D3344", sliderTrackOpacity = 78, iconColorHex = "#072536",
                textColorHex = "#F0F9FF", fontStyle = ThemeFontStyle.OUTFIT,
                animationStyle = ThemeAnimationStyle.SPRING, hapticEnabled = true,
                panelShape = PanelShape.CAPSULE, panelPosition = PanelPosition.RIGHT,
                panelSize = PanelSize.STANDARD, glassAppearance = true, expandableByDefault = false
            )
        ),
        VolumeTheme(
            id = "google_pixel",
            name = "Google Pixel Style",
            description = "Signature Pixel vertical pill with pastel lavender accent and M3 Expressive split slider.",
            category = ThemeCategory.ANDROID,
            osCollection = OsCollection.ANDROID_GOOGLE,
            stylePreset = ThemeStylePreset.GOOGLE_PIXEL,
            config = VolumeThemeConfig(
                backgroundOpacity = 96, blurIntensity = 25, backgroundColorHex = "#17151E",
                useGradient = false, glassTransparency = 20, borderOpacity = 32, borderThicknessDp = 1,
                borderColorHex = "#4C4466", sliderThicknessDp = 38, sliderShape = SliderShape.EXPRESSIVE_SPLIT,
                sliderFillHex = "#D0BCFF", sliderTrackHex = "#332D41", sliderTrackOpacity = 82,
                iconColorHex = "#1D1B24", textColorHex = "#E6E0E9", fontStyle = ThemeFontStyle.OUTFIT,
                panelShape = PanelShape.CAPSULE, panelPosition = PanelPosition.RIGHT
            )
        ),
        VolumeTheme(
            id = "material_3_expressive",
            name = "Material 3 Expressive",
            description = "Light-mode Material 3 Expressive split-track volume bar with deep indigo fill and crisp white capsule.",
            category = ThemeCategory.MATERIAL,
            osCollection = OsCollection.ANDROID_GOOGLE,
            stylePreset = ThemeStylePreset.MATERIAL_3_EXPRESSIVE,
            config = VolumeThemeConfig(
                backgroundOpacity = 98, blurIntensity = 20, backgroundColorHex = "#F7F5FA",
                useGradient = false, glassTransparency = 10, borderOpacity = 45, borderThicknessDp = 1,
                borderColorHex = "#DEDAE6", sliderThicknessDp = 38, sliderShape = SliderShape.EXPRESSIVE_SPLIT,
                sliderFillHex = "#51578E", sliderTrackHex = "#E2DFE8", sliderTrackOpacity = 95,
                iconColorHex = "#FFFFFF", textColorHex = "#1C1B1F", fontStyle = ThemeFontStyle.OUTFIT,
                animationStyle = ThemeAnimationStyle.SPRING, panelShape = PanelShape.CAPSULE,
                darkPanelMode = false, glassAppearance = false
            )
        ),
        VolumeTheme(
            id = "material_you_dynamic",
            name = "Material You Dynamic Color",
            description = "Adapts harmoniously to Material You tonal palettes with soft sage and warm slate tones.",
            category = ThemeCategory.MATERIAL,
            osCollection = OsCollection.ANDROID_GOOGLE,
            stylePreset = ThemeStylePreset.MATERIAL_YOU_DYNAMIC,
            config = VolumeThemeConfig(
                backgroundOpacity = 90, blurIntensity = 35, backgroundColorHex = "#18211E",
                gradientStartHex = "#1E2B26", gradientEndHex = "#141B18", useGradient = true,
                glassTransparency = 35, borderOpacity = 45, borderThicknessDp = 1, borderColorHex = "#6EE7B7",
                sliderThicknessDp = 40, sliderShape = SliderShape.PILL, sliderFillHex = "#6EE7B7",
                sliderTrackHex = "#283631", sliderTrackOpacity = 55, iconColorHex = "#064E3B",
                textColorHex = "#ECFDF5", fontStyle = ThemeFontStyle.OUTFIT,
                panelShape = PanelShape.ROUNDED
            )
        ),

        // === OTHER OPERATING SYSTEMS (14-20) ===
        VolumeTheme(
            id = "nothing_dot_matrix",
            name = "Nothing OS Dot Matrix",
            description = "Signature Nothing OS matte dark capsule with floating ringer orb, vertical dot-matrix meter, and bottom sliders pill.",
            category = ThemeCategory.MINIMAL,
            osCollection = OsCollection.OTHER_OS,
            stylePreset = ThemeStylePreset.NOTHING_DOT_MATRIX,
            config = VolumeThemeConfig(
                backgroundOpacity = 94, blurIntensity = 18, backgroundColorHex = "#242427",
                useGradient = false, glassTransparency = 12, borderOpacity = 40, borderThicknessDp = 1,
                borderColorHex = "#48484D", sliderThicknessDp = 26, sliderShape = SliderShape.DOTTED,
                sliderFillHex = "#FFFFFF", sliderTrackHex = "#3A3A3F", sliderTrackOpacity = 60,
                iconColorHex = "#E4E4E7", textColorHex = "#FAFAFA", fontStyle = ThemeFontStyle.JETBRAINS_MONO,
                panelShape = PanelShape.CAPSULE, panelPosition = PanelPosition.RIGHT,
                animationStyle = ThemeAnimationStyle.SNAPPY, glassAppearance = false
            )
        ),
        VolumeTheme(
            id = "nothing_glyph",
            name = "Nothing OS Glyph",
            description = "Nothing Glyph slim monochrome pill with crisp white indicator track and detached floating action buttons.",
            category = ThemeCategory.CREATIVE,
            osCollection = OsCollection.OTHER_OS,
            stylePreset = ThemeStylePreset.NOTHING_GLYPH,
            config = VolumeThemeConfig(
                backgroundOpacity = 90, blurIntensity = 30, backgroundColorHex = "#1E1E21",
                useGradient = false, glassTransparency = 20, borderOpacity = 55, borderThicknessDp = 1,
                borderColorHex = "#52525B", sliderThicknessDp = 24, sliderShape = SliderShape.PILL,
                sliderFillHex = "#FFFFFF", sliderTrackHex = "#3F3F46", sliderTrackOpacity = 55,
                iconColorHex = "#E4E4E7", textColorHex = "#FFFFFF", fontStyle = ThemeFontStyle.JETBRAINS_MONO,
                panelShape = PanelShape.CAPSULE, panelPosition = PanelPosition.RIGHT, glassAppearance = false
            )
        ),
        VolumeTheme(
            id = "xiaomi_hyperos_2",
            name = "Xiaomi HyperOS 2",
            description = "HyperOS 2 wide frosted capsule with vibrant orange-amber accent and crisp shadows.",
            category = ThemeCategory.ANDROID,
            osCollection = OsCollection.OTHER_OS,
            stylePreset = ThemeStylePreset.XIAOMI_HYPER_OS,
            config = VolumeThemeConfig(
                backgroundOpacity = 74, blurIntensity = 72, backgroundColorHex = "#1A1D24",
                gradientStartHex = "#222630", gradientEndHex = "#14171D", useGradient = true,
                glassTransparency = 62, borderOpacity = 45, borderThicknessDp = 1, borderColorHex = "#FB923C",
                sliderThicknessDp = 40, sliderShape = SliderShape.PILL, sliderFillHex = "#F97316",
                sliderTrackHex = "#2E3440", sliderTrackOpacity = 45, iconColorHex = "#FFFFFF",
                textColorHex = "#F8FAFC", fontStyle = ThemeFontStyle.PLUS_JAKARTA,
                panelShape = PanelShape.ROUNDED
            )
        ),
        VolumeTheme(
            id = "xiaomi_hyperos_3_concept",
            name = "Xiaomi HyperOS 3 Concept",
            description = "Unofficial HyperOS 3 glass-prism concept with luminous tangerine glow and fluid tracks.",
            category = ThemeCategory.CREATIVE,
            osCollection = OsCollection.OTHER_OS,
            stylePreset = ThemeStylePreset.XIAOMI_HYPER_OS,
            conceptTheme = true,
            config = VolumeThemeConfig(
                backgroundOpacity = 54, blurIntensity = 88, backgroundColorHex = "#141821",
                gradientStartHex = "#2A1F1D", gradientEndHex = "#141821", useGradient = true,
                glassTransparency = 80, borderOpacity = 70, borderThicknessDp = 2, borderColorHex = "#FDBA74",
                sliderThicknessDp = 42, sliderShape = SliderShape.PILL, sliderFillHex = "#FB923C",
                sliderTrackHex = "#334155", sliderTrackOpacity = 40, iconColorHex = "#FFF7ED",
                textColorHex = "#FFF7ED", fontStyle = ThemeFontStyle.OUTFIT,
                panelShape = PanelShape.SQUIRCLE
            )
        ),
        VolumeTheme(
            id = "oneplus_oxygenos",
            name = "OnePlus OxygenOS",
            description = "Fast & smooth OxygenOS capsule with signature Never Settle crimson accent.",
            category = ThemeCategory.ANDROID,
            osCollection = OsCollection.OTHER_OS,
            stylePreset = ThemeStylePreset.ONEPLUS_OXYGEN,
            config = VolumeThemeConfig(
                backgroundOpacity = 86, blurIntensity = 58, backgroundColorHex = "#14161B",
                useGradient = false, glassTransparency = 45, borderOpacity = 50, borderThicknessDp = 1,
                borderColorHex = "#F43F5E", sliderThicknessDp = 36, sliderShape = SliderShape.ROUNDED,
                sliderFillHex = "#F43F5E", sliderTrackHex = "#2A2E39", sliderTrackOpacity = 50,
                iconColorHex = "#FFFFFF", textColorHex = "#F8FAFC", fontStyle = ThemeFontStyle.PLUS_JAKARTA,
                panelShape = PanelShape.ROUNDED, animationStyle = ThemeAnimationStyle.SNAPPY
            )
        ),
        VolumeTheme(
            id = "oppo_coloros",
            name = "OPPO ColorOS",
            description = "Designed for ColorOS 16 on OPPO A3 Pro 5G — Aqua Glass capsule with smooth emerald-cyan fill.",
            category = ThemeCategory.ANDROID,
            osCollection = OsCollection.OTHER_OS,
            stylePreset = ThemeStylePreset.OPPO_COLOR_OS,
            exclusiveBadge = "COLOROS 16",
            config = VolumeThemeConfig(
                backgroundOpacity = 70, blurIntensity = 80, backgroundColorHex = "#0F1D24",
                gradientStartHex = "#122B36", gradientEndHex = "#0D161E", useGradient = true,
                glassTransparency = 72, borderOpacity = 65, borderThicknessDp = 1, borderColorHex = "#2DD4BF",
                sliderThicknessDp = 38, sliderShape = SliderShape.PILL, sliderFillHex = "#14B8A6",
                sliderTrackHex = "#1F333D", sliderTrackOpacity = 45, iconColorHex = "#FFFFFF",
                textColorHex = "#F0FDFA", fontStyle = ThemeFontStyle.OUTFIT,
                panelShape = PanelShape.SQUIRCLE
            )
        ),
        VolumeTheme(
            id = "windows_11_fluent",
            name = "Windows 11 Fluent Design",
            description = "Mica acrylic horizontal HUD bar with subtle 1px specular border and Azure accent.",
            category = ThemeCategory.MINIMAL,
            osCollection = OsCollection.OTHER_OS,
            stylePreset = ThemeStylePreset.WINDOWS_FLUENT,
            config = VolumeThemeConfig(
                backgroundOpacity = 78, blurIntensity = 86, backgroundColorHex = "#1C1F26",
                gradientStartHex = "#232730", gradientEndHex = "#191C22", useGradient = true,
                glassTransparency = 66, borderOpacity = 45, borderThicknessDp = 1, borderColorHex = "#94A3B8",
                sliderThicknessDp = 14, sliderShape = SliderShape.PILL, sliderFillHex = "#0078D4",
                sliderTrackHex = "#475569", sliderTrackOpacity = 45, iconColorHex = "#F1F5F9",
                textColorHex = "#F1F5F9", fontStyle = ThemeFontStyle.PLUS_JAKARTA,
                panelOrientation = PanelOrientation.HORIZONTAL, panelShape = PanelShape.ROUNDED, panelPosition = PanelPosition.BOTTOM
            )
        ),

        // === GAMING, RGB & CREATIVE COLLECTION (21-35 + RGB EDGE VOLUME) ===
        VolumeTheme(
            id = "rgb_edge_volume",
            name = "RGB EDGE VOLUME",
            description = "Exclusive 4-side animated RGB edge lighting system with 10 live lighting modes, adjustable speed, brightness, and transparent obsidian glass core.",
            category = ThemeCategory.RGB,
            osCollection = OsCollection.GAMING_CREATIVE,
            stylePreset = ThemeStylePreset.RGB_EDGE_EXCLUSIVE,
            exclusiveBadge = "EXCLUSIVE",
            config = VolumeThemeConfig(
                backgroundOpacity = 58, blurIntensity = 76, backgroundColorHex = "#090D16",
                gradientStartHex = "#0C1220", gradientEndHex = "#090B12", useGradient = true,
                glassTransparency = 75, borderOpacity = 100, borderThicknessDp = 3, borderColorHex = "#00E5FF",
                rgbGlowOpacity = 95, sliderThicknessDp = 34, sliderShape = SliderShape.PILL,
                sliderFillHex = "#00E5FF", sliderTrackHex = "#1E293B", sliderTrackOpacity = 45,
                iconColorHex = "#FFFFFF", textColorHex = "#F8FAFC", fontStyle = ThemeFontStyle.SPACE_GROTESK,
                rgbEnabled = true, rgbMode = RgbAnimationMode.RAINBOW, rgbBrightness = 95, rgbSpeed = 12,
                rgbPrimaryHex = "#00E5FF", rgbSecondaryHex = "#FF00E5", panelShape = PanelShape.ROUNDED
            )
        ),
        VolumeTheme(
            id = "rgb_gaming",
            name = "RGB Gaming",
            description = "Esports-ready chamfered gaming HUD with dual neon spectrum wave and sharp telemetry.",
            category = ThemeCategory.GAMING,
            osCollection = OsCollection.GAMING_CREATIVE,
            stylePreset = ThemeStylePreset.RGB_EDGE_EXCLUSIVE,
            config = VolumeThemeConfig(
                backgroundOpacity = 86, blurIntensity = 35, backgroundColorHex = "#0B0E14",
                useGradient = false, borderOpacity = 95, borderThicknessDp = 2, borderColorHex = "#22C55E",
                rgbGlowOpacity = 90, sliderThicknessDp = 28, sliderShape = SliderShape.SEGMENTED,
                sliderFillHex = "#22C55E", sliderTrackHex = "#1E293B", sliderTrackOpacity = 55,
                iconColorHex = "#4ADE80", textColorHex = "#ECFDF5", fontStyle = ThemeFontStyle.JETBRAINS_MONO,
                rgbEnabled = true, rgbMode = RgbAnimationMode.RGB_WAVE, rgbBrightness = 92, rgbSpeed = 14,
                rgbPrimaryHex = "#22C55E", rgbSecondaryHex = "#00E5FF", panelShape = PanelShape.SHARP
            )
        ),
        VolumeTheme(
            id = "cyberpunk_neon",
            name = "Cyberpunk Neon",
            description = "High-voltage cybernetic HUD with electric yellow-magenta neon and brutalist grid edges.",
            category = ThemeCategory.GAMING,
            osCollection = OsCollection.GAMING_CREATIVE,
            stylePreset = ThemeStylePreset.CYBERPUNK_HUD,
            config = VolumeThemeConfig(
                backgroundOpacity = 88, blurIntensity = 20, backgroundColorHex = "#0D0A1A",
                gradientStartHex = "#1B0F30", gradientEndHex = "#0A0812", useGradient = true,
                borderOpacity = 100, borderThicknessDp = 2, borderColorHex = "#FACC15",
                rgbGlowOpacity = 88, sliderThicknessDp = 26, sliderShape = SliderShape.SQUARE,
                sliderFillHex = "#FACC15", sliderTrackHex = "#311B5E", sliderTrackOpacity = 50,
                iconColorHex = "#FF2E93", textColorHex = "#FEF08A", fontStyle = ThemeFontStyle.JETBRAINS_MONO,
                rgbEnabled = true, rgbMode = RgbAnimationMode.DUAL_COLOR, rgbBrightness = 90, rgbSpeed = 12,
                rgbPrimaryHex = "#FACC15", rgbSecondaryHex = "#FF2E93", panelShape = PanelShape.SHARP
            )
        ),
        VolumeTheme(
            id = "amoled_black",
            name = "AMOLED Black",
            description = "True #000000 zero-pixel power-saving panel with razor-thin silver hairline.",
            category = ThemeCategory.MINIMAL,
            osCollection = OsCollection.GAMING_CREATIVE,
            stylePreset = ThemeStylePreset.AMOLED_PURE,
            config = VolumeThemeConfig(
                backgroundOpacity = 100, blurIntensity = 0, backgroundColorHex = "#000000",
                useGradient = false, glassTransparency = 0, borderOpacity = 45, borderThicknessDp = 1,
                borderColorHex = "#333333", sliderThicknessDp = 30, sliderShape = SliderShape.PILL,
                sliderFillHex = "#FFFFFF", sliderTrackHex = "#1A1A1A", sliderTrackOpacity = 90,
                iconColorHex = "#FFFFFF", textColorHex = "#FFFFFF", fontStyle = ThemeFontStyle.SPACE_GROTESK,
                panelShape = PanelShape.ROUNDED
            )
        ),
        VolumeTheme(
            id = "transparent_glass",
            name = "Transparent Glass",
            description = "Ultra-sheer 24% opacity crystal shell letting your wallpaper and apps shine right through.",
            category = ThemeCategory.TRANSPARENT,
            osCollection = OsCollection.GAMING_CREATIVE,
            stylePreset = ThemeStylePreset.TRANSPARENT_GLASS,
            config = VolumeThemeConfig(
                backgroundOpacity = 24, blurIntensity = 90, backgroundColorHex = "#FFFFFF",
                useGradient = false, glassTransparency = 95, borderOpacity = 70, borderThicknessDp = 1,
                borderColorHex = "#FFFFFF", sliderThicknessDp = 36, sliderShape = SliderShape.PILL,
                sliderFillHex = "#FFFFFF", sliderTrackHex = "#FFFFFF", sliderTrackOpacity = 25,
                iconColorHex = "#FFFFFF", textColorHex = "#FFFFFF", fontStyle = ThemeFontStyle.OUTFIT,
                panelShape = PanelShape.CAPSULE, shadowIntensity = 25
            )
        ),
        VolumeTheme(
            id = "minimalist_vertical",
            name = "Minimalist Vertical",
            description = "Pencil-thin vertical slider line with zero background distraction and pure numeric readout.",
            category = ThemeCategory.MINIMAL,
            osCollection = OsCollection.GAMING_CREATIVE,
            stylePreset = ThemeStylePreset.MINIMAL_LINE,
            config = VolumeThemeConfig(
                backgroundOpacity = 65, blurIntensity = 40, backgroundColorHex = "#111318",
                useGradient = false, borderOpacity = 25, borderThicknessDp = 1, borderColorHex = "#475569",
                sliderThicknessDp = 10, sliderShape = SliderShape.PILL, sliderFillHex = "#E2E8F0",
                sliderTrackHex = "#334155", sliderTrackOpacity = 50, iconColorHex = "#CBD5E1",
                textColorHex = "#F8FAFC", fontStyle = ThemeFontStyle.JETBRAINS_MONO,
                panelShape = PanelShape.CAPSULE, panelSize = PanelSize.COMPACT
            )
        ),
        VolumeTheme(
            id = "aurora_rgb",
            name = "Aurora RGB",
            description = "Northern lights emerald-cyan-violet shimmer drifting smoothly along translucent edges.",
            category = ThemeCategory.RGB,
            osCollection = OsCollection.GAMING_CREATIVE,
            stylePreset = ThemeStylePreset.RGB_EDGE_EXCLUSIVE,
            config = VolumeThemeConfig(
                backgroundOpacity = 55, blurIntensity = 80, backgroundColorHex = "#071418",
                gradientStartHex = "#082026", gradientEndHex = "#160F29", useGradient = true,
                borderOpacity = 95, borderThicknessDp = 2, borderColorHex = "#34D399",
                rgbGlowOpacity = 85, sliderThicknessDp = 36, sliderShape = SliderShape.PILL,
                sliderFillHex = "#34D399", sliderTrackHex = "#1E293B", sliderTrackOpacity = 40,
                iconColorHex = "#A7F3D0", textColorHex = "#ECFDF5", fontStyle = ThemeFontStyle.OUTFIT,
                rgbEnabled = true, rgbMode = RgbAnimationMode.AURORA, rgbBrightness = 85, rgbSpeed = 8,
                rgbPrimaryHex = "#34D399", rgbSecondaryHex = "#818CF8", panelShape = PanelShape.ROUNDED
            )
        ),
        VolumeTheme(
            id = "neon_pulse",
            name = "Neon Pulse",
            description = "Rhythmic electric magenta-cyan edge pulse synchronized with crisp tactile ticks.",
            category = ThemeCategory.RGB,
            osCollection = OsCollection.GAMING_CREATIVE,
            stylePreset = ThemeStylePreset.RGB_EDGE_EXCLUSIVE,
            config = VolumeThemeConfig(
                backgroundOpacity = 76, blurIntensity = 60, backgroundColorHex = "#100B1C",
                useGradient = false, borderOpacity = 100, borderThicknessDp = 3, borderColorHex = "#EC4899",
                rgbGlowOpacity = 95, sliderThicknessDp = 32, sliderShape = SliderShape.PILL,
                sliderFillHex = "#EC4899", sliderTrackHex = "#2A1F3D", sliderTrackOpacity = 50,
                iconColorHex = "#FBCFE8", textColorHex = "#FDF2F8", fontStyle = ThemeFontStyle.SPACE_GROTESK,
                rgbEnabled = true, rgbMode = RgbAnimationMode.NEON_PULSE, rgbBrightness = 95, rgbSpeed = 16,
                rgbPrimaryHex = "#EC4899", rgbSecondaryHex = "#06B6D4", panelShape = PanelShape.ROUNDED
            )
        ),
        VolumeTheme(
            id = "rainbow_edge",
            name = "Rainbow Edge",
            description = "Continuous 360-degree full-spectrum rainbow rim lighting on smoked glass.",
            category = ThemeCategory.RGB,
            osCollection = OsCollection.GAMING_CREATIVE,
            stylePreset = ThemeStylePreset.RGB_EDGE_EXCLUSIVE,
            config = VolumeThemeConfig(
                backgroundOpacity = 64, blurIntensity = 70, backgroundColorHex = "#0F111A",
                useGradient = false, borderOpacity = 100, borderThicknessDp = 3, borderColorHex = "#FF0080",
                rgbGlowOpacity = 90, sliderThicknessDp = 34, sliderShape = SliderShape.PILL,
                sliderFillHex = "#38BDF8", sliderTrackHex = "#252B3B", sliderTrackOpacity = 45,
                iconColorHex = "#FFFFFF", textColorHex = "#FFFFFF", fontStyle = ThemeFontStyle.SPACE_GROTESK,
                rgbEnabled = true, rgbMode = RgbAnimationMode.SPECTRUM_FLOW, rgbBrightness = 92, rgbSpeed = 14,
                rgbPrimaryHex = "#FF0080", rgbSecondaryHex = "#00E5FF", panelShape = PanelShape.ROUNDED
            )
        ),
        VolumeTheme(
            id = "frosted_glass",
            name = "Frosted Glass",
            description = "Deep matte frost diffusion with soft ice-white border and serene slate accents.",
            category = ThemeCategory.TRANSPARENT,
            osCollection = OsCollection.GAMING_CREATIVE,
            stylePreset = ThemeStylePreset.TRANSPARENT_GLASS,
            config = VolumeThemeConfig(
                backgroundOpacity = 48, blurIntensity = 96, backgroundColorHex = "#1E293B",
                gradientStartHex = "#334155", gradientEndHex = "#0F172A", useGradient = true,
                glassTransparency = 86, borderOpacity = 65, borderThicknessDp = 1, borderColorHex = "#E2E8F0",
                sliderThicknessDp = 38, sliderShape = SliderShape.PILL, sliderFillHex = "#E2E8F0",
                sliderTrackHex = "#475569", sliderTrackOpacity = 35, iconColorHex = "#FFFFFF",
                textColorHex = "#F8FAFC", fontStyle = ThemeFontStyle.PLUS_JAKARTA,
                panelShape = PanelShape.SQUIRCLE
            )
        ),
        VolumeTheme(
            id = "gradient_flow",
            name = "Gradient Flow",
            description = "Liquid sunset-to-ocean gradient backdrop with flowing border illumination.",
            category = ThemeCategory.CREATIVE,
            osCollection = OsCollection.GAMING_CREATIVE,
            stylePreset = ThemeStylePreset.HOLOGRAPHIC_PRISM,
            config = VolumeThemeConfig(
                backgroundOpacity = 78, blurIntensity = 65, backgroundColorHex = "#1E1B4B",
                gradientStartHex = "#4C1D95", gradientEndHex = "#0E7490", useGradient = true,
                glassTransparency = 55, borderOpacity = 80, borderThicknessDp = 2, borderColorHex = "#A78BFA",
                sliderThicknessDp = 36, sliderShape = SliderShape.PILL, sliderFillHex = "#F472B6",
                sliderTrackHex = "#1E1B4B", sliderTrackOpacity = 45, iconColorHex = "#FFFFFF",
                textColorHex = "#FFFFFF", fontStyle = ThemeFontStyle.OUTFIT,
                rgbEnabled = true, rgbMode = RgbAnimationMode.GRADIENT_FLOW, rgbBrightness = 80, rgbSpeed = 9,
                rgbPrimaryHex = "#F472B6", rgbSecondaryHex = "#22D3EE", panelShape = PanelShape.ROUNDED
            )
        ),
        VolumeTheme(
            id = "holographic",
            name = "Holographic",
            description = "Iridescent foil-prism finish shifting between pearl cyan, lilac, and rose gold.",
            category = ThemeCategory.CREATIVE,
            osCollection = OsCollection.GAMING_CREATIVE,
            stylePreset = ThemeStylePreset.HOLOGRAPHIC_PRISM,
            config = VolumeThemeConfig(
                backgroundOpacity = 58, blurIntensity = 82, backgroundColorHex = "#1D1B31",
                gradientStartHex = "#3B2667", gradientEndHex = "#1E4D6B", useGradient = true,
                glassTransparency = 78, borderOpacity = 90, borderThicknessDp = 2, borderColorHex = "#F5D0FE",
                sliderThicknessDp = 38, sliderShape = SliderShape.PILL, sliderFillHex = "#F5D0FE",
                sliderTrackHex = "#312E81", sliderTrackOpacity = 40, iconColorHex = "#FFFFFF",
                textColorHex = "#FAF5FF", fontStyle = ThemeFontStyle.SPACE_GROTESK,
                rgbEnabled = true, rgbMode = RgbAnimationMode.COLOR_CYCLING, rgbBrightness = 78, rgbSpeed = 7,
                rgbPrimaryHex = "#F0ABFC", rgbSecondaryHex = "#67E8F9", panelShape = PanelShape.SQUIRCLE
            )
        ),
        VolumeTheme(
            id = "liquid_metal",
            name = "Liquid Metal",
            description = "Brushed titanium chrome gradients with mercury specular highlights and heavy drop shadow.",
            category = ThemeCategory.CREATIVE,
            osCollection = OsCollection.GAMING_CREATIVE,
            stylePreset = ThemeStylePreset.MACOS_GLASS,
            config = VolumeThemeConfig(
                backgroundOpacity = 88, blurIntensity = 50, backgroundColorHex = "#272A30",
                gradientStartHex = "#4B5563", gradientEndHex = "#111827", useGradient = true,
                glassTransparency = 45, borderOpacity = 85, borderThicknessDp = 2, borderColorHex = "#D1D5DB",
                sliderThicknessDp = 34, sliderShape = SliderShape.ROUNDED, sliderFillHex = "#E5E7EB",
                sliderTrackHex = "#1F2937", sliderTrackOpacity = 65, iconColorHex = "#F9FAFB",
                textColorHex = "#F9FAFB", fontStyle = ThemeFontStyle.SPACE_GROTESK,
                shadowIntensity = 85, panelShape = PanelShape.ROUNDED
            )
        ),
        VolumeTheme(
            id = "retro_pixel",
            name = "Retro Pixel",
            description = "8-bit arcade chunky segmented blocks with phosphor green CRT glow.",
            category = ThemeCategory.GAMING,
            osCollection = OsCollection.GAMING_CREATIVE,
            stylePreset = ThemeStylePreset.RETRO_PIXEL,
            config = VolumeThemeConfig(
                backgroundOpacity = 96, blurIntensity = 0, backgroundColorHex = "#0B160B",
                useGradient = false, glassTransparency = 0, borderOpacity = 100, borderThicknessDp = 3,
                borderColorHex = "#4ADE80", sliderThicknessDp = 28, sliderShape = SliderShape.SEGMENTED,
                sliderFillHex = "#4ADE80", sliderTrackHex = "#142914", sliderTrackOpacity = 80,
                iconColorHex = "#86EFAC", textColorHex = "#86EFAC", fontStyle = ThemeFontStyle.JETBRAINS_MONO,
                panelShape = PanelShape.SHARP, animationStyle = ThemeAnimationStyle.LINEAR
            )
        ),
        VolumeTheme(
            id = "synthwave",
            name = "Synthwave",
            description = "1980s outrun horizon neon sunset orange-to-magenta fade with laser rim.",
            category = ThemeCategory.CREATIVE,
            osCollection = OsCollection.GAMING_CREATIVE,
            stylePreset = ThemeStylePreset.SYNTHWAVE_GRID,
            config = VolumeThemeConfig(
                backgroundOpacity = 84, blurIntensity = 40, backgroundColorHex = "#180B29",
                gradientStartHex = "#3B0764", gradientEndHex = "#13072E", useGradient = true,
                borderOpacity = 95, borderThicknessDp = 2, borderColorHex = "#F43F5E",
                rgbGlowOpacity = 85, sliderThicknessDp = 32, sliderShape = SliderShape.ROUNDED,
                sliderFillHex = "#FB7185", sliderTrackHex = "#2E1065", sliderTrackOpacity = 55,
                iconColorHex = "#FDE047", textColorHex = "#FDF4FF", fontStyle = ThemeFontStyle.SPACE_GROTESK,
                rgbEnabled = true, rgbMode = RgbAnimationMode.BREATHING, rgbBrightness = 88, rgbSpeed = 9,
                rgbPrimaryHex = "#F43F5E", rgbSecondaryHex = "#FACC15", panelShape = PanelShape.ROUNDED
            )
        ),
        VolumeTheme(
            id = "dual_tone_neon",
            name = "Dual-Tone Neon",
            description = "High-contrast electric cyan and ultraviolet split edge glow for night setups.",
            category = ThemeCategory.RGB,
            osCollection = OsCollection.GAMING_CREATIVE,
            stylePreset = ThemeStylePreset.RGB_EDGE_EXCLUSIVE,
            config = VolumeThemeConfig(
                backgroundOpacity = 74, blurIntensity = 64, backgroundColorHex = "#090D18",
                gradientStartHex = "#0C1829", gradientEndHex = "#170F29", useGradient = true,
                borderOpacity = 100, borderThicknessDp = 2, borderColorHex = "#00E5FF",
                rgbGlowOpacity = 92, sliderThicknessDp = 34, sliderShape = SliderShape.PILL,
                sliderFillHex = "#00E5FF", sliderTrackHex = "#1E293B", sliderTrackOpacity = 45,
                iconColorHex = "#FFFFFF", textColorHex = "#F8FAFC", fontStyle = ThemeFontStyle.SPACE_GROTESK,
                rgbEnabled = true, rgbMode = RgbAnimationMode.DUAL_COLOR, rgbBrightness = 90, rgbSpeed = 10,
                rgbPrimaryHex = "#00E5FF", rgbSecondaryHex = "#7C4DFF", panelShape = PanelShape.ROUNDED
            )
        )
    )

    fun findById(id: String): VolumeTheme =
        allThemes.firstOrNull { it.id == id } ?: allThemes.first { it.id == "android_17_concept" }
}
