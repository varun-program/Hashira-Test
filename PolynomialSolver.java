import java.io.*;
import java.math.BigInteger;
import java.nio.file.*;
import java.util.*;
public class PolynomialSolver {
    public static BigInteger decode(String value, int base) {
        return new BigInteger(value, base);
    }
    public static BigInteger findConstantTerm(
            List<BigInteger> x,
            List<BigInteger> y,
            int k) {

        BigInteger result = BigInteger.ZERO;

        for (int i = 0; i < k; i++) {

            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;

            for (int j = 0; j < k; j++) {
                if (i != j) {
                    numerator = numerator.multiply(x.get(j).negate());
                    denominator = denominator.multiply(
                            x.get(i).subtract(x.get(j))
                    );
                }
            }

            BigInteger term = y.get(i)
                    .multiply(numerator)
                    .divide(denominator);

            result = result.add(term);
        }

        return result;
    }
    public static void main(String[] args) throws Exception {

        if (args.length == 0) {
            System.out.println("Usage: java PolynomialSolver <json-file>");
            return;
        }
        String content = new String(Files.readAllBytes(Paths.get(args[0])));
        int kIndex = content.indexOf("\"k\"");
        int colonIndex = content.indexOf(":", kIndex);

        int endIndex = content.indexOf(",", colonIndex);
        if (endIndex == -1) {
            endIndex = content.indexOf("}", colonIndex);
        }

        String kString = content.substring(colonIndex + 1, endIndex)
                .replaceAll("[^0-9]", "")
                .trim();

        int k = Integer.parseInt(kString);
        List<Integer> xValues = new ArrayList<>();

        String[] lines = content.split("\n");

        for (String line : lines) {
            line = line.trim();
            if (line.matches("\"\\d+\"\\s*:\\s*\\{")) {
                String number = line.substring(1, line.indexOf("\"", 1));
                xValues.add(Integer.parseInt(number));
            }
        }
        Collections.sort(xValues);
        List<BigInteger> x = new ArrayList<>();
        List<BigInteger> y = new ArrayList<>();
        for (int i = 0; i < k; i++) {

            int xVal = xValues.get(i);
            String keyBlock = "\"" + xVal + "\"";

            int pointIndex = content.indexOf(keyBlock);

            int baseIndex = content.indexOf("\"base\"", pointIndex);
            int baseStart = content.indexOf("\"", baseIndex + 6) + 1;
            int baseEnd = content.indexOf("\"", baseStart);
            int base = Integer.parseInt(content.substring(baseStart, baseEnd));

            int valueIndex = content.indexOf("\"value\"", pointIndex);
            int valueStart = content.indexOf("\"", valueIndex + 7) + 1;
            int valueEnd = content.indexOf("\"", valueStart);
            String value = content.substring(valueStart, valueEnd);

            x.add(BigInteger.valueOf(xVal));
            y.add(new BigInteger(value, base));
        }

        BigInteger constant = findConstantTerm(x, y, k);

        System.out.println(constant);
    }
}