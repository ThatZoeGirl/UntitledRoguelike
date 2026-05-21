package io.github.ThatZoeGirl.untitledroguelike;

import java.nio.FloatBuffer;
import java.util.Objects;
import java.util.Scanner;

import org.joml.*;
import org.lwjgl.system.MemoryStack;

import static org.lwjgl.opengl.GL20C.*;

public class Shader {
    private String vertexCode;
    private String fragmentCode;

    public int ID;

    public Shader() {
        this("vertex.glsl", "fragment.glsl");
    }

    public Shader(String vertexPath, String fragmentPath) {
        // reading
        try (Scanner vertexReader = new Scanner(Objects.requireNonNull(getClass().getResourceAsStream("/io/github/ThatZoeGirl/untitledroguelike/shaders/" + vertexPath)))) {
            StringBuilder vertexBuilder = new StringBuilder();
            while(vertexReader.hasNextLine()) {
                vertexBuilder.append(vertexReader.nextLine()).append("\n");
            }
            this.vertexCode = vertexBuilder.toString();
        } catch (Exception e) {
            System.out.println("ERROR::SHADER::VERTEX::FILE_NOT_FOUND");
            System.out.println(e.getMessage());
        }

        try (Scanner fragmentReader = new Scanner(Objects.requireNonNull(getClass().getResourceAsStream("/io/github/ThatZoeGirl/untitledroguelike/shaders/" + fragmentPath)))) {
            StringBuilder fragmentBuilder = new StringBuilder();
            while(fragmentReader.hasNextLine()) {
                fragmentBuilder.append(fragmentReader.nextLine()).append("\n");
            }
            this.fragmentCode = fragmentBuilder.toString();
        } catch (Exception e) {
            System.out.println("ERROR::SHADER::FRAGMENT::FILE_NOT_FOUND");
            System.out.println(e.getMessage());
        }

        // compiling
        int vertex, fragment;
        int[] success = new int[1];
        String infoLog;

        vertex = glCreateShader(GL_VERTEX_SHADER);
        glShaderSource(vertex, this.vertexCode);
        glCompileShader(vertex);

        glGetShaderiv(vertex, GL_COMPILE_STATUS, success);
        if (success[0] == 0) {
            infoLog = glGetShaderInfoLog(vertex);
            System.out.println("ERROR::SHADER::VERTEX::COMPILATION_FAILED");
            System.out.println(infoLog);
        }

        fragment = glCreateShader(GL_FRAGMENT_SHADER);
        glShaderSource(fragment, this.fragmentCode);
        glCompileShader(fragment);

        glGetShaderiv(fragment, GL_COMPILE_STATUS, success);
        if (success[0] == 0) {
            infoLog = glGetShaderInfoLog(fragment);
            System.out.println("ERROR::SHADER::FRAGMENT::COMPILATION_FAILED");
            System.out.println(infoLog);
        }

        this.ID = glCreateProgram();
        glAttachShader(this.ID, vertex);
        glAttachShader(this.ID, fragment);
        glLinkProgram(this.ID);

        glGetProgramiv(this.ID, GL_LINK_STATUS, success);
        if (success[0] == 0) {
            infoLog = glGetProgramInfoLog(this.ID);
            System.out.println("ERROR::SHADER::PROGRAM::LINKING_FAILED");
            System.out.println(infoLog);
        }

        glDeleteShader(vertex);
        glDeleteShader(fragment);
    }

    public void Use() {
        glUseProgram(this.ID);
    }

    public void setBool(String name, int value) {
        glUniform1i(glGetUniformLocation(this.ID, name), value);
    }

    public void setInt(String name, int value) {
        glUniform1i(glGetUniformLocation(this.ID, name), value);
    }

    public void setFloat(String name, float value) {
        glUniform1f(glGetUniformLocation(this.ID, name), value);
    }

    public void setIVec2(String name, int x, int y) {
        glUniform2i(glGetUniformLocation(this.ID, name), x, y);
    }

    public void setIVec3(String name, int x, int y, int z) {
        glUniform3i(glGetUniformLocation(this.ID, name), x, y, z);
    }

    public void setIVec4(String name, int x, int y, int z, int w) {
        glUniform4i(glGetUniformLocation(this.ID, name), x, y, z, w);
    }

    public void setFVec2(String name, float x, float y) {
        glUniform2f(glGetUniformLocation(this.ID, name), x, y);
    }

    public void setFVec3(String name, float x, float y, float z) {
        glUniform3f(glGetUniformLocation(this.ID, name), x, y, z);
    }

    public void setFVec4(String name, float x, float y, float z, float w) {
        glUniform4f(glGetUniformLocation(this.ID, name), x, y, z, w);
    }

    public void setMat4f(String name, Matrix4f matrix) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            FloatBuffer buffer = matrix.get(stack.mallocFloat(16));
            glUniformMatrix4fv(glGetUniformLocation(this.ID, name), false, buffer);
        }
    }
}
