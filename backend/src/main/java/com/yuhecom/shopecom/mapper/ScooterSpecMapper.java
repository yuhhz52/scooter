package com.yuhecom.shopecom.mapper;

import com.yuhecom.shopecom.dto.ProductDto;
import com.yuhecom.shopecom.entity.ScooterSpec;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

/**
 * Maps the flat spec fields carried by {@link ProductDto} to/from the
 * nested {@link ScooterSpec} entity owned by Product.
 *
 * <p>{@code id} and {@code product} are never taken from the DTO: the spec
 * id is database-generated and the product back-reference is wired by
 * {@code ProductMapper.linkProductRelations} after mapping.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.WARN)
public interface ScooterSpecMapper {

    @Named("specToEntity")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "product", ignore = true)
    ScooterSpec toEntity(ProductDto dto);

    @Named("specUpdateEntity")
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "product", ignore = true)
    void updateEntityFromDto(ProductDto dto, @MappingTarget ScooterSpec spec);

    @Named("specToDto")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "name", ignore = true)
    @Mapping(target = "slug", ignore = true)
    @Mapping(target = "brand", ignore = true)
    @Mapping(target = "shortDescription", ignore = true)
    @Mapping(target = "description", ignore = true)
    @Mapping(target = "price", ignore = true)
    @Mapping(target = "salePrice", ignore = true)
    @Mapping(target = "rating", ignore = true)
    @Mapping(target = "totalSold", ignore = true)
    @Mapping(target = "featured", ignore = true)
    @Mapping(target = "newArrival", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "sku", ignore = true)
    @Mapping(target = "categoryId", ignore = true)
    @Mapping(target = "categoryName", ignore = true)
    @Mapping(target = "categoryTypeId", ignore = true)
    @Mapping(target = "categoryTypeName", ignore = true)
    @Mapping(target = "variants", ignore = true)
    @Mapping(target = "productResources", ignore = true)
    ProductDto toDto(ScooterSpec spec);
}
