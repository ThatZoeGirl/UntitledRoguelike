package io.github.ThatZoeGirl.untitledroguelike.ui;

import io.github.ThatZoeGirl.untitledroguelike.Camera;

public class UI {
    static public Camera elementCamera;

    static public float[] unitVertices = {
            -0.5f, -0.5f, 0.0f, 1.0f,
            0.5f, -0.5f, 1.0f, 1.0f,
            0.5f, 0.5f, 1.0f, 0.0f,
            -0.5f, 0.5f, 0.0f, 0.0f,
    };

    public enum ElementComposition {
        ELEMENT,
        VERTEX
    }

    public enum ClickType {
        LEFT_CLICK,
        RIGHT_CLICK,
    }

    public enum ClickAction {
        CLICK_PRESS,
        CLICK_RELEASE
    }

    public enum ElementState {
        ALL,
        IDLE,
        HOVERING,
        LEFT_CLICKING,
        RIGHT_CLICKING
    }

    public enum Anchor {
        TOP_LEFT,
        TOP_MIDDLE,
        TOP_RIGHT,
        MIDDLE_LEFT,
        CENTER,
        MIDDLE_RIGHT,
        BOTTOM_LEFT,
        BOTTOM_MIDDLE,
        BOTTOM_RIGHT
    }
}
