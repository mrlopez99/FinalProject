package util;

import java.util.Random;


public class IdGenerator {
    private static final String PREFIX = "ATT-"; // Changed prefix
    private static final int CODE_LENGTH = 8;
    private static final Random random = new Random();

    
    public static String generateNewId(int year) { // Renamed method
    
        long number = (long) (Math.pow(10, CODE_LENGTH) * random.nextDouble());

        String code = String.format("%0" + CODE_LENGTH + "d", number);
        return PREFIX + code;
    }
}