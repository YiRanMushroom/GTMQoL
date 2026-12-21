package com.yiran.minecraft.gtmqol.data.lang;

import com.tterrag.registrate.providers.RegistrateLangProvider;
import com.yiran.minecraft.gtmqol.GTMQoL;
import com.yiran.minecraft.gtmqol.config.GTMQoLConfig;
import dev.toma.configuration.config.Configurable;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;

/**
 * Labels of the config screen, one per option name, like GTCEu's class of this name. It reads the config class instead
 * of the registered config: data runs don't register it.
 */
// Untested: the config screen shows readable names
public final class ConfigurationLang {

    private ConfigurationLang() {}

    // Untested: the config screen shows names like "Void Miner" instead of config.gtmqol.option keys
    public static void init(RegistrateLangProvider provider) {
        provider.add("config.screen." + GTMQoL.MOD_ID, "GTM Quality of Life Configuration");
        addOptions(provider, new HashSet<>(), GTMQoLConfig.class);
    }

    private static void addOptions(RegistrateLangProvider provider, Set<String> added, Class<?> type) {
        for (Field field : type.getFields()) {
            if (!field.isAnnotationPresent(Configurable.class)) continue;
            if (added.add(field.getName())) {
                provider.add("config." + GTMQoL.MOD_ID + ".option." + field.getName(), label(field.getName()));
            }
            if (field.getType().getEnclosingClass() == GTMQoLConfig.class) addOptions(provider, added, field.getType());
        }
    }

    /** {@code easySAFRecipe} as {@code Easy SAF Recipe}. */
    private static String label(String name) {
        String label = StringUtils.capitalize(String.join(" ", StringUtils.splitByCharacterTypeCamelCase(name)));
        return label.replaceAll("^Ae 2", "AE2").replaceAll("^Me ", "ME ").replaceAll("^Fe\\b", "FE");
    }
}
