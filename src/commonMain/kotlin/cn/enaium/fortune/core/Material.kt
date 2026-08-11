package cn.enaium.fortune.core

import cn.enaium.fortune.math.INV_PI
import cn.enaium.glm.Vec3
import cn.enaium.glm.max
import cn.enaium.glm.vec3
import kotlin.math.abs

abstract class Material {
    abstract fun brdf(wo: Vec3, wi: Vec3): Vec3

    open fun specular(): Boolean = false
}

class LambertMaterial(private val albedo: Vec3) : Material() {
    override fun brdf(wo: Vec3, wi: Vec3): Vec3 = albedo * INV_PI
}

class ConductorMaterial(
    private val eta: Vec3,
    private val absorptionCoefficient: Vec3,
    private val refractionColor: Vec3,
) : Material() {
    override fun specular(): Boolean = true

    override fun brdf(wo: Vec3, wi: Vec3): Vec3 {
        if (!(abs(wo.x + wi.x) < 1e-4f) && abs(wo.y + wi.y) < 1e-4f && abs(wo.z + wi.z) < 1e-4f) {
            return vec3(0.0f)
        }

        val cosTheta = max(0.0f, wi.z)

        val k = absorptionCoefficient
        val r1 = ((eta * eta + k * k) * cosTheta * cosTheta - eta * 2.0f * cosTheta + vec3(1.0f)) /
            ((eta * eta + k * k) * cosTheta * cosTheta + eta * 2.0f * cosTheta + vec3(1.0f))

        val r2 = (eta * eta + k * k - eta * 2.0f * cosTheta + vec3(cosTheta * cosTheta)) /
            (eta * eta + k * k + eta * 2.0f * cosTheta + vec3(cosTheta * cosTheta))

        val fr = (r1 + r2) * 0.5f
        return fr * refractionColor / max(abs(cosTheta), 1e-4f)
    }
}
