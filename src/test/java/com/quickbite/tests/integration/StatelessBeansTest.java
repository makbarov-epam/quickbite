package com.quickbite.tests.integration;

import com.quickbite.tests.shared.QuickBiteIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.aop.framework.AopProxyUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@QuickBiteIntegrationTest
@Transactional
class StatelessBeansTest {
    @Autowired
    ConfigurableApplicationContext context;

    @Test
    void quickBiteSingletonsHaveOnlyFinalFields() {
        ConfigurableListableBeanFactory factory = context.getBeanFactory();
        List<String> offenders = new ArrayList<>();
        for (String name : factory.getBeanDefinitionNames()) {
            if (!factory.getBeanDefinition(name).isSingleton()) {
                continue;
            }
            Class<?> type = AopProxyUtils.ultimateTargetClass(factory.getBean(name));
            if (!type.getPackageName().startsWith("com.quickbite")) {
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