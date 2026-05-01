package io.github.ThatZoeGirl.untitledroguelike;

import org.joml.*;
import org.joml.Math;

public class Camera {
    public Vector3f cameraPos = new Vector3f(0.0f, 0.0f, 3.0f);
    public Vector3f cameraFront = new Vector3f(0.0f, 0.0f, -1.0f);
    public Vector3f cameraUp = new Vector3f(0.0f, 1.0f, 0.0f);
    public Vector3f direction = new Vector3f();

    public float yaw = 0.0f;
    public float pitch = 0.0f;

    public float zoom = 0.0f;
    public float minZoom = zoom;
    public float maxZoom = zoom;

    public Camera() {
        this.zoom = 45.0f;
        this.minZoom = this.zoom;
        this.maxZoom = this.zoom;
    }

    public Camera(float zoom, float minZoom, float maxZoom) {
        this.zoom = zoom;
        this.minZoom = minZoom;
        this.maxZoom = maxZoom;
    }

    public Matrix4f GetViewPort() {
        return new Matrix4f().lookAt(
                this.cameraPos,
                new Vector3f(this.cameraPos).add(this.cameraFront),
                this.cameraUp
        );
    }

    public Matrix4f GetPerspectiveProjection(float aspect, float zNear, float zFar) {
        return new Matrix4f().perspective(Math.toRadians(this.zoom), aspect, zNear, zFar);
    }

    public Matrix4f GetOrtho(float width, float height, float zNear, float zFar) {
        return new Matrix4f().ortho(0.0f, width, 0.0f, height, zNear, zFar);
    }

    public void Move(float x, float y, float z) {
        // Up/Down
        if (y!=0.0f) {
            this.cameraPos.add(new Vector3f(this.cameraUp).mul(y));
        }

        // Left/Right
        if (x!=0.0f) {
            this.cameraPos.add(new Vector3f(this.cameraFront).cross(this.cameraUp).normalize().mul(x));
        }

        // Front/Back
        if (z!=0.0f) {
            this.cameraPos.add(new Vector3f(this.cameraFront).mul(z));
        }
    }

    public void Rotate(float xOffset, float yOffset) {
        this.yaw += xOffset;
        this.pitch -= yOffset;

        if(this.pitch > 89.0f) this.pitch = 89.0f;
        if(this.pitch < -89.0f) this.pitch = -89.0f;

        this.direction.x = (Math.cos(Math.toRadians(this.yaw))*Math.cos(Math.toRadians(this.pitch)));
        this.direction.y = Math.sin(Math.toRadians(this.pitch));
        this.direction.z = (Math.sin(Math.toRadians(this.yaw))*Math.cos(Math.toRadians(this.pitch)));
        this.cameraFront = new Vector3f(this.direction).normalize();
    }

    public void Zoom(float yOffset) {
        this.zoom -= yOffset;
        if (this.zoom < this.minZoom) this.zoom = this.minZoom;
        if (this.zoom > this.maxZoom) this.zoom = this.maxZoom;
    }
}
