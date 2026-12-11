package io.github.abshpak.api.brands;

import io.github.abshpak.api.BaseApiTest;
import io.github.abshpak.api.data.BrandsTestData;
import io.github.abshpak.api.dto.BrandDto;
import io.github.abshpak.api.dto.BrandRequestDto;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static io.github.abshpak.api.data.BrandsTestData.uniqueBrand;
import static io.github.abshpak.core.testing.Features.BRANDS;
import static io.github.abshpak.core.testing.Tags.SMOKE;
import static org.assertj.core.api.Assertions.assertThat;

@Feature(BRANDS)
class BrandsCrudTests extends BaseApiTest {

    private final List<String> createdBrandIds = new ArrayList<>();

    // Leftovers from runs that crashed before @AfterEach would otherwise pile up on the shared stand
    @BeforeEach
    void deleteLeftoverTestBrands() {
        var adminBrands = asAdmin().brands();
        adminBrands.getBrands().stream()
                .filter(BrandsTestData::isTestBrand)
                .map(BrandDto::getId)
                .forEach(adminBrands::deleteBrand);
    }

    @AfterEach
    void deleteCreatedBrands() {
        var adminBrands = asAdmin().brands();
        createdBrandIds.forEach(adminBrands::deleteBrand);
    }

    @Test
    @DisplayName("Созданный бренд доступен по id с теми же данными")
    @Tag(SMOKE)
    void shouldReturnCreatedBrandWhenRequestedById() {
        // Arrange
        var request = uniqueBrand();
        var createdBrand = createBrand(request);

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
        var brandId = createBrand(uniqueBrand()).getId();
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
        var brandId = createBrand(uniqueBrand()).getId();
        var expectedMessage = "Requested item not found";

        // Act
        asAdmin().brands().deleteBrand(brandId);
        createdBrandIds.remove(brandId);

        // Assert
        var actualError = toolshop.brands().getMissingBrand(brandId);
        assertThat(actualError.getMessage()).isEqualTo(expectedMessage);
    }

    @Test
    @DisplayName("Бренд с занятым slug не создается: 409")
    void shouldRejectBrandWhenSlugAlreadyExists() {
        // Arrange
        var existingBrand = createBrand(uniqueBrand());
        var duplicate = BrandRequestDto.builder()
                .name(uniqueBrand().getName())
                .slug(existingBrand.getSlug())
                .build();
        var expectedMessage = "A brand already exists with this slug.";

        // Act
        var actualErrors = toolshop.brands().createBrandConflict(duplicate);

        // Assert
        assertThat(actualErrors.getSlug()).containsExactly(expectedMessage);
    }

    @Test
    @DisplayName("Без токена бренд не удаляется: 401")
    void shouldRejectDeletionWhenTokenMissing() {
        // Arrange
        var brandId = createBrand(uniqueBrand()).getId();
        var expectedMessage = "Unauthorized";

        // Act
        var actualError = toolshop.brands().deleteBrandUnauthorized(brandId);

        // Assert
        assertThat(actualError.getMessage()).isEqualTo(expectedMessage);
        assertThat(toolshop.brands().getBrand(brandId).getId()).isEqualTo(brandId);
    }

    @Test
    @DisplayName("Покупатель не может удалить бренд: 403")
    void shouldForbidDeletionWhenCustomerTriesToDelete() {
        // Arrange
        var brandId = createBrand(uniqueBrand()).getId();
        var expectedMessage = "Forbidden";

        // Act
        var actualError = asCustomer().brands().deleteBrandForbidden(brandId);

        // Assert
        assertThat(actualError.getMessage()).isEqualTo(expectedMessage);
        assertThat(toolshop.brands().getBrand(brandId).getId()).isEqualTo(brandId);
    }

    private BrandDto createBrand(BrandRequestDto request) {
        var brand = asAdmin().brands().createBrand(request);
        createdBrandIds.add(brand.getId());
        return brand;
    }
}
