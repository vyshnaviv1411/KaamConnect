package com.example.demo.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.demo.dto.ServiceCategoryResponse;
import com.example.demo.dto.ServiceSpecialisationResponse;
import com.example.demo.service.ServiceCategoryAdminService;

@ExtendWith(MockitoExtension.class)
class WorkerCatalogControllerTest {

    private static final Long CATEGORY_ID = 12L;

    @Mock
    private ServiceCategoryAdminService categoryService;

    private WorkerCatalogController controller;

    @BeforeEach
    void setUp() {
        controller = new WorkerCatalogController(categoryService);
    }

    @Test
    void activeCategoriesComeFromExistingCategoryService() {
        List<ServiceCategoryResponse> categories = List.of(
                category(1L, true),
                category(2L, true));
        when(categoryService.getActiveCategories()).thenReturn(categories);

        var response = controller.getActiveCategories();

        assertSame(categories, response.getBody());
        verify(categoryService).getActiveCategories();
    }

    @Test
    void specialisationsIncludeOnlyActiveItemsUnderActiveCategory() {
        when(categoryService.getCategory(CATEGORY_ID))
                .thenReturn(category(CATEGORY_ID, true));
        when(categoryService.getSpecialisationsByCategory(CATEGORY_ID))
                .thenReturn(List.of(
                        specialisation(21L, true),
                        specialisation(22L, false)));

        var response = controller.getActiveSpecialisations(CATEGORY_ID);

        assertEquals(1, response.getBody().size());
        assertEquals(21L,
                response.getBody().get(0).getSpecialisationId());
    }

    @Test
    void inactiveCategoryDoesNotExposeItsSpecialisations() {
        when(categoryService.getCategory(CATEGORY_ID))
                .thenReturn(category(CATEGORY_ID, false));

        var response = controller.getActiveSpecialisations(CATEGORY_ID);

        assertEquals(List.of(), response.getBody());
    }

    @Test
    void catalogueRoutesStayUnderWorkerApiPrefix() throws Exception {
        assertEquals("/api/worker/catalog",
                WorkerCatalogController.class
                        .getAnnotation(RequestMapping.class).value()[0]);

        assertEquals("/categories",
                WorkerCatalogController.class
                        .getMethod("getActiveCategories")
                        .getAnnotation(GetMapping.class).value()[0]);

        assertEquals("/categories/{categoryId}/specialisations",
                WorkerCatalogController.class
                        .getMethod("getActiveSpecialisations", Long.class)
                        .getAnnotation(GetMapping.class).value()[0]);
    }

    private ServiceCategoryResponse category(Long id, boolean active) {
        ServiceCategoryResponse response = new ServiceCategoryResponse();
        response.setCategoryId(id);
        response.setActive(active);
        return response;
    }

    private ServiceSpecialisationResponse specialisation(
            Long id,
            boolean active) {
        ServiceSpecialisationResponse response =
                new ServiceSpecialisationResponse();
        response.setSpecialisationId(id);
        response.setActive(active);
        return response;
    }
}
