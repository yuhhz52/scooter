package com.yuhecom.shopecom.mapper;

import com.yuhecom.shopecom.auth.dto.UsersDto;
import com.yuhecom.shopecom.auth.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;
import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.WARN)
public interface UsersMapper {

    @Mapping(source = "authorities", target = "authorityList", qualifiedByName = "authoritiesToAuthorityList")
    UsersDto toDto(User user);

    @Named("authoritiesToAuthorityList")
    default List<String> authoritiesToAuthorityList(Collection<? extends GrantedAuthority> authorities) {
        if (authorities == null) {
            return null;
        }
        return authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
    }
}
