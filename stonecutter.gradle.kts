plugins {
    id("dev.kikugie.stonecutter")
}

stonecutter active "26.4.1-fabric"

stonecutter parameters {
    val loader = current.project.substringAfterLast('-')

    properties {
        tags(current.version, loader)
    }

    constants {
        match(loader, "fabric", "neoforge", "forge")
    }

    // Classes Mojang only renamed. The sources use the newest name; older nodes get theirs here
    // instead of an //? if at every use. Each spec covers import paths and mixin descriptors alike.
    replacements {
        regex(current.parsed < "26.1") {
            replace("(?<![./\\w])GuiGraphicsExtractor\\b", "GuiGraphics", "(?<![./\\w])GuiGraphics\\b", "GuiGraphicsExtractor")
        }
        regex(current.parsed < "26.1") {
            replace("gui([./])GuiGraphicsExtractor\\b", "gui$1GuiGraphics", "gui([./])GuiGraphics\\b", "gui$1GuiGraphicsExtractor")
        }
        regex(current.parsed < "1.21.11") {
            replace("\\bIdentifier\\b", "ResourceLocation", "\\bResourceLocation\\b", "Identifier")
        }
        // Components were constructed directly before 1.19
        regex(current.parsed < "1.19") {
            replace("\\bComponent\\.translatable\\(", "new net.minecraft.network.chat.TranslatableComponent(", "\\bnew net\\.minecraft\\.network\\.chat\\.TranslatableComponent\\(", "Component.translatable(")
        }
    }
}
