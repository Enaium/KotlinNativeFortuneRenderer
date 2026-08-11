package cn.enaium.fortune.core

import cn.enaium.fortune.math.Intersection
import cn.enaium.fortune.math.Ray
import cn.enaium.fortune.math.toVec3
import cn.enaium.glm.Vec3
import cn.enaium.glm.cross
import cn.enaium.glm.dot
import cn.enaium.glm.normalized
import cn.enaium.glm.vec4
import kotlin.math.abs

class Triangle(
    sceneObject: SceneObject,
    vertex0: Vec3,
    vertex1: Vec3,
    vertex2: Vec3,
) : Primitive(sceneObject) {

    private val vertices: Array<Vec3>
    private val normal: Vec3

    init {
        val worldMatrix = sceneObject.object2world
        vertices = arrayOf(
            (worldMatrix * vec4(vertex0.x, vertex0.y, vertex0.z, 1.0f)).toVec3(),
            (worldMatrix * vec4(vertex1.x, vertex1.y, vertex1.z, 1.0f)).toVec3(),
            (worldMatrix * vec4(vertex2.x, vertex2.y, vertex2.z, 1.0f)).toVec3(),
        )

        val edge1 = vertices[1] - vertices[0]
        val edge2 = vertices[2] - vertices[0]
        normal = (edge1 cross edge2).normalized()
    }

    override fun intersect(ray: Ray, intersection: Intersection): Boolean {
        val position0 = vertices[0]
        val position1 = vertices[1]
        val position2 = vertices[2]

        val e1 = position1 - position0
        val e2 = position2 - position0
        val s = ray.origin - position0

        val s1 = ray.direction cross e2
        val s2 = s cross e1

        val delta = s1 dot e1
        if (abs(delta) < 1e-6f) {
            return false
        }

        val inverseDelta = 1.0f / delta

        val b1 = (s1 dot s) * inverseDelta
        val b2 = (s2 dot ray.direction) * inverseDelta
        val t = (s2 dot e2) * inverseDelta

        if (t < ray.minT || t > ray.maxT) {
            return false
        }

        val b0 = 1.0f - b1 - b2

        if (b1 < 0.0f || b2 < 0.0f || b0 < 0.0f) {
            return false
        }

        intersection.position = ray.origin + ray.direction * t
        intersection.normal = normal
        intersection.t = t

        return true
    }
}
