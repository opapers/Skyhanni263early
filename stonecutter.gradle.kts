plugins {
    alias(libs.plugins.loom) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.detekt) apply false
    id("dev.kikugie.stonecutter")
}

val projectVersion = providers.fileContents(layout.projectDirectory.file("buildSrc/PROJECT_VERSION")).asText.map(String::trim)

allprojects {
    group = "at.hannibal2.skyhanni"

    /**
     * The version of the project.
     * Stable version
     * Beta version
     * Bugfix version
     */
    version = projectVersion.get()

    repositories {
        mavenCentral()
        mavenLocal()

        // Fabric
        exclusiveContent {
            forRepository {
                maven("https://maven.fabricmc.net")
            }
            filter {
                includeGroupAndSubgroups("net.fabricmc")
            }
        }

        // Mixin
        exclusiveContent {
            forRepository {
                maven("https://repo.spongepowered.org/repository/maven-public")
            }
            filter {
                includeGroup("org.spongepowered")
            }
        }

        // DevAuth
        exclusiveContent {
            forRepository {
                maven("https://pkgs.dev.azure.com/djtheredstoner/DevAuth/_packaging/public/maven/v1")
            }
            filter {
                includeGroup("me.djtheredstoner")
            }
        }

        // libautoupdate
        exclusiveContent {
            forRepository {
                maven("https://repo.nea.moe/releases")
            }
            filter {
                includeGroup("moe.nea")
            }
        }

        // MoulConfig and a few Detekt rules
        exclusiveContent {
            forRepositories(
                repositories.mavenLocal(),
                repositories.maven("https://maven.notenoughupdates.org/releases"),
            )
            filter {
                includeGroupAndSubgroups("org.notenoughupdates")
            }
        }

        // Hypixel Mod API
        exclusiveContent {
            forRepository {
                maven("https://repo.hypixel.net/repository/Hypixel")
            }
            filter {
                includeGroup("net.hypixel")
            }
        }

        // Modrinth
        exclusiveContent {
            forRepository {
                maven("https://api.modrinth.com/maven")
            }
            filter {
                includeGroup("maven.modrinth")
            }
        }

        // REI for compat plugin
        exclusiveContent {
            forRepository {
                maven("https://maven.shedaniel.me")
            }
            filter {
                includeGroup("dev.architectury")
                includeGroupAndSubgroups("me.shedaniel")
            }
        }

        exclusiveContent {
            forRepositories(
                repositories.maven("https://maven.azureaaron.net/releases"),
            )
            filter {
                includeGroupAndSubgroups("net.azureaaron")
            }
        }
    }
}

stonecutter active "26.2"

stonecutter handlers {
    configure("fsh", "vsh") {
        commenter = line("//")
    }
}

stonecutter parameters {
    replacements {
        string(current.parsed >= "26.3") {
            // 26.3 moved the public rendering API from com.mojang.blaze3d to com.mojang.renderpearl.
            // Classes that share a prefix with another entry in the same package (GpuBufferSlice, GpuTextureView,
            // VertexFormatElement, RenderPipeline$Snippet) are covered by that entry.
            val renderpearlMoves = mapOf(
                "com.mojang.blaze3d.GpuFormat" to "com.mojang.renderpearl.api.GpuFormat",
                "com.mojang.blaze3d.IndexType" to "com.mojang.renderpearl.api.pipeline.IndexType",
                "com.mojang.blaze3d.PrimitiveTopology" to "com.mojang.renderpearl.api.pipeline.PrimitiveTopology",
                "com.mojang.blaze3d.buffers.GpuBuffer" to "com.mojang.renderpearl.api.buffers.GpuBuffer",
                "com.mojang.blaze3d.pipeline.BindGroupLayout" to "com.mojang.renderpearl.api.pipeline.BindGroupLayout",
                "com.mojang.blaze3d.pipeline.BlendFunction" to "com.mojang.renderpearl.api.pipeline.BlendFunction",
                "com.mojang.blaze3d.pipeline.ColorTargetState" to "com.mojang.renderpearl.api.pipeline.ColorTargetState",
                "com.mojang.blaze3d.pipeline.DepthStencilState" to "com.mojang.renderpearl.api.pipeline.DepthStencilState",
                "com.mojang.blaze3d.pipeline.RenderPipeline" to "com.mojang.renderpearl.api.pipeline.RenderPipeline",
                "com.mojang.blaze3d.platform.CompareOp" to "com.mojang.renderpearl.api.pipeline.CompareOp",
                "com.mojang.blaze3d.shaders.UniformType" to "com.mojang.renderpearl.api.pipeline.UniformType",
                "com.mojang.blaze3d.systems.CommandEncoder" to "com.mojang.renderpearl.api.commands.CommandEncoder",
                "com.mojang.blaze3d.systems.GpuDevice" to "com.mojang.renderpearl.api.device.GpuDevice",
                "com.mojang.blaze3d.systems.RenderPass" to "com.mojang.renderpearl.api.commands.RenderPass",
                "com.mojang.blaze3d.textures.FilterMode" to "com.mojang.renderpearl.api.textures.FilterMode",
                "com.mojang.blaze3d.textures.GpuSampler" to "com.mojang.renderpearl.api.textures.GpuSampler",
                "com.mojang.blaze3d.textures.GpuTexture" to "com.mojang.renderpearl.api.textures.GpuTexture",
                "com.mojang.blaze3d.vertex.VertexFormat" to "com.mojang.renderpearl.api.vertex.VertexFormat",
            )
            renderpearlMoves.forEach { (old, new) ->
                replace(old, new)
                // Descriptors in mixin targets and the classtweaker
                replace(old.replace('.', '/'), new.replace('.', '/'))
            }

            // EnderMan was renamed to Enderman. Kotlin keeps using the old name through an import alias;
            // MixinEnderMan.java uses a wildcard import and a version comment instead.
            replace(
                "import net.minecraft.world.entity.monster.EnderMan",
                "import net.minecraft.world.entity.monster.Enderman as EnderMan",
            )
        }
        string(current.parsed < "26.2") {
            replace("net.minecraft.world.entity.monster.cubemob.MagmaCube", "net.minecraft.world.entity.monster.MagmaCube")
            replace("net.minecraft.world.entity.monster.cubemob.Slime", "net.minecraft.world.entity.monster.Slime")

            val dyeColors = mapOf(
                "black" to "BLACK",
                "blue" to "BLUE",
                "brown" to "BROWN",
                "cyan" to "CYAN",
                "gray" to "GRAY",
                "green" to "GREEN",
                "lightBlue" to "LIGHT_BLUE",
                "lightGray" to "LIGHT_GRAY",
                "lime" to "LIME",
                "magenta" to "MAGENTA",
                "orange" to "ORANGE",
                "pink" to "PINK",
                "purple" to "PURPLE",
                "red" to "RED",
                "white" to "WHITE",
                "yellow" to "YELLOW",
            )
            dyeColors.forEach { (lower, upper) ->
                replace("DYE.$lower()", "${upper}_DYE")
                replace("WOOL.$lower()", "${upper}_WOOL")
                replace("STAINED_GLASS.$lower()", "${upper}_STAINED_GLASS")
                replace("STAINED_GLASS_PANE.$lower()", "${upper}_STAINED_GLASS_PANE")
                replace("DYED_TERRACOTTA.$lower()", "${upper}_TERRACOTTA")
            }
        }
    }
}
