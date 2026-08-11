package cn.enaium.fortune.config

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SceneConfig(
    val camera: CameraConfig? = null,
    val objects: List<SceneObjectConfig> = emptyList(),
    val materials: Map<String, MaterialConfig> = emptyMap(),
    val lights: List<LightConfig> = emptyList(),
)

@Serializable
data class CameraConfig(
    val position: List<Float>,
    val target: List<Float>,
    val up: List<Float>,
    val fov: Float,
    val near: Float,
    val far: Float,
)

@Serializable
data class SceneObjectConfig(
    val name: String? = null,
    val material: String? = null,
    val position: List<Float>,
    val rotation: List<Float>,
    val scale: Float,
    val primitives: List<PrimitiveConfig>,
)

@Serializable
sealed class PrimitiveConfig {
    @Serializable
    @SerialName("sphere")
    data class Sphere(val radius: Float) : PrimitiveConfig()

    @Serializable
    @SerialName("triangle")
    data class Triangle(
        val v0: List<Float>,
        val v1: List<Float>,
        val v2: List<Float>,
    ) : PrimitiveConfig()

    @Serializable
    @SerialName("disk")
    data class Disk(val radius: Float) : PrimitiveConfig()
}

@Serializable
sealed class MaterialConfig {
    @Serializable
    @SerialName("lambert")
    data class Lambert(val albedo: List<Float>) : MaterialConfig()

    @Serializable
    @SerialName("conductor")
    data class Conductor(
        val eta: List<Float>,
        @SerialName("absorption_coefficient") val absorptionCoefficient: List<Float>,
        @SerialName("refraction_color") val refractionColor: List<Float>,
    ) : MaterialConfig()
}

@Serializable
sealed class LightConfig {
    @Serializable
    @SerialName("directional")
    data class Directional(
        val direction: List<Float>,
        val radiance: List<Float>,
    ) : LightConfig()

    @Serializable
    @SerialName("point")
    data class Point(
        val position: List<Float>,
        val intensity: List<Float>,
        val attenuation: List<Float>,
    ) : LightConfig()

    @Serializable
    @SerialName("spot")
    data class Spot(
        val position: List<Float>,
        val direction: List<Float>,
        val intensity: List<Float>,
        val attenuation: List<Float>,
        val inner: Float,
        val outer: Float,
    ) : LightConfig()
}
