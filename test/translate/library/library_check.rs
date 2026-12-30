// Runs the translation of `LibMod` and prints what it gives as `LibraryCheck.java` prints Java's: the two must match.
// With the argument "refusals", runs the methods whose branches refuse (native, reflection, missing model method).
include!(concat!(env!("TRANSLATED_DIR"), "/translated.rs"));

fn main() {
    let mode = std::env::args().nth(1);
    if mode.as_deref() == Some("refusals") {
        println!("nativeSafe -> {:?}", lib_mod__native_safe(10));
        match lib_mod__native_run(10) {
            Ok(v) => println!("nativeRun -> ok {}", v),
            Err(e) => println!("nativeRun -> refused: {}", jdescribe(&e)),
        }
        println!("reflectSafe -> {:?}", lib_mod__reflect_safe(10));
        match lib_mod__reflect_run(10) {
            Ok(v) => println!("reflectRun -> ok {}", v),
            Err(e) => println!("reflectRun -> refused: {}", jdescribe(&e)),
        }
        println!("modelWins -> {:?}", lib_mod__model_wins(42, 7));
        match lib_mod__missing_model_method(42, 7) {
            Ok(v) => println!("missingModel -> ok {}", v),
            Err(e) => println!("missingModel -> refused: {}", jdescribe(&e)),
        }
        return;
    }
    match lib_mod__all() {
        Ok(s) => print!("{}", jstring_text(&s)),
        Err(e) => {
            println!("throws {}", jdescribe(&e));
            std::process::exit(1);
        }
    }
}
