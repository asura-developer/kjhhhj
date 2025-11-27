package com.backend.tl1system_fwf_logistics_spring.app.country.model;

import jakarta.validation.constraints.NotNull;
import java.util.*;

public record CountryDetailDto( @NotNull UUID countryId ) {

}
