package com.quickbite.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "quickbite")
public record QuickBiteProperties(@Valid @DefaultValue Orders orders,
                                  @Valid @DefaultValue DemoData demoData) {

    public record Orders(@DefaultValue("20") @Min(1) @Max(100) int maxLines,
                         @DefaultValue("50") @Min(1) @Max(500) int maxQuantityPerLine) {
    }

    public record DemoData(@DefaultValue("false") boolean enabled) {
    }
}