package pl.pan.neonkarambits;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class NeonKarambitsClient implements ClientModInitializer {
    private static KeyBinding openMenuKey;
    private static String selectedStyle = "Violet";

    @Override
    public void onInitializeClient() {
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.neonkarambits.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                KeyBinding.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new KarambitScreen());
                }
            }
        });
    }

    public static String getSelectedStyle() {
        return selectedStyle;
    }

    public static void setSelectedStyle(String style) {
        selectedStyle = style;
    }

    private static class KarambitScreen extends Screen {
        protected KarambitScreen() {
            super(Text.literal("Neon Karambits"));
        }

        @Override
        protected void init() {
            int centerX = this.width / 2;
            int centerY = this.height / 2;
            int buttonWidth = 160;
            int x = centerX - buttonWidth / 2;

            addDrawableChild(net.minecraft.client.gui.widget.ButtonWidget.builder(
                    Text.literal("Fioletowy neon"),
                    button -> choose("Violet")
            ).dimensions(x, centerY - 44, buttonWidth, 20).build());

            addDrawableChild(net.minecraft.client.gui.widget.ButtonWidget.builder(
                    Text.literal("Zielony neon"),
                    button -> choose("Green")
            ).dimensions(x, centerY - 18, buttonWidth, 20).build());

            addDrawableChild(net.minecraft.client.gui.widget.ButtonWidget.builder(
                    Text.literal("Czerwony neon"),
                    button -> choose("Red")
            ).dimensions(x, centerY + 8, buttonWidth, 20).build());

            addDrawableChild(net.minecraft.client.gui.widget.ButtonWidget.builder(
                    Text.literal("Żółty neon"),
                    button -> choose("Yellow")
            ).dimensions(x, centerY + 34, buttonWidth, 20).build());
        }

        private void choose(String style) {
            setSelectedStyle(style);
            MinecraftClient.getInstance().player.sendMessage(
                    Text.literal("Wybrany styl: " + style), true
            );
            close();
        }

        @Override
        public void render(net.minecraft.client.gui.DrawContext context, int mouseX, int mouseY, float delta) {
            renderBackground(context, mouseX, mouseY, delta);
            context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 76, 0xFFFFFF);
            context.drawCenteredTextWithShadow(textRenderer,
                    Text.literal("Aktywny styl: " + getSelectedStyle()),
                    width / 2, height / 2 + 64, 0xB8B8B8);
            super.render(context, mouseX, mouseY, delta);
        }
    }
}
