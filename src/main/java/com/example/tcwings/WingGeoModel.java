package com.example.tcwings;

import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.util.ResourceLocation;

/**
 * Bedrock-geometry wing model. Bone pivots are converted to ModelRenderer's
 * parent-relative coordinates and the supplied idle/fly/glide poses are
 * reproduced with articulated rotations.
 */
public class WingGeoModel extends ModelBase {
    private static final float DEG = (float) (Math.PI / 180.0D);
    private final ModelRenderer root;
    private final Map<String, ModelRenderer> bones = new HashMap<String, ModelRenderer>();
    private final Map<String, float[]> pivots = new HashMap<String, float[]>();
    private final String wing;

    public WingGeoModel(String wing) {
        this.wing = wing;
        this.textureWidth = 32;
        this.textureHeight = 32;
        this.root = new ModelRenderer(this, 0, 0);
        this.root.setRotationPoint(0.0F, 0.0F, 0.0F);
        load();
    }

    private void load() {
        ResourceLocation location = new ResourceLocation(TCWings.MODID, "geo/" + wing + ".geo.json");
        try {
            InputStreamReader reader = new InputStreamReader(
                    Minecraft.getMinecraft().getResourceManager().getResource(location).getInputStream(), "UTF-8");
            JsonObject top;
            try {
                top = new JsonParser().parse(reader).getAsJsonObject();
            } finally {
                reader.close();
            }
            JsonObject geometry = top.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
            JsonObject description = geometry.getAsJsonObject("description");
            this.textureWidth = description.get("texture_width").getAsInt();
            this.textureHeight = description.get("texture_height").getAsInt();
            JsonArray list = geometry.getAsJsonArray("bones");

            // Create every bone first so parents can be linked regardless of JSON order.
            for (JsonElement element : list) {
                JsonObject bone = element.getAsJsonObject();
                String name = bone.get("name").getAsString();
                JsonArray pivot = bone.getAsJsonArray("pivot");
                float px = pivot.get(0).getAsFloat();
                float py = pivot.get(1).getAsFloat();
                float pz = pivot.get(2).getAsFloat();
                pivots.put(name, new float[] { px, py, pz });
                ModelRenderer part = new ModelRenderer(this, 0, 0);
                // The source model's group pivot is offset four pixels to the
                // right of the character origin. The player attachment is
                // centered, so remove that authoring offset here.
                float modelX = "group".equals(name) ? 0.0F : px;
                part.setRotationPoint(modelX, 24.0F - py, pz);
                if (bone.has("cubes")) {
                    for (JsonElement cube : bone.getAsJsonArray("cubes")) {
                        addCube(part, cube.getAsJsonObject(), pivots.get(name));
                    }
                }
                bones.put(name, part);
            }

            // Bedrock pivots are absolute; ModelRenderer child pivots are relative.
            for (JsonElement element : list) {
                JsonObject bone = element.getAsJsonObject();
                String name = bone.get("name").getAsString();
                ModelRenderer part = bones.get(name);
                if (bone.has("parent")) {
                    String parentName = bone.get("parent").getAsString();
                    ModelRenderer parent = bones.get(parentName);
                    if (parent != null) {
                        float[] child = pivots.get(name);
                        float[] par = pivots.get(parentName);
                        float parentX = "group".equals(parentName) ? 0.0F : par[0];
                        part.setRotationPoint(child[0] - parentX,
                                par[1] - child[1], child[2] - par[2]);
                        parent.addChild(part);
                    } else {
                        root.addChild(part);
                    }
                } else {
                    root.addChild(part);
                }
            }
        } catch (Exception ex) {
            throw new RuntimeException("Could not load 3D wing geometry: " + wing, ex);
        }
    }


    private void addCube(ModelRenderer part, JsonObject cube, float[] pivot) {
        JsonArray origin = cube.getAsJsonArray("origin");
        JsonArray size = cube.getAsJsonArray("size");
        JsonObject uv = cube.getAsJsonObject("uv");
        float inflate = cube.has("inflate") ? cube.get("inflate").getAsFloat() : 0.0F;
        float x = origin.get(0).getAsFloat() - pivot[0] - inflate;
        float y = pivot[1] - origin.get(1).getAsFloat() - size.get(1).getAsFloat() - inflate;
        float z = origin.get(2).getAsFloat() - pivot[2] - inflate;
        float sx = size.get(0).getAsFloat() + inflate * 2.0F;
        float sy = size.get(1).getAsFloat() + inflate * 2.0F;
        float sz = size.get(2).getAsFloat() + inflate * 2.0F;
        int tw = textureWidth, th = textureHeight;
        WingPlane east = face(uv, "east", tw, th);
        WingPlane west = face(uv, "west", tw, th);
        if (east == null && west == null) return;
        part.addChild(new WingCube(this, x, y, z, sx, sy, sz, east, west));
    }

    private WingPlane face(JsonObject uv, String name, int tw, int th) {
        if (!uv.has(name)) return null;
        JsonObject f = uv.getAsJsonObject(name);
        JsonArray pos = f.getAsJsonArray("uv");
        JsonArray size = f.getAsJsonArray("uv_size");
        return new WingPlane(pos.get(0).getAsFloat()/tw, pos.get(1).getAsFloat()/th,
                size.get(0).getAsFloat()/tw, size.get(1).getAsFloat()/th);
    }

    private static final class WingPlane {
        final float u, v, du, dv;
        WingPlane(float u, float v, float du, float dv) {
            this.u=u; this.v=v; this.du=du; this.dv=dv;
        }
    }

    /** A true thin 3D cuboid with independent Bedrock east/west UV rectangles. */
    private static final class WingCube extends ModelRenderer {
        private final float x,y,z,w,h,d;
        private final WingPlane east,west;
        WingCube(ModelBase model,float x,float y,float z,float w,float h,float d,WingPlane east,WingPlane west) {
            super(model,0,0); this.x=x;this.y=y;this.z=z;this.w=w;this.h=h;this.d=d;this.east=east;this.west=west;
            setRotationPoint(0,0,0);
        }
        @Override public void render(float scale) {
            net.minecraft.client.renderer.BufferBuilder b=net.minecraft.client.renderer.Tessellator.getInstance().getBuffer();
            net.minecraft.client.renderer.Tessellator t=net.minecraft.client.renderer.Tessellator.getInstance();
            b.begin(7, net.minecraft.client.renderer.vertex.DefaultVertexFormats.POSITION_TEX_NORMAL);
            if(east!=null) quad(b, x+w,y,z, x+w,y+h,z, x+w,y+h,z+d, x+w,y,z+d, east, scale, 1.0F);
            if(west!=null) quad(b, x,y,z+d, x,y+h,z+d, x,y+h,z, x,y,z, west, scale, -1.0F);
            t.draw();
        }
        private void quad(net.minecraft.client.renderer.BufferBuilder b,
                float x1,float y1,float z1,float x2,float y2,float z2,
                float x3,float y3,float z3,float x4,float y4,float z4,
                WingPlane uv,float s,float nx) {
            float u1=uv.u, v1=uv.v, u2=uv.u+uv.du, v2=uv.v+uv.dv;
            b.pos(x1*s,y1*s,z1*s).tex(u1,v2).normal(nx,0,0).endVertex();
            b.pos(x2*s,y2*s,z2*s).tex(u1,v1).normal(nx,0,0).endVertex();
            b.pos(x3*s,y3*s,z3*s).tex(u2,v1).normal(nx,0,0).endVertex();
            b.pos(x4*s,y4*s,z4*s).tex(u2,v2).normal(nx,0,0).endVertex();
        }
    }

    private void setRotation(String name, float x, float y, float z) {
        ModelRenderer part = bones.get(name);
        if (part == null) return;
        part.rotateAngleX = x * DEG;
        part.rotateAngleY = y * DEG;
        part.rotateAngleZ = z * DEG;
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static float[] sample(float time, float[][] keys) {
        if (time <= keys[0][0]) return new float[] { keys[0][1], keys[0][2], keys[0][3] };
        for (int i = 1; i < keys.length; i++) {
            if (time <= keys[i][0]) {
                float t = (time - keys[i - 1][0]) / (keys[i][0] - keys[i - 1][0]);
                return new float[] {
                    lerp(keys[i - 1][1], keys[i][1], t),
                    lerp(keys[i - 1][2], keys[i][2], t),
                    lerp(keys[i - 1][3], keys[i][3], t)
                };
            }
        }
        int last = keys.length - 1;
        return new float[] { keys[last][1], keys[last][2], keys[last][3] };
    }

    private void animateIdle() {
        setRotation("group", 0.0F, 0.0F, 0.0F);
        setRotation("wing_left", -65.0F, 0.0F, 0.0F);
        setRotation("wing_left_1", 112.5F, 0.0F, 0.0F);
        setRotation("wing_left_2", 242.3136F, -2.1066F, -13.4808F);
        setRotation("wing_right", -65.0F, 0.0F, 0.0F);
        setRotation("wing_right_1", 112.5F, 0.0F, 0.0F);
        setRotation("wing_right_2", 242.3136F, 2.1066F, 13.4808F);
    }

    private void animateGlide() {
        setRotation("group", 30.0F, 0.0F, 0.0F);
        setRotation("wing_left", 73.85684F, 32.31016F, 86.72861F);
        setRotation("wing_left_1", 34.58098F, -4.12369F, 5.3577F);
        setRotation("wing_left_2", -37.34043F, -22.63015F, 15.55897F);
        setRotation("wing_right", 73.85684F, -32.31016F, -86.72861F);
        setRotation("wing_right_1", 34.58098F, 4.12369F, -5.3577F);
        setRotation("wing_right_2", -39.09887F, 27.59805F, -20.67306F);
    }

    private void animateFly(float ticks) {
        float time = (ticks % 25.0F) / 20.0F; // 1.25-second loop
        setRotation("group", 27.5F, 0.0F, 0.0F);
        float[][] rootKeys = {
            {0.0F, 9.92008F, 19.56409F, 9.23238F},
            {0.25F, 83.76874F, 35.24746F, 104.45211F},
            {0.625F, 109.29384F, 21.42735F, 172.09511F},
            {0.9583F, 68.78324F, 21.72134F, 93.09161F},
            {1.25F, 9.92008F, 19.56409F, 9.23238F}
        };
        float[][] midKeys = {
            {0.0F, 65.69953F, -5.05128F, -2.50292F},
            {0.1667F, 64.58098F, -4.12369F, 5.3577F},
            {0.4583F, 64.64454F, 4.52268F, 23.4094F},
            {0.875F, 91.19615F, 51.90166F, 22.55938F},
            {1.25F, 65.69953F, -5.05128F, -2.50292F}
        };
        float[][] tipKeys = {
            {0.0F, -42.13174F, 17.33643F, 1.47732F},
            {0.1667F, -39.09887F, -27.59805F, 20.67306F},
            {0.25F, -37.34043F, -22.63015F, 15.55897F},
            {0.625F, -40.84261F, 11.71428F, 6.60781F},
            {0.9583F, -78.64083F, 27.48413F, -27.45826F},
            {1.0833F, -93.1795F, 63.9554F, -73.8828F},
            {1.25F, -42.13174F, 17.33643F, 1.47732F}
        };
        float[] a = sample(time, rootKeys);
        float[] b = sample(time, midKeys);
        float[] c = sample(time, tipKeys);
        setRotation("wing_left", a[0], a[1], a[2]);
        setRotation("wing_left_1", b[0], b[1], b[2]);
        setRotation("wing_left_2", c[0], c[1], c[2]);
        setRotation("wing_right", a[0], -a[1], -a[2]);
        setRotation("wing_right_1", b[0], -b[1], -b[2]);
        setRotation("wing_right_2", c[0], -c[1], -c[2]);
    }

    public void render(float scale, float ticks, boolean flying, boolean gliding) {
        if (flying) animateFly(ticks);
        else if (gliding) animateGlide();
        else animateIdle();
        root.render(scale);
    }
}
