package com.yuhecom.shopecom.mapper;

import com.yuhecom.shopecom.dto.CategoryDto;
import com.yuhecom.shopecom.dto.CategoryTypeDto;
import com.yuhecom.shopecom.entity.Category;
import com.yuhecom.shopecom.entity.CategoryType;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    CategoryDto toDto(Category category);

    Category toEntity(CategoryDto categoryDto);

    List<CategoryDto> toDtoList(List<Category> categories);

    List<Category> toEntityList(List<CategoryDto> dtos);

    // The parent reference is intentionally dropped to break the
    // Category <-> CategoryType cycle; callers re-link it after mapping.
    @Mapping(target = "category", ignore = true)
    CategoryTypeDto toCategoryTypeDto(CategoryType categoryType);

    @Mapping(target = "category", ignore = true)
    CategoryType toCategoryType(CategoryTypeDto dto);

    List<CategoryTypeDto> toCategoryTypeDtoList(List<CategoryType> categoryTypes);

    List<CategoryType> toCategoryTypeList(List<CategoryTypeDto> dtos);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "categoryTypes", ignore = true)
    void updateCategoryFromDto(CategoryDto dto, @MappingTarget Category entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    void updateCategoryTypeFromDto(CategoryTypeDto dto, @MappingTarget CategoryType entity);
}
