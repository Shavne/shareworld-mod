package shareworld.session;

import java.security.SecureRandom;
import java.util.Locale;
import java.util.regex.Pattern;

/** Invitation codes look like SW-XXXX-XXXX. Ambiguous characters (0, O, 1, I, L) are never used. */
public final class InviteCodes {
	private static final String ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
	private static final Pattern FORMAT = Pattern.compile("SW-[" + ALPHABET + "]{4}-[" + ALPHABET + "]{4}");
	private static final SecureRandom RANDOM = new SecureRandom();

	private InviteCodes() {
	}

	public static String random() {
		StringBuilder code = new StringBuilder("SW-");
		for (int i = 0; i < 8; i++) {
			if (i == 4) code.append('-');
			code.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
		}
		return code.toString();
	}

	public static String normalize(String input) {
		return input == null ? "" : input.trim().toUpperCase(Locale.ROOT);
	}

	public static boolean isValidFormat(String input) {
		return FORMAT.matcher(normalize(input)).matches();
	}
}
