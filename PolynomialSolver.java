import java.io.FileReader;
import java.io.IOException;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

public class PolynomialSolver {

    static class Point {
        final BigInteger x;
        final BigInteger y;

        Point(BigInteger x, BigInteger y) {
            this.x = x;
            this.y = y;
        }
    }

    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("Usage: java PolynomialSolver <path_to_json_file>");
            return;
        }
        
        String filename = args[0];
        try {
            List<Point> points = parseAndDecode(filename);
            BigInteger secret = findSecret(points);
            System.out.println("The calculated secret for " + filename + " is: " + secret);
        } catch (IOException | ParseException e) {
            System.err.println("An error occurred: " + e.getMessage());
        }
    }

    private static List<Point> parseAndDecode(String filename) throws IOException, ParseException {
        JSONParser parser = new JSONParser();
        JSONObject jsonObject = (JSONObject) parser.parse(new FileReader(filename));
        
        JSONObject keys = (JSONObject) jsonObject.get("keys");
        long k = (long) keys.get("k");
        
        List<Point> points = new ArrayList<>();
        
        for (int i = 1; i <= k; i++) {
            String key = String.valueOf(i);
            JSONObject rootObject = (JSONObject) jsonObject.get(key);
            
            String baseStr = (String) rootObject.get("base");
            String valueStr = (String) rootObject.get("value");
            
            int base = Integer.parseInt(baseStr);
            BigInteger x = BigInteger.valueOf(i);
            BigInteger y = new BigInteger(valueStr, base);
            
            points.add(new Point(x, y));
        }
        return points;
    }

    public static BigInteger findSecret(List<Point> points) {
        BigInteger secretSum = BigInteger.ZERO;
        int k = points.size();

        for (int j = 0; j < k; j++) {
            Point currentPoint = points.get(j);
            BigInteger y_j = currentPoint.y;

            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;

            for (int i = 0; i < k; i++) {
                if (i == j) {
                    continue;
                }
                Point otherPoint = points.get(i);
                
                numerator = numerator.multiply(otherPoint.x.negate());
                denominator = denominator.multiply(currentPoint.x.subtract(otherPoint.x));
            }

            BigInteger lagrangeBasis = numerator.divide(denominator);
            BigInteger term = y_j.multiply(lagrangeBasis);
            secretSum = secretSum.add(term);
        }
        
        return secretSum;
    }
}