package com.backend.tl1system_fwf_logistics_spring.app.userAuth.model;

import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileAuthorityFavorite.model.UserAuthMobileAuthorityFavoriteSaveDto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UserAuthSaveMobileAuthorityFavoriteDto(
        List<UserAuthMobileAuthorityFavoriteSaveDto> userAuthMobileAuthorityFavorites,
        List<UUID> deletedUserAuthMobileAuthorityFavoriteIds

) {}
