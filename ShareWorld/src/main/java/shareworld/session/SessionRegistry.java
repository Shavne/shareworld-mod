package shareworld.session;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.function.Function;
import java.util.function.LongPredicate;

/**
 * File-backed registry of active sessions. It is local to this computer: every game instance run by
 * the same OS user shares it, and nothing is ever sent over a network.
 */
public final class SessionRegistry {
	private final Path file;
	private final long pid;
	private final LongPredicate isAlive;

	public SessionRegistry(Path file, long pid, LongPredicate isAlive) {
		this.file = file;
		this.pid = pid;
		this.isAlive = isAlive;
	}

	public static SessionRegistry createDefault() {
		Path file = Path.of(System.getProperty("user.home"), ".shareworld", "sessions.properties");
		return new SessionRegistry(file, ProcessHandle.current().pid(),
				p -> ProcessHandle.of(p).map(ProcessHandle::isAlive).orElse(false));
	}

	/** Opens a session owned by this process, replacing any session it already had. */
	public Session open(String worldFolder, String worldName, int maxPlayers) throws IOException {
		return locked(sessions -> {
			sessions.values().removeIf(s -> s.ownerPid() == pid);
			Session session = new Session(unusedCode(sessions), worldFolder, worldName, maxPlayers, pid);
			sessions.put(session.code(), session);
			return session;
		});
	}

	/** Issues a new code for this process's session. The old code stops working immediately. */
	public Optional<Session> regenerate() throws IOException {
		return locked(sessions -> {
			Optional<Session> old = sessions.values().stream().filter(s -> s.ownerPid() == pid).findFirst();
			return old.map(s -> {
				Session next = new Session(unusedCode(sessions), s.worldFolder(), s.worldName(), s.maxPlayers(), pid);
				sessions.remove(s.code());
				sessions.put(next.code(), next);
				return next;
			});
		});
	}

	public Optional<Session> own() throws IOException {
		return locked(sessions -> sessions.values().stream().filter(s -> s.ownerPid() == pid).findFirst());
	}

	public Optional<Session> find(String code) throws IOException {
		return locked(sessions -> Optional.ofNullable(sessions.get(InviteCodes.normalize(code))));
	}

	public void close() throws IOException {
		locked(sessions -> sessions.values().removeIf(s -> s.ownerPid() == pid));
	}

	private static String unusedCode(Map<String, Session> sessions) {
		String code;
		do {
			code = InviteCodes.random();
		} while (sessions.containsKey(code));
		return code;
	}

	/** Runs an action under an in-process and cross-process lock, then saves the result. */
	private synchronized <T> T locked(Function<Map<String, Session>, T> action) throws IOException {
		Files.createDirectories(file.getParent());
		Path lockFile = file.resolveSibling(file.getFileName() + ".lock");
		try (FileChannel channel = FileChannel.open(lockFile, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
				FileLock ignored = channel.lock()) {
			Map<String, Session> sessions = load();
			// Drop sessions left behind by a game that crashed or was killed.
			sessions.values().removeIf(s -> s.ownerPid() != pid && !isAlive.test(s.ownerPid()));
			T result = action.apply(sessions);
			save(sessions);
			return result;
		}
	}

	private Map<String, Session> load() throws IOException {
		Map<String, Session> sessions = new HashMap<>();
		if (!Files.exists(file)) return sessions;
		Properties props = new Properties();
		try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
			props.load(reader);
		} catch (IllegalArgumentException damaged) {
			return sessions;
		}
		for (String key : props.stringPropertyNames()) {
			if (!key.endsWith(".pid")) continue;
			String code = key.substring(0, key.length() - 4);
			try {
				sessions.put(code, new Session(code,
						props.getProperty(code + ".folder", ""),
						props.getProperty(code + ".name", ""),
						Integer.parseInt(props.getProperty(code + ".max", "8")),
						Long.parseLong(props.getProperty(key))));
			} catch (NumberFormatException ignored) {
				// Skip a damaged entry.
			}
		}
		return sessions;
	}

	private void save(Map<String, Session> sessions) throws IOException {
		Properties props = new Properties();
		for (Session s : sessions.values()) {
			props.setProperty(s.code() + ".pid", Long.toString(s.ownerPid()));
			props.setProperty(s.code() + ".folder", s.worldFolder());
			props.setProperty(s.code() + ".name", s.worldName());
			props.setProperty(s.code() + ".max", Integer.toString(s.maxPlayers()));
		}
		try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
			props.store(writer, "ShareWorld active sessions");
		}
	}
}
