package aicore.catalog.api;

public interface ICatalog {
	
	public static final String CATALOG_TYPE_DATABASE = "Database";
	public static final String CATALOG_TYPE_STORAGE = "Storage";
	public static final String CATALOG_TYPE_MODEL = "Model";
	public static final String CATALOG_TYPE_VECTOR = "Vector";
	public static final String CATALOG_TYPE_FUNCTION = "Function";
	public static final String CATALOG_TYPE_GUARDRAIL = "Guardrail";
	public static final String CATALOG_TYPE_APP = "App";
	
	enum CATALOG_TYPE {
		DATABASE(CATALOG_TYPE_DATABASE), 
		STORAGE(CATALOG_TYPE_STORAGE), 
		MODEL(CATALOG_TYPE_MODEL),
		VECTOR(CATALOG_TYPE_VECTOR), 
		FUNCTION(CATALOG_TYPE_FUNCTION), 
		GUARDRAIL(CATALOG_TYPE_GUARDRAIL), 
		APP(CATALOG_TYPE_APP);
		
		private final String type;
		private CATALOG_TYPE(String type) {
			this.type = type;
		}
		
		public String getType() {
			return this.type;
		}
	}
	
}
