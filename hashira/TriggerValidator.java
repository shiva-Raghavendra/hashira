import java.io.*;
import javax.json.*;
import java.util.*;

public class TriggerValidator {

    public static long manualBaseToDecimal(String value, int base) {
        long result = 0;
        value = value.toLowerCase();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            int digit;
            if (c >= '0' && c <= '9') digit = c - '0';
            else digit = c - 'a' + 10;

            if (digit >= base) throw new IllegalArgumentException("Digit " + c + " >= base " + base);
            result = result * base + digit;
        }
        return result;
    }
    public static double[] multiplyPolynomials(double[] poly1, double[] poly2) {
        double[] result = new double[poly1.length + poly2.length - 1];
        for (int i = 0; i < poly1.length; i++) {
            for (int j = 0; j < poly2.length; j++) {
                result[i + j] += poly1[i] * poly2[j];
            }
        }
        return result;
    }
    public static double[] buildPolynomial(double[] roots, int k) {
        double[] poly = {1.0}; 

        for (int i = 0; i < k; i++) {
            
            double[] factor = {-roots[i], 1.0};
            poly = multiplyPolynomials(poly, factor);
        }
        return poly;
    }
    public static double evaluatePolynomial(double[] coeffs, double x) {
        double result = 0.0;
        double power = 1.0;
        for (double coeff : coeffs) {
            result += coeff * power;
            power *= x;
        }
        return result;
    }

    public static void main(String[] args) throws Exception {
        JsonReader importReader = Json.createReader(new FileInputStream("imports.json"));
        JsonObject importObj = importReader.readObject();
        importReader.close();
        JsonArray imports = importObj.getJsonArray("imports");
        System.out.println("Imports specified in JSON:");
        for (JsonValue imp : imports) {
            System.out.println(imp.toString());
        }

        JsonReader reader = Json.createReader(new FileInputStream("input.json"));
        JsonObject obj = reader.readObject();
        reader.close();

        JsonObject testcases = obj.getJsonObject("testcases");
        for (String testcaseKey : testcases.keySet()) {
            System.out.println("\nOutput for TestCase - " + testcaseKey);
            JsonObject testObj = testcases.getJsonObject(testcaseKey);

            int n = testObj.getJsonObject("keys").getInt("n");
            int k = testObj.getJsonObject("keys").getInt("k");

            System.out.println("Total Triggers: " + n);
            System.out.println("Minimum Required for Polynomial: " + k);

            TreeMap<Integer, Long> rootsMap = new TreeMap<>();

            for (String key : testObj.keySet()) {
                if (key.equals("keys")) continue;
                int idx = Integer.parseInt(key);
                JsonObject rootObj = testObj.getJsonObject(key);
                int base = Integer.parseInt(rootObj.getString("base"));
                String value = rootObj.getString("value");
                long decimalValue = manualBaseToDecimal(value, base);
                rootsMap.put(idx, decimalValue);
                System.out.println("Root #" + idx + ": Base " + base + ", Value " + value + ", Decimal " + decimalValue);
            }

            if (rootsMap.size() < k) {
                System.out.println("Not enough roots to interpolate polynomial.");
                continue;
            }
            double[] polyRoots = new double[k];
            int i = 0;
            for (Map.Entry<Integer, Long> entry : rootsMap.entrySet()) {
                if (i >= k) break;
                polyRoots[i] = entry.getValue();
                i++;
            }
            double[] coeffs = buildPolynomial(polyRoots, k);
            System.out.print("Polynomial coefficients (constant term first): ");
            for (double c : coeffs) {
                System.out.printf("%.4f ", c);
            }
            System.out.println();
            List<Integer> wrongRoots = new ArrayList<>();
            for (Map.Entry<Integer, Long> entry : rootsMap.entrySet()) {
                double val = evaluatePolynomial(coeffs, entry.getValue());
                if (Math.abs(val) > 1e-6) { 
                    wrongRoots.add(entry.getKey());
                }
            }

            System.out.println("Wrong Data Set Points for Test Case-" + testcaseKey + " :");
            if (wrongRoots.isEmpty()) {
                System.out.println("None");
            } else {
                for (int idxWrong : wrongRoots) {
                    JsonObject rootObj = testObj.getJsonObject(String.valueOf(idxWrong));
                    System.out.println("Root #" + idxWrong + ", Base " + rootObj.getString("base") + ", Value " + rootObj.getString("value"));
                }
            }
        }
    }
}
