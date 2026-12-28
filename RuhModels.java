package com.ruhdas.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.ruhdas.RuhdasMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Builds the voxel models from the geometry files in assets/ruhdas/geo. */
public final class RuhModels {
    public record Anim(String path, String type, float phase) {
    }

    private static final Map<String, List<Anim>> ANIMS = new HashMap<>();
    private static final Map<String, Float> HOVER = new HashMap<>();

    public static List<Anim> anims(String id) {
        return ANIMS.getOrDefault(id, List.of());
    }

    public static float hover(String id) {
        return HOVER.getOrDefault(id, 0.0F);
    }

    public static LayerDefinition create(String id) {
        ResourceLocation file = new ResourceLocation(RuhdasMod.ID, "geo/" + id + ".json");
        try (InputStream stream = Minecraft.getInstance().getResourceManager().open(file);
             Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            JsonObject model = JsonParser.parseReader(reader).getAsJsonObject();
            MeshDefinition mesh = new MeshDefinition();
            Map<String, PartDefinition> parts = new HashMap<>();
            Map<String, String> paths = new HashMap<>();
            List<Anim> anims = new ArrayList<>();
            for (JsonElement element : model.getAsJsonArray("parts")) {
                JsonObject part = element.getAsJsonObject();
                String name = part.get("n").getAsString();
                String parent = part.get("p").getAsString();
                CubeDeformation grow = new CubeDeformation(part.get("d").getAsFloat());
                CubeListBuilder cubes = CubeListBuilder.create();
                for (JsonElement box : part.getAsJsonArray("b")) {
                    JsonArray b = box.getAsJsonArray();
                    cubes.texOffs(b.get(0).getAsInt(), b.get(1).getAsInt())
                            .addBox(f(b, 2), f(b, 3), f(b, 4), f(b, 5), f(b, 6), f(b, 7), grow);
                }
                JsonArray o = part.getAsJsonArray("o");
                JsonArray r = part.getAsJsonArray("r");
                PartDefinition base = parent.isEmpty() ? mesh.getRoot() : parts.get(parent);
                parts.put(name, base.addOrReplaceChild(name, cubes,
                        PartPose.offsetAndRotation(f(o, 0), f(o, 1), f(o, 2), f(r, 0), f(r, 1), f(r, 2))));
                String path = parent.isEmpty() ? name : paths.get(parent) + "/" + name;
                paths.put(name, path);
                String type = part.get("a").getAsString();
                if (!type.isEmpty()) {
                    anims.add(new Anim(path, type, part.get("f").getAsFloat()));
                }
            }
            ANIMS.put(id, anims);
            HOVER.put(id, model.get("hover").getAsFloat());
            return LayerDefinition.create(mesh, model.get("tw").getAsInt(), model.get("th").getAsInt());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static float f(JsonArray array, int index) {
        return array.get(index).getAsFloat();
    }
}
