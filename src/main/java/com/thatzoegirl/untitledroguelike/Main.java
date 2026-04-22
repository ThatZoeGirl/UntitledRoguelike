package com.thatzoegirl.untitledroguelike;

import static org.lwjgl.system.MemoryUtil.NULL;

import org.lwjgl.opengl.GL;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL15C.*;
import static org.lwjgl.opengl.GL20C.*;
import static org.lwjgl.opengl.GL30C.*;

public class Main {
    public static void main(String[] args) {

        // initialisation
        if(!glfwInit())
            throw new RuntimeException("Failed to initialise GLFW");

        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 3);
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);

        long window = glfwCreateWindow(800, 600, "UntitledRoguelike" , NULL, NULL);
        if (window == NULL) {
            glfwTerminate();
            throw new RuntimeException("Faled to create GLFW window");
        }
        glfwMakeContextCurrent(window);
        GL.createCapabilities(); // GLEW equivalent

        glViewport(0, 0, 800, 600);
        glfwSetFramebufferSizeCallback(window, Main::framebuffer_size_callback);

        // shaders
        Shader myShader = new Shader("vertex.glsl", "fragment.glsl");

        // data

        float verticies[] = {
                // first trangle
                0.5f, 0.5f, 0.0f, 1.0f, 0.0f, 0.0f, // Top right
                0.5f, -0.5f, 0.0f, 0.0f, 1.0f, 0.0f, // Bottom right
                -0.5f, 0.5f, 0.0f, 0.0f, 0.0f, 1.0f, // Top left
                -0.5f, -0.5f, 0.0f, 1.0f, 1.0f, 1.0f // Bottom left
        };

        int indices[] = {
                0, 1, 2,
                1, 2, 3
        };

        int VAO[] = new int[1];
        glGenVertexArrays(VAO);

        int VBO[] = new int[1];
        glGenBuffers(VBO);

        int EBO[] = new int[1];
        glGenBuffers(EBO);

        glBindVertexArray(VAO[0]);

        glBindBuffer(GL_ARRAY_BUFFER, VBO[0]);
        glBufferData(GL_ARRAY_BUFFER, verticies, GL_STATIC_DRAW);

        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, EBO[0]);
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, indices, GL_STATIC_DRAW);

        glVertexAttribPointer(0, 3, GL_FLOAT, false, 24, 0);
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(1, 3, GL_FLOAT, false, 24, 12);
        glEnableVertexAttribArray(1);


        // main render loop
        while(!glfwWindowShouldClose(window)) {
            // input
            processInput(window);

            // clearing
            glClearColor(0.5f, 0.3f, 0.45f, 1.0f);
            glClear(GL_COLOR_BUFFER_BIT);

            // drawing
            myShader.Use();

            double timeValue = glfwGetTime();
            float brightness = (float)Math.sin(timeValue) / 2.0f + 0.5f;

            myShader.setFVec4("editedColor", brightness, brightness, brightness, 1.0f);

            glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, EBO[0]);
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