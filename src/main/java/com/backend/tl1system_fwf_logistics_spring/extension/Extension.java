package com.backend.tl1system_fwf_logistics_spring.extension;

import org.apache.logging.log4j.util.Strings;

public class Extension {
    public static String strAccept(String str, int length){

        String newStr = null;

        if (Strings.isNotBlank(str)) {

            if (str.length() > length) {

                newStr = str.substring(0, length);
            } else {

                newStr = str;
            }
        }

        return Strings.isNotBlank(newStr) ? newStr.trim() : null;
    }

}
