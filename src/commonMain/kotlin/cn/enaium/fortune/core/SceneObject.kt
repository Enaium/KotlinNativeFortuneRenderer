package cn.enaium.fortune.core

import cn.enaium.fortune.math.Intersection
import cn.enaium.fortune.math.Ray
import cn.enaium.fortune.math.makeWorldTransform
import cn.enaium.glm.Mat4
import cn.enaium.glm.Vec3
import cn.enaium.glm.inversed
import cn.enaium.glm.radians

class SceneObject(position: Vec3, euler: Vec3, scale: Float) {

    val object2world: Mat4 = makeWorldTransform(position, euler, scale)
    val world2object: Mat4 = object2world.inversed()

    private val primitives = mutableListOf<Primitive>()

    var material: Material? = null

    fun createPrimitive(primitive: Primitive) {
        primitives.add(primitive)
    }

    fun intersect(ray: Ray, intersection: Intersection): Boolean {
        var current = ray
        var hit = false
        for (primitive in primitives) {
            if (primitive.intersect(current, intersection)) {
                current = current.copy(maxT = intersection.t)
                hit = true
            }
        }
        return hit
    }

    companion object {
        fun create(position: Vec3, euler: Vec3, scale: Float): SceneObject {
            return SceneObject(position, euler.radians(), scale)
        }
    }
}
