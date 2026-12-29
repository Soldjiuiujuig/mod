package knife;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;

/** H - осмотреть нож, N - выбрать нож. */
public final class Anim {
    private static final String[] NAMES = {"Обычный меч", "M9 Bayonet", "Stiletto", "Butterfly"};
    private static final float[] SECONDS = {2.6f, 2.6f, 2.2f, 2.0f};
    private static int style;
    private static long start = -1;
    private static boolean hWas, jWas;

    private static void input() {
        Minecraft mc = Minecraft.getInstance();
        boolean free = mc.screen == null;
        boolean h = free && InputConstants.isKeyDown(mc.getWindow(), InputConstants.KEY_H);
        boolean j = free && InputConstants.isKeyDown(mc.getWindow(), InputConstants.KEY_N);
        if (h && !hWas) start = System.nanoTime();
        if (j && !jWas) { style = (style + 1) % NAMES.length; start = System.nanoTime();
            if (mc.player != null) mc.player.displayClientMessage(Component.literal(NAMES[style]), true);
        }
        hWas = h; jWas = j;
    }

    /** Подменяет только внешний вид меча в руке, сам предмет не меняется. */
    public static ItemStack skin(ItemStack stack) {
        if (style == 0 || !stack.is(ItemTags.SWORDS)) return stack;
        String[] ids = {"m9", "stiletto", "butterfly"};
        ItemStack copy = stack.copy();
        copy.set(DataComponents.ITEM_MODEL, Identifier.fromNamespaceAndPath("knifeinspect", ids[style - 1]));
        return copy;
    }

    // плавный переход от 0 к 1 на отрезке [a, b]
    private static float ease(float t, float a, float b) {
        float x = Math.max(0f, Math.min(1f, (t - a) / (b - a)));
        return x * x * (3f - 2f * x);
    }

    public static void apply(PoseStack pose, float side, float attack) {
        input();
        if (start < 0) return;
        float t = (System.nanoTime() - start) / 1e9f / SECONDS[style];
        if (t >= 1f || attack > 0f) { start = -1; return; }

        float hold = ease(t, 0f, 0.2f) - ease(t, 0.8f, 1f); // поднести и вернуть
        float x = side * 0.56f, y = -0.52f, z = -0.72f;
        pose.translate(x - side * 0.25f * hold, y + 0.18f * hold, z);
        switch (Math.max(0, style - 1)) {
            case 0 -> { // показать обе стороны клинка
                pose.mulPose(Axis.YP.rotationDegrees(side * (70f * ease(t, 0.1f, 0.3f) - 140f * ease(t, 0.45f, 0.65f) + 70f * ease(t, 0.8f, 1f))));
                pose.mulPose(Axis.ZP.rotationDegrees(side * 25f * hold));
            }
            case 1 -> { // прокрутка в ладони
                pose.mulPose(Axis.ZP.rotationDegrees(side * 720f * ease(t, 0.15f, 0.65f)));
                pose.mulPose(Axis.YP.rotationDegrees(side * 50f * hold));
            }
            default -> { // перевороты бабочки
                pose.mulPose(Axis.XP.rotationDegrees(-1080f * ease(t, 0.1f, 0.85f)));
                pose.mulPose(Axis.ZP.rotationDegrees(side * 35f * (float) Math.sin(t * Math.PI * 6) * hold));
            }
        }
        pose.translate(-x, -y, -z);
    }
}
