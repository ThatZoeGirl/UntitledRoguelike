#version 330 core
out vec4 FragColor;
in vec2 TexCoord;

uniform sampler2D bgTexture;
uniform vec2 screenSize;
uniform vec2 imageSize;
uniform vec2 TexOffset;

void main() {
    float screenAspect = screenSize.x/screenSize.y;
    float imageAspect = imageSize.x/imageSize.y;

    vec2 uv = TexCoord;

    if (screenAspect>imageAspect) {
        float scale = imageAspect/screenAspect;
        uv.y = (uv.y - 0.5) * scale + 0.5;
    } else {
        float scale = screenAspect/imageAspect;
        uv.x = (uv.x -0.5) * scale + 0.5;
    }

    if (uv.x < 0.0 || uv.x > 1.0 || uv.y < 0.0 || uv.y > 1.0)
            discard;

    FragColor = texture(bgTexture, TexCoord*8+TexOffset*2);
}