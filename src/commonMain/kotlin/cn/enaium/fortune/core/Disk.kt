package cn.enaium.fortune.core

import cn.enaium.fortune.math.Intersection
import cn.enaium.fortune.math.Ray
import cn.enaium.fortune.math.times
import cn.enaium.fortune.math.toVec3
import cn.enaium.glm.dot
import cn.enaium.glm.normalized
import cn.enaium.glm.vec4
import kotlin.math.abs

class Disk(sceneObject: SceneObject, private val radius: Float) : Primitive(sceneObject) {

    override fun intersect(ray: Ray, intersection: Intersection): Boolean {
        val r = sceneObject.world2object * ray

        if (abs(r.direction.z) < 1e-6f) {
            return false
        }

        val t = -r.origin.z / r.direction.z

        if (t < r.minT || t > r.maxT) {
            return false
        }

        val position = r.origin + r.direction * t

        if ((position dot position) > radius * radius) {
            return false
        }

        intersection.position = (sceneObject.object2world * vec4(position.x, position.y, position.z, 1.0f)).toVec3()
        intersection.normal = (sceneObject.object2world * vec4(0.0f, 0.0f, 1.0f, 0.0f)).toVec3().normalized()
        intersection.t = t

        return true
    }
}
