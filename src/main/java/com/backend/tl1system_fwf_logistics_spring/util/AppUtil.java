package com.backend.tl1system_fwf_logistics_spring.util;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.Date;

@Component
public class AppUtil {

    private final String HMAC_SHA512 = "HmacSHA512";
    private final String HMAC_SHA256 = "HmacSHA256";

    @Value("${project.key}")
    private String projectKey;

    @Value("${project.aes-key}")
    private String projectAESKey;

    public static String aesGenerateKey() throws Exception {
        KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
        keyGenerator.init(256); // Use 128, 192, or 256 bits
        SecretKey secretKey = keyGenerator.generateKey();
        return Base64.getEncoder().encodeToString(secretKey.getEncoded());
    }

    public String aesEncrypt(String data){

        try {
            byte[] decodedKey = Base64.getDecoder().decode(projectAESKey);
            SecretKeySpec secretKey = new SecretKeySpec(decodedKey, "AES");

            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);

            byte[] encryptedBytes = cipher.doFinal(data.getBytes());
            return Base64.getEncoder().encodeToString(encryptedBytes);
        }
        catch (Exception e){
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.toString());
        }
    }
    public String aesDecrypt(String encryptedData){

        try {

            byte[] decodedKey = Base64.getDecoder().decode(projectAESKey);
            SecretKeySpec secretKey = new SecretKeySpec(decodedKey, "AES");

            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.DECRYPT_MODE, secretKey);

            byte[] decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(encryptedData));
            return new String(decryptedBytes);

        }
        catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Decode Error");
        }
    }

    public String generateHmacSHA512Base64(String value){

        Mac hmacSha512;
        String result = null;

        try {
            final byte[] byteKey = projectKey.getBytes(StandardCharsets.UTF_8);
            hmacSha512 = Mac.getInstance(HMAC_SHA512);
            SecretKeySpec keySpec = new SecretKeySpec(byteKey, HMAC_SHA512);
            hmacSha512.init(keySpec);
            byte[] macData = hmacSha512.doFinal(value.getBytes(StandardCharsets.UTF_8));

            result = Base64.getEncoder().encodeToString(macData);

        } catch (InvalidKeyException | NoSuchAlgorithmException e) {
            e.printStackTrace();
        }

        return result;

    }
    public String generateHmacSHA256Base64(String value){

        Mac hmacSha256;
        String result = null;

        try {
            final byte[] byteKey = projectKey.getBytes(StandardCharsets.UTF_8);
            hmacSha256 = Mac.getInstance(HMAC_SHA256);
            SecretKeySpec keySpec = new SecretKeySpec(byteKey, HMAC_SHA256);
            hmacSha256.init(keySpec);
            byte[] macData = hmacSha256.doFinal(value.getBytes(StandardCharsets.UTF_8));

            result = Base64.getEncoder().encodeToString(macData);

        } catch (InvalidKeyException | NoSuchAlgorithmException e) {
            e.printStackTrace();
        }

        return result;

    }
    public String generateHmacSHA512Hex(String value){

        Mac hmacSha512;
        String result = null;

        try {
            final byte[] byteKey = projectKey.getBytes(StandardCharsets.UTF_8);
            hmacSha512 = Mac.getInstance(HMAC_SHA512);
            SecretKeySpec keySpec = new SecretKeySpec(byteKey, HMAC_SHA512);
            hmacSha512.init(keySpec);
            byte[] macData = hmacSha512.doFinal(value.getBytes(StandardCharsets.UTF_8));

            result = bytesToHex(macData);

        } catch (InvalidKeyException | NoSuchAlgorithmException e) {
            e.printStackTrace();
        }

        return result;

    }
    public String generateHmacSHA256Hex(String value){

        Mac hmacSha256;
        String result = null;

        try {
            final byte[] byteKey = projectKey.getBytes(StandardCharsets.UTF_8);
            hmacSha256 = Mac.getInstance(HMAC_SHA256);
            SecretKeySpec keySpec = new SecretKeySpec(byteKey, HMAC_SHA256);
            hmacSha256.init(keySpec);
            byte[] macData = hmacSha256.doFinal(value.getBytes(StandardCharsets.UTF_8));

            result = bytesToHex(macData);

        } catch (InvalidKeyException | NoSuchAlgorithmException e) {
            e.printStackTrace();
        }

        return result;

    }
    public boolean verifyHmacSHA512Base64(String value, String receivedHmacSHA512){

        String hmacSha512 = generateHmacSHA512Base64(value);

        return Objects.equals(hmacSha512, receivedHmacSHA512);
    }
    public boolean verifyHmacSHA256Base64(String value, String receivedHmacSHA256){

        String hmacSha256 = generateHmacSHA256Base64(value);

        return Objects.equals(hmacSha256, receivedHmacSHA256);
    }
    public boolean verifyHmacSHA512Hex(String value, String receivedHmacSHA512){

        String hmacSha512 = generateHmacSHA512Hex(value);

        return Objects.equals(hmacSha512, receivedHmacSHA512);
    }
    public boolean verifyHmacSHA256Hex(String value, String receivedHmacSHA256){

        String hmacSha256 = generateHmacSHA256Hex(value);

        return Objects.equals(hmacSha256, receivedHmacSHA256);
    }
    private static String bytesToHex(byte[] bytes) {

        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0'); // Add leading zero for single-digit hex values
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }

    public List<Map<String, Object>> instanceUniqueArrayObject(List<Map<String, Object>> Data, String field){

        List<Map<String, Object>> existData = new ArrayList<>();

        for (Map<String, Object> item : Data){

            if(item.get(field) != null) {

                if(existData.isEmpty()){

                    existData.add(item);
                }
                else {

                    boolean exist = false;

                    for (Map<String, Object> existItem : existData) {

                        if(existItem.get(field) != null && item.get(field).equals(existItem.get(field))){

                            exist = true;
                            break;
                        }
                    }

                    if(!exist){

                        existData.add(item);
                    }
                }
            }
        }

        return existData;
    }

    public Object hasColumn(ResultSet rs, String columnName) throws SQLException {
        
        ResultSetMetaData rsmd = rs.getMetaData();

        int columns = rsmd.getColumnCount();

        for (int x = 1; x <= columns; x++) {

            if (columnName.equals(rsmd.getColumnName(x))) {

                int columnType = rsmd.getColumnType(x);
                JDBCType jdbcType = JDBCType.valueOf(columnType);

                switch (jdbcType.toString()){

                    case "TIMESTAMP":
                        return rs.getString(columnName);

                    default:
                        return rs.getObject(columnName);

                }
            }
        }

        return null;
    }

    public boolean isNumber(String strNum) {

        if (strNum == null) {
            return false;
        }

        try {

            double d = Double.parseDouble(strNum);

        } catch (NumberFormatException nfe) {

            return false;

        }

        return true;
    }
    public <T> T mapToModel(Map<String, Object> map, Class<T> valueType){
        ObjectMapper objMapper = new ObjectMapper();
        objMapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        return objMapper.convertValue(map, valueType);
    }
    public String getLanguage(Headers headers){
        return Strings.isNotBlank(headers.getLanguage()) ? "_" + headers.getLanguage() : "";
    }
    public UUID uuidFromString(String uuid){
        return Strings.isNotBlank(uuid) ? UUID.fromString(uuid) : null;
    }

    public String uuidToStringWithQuote(UUID uuid){
        return uuid != null ? " = '" + uuid + "'" : " is null ";
    }
    public String uuidToString(UUID uuid){ return uuid != null ? "'" + uuid + "'" : null; }

    public List<String> arrayListBinding(List<String> list1, List<String> list2) {

        List<String> list = removeArrayDuplicate(list1);

        for (String s : list2) {
            boolean isExist = false;
            for (int j = 0; j < list1.size(); j++) {
                if (Objects.equals(s, list.get(j))) {
                    isExist = true;
                    break;
                }
            }
            if (!isExist) {
                list.add(s);
            }
        }
        return list;
    }

    public <T> List<T> removeArrayDuplicate(List<T> list)
    {
        List<T> newList = new ArrayList<T>();
        for (T element : list) {
            if (!newList.contains(element)) {
                newList.add(element);
            }
        }
        return newList;
    }
    public <T> List<T> removeArrayElement(List<T> input, Object deleteElement) {

        List result = new ArrayList();

        for(T item : input) {

            if (!deleteElement.equals(item)) {
                result.add(item);
            }
        }

        return result;
    }
    public boolean allCharactersSame(String str)
    {
        int n = str.length();
        for (int i = 1; i < n; i++)
            if (str.charAt(i) != str.charAt(0))
                return false;

        return true;
    }

    public boolean isUUID(String uuid) {

        return uuid.matches("[0-9a-f]{8}-[0-9a-f]{4}-[1-5][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}");
    }
    public boolean isUUID(List<String> uuids) {

        for (String uuid : uuids){
            if (uuid.matches("[0-9a-f]{8}-[0-9a-f]{4}-[1-5][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}")) {
                return true;
            }
        }
        return false;
    }
    public LocalDateTime localDateTimeToUTC(String timezone, LocalDateTime dateTime){

        if (dateTime != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            ZonedDateTime zonedNZ = ZonedDateTime.of(dateTime, ZoneId.of(timezone));
            LocalDateTime localUTC = zonedNZ.withZoneSameInstant(ZoneId.of("UTC")).toLocalDateTime();
            return LocalDateTime.parse(localUTC.format(formatter), formatter);
        }

        return null;
    }

    public LocalDateTime utcToLocalDateTime(String timezone, LocalDateTime dateTime){

        if (dateTime != null) {

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            ZonedDateTime zonedUTC = ZonedDateTime.of(dateTime, ZoneId.of("UTC"));
            LocalDateTime localNZ = zonedUTC.withZoneSameInstant(ZoneId.of(timezone)).toLocalDateTime();
            return LocalDateTime.parse(localNZ.format(formatter), formatter);

        }

        return null;
    }
    public String utcToLocalDateTime(String timezone, Object dateTime){

        String strDateTime = (String) dateTime;

        if (strDateTime != null) {

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            strDateTime = dateTimeFormatter(strDateTime);
            LocalDateTime utcDateTime = LocalDateTime.parse(strDateTime, formatter);
            ZonedDateTime zonedNZ = ZonedDateTime.of(utcDateTime, ZoneId.of("UTC"));
            LocalDateTime localDateTime = zonedNZ.withZoneSameInstant(ZoneId.of(timezone)).toLocalDateTime();

            return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(Timestamp.valueOf(localDateTime));

        }
        return null;
    }

    public List<UUID> excludeUUIDBlank(List<UUID> uuids){
        List<UUID> newUUIDs = new ArrayList<>();
        for (UUID uuid : uuids){
            if (uuid != null){
                newUUIDs.add(uuid);
            }
        }
        return newUUIDs;
    }
    public LocalTime utcToLocalTime(String timezone, Object dateTime){

        String strDateTime = (String) dateTime;

        if (strDateTime != null) {

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            strDateTime = dateTimeFormatter(strDateTime);
            LocalDateTime utcDateTime = LocalDateTime.parse(strDateTime, formatter);
            ZonedDateTime zonedNZ = ZonedDateTime.of(utcDateTime, ZoneId.of("UTC"));
            LocalDateTime localDateTime = zonedNZ.withZoneSameInstant(ZoneId.of(timezone)).toLocalDateTime();

            return localDateTime.toLocalTime();

        }
        return null;
    }

    public LocalTime utcToLocalTime(String timezone, LocalDateTime dateTime){

        if (dateTime != null) {

            ZonedDateTime zonedNZ = ZonedDateTime.of(dateTime, ZoneId.of("UTC"));

            return zonedNZ.withZoneSameInstant(ZoneId.of(timezone)).toLocalTime();

        }

        return null;
    }

    public LocalDate utcToLocalDate(String timezone, LocalDateTime dateTime){

        if (dateTime != null) {

            ZonedDateTime zonedNZ = ZonedDateTime.of(dateTime, ZoneId.of("UTC"));

            return zonedNZ.withZoneSameInstant(ZoneId.of(timezone)).toLocalDate();

        }

        return null;

    }

    public LocalDate localDateToUTC(String timezone, LocalDateTime dateTime){

        if (dateTime != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            ZonedDateTime zonedNZ = ZonedDateTime.of(dateTime, ZoneId.of(timezone));
            LocalDateTime localUTC = zonedNZ.withZoneSameInstant(ZoneId.of("UTC")).toLocalDateTime();
            return LocalDate.parse(localUTC.format(formatter), formatter);
        }
        return null;
    }

    public String dateTimeFormatter(String timestamp){
        if (Strings.isNotBlank(timestamp)) {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            return simpleDateFormat.format(Timestamp.valueOf(timestamp));
        }
        return null;
    }

    public LocalDateTime localDateTimePassValue(Object dateTime){

        if (dateTime != null) {
            if (dateTime.toString().matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}")) {
                dateTime += ":00";
            }

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

            return LocalDateTime.parse(dateTimeFormatter(dateTime.toString()), formatter);
        }

        return null;
    }
    public LocalTime localTimePassValue(Object dateTime){


        if (dateTime != null) {

            if (dateTime.toString().matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}")) {
                dateTime += ":00";
            }

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            return LocalDateTime.parse(dateTimeFormatter(dateTime.toString()), formatter).toLocalTime();
        }

        return null;
    }

    public LocalTime calTimeDuration(LocalDateTime fromAt, LocalDateTime toAt){

        String time = "00:00:00";

        if (fromAt != null && toAt != null && fromAt.isBefore(toAt)){

            Duration duration = Duration.between(fromAt, toAt);
            time = String.format("%02d:%02d:%02d", duration.toHours(), duration.toMinutesPart(), duration.toSecondsPart());

        }

        return LocalTime.parse(time);
    }

    public Integer calTimeDurationInt(LocalDateTime fromAt, LocalDateTime toAt){

        String strTime = "00:00:00";
        int timeInSecond = 0;

        if (fromAt != null && toAt != null && fromAt.isBefore(toAt)){

            Duration duration = Duration.between(fromAt, toAt);
            strTime = String.format("%02d:%02d:%02d", duration.toHours(), duration.toMinutesPart(), duration.toSecondsPart());

            String[] t = strTime.split(":");

            int hour = Integer.parseInt(t[0]);
            int minute = Integer.parseInt(t[1]);
            int second = Integer.parseInt(t[2]);

            timeInSecond = second + (60 * minute) + (3600 * hour);

        }

        return timeInSecond;
    }

    public Integer calTimeDurationInt(Integer fromAt, Integer toAt){

        int time = 0;

        if (fromAt != null && toAt != null && fromAt < toAt){

            time = toAt - fromAt;

        }

        return time;
    }

    public LocalTime calTimeDuration(LocalTime fromTime, LocalTime toTime){

        String time = "00:00:00";

        if (fromTime != null && toTime != null && fromTime.isBefore(toTime)) {

            Duration duration = Duration.between(fromTime, toTime);
            time = String.format("%02d:%02d:%02d", duration.toHours(), duration.toMinutesPart(), duration.toSecondsPart());
        }

        return LocalTime.parse(time);
    }

    public Integer calTimeDurationInt(LocalTime fromTime, LocalTime toTime){

        String time = "00:00:00";

        if (fromTime != null && toTime != null && fromTime.isBefore(toTime)) {

            Duration duration = Duration.between(fromTime, toTime);
            time = String.format("%02d:%02d:%02d", duration.toHours(), duration.toMinutesPart(), duration.toSecondsPart());
        }

        return LocalTime.parse(time).toSecondOfDay();
    }

    public Object secondToTime(int totalSecond){

        int hours = totalSecond / 3600;
        int minutes = (totalSecond % 3600) / 60;
        int seconds = totalSecond % 60;

        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }

    public String getDayName(String date){

        Date dateFormat = null;

        try {

            dateFormat = new SimpleDateFormat("yyyy-MM-dd").parse(date);

        }
        catch (Exception e){

            return null;
        }

        return new SimpleDateFormat("EEEE", Locale.ENGLISH).format(dateFormat);
    }

    public Double calDestinationDistanceMeter(Double originLatitude, Double originLongitude, Double destinationLatitude, Double destinationLongitude) {

        int EARTH_RADIUS = 6371;

        if (originLatitude != null && originLongitude != null && destinationLatitude != null && destinationLongitude != null) {

            double lat1Rad = Math.toRadians(originLatitude);
            double lat2Rad = Math.toRadians(destinationLatitude);
            double lon1Rad = Math.toRadians(originLongitude);
            double lon2Rad = Math.toRadians(destinationLongitude);

            double x = (lon2Rad - lon1Rad) * Math.cos((lat1Rad + lat2Rad) / 2);
            double y = (lat2Rad - lat1Rad);

            return (Math.sqrt(x * x + y * y) * EARTH_RADIUS) * 1000;

        }

        return null;
    }

    public Boolean mapKeyContain(List<Map<String, String>> maps, String value){
        for (Map<String, String> map : maps){
            if (Objects.equals(map.get("field"), value)){
                return true;
            }
        }
        return false;
    }

    public int countCharacter(String stringValue, Character charTarget){

        int count = 0;

        if (Strings.isNotBlank(stringValue)) {

            for (int i = 0; i < stringValue.length(); i++) {

                if (charTarget != null && !Character.isWhitespace(charTarget)) {
                    if (stringValue.charAt(i) == charTarget) {
                        count++;
                    }
                }
                else {
                    count++;
                }
            }
        }

        return count;
    }

    public boolean validLatLongFormat(String latLong){

        boolean status = false;

        if (Strings.isNotBlank(latLong)) {

            latLong = latLong.replace(" ", "");

            if (countCharacter(latLong, ',') == 1) {

                String[] latLongs = latLong.split(",");
                Double latitude = isNumber(latLongs[0]) ? Double.parseDouble(latLongs[0]) : null;
                Double longitude = isNumber(latLongs[1]) ? Double.parseDouble(latLongs[1]) : null;

                if (latitude != null && longitude != null) {
                    status = true;
                }
            }
        }

        return status;
    }
    public List<String> acceptLanguageCodes(List<String> languageCodes){

        List<String> acceptLanguageCodes = List.of("en", "kh", "cn");
        List<String> newLanguageCodes = new ArrayList<>();

        for (String languageCode : languageCodes){
            languageCode = languageCode.toLowerCase();
            languageCode = Objects.equals(languageCode, "km") ? "kh" : languageCode;

            if (Strings.isNotBlank(languageCode) && acceptLanguageCodes.contains(languageCode)) {
                newLanguageCodes.add(languageCode);
            }
        }

        newLanguageCodes = removeArrayDuplicate(newLanguageCodes);

        return newLanguageCodes;
    }
    public String snakeCaseToCamelCase(String snakeCase) {

        StringBuilder camelCase = new StringBuilder();

        // Split the string by underscores
        String[] words = snakeCase.split("_");

        // Append the first word in lowercase
        camelCase.append(words[0].toLowerCase());

        // Capitalize the first letter of each subsequent word and append
        for (int i = 1; i < words.length; i++) {
            camelCase.append(words[i].substring(0, 1).toUpperCase())
                    .append(words[i].substring(1).toLowerCase());
        }

        return camelCase.toString();
    }

    public Double roundNumber(Double num, int decimalPlaces) {

        if (num != null) {
            return Math.round(num * Math.pow(10, decimalPlaces)) / Math.pow(10, decimalPlaces);
        }

        return Math.round(0 * Math.pow(10, decimalPlaces)) / Math.pow(10, decimalPlaces);


    }
}
