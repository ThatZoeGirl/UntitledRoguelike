package io.github.ThatZoeGirl.untitledroguelike.ui;

import io.github.ThatZoeGirl.untitledroguelike.Shader;
import io.github.ThatZoeGirl.untitledroguelike.Texture;

public interface IUiTexture {
    Texture texture = new Texture();
    Shader shader = new Shader();

    IUiTexture SetTexture(Texture texture);
    Texture GetTexture();

    IUiTexture SetShader(Shader shader);
    Shader GetShader();
}
