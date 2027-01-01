package com.yuhecom.shopecom.mapper;

import com.yuhecom.shopecom.dto.ProductDto;
import com.yuhecom.shopecom.entity.CategoryType;
import com.yuhecom.shopecom.entity.Product;
import org.mapstruct.AfterMapping;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;
import java.util.UUID;

@Mapper(
        componentModel = "spring",
        uses = {ProductVariantMapper.class, ProductResourceMapper.class, ScooterSpecMapper.class},
        unmappedTargetPolicy = ReportingPolicy.WARN
)
public interface ProductMapper {

    List<ProductDto> toDtoList(List<Product> products);

    @Mapping(target = "categoryType", source = "categoryTypeId", qualifiedByName = "idToCategoryType")
    @Mapping(target = "scooterSpec", source = ".", qualifiedByName = "specToEntity")
    @Mapping(source = "variants", target = "variants")
    @Mapping(source = "productResources", target = "resources")
    Product toEntity(ProductDto productDto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "categoryType", source = "categoryTypeId", qualifiedByName = "idToCategoryType")
    @Mapping(target = "scooterSpec", source = ".", qualifiedByName = "specUpdateEntity")
    @Mapping(source = "variants", target = "variants")
    @Mapping(source = "productResources", target = "resources")
    void updateEntityFromDto(ProductDto productDto, @MappingTarget Product product);

    @Mapping(source = "id", target = "id")
    @Mapping(source = "categoryType.category.id", target = "categoryId")
    @Mapping(source = "categoryType.category.name", target = "categoryName")
    @Mapping(source = "categoryType.id", target = "categoryTypeId")
    @Mapping(source = "categoryType.name", target = "categoryTypeName")
    @Mapping(source = "variants", target = "variants")
    @Mapping(source = "resources", target = "productResources")
    @Mapping(target = ".", source = "scooterSpec", qualifiedByName = "specToDto")
    ProductDto toDto(Product product);

    @Named("idToCategoryType")
    default CategoryType mapCategoryTypeIdToCategoryType(UUID categoryTypeId) {
        if (categoryTypeId == null) {
            return null;
        }
        CategoryType categoryType = new CategoryType();
        categoryType.setId(categoryTypeId);
        return categoryType;
    }

    @AfterMapping
    default void linkProductRelations(@MappingTarget Product product) {
        if (product == null) {
            return;
        }
        if (product.getResources() != null) {
            product.getResources().forEach(r -> r.setProduct(product));
        }
        if (product.getVariants() != null) {
            product.getVariants().forEach(v -> v.setProduct(product));
        }
        if (product.getScooterSpec() != null) {
            product.getScooterSpec().setProduct(product);
        }
    }
}
