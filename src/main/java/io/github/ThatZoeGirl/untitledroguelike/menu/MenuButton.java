package io.github.ThatZoeGirl.untitledroguelike.menu;

import io.github.ThatZoeGirl.untitledroguelike.Main;
import io.github.ThatZoeGirl.untitledroguelike.ui.Element;
import io.github.ThatZoeGirl.untitledroguelike.ui.UI;

public class MenuButton extends Element {

    public MenuButton(String id) {
        super(id);
    }

    public void onLeftClick() {
        this.useShader(UI.ElementState.LEFT_CLICKING);
        this.useTexture(UI.ElementState.LEFT_CLICKING);

        switch (this.id) {
            case "play" -> Main.mainMenu.startGame();
        }
    }
}
