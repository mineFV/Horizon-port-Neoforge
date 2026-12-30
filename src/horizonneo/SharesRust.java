package horizonneo;

/**
 * `shares.rs` of the SDK package: energy and fluids between the mod and others, through Horizon's own handlers (ENERGY, FLUIDS), whoever made the other: another package of this tool's, a mod written
 * for Horizon. What one side of the mod's block gives is its Java's own IEnergyStorage or IFluidHandler there (HorizonBridge.sideEnergy, sideTanks, sideFluids); what its Java asks of another's block is
 * asked of Horizon (HorizonBlockEnergy, HorizonBlockFluids).
 */
final class SharesRust {
    private SharesRust() {}

    static final String FILE = "src/shares.rs";

    /** For the mod `id`. */
    static String module(String id) {
        return TEMPLATE.replace("{MOD}", id);
    }

    private static final String TEMPLATE = """
            //! Energy and fluids between the mod and others, through Horizon's own handlers. Written by horizon-port-neoforge.
            use std::collections::BTreeSet;
            use std::sync::{Mutex, MutexGuard};

            use mod_api::{
                AttachmentCodec, AttachmentType, BlockEntityTypeKey, BlockSide, Capability, Compound, Direction, EnergyHandler, FluidResource, FluidStack, Holder, HostTransaction, LevelRef, Registrar,
                ResourceHandler, ServerHost, Tag, Transaction,
            };

            use crate::bridge;

            fn lock<T>(m: &Mutex<T>) -> MutexGuard<'_, T> {
                m.lock().unwrap_or_else(|e| e.into_inner())
            }

            /// Direction's, in its order.
            const FACES: [Direction; 6] = [Direction::Down, Direction::Up, Direction::North, Direction::South, Direction::West, Direction::East];

            /// The block entities of that type offer other mods what their Java gives through each side.
            pub fn offered(registrar: &mut dyn Registrar, key: &BlockEntityTypeKey) {
                if bridge::SHARES {
                    registrar.block_entity_capability(&mod_api::ENERGY, key, energy);
                    registrar.block_entity_capability(&mod_api::FLUIDS, key, fluids);
                }
            }

            // ---- what waits for the Java

            /// What others moved of a block entity's energy and fluids since its Java last ran, in turn, for it to do: a transaction may take it back, which its Java can't. "n" of them, by their number.
            static MOVED: AttachmentType<Compound> = AttachmentType {
                namespace: "{MOD}",
                name: "java_moved",
                default: Compound::new,
                codec: Some(AttachmentCodec { encode: |kept| Ok(kept.clone()), decode: |kept| Ok(kept.clone()) }),
                copy_on_death: false,
                sync: false,
            };
            /// Those that may have some.
            static MOVED_AT: Mutex<BTreeSet<bridge::At>> = Mutex::new(BTreeSet::new());

            /// One of them: through which side, of which fluid (none: energy), whether it went in, how much.
            #[derive(Clone)]
            struct Move {
                side: i32,
                fluid: Option<String>,
                into: bool,
                amount: u32,
            }

            fn read(all: &Compound) -> Vec<Move> {
                let int = |of: &Compound, name: &str| if let Some(Tag::Int(n)) = of.get(&name.into()) { *n } else { 0 };
                let one = |i: i32| {
                    let Some(Tag::Compound(one)) = all.get(&i.to_string().as_str().into()) else {
                        return None;
                    };
                    let fluid = if let Some(Tag::String(name)) = one.get(&"fluid".into()) { Some(String::from_utf16_lossy(&name.0)) } else { None };
                    Some(Move { side: int(one, "side"), fluid, into: int(one, "into") != 0, amount: int(one, "amount") as u32 })
                };
                (0..int(all, "n")).filter_map(one).collect()
            }

            fn written(all: &[Move]) -> Compound {
                let mut out = Compound::new();
                out.insert("n".into(), Tag::Int(all.len() as i32));
                for (i, one) in all.iter().enumerate() {
                    let mut tag = Compound::new();
                    tag.insert("side".into(), Tag::Int(one.side));
                    tag.insert("into".into(), Tag::Int(i32::from(one.into)));
                    tag.insert("amount".into(), Tag::Int(one.amount as i32));
                    if let Some(fluid) = &one.fluid {
                        tag.insert("fluid".into(), Tag::String(fluid.as_str().into()));
                    }
                    out.insert(i.to_string().as_str().into(), Tag::Compound(tag));
                }
                out
            }

            fn waits(host: &mut dyn ServerHost, at: bridge::At) -> Vec<Move> {
                if !lock(&MOVED_AT).contains(&at) {
                    return Vec::new();
                }
                MOVED.get_existing(host.attachments(), Holder::BlockEntity([at[0], at[1], at[2]])).ok().flatten().map(|all| read(&all)).unwrap_or_default()
            }

            fn wait(host: &mut dyn ServerHost, at: bridge::At, all: &[Move]) -> bool {
                let kept = MOVED.set(host.attachments(), Holder::BlockEntity([at[0], at[1], at[2]]), written(all)).is_ok();
                if kept {
                    lock(&MOVED_AT).insert(at);
                }
                kept
            }

            /// The Java does what others moved of its block entities in the level the host has in place, in turn; nothing while a transaction is open, which may take it back. What it doesn't take any more
            /// waits on: nothing given is lost.
            pub fn moved(host: &mut dyn ServerHost) {
                if lock(&MOVED_AT).is_empty() || host.transaction_current().is_some() {
                    return;
                }
                let dimension = host.dimension().to_string();
                let level = host.level(&dimension);
                let here = bridge::at(&dimension, [0; 3])[3];
                let there: Vec<bridge::At> = lock(&MOVED_AT).iter().filter(|at| at[3] == here).copied().collect();
                for at in there {
                    let all = waits(host, at);
                    lock(&MOVED_AT).remove(&at);
                    if MOVED.remove(host.attachments(), Holder::BlockEntity([at[0], at[1], at[2]])).is_err() {
                        continue;
                    }
                    let mut left = Vec::new();
                    for mut one in all {
                        let mut world = |question: &[u16]| crate::answer(&mut *host, level, Some(&dimension), question, true);
                        let done = match &one.fluid {
                            None => bridge::side_energy(at, one.side, if one.into { 5 } else { 6 }, one.amount, &mut world),
                            Some(fluid) => bridge::side_fluids(at, one.side, if one.into { 3 } else { 4 }, 0, fluid, one.amount, &mut world),
                        };
                        one.amount = one.amount.saturating_sub(done.unwrap_or(0));
                        if one.amount > 0 && one.into {
                            left.push(one);
                        }
                    }
                    if !left.is_empty() {
                        wait(host, at, &left);
                    }
                }
            }

            // ---- what the mod's blocks give others

            /// A side of one of them.
            struct Side {
                at: bridge::At,
                level: LevelRef,
                dimension: String,
                side: i32,
            }

            impl Side {
                fn of(host: &mut dyn ServerHost, asked: BlockSide) -> Option<Side> {
                    let dimension = asked.level.dimension().id(&*host)?.to_string();
                    let side = asked.side.map_or(-1, |side| FACES.iter().position(|f| *f == side).unwrap_or(0) as i32);
                    Some(Side { at: bridge::at(&dimension, asked.pos), level: asked.level, dimension, side })
                }

                /// Whether something of it can be written now, in that transaction: the level it is in is the one what waits is kept with.
                fn open(&self, host: &mut dyn ServerHost, tx: &Transaction) -> bool {
                    self.level.in_place(&*host) && host.transaction_depth(tx).is_some()
                }

                fn energy(&self, host: &mut dyn ServerHost, what: i32, amount: u32) -> Option<u32> {
                    bridge::side_energy(self.at, self.side, what, amount, &mut |question: &[u16]| crate::answer(&mut *host, Some(self.level), Some(&self.dimension), question, false))
                }

                fn fluid(&self, host: &mut dyn ServerHost, what: i32, tank: usize, fluid: &str, amount: u32) -> u32 {
                    bridge::side_fluids(self.at, self.side, what, tank, fluid, amount, &mut |question: &[u16]| crate::answer(&mut *host, Some(self.level), Some(&self.dimension), question, false)).unwrap_or(0)
                }

                fn tanks(&self, host: &mut dyn ServerHost) -> Option<Vec<(String, u32, u32)>> {
                    bridge::side_tanks(self.at, self.side, &mut |question: &[u16]| crate::answer(&mut *host, Some(self.level), Some(&self.dimension), question, false))
                }

                fn moves(&self, host: &mut dyn ServerHost, fluid: Option<String>, into: bool, amount: u32) -> u32 {
                    let mut all = waits(host, self.at);
                    // One like the last adds to it, but for energy: what one call may move of it is the Java's own rule.
                    match all.last_mut() {
                        Some(last) if fluid.is_some() && last.fluid == fluid && last.into == into && last.side == self.side => last.amount += amount,
                        _ => all.push(Move { side: self.side, fluid, into, amount }),
                    }
                    if wait(host, self.at, &all) { amount } else { 0 }
                }
            }

            /// How much of its energy, or of that fluid, waits to go in and to come out.
            fn waiting(all: &[Move], fluid: Option<&str>) -> (u32, u32) {
                let of = |into: bool| all.iter().filter(|one| one.into == into && one.fluid.as_deref() == fluid).map(|one| one.amount).fold(0u32, u32::saturating_add);
                (of(true), of(false))
            }

            struct SideEnergy(Side);

            fn energy(host: &mut dyn ServerHost, asked: BlockSide) -> Option<Box<dyn EnergyHandler>> {
                let side = Side::of(host, asked)?;
                side.energy(host, 0, 0).map(|_| Box::new(SideEnergy(side)) as Box<dyn EnergyHandler>)
            }

            impl EnergyHandler for SideEnergy {
                fn amount(&self, host: &mut dyn ServerHost) -> u32 {
                    let (into, out) = waiting(&waits(host, self.0.at), None);
                    self.0.energy(host, 1, 0).unwrap_or(0).saturating_add(into).saturating_sub(out)
                }

                fn capacity(&self, host: &mut dyn ServerHost) -> u32 {
                    self.0.energy(host, 2, 0).unwrap_or(0)
                }

                fn insert(&self, host: &mut dyn ServerHost, tx: &Transaction, amount: u32) -> u32 {
                    if amount == 0 || !self.0.open(host, tx) {
                        return 0;
                    }
                    let (into, out) = waiting(&waits(host, self.0.at), None);
                    let takes = self.0.energy(host, 3, amount).unwrap_or(0).min(amount);
                    let room = i64::from(self.capacity(host)) - i64::from(self.0.energy(host, 1, 0).unwrap_or(0));
                    // Beside what waits; one that takes some though it is full (a creative one, one that burns it) has room for all.
                    let went = if into == 0 || room <= 0 { takes } else { takes.min((room + i64::from(out) - i64::from(into)).max(0) as u32) };
                    if went == 0 { 0 } else { self.0.moves(host, None, true, went) }
                }

                fn extract(&self, host: &mut dyn ServerHost, tx: &Transaction, amount: u32) -> u32 {
                    if amount == 0 || !self.0.open(host, tx) {
                        return 0;
                    }
                    let (into, out) = waiting(&waits(host, self.0.at), None);
                    let gives = self.0.energy(host, 4, amount).unwrap_or(0).min(amount);
                    let held = i64::from(self.0.energy(host, 1, 0).unwrap_or(0));
                    let came = if out == 0 { gives } else { gives.min((held + i64::from(into) - i64::from(out)).max(0) as u32) };
                    if came == 0 { 0 } else { self.0.moves(host, None, false, came) }
                }
            }

            /// Its tanks, as they were last asked; none once something moved.
            struct SideFluids {
                side: Side,
                seen: Mutex<Option<Vec<(String, u32, u32)>>>,
            }

            fn fluids(host: &mut dyn ServerHost, asked: BlockSide) -> Option<Box<dyn ResourceHandler<FluidResource>>> {
                let side = Side::of(host, asked)?;
                let tanks = side.tanks(host)?;
                Some(Box::new(SideFluids { side, seen: Mutex::new(Some(tanks)) }) as Box<dyn ResourceHandler<FluidResource>>)
            }

            /// A fluid without components by its name; one with some isn't for the mod's Java here.
            fn named(host: &dyn ServerHost, fluid: &FluidResource) -> Option<String> {
                let one = fluid.to_stack(1);
                if one.has_components() { None } else { one.key().map(|key| key.id(host)) }
            }

            impl SideFluids {
                /// Each as it will be once its Java has done what waits: a fluid poured in shows in the first that holds it, or that is empty.
                fn tanks(&self, host: &mut dyn ServerHost) -> Vec<(String, u32, u32)> {
                    let seen = lock(&self.seen).clone();
                    let mut tanks = seen.unwrap_or_else(|| {
                        let tanks = self.side.tanks(host).unwrap_or_default();
                        *lock(&self.seen) = Some(tanks.clone());
                        tanks
                    });
                    for one in waits(host, self.side.at) {
                        let Some(fluid) = one.fluid else {
                            continue;
                        };
                        let mut left = one.amount;
                        if one.into {
                            let at = tanks.iter().position(|t| t.0 == fluid && t.1 < t.2).or_else(|| tanks.iter().position(|t| t.0 == "-"));
                            if let Some(tank) = at.and_then(|i| tanks.get_mut(i)) {
                                *tank = (fluid, tank.1.saturating_add(left).min(tank.2), tank.2);
                            }
                            continue;
                        }
                        for tank in tanks.iter_mut().filter(|t| t.0 == fluid) {
                            let out = tank.1.min(left);
                            left -= out;
                            tank.1 -= out;
                            if tank.1 == 0 {
                                tank.0 = "-".to_string();
                            }
                        }
                    }
                    tanks
                }
            }

            impl ResourceHandler<FluidResource> for SideFluids {
                fn size(&self, host: &mut dyn ServerHost) -> usize {
                    self.tanks(host).len()
                }

                fn resource(&self, host: &mut dyn ServerHost, index: usize) -> Option<FluidResource> {
                    let tanks = self.tanks(host);
                    let (fluid, amount, _) = tanks.get(index)?;
                    if *amount == 0 {
                        return None;
                    }
                    host.fluid_key(fluid).map(|key| FluidResource::of(&FluidStack::new(key, 1)))
                }

                fn amount(&self, host: &mut dyn ServerHost, index: usize) -> u32 {
                    self.tanks(host).get(index).map_or(0, |tank| tank.1)
                }

                fn capacity(&self, host: &mut dyn ServerHost, index: usize, _: &FluidResource) -> u32 {
                    self.tanks(host).get(index).map_or(0, |tank| tank.2)
                }

                fn is_valid(&self, host: &mut dyn ServerHost, index: usize, resource: &FluidResource) -> bool {
                    named(&*host, resource).is_some_and(|fluid| self.side.fluid(host, 0, index, &fluid, 1) != 0)
                }

                /// NeoForge's handlers of 1.21.1 choose the tank themselves: the one asked is only looked at for whether that fluid may be in it.
                fn insert(&self, host: &mut dyn ServerHost, tx: &Transaction, index: usize, resource: &FluidResource, amount: u32) -> u32 {
                    let Some(fluid) = named(&*host, resource).filter(|_| amount > 0) else {
                        return 0;
                    };
                    let tank = self.tanks(host).get(index).map(|t| t.0.clone());
                    if !tank.is_some_and(|there| there == "-" || there == fluid) || !self.side.open(host, tx) {
                        return 0;
                    }
                    let waits = waits(host, self.side.at);
                    // Of what waits, only the same poured in before can be told apart from what this one would be: anything else waits for its Java to have done it.
                    if waits.iter().any(|one| one.fluid.is_some() && (one.fluid.as_deref() != Some(fluid.as_str()) || !one.into)) {
                        return 0;
                    }
                    let before = waiting(&waits, Some(&fluid)).0;
                    let went = self.side.fluid(host, 1, index, &fluid, before.saturating_add(amount)).saturating_sub(before).min(amount);
                    if went == 0 { 0 } else { self.side.moves(host, Some(fluid), true, went) }
                }

                fn extract(&self, host: &mut dyn ServerHost, tx: &Transaction, index: usize, resource: &FluidResource, amount: u32) -> u32 {
                    let Some(fluid) = named(&*host, resource).filter(|_| amount > 0) else {
                        return 0;
                    };
                    let tank = self.tanks(host).get(index).map(|t| t.0.clone());
                    if tank.as_ref() != Some(&fluid) || !self.side.open(host, tx) {
                        return 0;
                    }
                    let waits = waits(host, self.side.at);
                    if waits.iter().any(|one| one.fluid.is_some() && (one.fluid.as_deref() != Some(fluid.as_str()) || one.into)) {
                        return 0;
                    }
                    let before = waiting(&waits, Some(&fluid)).1;
                    let came = self.side.fluid(host, 2, index, &fluid, before.saturating_add(amount)).saturating_sub(before).min(amount);
                    if came == 0 { 0 } else { self.side.moves(host, Some(fluid), false, came) }
                }
            }

            // ---- what the mod's Java asks of others' blocks

            /// Where "WHAT X Y Z SIDE" and more asks (the side in Direction's order, "-" for none in particular), and what more.
            fn asked(about: &str) -> Option<(&str, [i32; 3], Option<Direction>, Vec<&str>)> {
                let mut words = about.split(' ');
                let what = words.next()?;
                let mut pos = [0; 3];
                for at in &mut pos {
                    *at = words.next()?.parse().ok()?;
                }
                let side = match words.next()? {
                    "-" => None,
                    n => Some(*FACES.get(n.parse::<usize>().ok()?)?),
                };
                Some((what, pos, side, words.collect()))
            }

            /// A transaction kept when `now`, taken back when it was only tried.
            fn tried(host: &mut dyn ServerHost, now: bool, mut done: impl FnMut(&mut dyn ServerHost, &Transaction) -> u32) -> u32 {
                let moved = host.transaction(|host, tx| {
                    let moved = done(host, tx);
                    if now { Ok(moved) } else { Err(moved) }
                });
                moved.unwrap_or_else(|tried| tried)
            }

            /// The energy of a block that isn't the mod's, as one side gives it (HorizonBlockEnergy): "there", whether it has any; "held", "most"; "takes" and "gives", whether some would go in or come out now,
            /// or might, it being full or empty; "put" and "take", so much moved, kept or only tried. "-" where there is none.
            pub fn powered(host: &mut dyn ServerHost, level: LevelRef, about: &str) -> Option<String> {
                let (what, pos, side, more) = asked(about)?;
                let Some(energy) = level.capability(host, &mod_api::ENERGY, pos, side) else {
                    return Some("-".to_string());
                };
                let told = match what {
                    "there" => 0,
                    "held" => energy.amount(host),
                    "most" => energy.capacity(host),
                    "takes" => u32::from(energy.amount(host) >= energy.capacity(host) || tried(host, false, |host, tx| energy.insert(host, tx, 1)) > 0),
                    "gives" => u32::from(energy.amount(host) == 0 || tried(host, false, |host, tx| energy.extract(host, tx, 1)) > 0),
                    _ => {
                        let (amount, now) = (more.first()?.parse::<u32>().ok()?, more.get(1)? == &"true");
                        tried(host, now, |host, tx| if what == "put" { energy.insert(host, tx, amount) } else { energy.extract(host, tx, amount) })
                    }
                };
                Some(told.min(i32::MAX as u32).to_string())
            }

            /// Its tanks (HorizonBlockFluids): "size", how many; "held", one's fluid and how much; "most", what it holds at most of what it has, or of water; "fits", whether a fluid may be in it; "fill" and
            /// "drain", so much of a fluid moved through them all, kept or only tried.
            pub fn poured(host: &mut dyn ServerHost, level: LevelRef, about: &str) -> Option<String> {
                let (what, pos, side, more) = asked(about)?;
                let Some(tanks) = level.capability(host, &mod_api::FLUIDS, pos, side) else {
                    return Some("-".to_string());
                };
                let tanks: &Capability<dyn ResourceHandler<FluidResource>> = &tanks;
                let tank = more.first().and_then(|n| n.parse::<usize>().ok());
                let kind = |host: &dyn ServerHost, name: &str| host.fluid_key(name).map(|key| FluidResource::of(&FluidStack::new(key, 1)));
                Some(match what {
                    "size" => tanks.size(host).to_string(),
                    "held" => match tanks.resource(host, tank?) {
                        Some(fluid) => match named(&*host, &fluid) {
                            Some(name) => format!("{name} {}", tanks.amount(host, tank?).min(i32::MAX as u32)),
                            None => "-".to_string(),
                        },
                        None => "-".to_string(),
                    },
                    "most" => {
                        let fluid = tanks.resource(host, tank?).or_else(|| kind(&*host, "minecraft:water"))?;
                        tanks.capacity(host, tank?, &fluid).min(i32::MAX as u32).to_string()
                    }
                    "fits" => {
                        let fluid = kind(&*host, more.get(1)?);
                        u32::from(fluid.is_some_and(|fluid| tanks.is_valid(host, tank.unwrap_or(0), &fluid))).to_string()
                    }
                    _ => {
                        let (amount, now) = (more.first()?.parse::<u32>().ok()?, more.get(1)? == &"true");
                        let Some(fluid) = kind(&*host, more.get(2)?) else {
                            return Some("0".to_string());
                        };
                        let moved = tried(host, now, |host, tx| {
                            let mut left = amount;
                            for i in 0..tanks.size(host) {
                                if left == 0 {
                                    break;
                                }
                                left -= if what == "fill" { tanks.insert(host, tx, i, &fluid, left) } else { tanks.extract(host, tx, i, &fluid, left) }.min(left);
                            }
                            amount - left
                        });
                        moved.min(i32::MAX as u32).to_string()
                    }
                })
            }
            """;
}
