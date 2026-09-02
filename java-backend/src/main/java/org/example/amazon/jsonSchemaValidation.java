package org.example.amazon;

/**
 * example
 * data = {
 * "name": "Alice",                         // string
 * "age": 30,                               // number
 * "birthDate": "1995-04-15",               // date
 * "scores": [85, 90, 95],                  // array of numbers
 * <p>
 * "address": {                             // nested object
 * "city": "San Ramon",                 // string
 * "zip": 94583,                        // number
 * <p>
 * "location": {                        // nested object
 * "country": "USA",                // string
 * "state": "California"            // string
 * }
 * }
 * }
 * <p>
 * schema = {
 * "type": "object",
 * <p>
 * "properties": {
 * "name": {
 * "type": "string"
 * },
 * <p>
 * "age": {
 * "type": "number"
 * },
 * <p>
 * "birthDate": {
 * "type": "date"
 * },
 * <p>
 * "scores": {
 * "type": "array",
 * "items": {
 * "type": "number"
 * }
 * },
 * <p>
 * "address": {
 * "type": "object",
 * "properties": {
 * "city": {
 * "type": "string"
 * },
 * <p>
 * "zip": {
 * "type": "number"
 * },
 * <p>
 * "location": {
 * "type": "object",
 * "properties": {
 * "country": {
 * "type": "string"
 * },
 * "state": {
 * "type": "string"
 * }
 * }
 * }
 * }
 * }
 * }
 * }
 *
 */

import java.util.*;

public class jsonSchemaValidation {

    public boolean validate(Object data, Map<String, Object> schema) {

        String type = (String) schema.get("type");

        switch (type) {

            case "null":
                return data == null;

            case "string":
                return data instanceof String;

            case "number":
                return data instanceof Number;

            case "bool":
                return data instanceof Boolean;

            case "object":
                // Data must be a JSON object
                if (!(data instanceof Map)) {
                    return false;
                }

                Map<String, Object> dataMap = (Map<String, Object>) data;
                Map<String, Object> properties =
                        (Map<String, Object>) schema.get("properties");

                // Every property defined in the schema must exist
                for (String key : properties.keySet()) {

                    if (!dataMap.containsKey(key)) {
                        return false;
                    }

                    Map<String, Object> childSchema =
                            (Map<String, Object>) properties.get(key);

                    // Recursively validate the property's value
                    if (!validate(dataMap.get(key), childSchema)) {
                        return false;
                    }
                }

                return true;

            case "array":
                // Data must be a JSON array
                if (!(data instanceof List)) {
                    return false;
                }

                List<Object> dataList = (List<Object>) data;

                Map<String, Object> itemSchema =
                        (Map<String, Object>) schema.get("items");

                // Every array element must match the item schema
                for (Object item : dataList) {
                    if (!validate(item, itemSchema)) {
                        return false;
                    }
                }

                return true;

            default:
                return false;
        }
    }
}

