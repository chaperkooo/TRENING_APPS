/* Maly renderer 3D (ray marching po polach odleglosci) dla postaci cwiczacej.
 * Kompiluje go automatycznie scene3d.py:  gcc -O3 -ffast-math -fopenmp -shared -fPIC
 *
 * Prymityw = 20 liczb: typ, material, grupa, wygladzenie, dane...
 *   typ 0: kapsula stozkowa  a(3) b(3) ra rb
 *   typ 1: elipsoida         c(3) ux(3) uy(3) uz(3) r(3)
 *   typ 2: zaokraglony box   c(3) ux(3) uy(3) uz(3) polowy(3) promien
 */
#include <math.h>
#include <stdlib.h>
#include <string.h>

#define STRIDE 20
#define TILE 16
#define MAXP 400

typedef struct { float x, y, z; } v3;

static inline v3 V(float x, float y, float z) { v3 r = {x, y, z}; return r; }
static inline v3 add(v3 a, v3 b) { return V(a.x + b.x, a.y + b.y, a.z + b.z); }
static inline v3 sub(v3 a, v3 b) { return V(a.x - b.x, a.y - b.y, a.z - b.z); }
static inline v3 mul(v3 a, float k) { return V(a.x * k, a.y * k, a.z * k); }
static inline float dot(v3 a, v3 b) { return a.x * b.x + a.y * b.y + a.z * b.z; }
static inline float len(v3 a) { return sqrtf(dot(a, a)); }
static inline v3 norm(v3 a) { float l = len(a); return l > 1e-6f ? mul(a, 1.0f / l) : V(0, 1, 0); }
static inline v3 cross(v3 a, v3 b) { return V(a.y * b.z - a.z * b.y, a.z * b.x - a.x * b.z, a.x * b.y - a.y * b.x); }
static inline v3 at(const float *p) { return V(p[0], p[1], p[2]); }
static inline float clampf(float x, float a, float b) { return x < a ? a : x > b ? b : x; }
static inline float sgn(float x) { return x > 0 ? 1.0f : x < 0 ? -1.0f : 0.0f; }

static float sd_prim(const float *p, v3 q) {
    int type = (int) p[0];
    const float *d = p + 4;
    if (type == 0) {
        v3 a = at(d), b = at(d + 3);
        float r1 = d[6], r2 = d[7];
        v3 ba = sub(b, a), pa = sub(q, a);
        float l2 = dot(ba, ba);
        float rr = r1 - r2, a2 = l2 - rr * rr;
        if (l2 < 1e-4f || a2 <= 0) {
            return len(pa) - (r1 > r2 ? r1 : r2);
        }
        float il2 = 1.0f / l2, y = dot(pa, ba), z = y - l2;
        v3 xv = sub(mul(pa, l2), mul(ba, y));
        float x2 = dot(xv, xv), y2 = y * y * l2, z2 = z * z * l2;
        float k = sgn(rr) * rr * rr * x2;
        if (sgn(z) * a2 * z2 > k) return sqrtf(x2 + z2) * il2 - r2;
        if (sgn(y) * a2 * y2 < k) return sqrtf(x2 + y2) * il2 - r1;
        return (sqrtf(x2 * a2 * il2) + y * rr) * il2 - r1;
    }
    v3 o = sub(q, at(d));
    v3 l = V(dot(o, at(d + 3)), dot(o, at(d + 6)), dot(o, at(d + 9)));
    v3 r = at(d + 12);
    if (type == 1) {
        v3 s = V(l.x / r.x, l.y / r.y, l.z / r.z);
        v3 t = V(s.x / r.x, s.y / r.y, s.z / r.z);
        float k0 = len(s), k1 = len(t);
        if (k1 < 1e-6f) return -fminf(r.x, fminf(r.y, r.z));
        return k0 * (k0 - 1.0f) / k1;
    }
    float rad = d[15];
    v3 b = V(fabsf(l.x) - r.x + rad, fabsf(l.y) - r.y + rad, fabsf(l.z) - r.z + rad);
    v3 m = V(fmaxf(b.x, 0), fmaxf(b.y, 0), fmaxf(b.z, 0));
    return len(m) + fminf(fmaxf(b.x, fmaxf(b.y, b.z)), 0) - rad;
}

/* Prymitywy jednej grupy leza obok siebie i sa laczone plynnie. */
static float scene(const float *P, const int *ids, int n, v3 q, int *material) {
    float best = 1e9f, grp = 1e9f, grp_near = 1e9f;
    int best_m = 0, grp_m = 0, current = -1;
    for (int i = 0; i < n; i++) {
        const float *p = P + STRIDE * ids[i];
        int g = (int) p[2];
        if (g != current) {
            if (grp < best) { best = grp; best_m = grp_m; }
            current = g;
            grp = 1e9f;
            grp_near = 1e9f;
        }
        float d = sd_prim(p, q), k = p[3];
        if (d < grp_near) { grp_near = d; grp_m = (int) p[1]; }
        if (k > 0 && grp < 1e8f) {
            float h = clampf(0.5f + 0.5f * (grp - d) / k, 0, 1);
            grp = grp + (d - grp) * h - k * h * (1 - h);
        } else {
            grp = fminf(grp, d);
        }
    }
    if (grp < best) { best = grp; best_m = grp_m; }
    if (material) *material = best_m;
    return best;
}

static void bound(const float *p, v3 *c, float *r) {
    const float *d = p + 4;
    if ((int) p[0] == 0) {
        v3 a = at(d), b = at(d + 3);
        *c = mul(add(a, b), 0.5f);
        *r = len(sub(b, a)) * 0.5f + fmaxf(d[6], d[7]);
    } else {
        *c = at(d);
        v3 h = at(d + 12);
        *r = (int) p[0] == 1 ? fmaxf(h.x, fmaxf(h.y, h.z)) : len(h);
    }
    *r += p[3];
}

static const float COL[][3] = {
    {22, 44, 84},     /* 0 cialo */
    {46, 86, 140},    /* 1 miesien nieaktywny */
    {255, 62, 36},    /* 2 miesien glowny */
    {255, 138, 28},   /* 3 pomocniczy */
    {236, 190, 70},   /* 4 w mniejszym stopniu */
    {70, 80, 100},    /* 5 metal */
    {40, 235, 255},   /* 6 neon */
    {24, 30, 46},     /* 7 ciemne tworzywo */
    {16, 40, 66},     /* 8 mata */
};

typedef struct { v3 eye, f, r, u, target; float dist, hh, accent[3]; } cam_t;

static void background(const cam_t *c, float sx, float sy, v3 dir, int floor_on, float *rgb, float *glow,
                       const float *P, int n) {
    float ny = sy / c->hh;                       /* -1 dol .. 1 gora */
    float nx = sx / c->hh;
    float rad = sqrtf(nx * nx * 0.55f + (ny - 0.05f) * (ny - 0.05f));
    float halo = expf(-rad * rad * 1.6f);
    float t = clampf(0.5f - 0.5f * ny, 0, 1);
    rgb[0] = 5 + 6 * t + halo * c->accent[0] * 0.20f;
    rgb[1] = 8 + 12 * t + halo * c->accent[1] * 0.20f;
    rgb[2] = 20 + 22 * t + halo * c->accent[2] * 0.22f;
    glow[0] = glow[1] = glow[2] = 0;
    if (!floor_on || dir.y > -1e-4f) return;
    float tf = (-0.8f - c->eye.y) / dir.y;
    if (tf <= 0) return;
    v3 h = add(c->eye, mul(dir, tf));
    float dx = h.x - c->target.x, dz = h.z - c->target.z;
    float rr = sqrtf(dx * dx + dz * dz);
    float fade = expf(-rr * rr / (2 * 62.0f * 62.0f));
    float px = tf / c->dist * c->hh * 0.0045f / fmaxf(0.12f, -dir.y);
    float gx = fabsf(fmodf(fabsf(dx) + 6.0f, 12.0f) - 6.0f);
    float gz = fabsf(fmodf(fabsf(dz) + 6.0f, 12.0f) - 6.0f);
    float line = fmaxf(clampf(1 - gx / (0.18f + px), 0, 1), clampf(1 - gz / (0.18f + px), 0, 1));
    float ring = clampf(1 - fabsf(rr - 54) / 0.9f, 0, 1) + 0.5f * clampf(1 - fabsf(rr - 60) / 0.45f, 0, 1);
    float shadow = 0;
    for (int i = 0; i < n; i++) {
        v3 bc;
        float br;
        if ((int) P[STRIDE * i + 1] == 8) continue;
        bound(P + STRIDE * i, &bc, &br);
        float ex = h.x - bc.x, ez = h.z - bc.z;
        float s = br * 0.75f + 1.5f;
        float height = fmaxf(0, bc.y);
        shadow += expf(-(ex * ex + ez * ez) / (s * s)) * expf(-height / 26.0f) * 0.20f;
    }
    shadow = clampf(shadow, 0, 0.75f);
    for (int k = 0; k < 3; k++) {
        float e = c->accent[k] * (line * 0.30f * fade + ring * 0.55f);
        rgb[k] = rgb[k] * (1 - 0.35f * fade) + c->accent[k] * 0.07f * fade;
        rgb[k] = rgb[k] * (1 - shadow) + e * (1 - shadow * 0.5f);
        glow[k] = c->accent[k] * ring * 0.30f;
    }
}

static void shade(const cam_t *c, v3 q, v3 n, v3 dir, int m, float ao, float *rgb, float *glow) {
    v3 L = norm(add(add(mul(c->r, -0.55f), mul(c->u, 0.75f)), mul(c->f, -0.45f)));
    v3 L2 = norm(add(add(mul(c->r, 0.9f), mul(c->u, 0.15f)), mul(c->f, 0.35f)));
    float diff = clampf(dot(n, L), 0, 1);
    float side = clampf(dot(n, L2), 0, 1);
    float facing = clampf(-dot(n, dir), 0, 1);
    float rim = powf(1 - facing, 2.4f);
    v3 H = norm(sub(L, dir));
    float spec = powf(clampf(dot(n, H), 0, 1), 40);
    const float *col = COL[m];
    float scan = 0.5f + 0.5f * sinf(q.y * 3.4f);
    glow[0] = glow[1] = glow[2] = 0;
    for (int k = 0; k < 3; k++) {
        float cyan = COL[6][k], magenta = k == 0 ? 190 : k == 1 ? 80 : 255;
        float v;
        if (m >= 2 && m <= 4) {                    /* swiecacy miesien */
            float hot = k == 0 ? 255 : k == 1 ? 230 : 190;
            float fibre = 0.90f + 0.10f * sinf((q.x + q.z) * 2.7f + q.y * 1.3f);
            v = col[k] * (0.50f + 0.55f * diff + 0.20f * facing) * fibre + hot * (spec * 0.55f + rim * 0.22f);
            glow[k] = col[k] * (m == 2 ? 0.62f : m == 3 ? 0.42f : 0.22f);
        } else if (m == 6) {
            v = col[k] * (0.75f + 0.35f * diff) + 255 * spec * 0.4f;
            glow[k] = col[k] * 0.6f;
        } else if (m == 5 || m == 7 || m == 8) {
            v = col[k] * (0.35f + 0.75f * diff + 0.25f * side) + 210 * spec * (m == 5 ? 0.8f : 0.2f)
                + cyan * rim * (m == 8 ? 0.15f : 0.45f);
        } else {                                   /* holograficzne cialo */
            v = col[k] * (0.45f + 0.80f * diff) + magenta * side * 0.20f + cyan * rim * (m == 1 ? 0.80f : 0.95f)
                + 200 * spec * 0.45f + cyan * scan * 0.035f;
            glow[k] = cyan * rim * rim * 0.22f;
        }
        rgb[k] = v * ao;
    }
}

/* cam: yaw, pitch, cel(3), wysokosc_widoku, odleglosc, akcent(3), podloga */
void render(const float *P, int n, const float *camv, int W, int H, unsigned char *rgb_out,
            unsigned char *glow_out) {
    cam_t c;
    float yaw = camv[0], pitch = camv[1];
    c.target = V(camv[2], camv[3], camv[4]);
    c.hh = camv[5] * 0.5f;
    c.dist = camv[6];
    c.accent[0] = camv[7];
    c.accent[1] = camv[8];
    c.accent[2] = camv[9];
    int floor_on = camv[10] > 0.5f;
    v3 back = V(sinf(yaw) * cosf(pitch), sinf(pitch), cosf(yaw) * cosf(pitch));
    c.eye = add(c.target, mul(back, c.dist));
    c.f = mul(back, -1);
    c.r = norm(cross(c.f, V(0, 1, 0)));
    c.u = cross(c.r, c.f);

    float *sx0 = malloc(sizeof(float) * n), *sy0 = malloc(sizeof(float) * n), *sr = malloc(sizeof(float) * n);
    float *z0 = malloc(sizeof(float) * n), *z1 = malloc(sizeof(float) * n);
    float pix = 2 * c.hh / H;
    for (int i = 0; i < n; i++) {
        v3 bc;
        float br;
        bound(P + STRIDE * i, &bc, &br);
        v3 v = sub(bc, c.eye);
        float depth = dot(v, c.f), k = c.dist / fmaxf(1.0f, depth);
        sx0[i] = (dot(v, c.r) * k) / pix + W * 0.5f;
        sy0[i] = H * 0.5f - (dot(v, c.u) * k) / pix;
        sr[i] = br * c.dist / fmaxf(1.0f, depth - br) / pix + 3;
        z0[i] = depth - br - 2;
        z1[i] = depth + br + 2;
    }

#pragma omp parallel for schedule(dynamic, 1)
    for (int ty = 0; ty < H; ty += TILE) {
        int ids[MAXP];
        for (int tx = 0; tx < W; tx += TILE) {
            int m = 0;
            float tmin = 1e9f, tmax = 0;
            for (int i = 0; i < n && m < MAXP; i++) {
                float nx = clampf(sx0[i], tx, tx + TILE), ny = clampf(sy0[i], ty, ty + TILE);
                float dx = sx0[i] - nx, dy = sy0[i] - ny;
                if (dx * dx + dy * dy <= sr[i] * sr[i]) {
                    ids[m++] = i;
                    tmin = fminf(tmin, z0[i]);
                    tmax = fmaxf(tmax, z1[i]);
                }
            }
            for (int y = ty; y < ty + TILE && y < H; y++) {
                for (int x = tx; x < tx + TILE && x < W; x++) {
                    float sx = (x + 0.5f - W * 0.5f) * pix, sy = (H * 0.5f - y - 0.5f) * pix;
                    v3 plane = add(c.target, add(mul(c.r, sx), mul(c.u, sy)));
                    v3 dir = norm(sub(plane, c.eye));
                    float col[3], gl[3];
                    int hit = 0;
                    float t = tmin, edge = 0;
                    if (m > 0) {
                        for (int s = 0; s < 90 && t < tmax * 1.1f; s++) {
                            v3 q = add(c.eye, mul(dir, t));
                            float d = scene(P, ids, m, q, 0);
                            if (d < 0.03f) { hit = 1; break; }
                            if (d < 2.5f) edge = fmaxf(edge, 1 - d / 2.5f);
                            t += d * 0.85f + 0.005f;
                        }
                    }
                    float floor_t = (floor_on && dir.y < -1e-4f) ? (-0.8f - c.eye.y) / dir.y : 1e9f;
                    if (hit && t < floor_t) {
                        v3 q = add(c.eye, mul(dir, t));
                        int mat;
                        scene(P, ids, m, q, &mat);
                        const float e = 0.06f;
                        float a = scene(P, ids, m, add(q, V(e, -e, -e)), 0);
                        float b = scene(P, ids, m, add(q, V(-e, -e, e)), 0);
                        float cc = scene(P, ids, m, add(q, V(-e, e, -e)), 0);
                        float d = scene(P, ids, m, add(q, V(e, e, e)), 0);
                        v3 nr = norm(V(a - b - cc + d, -a - b + cc + d, -a + b - cc + d));
                        float occ = scene(P, ids, m, add(q, mul(nr, 1.8f)), 0);
                        float ao = clampf(0.55f + 0.45f * occ / 1.8f, 0.55f, 1);
                        shade(&c, q, nr, dir, mat, ao, col, gl);
                    } else {
                        background(&c, sx, sy, dir, floor_on, col, gl, P, n);
                        float aura = powf(edge, 3);
                        col[0] += 14 * aura;
                        col[1] += 70 * aura;
                        col[2] += 95 * aura;
                    }
                    int o = (y * W + x) * 3;
                    for (int k = 0; k < 3; k++) {
                        rgb_out[o + k] = (unsigned char) clampf(col[k], 0, 255);
                        glow_out[o + k] = (unsigned char) clampf(gl[k], 0, 255);
                    }
                }
            }
        }
    }
    free(sx0);
    free(sy0);
    free(sr);
    free(z0);
    free(z1);
}
