package io.github.ThatZoeGirl.untitledroguelike;

import static io.github.ThatZoeGirl.untitledroguelike.ui.UI.*;
import static org.lwjgl.system.MemoryUtil.NULL;

import io.github.ThatZoeGirl.untitledroguelike.menu.MainMenu;
import org.lwjgl.opengl.GL;

import static org.lwjgl.stb.STBImage.*;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL15C.*;

public class Main {
    public static long window;

    public static double deltaTime = 0.0;
    public static double lastFrame = 0.0;

    public static float width = 800.0f;
    public static float height = 600.0f;
    public static int lastX = (int)width/2, lastY = (int)height/2;

    public static GameState gameState = GameState.LOADING_GAME;
    public static MainMenu mainMenu;

    public static void main(String[] args) {
        // initialisation
        if(!glfwInit())
            throw new RuntimeException("Failed to initialise GLFW");

        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 3);
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);
        glfwWindowHint(GLFW_SAMPLES, 4);

        window = glfwCreateWindow((int)Main.width, (int)Main.height, "UntitledRoguelike" , NULL, NULL);
        if (window == NULL) {
            glfwTerminate();
            throw new RuntimeException("Failed to create GLFW window");
        }
        glfwSetWindowSizeLimits(window, 640, 480, GLFW_DONT_CARE, GLFW_DONT_CARE);
        glfwMakeContextCurrent(window);
        GL.createCapabilities(); // GLEW equivalent

        glfwSwapInterval(1);

        glViewport(0, 0, 800, 600);
        glfwSetFramebufferSizeCallback(window, Main::framebuffer_size_callback);
        glfwSetMouseButtonCallback(window, Main::mouse_button_callback);
        glfwSetCursorPosCallback(window, Main::mouse_callback);
        glfwSetScrollCallback(window, Main::scroll_callback);

        // Scenes
        mainMenu = new MainMenu();

        // Textures
        stbi_set_flip_vertically_on_load(true);

        // main render loop
        gameState = GameState.MAIN_MENU;
        elementCamera = new Camera();

        while(!glfwWindowShouldClose(window)) {
            // delta time
            double currentFrame = glfwGetTime();
            deltaTime = currentFrame - lastFrame;
            lastFrame = currentFrame;

            // input
            processInput(window);

            // clearing
            glClearColor(0.0f, 0.0f, 0.0f, 1.0f);
            glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

            // render select
            switch (gameState) {
                case MAIN_MENU -> mainMenu.render();
                case LOADING ->  gameState = GameState.LOADING_GAME;
            }

            // check and call events && swap buffer
            glfwSwapBuffers(window);
            glfwPollEvents();
        }

        glfwTerminate();
    }

    public enum GameState {
        LOADING,
        MAIN_MENU,
        LOADING_GAME,
        PAUSE_MENU
    }

    static void processInput(long window) {
        switch (Main.gameState) {
            case MAIN_MENU -> Main.mainMenu.processInput(window);
            case LOADING -> gameState = GameState.LOADING;
        }

        if (glfwGetKey(window, GLFW_KEY_ESCAPE) == GLFW_PRESS) {
            glfwSetWindowShouldClose(window, true);
        }
    }

    static void mouse_button_callback(long window, int button, int action, int mods) {
        switch (Main.gameState) {
            case MAIN_MENU -> Main.mainMenu.mouseButtonCallback(window, button, action, mods);
            case LOADING -> gameState = GameState.LOADING;
        }
    }

    static void mouse_callback(long window, double xpos, double ypos) {
    }

    static void scroll_callback(long window, double xOffset, double yOffset) {
//        camera.Zoom((float)yOffset);
    }

    static void framebuffer_size_callback(long window, int width, int height) {
        glViewport(0, 0, width, height);
        Main.width = (float)width;
        Main.height = (float)height;
        lastX = (int)Main.width/2;
        lastY = (int)Main.height/2;
    }

    public static void checkGLError(String tag) {
        int err;
        while ((err = glGetError()) != GL_NO_ERROR) {
            String errorStr = switch (err) {
                case GL_INVALID_ENUM -> "GL_INVALID_ENUM";
                case GL_INVALID_VALUE -> "GL_INVALID_VALUE";
                case GL_INVALID_OPERATION -> "GL_INVALID_OPERATION";
                case GL_OUT_OF_MEMORY -> "GL_OUT_OF_MEMORY";
                default -> Integer.toHexString(err);
            };
            System.err.println("OpenGL error (" + tag + "): " + errorStr);
        }
    }
}