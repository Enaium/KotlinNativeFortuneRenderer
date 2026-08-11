package cn.enaium.fortune.core

import cn.enaium.glm.Vec3
import cn.enaium.glm.clamp
import cn.enaium.glm.dot
import cn.enaium.glm.length
import cn.enaium.glm.normalized
import kotlin.math.cos

data class LightSample(val radiance: Vec3, val origin: Vec3)

abstract class Light {
    abstract fun sample(position: Vec3): LightSample
}

class DirectionalLight(direction: Vec3, private val radiance: Vec3) : Light() {
    private val direction: Vec3 = direction.normalized()

    override fun sample(position: Vec3): LightSample {
        return LightSample(radiance = radiance, origin = position - direction * 100000.0f)
    }
}

class PointLight(
    private val position: Vec3,
    private val intensity: Vec3,
    private val attenuation: Vec3,
) : Light() {
    override fun sample(position: Vec3): LightSample {
        val r = (position - this.position).length
        val attenuation = 1.0f / (this.attenuation.z + this.attenuation.y * r + this.attenuation.x * r * r)
        return LightSample(radiance = intensity * attenuation, origin = this.position)
    }
}

class SpotLight(
    private val position: Vec3,
    private val direction: Vec3,
    private val intensity: Vec3,
    private val attenuation: Vec3,
    inner: Float,
    outer: Float,
) : Light() {
    private val inner: Float = cos(inner)
    private val outer: Float = cos(outer)

    override fun sample(position: Vec3): LightSample {
        val r = (position - this.position).length
        val k1 = 1.0f / (attenuation.z + attenuation.y * r + attenuation.x * r * r)
        val l = (position - this.position).normalized()
        val costTheta = l dot this.direction
        val k2 = (costTheta - outer) / (inner - outer)
        return LightSample(radiance = intensity * k1 * clamp(k2, 0.0f, 1.0f), origin = this.position)
    }
}
