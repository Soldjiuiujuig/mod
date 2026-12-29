package knife;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;

/** Круги от прыжка, следы и светлячки. K - цвет, L - вкл/выкл. */
public final class Effects {
    private static final int[] COLORS = {0xB040FF, 0x40C8FF, 0x40FF80, 0xFF4060, 0xFFFFFF};
    private static int color, ticks, ringAge = -1;
    private static double rx, ry, rz;
    private static boolean on = true, ground = true, kWas, lWas;

    public static void tick(Minecraft mc) {
        if (mc.player == null || mc.level == null || mc.isPaused()) return;
        boolean k = mc.screen == null && InputConstants.isKeyDown(mc.getWindow(), InputConstants.KEY_K);
        boolean l = mc.screen == null && InputConstants.isKeyDown(mc.getWindow(), InputConstants.KEY_L);
        if (k && !kWas) color = (color + 1) % COLORS.length;
        if (l && !lWas) on = !on;
        kWas = k; lWas = l;
        if (!on) return;
        ticks++;

        var p = mc.player;
        var dust = new DustParticleOptions(COLORS[color], 0.8f);
        double x = p.getX(), y = p.getY(), z = p.getZ();

        if (ground && !p.onGround() && p.getDeltaMovement().y > 0) { rx = x; ry = y; rz = z; ringAge = 0; }
        ground = p.onGround();

        if (ringAge >= 0) { // расширяющийся круг
            double r = 0.4 + ringAge * 0.18;
            for (int i = 0; i < 40; i++) {
                double a = i * Math.PI * 2 / 40;
                mc.level.addParticle(dust, rx + Math.cos(a) * r, ry + 0.05, rz + Math.sin(a) * r, 0, 0, 0);
            }
            if (++ringAge > 7) ringAge = -1;
        }

        double dx = x - p.xOld, dz = z - p.zOld;
        if (dx * dx + dz * dz > 0.005) { // след
            for (int i = 0; i < 3; i++)
                mc.level.addParticle(dust, x - dx * i / 3, y + 0.4, z - dz * i / 3, 0, 0, 0);
        }

        if (ticks % 3 == 0) { // светлячки
            var rnd = p.getRandom();
            var fly = new DustParticleOptions(COLORS[rnd.nextInt(COLORS.length)], 0.6f);
            mc.level.addParticle(fly, x + (rnd.nextDouble() - 0.5) * 20, y + rnd.nextDouble() * 4,
                    z + (rnd.nextDouble() - 0.5) * 20, 0, 0, 0);
        }
    }
}
