package com.ll.framework.ioc;

import com.ll.framework.ioc.annotations.Component;
import com.ll.framework.ioc.annotations.Configuration;
import com.ll.framework.ioc.annotations.Repository;
import com.ll.framework.ioc.annotations.Service;
import org.reflections.Reflections;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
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

        // @Service, @Repository 붙은 클래스들 인식 안되는 문제 생김
        // 각 어노테이션을 직접 스캔하는 방식으로 해결
        Set<Class<?>> componentClasses = new HashSet<>();
        componentClasses.addAll(reflections.getTypesAnnotatedWith(Component.class));
        componentClasses.addAll(reflections.getTypesAnnotatedWith(Service.class));
        componentClasses.addAll(reflections.getTypesAnnotatedWith(Repository.class));
        componentClasses.addAll(reflections.getTypesAnnotatedWith(Configuration.class));

        for (Class<?> clazz : componentClasses) {
            // isAnnotation() 체크 안 하면 인스턴스화 시도하다 에러 발생
            if (clazz.isAnnotation()) {
                continue;
            }
            String beanName = toBeanName(clazz.getSimpleName());
            try {
                Constructor<?> constructor = clazz.getDeclaredConstructors()[0];
                // 의존성 준비 전 null로 채워서 생성
                Object instance = constructor.newInstance(new Object[constructor.getParameterCount()]);
                beans.put(beanName, instance);
                System.out.println("빈 등록: " + beanName);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // 의존성 주입 단계
        for (Class<?> clazz : componentClasses) {
            if (clazz.isAnnotation()) {
                continue;
            }
            String beanName = toBeanName(clazz.getSimpleName());
            Object bean = beans.get(beanName);
            Constructor<?> constructor = clazz.getDeclaredConstructors()[0];

            for (Class<?> paramType : constructor.getParameterTypes()) {
                String paramBeanName = toBeanName(paramType.getSimpleName());
                Object dependency = beans.get(paramBeanName);
                try {
                    // setAccessible(true) 로 강제로 접근해서 주입
                    Field field = clazz.getDeclaredField(paramBeanName);
                    field.setAccessible(true);
                    field.set(bean, dependency);
                    System.out.println("주입 완료: " + beanName + " <- " + paramBeanName);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // 첫 글자만 소문자로 바꾸는 방식 사용
    private String toBeanName(String simpleName) {
        return Character.toLowerCase(simpleName.charAt(0)) + simpleName.substring(1);
    }

    public <T> T genBean(String beanName) {
        return (T) beans.get(beanName);
    }
}