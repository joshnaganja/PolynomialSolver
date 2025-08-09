import java.io.*;
import java.math.BigInteger;
import java.util.*;

public class PolynomialSolver {

    static class Point {
        BigInteger x, y;
        Point(BigInteger x, BigInteger y) { this.x = x; this.y = y; }
    }

    public static void main(String[] args) throws Exception {
        // Read JSON from file
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader("input.json"))) {
            String line;
            while ((line = br.readLine()) != null) sb.append(line.trim());
        }
        String jsonText = sb.toString();

        // Very basic JSON parsing (since we avoid external libs)
        Map<String, Map<String, String>> data = parseJson(jsonText);

        int k = Integer.parseInt(data.get("keys").get("k"));
        List<Point> points = new ArrayList<>();

        for (String key : data.keySet()) {
            if (key.equals("keys")) continue;
            BigInteger x = new BigInteger(key);
            String baseStr = data.get(key).get("base");
            String valStr  = data.get(key).get("value");
            BigInteger y = new BigInteger(valStr, Integer.parseInt(baseStr));
            points.add(new Point(x, y));
        }

        // Solve for coefficients using first k points
        BigInteger[][] mat = new BigInteger[k][k+1];
        for (int i = 0; i < k; i++) {
            Point p = points.get(i);
            BigInteger xi = p.x;
            BigInteger pow = BigInteger.ONE;
            for (int j = k-1; j >= 0; j--) {
                mat[i][k-1-j] = xi.pow(j);
            }
            mat[i][k] = p.y;
        }

        BigInteger[] coeffs = gaussianElimination(mat);
        System.out.println(coeffs[k-1]); // c value only
    }

    // Basic JSON parser (for this specific format)
    private static Map<String, Map<String, String>> parseJson(String text) {
        Map<String, Map<String, String>> result = new LinkedHashMap<>();
        text = text.replaceAll("[{}\"]", "");
        String[] parts = text.split(",\\s*");
        Map<String, String> current = null;
        String currentKey = null;

        for (String part : parts) {
            String[] kv = part.split(":", 2);
            if (kv.length < 2) continue;
            String key = kv[0].trim();
            String value = kv[1].trim();

            if (!value.contains("base") && !value.contains("value") && !key.equals("base") && !key.equals("value")) {
                currentKey = key;
                current = new LinkedHashMap<>();
                result.put(currentKey, current);
            } else {
                if (current == null) {
                    current = new LinkedHashMap<>();
                    result.put(key, current);
                    currentKey = key;
                }
                current.put(key, value);
            }
        }
        return result;
    }

    // Gaussian elimination for BigInteger (integer division handled exactly)
    private static BigInteger[] gaussianElimination(BigInteger[][] a) {
        int n = a.length;
        for (int i = 0; i < n; i++) {
            // Make pivot = 1
            BigInteger pivot = a[i][i];
            for (int j = i; j <= n; j++) {
                a[i][j] = a[i][j].divide(pivot);
            }
            // Eliminate column
            for (int r = 0; r < n; r++) {
                if (r != i) {
                    BigInteger factor = a[r][i];
                    for (int c = i; c <= n; c++) {
                        a[r][c] = a[r][c].subtract(factor.multiply(a[i][c]));
                    }
                }
            }
        }
        BigInteger[] res = new BigInteger[n];
        for (int i = 0; i < n; i++) res[i] = a[i][n];
        return res;
    }
}
