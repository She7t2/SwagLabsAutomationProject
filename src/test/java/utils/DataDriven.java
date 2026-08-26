package utils;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;

/**
 * Utility class responsible for reading test data from the testData.json file.
 * Supports Data-Driven Testing by decoupling test data from test logic.
 */
public class DataDriven {

    // Path to the JSON test data file (relative to project root)
    private static final String JSON_FILE_PATH = "src/test/resources/testData.json";

    /**
     * Reads the testData.json file and returns the JSONObject associated
     * with the given key (e.g. "validLogin", "invalidLogin", "noPasswordLogin").
     *
     * Usage example:
     *   JSONObject data = DataDriven.jsonReader("validLogin");
     *   String username = data.getString("username");
     *   String password = data.getString("password");
     *
     * @param key the top-level key in testData.json to retrieve
     * @return JSONObject containing the data for that key
     */
    public static JSONObject jsonReader(String key) {
        try (InputStream inputStream = new FileInputStream(JSON_FILE_PATH)) {
            JSONTokener tokener = new JSONTokener(inputStream);
            JSONObject fullJson = new JSONObject(tokener);

            if (!fullJson.has(key)) {
                throw new RuntimeException("Key '" + key + "' not found in testData.json");
            }

            return fullJson.getJSONObject(key);
        } catch (FileNotFoundException e) {
            throw new RuntimeException("testData.json not found at path: " + JSON_FILE_PATH, e);
        } catch (Exception e) {
            throw new RuntimeException("Error reading JSON test data: " + e.getMessage(), e);
        }
    }

    /**
     * Reads the testData.json file and returns the JSONArray associated with
     * the given top-level key (e.g. "cartProducts", "logoutTestProducts").
     *
     * Usage example:
     *   JSONArray products = DataDriven.jsonArrayReader("cartProducts");
     *
     * @param key the top-level key in testData.json to retrieve
     * @return JSONArray containing the values for that key
     */
    public static JSONArray jsonArrayReader(String key) {
        try (InputStream inputStream = new FileInputStream(JSON_FILE_PATH)) {
            JSONTokener tokener = new JSONTokener(inputStream);
            JSONObject fullJson = new JSONObject(tokener);

            if (!fullJson.has(key)) {
                throw new RuntimeException("Key '" + key + "' not found in testData.json");
            }

            return fullJson.getJSONArray(key);
        } catch (FileNotFoundException e) {
            throw new RuntimeException("testData.json not found at path: " + JSON_FILE_PATH, e);
        } catch (Exception e) {
            throw new RuntimeException("Error reading JSON test data: " + e.getMessage(), e);
        }
    }

    /**
     * Reads the testData.json file and returns the plain string value
     * associated with the given top-level key (e.g. "removeProduct").
     *
     * @param key the top-level key in testData.json to retrieve
     * @return the String value for that key
     */
    public static String jsonStringReader(String key) {
        try (InputStream inputStream = new FileInputStream(JSON_FILE_PATH)) {
            JSONTokener tokener = new JSONTokener(inputStream);
            JSONObject fullJson = new JSONObject(tokener);

            if (!fullJson.has(key)) {
                throw new RuntimeException("Key '" + key + "' not found in testData.json");
            }

            return fullJson.getString(key);
        } catch (FileNotFoundException e) {
            throw new RuntimeException("testData.json not found at path: " + JSON_FILE_PATH, e);
        } catch (Exception e) {
            throw new RuntimeException("Error reading JSON test data: " + e.getMessage(), e);
        }
    }
}
