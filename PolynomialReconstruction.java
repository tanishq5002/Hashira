import java.math.BigInteger;
import java.util.*;
import java.io.*;

public class PolynomialReconstruction {
    public static void main(String[] args) throws Exception {
        // Change filename here for different testcases
        String fileName = "input1.json";  // or "input2.json"

        // Read JSON file
        File file = new File(fileName);
        BufferedReader br = new BufferedReader(new FileReader(file));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) {
            sb.append(line);
        }
        br.close();

        String input = sb.toString();

        // Extract n and k
        int n = Integer.parseInt(extractBetween(input, "\"n\":", ",").trim());
        int k = Integer.parseInt(extractBetween(input, "\"k\":", "}").trim());

        List<BigInteger> roots = new ArrayList<>();

        // Parse each root entry
        String[] parts = input.split("\\},");
        for (String part : parts) {
            if (part.contains("\"base\"")) {
                String baseStr = extractBetween(part, "\"base\":", ",").replace("\"", "").trim();
                String valueStr = extractBetween(part, "\"value\":", "}").replace("\"", "").trim();
                int base = Integer.parseInt(baseStr);
                BigInteger root = new BigInteger(valueStr, base);
                roots.add(root);
            }
        }

        // Use first k roots
        roots = roots.subList(0, k);

        // Compute polynomial coefficients
        List<BigInteger> coeffs = new ArrayList<>();
        coeffs.add(BigInteger.ONE);

        for (BigInteger root : roots) {
            List<BigInteger> newCoeffs = new ArrayList<>();
            newCoeffs.add(coeffs.get(0).negate().multiply(root)); 

            for (int i = 1; i < coeffs.size(); i++) {
                BigInteger term = coeffs.get(i).negate().multiply(root).add(coeffs.get(i - 1));
                newCoeffs.add(term);
            }

            newCoeffs.add(coeffs.get(coeffs.size() - 1)); 
            coeffs = newCoeffs;
        }

        // Secret key is constant term (x^0 coefficient)
        System.out.println("Secret Key: " + coeffs.get(0));
    }

    private static String extractBetween(String text, String start, String end) {
        int s = text.indexOf(start);
        if (s == -1) return "";
        s += start.length();
        int e = text.indexOf(end, s);
        if (e == -1) e = text.length();
        return text.substring(s, e);
    }
}
