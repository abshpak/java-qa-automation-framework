package io.github.abshpak.api.data;

import io.github.abshpak.api.dto.BrandErrorsDto;
import io.github.abshpak.api.dto.BrandRequestDto;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

import static io.github.abshpak.api.data.BrandsTestData.MAX_LENGTH;
import static io.github.abshpak.api.data.BrandsTestData.brandWithName;
import static io.github.abshpak.api.data.BrandsTestData.brandWithSlug;
import static io.github.abshpak.api.data.BrandsTestData.nameOfLength;
import static io.github.abshpak.api.data.BrandsTestData.slugEndingWith;
import static io.github.abshpak.api.data.BrandsTestData.slugOfLength;

/**
 * Brand requests that Toolshop must reject, each with the exact errors it must return.
 * To cover one more validation rule, add one more constant.
 */
@Getter
@RequiredArgsConstructor
public enum InvalidBrandData {

    NAME_MISSING("нет имени",
                 brandWithName(null), nameError("The name field is required.")),
    NAME_EMPTY("имя пустое",
               brandWithName(""), nameError("The name field is required.")),
    NAME_BLANK("имя из одних пробелов",
               brandWithName("   "), nameError("The name field is required.")),
    NAME_TOO_LONG("имя длиннее 120 символов",
                  brandWithName(nameOfLength(MAX_LENGTH + 1)),
                  nameError("The name field must not be greater than 120 characters.")),
    NAME_WITH_SUBSCRIPT("в имени подстрочный символ",
                        brandWithName("Brand\u2082"),
                        nameError("The name must not contain subscript/superscript characters.")),
    SLUG_MISSING("нет slug",
                 brandWithSlug(null), slugError("The slug field is required.")),
    SLUG_WITH_SPACE("в slug пробел",
                    brandWithSlug(slugEndingWith("with space")), slugError(slugCharactersMessage())),
    SLUG_WITH_CYRILLIC("в slug кириллица",
                       brandWithSlug(slugEndingWith("бренд")), slugError(slugCharactersMessage())),
    SLUG_TOO_LONG("slug длиннее 120 символов",
                  brandWithSlug(slugOfLength(MAX_LENGTH + 1)),
                  slugError("The slug field must not be greater than 120 characters.")),
    NAME_AND_SLUG_MISSING("нет ни имени, ни slug",
                          new BrandRequestDto(),
                          new BrandErrorsDto(List.of("The name field is required."),
                                             List.of("The slug field is required.")));

    private final String description;
    private final BrandRequestDto request;
    private final BrandErrorsDto expectedErrors;

    /**
     * Shown in the test name.
     */
    @Override
    public String toString() {
        return description;
    }

    private static BrandErrorsDto nameError(String message) {
        return BrandErrorsDto.builder().name(List.of(message)).build();
    }

    private static BrandErrorsDto slugError(String message) {
        return BrandErrorsDto.builder().slug(List.of(message)).build();
    }

    // A method, not a constant: enum constants are created before static fields of the enum
    private static String slugCharactersMessage() {
        return "The slug field must only contain letters, numbers, dashes, and underscores.";
    }
}
