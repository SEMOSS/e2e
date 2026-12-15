package aicore.utils;

public class TestTags {
	public static final String SMOKE = "smoke";
	public static final String REGRESSION = "regression";
	public static final String BROKEN = "broken";
	public static final String DOCUMENTATION = "documentation";

	/** Needs a working LLM behind the model catalog (chat, playground responses) */
	public static final String NEEDS_LLM = "needsLlm";
	/** Needs the legacy BI system app deployed on the server */
	public static final String NEEDS_BI_APP = "needsBiApp";
	/** Changes a server-wide setting (e.g. the ADFS login configuration); only run with the server owner's OK */
	public static final String CHANGES_SERVER_CONFIG = "changesServerConfig";

	public static final String BE_BUG = "beBug";
	public static final String FE_BUG = "feBug";

}
