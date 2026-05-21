package io.github.ThatZoeGirl.untitledroguelike.ui;

public interface IUiInteractable {
    boolean disabled = false;
    boolean isHovering = false;
    boolean isLeftClicking = false;
    boolean isRightClicking = false;
    boolean isMiddleClicking = false;

    IUiInteractable SetDisabled(boolean disabled);
    boolean GetDisabled();

    IUiInteractable onHoverEnter();
    IUiInteractable onHoverLeave();
    boolean GetHovering();
    boolean GetHovering(double x, double y);

    IUiInteractable onLeftClick();
    IUiInteractable onLeftRelease();
    boolean GetLeftClick();
    boolean GetLeftClick(boolean clicking);

    IUiInteractable onRightClick();
    IUiInteractable onRightRelease();
    boolean GetRightClick();
    boolean GetRightClick(boolean clicking);

    IUiInteractable onMiddleClick();
    IUiInteractable onMiddleRelease();
    boolean GetMiddleClick();
    boolean GetMiddleClick(boolean clicking);

    IUiInteractable UpdateInput();
}
