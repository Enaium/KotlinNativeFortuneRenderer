package cn.enaium.fortune.core

import cn.enaium.fortune.math.Intersection
import cn.enaium.fortune.math.Ray
import cn.enaium.fortune.math.times
import cn.enaium.fortune.math.toVec3
import cn.enaium.glm.dot
import cn.enaium.glm.normalized
import cn.enaium.glm.vec4
import kotlin.math.sqrt

class Sphere(sceneObject: SceneObject, private val radius: Float) : Primitive(sceneObject) {

    override fun intersect(ray: Ray, intersection: Intersection): Boolean {
        val r = sceneObject.world2object * ray

        val a = r.direction dot r.direction
        val b = 2.0f * (r.direction dot r.origin)
        val c = (r.origin dot r.origin) - radius * radius

        val delta = b * b - 4.0f * a * c
        if (delta < 0.0f) {
            return false
        }

        val sqrtDelta = sqrt(delta)
        val t1 = (-b - sqrtDelta) / (2.0f * a)
        val t2 = (-b + sqrtDelta) / (2.0f * a)

        if (t2 < r.minT) {
            return false
        }

        if (t1 > r.maxT) {
            return false
        }

        var t = t1
        if (t < r.minT) {
            t = t2
            if (t > r.maxT) {
                return false
            }
        }

        val position = r.origin + r.direction * t
        val normal = position.normalized()

        intersection.position = (sceneObject.object2world * vec4(position.x, position.y, position.z, 1.0f)).toVec3()
        intersection.normal = (sceneObject.object2world * vec4(normal.x, normal.y, normal.z, 0.0f)).toVec3().normalized()
        intersection.t = t

        return true
    }
}
