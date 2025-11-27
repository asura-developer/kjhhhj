package com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileAuthorityFavorite.model;

import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRole.model.UserAuthSystemRole;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRole.model.UserAuthSystemRoleSaveDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserAuthMobileAuthorityFavoriteMapStruct {

     UserAuthMobileAuthorityFavorite userAuthMobileAuthorityFavoriteCreateDtoToUserAuthMobileAuthorityFavorite(UserAuthMobileAuthorityFavoriteCreateDto createDto);

     UserAuthMobileAuthorityFavorite userAuthMobileAuthorityFavoriteUpdateDtoToUserAuthMobileAuthorityFavorite(UserAuthMobileAuthorityFavoriteUpdateDto updateDto);

     @Mapping(target = "companySystemAuthority.companySystemAuthorityId", source = "companySystemAuthorityId")
     UserAuthMobileAuthorityFavorite userAuthMobileAuthorityFavoriteSaveDtoToUserAuthSystemRole(UserAuthMobileAuthorityFavoriteSaveDto userAuthMobileAuthorityFavoriteSaveDto);

}
