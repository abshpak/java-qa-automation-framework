package io.github.abshpak.api.steps;

import io.github.abshpak.api.data.BrandsTestData;
import io.github.abshpak.api.dto.BrandDto;
import io.github.abshpak.api.dto.BrandRequestDto;
import io.github.abshpak.api.services.ToolshopService;
import io.qameta.allure.Step;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Brand preparation and cleanup for API tests, performed as admin.
 * <p>
 * Remembers every brand it creates, and also removes test brands left over
 * from runs that crashed before their cleanup.
 */
@RequiredArgsConstructor
public class BrandSteps {

    private final ToolshopService toolshopService;
    private final List<String> createdBrandIds = new ArrayList<>();

    @Step("Создать тестовый бренд \"{request.name}\"")
    public BrandDto createBrand(BrandRequestDto request) {
        var brand = toolshopService.brands().createBrand(request);
        createdBrandIds.add(brand.getId());
        return brand;
    }

    @Step("Удалить бренд {brandId} как администратор")
    public void deleteBrand(String brandId) {
        toolshopService.brands().deleteBrand(brandId);
        createdBrandIds.remove(brandId);
    }

    @Step("Удалить бренды, созданные тестом")
    public void deleteCreatedBrands() {
        createdBrandIds.forEach(toolshopService.brands()::deleteBrand);
        createdBrandIds.clear();
    }

    @Step("Удалить оставшиеся тестовые бренды")
    public void deleteLeftoverTestBrands() {
        toolshopService.brands().getBrands().stream()
                .filter(BrandsTestData::isTestBrand)
                .map(BrandDto::getId)
                .forEach(toolshopService.brands()::deleteBrand);
    }
}
