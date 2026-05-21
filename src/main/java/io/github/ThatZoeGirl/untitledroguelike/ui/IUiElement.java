package io.github.ThatZoeGirl.untitledroguelike.ui;

import org.joml.Vector2f;
import org.joml.Vector3f;

public interface IUiElement {
    float posX = 0;
    float posY = 0;
    float posZ = 0;

    UI.Anchor anchor = UI.Anchor.CENTER;

    float scaleX = 1;
    float scaleY = 1;
    float scaleZ = 1;

    float rotation = 0;

    boolean visible = true;

    IUiElement SetPosition(float x, float y, float z);
    IUiElement SetPosition(Vector3f xyz);
    IUiElement SetPosition(float x, float y);
    IUiElement SetPosition(Vector2f xy);
    Vector3f GetPosition();
    float GetPositionX();
    float GetPositionY();
    float GetPositionZ();

    IUiElement SetAnchor(UI.Anchor anchor);
    UI.Anchor GetAnchor();

    IUiElement SetScale(float x, float y, float z);
    IUiElement SetScale(Vector3f xyz);
    IUiElement SetScale(float x, float y);
    IUiElement SetScale(Vector2f xy);
    Vector3f GetScale();
    float GetScaleX();
    float GetScaleY();
    float GetScaleZ();

    IUiElement SetRotation(float z);
    float GetRotation();

    IUiElement SetVisible(boolean vis);
    boolean GetVisible();
}
