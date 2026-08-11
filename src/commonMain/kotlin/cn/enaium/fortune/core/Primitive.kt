package cn.enaium.fortune.core

import cn.enaium.fortune.math.Intersection
import cn.enaium.fortune.math.Ray

abstract class Primitive(protected val sceneObject: SceneObject) {
    abstract fun intersect(ray: Ray, intersection: Intersection): Boolean
}
