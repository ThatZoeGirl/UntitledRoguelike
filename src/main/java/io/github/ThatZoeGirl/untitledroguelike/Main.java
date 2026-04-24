package io.github.ThatZoeGirl.untitledroguelike;

import static org.lwjgl.system.MemoryUtil.NULL;


import java.io.IOException;
import java.nio.ByteBuffer;

import static java.util.Objects.requireNonNull;

import org.joml.Math;
import org.lwjgl.opengl.GL;
import org.joml.*;

import static org.lwjgl.stb.STBImage.*;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL15C.*;
import static org.lwjgl.opengl.GL20C.*;
import static org.lwjgl.opengl.GL30C.*;


public class Main {
    public static void main(String[] args) throws IOException {
        ClassLoader mainClassLoader = Main.class.getClassLoader();

        // initialisation
        if(!glfwInit())
            throw new RuntimeException("Failed to initialise GLFW");

        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 3);
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);

        long window = glfwCreateWindow(800, 600, "UntitledRoguelike" , NULL, NULL);
        if (window == NULL) {
            glfwTerminate();
            throw new RuntimeException("Failed to create GLFW window");
        }
        glfwMakeContextCurrent(window);
        GL.createCapabilities(); // GLEW equivalent

        glViewport(0, 0, 800, 600);
        glfwSetFramebufferSizeCallback(window, Main::framebuffer_size_callback);

        // shaders
        Shader myShader = new Shader("vertex.glsl", "fragment.glsl");

        // data

        float[] vertices = {
                //Position              Texture
                0.5f, 0.5f, 0.0f,       0, 1,       // Top right
                0.5f, -0.5f, 0.0f,      0, 0,       // Bottom right
                -0.5f, 0.5f, 0.0f,      1, 1,       // Top left
                -0.5f, -0.5f, 0.0f,     1, 0,       // Bottom left
        };

        int[] indices = {
                0, 1, 2,
                1, 2, 3
        };

        int[] VAO = new int[1];
        glGenVertexArrays(VAO);

        int[] VBO = new int[1];
        glGenBuffers(VBO);

        int[] EBO = new int[1];
        glGenBuffers(EBO);

        glBindVertexArray(VAO[0]);

        glBindBuffer(GL_ARRAY_BUFFER, VBO[0]);
        glBufferData(GL_ARRAY_BUFFER, vertices, GL_STATIC_DRAW);

        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, EBO[0]);
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, indices, GL_STATIC_DRAW);

        glVertexAttribPointer(0, 3, GL_FLOAT, false, 20, 0);
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(1, 2, GL_FLOAT, false, 20, 12);
        glEnableVertexAttribArray(1);

        stbi_set_flip_vertically_on_load(true);

        int[] width = new int[1];
        int[] heigt = new int[1];
        int[] nrChannels = new int[1];

        ByteBuffer data = requireNonNull(stbi_load(requireNonNull(requireNonNull(mainClassLoader.getResource("io/github/ThatZoeGirl/untitledroguelike/textures/clouds.png")).getPath()), width, heigt, nrChannels, 3));

        int[] texture = new int[1];
        glGenTextures(texture);

        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_REPEAT);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_REPEAT);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);

        glBindTexture(GL_TEXTURE_2D, texture[0]);

        glTexImage2D(GL_TEXTURE_2D, 0, GL_RGB, width[0], heigt[0], 0, GL_RGB, GL_UNSIGNED_BYTE, data);
        glGenerateMipmap(GL_TEXTURE_2D);

        stbi_image_free(data);

        data = requireNonNull(stbi_load(requireNonNull(requireNonNull(mainClassLoader.getResource("io/github/ThatZoeGirl/untitledroguelike/textures/concreat.jpg")).getPath()), width, heigt, nrChannels, 3));

        int[] texture2 = new int[1];
        glGenTextures(texture2);

        glBindTexture(GL_TEXTURE_2D, texture2[0]);

        glTexImage2D(GL_TEXTURE_2D, 0, GL_RGB, width[0], heigt[0], 0, GL_RGB, GL_UNSIGNED_BYTE, data);
        glGenerateMipmap(GL_TEXTURE_2D);

        stbi_image_free(data);

        // main render loop
        while(!glfwWindowShouldClose(window)) {
            // input
            processInput(window);

            // clearing
            glClearColor(0.5f, 0.3f, 0.45f, 1.0f);
            glClear(GL_COLOR_BUFFER_BIT);

            // mathing


            Matrix4f trans = new Matrix4f()
                    .translate((float)Math.sin(glfwGetTime()), (float)Math.cos(glfwGetTime()), 0.0f)
                    .rotateZ((float)glfwGetTime())
                    .scale(1.0f);

            // drawing
            myShader.Use();

            glActiveTexture(GL_TEXTURE0);
            glBindTexture(GL_TEXTURE_2D, texture[0]);
            glActiveTexture(GL_TEXTURE1);
            glBindTexture(GL_TEXTURE_2D, texture2[0]);
            glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, EBO[0]);

            myShader.setInt("texture1", 0);
            myShader.setInt("texture2", 1);
            myShader.setMat4f("transform", trans);

            glDrawElements(GL_TRIANGLES, 6, GL_UNSIGNED_INT, 0);

            trans = new Matrix4f()
                    .translate(-0.5f, 0.5f, 0.0f)
                    .rotateZ((float)glfwGetTime())
                    .scale((float)Math.sin(glfwGetTime()));

            myShader.setMat4f("transform", trans);

            glDrawElements(GL_TRIANGLES, 6, GL_UNSIGNED_INT, 0);

            // check and call events && swap buffer
            glfwSwapBuffers(window);
            glfwPollEvents();
        }

        glfwTerminate();
    }

    static void processInput(long window) {
        if (glfwGetKey(window, GLFW_KEY_ESCAPE) == GLFW_PRESS) {
            glfwSetWindowShouldClose(window, true);
        }
    }

    static void framebuffer_size_callback(long window, int width, int height) {
        glViewport(0, 0, width, height);
    }
}