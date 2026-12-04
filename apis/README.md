# apis/: the mods' own APIs the bridge calls, as signatures

What the bridge's glue for one mod calls of that mod's public API (`game/.../HorizonMekanism.java` and Mekanism's
`mekanism.api`, MIT), declared with only the members it calls, so that javac compiles the glue. `build.sh` compiles
them with the model and then drops them: they are never in the model. When the mod is translated, its own classes
stand where the glue names them; the translation of any other mod leaves the glue out (`Library.glue`).

They hold no behaviour and no code of the mod's: an interface's name and the signatures of the methods called.
