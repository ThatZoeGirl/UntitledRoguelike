package io.github.ThatZoeGirl.untitledroguelike.ui;

import io.github.ThatZoeGirl.untitledroguelike.Shader;
import io.github.ThatZoeGirl.untitledroguelike.Texture;

import java.util.Hashtable;

public interface IUiSprite {
    Hashtable<String, Texture> textures = new Hashtable<String, Texture>();
    String activeTexture = "";
    Shader shader = new Shader();

    IUiSprite SetActiveTexture();
    IUiSprite SetDefaultTexture(Texture texture);
    IUiSprite SetTexture(Texture texture, String name);
    Texture GetActiveTexture();
    Texture GetDefaultTexture();
    Texture GetTexture(String name);
    Hashtable<String, Texture> GetTextures();
}
