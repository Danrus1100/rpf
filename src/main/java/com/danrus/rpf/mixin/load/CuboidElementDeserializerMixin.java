package com.danrus.rpf.mixin.load;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.resources.model.cuboid.CuboidFace;
import net.minecraft.client.resources.model.cuboid.CuboidModelElement;
import net.minecraft.core.Direction;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.EnumMap;
import java.util.Map;

/**
 * Zero-thickness elements with faces on both sides (flags, hat brims, feathers) z-fight on 26.3.
 * Pull the two faces 1/16 px apart on the flat axis, like the community "Flags-Fix" pack does.
 */
@Mixin(targets = "net.minecraft.client.resources.model.cuboid.CuboidModelElement$Deserializer")
public class CuboidElementDeserializerMixin {
    private static final float RPF$HALF_GAP = 0.0625F;

    @ModifyReturnValue(
            method = "deserialize(Lcom/google/gson/JsonElement;Ljava/lang/reflect/Type;Lcom/google/gson/JsonDeserializationContext;)Lnet/minecraft/client/resources/model/cuboid/CuboidModelElement;",
            at = @At("RETURN"))
    private CuboidModelElement rpf$separateCoplanarFaces(CuboidModelElement element) {
        return rpf$separate(element);
    }

    private static CuboidModelElement rpf$separate(CuboidModelElement e) {
        Vector3fc from = e.from();
        Vector3fc to = e.to();
        Direction.Axis flat = null;
        for (Direction.Axis axis : Direction.Axis.values()) {
            if (from.get(axis.ordinal()) == to.get(axis.ordinal())) {
                if (flat != null) return e; // a line, not a plane
                flat = axis;
            }
        }
        if (flat == null) return e;
        Direction pos = Direction.fromAxisAndDirection(flat, Direction.AxisDirection.POSITIVE);
        Direction neg = Direction.fromAxisAndDirection(flat, Direction.AxisDirection.NEGATIVE);
        Map<Direction, CuboidFace> faces = e.faces();
        if (!faces.containsKey(pos) || !faces.containsKey(neg)) return e;

        int i = flat.ordinal();
        Vector3f newFrom = new Vector3f(from);
        Vector3f newTo = new Vector3f(to);
        newFrom.setComponent(i, from.get(i) - RPF$HALF_GAP);
        newTo.setComponent(i, to.get(i) + RPF$HALF_GAP);
        // Edge faces of a flat element have zero area and are never baked by vanilla; packs often
        // leave junk UVs/textures on them. Giving them area would bake that junk, so drop them.
        Map<Direction, CuboidFace> kept = new EnumMap<>(Direction.class);
        kept.put(pos, faces.get(pos));
        kept.put(neg, faces.get(neg));
        return new CuboidModelElement(newFrom, newTo, kept, e.rotation(), e.shadeDirectionOverride(), e.lightEmission());
    }
}
