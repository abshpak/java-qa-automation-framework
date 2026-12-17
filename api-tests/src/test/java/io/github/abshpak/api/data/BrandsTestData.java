package io.github.abshpak.api.data;

import io.github.abshpak.api.dto.BrandDto;
import io.github.abshpak.api.dto.BrandRequestDto;

import java.util.UUID;

/**
 * Brand data for tests.
 * <p>
 * Every call returns a brand with a unique name and slug, so tests do not collide
 * with each other or with leftovers from previous runs.
 */
public final class BrandsTestData {

    public static final String SLUG_TAKEN_MESSAGE = "A brand already exists with this slug.";
    private static final String NAME_PREFIX = "Test Brand ";
    private static final String SLUG_PREFIX = "test-brand-";
    private static final int SUFFIX_LENGTH = 8;

    private BrandsTestData() {
    }

    public static BrandRequestDto uniqueBrand() {
        var suffix = UUID.randomUUID().toString().substring(0, SUFFIX_LENGTH);
        return BrandRequestDto.builder()
                .name(NAME_PREFIX + suffix)
                .slug(SLUG_PREFIX + suffix)
                .build();
    }

    /**
     * A new brand that reuses an existing slug, to provoke a conflict.
     */
    public static BrandRequestDto brandWithSlug(String slug) {
        return BrandRequestDto.builder()
                .name(uniqueBrand().getName())
                .slug(slug)
                .build();
    }

    /**
     * Whether the brand was created by these tests, judging by its slug prefix.
     */
    public static boolean isTestBrand(BrandDto brand) {
        return brand.getSlug().startsWith(SLUG_PREFIX);
    }
}

