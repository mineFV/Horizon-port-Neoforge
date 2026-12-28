# apis/: the mods' own APIs the bridge calls, as signatures

What the bridge's glue for one mod calls of that mod's public API (`game/.../HorizonMekanism.java` and Mekanism's
`mekanism.api`, MIT), declared with only the members it calls, so that javac compiles the glue; and, for its energy
gauge's text, two of Mekanism's own classes the gauge uses (`mekanism.common.MekanismLang`,
`mekanism.common.util.text.EnergyDisplay`, MIT too). `build.sh` compiles
them with the model and then drops them: they are never in the model. When the mod is translated, its own classes
stand where the glue names them; the translation of any other mod leaves the glue out (`Library.glue`).

For what a machine does on the client (its sound, what only a client moves), the client's own ticker of its machines
(`mekanism.common.tile.base.TileEntityMekanism.tickClient`).

For its screens' gauges, `mekanism.client.ClientRegistrationUtil`'s registration of its fluids' looks and the register it takes
(`mekanism.common.registries.MekanismFluids.FLUIDS`).

For what a menu tells its client that the client alone keeps (HorizonMekanism.menuTold, HorizonTracked): its menus' class and their
tracked values (`mekanism.common.inventory.container`), the payload that carries them, a QIO dashboard's menu and its machine.

For a click that goes through a block's item to its use in the air (a fluid tank that is a bucket now): that item and its mode.

For the transmitters' textures nothing shows through: its client's setting (`mekanism.common.config`, opaqueTransmitters).

They hold no behaviour and no code of the mod's: a type's name and the signatures of the members named (a class's
methods only throw, so that javac takes them).
