package io.github.rollylindenshnizzer.nexuscore.api.config;

public final class NexusConfigKeys {
    private NexusConfigKeys() {
    }

    public static String safePath(String input) {
        StringBuilder result = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char character = input.charAt(i);
            if (Character.isLetterOrDigit(character) || character == '_') {
                result.append(character);
            } else {
                result.append('_').append(Integer.toHexString(character)).append('_');
            }
        }
        return result.toString();
    }
}
