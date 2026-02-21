import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SecretSolver {

    public static void main(String[] args) {
        // Provide the paths to your JSON files here
        solveSecret("src/testcase1.json");
        solveSecret("src/testcase2.json");
    }

    public static void solveSecret(String fileName) {
        try {
            String content = new String(Files.readAllBytes(Paths.get(fileName)));

            // 1. Parse 'k' (threshold)
            int k = parseK(content);

            // 2. Parse all points (x, y)
            List<Point> points = getPointsFromJson(content);

            // 3. Use only the first 'k' points to solve the polynomial
            List<Point> neededPoints = points.subList(0, k);

            // 4. Calculate f(0) using Lagrange Interpolation
            BigInteger secret = calculateLagrangeStandard(neededPoints);

            System.out.println("File: " + fileName);
            System.out.println("Secret (f(0)): " + secret);
            System.out.println("-----------------------------------");

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error processing " + fileName + ": " + e.getMessage());
        }
    }

    private static int parseK(String json) {
        Pattern p = Pattern.compile("\"k\"\\s*:\\s*(\\d+)");
        Matcher m = p.matcher(json);
        return m.find() ? Integer.parseInt(m.group(1)) : 0;
    }

    private static List<Point> getPointsFromJson(String json) {
        List<Point> points = new ArrayList<>();
        // Matches "x": {"base": "b", "value": "v"}
        Pattern pattern = Pattern.compile("\"(\\d+)\"\\s*:\\s*\\{\\s*\"base\"\\s*:\\s*\"(\\d+)\"\\s*,\\s*\"value\"\\s*:\\s*\"(\\w+)\"");
        Matcher matcher = pattern.matcher(json);

        while (matcher.find()) {
            int x = Integer.parseInt(matcher.group(1));
            int base = Integer.parseInt(matcher.group(2));
            String valueStr = matcher.group(3);
            BigInteger y = new BigInteger(valueStr, base);
            points.add(new Point(x, y));
        }
        return points;
    }

    private static BigInteger calculateLagrangeStandard(List<Point> points) {

        BigInteger result = BigInteger.ZERO;
        int k = points.size();

        for (int i = 0; i < k; i++) {

            BigInteger xi = BigInteger.valueOf(points.get(i).x);
            BigInteger yi = points.get(i).y;

            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;

            for (int j = 0; j < k; j++) {
                if (i != j) {
                    BigInteger xj = BigInteger.valueOf(points.get(j).x);

                    numerator = numerator.multiply(xj.negate());
                    denominator = denominator.multiply(xi.subtract(xj));
                }
            }

            // Exact division (guaranteed integer result)
            BigInteger term = yi.multiply(numerator).divide(denominator);

            result = result.add(term);
        }

        return result;
    }

    static class Point {
        int x;
        BigInteger y;
        Point(int x, BigInteger y) { this.x = x; this.y = y; }
    }
}
