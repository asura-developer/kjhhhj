package com.backend.tl1system_fwf_logistics_spring.app.companySystemRole.util;

import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.model.CompanySystemAuthority;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.repository.CompanySystemAuthorityRepository;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemRole.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemRole.repository.CompanySystemRoleRepository;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemRoleAuthority.model.CompanySystemRoleAuthority;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemRoleAuthority.model.CompanySystemRoleAuthoritySaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemRoleAuthority.repository.CompanySystemRoleAuthorityRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.extension.Extension;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import lombok.RequiredArgsConstructor;
import lombok.experimental.ExtensionMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Component
@RequiredArgsConstructor
@ExtensionMethod({Extension.class})
public class CompanySystemRoleUtil {

    private final AppUtil appUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final CompanySystemRoleRepository companySystemRoleRepository;
    private final CompanySystemRoleAuthorityRepository companySystemRoleAuthorityRepository;
    private final CompanySystemAuthorityRepository companySystemAuthorityRepository;
    private final CompanySystemRoleMapStruct companySystemRoleMapStruct;

//    <<<<<< LISTING_DEFAULT_FIELDS >>>>>>
    private List<String> listingDefaultFields(Headers headers) {

        List<String> fields = new ArrayList<>();

        // Listing Default Fields
        fields.add("csr.company_system_role_id");
        fields.add("csr.company_system_role_code");
        fields.add("COALESCE(csrt.role_title, csr.role_title) as role_title_lang");

        return fields;
    }

//    <<<<<< LISTING_ALL_FIELDS >>>>>>
    private List<String> listingAllFields(Headers headers) {

        List<String> fields = listingDefaultFields(headers);

        fields.add("cpn.company_id");
        fields.add("cpn.company_code");
        fields.add("COALESCE(cpnt.company_title, cpn.company_title) as company_title_lang");

        fields.add("(" +
                "   case " +
                "       when csr.active_at <= now() and (csr.expire_at > now() or csr.expire_at is null) " +
                "           then 1 " +
                "       else 0" +
                "   end" +
                ") as active_status");

        fields.add("csr.enable_status");
        fields.add("csr.active_at");
        fields.add("csr.expire_at");

        fields.add("(csr.created_by) as csr_created_by");
        fields.add("(csr.created_at) as csr_created_at");

        fields.add("(csr.updated_by) as csr_updated_by");
        fields.add("(csr.updated_at) as csr_updated_at");

        return fields;
    }

//    <<<<<< GENERATE_LISTING_FILTER >>>>>>
    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize,
                                                     boolean isAllRecord, CompanySystemRoleFilterDto filterDto) {

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);
        filter.put("excludeCompanySystemRoleIds", filterDto != null && filterDto.excludeCompanySystemRoleIds() != null ? filterDto.excludeCompanySystemRoleIds() : new ArrayList<>());
        filter.put("roleTitle", filterDto != null ? filterDto.roleTitle() : null);
        filter.put("companyIds", filterDto != null && filterDto.companyIds() != null ? filterDto.companyIds() : new ArrayList<>());
        filter.put("companySystemRoleCodes", filterDto != null ? filterDto.companySystemRoleCodes() : new ArrayList<>());
        filter.put("activeStatus", filterDto != null ? filterDto.activeStatus() : null);
        filter.put("enableStatus", filterDto != null ? filterDto.enableStatus() : null);

        filter.put("pageNum", pageNum != null && pageNum > 0 ? pageNum : 1);
        filter.put("pageSize",
                isAllRecord ? 0 : (pageSize != null && (pageSize > 0 && pageSize < 501) ? pageSize : 25));
        // 25, 50, 100, 250, 500

        return filter;
    }

//    <<<<<< GENERATE_LISTING_FIELDS >>>>>>
    public List<String> generateListingFields(Headers headers, List<String> requestFields,
                                              List<Map<String, String>> sorting) {


//        <<<<<< DEFAULT_FIELDS >>>>>>
        List<String> fields = listingDefaultFields(headers);

        if (requestFields != null) {

            if (requestFields.size() == 1 && requestFields.get(0).equals("*")) {

                fields = listingAllFields(headers);
            } else {

                if (sorting != null) {

                    // Merge requestFields + sortingField
                    for (Map<String, String> stringStringMap : sorting) {

                        requestFields.add(stringStringMap.get("field"));
                    }
                }

                // <<<<<< ADD_REQUIRED_FIELDS >>>>>>
                for (String requestField : requestFields) {

                    switch (requestField) {

                        case "company":
                            fields.add("cpn.company_id");
                            fields.add("cpn.company_code");
                            fields.add("COALESCE(cpnt.company_title, cpn.company_title) as company_title_lang");
                            break;

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when csr.active_at <= now() and (csr.expire_at > now() or csr.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("csr.enable_status");
                            break;

                        case "activeAt":
                            fields.add("csr.active_at");
                            break;

                        case "expireAt":
                            fields.add("csr.expire_at");
                            break;

                        case "createdInfo":
                            fields.add("(csr.created_by) as csr_created_by");
                            fields.add("(csr.created_at) as csr_created_at");

                        case "createdBy":
                            fields.add("(csr.created_by) as csr_created_by");
                            break;

                        case "createdAt":
                            fields.add("(csr.created_at)  as csr_created_at");
                            break;

                        case "updatedInfo":
                            fields.add("(csr.updated_by) as csr_updated_by");
                            fields.add("(csr.updated_at) as csr_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(csr.updated_by) as csr_updated_by");
                            break;

                        case "updatedAt":
                            fields.add("(csr.updated_at) as csr_updated_at");
                            break;

                        default:
                            break;
                    }
                }
            }
        }
//        <<<<<< UNIQUE_FIELDS >>>>>>
        return new ArrayList<>(new HashSet<>(fields));
    }

//    <<<<<< GENERATE_SORTING_FIELDS >>>>>>
    public List<Map<String, String>> generateListingSorting(List<Map<String, String>> sorting) {

        List<Map<String, String>> sortFields = new ArrayList<>();

        if (sorting != null) {

            for (Map<String, String> sort : sorting) {

                switch (sort.get("field")) {

                    case "companySystemRoleCode":
                        sort.put("field", "csr.company_system_role_code");
                        sortFields.add(sort);
                        break;

                    case "roleTitle":
                        sort.put("field", "csr.role_title");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "csr.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "csr.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "csr.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "csr.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }
            }
        }

        return sortFields;
    }

//    <<<<<< CREATE_VALIDATION >>>>>>
    public void createValidation(Headers headers, CompanySystemRoleCreateDto createDto) {

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        // ROLE CODE FORMAT

        // CHECK ROLE CODE EXIST
        CompanySystemRole companySystemRole = companySystemRoleRepository.findByCompanySystemRoleCode(createDto.companySystemRoleCode().trim());

        if(!errStatus && companySystemRole != null){

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ROLE_CODE_ALREADY_EXIST") + " :(" + createDto.companySystemRoleCode() + ").";
        }

        // CHECK COMPANY SYSTEM AUTHORITY ID VALID
        if (createDto.companySystemRoleAuthorities() != null && !createDto.companySystemRoleAuthorities().isEmpty()) {
            for (CompanySystemRoleAuthoritySaveDto companySystemAuthorityDto : createDto.companySystemRoleAuthorities()) {

                if (!errStatus && companySystemAuthorityDto.companySystemAuthorityId() == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_SYSTEM_AUTHORITY_ID_REQUIRED");
                }

                CompanySystemAuthority companySystemAuthority = companySystemAuthorityRepository.findByCompanySystemAuthorityIdActive(companySystemAuthorityDto.companySystemAuthorityId());

                if (!errStatus && companySystemAuthority == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "AUTHORITY_ID_NOT_FOUND") + " :(" + companySystemAuthorityDto.companySystemAuthorityId() + ").";

                }
            }
        }

        if(errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }

    }

    public void updateValidation(Headers headers, CompanySystemRoleUpdateDto updateDto) {

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        CompanySystemRole companySystemRole = companySystemRoleRepository.findByCompanySystemRoleId(updateDto.companySystemRoleId());

        // CHECK COMPANY SYSTEM ROLE ID
        if(!errStatus && companySystemRole == null){

            errStatus = true;
            errCode = HttpStatus.NOT_FOUND;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_SYSTEM_ROLE_ID_NOT_FOUND") + " :(" + updateDto.companySystemRoleId() + ").";
        }

        // CHECK COMPANY SYSTEM ROLE CODE EXIST
        CompanySystemRole companySystemRoleExist = companySystemRoleRepository.findByCompanySystemRoleCode(updateDto.companySystemRoleCode(), updateDto.companySystemRoleId());

        if(!errStatus && companySystemRoleExist != null){

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_SYSTEM_ROLE_CODE_ALREADY_EXIST") + " :(" + updateDto.companySystemRoleCode() + ").";
        }

        // CHECK COMPANY SYSTEM AUTHORITY ID VALID
        if (updateDto.companySystemRoleAuthorities() != null && !updateDto.companySystemRoleAuthorities().isEmpty()) {

            for (CompanySystemRoleAuthoritySaveDto companySystemRoleAuthorityDto : updateDto.companySystemRoleAuthorities()) {

                if (!errStatus && companySystemRoleAuthorityDto.companySystemAuthorityId() == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_SYSTEM_AUTHORITY_ID_REQUIRED");
                }

                CompanySystemAuthority companySystemAuthority = companySystemAuthorityRepository.findByCompanySystemAuthorityIdActive(companySystemRoleAuthorityDto.companySystemAuthorityId());

                if (!errStatus && companySystemAuthority == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "AUTHORITY_ID_NOT_FOUND") + " :(" + companySystemRoleAuthorityDto.companySystemAuthorityId() + ").";

                }

                // VERIFY COMPANY SYSTEM ROLE AND COMPANY SYSTEM ROLE AUTHORITY
                if (companySystemRoleAuthorityDto.companySystemRoleAuthorityId() != null) {

                    CompanySystemRoleAuthority companySystemRoleAuthority = companySystemRoleAuthorityRepository.findByCompanySystemRoleAuthorityId(companySystemRoleAuthorityDto.companySystemRoleAuthorityId());

                    if (companySystemRoleAuthority != null) {

                        if (!errStatus && companySystemRole.getCompanySystemRoleId() != companySystemRoleAuthority.getCompanySystemRole().getCompanySystemRoleId()) {

                            errStatus = true;
                            errCode = HttpStatus.BAD_REQUEST;
                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_SYSTEM_ROLE_AUTHORITY_ID_IS_NOT_UNDER_THIS_COMPANY_SYSTEM_ROLE") + " :(" + companySystemRoleAuthorityDto.companySystemRoleAuthorityId() + ").";

                        }

                    }
                    else {

                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_SYSTEM_ROLE_AUTHORITY_ID_IS_NOT_FOUND") + " :(" + companySystemRoleAuthorityDto.companySystemRoleAuthorityId() + ").";
                    }

                }
            }
        }

        // VERIFY COMPANY SYSTEM ROLE AUTHORITY DELETE
        if (updateDto.deletedCompanySystemRoleAuthorityIds() != null && !updateDto.deletedCompanySystemRoleAuthorityIds().isEmpty()){

            for (UUID deletedCompanySystemRoleAuthorityId : updateDto.deletedCompanySystemRoleAuthorityIds()){

                CompanySystemRoleAuthority companySystemRoleAuthority = companySystemRoleAuthorityRepository.findByCompanySystemRoleAuthorityId(deletedCompanySystemRoleAuthorityId);

                if (companySystemRoleAuthority != null) {

                    if (!errStatus && companySystemRole.getCompanySystemRoleId() != companySystemRoleAuthority.getCompanySystemRole().getCompanySystemRoleId()) {

                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DELETED_COMPANY_SYSTEM_ROLE_AUTHORITY_ID_IS_NOT_UNDER_THIS_COMPANY_SYSTEM_ROLE") + " :(" + deletedCompanySystemRoleAuthorityId + ").";

                    }

                }

            }

        }

        if (errStatus){
            throw new ResponseStatusException(errCode, errMessage);
        }
    }

    public CompanySystemRole companySystemRoleCreateDtoToCompanySystemRole(CompanySystemRoleCreateDto createDto){

        CompanySystemRole companySystemRole = companySystemRoleMapStruct.companySystemRoleCreateDtoToCompanySystemRole(createDto);
        companySystemRole.setCompanySystemRoleAuthorities(companySystemRole.getCompanySystemRoleAuthorities() != null ? companySystemRole.getCompanySystemRoleAuthorities() : new ArrayList<>());
        companySystemRole.setDeletedCompanySystemRoleAuthorityIds(companySystemRole.getDeletedCompanySystemRoleAuthorityIds() != null ? companySystemRole.getDeletedCompanySystemRoleAuthorityIds() : new ArrayList<>());
        return companySystemRole;
    }
    public CompanySystemRole companySystemRoleUpdateDtoToCompanySystemRole(CompanySystemRoleUpdateDto updateDto){

        CompanySystemRole companySystemRole = companySystemRoleMapStruct.companySystemRoleUpdateDtoToCompanySystemRole(updateDto);
        companySystemRole.setCompanySystemRoleAuthorities(companySystemRole.getCompanySystemRoleAuthorities() != null ? companySystemRole.getCompanySystemRoleAuthorities() : new ArrayList<>());
        companySystemRole.setDeletedCompanySystemRoleAuthorityIds(companySystemRole.getDeletedCompanySystemRoleAuthorityIds() != null ? companySystemRole.getDeletedCompanySystemRoleAuthorityIds() : new ArrayList<>());
        return companySystemRole;
    }

    public CompanySystemRole data(Headers headers, CompanySystemRole companySystemRole, Integer updateStatus) {

        CompanySystemRole data;
        if (updateStatus == 0) {

            data = new CompanySystemRole();
            data.setCompanySystemRoleCode(companySystemRole.getCompanySystemRoleCode().strAccept(36));
            data.setCompany(headers.getCompany());
            data.setCreatedBy(headers.getOperatedBy());
            data.setCreatedAt(headers.getOperatedAt());
        } else {

            data = companySystemRoleRepository.findByCompanySystemRoleId(companySystemRole.getCompanySystemRoleId());
            data.setUpdatedBy(headers.getOperatedBy());
            data.setUpdatedAt(headers.getOperatedAt());
        }

        data.setRoleTitle(companySystemRole.getRoleTitle().strAccept(100));

        data.setActiveAt(companySystemRole.getActiveAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), companySystemRole.getActiveAt()) : data.getActiveAt());
        data.setExpireAt(companySystemRole.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), companySystemRole.getExpireAt()) : null);

        data.setOperationStatus(1);
        data.setVisibleStatus(1);
        data.setEnableStatus(companySystemRole.getEnableStatus() != null ? companySystemRole.getEnableStatus() : 0);
        data.setDeletedStatus(0);


        // COMPANY SYSTEM ROLE AUTHORITY DATA
        List<UUID> deletedCompanySystemRoleAuthorityIds = companySystemRole.getDeletedCompanySystemRoleAuthorityIds() != null ? appUtil.excludeUUIDBlank(companySystemRole.getDeletedCompanySystemRoleAuthorityIds()) : new ArrayList<>();

        List<CompanySystemRoleAuthority> companySystemRoleAuthorities = companySystemRole.getCompanySystemRoleAuthorities() != null ? companySystemRole.getCompanySystemRoleAuthorities() : new ArrayList<>();

        // REMOVE COMPANY SYSTEM ROLE AUTHORITY DUPLICATE VALUE
        List<CompanySystemRoleAuthority> newCompanySystemRoleAuthorities = new ArrayList<>();

        for (CompanySystemRoleAuthority systemRoleAuthority : companySystemRoleAuthorities) {

            boolean isExist = false;

            for (int j = 0; j <= newCompanySystemRoleAuthorities.size() - 1; j++) {

                if (newCompanySystemRoleAuthorities.get(j).getCompanySystemAuthority().getCompanySystemAuthorityId().equals(systemRoleAuthority.getCompanySystemAuthority().getCompanySystemAuthorityId())) {
                    isExist = true;
                    break;
                }
            }
            if (!isExist) {
                newCompanySystemRoleAuthorities.add(systemRoleAuthority);
            }
        }
        companySystemRoleAuthorities = newCompanySystemRoleAuthorities;


        for (CompanySystemRoleAuthority companySystemRoleAuthority : companySystemRoleAuthorities){

            if (companySystemRole.getCompanySystemRoleId() != null){

                CompanySystemRoleAuthority companySystemAuthorityExist = companySystemRoleAuthorityRepository.findCompanySystemAuthorityExistInCompanySystemRole(companySystemRole.getCompanySystemRoleId(), companySystemRoleAuthority.getCompanySystemAuthority().getCompanySystemAuthorityId());

                // REPLACE COMPANY SYSTEM ROLE AUTHORITY ID IF COMPANY SYSTEM AUTHORITY ID ALREADY EXIST
                if (companySystemAuthorityExist != null){

                    if (companySystemRoleAuthority.getCompanySystemRoleAuthorityId() == null){

                        companySystemRoleAuthority.setCompanySystemRoleAuthorityId(companySystemAuthorityExist.getCompanySystemRoleAuthorityId());

                    }

                    // REMOVE COMPANY SYSTEM ROLE AUTHORITY DELETED ARRAY IF IT EXIST IN COMPANY SYSTEM ROLE AUTHORITY LIST
                    boolean deleteExist = false;
                    for (UUID deletedCompanySystemRoleAuthorityId : deletedCompanySystemRoleAuthorityIds){

                        if (deletedCompanySystemRoleAuthorityId.equals(companySystemRoleAuthority.getCompanySystemRoleAuthorityId())){

                            deleteExist = true;
                            break;

                        }
                    }

                    if (deleteExist){

                        deletedCompanySystemRoleAuthorityIds = appUtil.removeArrayElement(deletedCompanySystemRoleAuthorityIds, companySystemRoleAuthority.getCompanySystemRoleAuthorityId());

                    }

                }
            }
            else {

                companySystemRoleAuthority.setCompanySystemRoleAuthorityId(null);

            }

            companySystemRoleAuthority.setActiveAt(appUtil.localDateTimeToUTC(headers.getTimezone(), companySystemRoleAuthority.getActiveAt()));
            companySystemRoleAuthority.setExpireAt( companySystemRoleAuthority.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), companySystemRoleAuthority.getExpireAt()) : null);

        }

        data.setCompanySystemRoleAuthorities(companySystemRoleAuthorities);
        data.setDeletedCompanySystemRoleAuthorityIds(companySystemRole.getCompanySystemRoleId() != null ? deletedCompanySystemRoleAuthorityIds : new ArrayList<>());

        return data;
    }
}