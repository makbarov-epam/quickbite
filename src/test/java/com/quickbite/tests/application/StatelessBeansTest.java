package com.quickbite.tests.application;

import com.quickbite.tests.support.QuickBiteIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.util.ClassUtils;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@QuickBiteIntegrationTest
class StatelessBeansTest {
    @Autowired
    ConfigurableApplicationContext context;
    @Test
    void quickBiteSingletonsHaveOnlyFinalFields () {
        ConfigurableListableBeanFactory factory = context.getBeanFactory();
        List<String> offenders = new ArrayList<>();
        for (String name : factory.getBeanDefinitionNames()) {
            Class<?> proxied = factory.getType(name);
            Class<?> type = proxied == null ? null : ClassUtils.getUserClass(proxied);
            if (!factory.getBeanDefinition(name).isSingleton() || type == null || !type.getPackageName().startsWith("com.quickbite")) {
                continue;
            }
            for (Field field : type.getDeclaredFields()) {
                int m = field.getModifiers();
                if (!Modifier.isStatic(m) && !Modifier.isFinal(m)) {
                    offenders.add(type.getSimpleName() + "." + field.getName());
                }
            }
        }
        assertEquals(List.of(), offenders);
    }
}