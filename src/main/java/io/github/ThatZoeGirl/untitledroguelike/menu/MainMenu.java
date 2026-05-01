package io.github.ThatZoeGirl.untitledroguelike.menu;

import io.github.ThatZoeGirl.untitledroguelike.Main;
import io.github.ThatZoeGirl.untitledroguelike.Shader;
import io.github.ThatZoeGirl.untitledroguelike.Texture;
import io.github.ThatZoeGirl.untitledroguelike.ui.*;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.function.Consumer;

import static io.github.ThatZoeGirl.untitledroguelike.ui.UI.*;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL15C.*;
import static org.lwjgl.opengl.GL20C.*;
import static org.lwjgl.opengl.GL30C.*;

public class MainMenu {
    public Shader bgShader;
    public Texture bgImage;

    public Shader uiShader;
    public Texture playButtonImage;
    public Texture bannerImage;

    private int bgVAO, bgVBO;

    public static ArrayList<Element> menuInteractables = new ArrayList<>();

    private Element banner;
    private Element playButton;

    public MainMenu() {
        bgInit();

        uiShader = new Shader("menu/uiVertex.glsl", "menu/uiFragment.glsl");
        playButtonImage = new Texture("menu/images/playButton.png", GL_RGBA, GL_RGBA, 4);
        playButtonImage.SetTexParameteri(GL_TEXTURE_MIN_FILTER, GL_NEAREST);
        playButtonImage.SetTexParameteri(GL_TEXTURE_MAG_FILTER, GL_NEAREST);

        bannerImage = new Texture("menu/images/banner.png", GL_RGBA, GL_RGBA, 4);
        bannerImage.SetTexParameteri(GL_TEXTURE_MIN_FILTER, GL_NEAREST);
        bannerImage.SetTexParameteri(GL_TEXTURE_MAG_FILTER, GL_NEAREST);

        banner = new Element("banner")
                .setShader(ElementState.ALL, uiShader.ID)
                .setTexture(ElementState.ALL, bannerImage.ID);

        playButton = new MenuButton("play")
                .setShader(ElementState.ALL, uiShader.ID)
                .setTexture(ElementState.ALL, playButtonImage.ID);

        menuInteractables.add(playButton);
    }

    public void render() {
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
        glDisable(GL_DEPTH_TEST);

        renderBg();
        banner.setDimension(Main.height*0.3f*(256.0f/64.0f), (Main.height*0.3f))
            .setPosition(Main.width/2.0f, Main.height-Main.height*0.16f)
            .render();

        boolean playButtonHovering = playButton.isHovering();
        playButton.setDimension(playButtonHovering?Main.height*0.225f*(32.0f/12.0f):Main.height*0.2f*(32.0f/12.0f), playButtonHovering?Main.height*0.225f:Main.height*0.2f)
            .setPosition(Main.width/2.0f, Main.height-Main.height*0.46f)
            .setRotation(playButtonHovering?(float)Math.cos(glfwGetTime()*3):0.0f)
            .render();
    }

    public void processInput(long window) {
        double[] xpos = new double[1];
        double[] ypos = new double[1];
        glfwGetCursorPos(Main.window, xpos, ypos);
        MainMenu.menuInteractables.forEach((Consumer<Element>) interactable -> {
            interactable.updateHover((float) xpos[0], (float) ypos[0]);
        });
    }

    public void mouseButtonCallback(long window, int button, int action, int mods) {
        double[] xpos = new double[1];
        double[] ypos = new double[1];
        glfwGetCursorPos(Main.window, xpos, ypos);

        ClickType type = (button == GLFW_MOUSE_BUTTON_1)? ClickType.LEFT_CLICK : ClickType.RIGHT_CLICK;
        ClickAction act = (action == GLFW_PRESS)? ClickAction.CLICK_PRESS:ClickAction.CLICK_RELEASE;

        MainMenu.menuInteractables.forEach((Consumer<Element>) interactable -> {
            interactable.updateClick(type, act, (float) xpos[0], (float) ypos[0]);
        });
    }

    public void startGame() {
        System.out.println("Game Started");
        Main.gameState = Main.GameState.PAUSE_MENU;
    }

    private void bgInit() {
        bgShader = new Shader("menu/menuBgVertex.glsl", "menu/menuBgFragment.glsl");
        bgImage = new Texture("menu/images/bg.png", GL_RGB, GL_RGB, 3);
        bgImage.SetTexParameteri(GL_TEXTURE_WRAP_S, GL_REPEAT);
        bgImage.SetTexParameteri(GL_TEXTURE_WRAP_T, GL_REPEAT);
        bgImage.SetTexParameteri(GL_TEXTURE_MIN_FILTER, GL_NEAREST);
        bgImage.SetTexParameteri(GL_TEXTURE_MAG_FILTER, GL_NEAREST);

        bgVAO = glGenVertexArrays();
        bgVBO = glGenBuffers();

        glBindVertexArray(bgVAO);
        glBindBuffer(GL_ARRAY_BUFFER, bgVBO);
        glBufferData(GL_ARRAY_BUFFER, unitVertices, GL_STATIC_DRAW);

        glVertexAttribPointer(0, 2, GL_FLOAT, false, 16, 0);
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(1, 2, GL_FLOAT, false, 16, 8);
        glEnableVertexAttribArray(1);

        glBindVertexArray(0);
    }

    private void renderBg() {
        bgShader.Use();
        bgImage.Use();

        Matrix4f view = elementCamera.GetViewPort();
        Matrix4f projection = elementCamera.GetOrtho(Main.width, Main.height, 0.1f, 100.0f);
        Matrix4f model = new Matrix4f()
                .translate(Main.width/2, Main.height/2, 0.0f)
                .scale(Math.max(Main.width, Main.height));

        bgShader.setMat4f("model", model);
        bgShader.setMat4f("view", view);
        bgShader.setMat4f("projection", projection);

        bgShader.setFVec2("TexOffset", (float)Math.cos(glfwGetTime()/10)*0.5f, (float)Math.sin(glfwGetTime()/10)*0.7f);

        glBindVertexArray(bgVAO);
        glDrawArrays(GL_TRIANGLE_FAN, 0, 4);
        glBindVertexArray(0);
    }
}
