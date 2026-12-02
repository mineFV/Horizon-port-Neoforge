// A stand-in for Horizon's mod_api, for the bridge's test: the NBT types an SDK package's crate takes from it. In the
// SDK they are horizon-core's (`Compound`, `Tag`; its `JavaString` the API doesn't name), here the stand-in horizon_world's.
pub use horizon_world::nbt::{Compound, Tag};
