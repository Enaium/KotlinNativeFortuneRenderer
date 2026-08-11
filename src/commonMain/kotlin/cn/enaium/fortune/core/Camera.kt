package cn.enaium.fortune.core

import cn.enaium.fortune.math.Ray
import cn.enaium.fortune.math.toVec3
import cn.enaium.glm.Mat4
import cn.enaium.glm.Vec3
import cn.enaium.glm.cos
import cn.enaium.glm.inversed
import cn.enaium.glm.lookAtLH
import cn.enaium.glm.mat4
import cn.enaium.glm.normalized
import cn.enaium.glm.radians
import cn.enaium.glm.sin
import cn.enaium.glm.vec4

class Camera(
    val position: Vec3,
    target: Vec3,
    up: Vec3,
    fov: Float,
    near: Float,
    far: Float,
    width: Int,
    height: Int,
) {
    val combinedMatrix: Mat4
    val inverseCombinedMatrix: Mat4

    init {
        val viewMatrix = lookAtLH(position, target, up)

        // glm::perspectiveFovLH_ZO(fovRadians, width, height, near, far)
        val rad = radians(fov)
        val h = cos(0.5f * rad) / sin(0.5f * rad)
        val w = h * height.toFloat() / width.toFloat()

        val projectionMatrix = mat4(
            vec4(w, 0.0f, 0.0f, 0.0f),
            vec4(0.0f, h, 0.0f, 0.0f),
            vec4(0.0f, 0.0f, far / (far - near), 1.0f),
            vec4(0.0f, 0.0f, -(far * near) / (far - near), 0.0f),
        )

        val viewportMatrix = mat4(
            vec4(width / 2.0f, 0.0f, 0.0f, 0.0f),
            vec4(0.0f, -height / 2.0f, 0.0f, 0.0f),
            vec4(0.0f, 0.0f, 1.0f, 0.0f),
            vec4(width / 2.0f, height / 2.0f, 0.0f, 1.0f),
        )

        combinedMatrix = viewportMatrix * projectionMatrix * viewMatrix
        inverseCombinedMatrix = combinedMatrix.inversed()
    }

    fun ray(x: Float, y: Float): Ray {
        val pos = vec4(x, y, 0.0f, 1.0f)
        var worldPosition = inverseCombinedMatrix * pos
        worldPosition /= worldPosition.w

        return Ray(
            origin = position,
            direction = (worldPosition.toVec3() - position).normalized(),
        )
    }
}
