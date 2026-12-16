// Java 21, Minecraft 26.3 API (confirmed from nextechdlc's own bytecode; unverified on 26.3)
package ttb;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.Random;

public class TriggerbotLogic {

    private final TriggerbotConfig config;
    private final FriendsStore friends;
    private final Random rng = new Random();

    private long nextAttackAt = 0L;

    public TriggerbotLogic(TriggerbotConfig config, FriendsStore friends) {
        this.config = config;
        this.friends = friends;
    }

    public void tick(Minecraft mc) {
        if (!config.enabled) return;           // the F9 / GUI gate
        if (mc.screen != null) return;         // never swing while any screen is open, including our own GUI
        if (mc.level == null || mc.player == null) return;

        LocalPlayer self = mc.player;
        if (!self.isAlive()) return;

        HitResult hit = mc.hitResult;
        if (hit == null || hit.getType() != HitResult.Type.ENTITY) return;

        Entity target = ((EntityHitResult) hit).getEntity();
        if (target == self || !(target instanceof LivingEntity living) || !living.isAlive()) return;

        if (config.onlyRealPlayers && !(target instanceof Player)) return;

        if (target instanceof Player targetPlayer) {
            String name = targetPlayer.getGameProfile().getName();
            if (friends.isFriend(name)) return;
        }

        if (config.requireWeaponInHand && self.getMainHandItem().isEmpty()) return;

        if (self.distanceTo(target) > config.reachDistance) return;

        long now = System.currentTimeMillis();
        if (now < nextAttackAt) return;

        mc.gameMode.attack(self, target);
        self.swing(InteractionHand.MAIN_HAND);

        int lo = config.minDelayMs, hi = Math.max(lo, config.maxDelayMs);
        nextAttackAt = now + lo + rng.nextInt(hi - lo + 1);
    }
}
