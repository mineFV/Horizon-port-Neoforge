// Runs the translation's fdlibm (src/horizonneo/fdlibm.rs) on the inputs FdlibmCheck.java writes on its standard
// output, and compares each result with StrictMath's, bit for bit (NaNs all one, as Java's equality takes them).
//   java FdlibmCheck info.txt | ./fdlibm_check
include!("../../src/horizonneo/fdlibm.rs");

use std::io::{BufRead, Read};

const NAMES: [&str; 18] = [
    "sin", "cos", "tan", "asin", "acos", "atan", "exp", "log", "log10", "cbrt", "sinh", "cosh", "tanh", "expm1", "log1p",
    "atan2", "pow", "hypot",
];

fn run(index: usize, x: f64, y: f64) -> f64 {
    match index {
        0 => jfdlibm::sin(x),
        1 => jfdlibm::cos(x),
        2 => jfdlibm::tan(x),
        3 => jfdlibm::asin(x),
        4 => jfdlibm::acos(x),
        5 => jfdlibm::atan(x),
        6 => jfdlibm::exp(x),
        7 => jfdlibm::log(x),
        8 => jfdlibm::log10(x),
        9 => jfdlibm::cbrt(x),
        10 => jfdlibm::sinh(x),
        11 => jfdlibm::cosh(x),
        12 => jfdlibm::tanh(x),
        13 => jfdlibm::expm1(x),
        14 => jfdlibm::log1p(x),
        15 => jfdlibm::atan2(x, y),
        16 => jfdlibm::pow(x, y),
        _ => jfdlibm::hypot(x, y),
    }
}

fn main() {
    let mut input = std::io::BufReader::new(std::io::stdin().lock());
    let mut header = String::new();
    input.read_line(&mut header).expect("the names of the functions");
    assert_eq!(header.trim_end().split(' ').collect::<Vec<_>>(), NAMES, "FdlibmCheck.java and fdlibm_check.rs name the functions alike");
    let mut record = [0u8; 25];
    let mut checked = [0usize; 18];
    let mut differ = [0usize; 18];
    loop {
        match input.read_exact(&mut record) {
            Ok(()) => {}
            Err(e) if e.kind() == std::io::ErrorKind::UnexpectedEof => break,
            Err(e) => panic!("{}", e),
        }
        let index = record[0] as usize;
        let bits = |k: usize| u64::from_be_bytes(record[1 + 8 * k..9 + 8 * k].try_into().unwrap());
        let (x, y, want) = (f64::from_bits(bits(0)), f64::from_bits(bits(1)), f64::from_bits(bits(2)));
        let got = run(index, x, y);
        checked[index] += 1;
        if !(got.to_bits() == want.to_bits() || (got.is_nan() && want.is_nan())) {
            differ[index] += 1;
            if differ[index] <= 5 {
                println!("{}({:e} [{:016x}], {:e} [{:016x}]): {:e} [{:016x}], StrictMath's {:e} [{:016x}]", NAMES[index], x, x.to_bits(), y, y.to_bits(),
                    got, got.to_bits(), want, want.to_bits());
            }
        }
    }
    let mut failed = false;
    for i in 0..NAMES.len() {
        if checked[i] == 0 || differ[i] > 0 {
            println!("{}: {} of {} results differ from StrictMath's", NAMES[i], differ[i], checked[i]);
            failed = true;
        }
    }
    if failed {
        std::process::exit(1);
    }
    println!("fdlibm: StrictMath's {} results, for {} functions", checked.iter().sum::<usize>(), NAMES.len());
}
