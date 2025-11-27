package com.backend.tl1system_fwf_logistics_spring.configuration;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class LanguageConfig {
    public static final List<Locale> locales = Arrays.asList(
            new Locale("en"),
            new Locale("kh"),
            new Locale("cn")
    );
}
