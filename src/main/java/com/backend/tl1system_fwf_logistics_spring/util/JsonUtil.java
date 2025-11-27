package com.backend.tl1system_fwf_logistics_spring.util;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class JsonUtil {
    public Map<String, Object> toMap(JSONObject jsonObj)  throws JSONException {
        Map<String, Object> map = new HashMap<String, Object>();
        Iterator<String> keys = jsonObj.keys();
        while(keys.hasNext()) {
            String key = keys.next();
            Object value = jsonObj.get(key);
            if (value instanceof JSONArray) {
                value = toList((JSONArray) value);
            } else if (value instanceof JSONObject) {
                value = toMap((JSONObject) value);
            }
            map.put(key, value);
        }   return map;
    }

    public List<Object> toList(JSONArray array) throws JSONException {
        List<Object> list = new ArrayList<Object>();
        for(int i = 0; i < array.length(); i++) {
            Object value = array.get(i);
            if (value instanceof JSONArray) {
                value = toList((JSONArray) value);
            }
            else if (value instanceof JSONObject) {
                value = toMap((JSONObject) value);
            }
            list.add(value);
        }   return list;
    }

    public void replaceJsonNullWithJavaNull(Map<String, Object> map) {

        for (Map.Entry<String, Object> entry : map.entrySet()) {
            Object value = entry.getValue();
            if (value instanceof JSONObject) {
                entry.setValue(value.toString());
            }
            else if (value instanceof Map) {
                // Recursive call for nested Map
                replaceJsonNullWithJavaNull((Map<String, Object>) value);
            } else if (value == JSONObject.NULL) {
                entry.setValue(null);
            }
        }

    }
    public void replaceNullValues(JSONObject jsonObject) {
        jsonObject.keys().forEachRemaining(key -> {
            Object value = jsonObject.get(key);

            // Replace "org.json.JSONObject$Null" with null
            if (value instanceof String && "org.json.JSONObject$Null".equals(value)) {
                jsonObject.put(key, JSONObject.NULL);
            }
            // Recurse into nested JSONObject
            else if (value instanceof JSONObject) {
                replaceNullValues((JSONObject) value);
            }
            // Recurse into JSONArray
            else if (value instanceof JSONArray) {
                replaceNullValues((JSONArray) value);
            }
        });
    }

    public void replaceNullValues(JSONArray jsonArray) {
        for (int i = 0; i < jsonArray.length(); i++) {
            Object value = jsonArray.get(i);

            if (value instanceof String && "org.json.JSONObject$Null".equals(value)) {
                jsonArray.put(i, JSONObject.NULL);
            }
            else if (value instanceof JSONObject) {
                replaceNullValues((JSONObject) value);
            }
            else if (value instanceof JSONArray) {
                replaceNullValues((JSONArray) value);
            }
        }
    }
}
