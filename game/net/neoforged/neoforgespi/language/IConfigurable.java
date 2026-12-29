package net.neoforged.neoforgespi.language;

import java.util.List;
import java.util.Optional;

/** The stand-in for FML's IConfigurable: a mod's file read by its keys, which nothing here does. */
public interface IConfigurable {
    <T> Optional<T> getConfigElement(String... key);

    List<? extends IConfigurable> getConfigList(String... key);
}
