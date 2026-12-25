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
    public static final int MIN_LENGTH = 1;
    public static final int MAX_LENGTH = 120;
    private static final String FILLER = "a";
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
     * A brand with the given name and a unique slug.
     */
    public static BrandRequestDto brandWithName(String name) {
        return BrandRequestDto.builder()
                .name(name)
                .slug(uniqueBrand().getSlug())
                .build();
    }

    public static String nameOfLength(int length) {
        return FILLER.repeat(length);
    }

    /**
     * A unique slug padded to the given length. It keeps the test prefix, so cleanup can find the brand.
     */
    public static String slugOfLength(int length) {
        var slug = uniqueBrand().getSlug();
        return slug + FILLER.repeat(length - slug.length());
    }

    /**
     * A slug with the test prefix and the given ending, for checks of allowed characters.
     */
    public static String slugEndingWith(String ending) {
        return SLUG_PREFIX + ending;
    }

    /**
     * A brand with a unique name and the given slug, for example a taken or an invalid one.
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
