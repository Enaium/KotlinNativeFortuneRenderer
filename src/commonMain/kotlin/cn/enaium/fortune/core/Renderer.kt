package cn.enaium.fortune.core

import cn.enaium.fortune.config.SceneConfigReader
import cn.enaium.fortune.math.*
import cn.enaium.glm.*
import kotlinx.coroutines.runBlocking
import kotlin.math.round

class Renderer(
    val width: Int,
    val height: Int,
    private val samplePerPixel: Int,
    private val minDepth: Int,
    private val maxDepth: Int,
    configFilename: String = "",
) {
    val pixels = ByteArray(width * height * 4)

    private val scene = Scene()

    init {
        runBlocking { SceneConfigReader.load(configFilename).loadIntoScene(scene, width, height) }
    }

    fun renderPixel(index: Int) {
        val x = index % width
        val y = index / width

        val color = sample(x, y)

        val r = round(color.x * 255.0f).toInt().coerceIn(0, 255)
        val g = round(color.y * 255.0f).toInt().coerceIn(0, 255)
        val b = round(color.z * 255.0f).toInt().coerceIn(0, 255)

        val offset = index * 4
        pixels[offset] = b.toByte()
        pixels[offset + 1] = g.toByte()
        pixels[offset + 2] = r.toByte()
        pixels[offset + 3] = 0xFF.toByte()
    }

    fun sample(x: Int, y: Int): Vec3 {
        var result = vec3(0.0f)
        for (i in 0 until samplePerPixel) {
            val px = x + random01()
            val py = y + random01()
            result += pixel(px, py) / samplePerPixel.toFloat()
        }
        return result
    }

    fun pixel(x: Float, y: Float): Vec3 {
        val camera = scene.camera ?: return vec3(0.0f)
        return radiance(camera.ray(x, y))
    }

    fun radiance(ray: Ray, depth: Int = 0): Vec3 {
        if (depth > maxDepth) {
            return vec3(0.0f)
        }

        val survivalProbability = 0.8f

        var rewardFactor = 1.0f
        if (depth >= minDepth) {
            val k = random01()

            if (k > survivalProbability) {
                return vec3(0.0f)
            }
            rewardFactor = 1.0f / survivalProbability
        }

        val intersection = Intersection()
        val sceneObject = scene.intersect(ray, intersection) ?: return vec3(0.0f)

        val material = sceneObject.material ?: return vec3(0.0f)
        var color = vec3(0.0f)

        val l2w = makeCoordinateSystem(intersection.normal)
        val w2l = l2w.transposed()
        val wo = w2l * -ray.direction

        if (!material.specular()) {
            for (light in scene.getLights) {
                val sample = light.sample(intersection.position)
                val shadowDirection = (sample.origin - intersection.position)
                val shadow = Ray(
                    origin = intersection.position,
                    direction = shadowDirection.normalized(),
                    minT = 1e-3f,
                    maxT = shadowDirection.length,
                )

                if (scene.intersect(shadow, Intersection()) != null) {
                    continue
                }

                val wi = w2l * shadow.direction
                val costTheta = intersection.normal dot shadow.direction
                val brdf = material.brdf(wo, wi)
                color += brdf * sample.radiance * max(costTheta, 0.0f)
            }
        }

        if (material.specular()) {
            val wi = vec3(-wo.x, -wo.y, wo.z)
            val brdf = material.brdf(wo, wi)
            val indirection = Ray(
                origin = intersection.position,
                direction = l2w * wi,
                minT = 1e-3f,
            )
            val li = radiance(indirection, depth + 1)
            color += brdf * li * max(0.0f, wi.z)
        } else {
            val theta = random(0.0f, PI_FLOAT * 0.5f)
            val phi = random(0.0f, 2.0f * PI_FLOAT)
            val wi = getSphericalCoordinateSystem(theta, phi)

            val brdf = material.brdf(wo, wi)
            val indirection = Ray(
                origin = intersection.position,
                direction = l2w * wi,
                minT = 1e-3f,
            )
            val li = radiance(indirection, depth + 1)
            val fx = brdf * li * cos(theta) * sin(theta)
            color += fx * PI_FLOAT * PI_FLOAT
        }

        return color * rewardFactor
    }
}
