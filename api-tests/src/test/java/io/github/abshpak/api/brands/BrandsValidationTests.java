package io.github.abshpak.api.brands;

import io.github.abshpak.api.BaseApiTest;
import io.github.abshpak.api.data.InvalidBrandData;
import io.github.abshpak.api.steps.BrandSteps;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import static io.github.abshpak.api.data.BrandsTestData.MAX_LENGTH;
import static io.github.abshpak.api.data.BrandsTestData.MIN_LENGTH;
import static io.github.abshpak.api.data.BrandsTestData.brandWithName;
import static io.github.abshpak.api.data.BrandsTestData.brandWithSlug;
import static io.github.abshpak.api.data.BrandsTestData.nameOfLength;
import static io.github.abshpak.api.data.BrandsTestData.slugOfLength;
import static io.github.abshpak.core.testing.Features.BRANDS;
import static io.github.abshpak.core.testing.Locks.BRANDS_DATA;
import static org.assertj.core.api.Assertions.assertThat;

@Feature(BRANDS)
@ResourceLock(BRANDS_DATA)
class BrandsValidationTests extends BaseApiTest {

    private BrandSteps brandSteps;

    @BeforeEach
    void prepareBrandSteps() {
        brandSteps = new BrandSteps(asAdmin());
        brandSteps.deleteLeftoverTestBrands();
    }

    // Leftovers too: if validation breaks, a rejected brand is created past BrandSteps
    @AfterEach
    void deleteCreatedBrands() {
        brandSteps.deleteCreatedBrands();
        brandSteps.deleteLeftoverTestBrands();
    }

    @ParameterizedTest(name = "({0})")
    @EnumSource
    @DisplayName("Бренд с неверными данными не создается: 422")
    void shouldRejectBrandWhenDataIsInvalid(InvalidBrandData invalidBrand) {
        // Act
        var actualErrors = toolshop.brands().createBrandUnprocessable(invalidBrand.getRequest());

        // Assert
        assertThat(actualErrors).isEqualTo(invalidBrand.getExpectedErrors());
    }

    @ParameterizedTest(name = "(длина {0})")
    @ValueSource(ints = { MIN_LENGTH, MAX_LENGTH })
    @DisplayName("Создается бренд с именем предельной длины")
    void shouldCreateBrandWhenNameLengthIsOnBoundary(int nameLength) {
        // Arrange
        var request = brandWithName(nameOfLength(nameLength));

        // Act
        var createdBrand = brandSteps.createBrand(request);

        // Assert
        assertThat(toolshop.brands().getBrand(createdBrand.getId()).getName()).isEqualTo(request.getName());
    }

    @Test
    @DisplayName("Создается бренд со slug предельной длины")
    void shouldCreateBrandWhenSlugLengthIsMaximum() {
        // Arrange
        var request = brandWithSlug(slugOfLength(MAX_LENGTH));

        // Act
        var createdBrand = brandSteps.createBrand(request);

        // Assert
        assertThat(toolshop.brands().getBrand(createdBrand.getId()).getSlug()).isEqualTo(request.getSlug());
    }
}
