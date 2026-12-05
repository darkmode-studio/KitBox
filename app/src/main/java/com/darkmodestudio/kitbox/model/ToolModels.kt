package com.darkmodestudio.kitbox.model

enum class ToolCategory(val title: String) {
    PDF("PDF"),
    IMAGE("Images"),
    DATA_DEV("Data & Dev"),
    UTILITIES("Utilities"),
    ANIME_STUDIO("Anime Studio")
}

enum class DetectedFileType(val label: String) {
    PDF("PDF Document"),
    IMAGE("Image"),
    CSV("CSV / Table"),
    JSON("JSON Data"),
    TEXT("Text / Code"),
    UNKNOWN("File")
}

data class ToolItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: ToolCategory,
    val route: String,
    val supportedTypes: Set<DetectedFileType>
)

object ToolCatalog {
    val allTools: List<ToolItem> = listOf(
        ToolItem(
            id = "pdf_tools",
            title = "PDF Studio",
            subtitle = "Merge, split, compress & convert",
            category = ToolCategory.PDF,
            route = "pdf",
            supportedTypes = setOf(DetectedFileType.PDF, DetectedFileType.IMAGE)
        ),
        ToolItem(
            id = "image_tools",
            title = "Image Lab",
            subtitle = "Resize, convert, compress & strip EXIF",
            category = ToolCategory.IMAGE,
            route = "image",
            supportedTypes = setOf(DetectedFileType.IMAGE)
        ),
        ToolItem(
            id = "data_dev",
            title = "Data & Dev",
            subtitle = "CSV/JSON, Base64, Hash & Regex",
            category = ToolCategory.DATA_DEV,
            route = "data_dev",
            supportedTypes = setOf(DetectedFileType.CSV, DetectedFileType.JSON, DetectedFileType.TEXT)
        ),
        ToolItem(
            id = "utilities",
            title = "Everyday Utilities",
            subtitle = "QR codes, Invoice PDF, Color & Ratio",
            category = ToolCategory.UTILITIES,
            route = "utilities",
            supportedTypes = setOf(DetectedFileType.TEXT)
        ),
        ToolItem(
            id = "anime_studio",
            title = "Anime.js Studio",
            subtitle = "Kinetic text, SVG draw & animated charts",
            category = ToolCategory.ANIME_STUDIO,
            route = "anime_studio",
            supportedTypes = setOf(DetectedFileType.CSV, DetectedFileType.TEXT)
        )
    )
}
