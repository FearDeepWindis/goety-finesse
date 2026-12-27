package com.goetyfocusrevert.event;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.utils.MobUtil;
import com.goetyfocusrevert.GoetyFocusRevert;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/**
 * Prevents explosions caused by an owned servant (for example the Warlock
 * Servant's Snap Fungus) from damaging or knocking back its own side: the
 * caster, its owner, other servants of the same owner and configured allies.
 * Enemy entities are left untouched.
 */
@Mod.EventBusSubscriber(modid = GoetyFocusRevert.MODID)
public final class FriendlyExplosionEvents {

    private FriendlyExplosionEvents() {
    }

    @SubscribeEvent
    public static void onExplosionDetonate(ExplosionEvent.Detonate event) {
        Level level = event.getLevel();
        if (level == null || level.f_46443_) {
            return;
        }
        Explosion explosion = event.getExplosion();
        LivingEntity caster = explosion.m_252906_();
        if (caster == null) {
            Entity direct = explosion.m_253049_();
            if (direct instanceof Projectile projectile && projectile.m_19749_() instanceof LivingEntity owner) {
                caster = owner;
            }
        }
        if (!(caster instanceof IOwned owned)) {
            return;
        }
        LivingEntity commander = owned.getMasterOwner();
        if (commander == null) {
            return;
        }
        LivingEntity finalCaster = caster;
        LivingEntity finalCommander = commander;
        List<Entity> affected = event.getAffectedEntities();
        affected.removeIf(entity -> entity instanceof LivingEntity living
                && isSameSide(finalCaster, finalCommander, living));
    }

    private static boolean isSameSide(LivingEntity caster, LivingEntity commander, LivingEntity entity) {
        if (sameEntity(entity, caster) || sameEntity(entity, commander)) {
            return true;
        }
        if (entity instanceof IOwned owned && sameEntity(owned.getMasterOwner(), commander)) {
            return true;
        }
        if (entity instanceof OwnableEntity ownable && sameEntity(ownable.m_269323_(), commander)) {
            return true;
        }
        return MobUtil.areAllies(caster, entity) || MobUtil.areAllies(commander, entity);
    }

    private static boolean sameEntity(LivingEntity a, LivingEntity b) {
        if (a == b) {
            return true;
        }
        return a != null && b != null && a.m_20148_().equals(b.m_20148_());
    }
}
