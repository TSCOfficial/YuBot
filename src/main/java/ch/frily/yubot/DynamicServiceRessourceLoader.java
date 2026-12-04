package ch.frily.yubot;

import lombok.extern.slf4j.Slf4j;
import org.reflections.Reflections;
import org.reflections.scanners.Scanner;
import org.reflections.scanners.Scanners;

import java.io.IOException;
import java.lang.reflect.Modifier;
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

    /**
     * Get all classes in the given package and subpackages (basePath), that implements/extends the given classType
     * <p>
     *     This ignores any implementation/extention that was inherited by a parent. The class must therefore implement/extend the given class directly in itself.
     * </p>
     *
     * @param basePath The package to start the scan from (<code>ch.frily.yubot.parent.package</code>)
     *                 If there are any subpackages, they will be scanned aswell
     * @param classType the class the classes must implement (inheritance is ignored)
     * @return The classes implementing/extending the classType
     */
    public static <T> Set<Class<? extends T>> getClasses(String basePath, Class<T> classType) {
        Reflections reflections = new Reflections(basePath);
        Set<Class<? extends T>> classes = reflections.getSubTypesOf(classType);

        classes = classes.stream().filter(clazz -> {
            return !clazz.isEnum() && !clazz.isInterface() && !Modifier.isAbstract(clazz.getModifiers());
        }).collect(Collectors.toSet());

        // remove classes that do not directly implement the given class type (inheritance)
        classes = classes.stream().filter(clazz -> {
            log.info("class %s has interfaces %s and superclass %s".formatted(clazz.getName(), clazz.getInterfaces(), clazz.getSuperclass().getName()));
            return Arrays.stream(clazz.getInterfaces()).map(Class::getName).anyMatch(iName -> iName.equals(classType.getName())) ||
                    clazz.getSuperclass().getName().equals(classType.getName());
        }).collect(Collectors.toSet());
        return classes;
    }
}
