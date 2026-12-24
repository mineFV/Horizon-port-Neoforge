// Compares what a package reads of gzip files (src/horizonneo/leveldat.rs) with what the JDK put in them (LevelDatCheck.java):
//   leveldat_check FOLDER
#[path = "../../src/horizonneo/leveldat.rs"]
mod leveldat;

fn main() {
    let folder = std::path::PathBuf::from(std::env::args().nth(1).expect("a folder"));
    let (mut same, mut said) = (0, 0);
    for n in 0..60 {
        let (gz, plain) = (std::fs::read(folder.join(format!("{n}.gz"))).unwrap(), std::fs::read(folder.join(format!("{n}.plain"))).unwrap());
        same += usize::from(leveldat::gunzip(&gz).as_ref() == Some(&plain));
        said += usize::from(leveldat::hardcore_in(&plain) == if n % 5 == 4 { None } else { Some(n % 2 == 1) });
        // One cut short isn't one.
        assert!(gz.len() < 40 || leveldat::gunzip(&gz[..gz.len() / 2]).is_none(), "{n}: half of it was read");
    }
    assert!(leveldat::gunzip(b"not one").is_none() && leveldat::hardcore(&folder).is_none());
    std::fs::create_dir_all(folder.join("world")).unwrap();
    std::fs::copy(folder.join("1.gz"), folder.join("level.dat")).unwrap();
    println!("{same} files of 60 the same, {said} said right; the folder's {:?}, one in it {:?}", leveldat::hardcore(&folder), leveldat::hardcore(&folder.join("world")));
}
