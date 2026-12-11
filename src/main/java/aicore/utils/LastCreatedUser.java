package aicore.utils;

/**
 * The user a test created last (id, password, name, email), for later steps of the same test. Kept per test thread,
 * since test classes run in parallel; {@link #clear()} resets it.
 */
public class LastCreatedUser {
	private static final ThreadLocal<String> userId = new ThreadLocal<>();
	private static final ThreadLocal<String> password = new ThreadLocal<>();
	private static final ThreadLocal<String> name = new ThreadLocal<>();
	private static final ThreadLocal<String> email = new ThreadLocal<>();

	public static String getUserId() {
		return userId.get();
	}

	public static void setUserId(String id) {
		userId.set(id);
	}

	public static String getPassword() {
		return password.get();
	}

	public static void setPassword(String pw) {
		password.set(pw);
	}

	public static String getName() {
		return name.get();
	}

	public static void setName(String nm) {
		name.set(nm);
	}

	public static String getEmail() {
		return email.get();
	}

	public static void setEmail(String em) {
		email.set(em);
	}

	public static void clear() {
		userId.remove();
		password.remove();
		name.remove();
		email.remove();
	}
}
