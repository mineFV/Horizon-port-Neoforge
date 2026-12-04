// fdlibm 5.3, Sun's freely distributable math library (https://www.netlib.org/fdlibm/), in Rust: the functions Java's
// StrictMath is defined by (its API: "the results of the well-known network library netlib's fdlibm 5.3"), which the
// translation also gives for Math's (the maintainer's choice, 2026-12-04). Each is the C function with the same double
// operations in the same order, so it rounds as fdlibm does; Rust never fuses a product and a sum. Ported by
// horizon-port-neoforge from e_acos.c, e_asin.c, e_atan2.c, e_cosh.c, e_exp.c, e_hypot.c, e_log.c, e_log10.c,
// e_pow.c, e_rem_pio2.c, e_sinh.c, k_cos.c, k_rem_pio2.c, k_sin.c, k_tan.c, s_atan.c, s_cbrt.c, s_copysign.c, s_cos.c,
// s_expm1.c, s_log1p.c, s_scalbn.c, s_sin.c, s_tan.c and s_tanh.c, as netlib serves them (downloaded 2026-12-04).
//
// Copyright (C) 1993 by Sun Microsystems, Inc. All rights reserved.
//
// Developed at SunSoft, a Sun Microsystems, Inc. business.
// Permission to use, copy, modify, and distribute this
// software is freely granted, provided that this notice
// is preserved.
//
// e_exp.c, e_pow.c, s_expm1.c:
// Copyright (C) 2004 by Sun Microsystems, Inc. All rights reserved.
//
// Permission to use, copy, modify, and distribute this
// software is freely granted, provided that this notice
// is preserved.
//
// k_tan.c:
// Copyright 2004 Sun Microsystems, Inc.  All Rights Reserved.
//
// Permission to use, copy, modify, and distribute this
// software is freely granted, provided that this notice
// is preserved.
#[allow(dead_code, non_upper_case_globals, clippy::all)]
mod jfdlibm {
    /// The high word of `x`, signed (fdlibm's `__HI`).
    fn hi(x: f64) -> i32 {
        (x.to_bits() >> 32) as i32
    }

    /// The low word of `x` (fdlibm's `__LO`).
    fn lo(x: f64) -> u32 {
        x.to_bits() as u32
    }

    /// `x` with its high word set, its low word kept (`__HI(x) = h`).
    fn set_hi(x: f64, h: i32) -> f64 {
        f64::from_bits(((h as u32 as u64) << 32) | (x.to_bits() & 0xffff_ffff))
    }

    /// `x` with its low word set, its high word kept (`__LO(x) = l`).
    fn set_lo(x: f64, l: u32) -> f64 {
        f64::from_bits((x.to_bits() & 0xffff_ffff_0000_0000) | l as u64)
    }

    /// s_fabs.c: the sign bit cleared.
    fn fabs(x: f64) -> f64 {
        f64::from_bits(x.to_bits() & 0x7fff_ffff_ffff_ffff)
    }

    /// s_copysign.c: `x` with `y`'s sign bit.
    fn copysign(x: f64, y: f64) -> f64 {
        f64::from_bits((x.to_bits() & 0x7fff_ffff_ffff_ffff) | (y.to_bits() & 0x8000_0000_0000_0000))
    }

    const one: f64 = 1.0;
    const zero: f64 = 0.0;
    const half: f64 = 5.00000000000000000000e-01;
    const huge: f64 = 1.0e+300;
    const tiny: f64 = 1.0e-300;
    const two54: f64 = 1.80143985094819840000e+16;
    const twom54: f64 = 5.55111512312578270212e-17;

    // ---- s_scalbn.c ----

    /// `x * 2^n`, computed by its exponent.
    fn scalbn(x0: f64, n: i32) -> f64 {
        let mut x = x0;
        let mut hx = hi(x);
        let lx = lo(x);
        let mut k = (hx & 0x7ff00000) >> 20;
        if k == 0 {
            if (lx | (hx & 0x7fffffff) as u32) == 0 {
                return x;
            }
            x *= two54;
            hx = hi(x);
            k = ((hx & 0x7ff00000) >> 20) - 54;
            if n < -50000 {
                return tiny * x;
            }
        }
        if k == 0x7ff {
            return x + x;
        }
        k = k.wrapping_add(n);
        if k > 0x7fe {
            return huge * copysign(huge, x);
        }
        if k > 0 {
            return set_hi(x, ((hx as u32 & 0x800fffff) | ((k << 20) as u32)) as i32);
        }
        if k <= -54 {
            if n > 50000 {
                return huge * copysign(huge, x);
            } else {
                return tiny * copysign(tiny, x);
            }
        }
        k += 54;
        x = set_hi(x, ((hx as u32 & 0x800fffff) | ((k << 20) as u32)) as i32);
        x * twom54
    }

    // ---- k_sin.c ----

    const S1: f64 = -1.66666666666666324348e-01;
    const S2: f64 = 8.33333333332248946124e-03;
    const S3: f64 = -1.98412698298579493134e-04;
    const S4: f64 = 2.75573137070700676789e-06;
    const S5: f64 = -2.50507602534068634195e-08;
    const S6: f64 = 1.58969099521155010221e-10;

    fn kernel_sin(x: f64, y: f64, iy: i32) -> f64 {
        let ix = hi(x) & 0x7fffffff;
        if ix < 0x3e400000 {
            if (x as i32) == 0 {
                return x;
            }
        }
        let z = x * x;
        let v = z * x;
        let r = S2 + z * (S3 + z * (S4 + z * (S5 + z * S6)));
        if iy == 0 {
            x + v * (S1 + z * r)
        } else {
            x - ((z * (half * y - v * r) - y) - v * S1)
        }
    }

    // ---- k_cos.c ----

    const C1: f64 = 4.16666666666666019037e-02;
    const C2: f64 = -1.38888888888741095749e-03;
    const C3: f64 = 2.48015872894767294178e-05;
    const C4: f64 = -2.75573143513906633035e-07;
    const C5: f64 = 2.08757232129817482790e-09;
    const C6: f64 = -1.13596475577881948265e-11;

    fn kernel_cos(x: f64, y: f64) -> f64 {
        let ix = hi(x) & 0x7fffffff;
        if ix < 0x3e400000 {
            if (x as i32) == 0 {
                return one;
            }
        }
        let z = x * x;
        let r = z * (C1 + z * (C2 + z * (C3 + z * (C4 + z * (C5 + z * C6)))));
        if ix < 0x3FD33333 {
            one - (0.5 * z - (z * r - x * y))
        } else {
            let qx = if ix > 0x3fe90000 { 0.28125 } else { set_lo(set_hi(0.0, ix - 0x00200000), 0) };
            let hz = 0.5 * z - qx;
            let a = one - qx;
            a - (hz - (z * r - x * y))
        }
    }

    // ---- k_tan.c ----

    const T: [f64; 13] = [
        3.33333333333334091986e-01,
        1.33333333333201242699e-01,
        5.39682539762260521377e-02,
        2.18694882948595424599e-02,
        8.86323982359930005737e-03,
        3.59207910759131235356e-03,
        1.45620945432529025516e-03,
        5.88041240820264096874e-04,
        2.46463134818469906812e-04,
        7.81794442939557092300e-05,
        7.14072491382608190305e-05,
        -1.85586374855275456654e-05,
        2.59073051863633712884e-05,
    ];
    const pio4: f64 = 7.85398163397448278999e-01;
    const pio4lo: f64 = 3.06161699786838301793e-17;

    fn kernel_tan(x0: f64, y0: f64, iy: i32) -> f64 {
        let (mut x, mut y) = (x0, y0);
        let hx = hi(x);
        let ix = hx & 0x7fffffff;
        if ix < 0x3e300000 {
            if (x as i32) == 0 {
                if ((ix as u32 | lo(x)) | (iy + 1) as u32) == 0 {
                    return one / fabs(x);
                } else if iy == 1 {
                    return x;
                } else {
                    let w = x + y;
                    let z = set_lo(w, 0);
                    let v = y - (z - x);
                    let a = -one / w;
                    let t = set_lo(a, 0);
                    let s = one + t * z;
                    return t + a * (s + t * v);
                }
            }
        }
        if ix >= 0x3FE59428 {
            if hx < 0 {
                x = -x;
                y = -y;
            }
            let z = pio4 - x;
            let w = pio4lo - y;
            x = z + w;
            y = 0.0;
        }
        let z = x * x;
        let w = z * z;
        let r = T[1] + w * (T[3] + w * (T[5] + w * (T[7] + w * (T[9] + w * T[11]))));
        let v = z * (T[2] + w * (T[4] + w * (T[6] + w * (T[8] + w * (T[10] + w * T[12])))));
        let s = z * x;
        let mut r = y + z * (s * (r + v) + y);
        r += T[0] * s;
        let w = x + r;
        if ix >= 0x3FE59428 {
            let v = iy as f64;
            return ((1 - ((hx >> 30) & 2)) as f64) * (v - 2.0 * (x - (w * w / (w + v) - r)));
        }
        if iy == 1 {
            w
        } else {
            let z = set_lo(w, 0);
            let v = r - (z - x);
            let a = -1.0 / w;
            let t = set_lo(a, 0);
            let s = 1.0 + t * z;
            t + a * (s + t * v)
        }
    }

    // ---- e_rem_pio2.c ----

    const two_over_pi: [i32; 66] = [
        0xA2F983, 0x6E4E44, 0x1529FC, 0x2757D1, 0xF534DD, 0xC0DB62, 0x95993C, 0x439041, 0xFE5163, 0xABDEBB, 0xC561B7,
        0x246E3A, 0x424DD2, 0xE00649, 0x2EEA09, 0xD1921C, 0xFE1DEB, 0x1CB129, 0xA73EE8, 0x8235F5, 0x2EBB44, 0x84E99C,
        0x7026B4, 0x5F7E41, 0x3991D6, 0x398353, 0x39F49C, 0x845F8B, 0xBDF928, 0x3B1FF8, 0x97FFDE, 0x05980F, 0xEF2F11,
        0x8B5A0A, 0x6D1F6D, 0x367ECF, 0x27CB09, 0xB74F46, 0x3F669E, 0x5FEA2D, 0x7527BA, 0xC7EBE5, 0xF17B3D, 0x0739F7,
        0x8A5292, 0xEA6BFB, 0x5FB11F, 0x8D5D08, 0x560330, 0x46FC7B, 0x6BABF0, 0xCFBC20, 0x9AF436, 0x1DA9E3, 0x91615E,
        0xE61B08, 0x659985, 0x5F14A0, 0x68408D, 0xFFD880, 0x4D7327, 0x310606, 0x1556CA, 0x73A8C9, 0x60E27B, 0xC08C6B,
    ];
    const npio2_hw: [i32; 32] = [
        0x3FF921FB, 0x400921FB, 0x4012D97C, 0x401921FB, 0x401F6A7A, 0x4022D97C, 0x4025FDBB, 0x402921FB, 0x402C463A,
        0x402F6A7A, 0x4031475C, 0x4032D97C, 0x40346B9C, 0x4035FDBB, 0x40378FDB, 0x403921FB, 0x403AB41B, 0x403C463A,
        0x403DD85A, 0x403F6A7A, 0x40407E4C, 0x4041475C, 0x4042106C, 0x4042D97C, 0x4043A28C, 0x40446B9C, 0x404534AC,
        0x4045FDBB, 0x4046C6CB, 0x40478FDB, 0x404858EB, 0x404921FB,
    ];
    const two24: f64 = 1.67772160000000000000e+07;
    const invpio2: f64 = 6.36619772367581382433e-01;
    const pio2_1: f64 = 1.57079632673412561417e+00;
    const pio2_1t: f64 = 6.07710050650619224932e-11;
    const pio2_2: f64 = 6.07710050630396597660e-11;
    const pio2_2t: f64 = 2.02226624879595063154e-21;
    const pio2_3: f64 = 2.02226624871116645580e-21;
    const pio2_3t: f64 = 8.47842766036889956997e-32;

    /// `x` reduced by the nearest multiple n of pi/2 into `y[0] + y[1]`; n.
    fn rem_pio2(x: f64, y: &mut [f64; 2]) -> i32 {
        let hx = hi(x);
        let ix = hx & 0x7fffffff;
        if ix <= 0x3fe921fb {
            y[0] = x;
            y[1] = 0.0;
            return 0;
        }
        if ix < 0x4002d97c {
            if hx > 0 {
                let mut z = x - pio2_1;
                if ix != 0x3ff921fb {
                    y[0] = z - pio2_1t;
                    y[1] = (z - y[0]) - pio2_1t;
                } else {
                    z -= pio2_2;
                    y[0] = z - pio2_2t;
                    y[1] = (z - y[0]) - pio2_2t;
                }
                return 1;
            } else {
                let mut z = x + pio2_1;
                if ix != 0x3ff921fb {
                    y[0] = z + pio2_1t;
                    y[1] = (z - y[0]) + pio2_1t;
                } else {
                    z += pio2_2;
                    y[0] = z + pio2_2t;
                    y[1] = (z - y[0]) + pio2_2t;
                }
                return -1;
            }
        }
        if ix <= 0x413921fb {
            let t = fabs(x);
            let n = (t * invpio2 + half) as i32;
            let fnn = n as f64;
            let mut r = t - fnn * pio2_1;
            let mut w = fnn * pio2_1t;
            if n < 32 && ix != npio2_hw[(n - 1) as usize] {
                y[0] = r - w;
            } else {
                let j = ix >> 20;
                y[0] = r - w;
                let mut i = j - ((hi(y[0]) >> 20) & 0x7ff);
                if i > 16 {
                    let t = r;
                    w = fnn * pio2_2;
                    r = t - w;
                    w = fnn * pio2_2t - ((t - r) - w);
                    y[0] = r - w;
                    i = j - ((hi(y[0]) >> 20) & 0x7ff);
                    if i > 49 {
                        let t = r;
                        w = fnn * pio2_3;
                        r = t - w;
                        w = fnn * pio2_3t - ((t - r) - w);
                        y[0] = r - w;
                    }
                }
            }
            y[1] = (r - y[0]) - w;
            if hx < 0 {
                y[0] = -y[0];
                y[1] = -y[1];
                return -n;
            }
            return n;
        }
        if ix >= 0x7ff00000 {
            y[0] = x - x;
            y[1] = y[0];
            return 0;
        }
        // z = scalbn(|x|, ilogb(x) - 23)
        let e0 = (ix >> 20) - 1046;
        let mut z = set_hi(set_lo(0.0, lo(x)), ix - (e0 << 20));
        let mut tx = [0.0f64; 3];
        for i in 0..2 {
            tx[i] = (z as i32) as f64;
            z = (z - tx[i]) * two24;
        }
        tx[2] = z;
        let mut nx = 3;
        while tx[nx - 1] == zero {
            nx -= 1;
        }
        let n = kernel_rem_pio2(&tx, y, e0, nx as i32);
        if hx < 0 {
            y[0] = -y[0];
            y[1] = -y[1];
            return -n;
        }
        n
    }

    // ---- k_rem_pio2.c, for prec 2 (53 bits: what e_rem_pio2.c asks) ----

    const PIo2: [f64; 8] = [
        1.57079625129699707031e+00,
        7.54978941586159635335e-08,
        5.39030252995776476554e-15,
        3.28200341580791294123e-22,
        1.27065575308067607349e-29,
        1.22933308981111328932e-36,
        2.73370053816464559624e-44,
        2.16741683877804819444e-51,
    ];
    const twon24: f64 = 5.96046447753906250000e-08;

    fn kernel_rem_pio2(x: &[f64; 3], y: &mut [f64; 2], e0: i32, nx: i32) -> i32 {
        let ipio2 = &two_over_pi;
        let mut iq = [0i32; 20];
        let mut f = [0.0f64; 20];
        let mut fq = [0.0f64; 20];
        let mut q = [0.0f64; 20];
        // init_jk[2]
        let jk: i32 = 4;
        let jp = jk;
        let jx = nx - 1;
        let mut jv = (e0 - 3) / 24;
        if jv < 0 {
            jv = 0;
        }
        let mut q0 = e0 - 24 * (jv + 1);
        let mut j = jv - jx;
        let m = jx + jk;
        for i in 0..=m {
            f[i as usize] = if j < 0 { zero } else { ipio2[j as usize] as f64 };
            j += 1;
        }
        for i in 0..=jk {
            let mut fw = 0.0;
            for j in 0..=jx {
                fw += x[j as usize] * f[(jx + i - j) as usize];
            }
            q[i as usize] = fw;
        }
        let mut jz = jk;
        let mut z;
        let mut n;
        let mut ih;
        loop {
            // distill q[] into iq[] reversingly
            let mut i = 0;
            let mut j = jz;
            z = q[jz as usize];
            while j > 0 {
                let fw = ((twon24 * z) as i32) as f64;
                iq[i as usize] = (z - two24 * fw) as i32;
                z = q[(j - 1) as usize] + fw;
                i += 1;
                j -= 1;
            }
            // compute n
            z = scalbn(z, q0);
            z -= 8.0 * (z * 0.125).floor();
            n = z as i32;
            z -= n as f64;
            ih = 0;
            if q0 > 0 {
                let i = iq[(jz - 1) as usize] >> (24 - q0);
                n += i;
                iq[(jz - 1) as usize] -= i << (24 - q0);
                ih = iq[(jz - 1) as usize] >> (23 - q0);
            } else if q0 == 0 {
                ih = iq[(jz - 1) as usize] >> 23;
            } else if z >= 0.5 {
                ih = 2;
            }
            if ih > 0 {
                n += 1;
                let mut carry = 0;
                for i in 0..jz {
                    let j = iq[i as usize];
                    if carry == 0 {
                        if j != 0 {
                            carry = 1;
                            iq[i as usize] = 0x1000000 - j;
                        }
                    } else {
                        iq[i as usize] = 0xffffff - j;
                    }
                }
                if q0 > 0 {
                    match q0 {
                        1 => iq[(jz - 1) as usize] &= 0x7fffff,
                        2 => iq[(jz - 1) as usize] &= 0x3fffff,
                        _ => {}
                    }
                }
                if ih == 2 {
                    z = one - z;
                    if carry != 0 {
                        z -= scalbn(one, q0);
                    }
                }
            }
            // check if recomputation is needed
            if z == zero {
                let mut j = 0;
                let mut i = jz - 1;
                while i >= jk {
                    j |= iq[i as usize];
                    i -= 1;
                }
                if j == 0 {
                    let mut k = 1;
                    while iq[(jk - k) as usize] == 0 {
                        k += 1;
                    }
                    for i in (jz + 1)..=(jz + k) {
                        f[(jx + i) as usize] = ipio2[(jv + i) as usize] as f64;
                        let mut fw = 0.0;
                        for j in 0..=jx {
                            fw += x[j as usize] * f[(jx + i - j) as usize];
                        }
                        q[i as usize] = fw;
                    }
                    jz += k;
                    continue;
                }
            }
            break;
        }
        // chop off zero terms
        if z == 0.0 {
            jz -= 1;
            q0 -= 24;
            while iq[jz as usize] == 0 {
                jz -= 1;
                q0 -= 24;
            }
        } else {
            // break z into 24-bit if necessary
            z = scalbn(z, -q0);
            if z >= two24 {
                let fw = ((twon24 * z) as i32) as f64;
                iq[jz as usize] = (z - two24 * fw) as i32;
                jz += 1;
                q0 += 24;
                iq[jz as usize] = fw as i32;
            } else {
                iq[jz as usize] = z as i32;
            }
        }
        // convert integer "bit" chunk to floating-point value
        let mut fw = scalbn(one, q0);
        let mut i = jz;
        while i >= 0 {
            q[i as usize] = fw * (iq[i as usize] as f64);
            fw *= twon24;
            i -= 1;
        }
        // compute PIo2[0,...,jp]*q[jz,...,0]
        let mut i = jz;
        while i >= 0 {
            let mut fw = 0.0;
            let mut k = 0;
            while k <= jp && k <= jz - i {
                fw += PIo2[k as usize] * q[(i + k) as usize];
                k += 1;
            }
            fq[(jz - i) as usize] = fw;
            i -= 1;
        }
        // compress fq[] into y[] (prec 2)
        let mut fw = 0.0;
        let mut i = jz;
        while i >= 0 {
            fw += fq[i as usize];
            i -= 1;
        }
        y[0] = if ih == 0 { fw } else { -fw };
        fw = fq[0] - fw;
        for i in 1..=jz {
            fw += fq[i as usize];
        }
        y[1] = if ih == 0 { fw } else { -fw };
        n & 7
    }

    // ---- s_sin.c, s_cos.c, s_tan.c ----

    pub fn sin(x: f64) -> f64 {
        let ix = hi(x) & 0x7fffffff;
        if ix <= 0x3fe921fb {
            return kernel_sin(x, 0.0, 0);
        } else if ix >= 0x7ff00000 {
            return x - x;
        }
        let mut y = [0.0f64; 2];
        let n = rem_pio2(x, &mut y);
        match n & 3 {
            0 => kernel_sin(y[0], y[1], 1),
            1 => kernel_cos(y[0], y[1]),
            2 => -kernel_sin(y[0], y[1], 1),
            _ => -kernel_cos(y[0], y[1]),
        }
    }

    pub fn cos(x: f64) -> f64 {
        let ix = hi(x) & 0x7fffffff;
        if ix <= 0x3fe921fb {
            return kernel_cos(x, 0.0);
        } else if ix >= 0x7ff00000 {
            return x - x;
        }
        let mut y = [0.0f64; 2];
        let n = rem_pio2(x, &mut y);
        match n & 3 {
            0 => kernel_cos(y[0], y[1]),
            1 => -kernel_sin(y[0], y[1], 1),
            2 => -kernel_cos(y[0], y[1]),
            _ => kernel_sin(y[0], y[1], 1),
        }
    }

    pub fn tan(x: f64) -> f64 {
        let ix = hi(x) & 0x7fffffff;
        if ix <= 0x3fe921fb {
            return kernel_tan(x, 0.0, 1);
        } else if ix >= 0x7ff00000 {
            return x - x;
        }
        let mut y = [0.0f64; 2];
        let n = rem_pio2(x, &mut y);
        kernel_tan(y[0], y[1], 1 - ((n & 1) << 1))
    }

    // ---- s_atan.c ----

    const atanhi: [f64; 4] = [4.63647609000806093515e-01, 7.85398163397448278999e-01, 9.82793723247329054082e-01, 1.57079632679489655800e+00];
    const atanlo: [f64; 4] = [2.26987774529616870924e-17, 3.06161699786838301793e-17, 1.39033110312309984516e-17, 6.12323399573676603587e-17];
    const aT: [f64; 11] = [
        3.33333333333329318027e-01,
        -1.99999999998764832476e-01,
        1.42857142725034663711e-01,
        -1.11111104054623557880e-01,
        9.09088713343650656196e-02,
        -7.69187620504482999495e-02,
        6.66107313738753120669e-02,
        -5.83357013379057348645e-02,
        4.97687799461593236017e-02,
        -3.65315727442169155270e-02,
        1.62858201153657823623e-02,
    ];

    pub fn atan(x0: f64) -> f64 {
        let mut x = x0;
        let hx = hi(x);
        let ix = hx & 0x7fffffff;
        let id: i32;
        if ix >= 0x44100000 {
            if ix > 0x7ff00000 || (ix == 0x7ff00000 && lo(x) != 0) {
                return x + x;
            }
            if hx > 0 {
                return atanhi[3] + atanlo[3];
            } else {
                return -atanhi[3] - atanlo[3];
            }
        }
        if ix < 0x3fdc0000 {
            if ix < 0x3e200000 {
                if huge + x > one {
                    return x;
                }
            }
            id = -1;
        } else {
            x = fabs(x);
            if ix < 0x3ff30000 {
                if ix < 0x3fe60000 {
                    id = 0;
                    x = (2.0 * x - one) / (2.0 + x);
                } else {
                    id = 1;
                    x = (x - one) / (x + one);
                }
            } else if ix < 0x40038000 {
                id = 2;
                x = (x - 1.5) / (one + 1.5 * x);
            } else {
                id = 3;
                x = -1.0 / x;
            }
        }
        let z = x * x;
        let w = z * z;
        let s1 = z * (aT[0] + w * (aT[2] + w * (aT[4] + w * (aT[6] + w * (aT[8] + w * aT[10])))));
        let s2 = w * (aT[1] + w * (aT[3] + w * (aT[5] + w * (aT[7] + w * aT[9]))));
        if id < 0 {
            x - x * (s1 + s2)
        } else {
            let z = atanhi[id as usize] - ((x * (s1 + s2) - atanlo[id as usize]) - x);
            if hx < 0 { -z } else { z }
        }
    }

    // ---- e_atan2.c ----

    const pi_o_4: f64 = 7.8539816339744827900E-01;
    const pi_o_2: f64 = 1.5707963267948965580E+00;
    const pi: f64 = 3.1415926535897931160E+00;
    const pi_lo: f64 = 1.2246467991473531772E-16;

    pub fn atan2(y: f64, x: f64) -> f64 {
        let hx = hi(x);
        let ix = hx & 0x7fffffff;
        let lx = lo(x);
        let hy = hi(y);
        let iy = hy & 0x7fffffff;
        let ly = lo(y);
        if (ix as u32 | ((lx | lx.wrapping_neg()) >> 31)) > 0x7ff00000 || (iy as u32 | ((ly | ly.wrapping_neg()) >> 31)) > 0x7ff00000 {
            return x + y;
        }
        if (hx.wrapping_sub(0x3ff00000) as u32 | lx) == 0 {
            return atan(y);
        }
        let m = ((hy >> 31) & 1) | ((hx >> 30) & 2);
        if (iy as u32 | ly) == 0 {
            match m {
                0 | 1 => return y,
                2 => return pi + tiny,
                _ => return -pi - tiny,
            }
        }
        if (ix as u32 | lx) == 0 {
            return if hy < 0 { -pi_o_2 - tiny } else { pi_o_2 + tiny };
        }
        if ix == 0x7ff00000 {
            if iy == 0x7ff00000 {
                return match m {
                    0 => pi_o_4 + tiny,
                    1 => -pi_o_4 - tiny,
                    2 => 3.0 * pi_o_4 + tiny,
                    _ => -3.0 * pi_o_4 - tiny,
                };
            } else {
                return match m {
                    0 => zero,
                    1 => -zero,
                    2 => pi + tiny,
                    _ => -pi - tiny,
                };
            }
        }
        if iy == 0x7ff00000 {
            return if hy < 0 { -pi_o_2 - tiny } else { pi_o_2 + tiny };
        }
        let k = (iy - ix) >> 20;
        let z = if k > 60 {
            pi_o_2 + 0.5 * pi_lo
        } else if hx < 0 && k < -60 {
            0.0
        } else {
            atan(fabs(y / x))
        };
        match m {
            0 => z,
            1 => set_hi(z, hi(z) ^ (0x80000000u32 as i32)),
            2 => pi - (z - pi_lo),
            _ => (z - pi_lo) - pi,
        }
    }

    // ---- e_asin.c, e_acos.c ----

    const pio2_hi: f64 = 1.57079632679489655800e+00;
    const pio2_lo: f64 = 6.12323399573676603587e-17;
    const pio4_hi: f64 = 7.85398163397448278999e-01;
    const pS0: f64 = 1.66666666666666657415e-01;
    const pS1: f64 = -3.25565818622400915405e-01;
    const pS2: f64 = 2.01212532134862925881e-01;
    const pS3: f64 = -4.00555345006794114027e-02;
    const pS4: f64 = 7.91534994289814532176e-04;
    const pS5: f64 = 3.47933107596021167570e-05;
    const qS1: f64 = -2.40339491173441421878e+00;
    const qS2: f64 = 2.02094576023350569471e+00;
    const qS3: f64 = -6.88283971605453293030e-01;
    const qS4: f64 = 7.70381505559019352791e-02;

    pub fn asin(x: f64) -> f64 {
        let hx = hi(x);
        let ix = hx & 0x7fffffff;
        if ix >= 0x3ff00000 {
            if ((ix - 0x3ff00000) as u32 | lo(x)) == 0 {
                return x * pio2_hi + x * pio2_lo;
            }
            return (x - x) / (x - x);
        } else if ix < 0x3fe00000 {
            if ix < 0x3e400000 {
                if huge + x > one {
                    return x;
                }
            }
            let t = x * x;
            let p = t * (pS0 + t * (pS1 + t * (pS2 + t * (pS3 + t * (pS4 + t * pS5)))));
            let q = one + t * (qS1 + t * (qS2 + t * (qS3 + t * qS4)));
            let w = p / q;
            return x + x * w;
        }
        let w = one - fabs(x);
        let mut t = w * 0.5;
        let mut p = t * (pS0 + t * (pS1 + t * (pS2 + t * (pS3 + t * (pS4 + t * pS5)))));
        let mut q = one + t * (qS1 + t * (qS2 + t * (qS3 + t * qS4)));
        let s = t.sqrt();
        if ix >= 0x3FEF3333 {
            let w = p / q;
            t = pio2_hi - (2.0 * (s + s * w) - pio2_lo);
        } else {
            let w = set_lo(s, 0);
            let c = (t - w * w) / (s + w);
            let r = p / q;
            p = 2.0 * s * r - (pio2_lo - 2.0 * c);
            q = pio4_hi - 2.0 * w;
            t = pio4_hi - (p - q);
        }
        if hx > 0 { t } else { -t }
    }

    pub fn acos(x: f64) -> f64 {
        let hx = hi(x);
        let ix = hx & 0x7fffffff;
        if ix >= 0x3ff00000 {
            if ((ix - 0x3ff00000) as u32 | lo(x)) == 0 {
                if hx > 0 {
                    return 0.0;
                } else {
                    return pi + 2.0 * pio2_lo;
                }
            }
            return (x - x) / (x - x);
        }
        if ix < 0x3fe00000 {
            if ix <= 0x3c600000 {
                return pio2_hi + pio2_lo;
            }
            let z = x * x;
            let p = z * (pS0 + z * (pS1 + z * (pS2 + z * (pS3 + z * (pS4 + z * pS5)))));
            let q = one + z * (qS1 + z * (qS2 + z * (qS3 + z * qS4)));
            let r = p / q;
            pio2_hi - (x - (pio2_lo - x * r))
        } else if hx < 0 {
            let z = (one + x) * 0.5;
            let p = z * (pS0 + z * (pS1 + z * (pS2 + z * (pS3 + z * (pS4 + z * pS5)))));
            let q = one + z * (qS1 + z * (qS2 + z * (qS3 + z * qS4)));
            let s = z.sqrt();
            let r = p / q;
            let w = r * s - pio2_lo;
            pi - 2.0 * (s + w)
        } else {
            let z = (one - x) * 0.5;
            let s = z.sqrt();
            let df = set_lo(s, 0);
            let c = (z - df * df) / (s + df);
            let p = z * (pS0 + z * (pS1 + z * (pS2 + z * (pS3 + z * (pS4 + z * pS5)))));
            let q = one + z * (qS1 + z * (qS2 + z * (qS3 + z * qS4)));
            let r = p / q;
            let w = r * s + c;
            2.0 * (df + w)
        }
    }

    // ---- e_exp.c ----

    const halF: [f64; 2] = [0.5, -0.5];
    const twom1000: f64 = 9.33263618503218878990e-302;
    const o_threshold: f64 = 7.09782712893383973096e+02;
    const u_threshold: f64 = -7.45133219101941108420e+02;
    const ln2HI: [f64; 2] = [6.93147180369123816490e-01, -6.93147180369123816490e-01];
    const ln2LO: [f64; 2] = [1.90821492927058770002e-10, -1.90821492927058770002e-10];
    const invln2: f64 = 1.44269504088896338700e+00;
    const P1: f64 = 1.66666666666666019037e-01;
    const P2: f64 = -2.77777777770155933842e-03;
    const P3: f64 = 6.61375632143793436117e-05;
    const P4: f64 = -1.65339022054652515390e-06;
    const P5: f64 = 4.13813679705723846039e-08;

    pub fn exp(x0: f64) -> f64 {
        let mut x = x0;
        let mut hx = hi(x) as u32;
        let xsb = ((hx >> 31) & 1) as usize;
        hx &= 0x7fffffff;
        let mut hi_ = 0.0;
        let mut lo_ = 0.0;
        let k: i32;
        if hx >= 0x40862E42 {
            if hx >= 0x7ff00000 {
                if ((hx & 0xfffff) | lo(x)) != 0 {
                    return x + x;
                } else {
                    return if xsb == 0 { x } else { 0.0 };
                }
            }
            if x > o_threshold {
                return huge * huge;
            }
            if x < u_threshold {
                return twom1000 * twom1000;
            }
        }
        if hx > 0x3fd62e42 {
            if hx < 0x3FF0A2B2 {
                hi_ = x - ln2HI[xsb];
                lo_ = ln2LO[xsb];
                k = 1 - xsb as i32 - xsb as i32;
            } else {
                k = (invln2 * x + halF[xsb]) as i32;
                let t = k as f64;
                hi_ = x - t * ln2HI[0];
                lo_ = t * ln2LO[0];
            }
            x = hi_ - lo_;
        } else if hx < 0x3e300000 {
            if huge + x > one {
                return one + x;
            }
            k = 0;
        } else {
            k = 0;
        }
        let t = x * x;
        let c = x - t * (P1 + t * (P2 + t * (P3 + t * (P4 + t * P5))));
        if k == 0 {
            return one - ((x * c) / (c - 2.0) - x);
        }
        let y = one - ((lo_ - (x * c) / (2.0 - c)) - hi_);
        if k >= -1021 {
            set_hi(y, hi(y).wrapping_add(k << 20))
        } else {
            set_hi(y, hi(y).wrapping_add((k + 1000) << 20)) * twom1000
        }
    }

    // ---- e_log.c ----

    const ln2_hi: f64 = 6.93147180369123816490e-01;
    const ln2_lo: f64 = 1.90821492927058770002e-10;
    const Lg1: f64 = 6.666666666666735130e-01;
    const Lg2: f64 = 3.999999999940941908e-01;
    const Lg3: f64 = 2.857142874366239149e-01;
    const Lg4: f64 = 2.222219843214978396e-01;
    const Lg5: f64 = 1.818357216161805012e-01;
    const Lg6: f64 = 1.531383769920937332e-01;
    const Lg7: f64 = 1.479819860511658591e-01;

    pub fn log(x0: f64) -> f64 {
        let mut x = x0;
        let mut hx = hi(x);
        let lx = lo(x);
        let mut k = 0i32;
        if hx < 0x00100000 {
            if ((hx & 0x7fffffff) as u32 | lx) == 0 {
                return -two54 / zero;
            }
            if hx < 0 {
                return (x - x) / zero;
            }
            k -= 54;
            x *= two54;
            hx = hi(x);
        }
        if hx >= 0x7ff00000 {
            return x + x;
        }
        k += (hx >> 20) - 1023;
        hx &= 0x000fffff;
        let i = (hx + 0x95f64) & 0x100000;
        x = set_hi(x, hx | (i ^ 0x3ff00000));
        k += i >> 20;
        let f = x - 1.0;
        if (0x000fffff & (2 + hx)) < 3 {
            if f == zero {
                if k == 0 {
                    return zero;
                } else {
                    let dk = k as f64;
                    return dk * ln2_hi + dk * ln2_lo;
                }
            }
            let r = f * f * (0.5 - 0.33333333333333333 * f);
            if k == 0 {
                return f - r;
            } else {
                let dk = k as f64;
                return dk * ln2_hi - ((r - dk * ln2_lo) - f);
            }
        }
        let s = f / (2.0 + f);
        let dk = k as f64;
        let z = s * s;
        let mut i = hx - 0x6147a;
        let w = z * z;
        let j = 0x6b851 - hx;
        let t1 = w * (Lg2 + w * (Lg4 + w * Lg6));
        let t2 = z * (Lg1 + w * (Lg3 + w * (Lg5 + w * Lg7)));
        i |= j;
        let r = t2 + t1;
        if i > 0 {
            let hfsq = 0.5 * f * f;
            if k == 0 {
                f - (hfsq - s * (hfsq + r))
            } else {
                dk * ln2_hi - ((hfsq - (s * (hfsq + r) + dk * ln2_lo)) - f)
            }
        } else if k == 0 {
            f - s * (f - r)
        } else {
            dk * ln2_hi - ((s * (f - r) - dk * ln2_lo) - f)
        }
    }

    // ---- e_log10.c ----

    const ivln10: f64 = 4.34294481903251816668e-01;
    const log10_2hi: f64 = 3.01029995663611771306e-01;
    const log10_2lo: f64 = 3.69423907715893078616e-13;

    pub fn log10(x0: f64) -> f64 {
        let mut x = x0;
        let mut hx = hi(x);
        let lx = lo(x);
        let mut k = 0i32;
        if hx < 0x00100000 {
            if ((hx & 0x7fffffff) as u32 | lx) == 0 {
                return -two54 / zero;
            }
            if hx < 0 {
                return (x - x) / zero;
            }
            k -= 54;
            x *= two54;
            hx = hi(x);
        }
        if hx >= 0x7ff00000 {
            return x + x;
        }
        k += (hx >> 20) - 1023;
        let i = ((k as u32 & 0x80000000) >> 31) as i32;
        hx = (hx & 0x000fffff) | ((0x3ff - i) << 20);
        let y = (k + i) as f64;
        x = set_hi(x, hx);
        let z = y * log10_2lo + ivln10 * log(x);
        z + y * log10_2hi
    }

    // ---- e_pow.c ----

    const bp: [f64; 2] = [1.0, 1.5];
    const dp_h: [f64; 2] = [0.0, 5.84962487220764160156e-01];
    const dp_l: [f64; 2] = [0.0, 1.35003920212974897128e-08];
    const two53: f64 = 9007199254740992.0;
    const L1: f64 = 5.99999999999994648725e-01;
    const L2: f64 = 4.28571428578550184252e-01;
    const L3: f64 = 3.33333329818377432918e-01;
    const L4: f64 = 2.72728123808534006489e-01;
    const L5: f64 = 2.30660745775561754067e-01;
    const L6: f64 = 2.06975017800338417784e-01;
    const lg2: f64 = 6.93147180559945286227e-01;
    const lg2_h: f64 = 6.93147182464599609375e-01;
    const lg2_l: f64 = -1.90465429995776804525e-09;
    const ovt: f64 = 8.0085662595372944372e-0017;
    const cp: f64 = 9.61796693925975554329e-01;
    const cp_h: f64 = 9.61796700954437255859e-01;
    const cp_l: f64 = -7.02846165095275826516e-09;
    const ivln2: f64 = 1.44269504088896338700e+00;
    const ivln2_h: f64 = 1.44269502162933349609e+00;
    const ivln2_l: f64 = 1.92596299112661746887e-08;

    pub fn pow(x: f64, y: f64) -> f64 {
        let hx = hi(x);
        let lx = lo(x);
        let hy = hi(y);
        let ly = lo(y);
        let mut ix = hx & 0x7fffffff;
        let iy = hy & 0x7fffffff;
        // y==zero: x**0 = 1
        if (iy as u32 | ly) == 0 {
            return one;
        }
        // +-NaN return x+y
        if ix > 0x7ff00000 || (ix == 0x7ff00000 && lx != 0) || iy > 0x7ff00000 || (iy == 0x7ff00000 && ly != 0) {
            return x + y;
        }
        // yisint: 0 not an integer, 1 an odd one, 2 an even one (when x < 0)
        let mut yisint = 0;
        if hx < 0 {
            if iy >= 0x43400000 {
                yisint = 2;
            } else if iy >= 0x3ff00000 {
                let k = (iy >> 20) - 0x3ff;
                if k > 20 {
                    let j = ly >> (52 - k);
                    if (j << (52 - k)) == ly {
                        yisint = 2 - (j & 1) as i32;
                    }
                } else if ly == 0 {
                    let j = iy >> (20 - k);
                    if (j << (20 - k)) == iy {
                        yisint = 2 - (j & 1);
                    }
                }
            }
        }
        // special value of y
        if ly == 0 {
            if iy == 0x7ff00000 {
                if ((ix - 0x3ff00000) as u32 | lx) == 0 {
                    return y - y;
                } else if ix >= 0x3ff00000 {
                    return if hy >= 0 { y } else { zero };
                } else {
                    return if hy < 0 { -y } else { zero };
                }
            }
            if iy == 0x3ff00000 {
                return if hy < 0 { one / x } else { x };
            }
            if hy == 0x40000000 {
                return x * x;
            }
            if hy == 0x3fe00000 {
                if hx >= 0 {
                    return x.sqrt();
                }
            }
        }
        let mut ax = fabs(x);
        // special value of x
        if lx == 0 {
            if ix == 0x7ff00000 || ix == 0 || ix == 0x3ff00000 {
                let mut z = ax;
                if hy < 0 {
                    z = one / z;
                }
                if hx < 0 {
                    if ((ix - 0x3ff00000) | yisint) == 0 {
                        z = (z - z) / (z - z);
                    } else if yisint == 1 {
                        z = -z;
                    }
                }
                return z;
            }
        }
        let mut n = (hx >> 31) + 1;
        // (x<0)**(non-int) is NaN
        if (n | yisint) == 0 {
            return (x - x) / (x - x);
        }
        let mut s = one;
        if (n | (yisint - 1)) == 0 {
            s = -one;
        }
        let t1;
        let t2;
        if iy > 0x41e00000 {
            // for |y| > 2**31
            if iy > 0x43f00000 {
                if ix <= 0x3fefffff {
                    return if hy < 0 { huge * huge } else { tiny * tiny };
                }
                if ix >= 0x3ff00000 {
                    return if hy > 0 { huge * huge } else { tiny * tiny };
                }
            }
            if ix < 0x3fefffff {
                return if hy < 0 { s * huge * huge } else { s * tiny * tiny };
            }
            if ix > 0x3ff00000 {
                return if hy > 0 { s * huge * huge } else { s * tiny * tiny };
            }
            let t = ax - one;
            let w = (t * t) * (0.5 - t * (0.3333333333333333333333 - t * 0.25));
            let u = ivln2_h * t;
            let v = t * ivln2_l - w * ivln2;
            let t1_ = set_lo(u + v, 0);
            t1 = t1_;
            t2 = v - (t1_ - u);
        } else {
            n = 0;
            // take care subnormal number
            if ix < 0x00100000 {
                ax *= two53;
                n -= 53;
                ix = hi(ax);
            }
            n += (ix >> 20) - 0x3ff;
            let j = ix & 0x000fffff;
            // determine interval
            ix = j | 0x3ff00000;
            let k: usize;
            if j <= 0x3988E {
                k = 0;
            } else if j < 0xBB67A {
                k = 1;
            } else {
                k = 0;
                n += 1;
                ix -= 0x00100000;
            }
            ax = set_hi(ax, ix);
            // ss = s_h+s_l = (x-1)/(x+1) or (x-1.5)/(x+1.5)
            let u = ax - bp[k];
            let v = one / (ax + bp[k]);
            let ss = u * v;
            let s_h = set_lo(ss, 0);
            // t_h=ax+bp[k] High
            let t_h = set_hi(zero, ((ix >> 1) | 0x20000000) + 0x00080000 + ((k as i32) << 18));
            let t_l = ax - (t_h - bp[k]);
            let s_l = v * ((u - s_h * t_h) - s_h * t_l);
            // log(ax)
            let mut s2 = ss * ss;
            let mut r = s2 * s2 * (L1 + s2 * (L2 + s2 * (L3 + s2 * (L4 + s2 * (L5 + s2 * L6)))));
            r += s_l * (s_h + ss);
            s2 = s_h * s_h;
            let t_h = set_lo(3.0 + s2 + r, 0);
            let t_l = r - ((t_h - 3.0) - s2);
            // u+v = ss*(1+...)
            let u = s_h * t_h;
            let v = s_l * t_h + t_l * ss;
            // 2/(3log2)*(ss+...)
            let p_h = set_lo(u + v, 0);
            let p_l = v - (p_h - u);
            let z_h = cp_h * p_h;
            let z_l = cp_l * p_h + p_l * cp + dp_l[k];
            // log2(ax) = (ss+..)*2/(3*log2) = n + dp_h + z_h + z_l
            let t = n as f64;
            let t1_ = set_lo(((z_h + z_l) + dp_h[k]) + t, 0);
            t1 = t1_;
            t2 = z_l - (((t1_ - t) - dp_h[k]) - z_h);
        }
        // split up y into y1+y2 and compute (y1+y2)*(t1+t2)
        let y1 = set_lo(y, 0);
        let p_l = (y - y1) * t1 + y * t2;
        let mut p_h = y1 * t1;
        let mut z = p_l + p_h;
        let mut j = hi(z);
        let i = lo(z) as i32;
        if j >= 0x40900000 {
            // z >= 1024
            if ((j - 0x40900000) | i) != 0 {
                return s * huge * huge;
            } else if p_l + ovt > z - p_h {
                return s * huge * huge;
            }
        } else if (j & 0x7fffffff) >= 0x4090cc00 {
            // z <= -1075
            if (((j as u32).wrapping_sub(0xc090cc00)) | i as u32) != 0 {
                return s * tiny * tiny;
            } else if p_l <= z - p_h {
                return s * tiny * tiny;
            }
        }
        // compute 2**(p_h+p_l)
        let i = j & 0x7fffffff;
        let mut k = (i >> 20) - 0x3ff;
        n = 0;
        if i > 0x3fe00000 {
            // for |z| > 0.5: n = [z+0.5]
            n = j + (0x00100000 >> (k + 1));
            k = ((n & 0x7fffffff) >> 20) - 0x3ff;
            let t = set_hi(zero, n & !(0x000fffff >> k));
            n = ((n & 0x000fffff) | 0x00100000) >> (20 - k);
            if j < 0 {
                n = -n;
            }
            p_h -= t;
        }
        let t = set_lo(p_l + p_h, 0);
        let u = t * lg2_h;
        let v = (p_l - (t - p_h)) * lg2 + t * lg2_l;
        z = u + v;
        let w = v - (z - u);
        let t = z * z;
        let t1 = z - t * (P1 + t * (P2 + t * (P3 + t * (P4 + t * P5))));
        let r = (z * t1) / (t1 - 2.0) - (w + z * w);
        z = one - (r - z);
        j = hi(z);
        j = j.wrapping_add(n << 20);
        if (j >> 20) <= 0 {
            z = scalbn(z, n);
        } else {
            z = set_hi(z, hi(z).wrapping_add(n << 20));
        }
        s * z
    }

    // ---- s_cbrt.c ----

    const B1: u32 = 715094163;
    const B2: u32 = 696219795;
    const cbrt_C: f64 = 5.42857142857142815906e-01;
    const cbrt_D: f64 = -7.05306122448979611050e-01;
    const cbrt_E: f64 = 1.41428571428571436819e+00;
    const cbrt_F: f64 = 1.60714285714285720630e+00;
    const cbrt_G: f64 = 3.57142857142857150787e-01;

    pub fn cbrt(x0: f64) -> f64 {
        let mut x = x0;
        let mut hx = hi(x);
        let sign = hx as u32 & 0x80000000;
        hx ^= sign as i32;
        if hx >= 0x7ff00000 {
            return x + x;
        }
        if (hx as u32 | lo(x)) == 0 {
            return x;
        }
        x = set_hi(x, hx);
        // rough cbrt to 5 bits
        let mut t = 0.0f64;
        if hx < 0x00100000 {
            t = set_hi(t, 0x43500000);
            t *= x;
            t = set_hi(t, ((hi(t) / 3) as u32).wrapping_add(B2) as i32);
        } else {
            t = set_hi(t, ((hx / 3) as u32).wrapping_add(B1) as i32);
        }
        // new cbrt to 23 bits
        let mut r = t * t / x;
        let mut s = cbrt_C + r * t;
        t *= cbrt_G + cbrt_F / (s + cbrt_E + cbrt_D / s);
        // chopped to 20 bits and made larger than cbrt(x)
        t = set_lo(t, 0);
        t = set_hi(t, hi(t) + 0x00000001);
        // one step newton iteration to 53 bits
        s = t * t;
        r = x / s;
        let w = t + t;
        r = (r - t) / (w + r);
        t = t + t * r;
        // restore the sign bit
        set_hi(t, (hi(t) as u32 | sign) as i32)
    }

    // ---- e_hypot.c ----

    pub fn hypot(x: f64, y: f64) -> f64 {
        let mut a;
        let mut b;
        let mut ha = hi(x) & 0x7fffffff;
        let mut hb = hi(y) & 0x7fffffff;
        if hb > ha {
            a = y;
            b = x;
            let j = ha;
            ha = hb;
            hb = j;
        } else {
            a = x;
            b = y;
        }
        a = set_hi(a, ha);
        b = set_hi(b, hb);
        if (ha - hb) > 0x3c00000 {
            return a + b;
        }
        let mut k = 0i32;
        if ha > 0x5f300000 {
            // a > 2**500
            if ha >= 0x7ff00000 {
                // Inf or NaN
                let mut w = a + b;
                if ((ha & 0xfffff) as u32 | lo(a)) == 0 {
                    w = a;
                }
                if ((hb ^ 0x7ff00000) as u32 | lo(b)) == 0 {
                    w = b;
                }
                return w;
            }
            // scale a and b by 2**-600
            ha -= 0x25800000;
            hb -= 0x25800000;
            k += 600;
            a = set_hi(a, ha);
            b = set_hi(b, hb);
        }
        if hb < 0x20b00000 {
            // b < 2**-500
            if hb <= 0x000fffff {
                // subnormal b or 0 (ha and hb aren't updated after the scaling, as in the C)
                if (hb as u32 | lo(b)) == 0 {
                    return a;
                }
                let t1 = set_hi(0.0, 0x7fd00000);
                b *= t1;
                a *= t1;
                k -= 1022;
            } else {
                // scale a and b by 2^600
                ha += 0x25800000;
                hb += 0x25800000;
                k -= 600;
                a = set_hi(a, ha);
                b = set_hi(b, hb);
            }
        }
        // medium size a and b
        let mut w = a - b;
        if w > b {
            let t1 = set_hi(0.0, ha);
            let t2 = a - t1;
            w = (t1 * t1 - (b * (-b) - t2 * (a + t1))).sqrt();
        } else {
            a = a + a;
            let y1 = set_hi(0.0, hb);
            let y2 = b - y1;
            let t1 = set_hi(0.0, ha + 0x00100000);
            let t2 = a - t1;
            w = (t1 * y1 - (w * (-w) - (t1 * y2 + t2 * b))).sqrt();
        }
        if k != 0 {
            let t1 = set_hi(1.0, hi(1.0).wrapping_add(k << 20));
            t1 * w
        } else {
            w
        }
    }

    // ---- s_expm1.c ----

    const Q1: f64 = -3.33333333333331316428e-02;
    const Q2: f64 = 1.58730158725481460165e-03;
    const Q3: f64 = -7.93650757867487942473e-05;
    const Q4: f64 = 4.00821782732936239552e-06;
    const Q5: f64 = -2.01099218183624371326e-07;

    pub fn expm1(x0: f64) -> f64 {
        let mut x = x0;
        let mut hx = hi(x) as u32;
        let xsb = hx & 0x80000000;
        hx &= 0x7fffffff;
        // filter out huge and non-finite argument
        if hx >= 0x4043687A {
            if hx >= 0x40862E42 {
                if hx >= 0x7ff00000 {
                    if ((hx & 0xfffff) | lo(x)) != 0 {
                        return x + x;
                    } else {
                        return if xsb == 0 { x } else { -1.0 };
                    }
                }
                if x > o_threshold {
                    return huge * huge;
                }
            }
            if xsb != 0 {
                if x + tiny < 0.0 {
                    return tiny - one;
                }
            }
        }
        let k: i32;
        let c: f64;
        if hx > 0x3fd62e42 {
            // for |x| > 0.5 ln2
            let hi_;
            let lo_;
            if hx < 0x3FF0A2B2 {
                if xsb == 0 {
                    hi_ = x - ln2_hi;
                    lo_ = ln2_lo;
                    k = 1;
                } else {
                    hi_ = x + ln2_hi;
                    lo_ = -ln2_lo;
                    k = -1;
                }
            } else {
                k = (invln2 * x + (if xsb == 0 { 0.5 } else { -0.5 })) as i32;
                let t = k as f64;
                hi_ = x - t * ln2_hi;
                lo_ = t * ln2_lo;
            }
            x = hi_ - lo_;
            c = (hi_ - x) - lo_;
        } else if hx < 0x3c900000 {
            // for |x| < 2**-54: x
            let t = huge + x;
            return x - (t - (huge + x));
        } else {
            k = 0;
            c = 0.0;
        }
        // x is now in primary range
        let hfx = 0.5 * x;
        let hxs = x * hfx;
        let r1 = one + hxs * (Q1 + hxs * (Q2 + hxs * (Q3 + hxs * (Q4 + hxs * Q5))));
        let mut t = 3.0 - r1 * hfx;
        let mut e = hxs * ((r1 - t) / (6.0 - x * t));
        if k == 0 {
            return x - (x * e - hxs);
        }
        e = x * (e - c) - c;
        e -= hxs;
        if k == -1 {
            return 0.5 * (x - e) - 0.5;
        }
        if k == 1 {
            if x < -0.25 {
                return -2.0 * (e - (x + 0.5));
            } else {
                return one + 2.0 * (x - e);
            }
        }
        let mut y;
        if k <= -2 || k > 56 {
            // exp(x)-1
            y = one - (e - x);
            y = set_hi(y, hi(y).wrapping_add(k << 20));
            return y - one;
        }
        t = one;
        if k < 20 {
            t = set_hi(t, 0x3ff00000 - (0x200000 >> k));
            y = t - (e - x);
            y = set_hi(y, hi(y).wrapping_add(k << 20));
        } else {
            t = set_hi(t, (0x3ff - k) << 20);
            y = x - (e + t);
            y += one;
            y = set_hi(y, hi(y).wrapping_add(k << 20));
        }
        y
    }

    // ---- s_log1p.c ----

    const Lp1: f64 = 6.666666666666735130e-01;
    const Lp2: f64 = 3.999999999940941908e-01;
    const Lp3: f64 = 2.857142874366239149e-01;
    const Lp4: f64 = 2.222219843214978396e-01;
    const Lp5: f64 = 1.818357216161805012e-01;
    const Lp6: f64 = 1.531383769920937332e-01;
    const Lp7: f64 = 1.479819860511658591e-01;

    pub fn log1p(x: f64) -> f64 {
        let hx = hi(x);
        let ax = hx & 0x7fffffff;
        let mut k = 1i32;
        let mut f = 0.0f64;
        let mut hu = 0i32;
        let mut c = 0.0f64;
        if hx < 0x3FDA827A {
            // x < 0.41422
            if ax >= 0x3ff00000 {
                // x <= -1.0
                if x == -1.0 {
                    return -two54 / zero;
                } else {
                    return (x - x) / (x - x);
                }
            }
            if ax < 0x3e200000 {
                // for |x| < 2**-29
                if two54 + x > zero && ax < 0x3c900000 {
                    return x;
                } else {
                    return x - x * x * 0.5;
                }
            }
            if hx > 0 || hx <= (0xbfd2bec3u32 as i32) {
                // -0.2929 < x < 0.41422
                k = 0;
                f = x;
                hu = 1;
            }
        }
        if hx >= 0x7ff00000 {
            return x + x;
        }
        if k != 0 {
            let mut u;
            if hx < 0x43400000 {
                u = 1.0 + x;
                hu = hi(u);
                k = (hu >> 20) - 1023;
                c = if k > 0 { 1.0 - (u - x) } else { x - (u - 1.0) };
                c /= u;
            } else {
                u = x;
                hu = hi(u);
                k = (hu >> 20) - 1023;
                c = 0.0;
            }
            hu &= 0x000fffff;
            if hu < 0x6a09e {
                u = set_hi(u, hu | 0x3ff00000);
            } else {
                k += 1;
                u = set_hi(u, hu | 0x3fe00000);
                hu = (0x00100000 - hu) >> 2;
            }
            f = u - 1.0;
        }
        let hfsq = 0.5 * f * f;
        if hu == 0 {
            // for |f| < 2**-20
            if f == zero {
                if k == 0 {
                    return zero;
                } else {
                    c += k as f64 * ln2_lo;
                    return k as f64 * ln2_hi + c;
                }
            }
            let r = hfsq * (1.0 - 0.66666666666666666 * f);
            if k == 0 {
                return f - r;
            } else {
                return k as f64 * ln2_hi - ((r - (k as f64 * ln2_lo + c)) - f);
            }
        }
        let s = f / (2.0 + f);
        let z = s * s;
        let r = z * (Lp1 + z * (Lp2 + z * (Lp3 + z * (Lp4 + z * (Lp5 + z * (Lp6 + z * Lp7))))));
        if k == 0 {
            f - (hfsq - s * (hfsq + r))
        } else {
            k as f64 * ln2_hi - ((hfsq - (s * (hfsq + r) + (k as f64 * ln2_lo + c))) - f)
        }
    }

    // ---- e_sinh.c, e_cosh.c, s_tanh.c ----

    const shuge: f64 = 1.0e307;

    pub fn sinh(x: f64) -> f64 {
        let jx = hi(x);
        let ix = jx & 0x7fffffff;
        if ix >= 0x7ff00000 {
            return x + x;
        }
        let mut h = 0.5;
        if jx < 0 {
            h = -h;
        }
        // for |x| in [0,22]: sign(x)*0.5*(E+E/(E+1)))
        if ix < 0x40360000 {
            if ix < 0x3e300000 {
                if shuge + x > one {
                    return x;
                }
            }
            let t = expm1(fabs(x));
            if ix < 0x3ff00000 {
                return h * (2.0 * t - t * t / (t + one));
            }
            return h * (t + t / (t + one));
        }
        // for |x| in [22, log(maxdouble)]: 0.5*exp(|x|)
        if ix < 0x40862E42 {
            return h * exp(fabs(x));
        }
        // for |x| in [log(maxdouble), overflowthresold]
        let lx = lo(x);
        if ix < 0x408633CE || (ix == 0x408633ce && lx <= 0x8fb9f87d) {
            let w = exp(0.5 * fabs(x));
            let t = h * w;
            return t * w;
        }
        x * shuge
    }

    pub fn cosh(x: f64) -> f64 {
        let ix = hi(x) & 0x7fffffff;
        if ix >= 0x7ff00000 {
            return x * x;
        }
        // for |x| in [0,0.5*ln2]: 1+expm1(|x|)^2/(2*exp(|x|))
        if ix < 0x3fd62e43 {
            let t = expm1(fabs(x));
            let w = one + t;
            if ix < 0x3c800000 {
                return w;
            }
            return one + (t * t) / (w + w);
        }
        // for |x| in [0.5*ln2,22]: (exp(|x|)+1/exp(|x|)/2
        if ix < 0x40360000 {
            let t = exp(fabs(x));
            return half * t + half / t;
        }
        // for |x| in [22, log(maxdouble)]: half*exp(|x|)
        if ix < 0x40862E42 {
            return half * exp(fabs(x));
        }
        // for |x| in [log(maxdouble), overflowthresold]
        let lx = lo(x);
        if ix < 0x408633CE || (ix == 0x408633ce && lx <= 0x8fb9f87d) {
            let w = exp(half * fabs(x));
            let t = half * w;
            return t * w;
        }
        huge * huge
    }

    pub fn tanh(x: f64) -> f64 {
        let jx = hi(x);
        let ix = jx & 0x7fffffff;
        if ix >= 0x7ff00000 {
            if jx >= 0 {
                return one / x + one;
            } else {
                return one / x - one;
            }
        }
        let z;
        if ix < 0x40360000 {
            // for |x| < 22
            if ix < 0x3c800000 {
                return x * (one + x);
            }
            if ix >= 0x3ff00000 {
                let t = expm1(2.0 * fabs(x));
                z = one - 2.0 / (t + 2.0);
            } else {
                let t = expm1(-2.0 * fabs(x));
                z = -t / (t + 2.0);
            }
        } else {
            z = one - tiny;
        }
        if jx >= 0 { z } else { -z }
    }
}
