package io.github.ThatZoeGirl.untitledroguelike.ui;

import io.github.ThatZoeGirl.untitledroguelike.Shader;
import io.github.ThatZoeGirl.untitledroguelike.Texture;

import java.util.ArrayList;

public interface IUiAnimation {
    ArrayList<Texture> frames = new ArrayList<Texture>();
    int frameIndex = 0;
    Shader shader = new Shader();

    IUiAnimation NextFrame();
    IUiAnimation CurrentFrame(int index);
    IUiAnimation PrevFrame();

    IUiAnimation AddFrame(Texture frame);
    IUiAnimation AddFrameAt(Texture frame, int index);
    IUiAnimation AddFrames(ArrayList<Texture> frames);
    IUiAnimation AddFramesAt(ArrayList<Texture> frames, int index);
    IUiAnimation SetFrames(ArrayList<Texture> frames);
    Texture GetFrameAt(int index);
    ArrayList<Texture> GetFrames();

    IUiAnimation SetShader(Shader shader);
    Shader GetShader();
}
