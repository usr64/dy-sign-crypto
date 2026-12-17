package com.dysign.crypto;

import java.io.ByteArrayOutputStream;
import java.security.MessageDigest;
import java.util.Base64;

public final class Signer {
    static final int[] HASH_TABLE = {0xebb64faf, 0x7aadcc2, 0xcf3187bf, 0xe01138ff, 0x6d0bfcff, 0x5a30a3be, 0xb41ad638, 0x34180eb8, 0xf233eb6f, 0xb1a584cc, 0xccc30dc7, 0x47d1db51, 0xd55653de, 0x70a84fa1, 0x57473c12, 0xf76f0288, 0x2c077f0a, 0xda0dcad0, 0xfbb86f6c, 0xfdc4cf00, 0x688a020d, 0xe676c6a6, 0x8cd6338b, 0x1a3c8d0e, 0xcce8b06b, 0x6ad0ed0b, 0xa0522717, 0xdc71ac83, 0x2285db71, 0xd5b4dda6, 0x736f8650, 0x6560306c, 0x617ce2a6, 0xe423417e, 0xa40e143, 0x544e4032, 0x88dffb2a, 0x716c1ae0, 0x4c467a88, 0x5b23bb3, 0xe1d0b866, 0xbaa3dcb8, 0xae3374d3, 0xc3381a50, 0x1702f75b, 0xfe6da368, 0xf0b4cf48, 0x4e0ffbb8, 0x72aad10d, 0x26c53a3d, 0xf2bce0f6, 0xb4557581, 0x4a257fdd, 0x8c3182a2, 0xab0b3b86, 0x3d5dfb14, 0x4f103634, 0xd37b52d7, 0x444eff16, 0xeb0a33d1, 0x6ca86f6e, 0x284ba7, 0x8387cfa, 0x5fb37586};
    static final String SBOX_B64 = "+n0Ia5xZs0sEXznQOEqRmQBnpiCf9U2Ccybu3xhmgzOAAxn72f6uqqmwUsYL83klTni0NqxdGieeiNu9PGPsSRXBMB/cuFbUbM3KCUPINaPvHvSW0vwOcnuUhNHqRVpiAj/TEoE0K91+5ijypUYTATsh9mE3KSoN7Yyvv51cuyR2D3XkU4nhmI2xmmVwT1RMWKtub4sjxAcRDLrPoKSO2AU9FLLadMPX577Wf95IFj6FkKFVt3dCIsmGUC4X+WQxLJvxbRxEaOPpqJOXyzJX6+Vxaq3AzMfF/WAdoi1Hp+JRaV56zgpBtpWP97mH4DoGEIq1+FvV8LyS/3wvwugbQOwb2r26mJEMsiuDQTRn+wrYdrVGBVlhI3WQhyrjUBVMrLF5667llUcEaPCGPVGLD8qO5LlO8hKCvA7V9+8oJc9bXelqVQLhM76T5/WtnT45JKji+hdX0HoNCDDWuKON/QeaxB5uImSX0h2wv0VmP2zd2yeApxHcpsVS+MC2yFwAc2B7oBkTqsk1SEvTpM2fmfMQREBUfin0Bh+iq6EvPPavhWI2IX9e3yAas7Tm/3KEj2UmlFp36kN4x0rMLBRrxuh0U/zUHM4xcAMYjJY4MonxOl/X+alpt2M3WMI7w3HLnpIBigtNiJu7T21v4P6lSd5WFgntnMEt7oF92XzRLkJbTcGmXepE/UVOG6E/0YnhfS+q26utWcuxzpooyeD2cDlK1/8w9d28VzsRjbLuALbmGlp8+d7EzS6Au7lMpZ+ECMZvQmzwJ+eLOpxR+2chdUExp8ogQyq3v9l68rX4jCwjg0+PYKAEEzcU4wHFY2ZcdIHfWL1okD3SszT0GZMyKdZJrg1L2AeerB4tC0C4crp2EHGo5FYdSP7lwkeR2ocmnR+Ia8CYviUJlzOjhRZef9xuVOn3qcjow3fQgivsAmKKkg4+sA8F8/GWeDiGNhg8JM8KtFPMYWWkx5TVFX5t73kiNRJqjlIGVXtGZFCV4gzt0xcDopuZ6xz8r9Rzafpf9ywev8jh8592gHFIqpStZPuJxmDDMrNN0uBE3V+oscdoIzTJbRJ/t+sVvqnReJOgDJKk10fjisJwqyZBmnmn2BSFj8BvVtCMEbkuPOKdzw7eA11GPs04Qw8zWtkaZWwiO/wwpojqN6K0jY5RnNZA7vn4hPSul+nKCkVnVwQvg1zVxcSCtqORmB9KrJaBbssbCQivGJVJfVTt+hYxOtq4ZvWl8f4QAQZ0zGPffCgl9s6yT4vlvIdpu4YhBwA25wtQWZsc6GJYGWHyvSdeuh3mmUI9DSq13Fsp8C1MU3tqc04/df9LoTUXVXI5INOw/e8C7Hd+5CvbkMEFnnrUUmskEw==";
    static int[] SBOX_CACHE;

    static int[] sbox() {
        if (SBOX_CACHE == null) {
            byte[] b = Base64.getDecoder().decode(SBOX_B64);
            SBOX_CACHE = new int[b.length];
            for (int i = 0; i < b.length; i++) SBOX_CACHE[i] = b[i] & 255;
        }
        return SBOX_CACHE;
    }
    public static byte[] hexd(String s) {
        byte[] o = new byte[s.length() / 2];
        for (int i = 0; i < o.length; i++) o[i] = (byte) Integer.parseInt(s.substring(2 * i, 2 * i + 2), 16);
        return o;
    }
    public static String hexs(byte[] b) {
        StringBuilder sb = new StringBuilder();
        for (byte x : b) sb.append(String.format("%02x", x & 255));
        return sb.toString();
    }
    public static byte[] md5(byte[] d) {
        try { return MessageDigest.getInstance("MD5").digest(d); }
        catch (Exception e) { throw new RuntimeException(e); }
    }
    static byte[] le32(int v) { return new byte[]{(byte) v, (byte) (v >> 8), (byte) (v >> 16), (byte) (v >> 24)}; }
    static byte[] be32(int v) { return new byte[]{(byte) (v >> 24), (byte) (v >> 16), (byte) (v >> 8), (byte) v}; }
    static byte[] le64(long v) { byte[] o = new byte[8]; for (int i = 0; i < 8; i++) o[i] = (byte) (v >> (8 * i)); return o; }
    static int rol(int v, int n) { return Integer.rotateLeft(v, n); }
    static int ror(int v, int n) { return Integer.rotateRight(v, n); }
    static int p0(int x) { return x ^ Integer.rotateLeft(x, 9) ^ Integer.rotateLeft(x, 17); }
    static int p1(int x) { return x ^ Integer.rotateLeft(x, 15) ^ Integer.rotateLeft(x, 23); }

    public static byte[] sm3(byte[] data) {
        long bitLen = (long) data.length * 8L;
        ByteArrayOutputStream m = new ByteArrayOutputStream();
        m.write(data, 0, data.length);
        m.write(0x80);
        while (m.size() % 64 != 56) m.write(0);
        for (int i = 7; i >= 0; i--) m.write((int) ((bitLen >>> (8 * i)) & 255));
        byte[] msg = m.toByteArray();
        int[] v = {0x7380166F, 0x4914B2B9, 0x172442D7, 0xDA8A0600, 0xA96F30BC, 0x163138AA, 0xE38DEE4D, 0xB0FB0E4E};
        for (int blk = 0; blk < msg.length; blk += 64) {
            int[] w = new int[68];
            for (int j = 0; j < 16; j++)
                w[j] = ((msg[blk + 4 * j] & 255) << 24) | ((msg[blk + 4 * j + 1] & 255) << 16) | ((msg[blk + 4 * j + 2] & 255) << 8) | (msg[blk + 4 * j + 3] & 255);
            for (int j = 16; j < 68; j++)
                w[j] = p1(w[j - 16] ^ w[j - 9] ^ Integer.rotateLeft(w[j - 3], 15)) ^ Integer.rotateLeft(w[j - 13], 7) ^ w[j - 6];
            int[] w1 = new int[64];
            for (int j = 0; j < 64; j++) w1[j] = w[j] ^ w[j + 4];
            int a = v[0], b = v[1], c = v[2], d = v[3], e = v[4], f = v[5], g = v[6], h = v[7];
            for (int j = 0; j < 64; j++) {
                int t = j < 16 ? 0x79CC4519 : 0x7A879D8A;
                int ss1 = Integer.rotateLeft(Integer.rotateLeft(a, 12) + e + Integer.rotateLeft(t, j % 32), 7);
                int ss2 = ss1 ^ Integer.rotateLeft(a, 12);
                int tt1 = j < 16 ? a ^ b ^ c : (a & b) | (a & c) | (b & c);
                tt1 = tt1 + d + ss2 + w1[j];
                int tt2 = j < 16 ? e ^ f ^ g : (e & f) | ((~e) & g);
                tt2 = tt2 + h + ss1 + w[j];
                d = c; c = Integer.rotateLeft(b, 9); b = a; a = tt1;
                h = g; g = Integer.rotateLeft(f, 19); f = e; e = p0(tt2);
            }
            v[0] ^= a; v[1] ^= b; v[2] ^= c; v[3] ^= d; v[4] ^= e; v[5] ^= f; v[6] ^= g; v[7] ^= h;
        }
        byte[] out = new byte[32];
        for (int i = 0; i < 8; i++) { out[4 * i] = (byte) (v[i] >> 24); out[4 * i + 1] = (byte) (v[i] >> 16); out[4 * i + 2] = (byte) (v[i] >> 8); out[4 * i + 3] = (byte) v[i]; }
        return out;
    }

    static void wv(ByteArrayOutputStream o, long n) { while (n > 127) { o.write((int) ((n & 127) | 128)); n >>>= 7; } o.write((int) n); }
    static void pbS(ByteArrayOutputStream o, int tag, long v) { wv(o, ((long) tag) << 3); long z = v < 0 ? (-v) * 2 - 1 : v * 2; wv(o, z); }
    static void pbB(ByteArrayOutputStream o, int tag, byte[] b) { if (b.length == 0) return; wv(o, (((long) tag) << 3) | 2); wv(o, b.length); o.write(b, 0, b.length); }
    static void pbStr(ByteArrayOutputStream o, int tag, String s) { pbB(o, tag, s.getBytes(java.nio.charset.StandardCharsets.UTF_8)); }
    static void pbF(ByteArrayOutputStream o, int tag, float f) { wv(o, (((long) tag) << 3) | 5); int bits = Float.floatToIntBits(f); o.write(bits); o.write(bits >> 8); o.write(bits >> 16); o.write(bits >> 24); }

    static int getIv(int initial, byte[] data) {
        int v = initial;
        for (int i = 0; i < data.length; i++) {
            int du = data[i] & 255;
            if ((i & 1) == 0) v = (v >>> 4) ^ v ^ (v << 6) ^ du;
            else v = ~((v >>> 7) ^ v ^ (du | (v << 12)));
        }
        return v;
    }
    static int iv(byte[] q, byte[] b, int ts) { int v = getIv(0x20230928, q); v = getIv(v, b); return getIv(v, le32(ts)); }
    static int branch(byte[] q, byte[] b, int ts) { int h = iv(sm3(q), b, ts) & 15; return h % 3; }

    static int sumMd5(byte[] data) {
        int check = 0x20220420;
        for (int i = 0; i < 12; i++) {
            int temp = ((i & 1) == 0 ? (check >>> 3) : (check >>> 5)) ^ check;
            check = (i & 1) == 0 ? (data[i] & 255) ^ (check << 7) : ~((data[i] & 255) | (check << 11));
            check ^= temp;
        }
        return (check | 4) ^ 0x1000000;
    }

    static byte[] hashF13(byte[] query, byte[] bodyMd5, int ts) {
        int ivv = iv(query, bodyMd5, ts);
        int index = (ivv & 15) / 3;
        int[] ivv1s = {0xc4a78580, 0xb3c0fd39, 0xc58c5686, 0xc9aa3ba7, 0xf5a7adf2, 0x963c2ed1};
        int ivV1 = ivv1s[index];
        int count = ivV1 + ts;
        int[] tt = new int[64];
        for (int i = 0; i < 64; i++) tt[i] = ror(HASH_TABLE[i], (count + 1) & 255);
        int shift = (count + 2) & 7;
        int[] padv = {0xfa, 0x45, 0x61, 0xd7};
        byte[] pad = new byte[4];
        for (int i = 0; i < 4; i++) { int v = padv[i] | (padv[i] << 8); pad[i] = (byte) (v >> shift); }
        ByteArrayOutputStream od = new ByteArrayOutputStream();
        od.write(query, 0, query.length); od.write(bodyMd5, 0, bodyMd5.length);
        byte[] lts = le32(ts); od.write(lts, 0, 4); od.write(pad, 0, 4);
        byte[] tail = hexd("00000000000001a0"); od.write(tail, 0, tail.length);
        byte[] data = od.toByteArray();
        int n4 = data.length / 4;
        int[] di = new int[n4 + 112];
        for (int i = 0; i < n4; i++) di[i] = ((data[4 * i] & 255) << 24) | ((data[4 * i + 1] & 255) << 16) | ((data[4 * i + 2] & 255) << 8) | (data[4 * i + 3] & 255);
        for (int i = 0; i < 112; i++) {
            int x = di[i + 1], y = di[i + 14];
            di[i + n4] = di[i] + di[i + 9] + (rol(x, 14) ^ rol(x, 25) ^ (x >>> 3)) + (rol(y, 13) ^ rol(y, 15) ^ (y >>> 10));
        }
        int[] initial = {0x7aba4fc8, 0x67166507, 0x6403fa00, 0x340f512f, 984304912, (int)3005047866L, (int)2874125293L, (int)2152413264L};
        for (int i = 0; i < 8; i++) initial[i] = ror(initial[i], count);
        int[][] chosen = {
            {101, 5, 7, 6, 3, 2, 1, 0, 5, 4, 3},
            {96, 0, 6, 7, 5, 3, 2, 1, 5, 4, 4},
            {96, 7, 6, 2, 1, 4, 0, 5, 4, 3, 5},
            {99, 3, 6, 2, 4, 5, 1, 0, 0, 7, 6},
            {96, 0, 5, 6, 7, 3, 1, 2, 5, 4, 4},
            {100, 2, 0, 3, 5, 4, 6, 7, 2, 1, 5},
        };
        int[] c = chosen[index];
        int[] d = new int[16];
        System.arraycopy(initial, 0, d, 0, 8);
        for (int i = 0; i < c[0]; i++) {
            int base = ivV1 + i;
            int n1 = ((d[c[3]] ^ d[c[4]]) & d[c[1]]) ^ d[c[3]];
            int n2 = rol(d[c[1]], 26) ^ rol(d[c[1]], 21) ^ rol(d[c[1]], 7);
            int n4v = di[base & 127] + n1 + n2 + tt[base & 63] + d[c[5]];
            int n5 = rol(d[c[2]], 30) ^ rol(d[c[2]], 19) ^ rol(d[c[2]], 10);
            int n6 = (d[c[2]] & d[c[6]]) | ((d[c[2]] | d[c[6]]) & d[c[7]]);
            int old = d[c[9]];
            int removed = d[7];
            System.arraycopy(d, 0, d, 1, 7);
            d[0] = removed;
            d[c[10]] = n5 + n6 + n4v;
            d[c[8]] = old + n4v;
        }
        byte[] ret = new byte[32];
        for (int i = 0; i < 8; i++) { byte[] bb = be32(d[i] + initial[i]); System.arraycopy(bb, 0, ret, 4 * i, 4); }
        byte[] folded = new byte[16];
        for (int k = 0; k < 16; k++) folded[k] = (byte) (ret[k] ^ ret[k + 16]);
        byte[] out = new byte[20];
        System.arraycopy(folded, 0, out, 0, 16);
        byte[] sm = le32(sumMd5(folded));
        System.arraycopy(sm, 0, out, 16, 4);
        return out;
    }

    public static String gorgon(String query, byte[] body, int ts, int random) {
        byte[] qmd5 = md5(query.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        byte[] bmd5 = body != null ? md5(body) : new byte[16];
        ByteArrayOutputStream ib = new ByteArrayOutputStream();
        ib.write(qmd5, 0, 4); ib.write(bmd5, 0, 4); ib.write(new byte[4], 0, 4);
        byte[] lc = le32(67700483); ib.write(lc, 0, 4);
        byte[] t4 = be32(ts); ib.write(t4, 0, 4);
        byte[] input = ib.toByteArray();
        int[] key = {0x4a, 0x40, 0x16, (random >> 8) & 255, 0x47, 0x6c, 1, random & 255};
        int[] s = new int[256];
        for (int i = 0; i < 256; i++) s[i] = i;
        int j = 0;
        for (int i = 0; i < 256; i++) { j = (j + s[i] + key[i % 8]) & 255; s[i] = s[j]; }
        j = 0;
        byte[] out = new byte[input.length];
        for (int n = 0; n < input.length; n++) {
            int i = n + 1;
            j += s[i];
            int y = s[j & 255];
            s[i] = y;
            out[n] = (byte) ((input[n] & 255) ^ s[(y + y) & 255]);
        }
        for (int i = 0; i < out.length; i++) {
            int v = out[i] & 255;
            int value = ((v >>> 4) | (v << 4)) & 255;
            int nextv = out[i + 1 < out.length ? i + 1 : 0] & 255;
            int x = (nextv ^ value) & 255;
            int reversed = Integer.reverse(x) >>> 24;
            out[i] = (byte) ~(reversed ^ 20);
        }
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] head = hexd("8404"); o.write(head, 0, head.length);
        o.write(random); o.write(random >> 8); o.write(0x40); o.write(1);
        o.write(out, 0, out.length);
        return hexs(o.toByteArray());
    }

    static byte[] xmxor(byte[] data, byte[] key) {
        int n = data.length;
        int[] enc = new int[n];
        for (int i = 0; i < n; i++) {
            int at = (i * 4) & 28;
            int d0 = key[at] & 255, d1 = key[at + 1] & 255;
            int v = data[i] & 255;
            int d2 = ((((v << 4) | (v >>> 4)) & 255) + d0);
            d2 = (~d2) ^ d1;
            int t = d2 & 255;
            d2 = ((t << 3) | (t >>> 5)) & 255;
            d2 = (d2 + d1) & 255;
            d2 = (d2 ^ d0) & 255;
            enc[n - i - 1] = (~d2) & 255;
        }
        int last = enc[n - 1] ^ enc[n - 2];
        int first = enc[0];
        enc[0] = ((~last) + first) & 255;
        enc[1] = ((enc[0] ^ enc[n - 1] ^ 254) + enc[1]) & 255;
        enc[2] = (enc[2] + ((last - first) ^ ((((enc[1] << 3) | (enc[1] >>> 5)) & 255)) ^ 2)) & 255;
        for (int i = 0; i < n - 4; i++) {
            int t = enc[i + 2];
            int temp = ((((t << 3) | (t >>> 5)) & 255)) ^ enc[i + 1] ^ (i + 3);
            enc[i + 3] = ((~temp) + enc[i + 3]) & 255;
        }
        enc[n - 1] = enc[n - 1] ^ enc[n - 2];
        int sum = 0;
        for (int i = 1; i < n; i++) sum += enc[i];
        enc[0] = ((enc[0] ^ enc[1]) + sum) & 255;
        byte[] out = new byte[n];
        for (int i = 0; i < n; i++) out[i] = (byte) enc[i];
        return out;
    }

    static int xt(int x) { return ((x << 1) ^ ((x & 128) != 0 ? 0x1b : 0)) & 255; }

    static byte[] block(int[] fexp, int[] fbx, int[] fcon, int[] forder, byte[] val) {
        int[][] rows = new int[4][4];
        for (int i = 0; i < 4; i++) for (int j = 0; j < 4; j++) rows[i][j] = val[i * 4 + j] & 255;
        for (int i = 0; i < 4; i++) for (int j = 0; j < 4; j++) rows[i][j] ^= fexp[i * 4 + fcon[j]];
        for (int round = 1; round <= 2; round++) {
            for (int i = 0; i < 4; i++) for (int j = 0; j < 4; j++) rows[i][j] = fbx[rows[i][j]];
            int[][] before = new int[4][];
            for (int i = 0; i < 4; i++) before[i] = rows[i].clone();
            for (int i = 0; i < 4; i++) rows[i] = before[fcon[i]].clone();
            int[] flat = new int[16]; int k = 0;
            for (int i = 0; i < 4; i++) for (int j = 0; j < 4; j++) flat[k++] = rows[i][j];
            for (int i = 0; i < 16; i++) rows[i / 4][i % 4] = flat[forder[i]];
            if (round == 1) {
                for (int i = 0; i < 4; i++) { int[] old = rows[i].clone(); for (int j = 0; j < 4; j++) rows[i][j] = old[fcon[j]]; }
                for (int i = 0; i < 4; i++) {
                    int t = rows[0][i] ^ rows[1][i] ^ rows[2][i] ^ rows[3][i];
                    int u = rows[0][i];
                    rows[0][i] ^= t ^ xt(rows[0][i] ^ rows[1][i]);
                    rows[1][i] ^= t ^ xt(rows[1][i] ^ rows[2][i]);
                    rows[2][i] ^= t ^ xt(rows[2][i] ^ rows[3][i]);
                    rows[3][i] ^= t ^ xt(rows[3][i] ^ u);
                }
            }
            int off = round * 4;
            for (int i = 0; i < 4; i++) for (int j = 0; j < 4; j++) rows[i][j] ^= fexp[(off + i) * 4 + fcon[j]];
        }
        for (int i = 0; i < 4; i++) for (int j = 0; j < 4; j++) rows[i][j] ^= fexp[(4 + i) * 4 + j];
        byte[] out = new byte[16]; int k = 0;
        for (int i = 0; i < 4; i++) for (int j = 0; j < 4; j++) out[k++] = (byte) rows[i][j];
        return out;
    }

    static byte[] aesv3Encrypt(byte[] source, byte[] key, byte[] ivb, int ts) {
        int word = ts & 3;
        int[] sb = sbox();
        int[] bx = new int[256];
        for (int i = 0; i < 256; i++) bx[i] = sb[word * 256 + i];
        int[][] cons = {{1, 0, 2, 3}, {2, 0, 3, 1}, {0, 1, 3, 2}, {1, 0, 2, 3}};
        int[] con = cons[word];
        int[][] orders = {
            {0, 9, 14, 11, 4, 13, 2, 7, 8, 1, 6, 15, 12, 5, 10, 3},
            {0, 9, 14, 15, 4, 13, 2, 7, 8, 1, 6, 3, 12, 5, 10, 11},
            {0, 9, 14, 7, 4, 13, 2, 11, 8, 1, 6, 3, 12, 5, 10, 15},
            {0, 9, 14, 11, 4, 13, 2, 7, 8, 1, 6, 15, 12, 5, 10, 3}};
        int[] order = orders[word];
        int[] inits = {0xca025ddc, 0x823dc546, 0xc9420583, 0xc298225f};
        int initial = inits[word];
        int[] expanded = new int[48];
        byte[] base16 = le32(initial);
        for (int i = 0; i < 16; i++) expanded[i] = (base16[i % 4] ^ key[i % key.length]) & 255;
        int rounds = 8;
        for (int i = 4; i < 12; i++) {
            int at = 4 * (i - 1);
            int a = expanded[at], b = expanded[at + 1], c = expanded[at + 2], d = expanded[at + 3];
            if ((i & 3) == 0) {
                int t = ((initial >> (rounds & 24)) ^ bx[b]) & 255;
                b = bx[c]; c = bx[d]; d = bx[a]; a = t;
            }
            rounds += 2;
            expanded[at + 4] = a ^ expanded[at - 12];
            expanded[at + 5] = b ^ expanded[at - 11];
            expanded[at + 6] = c ^ expanded[at - 10];
            expanded[at + 7] = d ^ expanded[at - 9];
        }
        byte[] plaintext = new byte[32];
        int[] wire = {5, 6, 2, 4, 3, 1, 0, 7};
        int[] compact = {1, 6, 0, 7, 2, 4, 5, 3};
        for (int i = 0; i < 31; i++) for (int j = 0; j < 8; j++) {
            int bit = (((source[i * 8 + j] & 255) >>> wire[j]) & 1) << compact[j];
            plaintext[i] |= (byte) bit;
        }
        plaintext[31] = 1;
        byte[] x1 = new byte[16];
        for (int i = 0; i < 16; i++) x1[i] = (byte) (plaintext[i] ^ ivb[i]);
        byte[] first = block(expanded, bx, con, order, x1);
        byte[] x2 = new byte[16];
        for (int i = 0; i < 16; i++) x2[i] = (byte) (plaintext[16 + i] ^ first[i]);
        byte[] b2 = block(expanded, bx, con, order, x2);
        byte[] k32 = new byte[32];
        System.arraycopy(first, 0, k32, 0, 16); System.arraycopy(b2, 0, k32, 16, 16);
        byte[] out = source.clone();
        for (int i = 0; i < 31; i++) for (int j = 0; j < 8; j++) {
            int at = i * 8 + j;
            int bit = ((k32[i] & 255) >>> compact[j]) & 1;
            out[at] = (byte) ((((out[at] & 255) & ~(1 << wire[j])) | (bit << wire[j])));
        }
        byte[] res = new byte[out.length + 1];
        res[0] = k32[31];
        System.arraycopy(out, 0, res, 1, out.length);
        return res;
    }

    static String urlEncode(String s) {
        try {
            StringBuilder sb = new StringBuilder();
            byte[] bs = s.getBytes("UTF-8");
            for (byte b : bs) {
                int c = b & 255;
                if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '-' || c == '_' || c == '.' || c == '*') sb.append((char) c);
                else if (c == ' ') sb.append('+');
                else sb.append(String.format("%%%02X", c));
            }
            return sb.toString().replace("+", "%20").replace("%7E", "~");
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    public static final class Req { public String url; public java.util.LinkedHashMap<String, String> headers = new java.util.LinkedHashMap<>(); }

    public static final class S {
        public java.util.Map<String, String> device = new java.util.LinkedHashMap<>();
        public String processNonce = "";
        public long processStarted = 0;
        public long clockNow = 0;
        public boolean det = false;
        public long rngState = 17;
        public String aid = "8662";

        double rnd() {
            if (det) { rngState = (rngState * 1664525L + 1013904223L) & 0xffffffffL; return rngState / 4294967296.0; }
            return java.util.concurrent.ThreadLocalRandom.current().nextDouble();
        }
        int randint() { return (int) (long) (rnd() * 4294967296.0); }

        String dev(String k, String d) { return device.containsKey(k) && device.get(k) != null ? device.get(k) : d; }

        byte[] deviceProto() {

            String devType = dev("device_type", "25053RT47C");
            String devBrand = dev("device_brand", "Redmi");
            String devManu = dev("device_manufacturer", "Xiaomi");
            String osVer = dev("os_version", "16");
            int osApi = 36;
            try { osApi = Integer.parseInt(dev("os_api", "36")); } catch (Exception ignored) {}
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            pbS(o, 1, 1); pbS(o, 2, 2); pbStr(o, 3, aid);
            pbStr(o, 4, dev("device_id", ""));
            pbStr(o, 5, processNonce); pbStr(o, 6, "!noperm!");
            pbS(o, 7, -888888); pbS(o, 8, -888888); pbS(o, 9, 3); pbS(o, 10, -888888);
            pbStr(o, 11, "!notset!"); pbStr(o, 12, "Asia/Shanghai,8"); pbStr(o, 13, "zh_CN"); pbS(o, 14, 4);
            for (int t = 16; t <= 21; t++) pbF(o, t, 0f);
            pbStr(o, 22, osVer); pbS(o, 23, 41); pbS(o, 24, osApi);
            for (int t = 25; t <= 28; t++) pbS(o, t, processStarted);
            pbS(o, 29, -1); pbStr(o, 30, devType); pbStr(o, 31, devBrand);
            pbStr(o, 32, devType); pbStr(o, 33, devType); pbStr(o, 34, devManu);
            pbStr(o, 35, devBrand); pbStr(o, 36, devBrand); pbS(o, 38, 31);
            return o.toByteArray();
        }

        public String helios(int ts) {
            int random = randint();
            ByteArrayOutputStream d0 = new ByteArrayOutputStream();
            byte[] r4 = le32(random); d0.write(r4, 0, 4);
            byte[] a8662 = aid.getBytes(java.nio.charset.StandardCharsets.UTF_8); d0.write(a8662, 0, a8662.length);
            byte[] ascii = hexs(md5(d0.toByteArray())).getBytes(java.nio.charset.StandardCharsets.US_ASCII);
            long[] words = new long[4];
            for (int k2 = 0; k2 < 4; k2++) {
                long w = 0;
                for (int i = 0; i < 8; i++) w |= ((long) (ascii[k2 * 8 + i] & 255)) << (8 * i);
                words[k2] = w;
            }
            long[] table = new long[35];
            int tlen = 0;
            table[tlen++] = words[0];
            long b0 = words[0], b8 = words[1];

            java.util.ArrayDeque<Long> wq = new java.util.ArrayDeque<>();
            wq.add(words[2]); wq.add(words[3]);
            for (int i = 0; i < 34; i++) {
                long x8 = (Long.rotateRight(b8, 8) + b0) ^ (long) i;
                wq.add(x8);
                x8 = x8 ^ Long.rotateRight(b0, 61);
                table[tlen++] = x8;
                b0 = x8;
                b8 = wq.remove();
            }
            String license = "1588093228";
            String text = ts + "-" + license + "-" + aid;
            byte[] tb = text.getBytes(java.nio.charset.StandardCharsets.UTF_8);
            int padding = 16 - tb.length % 16;
            byte[] data = new byte[tb.length + padding];
            System.arraycopy(tb, 0, data, 0, tb.length);
            for (int i = tb.length; i < data.length; i++) data[i] = (byte) padding;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            out.write(r4, 0, 4);
            for (int at = 0; at < data.length; at += 16) {
                long a = 0, b = 0;
                for (int i = 0; i < 8; i++) { a |= ((long) (data[at + i] & 255)) << (8 * i); b |= ((long) (data[at + 8 + i] & 255)) << (8 * i); }
                for (int i = 0; i < 34; i++) {
                    b = table[i] ^ (a + Long.rotateRight(b, 8));
                    a = b ^ Long.rotateRight(a, 61);
                }
                byte[] la = le64(a), lb = le64(b); out.write(la, 0, 8); out.write(lb, 0, 8);
            }
            return Base64.getEncoder().encodeToString(out.toByteArray());
        }

        public String medusa(String url, byte[] body, int ts) {
            byte[] bodyMd5 = body != null ? md5(body) : new byte[16];
            String qs = url.contains("?") ? url.substring(url.indexOf('?') + 1) : "";
            byte[] query = qs.getBytes(java.nio.charset.StandardCharsets.UTF_8);
            byte[] querySm3 = sm3(query);
            byte[] queryBodyTs = hashF13(querySm3, bodyMd5, ts);
            ByteArrayOutputStream nested = new ByteArrayOutputStream();
            pbS(nested, 1, 111); pbS(nested, 2, 10); pbS(nested, 3, 694367); pbS(nested, 5, 586952199);
            long messageRand = randint() & 0xffffffffL;
            int envLaunch = (int) (rnd() * 21.0) + 100;
            int envPid = (int) (rnd() * 2000.0) + 10001;
            String version = dev("version_name", "");
            ByteArrayOutputStream env = new ByteArrayOutputStream();
            pbS(env, 1, envLaunch); pbS(env, 2, 146331399); pbS(env, 3, 146331396); pbS(env, 5, 7);
            pbStr(env, 6, "v04.09.07.03-bugfix"); pbS(env, 7, envPid);
            pbB(env, 12, deviceProto());
            ByteArrayOutputStream tsp = new ByteArrayOutputStream();
            pbS(tsp, 1, clockNow / 1000); pbS(tsp, 2, -2); pbS(tsp, 4, 200);
            pbB(env, 13, tsp.toByteArray());
            pbStr(env, 14, version);
            ByteArrayOutputStream qh = new ByteArrayOutputStream();
            qh.write(query, 0, query.length); qh.write(bodyMd5, 0, 16);
            byte[] none = "none".getBytes(java.nio.charset.StandardCharsets.UTF_8); qh.write(none, 0, none.length);
            byte[] queryHash = sm3(qh.toByteArray());
            ByteArrayOutputStream msg = new ByteArrayOutputStream();
            pbB(msg, 1, hexd("f7e85ffad7d7dc3bd62ac87057cf6118"));
            pbS(msg, 2, 3); pbS(msg, 3, messageRand); pbStr(msg, 4, aid);
            pbStr(msg, 5, device.containsKey("device_id") ? device.get("device_id") : "");
            pbStr(msg, 6, "1588093228"); pbStr(msg, 7, version); pbStr(msg, 8, "v04.09.07-ml-android");
            pbS(msg, 9, 67700483); pbB(msg, 10, hexd("4001000000000000"));
            pbS(msg, 12, ts); pbB(msg, 13, queryBodyTs); pbB(msg, 14, java.util.Arrays.copyOfRange(querySm3, 0, 6));
            pbB(msg, 15, nested.toByteArray()); pbStr(msg, 16, processNonce); pbS(msg, 17, ts);
            pbB(msg, 19, queryHash); pbStr(msg, 20, "none"); pbS(msg, 21, 312);
            pbB(msg, 23, env.toByteArray());
            pbStr(msg, 24, "{\"cmr\":16777216,\"cmr2\":16777216,\"un_h\":1879194040,\"vpn\":0,\"kd\":0,\"fkd\":3672518972,\"pd\":-1872573247,\"dyn\":\"\",\"do\":0,\"tk\":true}");
            int r = randint();
            byte[] signKey = hexd("8ebdfa3806ecc5cee79423e6029ed82540bc2218bb7eaef71cb691f7aa8aa2f5");
            ByteArrayOutputStream hh = new ByteArrayOutputStream();
            hh.write(signKey, 0, signKey.length); byte[] lr = le32(r); hh.write(lr, 0, 4); hh.write(signKey, 0, signKey.length);
            byte[] hash = sm3(hh.toByteArray());
            int d1 = (r >> 16) & 255;
            int sd = ~(((d1 << 11) | (r >>> 24)) ^ (d1 >> 5) ^ d1);
            byte[] seed = le32(sd);
            ByteArrayOutputStream tr = new ByteArrayOutputStream();
            tr.write(hexd("4001000000000000"), 0, 8);
            byte[] xm = xmxor(msg.toByteArray(), hash); tr.write(xm, 0, xm.length);
            byte[] transformed = tr.toByteArray();
            for (int i = 0; i < transformed.length / 2; i++) { byte t2 = transformed[i]; transformed[i] = transformed[transformed.length - 1 - i]; transformed[transformed.length - 1 - i] = t2; }
            for (int i = 0; i < transformed.length; i++) transformed[i] ^= seed[(~i) & 3];
            int check = (((querySm3[0] & 255) & 63) << 14) | 0x18000001 | (((queryBodyTs[0] & 255) & 63) << 8);
            ByteArrayOutputStream packed = new ByteArrayOutputStream();
            packed.write(0x35);
            packed.write(le32(randint()), 0, 4);
            packed.write(le32(check), 0, 4);
            packed.write(transformed, 0, transformed.length);
            packed.write((r >> 16) & 255); packed.write((r >> 24) & 255);
            byte[] enc = aesv3Encrypt(packed.toByteArray(), hexd("f1593376766ea98d34f31b057a9d5be4"), hexd("1fe109a4125283f418de9e051a969e12"), ts);
            byte[] vb = hexd("03000000f7e85ffad7d7dc3bd62ac87057cf6118");
            ByteArrayOutputStream prefix = new ByteArrayOutputStream();
            for (int i = 0; i < 20; i += 4) {
                int v = ((vb[i] & 255) | ((vb[i + 1] & 255) << 8) | ((vb[i + 2] & 255) << 16) | ((vb[i + 3] & 255) << 24)) ^ ts;
                prefix.write(le32(v), 0, 4);
            }
            ByteArrayOutputStream all = new ByteArrayOutputStream();
            byte[] pre = prefix.toByteArray(); all.write(pre, 0, pre.length);
            all.write(r & 255); all.write((r >> 8) & 255); all.write(0); all.write(1);
            all.write(enc, 0, enc.length);
            return Base64.getEncoder().encodeToString(all.toByteArray());
        }
    }

    public static Req sign(S sg, String base, java.util.LinkedHashMap<String, String> values, byte[] body, String ua, String passportSdk) {
        long now = sg.clockNow;
        int ts = (int) (now / 1000);
        long ticket = now;
        String q = "";
        for (int off = 0; off < 128; off++) {
            ticket = now + off;
            java.util.LinkedHashMap<String, String> vals = new java.util.LinkedHashMap<>(values);
            vals.put("ts", String.valueOf(ts));
            vals.put("_rticket", String.valueOf(ticket));
            StringBuilder sb = new StringBuilder();
            boolean first = true;
            for (java.util.Map.Entry<String, String> e : vals.entrySet()) {
                if (!first) sb.append('&');
                first = false;
                sb.append(urlEncode(e.getKey())).append('=').append(urlEncode(e.getValue()));
            }
            String s = sb.toString();
            byte[] bmd5 = body != null ? md5(body) : new byte[16];
            if (((iv(sm3(s.getBytes(java.nio.charset.StandardCharsets.UTF_8)), bmd5, ts) & 15) % 3) == 0) { q = s; break; }
        }
        Req r = new Req();
        r.url = base + "?" + q;
        int rnd = (int) (sg.rnd() * 65536.0);
        r.headers.put("User-Agent", ua);
        r.headers.put("Accept", "application/json; charset=utf-8,application/x-protobuf");
        r.headers.put("x-ss-req-ticket", String.valueOf(ticket));
        r.headers.put("x-tt-request-tag", "t=0;n=0");
        r.headers.put("passport-sdk-version", passportSdk);
        r.headers.put("sdk-version", "2");
        r.headers.put("x-xs-from-web", "0");
        r.headers.put("x-khronos", String.valueOf(ts));
        r.headers.put("x-ladon", Base64.getEncoder().encodeToString(be32(ts)));
        r.headers.put("x-argus", Base64.getEncoder().encodeToString(le32(ts)));
        r.headers.put("x-gorgon", gorgon(q, body, ts, rnd));
        r.headers.put("x-helios", sg.helios(ts));
        r.headers.put("x-medusa", sg.medusa(r.url, body, ts));
        r.headers.put("x-tt-dt", "");
        if (body != null) {
            r.headers.put("Content-Type", "application/json; charset=UTF-8");
            r.headers.put("x-vc-bdturing-sdk-version", "4.0.4.cn");
            r.headers.put("x-ss-stub", hexs(md5(body)).toUpperCase());
        }
        return r;
    }

}
