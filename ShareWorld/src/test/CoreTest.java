import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

import shareworld.session.InviteCodes;
import shareworld.session.SessionRegistry;

/** Dependency-free checks: javac -d out src/main/java/shareworld/session/*.java src/test/CoreTest.java && java -cp out CoreTest */
public class CoreTest {
	public static void main(String[] args) throws Exception {
		Set<String> codes = new HashSet<>();
		for (int i = 0; i < 10000; i++) {
			String code = InviteCodes.random();
			check(InviteCodes.isValidFormat(code), "format");
			codes.add(code);
		}
		check(codes.size() == 10000, "unique");
		check(InviteCodes.isValidFormat("  sw-abcd-2345 "), "normalizes");
		check(!InviteCodes.isValidFormat("SW-ABC0-2345"), "rejects ambiguous characters");
		check(!InviteCodes.isValidFormat(null), "rejects null");

		Path file = Files.createTempDirectory("sw").resolve("sessions.properties");
		SessionRegistry owner = new SessionRegistry(file, 1, p -> true);
		SessionRegistry other = new SessionRegistry(file, 2, p -> true);
		check(owner.regenerate().isEmpty(), "no session, no new code");
		String first = owner.open("folder", "My World = ñ: test", 5).code();
		check(other.find(first.toLowerCase()).orElseThrow().worldName().equals("My World = ñ: test"), "shared");
		check(other.own().isEmpty(), "not the owner");
		String second = owner.regenerate().orElseThrow().code();
		check(!first.equals(second), "new code");
		check(other.find(first).isEmpty(), "old code invalid");
		check(other.find(second).orElseThrow().maxPlayers() == 5, "data kept");
		other.close();
		check(owner.own().isPresent(), "only the owner closes it");
		owner.close();
		check(other.find(second).isEmpty(), "closed");

		String stale = owner.open("f", "n", 2).code();
		check(new SessionRegistry(file, 3, p -> false).find(stale).isEmpty(), "dead owner pruned");
		System.out.println("All core tests passed");
	}

	private static void check(boolean ok, String name) {
		if (!ok) throw new AssertionError(name);
	}
}
