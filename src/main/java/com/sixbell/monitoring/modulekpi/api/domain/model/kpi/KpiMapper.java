package com.sixbell.monitoring.modulekpi.api.domain.model.kpi;

import com.sixbell.monitoring.modulekpi.api.domain.model.category.Category;
import com.sixbell.monitoring.modulekpi.api.domain.model.category.CategoryDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface KpiMapper {

    @Mapping(target = "category", source = "category")
    KpiDTO toDto(Kpi kpi);

    List<KpiDTO> toDtoList(List<Kpi> kpis);

    default CategoryDTO toCategoryDto(Category category) {
        if (category == null) {
            return null;
        }
        return new CategoryDTO(category.getId(), category.getName(), category.getStatus());
    }
}
