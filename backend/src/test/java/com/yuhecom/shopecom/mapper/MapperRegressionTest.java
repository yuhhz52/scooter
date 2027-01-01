package com.yuhecom.shopecom.mapper;

import com.yuhecom.shopecom.auth.dto.UsersDto;
import com.yuhecom.shopecom.auth.entity.Authority;
import com.yuhecom.shopecom.auth.entity.User;
import com.yuhecom.shopecom.dto.ProductDto;
import com.yuhecom.shopecom.dto.ProductResourceDto;
import com.yuhecom.shopecom.dto.ProductVariantDto;
import com.yuhecom.shopecom.entity.Product;
import com.yuhecom.shopecom.entity.ResourceType;
import com.yuhecom.shopecom.entity.ScooterSpec;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MapperRegressionTest {

    private ProductMapperImpl newProductMapper() {
        ProductMapperImpl mapper = new ProductMapperImpl();
        ReflectionTestUtils.setField(mapper, "productVariantMapper", new ProductVariantMapperImpl());
        ReflectionTestUtils.setField(mapper, "productResourceMapper", new ProductResourceMapperImpl());
        ReflectionTestUtils.setField(mapper, "scooterSpecMapper", new ScooterSpecMapperImpl());
        return mapper;
    }

    @Test
    void usersMapper_mapsAuthorityList() {
        User user = User.builder()
                .id(UUID.randomUUID())
                .firstName("A")
                .lastName("B")
                .email("a@example.com")
                .authorities(List.of(
                        Authority.builder().id(UUID.randomUUID()).roleCode("ROLE_USER").roleDescription("user").build(),
                        Authority.builder().id(UUID.randomUUID()).roleCode("ROLE_ADMIN").roleDescription("admin").build()))
                .addressList(Set.of())
                .build();

        UsersDto dto = new UsersMapperImpl().toDto(user);

        assertNotNull(dto);
        assertEquals(List.of("ROLE_USER", "ROLE_ADMIN"), dto.getAuthorityList());
    }

    @Test
    void productToDto_usesProductIdNotScooterSpecId() {
        UUID productId = UUID.randomUUID();
        UUID specId = UUID.randomUUID();
        ScooterSpec spec = ScooterSpec.builder()
                .id(specId)
                .motorPowerW(500)
                .maxSpeedKmh(45)
                .batteryCapacityAh(new BigDecimal("15.5"))
                .build();
        Product product = Product.builder()
                .id(productId)
                .name("Scooter")
                .slug("scooter")
                .brand("Brand")
                .price(BigDecimal.TEN)
                .newArrival(true)
                .scooterSpec(spec)
                .build();

        ProductDto dto = newProductMapper().toDto(product);

        assertEquals(productId, dto.getId(), "DTO id must be Product.id, not ScooterSpec.id");
        assertEquals(500, dto.getMotorPowerW());
        assertEquals(45, dto.getMaxSpeedKmh());
        assertEquals(new BigDecimal("15.5"), dto.getBatteryCapacityAh());
    }

    @Test
    void productToEntity_flattensSpecAndLinksBackReferences() {
        UUID productId = UUID.randomUUID();
        ProductVariantDto variantDto = ProductVariantDto.builder()
                .id(UUID.randomUUID()).color("Black").variantName("Std")
                .stockQuantity(3).additionalPrice(BigDecimal.ZERO).build();
        ProductResourceDto resourceDto = ProductResourceDto.builder()
                .id(UUID.randomUUID()).name("img").url("https://example.com/a.jpg")
                .type(ResourceType.IMAGE).isPrimary(true).build();
        ProductDto dto = ProductDto.builder()
                .id(productId).name("Scooter").slug("scooter").brand("Brand")
                .price(BigDecimal.TEN).newArrival(true)
                .motorPowerW(800).maxSpeedKmh(50)
                .categoryTypeId(UUID.randomUUID())
                .variants(List.of(variantDto))
                .productResources(List.of(resourceDto))
                .build();

        Product product = newProductMapper().toEntity(dto);

        assertEquals(productId, product.getId());
        assertNotNull(product.getScooterSpec());
        assertNull(product.getScooterSpec().getId());
        assertEquals(800, product.getScooterSpec().getMotorPowerW());
        assertSame(product, product.getScooterSpec().getProduct());
        assertEquals(1, product.getVariants().size());
        assertSame(product, product.getVariants().get(0).getProduct());
        assertEquals(1, product.getResources().size());
        assertSame(product, product.getResources().get(0).getProduct());
        assertTrue(product.getVariants().get(0).getActive());
    }

    @Test
    void productUpdate_doesNotOverwriteProductOrSpecId_andIgnoresNulls() {
        UUID productId = UUID.randomUUID();
        UUID specId = UUID.randomUUID();
        ScooterSpec spec = ScooterSpec.builder().id(specId).motorPowerW(300).maxSpeedKmh(40).build();
        Product product = Product.builder()
                .id(productId).name("Old").slug("old").brand("Brand")
                .price(BigDecimal.TEN).newArrival(false)
                .scooterSpec(spec)
                .build();
        ProductDto dto = ProductDto.builder()
                .id(UUID.randomUUID())
                .name("New")
                .motorPowerW(900)
                // maxSpeedKmh left null -> must be ignored
                .build();

        newProductMapper().updateEntityFromDto(dto, product);

        assertEquals(productId, product.getId());
        assertEquals(specId, product.getScooterSpec().getId());
        assertEquals("New", product.getName());
        assertEquals(900, product.getScooterSpec().getMotorPowerW());
        assertEquals(40, product.getScooterSpec().getMaxSpeedKmh());
        assertSame(product, product.getScooterSpec().getProduct());
    }
}
