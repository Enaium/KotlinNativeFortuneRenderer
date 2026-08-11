package cn.enaium.fortune.math

import cn.enaium.glm.Mat4
import cn.enaium.glm.Vec3
import cn.enaium.glm.vec4

data class Ray(
    val origin: Vec3,
    val direction: Vec3,
    val minT: Float = 0.0f,
    val maxT: Float = Float.MAX_VALUE,
)

class Intersection {
    var position: Vec3 = vec4(0f, 0f, 0f, 0f).toVec3()
    var normal: Vec3 = vec4(0f, 0f, 0f, 0f).toVec3()
    var t: Float = Float.MAX_VALUE
}

operator fun Mat4.times(ray: Ray): Ray {
    val origin4 = this * vec4(ray.origin.x, ray.origin.y, ray.origin.z, 1.0f)
    val direction4 = this * vec4(ray.direction.x, ray.direction.y, ray.direction.z, 0.0f)
    return Ray(
        origin = origin4.toVec3(),
        direction = direction4.toVec3(),
        minT = ray.minT,
        maxT = ray.maxT,
    )
}
