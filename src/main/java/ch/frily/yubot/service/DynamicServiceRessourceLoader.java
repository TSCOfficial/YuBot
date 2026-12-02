package ch.frily.yubot.service;

import ch.frily.yubot.Client;
import lombok.extern.slf4j.Slf4j;
import org.reflections.Reflections;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Set;

/**
 * Load ressources, susch as slashcommands, buttons, modals, ... dynamicly at runtime
 * <p>
 *     This reduces the boilerplate of adding each ressource manually to the service.
 * </p>
 * @author Aliz Rose Frily
 * @since 2.6.0
 */
@Slf4j
public class DynamicServiceRessourceLoader {
    // todo DEVNOTE: This will only work when using docker. .jar can not access paths, because it is all inisd ethe jar itself
    /**
     * Scans all classes accessible from the context class loader which belong to the given package and subpackages.
     *
     * @param packagePath The base package
     * @return The classes
     * @throws ClassNotFoundException
     * @throws IOException
     */
    public static <T> Set<Class<? extends T>> getClasses(String packagePath, Class<T> classType)
            throws ClassNotFoundException, IOException {
        Reflections reflections = new Reflections(packagePath);
        log.info(reflections.toString());

        Set<Class<? extends T>> classes = reflections.getSubTypesOf(classType);
        log.info("Found {} classes", classes.size());
        return classes;
    }
}
