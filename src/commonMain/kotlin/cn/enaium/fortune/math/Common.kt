package cn.enaium.fortune.math

import cn.enaium.glm.Mat3
import cn.enaium.glm.Mat4
import cn.enaium.glm.Vec3
import cn.enaium.glm.Vec4
import cn.enaium.glm.cross
import cn.enaium.glm.cos
import cn.enaium.glm.dot
import cn.enaium.glm.mat3
import cn.enaium.glm.mat4
import cn.enaium.glm.normalized
import cn.enaium.glm.rotatedX
import cn.enaium.glm.rotatedY
import cn.enaium.glm.rotatedZ
import cn.enaium.glm.scaled
import cn.enaium.glm.sin
import cn.enaium.glm.translated
import cn.enaium.glm.vec3
import cn.enaium.glm.vec4
import kotlin.math.PI
import kotlin.random.Random

val PI_FLOAT: Float = PI.toFloat()
val INV_PI: Float = 1.0f / PI_FLOAT

private val random = Random.Default

fun makeTranslation(translation: Vec3): Mat4 = mat4().translated(translation)

fun makeRotation(euler: Vec3): Mat4 =
    mat4().rotatedZ(euler.z).rotatedY(euler.y).rotatedX(euler.x)

fun makeScale(scale: Float): Mat4 = mat4().scaled(scale, scale, scale)

fun makeWorldTransform(position: Vec3, rotation: Vec3, scale: Float): Mat4 =
    makeTranslation(position) * makeRotation(rotation) * makeScale(scale)

fun makeCoordinateSystem(w: Vec3): Mat3 {
    var u = vec3(1.0f, 0.0f, 0.0f)
    if ((w dot u) > 0.99f) {
        u = vec3(0.0f, 1.0f, 0.0f)
    }

    var v = w cross u
    u = v cross w

    u = u.normalized()
    v = v.normalized()

    return mat3(u, v, w)
}

fun random01(): Float = random.nextFloat()

fun random(a: Float, b: Float): Float = a + (b - a) * random01()

fun getSphericalCoordinateSystem(theta: Float, phi: Float): Vec3 = vec3(
    sin(theta) * cos(phi),
    sin(theta) * sin(phi),
    cos(theta),
)

fun Vec4.toVec3(): Vec3 = vec3(x, y, z)
