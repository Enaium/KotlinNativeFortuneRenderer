package cn.enaium.fortune.config

import cn.enaium.fortune.core.*
import cn.enaium.glm.vec3
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.readString
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }

class SceneConfigReader(private val config: SceneConfig) {

    fun loadIntoScene(scene: Scene, width: Int, height: Int) {
        config.camera?.let { camera ->
            scene.camera = Camera(
                position = vec3(camera.position[0], camera.position[1], camera.position[2]),
                target = vec3(camera.target[0], camera.target[1], camera.target[2]),
                up = vec3(camera.up[0], camera.up[1], camera.up[2]),
                fov = camera.fov,
                near = camera.near,
                far = camera.far,
                width = width,
                height = height,
            )
        }

        for ((name, material) in config.materials) {
            when (material) {
                is MaterialConfig.Lambert -> scene.createMaterial(
                    name,
                    LambertMaterial(vec3(material.albedo[0], material.albedo[1], material.albedo[2])),
                )

                is MaterialConfig.Conductor -> scene.createMaterial(
                    name,
                    ConductorMaterial(
                        vec3(material.eta[0], material.eta[1], material.eta[2]),
                        vec3(
                            material.absorptionCoefficient[0],
                            material.absorptionCoefficient[1],
                            material.absorptionCoefficient[2],
                        ),
                        vec3(material.refractionColor[0], material.refractionColor[1], material.refractionColor[2]),
                    ),
                )
            }
        }

        for (objectConfig in config.objects) {
            val sceneObject = scene.createSceneObject(
                position = vec3(objectConfig.position[0], objectConfig.position[1], objectConfig.position[2]),
                euler = vec3(objectConfig.rotation[0], objectConfig.rotation[1], objectConfig.rotation[2]),
                scale = objectConfig.scale,
            )

            objectConfig.material?.let { materialName ->
                sceneObject.material = scene.getMaterials[materialName]
            }

            for (primitiveConfig in objectConfig.primitives) {
                when (primitiveConfig) {
                    is PrimitiveConfig.Sphere -> sceneObject.createPrimitive(
                        Sphere(
                            sceneObject,
                            primitiveConfig.radius
                        )
                    )

                    is PrimitiveConfig.Triangle -> sceneObject.createPrimitive(
                        Triangle(
                            sceneObject,
                            vec3(primitiveConfig.v0[0], primitiveConfig.v0[1], primitiveConfig.v0[2]),
                            vec3(primitiveConfig.v1[0], primitiveConfig.v1[1], primitiveConfig.v1[2]),
                            vec3(primitiveConfig.v2[0], primitiveConfig.v2[1], primitiveConfig.v2[2]),
                        ),
                    )

                    is PrimitiveConfig.Disk -> sceneObject.createPrimitive(Disk(sceneObject, primitiveConfig.radius))
                }
            }
        }

        for (lightConfig in config.lights) {
            val light: Light = when (lightConfig) {
                is LightConfig.Directional -> DirectionalLight(
                    vec3(lightConfig.direction[0], lightConfig.direction[1], lightConfig.direction[2]),
                    vec3(lightConfig.radiance[0], lightConfig.radiance[1], lightConfig.radiance[2]),
                )

                is LightConfig.Point -> PointLight(
                    vec3(lightConfig.position[0], lightConfig.position[1], lightConfig.position[2]),
                    vec3(lightConfig.intensity[0], lightConfig.intensity[1], lightConfig.intensity[2]),
                    vec3(lightConfig.attenuation[0], lightConfig.attenuation[1], lightConfig.attenuation[2]),
                )

                is LightConfig.Spot -> SpotLight(
                    vec3(lightConfig.position[0], lightConfig.position[1], lightConfig.position[2]),
                    vec3(lightConfig.direction[0], lightConfig.direction[1], lightConfig.direction[2]),
                    vec3(lightConfig.intensity[0], lightConfig.intensity[1], lightConfig.intensity[2]),
                    vec3(lightConfig.attenuation[0], lightConfig.attenuation[1], lightConfig.attenuation[2]),
                    lightConfig.inner,
                    lightConfig.outer,
                )
            }
            scene.createLight(light)
        }
    }

    companion object {
        suspend fun load(filename: String): SceneConfigReader {
            val content = tryLoadFile(filename) ?: return loadDefault(filename)
            val config = json.decodeFromString<SceneConfig>(content)
            return SceneConfigReader(config)
        }

        private fun tryLoadFile(filename: String): String? {
            val paths = listOf(filename, "scenes/$filename")
            for (path in paths) {
                try {
                    return runBlocking { PlatformFile(path).readString() }
                } catch (_: Throwable) {
                }
            }
            return null
        }

        private suspend fun loadDefault(filename: String): SceneConfigReader {
            println("[SceneConfigReader] Cannot load '$filename', using built-in default scene")
            val config = json.decodeFromString<SceneConfig>(PlatformFile(filename).readString())
            return SceneConfigReader(config)
        }
    }
}
