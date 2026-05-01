package io.github.ThatZoeGirl.untitledroguelike;

import java.nio.ByteBuffer;
import java.util.Objects;

import static org.lwjgl.stb.STBImage.*;
import static org.lwjgl.opengl.GL15C.*;
import static org.lwjgl.opengl.GL30C.*;

public class Texture {
    public int ID;

    private int[] width = new int[1];
    private int[] height = new int[1];
    private int[] channels = new int[1];
    private ByteBuffer data;

    public Texture(String path, int internalFormat, int format, int desiredChannels) {
        this.ID = glGenTextures();

        this.data = Objects.requireNonNull(stbi_load(Objects.requireNonNull(Objects.requireNonNull(getClass().getResource("/io/github/ThatZoeGirl/untitledroguelike/textures/" + path)).getPath()), this.width, this.height, this.channels, desiredChannels));
        this.Use();

        glTexImage2D(GL_TEXTURE_2D, 0, internalFormat, this.width[0], this.height[0], 0, format, GL_UNSIGNED_BYTE, this.data);
        glGenerateMipmap(GL_TEXTURE_2D);

        stbi_image_free(this.data);
    }

    public void Use() {
        glBindTexture(GL_TEXTURE_2D, this.ID);
    }

    public void SetTexParameteri(int pname, int param) {
        this.Use();
        glTexParameteri(GL_TEXTURE_2D, pname, param);
    }

    public int getSourceWidth() {
        return width[0];
    }

    public int getSourceHeight() {
        return height[0];
    }
}
