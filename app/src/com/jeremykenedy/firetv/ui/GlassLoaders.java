package com.jeremykenedy.firetv.ui;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;

final class GlassLoaders {
    static final String[] NAMES = {
        "Aurora jewel", "Sapphire gyroscope", "Mercury orbit", "Linked crystal cubes",
        "Crystal hourglass", "Platinum turbine", "Diamond helix", "Liquid ribbon",
        "Prism carousel", "Kinetic pearls"
    };
    private static final float TAU = (float) (Math.PI * 2);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pearl = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shine = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final Path bounds = new Path();
    private final Mesh jewel = jewel();
    private final Mesh ring = torus();
    private final Mesh cube = cube();
    private final Mesh prism = prism();
    private final Mesh ribbon = ribbon();
    private final Mesh turbine = turbine();
    private final Mesh glass = glass();
    private final float[] tx = new float[900];
    private final float[] ty = new float[900];
    private final float[] tz = new float[900];
    private final float[] px = new float[900];
    private final float[] py = new float[900];
    private final float[] depths = new float[1800];
    private final int[] order = new int[1800];
    private final float[] bx = new float[40];
    private final float[] by = new float[40];
    private final float[] bz = new float[40];
    private final float[] br = new float[40];
    private final int[] bc = new int[40];
    private final int[] beadOrder = new int[40];
    private int beads;

    GlassLoaders() {
        bounds.addCircle(0, 0, 94, Path.Direction.CW);
        pearl.setShader(new RadialGradient(-.32f, -.40f, 1.42f,
                new int[] {0xfaffffff, 0x54ffffff, 0x00ffffff, 0x40041222, 0xf0000613},
                new float[] {0, .15f, .40f, .67f, 1}, Shader.TileMode.CLAMP));
        shine.setShader(new LinearGradient(-1, -1, 1, 1,
                new int[] {0x00ffffff, 0xa0ffffff, 0x00ffffff, 0x10ffffff},
                new float[] {0, .2f, .42f, 1}, Shader.TileMode.CLAMP));
        shadow.setShader(new RadialGradient(0, 0, 1,
                new int[] {0x94000108, 0x00000108}, null, Shader.TileMode.CLAMP));
        edge.setStyle(Paint.Style.STROKE);
        edge.setStrokeJoin(Paint.Join.ROUND);
        edge.setStrokeCap(Paint.Cap.ROUND);
    }

    void draw(Canvas canvas, int index, float phase, int accent) {
        float t = (phase - (float) Math.floor(phase)) * TAU;
        int color = accent | 0xff000000;
        int save = canvas.save();
        canvas.clipPath(bounds);
        canvas.save();
        canvas.translate(0, 76);
        canvas.scale(47, 8);
        canvas.drawCircle(0, 0, 1, shadow);
        canvas.restore();
        switch (index) {
            case 0:
                mesh(canvas, jewel, 57, 0, -3, 0, .22f + .14f * sin(t), t, .12f, color, 255);
                beads = 0;
                for (int i = 0; i < 5; i++) {
                    float a = t + i * TAU / 5;
                    bead(73 * cos(a), 21 * sin(a) + 13, 30 * sin(a), 5.7f,
                            mix(color, 0xfff2fbff, .45f));
                }
                pearls(canvas);
                break;
            case 1:
                mesh(canvas, ring, 76, 0, 0, 0, .55f, t, .2f, color, 255);
                mesh(canvas, ring, 62, 0, 0, 0, 1.35f, -t, .65f, 0xffb8cedd, 255);
                mesh(canvas, ring, 46, 0, 0, 0, t, .8f, -.5f, color, 255);
                sphere(canvas, 0, 0, 18, 0, mix(color, 0xffe9faff, .45f));
                break;
            case 2:
                beads = 0;
                for (int i = 0; i < 10; i++) {
                    float a = t + i * TAU / 10;
                    bead(65 * cos(a), 44 * sin(a), 44 * sin(a),
                            12 + 2 * sin(a + t), i % 3 == 0 ? color : 0xffb8c9da);
                }
                pearls(canvas);
                sphere(canvas, 0, 0, 24, 0, mix(color, 0xffd7edff, .2f));
                break;
            case 3:
                for (int i = 0; i < 3; i++) {
                    float a = t + i * TAU / 3;
                    mesh(canvas, cube, 22, 47 * cos(a), 45 * sin(a), 18 * sin(a),
                            t * 2 + i, t + i, .2f, i == 1 ? 0xffbac7d9 : color, 239);
                }
                break;
            case 4:
                mesh(canvas, glass, 67, 0, 0, 0, .15f, .30f * sin(t), .08f,
                        mix(color, 0xffd5edff, .65f), 190);
                for (int i = 0; i < 4; i++) {
                    float a = t * .18f + i * TAU / 4;
                    rod(canvas, 38 * cos(a), -57, 20 * sin(a), 38 * cos(a), 57,
                            20 * sin(a), 2.6f, 0xffafbecb);
                }
                beads = 0;
                for (int i = 0; i < 15; i++) {
                    float f = (phase * 2f + i / 15f) % 1;
                    float y = -36 + 83 * f;
                    bead(3 * sin(i * 8.1f + t) * (.35f + f), y, 0,
                            2.1f + .8f * f, mix(color, 0xfff2dfb3, .55f));
                }
                pearls(canvas);
                break;
            case 5:
                mesh(canvas, turbine, 78, 0, 0, 0, .35f + .12f * sin(t), .2f, t,
                        color, 255);
                sphere(canvas, 0, 0, 22, 0, 0xffc0d2df);
                sphere(canvas, -2, -2, 10, 0, mix(color, 0xffeffaff, .3f));
                break;
            case 6:
                beads = 0;
                for (int i = 0; i < 10; i++) {
                    float a = t + i * .65f;
                    float y = -65 + i * 14.4f;
                    float x = 43 * sin(a), z = 32 * cos(a);
                    rod(canvas, x, y, z, -x, y, -z, 1.7f, 0xff8fa8c1);
                    bead(x, y, z, 8.8f, color);
                    bead(-x, y, -z, 8.8f, 0xffc6d9e5);
                }
                pearls(canvas);
                break;
            case 7:
                mesh(canvas, ribbon, 77, 0, 0, 0, .65f, t, .12f, color, 255);
                break;
            case 8:
                for (int pass = 0; pass < 2; pass++) {
                    for (int i = 0; i < 7; i++) {
                        float a = t + i * TAU / 7;
                        float z = 37 * sin(a);
                        if ((z < 0) != (pass == 0)) continue;
                        mesh(canvas, prism, 18, 59 * cos(a), 27 * sin(a), z,
                                .18f, -a, .12f * sin(t), i % 2 == 0 ? color : 0xffb9cedf, 255);
                    }
                }
                break;
            default:
                cradle(canvas, t, color);
                break;
        }
        canvas.restoreToCount(save);
    }

    private void cradle(Canvas c, float t, int color) {
        rod(c, -66, -56, -8, 66, -56, -8, 4, 0xffa8bfd0);
        rod(c, -66, -56, -8, -65, 55, -8, 3.6f, 0xff8299b4);
        rod(c, 66, -56, -8, 65, 55, -8, 3.6f, 0xff8299b4);
        rod(c, -69, 57, -8, 69, 57, -8, 5.5f, mix(color, 0xffb9cbdc, .5f));
        beads = 0;
        for (int i = 0; i < 5; i++) {
            float pivot = (i - 2) * 25;
            float angle = i == 0 ? -.55f * Math.max(0, sin(t))
                    : i == 4 ? .55f * Math.max(0, -sin(t)) : 0;
            float x = pivot + 66 * sin(angle), y = -52 + 66 * cos(angle);
            rod(c, pivot - 5, -52, -5, x, y, 0, .75f, 0xff95a9bc);
            rod(c, pivot + 5, -52, 5, x, y, 0, .75f, 0xffc8dbe6);
            bead(x, y, 0, 12.3f, i == 0 || i == 4 ? color : 0xffc4d6e2);
        }
        pearls(c);
    }

    private void bead(float x, float y, float z, float r, int color) {
        bx[beads] = x; by[beads] = y; bz[beads] = z;
        br[beads] = r; bc[beads] = color; beadOrder[beads] = beads;
        beads++;
    }

    private void pearls(Canvas c) {
        for (int i = 1; i < beads; i++) {
            int a = beadOrder[i], j = i - 1;
            while (j >= 0 && bz[beadOrder[j]] > bz[a]) {
                beadOrder[j + 1] = beadOrder[j]; j--;
            }
            beadOrder[j + 1] = a;
        }
        for (int i = 0; i < beads; i++) {
            int n = beadOrder[i]; sphere(c, bx[n], by[n], br[n], bz[n], bc[n]);
        }
    }

    private void sphere(Canvas c, float x, float y, float r, float z, int color) {
        float perspective = 320 / (320 - z);
        c.save(); c.translate(x * perspective, y * perspective);
        c.scale(r * perspective, r * perspective);
        fill.setColor(color); c.drawCircle(0, 0, 1, fill);
        c.drawCircle(0, 0, 1, pearl);
        c.drawCircle(0, 0, 1, shine);
        edge.setStrokeWidth(.045f); edge.setColor(0x90dff5ff);
        c.drawCircle(0, 0, .973f, edge);
        fill.setColor(0xb8ffffff); c.drawOval(-.46f, -.62f, -.12f, -.48f, fill);
        c.restore();
    }

    private void rod(Canvas c, float x, float y, float z, float x2, float y2, float z2,
            float thickness, int color) {
        float p = 320 / (320 - z), q = 320 / (320 - z2);
        edge.setStrokeWidth(thickness + 1.4f); edge.setColor(0xff0b1220);
        c.drawLine(x * p, y * p, x2 * q, y2 * q, edge);
        edge.setStrokeWidth(thickness); edge.setColor(color);
        c.drawLine(x * p, y * p, x2 * q, y2 * q, edge);
        edge.setStrokeWidth(Math.max(.5f, thickness * .2f)); edge.setColor(0xb4f2faff);
        c.drawLine(x * p - .5f, y * p - .6f, x2 * q - .5f, y2 * q - .6f, edge);
    }

    private void mesh(Canvas c, Mesh m, float size, float x, float y, float z,
            float ax, float ay, float az, int color, int alpha) {
        float sx = sin(ax), cx = cos(ax), sy = sin(ay), cy = cos(ay), sz = sin(az), cz = cos(az);
        for (int i = 0; i < m.vertices; i++) {
            float vx = m.xyz[i * 3], vy = m.xyz[i * 3 + 1], vz = m.xyz[i * 3 + 2];
            float yy = vy * cx - vz * sx, zz = vy * sx + vz * cx;
            float xx = vx * cy + zz * sy; zz = -vx * sy + zz * cy;
            tx[i] = (xx * cz - yy * sz) * size + x;
            ty[i] = (xx * sz + yy * cz) * size + y;
            tz[i] = zz * size + z;
            float p = 320 / (320 - tz[i]); px[i] = tx[i] * p; py[i] = ty[i] * p;
        }
        for (int i = 0; i < m.triangles; i++) {
            int a = m.indices[i * 3], b = m.indices[i * 3 + 1], d = m.indices[i * 3 + 2];
            depths[i] = tz[a] + tz[b] + tz[d]; order[i] = i;
        }
        for (int i = 1; i < m.triangles; i++) {
            int n = order[i], j = i - 1;
            while (j >= 0 && depths[order[j]] > depths[n]) { order[j + 1] = order[j]; j--; }
            order[j + 1] = n;
        }
        for (int k = 0; k < m.triangles; k++) {
            int n = order[k] * 3;
            int a = m.indices[n], b = m.indices[n + 1], d = m.indices[n + 2];
            float ux = tx[b] - tx[a], uy = ty[b] - ty[a], uz = tz[b] - tz[a];
            float vx = tx[d] - tx[a], vy = ty[d] - ty[a], vz = tz[d] - tz[a];
            float nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx;
            float length = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
            if (length < .0001f) continue;
            nx /= length; ny /= length; nz /= length;
            if (nz < 0) { nx = -nx; ny = -ny; nz = -nz; }
            float light = Math.max(0, -.37f * nx - .54f * ny + .75f * nz);
            float spec = Math.max(0, -.23f * nx - .33f * ny + .915f * nz);
            spec *= spec; spec *= spec; spec *= spec;
            int base = mix(0xff06101f, color, .19f + .66f * light);
            base = mix(base, 0xffeaf8ff, .12f * light + .72f * spec);
            fill.setColor((base & 0xffffff) | (alpha << 24));
            path.rewind(); path.moveTo(px[a], py[a]); path.lineTo(px[b], py[b]);
            path.lineTo(px[d], py[d]); path.close(); c.drawPath(path, fill);
            edge.setStrokeWidth(.32f); edge.setColor((Math.min(64, alpha / 6) << 24) | 0xc7edff);
            c.drawPath(path, edge);
        }
    }

    private static int mix(int a, int b, float f) {
        f = Math.max(0, Math.min(1, f));
        return Color.rgb((int) (Color.red(a) + (Color.red(b) - Color.red(a)) * f),
                (int) (Color.green(a) + (Color.green(b) - Color.green(a)) * f),
                (int) (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * f));
    }
    private static float sin(float v) { return (float) Math.sin(v); }
    private static float cos(float v) { return (float) Math.cos(v); }

    private static final class Mesh {
        final float[] xyz;
        final int[] indices;
        int vertices, triangles;
        Mesh(int v, int faces) { xyz = new float[v * 3]; indices = new int[faces * 3]; }
        void vertex(float x, float y, float z) {
            xyz[vertices * 3] = x; xyz[vertices * 3 + 1] = y; xyz[vertices * 3 + 2] = z; vertices++;
        }
        void face(int a, int b, int c) {
            indices[triangles * 3] = a; indices[triangles * 3 + 1] = b;
            indices[triangles * 3 + 2] = c; triangles++;
        }
        void quad(int a, int b, int c, int d) { face(a, b, c); face(a, c, d); }
    }

    private static Mesh jewel() {
        Mesh m = new Mesh(42, 72);
        float[] y = {-.98f, -.51f, -.24f, .16f, .46f, .98f};
        float[] radius = {.06f, .72f, .96f, .87f, .63f, .03f};
        for (int row = 0; row < 6; row++) for (int i = 0; i < 7; i++) {
            float a = i * TAU / 7 + (row % 2) * .10f;
            m.vertex(radius[row] * cos(a), y[row], radius[row] * sin(a));
        }
        for (int row = 0; row < 5; row++) for (int i = 0; i < 7; i++) {
            int j = (i + 1) % 7; m.quad(row * 7 + i, row * 7 + j, (row + 1) * 7 + j, (row + 1) * 7 + i);
        }
        return m;
    }

    private static Mesh torus() {
        int around = 40, tube = 8;
        Mesh m = new Mesh(around * tube, around * tube * 2);
        for (int i = 0; i < around; i++) for (int j = 0; j < tube; j++) {
            float a = i * TAU / around, b = j * TAU / tube, r = .88f + .09f * cos(b);
            m.vertex(r * cos(a), r * sin(a), .09f * sin(b));
        }
        for (int i = 0; i < around; i++) for (int j = 0; j < tube; j++)
            m.quad(i * tube + j, ((i + 1) % around) * tube + j,
                    ((i + 1) % around) * tube + (j + 1) % tube, i * tube + (j + 1) % tube);
        return m;
    }

    private static Mesh cube() {
        Mesh m = new Mesh(8, 12);
        for (int i = 0; i < 8; i++) m.vertex((i & 1) == 0 ? -.7f : .7f,
                (i & 2) == 0 ? -.7f : .7f, (i & 4) == 0 ? -.7f : .7f);
        m.quad(0, 1, 3, 2); m.quad(4, 6, 7, 5); m.quad(0, 4, 5, 1);
        m.quad(2, 3, 7, 6); m.quad(0, 2, 6, 4); m.quad(1, 5, 7, 3);
        return m;
    }

    private static Mesh prism() {
        Mesh m = new Mesh(8, 12);
        for (int row = 0; row < 2; row++) for (int i = 0; i < 4; i++) {
            float a = i * TAU / 4; m.vertex(.55f * cos(a), row == 0 ? -1.35f : 1.35f, .55f * sin(a));
        }
        for (int i = 0; i < 4; i++) m.quad(i, (i + 1) % 4, (i + 1) % 4 + 4, i + 4);
        m.quad(0, 3, 2, 1); m.quad(4, 5, 6, 7); return m;
    }

    private static Mesh ribbon() {
        int segments = 80;
        Mesh m = new Mesh(segments * 2, segments * 2);
        for (int i = 0; i < segments; i++) for (int side = 0; side < 2; side++) {
            float a = i * TAU / segments, w = side == 0 ? -.17f : .17f;
            float r = .76f + w * cos(a * 1.5f);
            m.vertex(r * cos(a), r * sin(a), w * sin(a * 1.5f) + .13f * sin(a * 3));
        }
        for (int i = 0; i < segments; i++) {
            int next = (i + 1) % segments;
            if (i == segments - 1) m.quad(i * 2, 1, 0, i * 2 + 1);
            else m.quad(i * 2, next * 2, next * 2 + 1, i * 2 + 1);
        }
        return m;
    }

    private static Mesh turbine() {
        Mesh m = new Mesh(8 * 12, 8 * 12);
        for (int blade = 0; blade < 8; blade++) {
            int first = m.vertices;
            for (int row = 0; row < 3; row++) for (int side = 0; side < 2; side++) {
                float r = .24f + row * .32f;
                float a = blade * TAU / 8 + row * .24f + side * (.21f + row * .045f);
                m.vertex(r * cos(a), r * sin(a), .11f * side + .04f * row);
            }
            m.quad(first, first + 2, first + 3, first + 1);
            m.quad(first + 2, first + 4, first + 5, first + 3);
        }
        return m;
    }

    private static Mesh glass() {
        int segments = 18, rows = 7;
        Mesh m = new Mesh(segments * rows, segments * (rows - 1) * 2);
        float[] radius = {.56f, .55f, .36f, .065f, .36f, .55f, .56f};
        for (int row = 0; row < rows; row++) for (int i = 0; i < segments; i++) {
            float a = i * TAU / segments;
            m.vertex(radius[row] * cos(a), -.9f + row * .30f, radius[row] * sin(a) * .55f);
        }
        for (int row = 0; row < rows - 1; row++) for (int i = 0; i < segments; i++) {
            int next = (i + 1) % segments;
            m.quad(row * segments + i, row * segments + next,
                    (row + 1) * segments + next, (row + 1) * segments + i);
        }
        return m;
    }
}
