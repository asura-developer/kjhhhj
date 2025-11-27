package com.backend.tl1system_fwf_logistics_spring.util;

import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class PasswordUtil {

    public boolean isValidPassword(String password) {

        String regexNumber = "(?=.*[0-9])";
        String regexLowerCharacter = "(?=.*[a-z])";
        String regexUpperCharacter = "(?=.*[A-Z])";
        String regexSpecialCharacter = "(?=.*[@#$%^&+=])";
        String regexLength = "(?=\\S+$).{6,64}$";

        Pattern p = Pattern.compile("^" + regexNumber + regexLowerCharacter + regexUpperCharacter + regexSpecialCharacter + regexLength);
        if (Strings.isNotBlank(password)) {
            Matcher m = p.matcher(password);
            return m.matches();
        }
        return false;
    }

    public boolean isValidLength(String password) {

        String regexLength = "(?=\\S+$).{6,64}$";

        Pattern p = Pattern.compile("^" + regexLength);
        if (Strings.isNotBlank(password)) {
            Matcher m = p.matcher(password);
            return m.matches();
        }
        return false;
    }
}
