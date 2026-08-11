package cn.enaium.fortune.core

import cn.enaium.fortune.math.Intersection
import cn.enaium.fortune.math.Ray
import cn.enaium.glm.Vec3

class Scene {

    var camera: Camera? = null

    private val sceneObjects = mutableListOf<SceneObject>()
    private val lights = mutableListOf<Light>()
    private val materials = mutableMapOf<String, Material>()

    fun createSceneObject(position: Vec3, euler: Vec3, scale: Float): SceneObject {
        val sceneObject = SceneObject.create(position, euler, scale)
        sceneObjects.add(sceneObject)
        return sceneObject
    }

    fun <T : Light> createLight(light: T): T {
        lights.add(light)
        return light
    }

    val getLights: List<Light> get() = lights

    val getMaterials: Map<String, Material> get() = materials

    fun intersect(ray: Ray, intersection: Intersection): SceneObject? {
        var current = ray
        var hit: SceneObject? = null
        for (sceneObject in sceneObjects) {
            if (sceneObject.intersect(current, intersection)) {
                current = current.copy(maxT = intersection.t)
                hit = sceneObject
            }
        }
        return hit
    }

    fun <T : Material> createMaterial(name: String, material: T): T {
        materials[name] = material
        return material
    }
}
