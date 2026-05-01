package io.github.ThatZoeGirl.untitledroguelike.ui;

import io.github.ThatZoeGirl.untitledroguelike.Main;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.lwjgl.system.MemoryStack;

import java.nio.FloatBuffer;

import static org.lwjgl.opengl.GL11C.GL_FLOAT;
import static org.lwjgl.opengl.GL11C.GL_TEXTURE_2D;
import static org.lwjgl.opengl.GL11C.GL_TRIANGLE_FAN;
import static org.lwjgl.opengl.GL11C.glBindTexture;
import static org.lwjgl.opengl.GL11C.glDrawArrays;
import static org.lwjgl.opengl.GL15C.*;
import static org.lwjgl.opengl.GL15C.GL_ARRAY_BUFFER;
import static org.lwjgl.opengl.GL15C.GL_STATIC_DRAW;
import static org.lwjgl.opengl.GL15C.glBufferData;
import static org.lwjgl.opengl.GL20C.*;
import static org.lwjgl.opengl.GL30C.glBindVertexArray;
import static org.lwjgl.opengl.GL30C.glGenVertexArrays;

public class Element {
    protected String id;
    private boolean interactable;

    private Vector2f position;
    private Vector2f positionOld;
    private Vector2f dimension;
    private Vector2f dimensionOld;
    private float rotation;
    private float rotationOld;

    private boolean disabled = false;
    private boolean hovering = false;
    private boolean hoveringOld = false;
    private boolean leftClicking = false;
    private boolean leftClickingOld = false;
    private boolean rightClicking = false;
    private boolean rightClickingOld = false;

    private int activeShader;
    private int idleShader;
    private int hoverShader;
    private int leftClickShader;
    private int rightClickShader;

    private int activeTexture;
    private int idleTexture;
    private int hoverTexture;
    private int leftClickTexture;
    private int rightClickTexture;

    private UI.Anchor anchor;
    private float[] vertices;
    private int VAO, VBO;

    public Element(String id) {
        this.VAO = glGenVertexArrays();
        this.VBO = glGenBuffers();

        glBindVertexArray(this.VAO);
        glBindBuffer(GL_ARRAY_BUFFER, this.VBO);

        this.vertices = UI.unitVertices.clone();
        glBufferData(GL_ARRAY_BUFFER, this.vertices, GL_STATIC_DRAW);

        glVertexAttribPointer(0, 2, GL_FLOAT, false, 16, 0);
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(1, 2, GL_FLOAT, false, 16, 8);
        glEnableVertexAttribArray(1);

        glBindVertexArray(0);

        this.position = new Vector2f(0.0f, 0.0f);
        this.dimension = new Vector2f(0.0f, 0.0f);
        this.rotation = 0.0f;
        this.interactable = false;

        this.anchor = UI.Anchor.CENTER;

        this.id = id;
    }

    public Element setInteractable(boolean interactable) {
        this.interactable = interactable;
        return this;
    }

    public Element setPosition(float x, float y) {
        return this.setPosition(new Vector2f(x, y));
    }

    public Element setPosition(Vector2f position) {
        this.positionOld = this.position;
        this.position = position;
        return this;
    }

    public Vector2f getPosition() {
        return this.position;
    }

    public Element setDimension(float width, float height) {
        return this.setDimension(new Vector2f(width, height));
    }

    public Element setDimension(Vector2f dimension) {
        this.dimensionOld = this.dimension;
        this.dimension = dimension;
        return this;
    }

    public Vector2f getDimension() {
        return this.dimension;
    }

    public Element setRotation(float rotation) {
        this.rotationOld = this.rotation;
        this.rotation = rotation;
        return this;
    }

    public float getRotation() {
        return this.rotation;
    }

    public Element setDisabled(boolean disabled) {
        this.disabled = disabled;
        return this;
    }

    public boolean isHovering() {
        return hovering;
    }

    public boolean updateHover(float x, float y) {
        this.hoveringOld = this.hovering;
        this.hovering = doesIntersect(x, y);
        if(this.hovering && !this.hoveringOld) this.onHoverEnter();
        if(!this.hovering && this.hoveringOld) this.onHoverLeave();
        return this.hovering;
    }

    public void onHoverEnter() {
        this.useShader(UI.ElementState.HOVERING);
        this.useTexture(UI.ElementState.HOVERING);
    }

    public void onHoverLeave() {
        this.useShader(this.leftClicking ? UI.ElementState.LEFT_CLICKING : (this.rightClicking ? UI.ElementState.RIGHT_CLICKING : UI.ElementState.IDLE));
        this.useTexture(this.leftClicking ? UI.ElementState.LEFT_CLICKING : (this.rightClicking ? UI.ElementState.RIGHT_CLICKING : UI.ElementState.IDLE));
    }

    public boolean updateClick(UI.ClickType type, UI.ClickAction action, float x, float y) {
        switch (type) {
            case LEFT_CLICK -> {
                this.leftClickingOld = this.leftClicking;
                this.leftClicking = action == UI.ClickAction.CLICK_PRESS && doesIntersect(x, y);
                if(this.leftClicking && !this.leftClickingOld) this.onLeftClick();
                if(!this.leftClicking && this.leftClickingOld) this.onLeftClickRelease();
                return this.hovering;
            }
            case RIGHT_CLICK -> {
                this.rightClickingOld = this.rightClicking;
                this.rightClicking = action == UI.ClickAction.CLICK_PRESS && doesIntersect(x, y);
                if(this.rightClicking && !this.rightClickingOld) this.onRightClick();
                if(!this.rightClicking && this.rightClickingOld) this.onRightClickRelease();
                return this.hovering;
            }
            default -> {
                return false;
            }
        }
    }

    public void onLeftClick() {
        this.useShader(UI.ElementState.LEFT_CLICKING);
        this.useTexture(UI.ElementState.LEFT_CLICKING);
    }

    public void onLeftClickRelease() {
        this.useShader(this.rightClicking ? UI.ElementState.RIGHT_CLICKING : this.hovering ? UI.ElementState.HOVERING : UI.ElementState.IDLE);
        this.useTexture(this.rightClicking ? UI.ElementState.RIGHT_CLICKING : this.hovering ? UI.ElementState.HOVERING : UI.ElementState.IDLE);
    }

    public void onRightClick() {
        this.useShader(UI.ElementState.RIGHT_CLICKING);
        this.useTexture(UI.ElementState.RIGHT_CLICKING);
    }

    public void onRightClickRelease() {
        this.useShader(this.leftClicking ? UI.ElementState.LEFT_CLICKING : this.hovering ? UI.ElementState.HOVERING : UI.ElementState.IDLE);
        this.useTexture(this.leftClicking ? UI.ElementState.LEFT_CLICKING : this.hovering ? UI.ElementState.HOVERING : UI.ElementState.IDLE);
    }

    public Element setShader(UI.ElementState target, int shader) {
        switch (target) {
            case IDLE -> this.idleShader = shader;
            case HOVERING -> this.hoverShader = shader;
            case LEFT_CLICKING -> this.leftClickShader = shader;
            case RIGHT_CLICKING -> this.rightClickShader = shader;
            case ALL -> {
                this.activeShader = shader;
                this.idleShader = shader;
                this.hoverShader = shader;
                this.leftClickShader = shader;
                this.rightClickShader = shader;
            }
        }

        return this;
    }

    public Element useShader(UI.ElementState target) {
        switch (target) {
            case IDLE -> this.activeShader = this.idleShader;
            case HOVERING -> this.activeShader = this.hoverShader;
            case LEFT_CLICKING -> this.activeShader = this.leftClickShader;
            case RIGHT_CLICKING -> this.activeShader = this.rightClickShader;
        }

        return this;
    }

    public Element setTexture(UI.ElementState target, int texture) {
        switch (target) {
            case IDLE -> this.idleTexture = texture;
            case HOVERING -> this.hoverTexture = texture;
            case LEFT_CLICKING -> this.leftClickTexture = texture;
            case RIGHT_CLICKING -> this.rightClickTexture = texture;
            case ALL -> {
                this.activeTexture = texture;
                this.idleTexture = texture;
                this.hoverTexture = texture;
                this.leftClickTexture = texture;
                this.rightClickTexture = texture;
            }
        }

        return this;
    }

    public Element useTexture(UI.ElementState target) {
        switch (target) {
            case IDLE -> this.activeTexture = this.idleTexture;
            case HOVERING -> this.activeTexture = this.hoverTexture;
            case LEFT_CLICKING -> this.activeTexture = this.leftClickTexture;
            case RIGHT_CLICKING -> this.activeTexture = this.rightClickTexture;
        }

        return this;
    }

    public Element setAnchor(UI.Anchor anchor) {
        this.anchor = anchor;
        return this;
    }

    public void render() {
        glBindVertexArray(this.VAO);
        
        Matrix4f view = UI.elementCamera.GetViewPort();
        Matrix4f projection = UI.elementCamera.GetOrtho(Main.width, Main.height, 0.0f, 100.0f);
        Matrix4f model = getModel();

        glBindTexture(GL_TEXTURE_2D, this.activeTexture);
        glUseProgram(this.activeShader);
        try (MemoryStack stack = MemoryStack.stackPush()) {
            FloatBuffer buffer = model.get(stack.mallocFloat(16));
            glUniformMatrix4fv(glGetUniformLocation(this.activeShader, "model"), false, buffer);
        }
        try (MemoryStack stack = MemoryStack.stackPush()) {
            FloatBuffer buffer = view.get(stack.mallocFloat(16));
            glUniformMatrix4fv(glGetUniformLocation(this.activeShader, "view"), false, buffer);
        }
        try (MemoryStack stack = MemoryStack.stackPush()) {
            FloatBuffer buffer = projection.get(stack.mallocFloat(16));
            glUniformMatrix4fv(glGetUniformLocation(this.activeShader, "projection"), false, buffer);
        }

        glDrawArrays(GL_TRIANGLE_FAN, 0, 4);
        glBindVertexArray(0);
    }

    private Matrix4f getModel() {
        Matrix4f model = new Matrix4f();

        switch (this.anchor) {
            case TOP_LEFT -> {
                model.translate(this.dimension.x/2, -this.dimension.y/2, 0.0f);
            }
            case TOP_MIDDLE -> {
                model.translate(0.0f, -this.dimension.y/2, 0.0f);
            }
            case TOP_RIGHT -> {
                model.translate(-this.dimension.x/2, -this.dimension.y/2, 0.0f);
            }

            case MIDDLE_LEFT -> {
                model.translate(this.dimension.x/2, 0.0f, 0.0f);
            }
            case CENTER -> {
                model.translate(0.0f, 0.0f, 0.0f);
            }
            case MIDDLE_RIGHT -> {
                model.translate(-this.dimension.x/2, 0.0f, 0.0f);
            }
            case BOTTOM_LEFT -> {
                model.translate(this.dimension.x/2, this.dimension.y/2, 0.0f);
            }
            case BOTTOM_MIDDLE -> {
                model.translate(0.0f, this.dimension.y/2, 0.0f);
            }
            case BOTTOM_RIGHT -> {
                model.translate(-this.dimension.x/2, this.dimension.y/2, 0.0f);
            }
        }

        model.translate(this.position.x, this.position.y, 0.0f);
        model.rotateZ((float) Math.toRadians(this.rotation));
        model.scale(this.dimension.x, this.dimension.y, 1.0f);
        return model;
    }

    public boolean doesIntersect(float x, float y) {
        y  = Main.height-y;

        float dx = x - this.position.x;
        float dy = y - this.position.y;

        float angleRad = (float) Math.toRadians(-this.rotation);
        float localX = (float) (dx * Math.cos(angleRad) - dy * Math.sin(angleRad));
        float localY = (float) (dx * Math.sin(angleRad) + dy * Math.cos(angleRad));

        float xOffset;
        float yOffset;

        xOffset =  (this.anchor.equals(UI.Anchor.BOTTOM_LEFT) ||
                    this.anchor.equals(UI.Anchor.MIDDLE_LEFT) ||
                    this.anchor.equals(UI.Anchor.TOP_LEFT)) ? this.dimension.x/2 :
                   (this.anchor.equals(UI.Anchor.BOTTOM_MIDDLE) ||
                    this.anchor.equals(UI.Anchor.CENTER) ||
                    this.anchor.equals(UI.Anchor.TOP_MIDDLE)) ? 0.0f : -this.dimension.x/2;

        yOffset =  (this.anchor.equals(UI.Anchor.TOP_LEFT) ||
                    this.anchor.equals(UI.Anchor.TOP_MIDDLE) ||
                    this.anchor.equals(UI.Anchor.TOP_RIGHT)) ? this.dimension.y/2 :
                   (this.anchor.equals(UI.Anchor.MIDDLE_LEFT) ||
                    this.anchor.equals(UI.Anchor.CENTER) ||
                    this.anchor.equals(UI.Anchor.MIDDLE_RIGHT)) ? 0.0f : -this.dimension.y/2;

        float left = -this.dimension.x/2 + xOffset;
        float right = this.dimension.x/2 + xOffset;
        float bottom = -this.dimension.y/2 + yOffset;
        float top = this.dimension.y/2 + yOffset;

        return localX >= left && localX <= right &&
                localY >= bottom && localY <= top;
    }
}