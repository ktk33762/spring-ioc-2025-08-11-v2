package com.ll.framework.ioc;

import com.ll.framework.ioc.annotations.Component;
import com.ll.framework.ioc.annotations.Configuration;
import com.ll.framework.ioc.annotations.Repository;
import com.ll.framework.ioc.annotations.Service;
import org.reflections.Reflections;

import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class ApplicationContext {
    private final String basePackage;
    private final Map<String, Object> beans = new HashMap<>();

    public ApplicationContext(String basePackage) {
        this.basePackage = basePackage;
    }

    public void init() {
        Reflections reflections = new Reflections(basePackage);

        Set<Class<?>> componentClasses = new HashSet<>();
        componentClasses.addAll(reflections.getTypesAnnotatedWith(Component.class));
        componentClasses.addAll(reflections.getTypesAnnotatedWith(Service.class));
        componentClasses.addAll(reflections.getTypesAnnotatedWith(Repository.class));
        componentClasses.addAll(reflections.getTypesAnnotatedWith(Configuration.class));

        for (Class<?> clazz : componentClasses) {
            if (clazz.isAnnotation()) {
                continue;
            }
            String beanName = toBeanName(clazz.getSimpleName());
            try {
                Constructor<?> constructor = clazz.getDeclaredConstructors()[0];
                Object instance = constructor.newInstance(new Object[constructor.getParameterCount()]);
                beans.put(beanName, instance);
                System.out.println("빈 등록: " + beanName);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private String toBeanName(String simpleName) {
        return Character.toLowerCase(simpleName.charAt(0)) + simpleName.substring(1);
    }

    public <T> T genBean(String beanName) {
        return (T) beans.get(beanName);
    }
}