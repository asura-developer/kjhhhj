package com.backend.tl1system_fwf_logistics_spring.app.fileManager.util;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.FileUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import org.apache.ibatis.jdbc.SQL;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Component
public class FileManagerUtil {

    private MsgLocaleUtil msgLocaleUtil;
    private FileUtil fileUtil;
    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;

    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setFileUtil(FileUtil fileUtil) {
        this.fileUtil = fileUtil;
    }
    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void base64UploadValidation(Headers headers, String base64, Integer thumbnailStatus){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        if (thumbnailStatus == 1){

            if (!Objects.equals(fileUtil.getBase64FileType(base64), "image")){

                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ALLOW_IMAGE_ONLY");

            }
        }

        if(!errStatus && Strings.isBlank(base64)){

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "REQUIRED_BASE64");

        }


        if(!errStatus &&  !fileUtil.isBase64(base64)){

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "INVALID_BASE64");

        }

        if (errStatus){

            throw new ResponseStatusException(errCode, errMessage);

        }

    }

    public void base64UploadValidation(Headers headers, List<String> arrBase64, Integer thumbnailStatus){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        for (String base64 : arrBase64){

            if (thumbnailStatus == 1){

                if (!Objects.equals(fileUtil.getBase64FileType(base64), "image")){

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ALLOW_IMAGE_ONLY");

                }
            }

            if(!errStatus && Strings.isBlank(base64)){

                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "REQUIRED_BASE64");

            }


            if(!errStatus &&  !fileUtil.isBase64(base64)){

                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "INVALID_BASE64");

            }
        }


        if (errStatus){

            throw new ResponseStatusException(errCode, errMessage);

        }

    }

    public void formUploadValidation(Headers headers, MultipartFile file, Integer thumbnailStatus){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        if (thumbnailStatus == 1){


            if (!Objects.equals(fileUtil.getFileType(file), "image")){

                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ALLOW_IMAGE_ONLY");

            }
        }

        if(file == null || file.isEmpty() ){

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "REQUIRED_FILE_UPLOAD");

        }

        if (errStatus){

            throw new ResponseStatusException(errCode, errMessage);

        }

    }
    public void formUploadValidation(Headers headers, List<MultipartFile> files, Integer thumbnailStatus){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        for (MultipartFile file : files) {

            if (thumbnailStatus == 1){

                if (!Objects.equals(fileUtil.getFileType(file), "image")){

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ALLOW_IMAGE_ONLY");

                }
            }
            if (!errStatus && (file == null || file.isEmpty())) {

                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "REQUIRED_FILE_UPLOAD");

            }
        }

        if (errStatus){

            throw new ResponseStatusException(errCode, errMessage);

        }

    }
    public Map<String, Object> getSelectionByFileManagerId(Headers headers, UUID fileManagerId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("file_manager as fmg");

        sql.WHERE("fmg.file_manager_id" + appUtil.uuidToStringWithQuote(fileManagerId));

        sql.AND();
        sql.WHERE("fmg.deleted_status = 0");

        sql.SELECT("fmg.file_manager_id");
        sql.SELECT("fmg.file_title");
        sql.SELECT("fmg.file_url");
        sql.SELECT("fmg.thumbnail_url");
        sql.SELECT("fmg.file_type");
        sql.SELECT("fmg.file_extension");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("fileManagerId" ,appUtil.hasColumn(rs, "file_manager_id"));
            objMap.put("fileTitle" ,appUtil.hasColumn(rs, "file_title"));
            objMap.put("fileUrl" ,appUtil.hasColumn(rs, "file_url"));
            objMap.put("thumbnailUrl" ,appUtil.hasColumn(rs, "thumbnail_url"));
            objMap.put("fileType" ,appUtil.hasColumn(rs, "file_type"));
            objMap.put("fileExtension" ,appUtil.hasColumn(rs, "file_extension"));

            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            if (isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "FILE_MANAGER_ID_NOT_FOUND");
            }
        }

        return null;
    }
}
