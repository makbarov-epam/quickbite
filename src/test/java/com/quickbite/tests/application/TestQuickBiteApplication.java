package com.quickbite.tests.application;

import com.quickbite.QuickBiteApplication;
import com.quickbite.tests.support.TestcontainersConfiguration;
import org.springframework.boot.SpringApplication;

public class TestQuickBiteApplication {
    public static void main(String[] args) {
        SpringApplication
                .from(QuickBiteApplication::main)
                .with(TestcontainersConfiguration.class)
                .run(args);
    }
}

