package ch.frily.yubot;

import lombok.extern.slf4j.Slf4j;
import org.reflections.Reflections;
import org.reflections.scanners.Scanner;
import org.reflections.scanners.Scanners;

import java.io.IOException;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Dynamically load resources from a package
 * @author Aliz Rose Frily
 * @since 2.6.0
 */
@Slf4j
public class DynamicServiceRessourceLoader {
    // todo DEVNOTE: This will only work when using docker. .jar can not access paths, because it is all inisd ethe jar itself
    /**
     * Scans all classes accessible from the context class loader which belong to the given package and subpackages.
     *
     * @param packagePath The base package to search the classes in
     * @return The classes
     */
    public static <T> Set<Class<? extends T>> getClasses(String packagePath, Class<T> classType) {
        Reflections reflections = new Reflections(packagePath);
        log.info(reflections.toString());
        Set<Class<? extends T>> classes = reflections.getSubTypesOf(classType);

        classes = classes.stream().filter(clazz -> {
            return !clazz.isEnum() && !clazz.isInterface() && !clazz.isPrimitive();
        }).collect(Collectors.toSet());

        // remove classes that do not directly implement the given class type (inheritance)
        classes = classes.stream().filter(clazz -> {
            return Arrays.stream(clazz.getInterfaces()).map(Class::getName).anyMatch(iName -> iName.equals(classType.getName()));
        }).collect(Collectors.toSet());
        log.info("Found {} classes", classes.size());
        return classes;
    }
}
