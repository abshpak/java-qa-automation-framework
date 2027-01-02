package io.github.abshpak.api.brands;

import io.github.abshpak.api.BaseApiTest;
import io.github.abshpak.api.steps.BrandSteps;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;

import static io.github.abshpak.api.data.BrandsTestData.SLUG_TAKEN_MESSAGE;
import static io.github.abshpak.api.data.BrandsTestData.brandWithSlug;
import static io.github.abshpak.api.data.BrandsTestData.uniqueBrand;
import static io.github.abshpak.api.data.ErrorsTestData.FORBIDDEN;
import static io.github.abshpak.api.data.ErrorsTestData.NOT_FOUND;
import static io.github.abshpak.api.data.ErrorsTestData.UNAUTHORIZED;
import static io.github.abshpak.core.testing.Features.BRANDS;
import static io.github.abshpak.core.testing.Locks.BRANDS_DATA;
import static io.github.abshpak.core.testing.Tags.SMOKE;
import static org.assertj.core.api.Assertions.assertThat;

@Feature(BRANDS)
@ResourceLock(BRANDS_DATA)
class BrandsCrudTests extends BaseApiTest {

    private BrandSteps brandSteps;

    // Logging in calls the API, so it belongs in a fixture that Allure records, not in a field initializer
    @BeforeEach
    void prepareBrandSteps() {
        brandSteps = new BrandSteps(asAdmin());
        brandSteps.deleteLeftoverTestBrands();
    }

    @AfterEach
    void deleteCreatedBrands() {
        brandSteps.deleteCreatedBrands();
    }

    @Test
    @DisplayName("Созданный бренд доступен по id с теми же данными")
    @Tag(SMOKE)
    void shouldReturnCreatedBrandWhenRequestedById() {
        // Arrange
        var request = uniqueBrand();
        var createdBrand = brandSteps.createBrand(request);

        // Act
        var actualBrand = toolshop.brands().getBrand(createdBrand.getId());

        // Assert
        assertThat(actualBrand.getId()).isEqualTo(createdBrand.getId());
        assertThat(actualBrand.getName()).isEqualTo(request.getName());
        assertThat(actualBrand.getSlug()).isEqualTo(request.getSlug());
    }

    @Test
    @DisplayName("Админ меняет имя и slug бренда")
    void shouldUpdateNameAndSlugWhenAdminChangesBrand() {
        // Arrange
        var brandId = brandSteps.createBrand(uniqueBrand()).getId();
        var updateRequest = uniqueBrand();

        // Act
        var result = asAdmin().brands().updateBrand(brandId, updateRequest);

        // Assert
        assertThat(result.getSuccess()).isTrue();
        var actualBrand = toolshop.brands().getBrand(brandId);
        assertThat(actualBrand.getName()).isEqualTo(updateRequest.getName());
        assertThat(actualBrand.getSlug()).isEqualTo(updateRequest.getSlug());
    }

    @Test
    @DisplayName("Удаленный админом бренд больше не находится")
    void shouldNotFindBrandWhenAdminDeletedIt() {
        // Arrange
        var brandId = brandSteps.createBrand(uniqueBrand()).getId();

        // Act
        brandSteps.deleteBrand(brandId);

        // Assert
        var actualError = toolshop.brands().getMissingBrand(brandId);
        assertThat(actualError.getMessage()).isEqualTo(NOT_FOUND);
    }

    @Test
    @DisplayName("Бренд с занятым slug не создается: 409")
    void shouldRejectBrandWhenSlugAlreadyExists() {
        // Arrange
        var existingBrand = brandSteps.createBrand(uniqueBrand());

        // Act
        var actualErrors = toolshop.brands().createBrandConflict(brandWithSlug(existingBrand.getSlug()));

        // Assert
        assertThat(actualErrors.getSlug()).containsExactly(SLUG_TAKEN_MESSAGE);
    }

    @Test
    @DisplayName("Без токена бренд не удаляется: 401")
    void shouldRejectDeletionWhenTokenMissing() {
        // Arrange
        var brandId = brandSteps.createBrand(uniqueBrand()).getId();

        // Act
        var actualError = toolshop.brands().deleteBrandUnauthorized(brandId);

        // Assert
        assertThat(actualError.getMessage()).isEqualTo(UNAUTHORIZED);
        assertThat(toolshop.brands().getBrand(brandId).getId()).isEqualTo(brandId);
    }

    @Test
    @DisplayName("Покупатель не может удалить бренд: 403")
    void shouldForbidDeletionWhenCustomerTriesToDelete() {
        // Arrange
        var brandId = brandSteps.createBrand(uniqueBrand()).getId();

        // Act
        var actualError = asCustomer().brands().deleteBrandForbidden(brandId);

        // Assert
        assertThat(actualError.getMessage()).isEqualTo(FORBIDDEN);
        assertThat(toolshop.brands().getBrand(brandId).getId()).isEqualTo(brandId);
    }
}
