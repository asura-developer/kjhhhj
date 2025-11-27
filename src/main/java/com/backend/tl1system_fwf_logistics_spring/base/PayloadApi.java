package com.backend.tl1system_fwf_logistics_spring.base;

import lombok.Builder;

@Builder
public record PayloadApi<T>(Boolean success,
                            Integer code,
                            String message,
                            String error,
                            T payload) { }

