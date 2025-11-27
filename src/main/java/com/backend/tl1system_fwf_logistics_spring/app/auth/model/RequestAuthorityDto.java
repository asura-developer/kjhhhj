package com.backend.tl1system_fwf_logistics_spring.app.auth.model;

public record RequestAuthorityDto(String sysCode,
                                  String roleCode,
                                  Boolean onlyExtend,
                                  Boolean requiredMenu,
                                  String platformCode) {
}
