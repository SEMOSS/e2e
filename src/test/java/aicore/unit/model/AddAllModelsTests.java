package aicore.unit.model;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import com.microsoft.playwright.Page;

import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.AddModelFormUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CommonUtils;
import aicore.utils.ModelTestUtils;
import aicore.utils.Steps;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.model.ModelPageUtils;

/**
 * Every model type of the add model form. The types fall into a few form layouts (same sections and mandatory
 * fields) that differ only in the model id picking the type fills in, so one type per layout (and each one-off
 * layout) is created and checked in its SMSS, and the form of every other type is checked without creating it.
 */
public class AddAllModelsTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(AddAllModelsTests.class);

	/** Created end to end: one model type per form layout ({@link ModelCase#toString()}) */
	private static final Set<String> CREATED_MODEL_TYPES = Set.of(
			"OpenAI -> GPT-4.1", // OpenAI chat
			"OpenAI -> text-embedding-3-large", // OpenAI embedding
			"AWS Bedrock -> Claude Opus 4.6 (Bedrock)", // Bedrock with Provider
			"AWS Bedrock -> Nova 2 Lite", // Bedrock without Provider
			"Anthropic -> Claude Haiku 4.5",
			"NVIDIA NIM -> EMBED QA 4",
			"Azure OpenAI -> Azure Open AI", // Model (Deployment Name)
			"Azure OpenAI -> Claude (Azure)", // with Provider
			"Azure OpenAI -> Other Azure OpenAI Model", // Model, Chat Type
			"Google Gemini -> Claude Haiku 4.5 (Vertex)", // Gemini with Provider
			"Google Gemini -> Gemini 3.1 Pro Preview", // Gemini without Provider
			"Perplexity -> Sonar",
			"Self Hosted -> Falcon",
			"Self Hosted -> Other Self Hosted Embedding Model");

	/** SMSS line of the model id */
	private static final Pattern SMSS_MODEL_PATTERN = Pattern.compile("(?:^|, )MODEL=([^,]*)");

	private String createdCatalogName;

	/**
	 * One model type: its form layout (section names and fields, mandatory fields), the values filled in and the
	 * SMSS properties they give
	 */
	private record ModelCase(String group, String model, String s1Name, String s1Fields, String s2Name,
			String s2Fields, String s3Name, String s3Fields, String mandatoryFields, String formFields,
			String catalogName, String smssFields) {

		/**
		 * The model id picking this type fills into the form's model field, or null when the test types the model
		 * in (the "Other ..." types, self hosted and Azure models)
		 */
		String prefilledModelId() {
			boolean typedIn = Arrays.stream(formFields.split(", ")).anyMatch(field -> field.startsWith("Model"));
			if (typedIn) {
				return null;
			}
			Matcher model = SMSS_MODEL_PATTERN.matcher(smssFields);
			return model.find() ? model.group(1).trim() : null;
		}

		@Override
		public String toString() {
			return group + " -> " + model;
		}
	}

	@BeforeEach
	void setup(@PWPage Page page) {
		// login with admin user before tests
		loginNativeAdmin(page);
	}

	private static final List<ModelCase> MODEL_CASES = List.of(
			new ModelCase(
					"OpenAI",
					"chatgpt-image-latest",
					"General",
					"Catalog Name, Model, Chat Type",
					"Credentials",
					"Open AI Key",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model, Chat Type, Open AI Key, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History",
					"Catalog Name=Chat GPT Model, Chat Type=responses, Open AI Key=Test123, Max Tokens (Max Completion Tokens)=10, Context Window=5000, Record Questions and Responses=false, Keep Conversation History=false",
					"Chat GPT Model",
					"NAME=Chat GPT Model, MODEL=chatgpt-image-latest, CHAT_TYPE=responses, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=5000, MAX_TOKENS=10"),
			new ModelCase(
					"OpenAI",
					"GPT Image 1.5",
					"General",
					"Catalog Name, Model, Chat Type",
					"Credentials",
					"Open AI Key",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model, Chat Type, Open AI Key, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History",
					"Catalog Name=GPT Image, Chat Type=responses, Open AI Key=Test123, Max Tokens (Max Completion Tokens)=20, Context Window=5001, Record Questions and Responses=true, Keep Conversation History=false",
					"GPT Image",
					"NAME=GPT Image, MODEL=gpt-image-1.5, CHAT_TYPE=responses, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=true, CONTEXT_WINDOW=5001, MAX_TOKENS=20"),
			new ModelCase(
					"OpenAI",
					"GPT Image 1",
					"General",
					"Catalog Name, Model, Chat Type",
					"Credentials",
					"Open AI Key",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model, Chat Type, Open AI Key, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History",
					"Catalog Name=GPT Image, Chat Type=responses, Open AI Key=Test123, Max Tokens (Max Completion Tokens)=20, Context Window=5001, Record Questions and Responses=true, Keep Conversation History=false",
					"GPT Image",
					"NAME=GPT Image, MODEL=gpt-image-1, CHAT_TYPE=responses, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=true, CONTEXT_WINDOW=5001, MAX_TOKENS=20"),
			new ModelCase(
					"OpenAI",
					"gpt-image-1-mini",
					"General",
					"Catalog Name, Model, Chat Type",
					"Credentials",
					"Open AI Key",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model, Chat Type, Open AI Key, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History",
					"Catalog Name=GPT Image Mini, Chat Type=responses, Open AI Key=Test123, Max Tokens (Max Completion Tokens)=20, Context Window=5001, Record Questions and Responses=true, Keep Conversation History=false",
					"GPT Image Mini",
					"NAME=GPT Image Mini, MODEL=gpt-image-1-mini, CHAT_TYPE=responses, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=true, CONTEXT_WINDOW=5001, MAX_TOKENS=20"),
			new ModelCase(
					"OpenAI",
					"GPT-5",
					"General",
					"Catalog Name, Model, Chat Type",
					"Credentials",
					"Open AI Key",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model, Chat Type, Open AI Key, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History",
					"Catalog Name=GPT-5-Model, Chat Type=responses, Open AI Key=Test123, Max Tokens (Max Completion Tokens)=20, Context Window=5001, Record Questions and Responses=true, Keep Conversation History=false",
					"GPT-5-Model",
					"NAME=GPT-5-Model, MODEL=gpt-5, CHAT_TYPE=responses, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=true, CONTEXT_WINDOW=5001, MAX_TOKENS=20"),
			new ModelCase(
					"OpenAI",
					"GPT-4.1",
					"General",
					"Catalog Name, Model, Chat Type",
					"Credentials",
					"Open AI Key",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model, Chat Type, Open AI Key, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History",
					"Catalog Name=GPT-4-Model, Chat Type=chat-completion, Open AI Key=Test123, Max Tokens (Max Completion Tokens)=30, Context Window=2048, Record Questions and Responses=true, Keep Conversation History=true",
					"GPT-4-Model",
					"NAME=GPT-4-Model, MODEL=gpt-4.1, CHAT_TYPE=chat-completion, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=true, CONTEXT_WINDOW=2048, MAX_TOKENS=30"),
			new ModelCase(
					"OpenAI",
					"GPT-5 Mini",
					"General",
					"Catalog Name, Model, Chat Type",
					"Credentials",
					"Open AI Key",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model, Chat Type, Open AI Key, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History",
					"Catalog Name=GPT-5-Mini-Model, Chat Type=responses, Open AI Key=Test123, Max Tokens (Max Completion Tokens)=40, Context Window=1000, Record Questions and Responses=false, Keep Conversation History=true",
					"GPT-5-Mini-Model",
					"NAME=GPT-5-Mini-Model, MODEL=gpt-5-mini, CHAT_TYPE=responses, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=1000, MAX_TOKENS=40"),
			new ModelCase(
					"OpenAI",
					"GPT-5 Nano",
					"General",
					"Catalog Name, Model, Chat Type",
					"Credentials",
					"Open AI Key",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model, Chat Type, Open AI Key, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History",
					"Catalog Name=GPT-5-Nano-Model, Chat Type=responses, Open AI Key=Test123, Max Tokens (Max Completion Tokens)=50, Context Window=1000, Record Questions and Responses=false, Keep Conversation History=true",
					"GPT-5-Nano-Model",
					"NAME=GPT-5-Nano-Model, MODEL=gpt-5-nano, CHAT_TYPE=responses, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=1000, MAX_TOKENS=50"),
			new ModelCase(
					"OpenAI",
					"GPT-5.1",
					"General",
					"Catalog Name, Model, Chat Type",
					"Credentials",
					"Open AI Key",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model, Chat Type, Open AI Key, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History",
					"Catalog Name=GPT-5-1-Model, Chat Type=responses, Open AI Key=Test123, Max Tokens (Max Completion Tokens)=20, Context Window=5001, Record Questions and Responses=true, Keep Conversation History=false",
					"GPT-5-1-Model",
					"NAME=GPT-5-1-Model, MODEL=gpt-5.1, CHAT_TYPE=responses, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=true, CONTEXT_WINDOW=5001, MAX_TOKENS=20"),
			new ModelCase(
					"OpenAI",
					"GPT-5.4",
					"General",
					"Catalog Name, Model, Chat Type",
					"Credentials",
					"Open AI Key",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model, Chat Type, Open AI Key, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History",
					"Catalog Name=GPT-5-4-Model, Chat Type=responses, Open AI Key=Test123, Max Tokens (Max Completion Tokens)=20, Context Window=5001, Record Questions and Responses=true, Keep Conversation History=false",
					"GPT-5-4-Model",
					"NAME=GPT-5-4-Model, MODEL=gpt-5.4, CHAT_TYPE=responses, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=true, CONTEXT_WINDOW=5001, MAX_TOKENS=20"),
			new ModelCase(
					"OpenAI",
					"GPT-5.4 mini",
					"General",
					"Catalog Name, Model, Chat Type",
					"Credentials",
					"Open AI Key",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model, Chat Type, Open AI Key, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History",
					"Catalog Name=GPT-5-4-Mini-Model, Chat Type=responses, Open AI Key=Test123, Max Tokens (Max Completion Tokens)=20, Context Window=5001, Record Questions and Responses=true, Keep Conversation History=false",
					"GPT-5-4-Mini-Model",
					"NAME=GPT-5-4-Mini-Model, MODEL=gpt-5.4-mini, CHAT_TYPE=responses, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=true, CONTEXT_WINDOW=5001, MAX_TOKENS=20"),
			new ModelCase(
					"OpenAI",
					"GPT-5.4 nano",
					"General",
					"Catalog Name, Model, Chat Type",
					"Credentials",
					"Open AI Key",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model, Chat Type, Open AI Key, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History",
					"Catalog Name=GPT-5-4-Nano-Model, Chat Type=responses, Open AI Key=Test123, Max Tokens (Max Completion Tokens)=20, Context Window=5001, Record Questions and Responses=true, Keep Conversation History=false",
					"GPT-5-4-Nano-Model",
					"NAME=GPT-5-4-Nano-Model, MODEL=gpt-5.4-nano, CHAT_TYPE=responses, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=true, CONTEXT_WINDOW=5001, MAX_TOKENS=20"),
			new ModelCase(
					"OpenAI",
					"GPT-5.4 Pro",
					"General",
					"Catalog Name, Model, Chat Type",
					"Credentials",
					"Open AI Key",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model, Chat Type, Open AI Key, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History",
					"Catalog Name=GPT-5-4-Pro-Model, Chat Type=responses, Open AI Key=Test123, Max Tokens (Max Completion Tokens)=20, Context Window=5001, Record Questions and Responses=true, Keep Conversation History=false",
					"GPT-5-4-Pro-Model",
					"NAME=GPT-5-4-Pro-Model, MODEL=gpt-5.4-pro, CHAT_TYPE=responses, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=true, CONTEXT_WINDOW=5001, MAX_TOKENS=20"),
			new ModelCase(
					"OpenAI",
					"text-embedding-3-large",
					"General",
					"Catalog Name, Model, Tag",
					"Credentials",
					"OpenAI API Key",
					"Settings",
					"Max Tokens, Record Questions and Responses, Init Script",
					"Catalog Name, Model, Tag, OpenAI API Key, Record Questions and Responses, Init Script",
					"Catalog Name=text-embedding-large, OpenAI API Key=Test123, Max Tokens=9, Record Questions and Responses=false",
					"text-embedding-large",
					"NAME=text-embedding-large, MODEL=text-embedding-3-large, INIT_MODEL_ENGINE=from genai_client import OpenAiE, KEEP_INPUT_OUTPUT=false, MAX_TOKENS=9, TAG=embeddings"),
			new ModelCase(
					"OpenAI",
					"text-embedding-3-small",
					"General",
					"Catalog Name, Model, Tag",
					"Credentials",
					"OpenAI API Key",
					"Settings",
					"Max Tokens, Record Questions and Responses, Init Script",
					"Catalog Name, Model, Tag, OpenAI API Key, Record Questions and Responses, Init Script",
					"Catalog Name=text-embedding-small, OpenAI API Key=Test123, Max Tokens=19, Record Questions and Responses=false",
					"text-embedding-small",
					"NAME=text-embedding-small, MODEL=text-embedding-3-small, INIT_MODEL_ENGINE=from genai_client import OpenAiE, KEEP_INPUT_OUTPUT=false, MAX_TOKENS=19, TAG=embeddings"),
			new ModelCase(
					"OpenAI",
					"Other OpenAI Model",
					"General",
					"Catalog Name, Model, Chat Type",
					"Credentials",
					"Open AI Key",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model, Chat Type, Open AI Key, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History",
					"Catalog Name=Other Open Ai Model, Model=Other Open Ai, Chat Type=responses, Open AI Key=Test123, Max Tokens (Max Completion Tokens)=20, Context Window=5001, Record Questions and Responses=true, Keep Conversation History=false",
					"Other Open Ai Model",
					"NAME=Other Open Ai Model, MODEL=Other Open Ai, CHAT_TYPE=responses, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=true, CONTEXT_WINDOW=5001, MAX_TOKENS=20"),
			new ModelCase(
					"OpenAI",
					"Other OpenAI Embedding Model",
					"General",
					"Catalog Name, Model, Tag",
					"Credentials",
					"OpenAI API Key",
					"Settings",
					"Max Tokens, Record Questions and Responses, Init Script",
					"Catalog Name, Model, Tag, OpenAI API Key, Record Questions and Responses, Init Script",
					"Catalog Name=Other Open Ai Embedding, Model=Other Open Ai Embedding, OpenAI API Key=Test123, Max Tokens=9, Record Questions and Responses=false",
					"Other Open Ai Embedding",
					"NAME=Other Open Ai Embedding, MODEL=Other Open Ai Embedding, INIT_MODEL_ENGINE=from genai_client import OpenAiE, KEEP_INPUT_OUTPUT=false, MAX_TOKENS=9, TAG=embeddings"),
			new ModelCase(
					"AWS Bedrock",
					"Claude Opus 4.6 (Bedrock)",
					"General",
					"Catalog Name, Model ID, Provider",
					"Credentials",
					"AWS Access Key, AWS Secret Access Key, Region",
					"Settings",
					"Record Questions and Responses, Keep Conversation History, Max Completion Tokens, Context Window, Init Script",
					"Catalog Name, Model ID, Provider, Region, AWS Access Key, AWS Secret Access Key, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Claude Opus, AWS Access Key=123, AWS Secret Access Key=Test@123, Region=Asia, Max Completion Tokens=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Claude Opus",
					"NAME=Claude Opus, MODEL=anthropic.claude-opus-4-6-v1, AWS_REGION=Asia, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"AWS Bedrock",
					"Claude Sonnet 4.6 (Bedrock)",
					"General",
					"Catalog Name, Model ID, Provider",
					"Credentials",
					"AWS Access Key, AWS Secret Access Key, Region",
					"Settings",
					"Record Questions and Responses, Keep Conversation History, Max Completion Tokens, Context Window, Init Script",
					"Catalog Name, Model ID, Provider, Region, AWS Access Key, AWS Secret Access Key, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Claude Sonnet, AWS Access Key=123, AWS Secret Access Key=Test@123, Region=Asia, Max Completion Tokens=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Claude Sonnet",
					"NAME=Claude Sonnet, MODEL=anthropic.claude-sonnet-4-6, AWS_REGION=Asia, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"AWS Bedrock",
					"Claude Sonnet 4.5 (Bedrock)",
					"General",
					"Catalog Name, Model ID, Provider",
					"Credentials",
					"AWS Access Key, AWS Secret Access Key, Region",
					"Settings",
					"Record Questions and Responses, Keep Conversation History, Max Completion Tokens, Context Window, Init Script",
					"Catalog Name, Model ID, Provider, Region, AWS Access Key, AWS Secret Access Key, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Claude Sonnet, AWS Access Key=123, AWS Secret Access Key=Test@123, Region=Asia, Max Completion Tokens=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Claude Sonnet",
					"NAME=Claude Sonnet, MODEL=anthropic.claude-sonnet-4-5-20250929-v1:0, AWS_REGION=Asia, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"AWS Bedrock",
					"Claude Haiku 4.5 (Bedrock)",
					"General",
					"Catalog Name, Model ID, Provider",
					"Credentials",
					"AWS Access Key, AWS Secret Access Key, Region",
					"Settings",
					"Record Questions and Responses, Keep Conversation History, Max Completion Tokens, Context Window, Init Script",
					"Catalog Name, Model ID, Provider, Region, AWS Access Key, AWS Secret Access Key, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Claude Haiku, AWS Access Key=123, AWS Secret Access Key=Test@123, Region=Asia, Max Completion Tokens=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Claude Haiku",
					"NAME=Claude Haiku, MODEL=anthropic.claude-haiku-4-5-20251001-v1:0, AWS_REGION=Asia, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"AWS Bedrock",
					"Claude Opus 4.5",
					"General",
					"Catalog Name, Model ID, Provider",
					"Credentials",
					"AWS Access Key, AWS Secret Access Key, Region",
					"Settings",
					"Record Questions and Responses, Keep Conversation History, Max Completion Tokens, Context Window, Init Script",
					"Catalog Name, Model ID, Provider, Region, AWS Access Key, AWS Secret Access Key, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Claude Opus, AWS Access Key=123, AWS Secret Access Key=Test@123, Region=Asia, Max Completion Tokens=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Claude Opus",
					"NAME=Claude Opus, MODEL=anthropic.claude-opus-4-5-20251101-v1:0, AWS_REGION=Asia, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"AWS Bedrock",
					"Claude Sonnet 4 (Bedrock)",
					"General",
					"Catalog Name, Model ID, Provider",
					"Credentials",
					"AWS Access Key, AWS Secret Access Key, Region",
					"Settings",
					"Record Questions and Responses, Keep Conversation History, Max Completion Tokens, Context Window, Init Script",
					"Catalog Name, Model ID, Provider, Region, AWS Access Key, AWS Secret Access Key, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Claude Sonnet, AWS Access Key=123, AWS Secret Access Key=Test@123, Region=Asia, Max Completion Tokens=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Claude Sonnet",
					"NAME=Claude Sonnet, MODEL=anthropic.claude-sonnet-4-20250514-v1:0, AWS_REGION=Asia, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"AWS Bedrock",
					"Claude Opus 4.1",
					"General",
					"Catalog Name, Model ID, Provider",
					"Credentials",
					"AWS Access Key, AWS Secret Access Key, Region",
					"Settings",
					"Record Questions and Responses, Keep Conversation History, Max Completion Tokens, Context Window, Init Script",
					"Catalog Name, Model ID, Provider, Region, AWS Access Key, AWS Secret Access Key, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Claude Opus, AWS Access Key=123, AWS Secret Access Key=Test@123, Region=Asia, Max Completion Tokens=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Claude Opus",
					"NAME=Claude Opus, MODEL=anthropic.claude-opus-4-1-20250805-v1:0, AWS_REGION=Asia, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"AWS Bedrock",
					"Nova 2 Lite",
					"General",
					"Catalog Name, Model ID",
					"Credentials",
					"AWS Access Key, AWS Secret Access Key, Region",
					"Settings",
					"Record Questions and Responses, Keep Conversation History, Max Completion Tokens, Context Window, Init Script",
					"Catalog Name, Model ID, Region, AWS Access Key, AWS Secret Access Key, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Amazon Nova, AWS Access Key=123, AWS Secret Access Key=Test@123, Region=Asia, Max Completion Tokens=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Amazon Nova",
					"NAME=Amazon Nova, MODEL=amazon.nova-2-lite-v1:0, AWS_REGION=Asia, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"AWS Bedrock",
					"Amazon Nova 2 Sonic",
					"General",
					"Catalog Name, Model ID",
					"Credentials",
					"AWS Access Key, AWS Secret Access Key, Region",
					"Settings",
					"Record Questions and Responses, Keep Conversation History, Max Completion Tokens, Context Window, Init Script",
					"Catalog Name, Model ID, Region, AWS Access Key, AWS Secret Access Key, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Amazon Nova, AWS Access Key=123, AWS Secret Access Key=Test@123, Region=Asia, Max Completion Tokens=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Amazon Nova",
					"NAME=Amazon Nova, MODEL=amazon.nova-2-sonic-v1:0, AWS_REGION=Asia, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"AWS Bedrock",
					"Amazon Nova Canvas",
					"General",
					"Catalog Name, Model ID",
					"Credentials",
					"AWS Access Key, AWS Secret Access Key, Region",
					"Settings",
					"Record Questions and Responses, Keep Conversation History, Max Completion Tokens, Context Window, Init Script",
					"Catalog Name, Model ID, Region, AWS Access Key, AWS Secret Access Key, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Amazon Nova, AWS Access Key=123, AWS Secret Access Key=Test@123, Region=Asia, Max Completion Tokens=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Amazon Nova",
					"NAME=Amazon Nova, MODEL=amazon.nova-canvas-v1:0, AWS_REGION=Asia, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"AWS Bedrock",
					"Nova Lite",
					"General",
					"Catalog Name, Model ID",
					"Credentials",
					"AWS Access Key, AWS Secret Access Key, Region",
					"Settings",
					"Record Questions and Responses, Keep Conversation History, Max Completion Tokens, Context Window, Init Script",
					"Catalog Name, Model ID, Region, AWS Access Key, AWS Secret Access Key, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Amazon Nova, AWS Access Key=123, AWS Secret Access Key=Test@123, Region=Asia, Max Completion Tokens=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Amazon Nova",
					"NAME=Amazon Nova, MODEL=amazon.nova-lite-v1:0, AWS_REGION=Asia, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"AWS Bedrock",
					"Nova Micro",
					"General",
					"Catalog Name, Model ID",
					"Credentials",
					"AWS Access Key, AWS Secret Access Key, Region",
					"Settings",
					"Record Questions and Responses, Keep Conversation History, Max Completion Tokens, Context Window, Init Script",
					"Catalog Name, Model ID, Region, AWS Access Key, AWS Secret Access Key, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Amazon Nova, AWS Access Key=123, AWS Secret Access Key=Test@123, Region=Asia, Max Completion Tokens=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Amazon Nova",
					"NAME=Amazon Nova, MODEL=amazon.nova-micro-v1:0, AWS_REGION=Asia, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"AWS Bedrock",
					"Amazon Nova Premier",
					"General",
					"Catalog Name, Model ID",
					"Credentials",
					"AWS Access Key, AWS Secret Access Key, Region",
					"Settings",
					"Record Questions and Responses, Keep Conversation History, Max Completion Tokens, Context Window, Init Script",
					"Catalog Name, Model ID, Region, AWS Access Key, AWS Secret Access Key, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Amazon Nova, AWS Access Key=123, AWS Secret Access Key=Test@123, Region=Asia, Max Completion Tokens=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Amazon Nova",
					"NAME=Amazon Nova, MODEL=amazon.nova-premier-v1:0, AWS_REGION=Asia, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"AWS Bedrock",
					"Nova Pro",
					"General",
					"Catalog Name, Model ID",
					"Credentials",
					"AWS Access Key, AWS Secret Access Key, Region",
					"Settings",
					"Record Questions and Responses, Keep Conversation History, Max Completion Tokens, Context Window, Init Script",
					"Catalog Name, Model ID, Region, AWS Access Key, AWS Secret Access Key, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Amazon Nova, AWS Access Key=123, AWS Secret Access Key=Test@123, Region=Asia, Max Completion Tokens=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Amazon Nova",
					"NAME=Amazon Nova, MODEL=amazon.nova-pro-v1:0, AWS_REGION=Asia, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"AWS Bedrock",
					"Amazon Nova Reel",
					"General",
					"Catalog Name, Model ID",
					"Credentials",
					"AWS Access Key, AWS Secret Access Key, Region",
					"Settings",
					"Record Questions and Responses, Keep Conversation History, Max Completion Tokens, Context Window, Init Script",
					"Catalog Name, Model ID, Region, AWS Access Key, AWS Secret Access Key, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Amazon Nova, AWS Access Key=123, AWS Secret Access Key=Test@123, Region=Asia, Max Completion Tokens=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Amazon Nova",
					"NAME=Amazon Nova, MODEL=amazon.nova-reel-v1:0, AWS_REGION=Asia, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"AWS Bedrock",
					"Amazon Nova Reel v1.1",
					"General",
					"Catalog Name, Model ID",
					"Credentials",
					"AWS Access Key, AWS Secret Access Key, Region",
					"Settings",
					"Record Questions and Responses, Keep Conversation History, Max Completion Tokens, Context Window, Init Script",
					"Catalog Name, Model ID, Region, AWS Access Key, AWS Secret Access Key, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Amazon Nova, AWS Access Key=123, AWS Secret Access Key=Test@123, Region=Asia, Max Completion Tokens=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Amazon Nova",
					"NAME=Amazon Nova, MODEL=amazon.nova-reel-v1:1, AWS_REGION=Asia, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"AWS Bedrock",
					"Amazon Nova Sonic",
					"General",
					"Catalog Name, Model ID",
					"Credentials",
					"AWS Access Key, AWS Secret Access Key, Region",
					"Settings",
					"Record Questions and Responses, Keep Conversation History, Max Completion Tokens, Context Window, Init Script",
					"Catalog Name, Model ID, Region, AWS Access Key, AWS Secret Access Key, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Amazon Nova, AWS Access Key=123, AWS Secret Access Key=Test@123, Region=Asia, Max Completion Tokens=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Amazon Nova",
					"NAME=Amazon Nova, MODEL=amazon.nova-sonic-v1:0, AWS_REGION=Asia, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"AWS Bedrock",
					"Amazon Rerank 1.0",
					"General",
					"Catalog Name, Model ID",
					"Credentials",
					"AWS Access Key, AWS Secret Access Key, Region",
					"Settings",
					"Record Questions and Responses, Keep Conversation History, Max Completion Tokens, Context Window, Init Script",
					"Catalog Name, Model ID, Region, AWS Access Key, AWS Secret Access Key, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Amazon Rerank, AWS Access Key=123, AWS Secret Access Key=Test@123, Region=Asia, Max Completion Tokens=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Amazon Rerank",
					"NAME=Amazon Rerank, MODEL=amazon.rerank-v1:0, AWS_REGION=Asia, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"AWS Bedrock",
					"Amazon Titan Image Generator G1 v2",
					"General",
					"Catalog Name, Model ID",
					"Credentials",
					"AWS Access Key, AWS Secret Access Key, Region",
					"Settings",
					"Record Questions and Responses, Keep Conversation History, Max Completion Tokens, Context Window, Init Script",
					"Catalog Name, Model ID, Region, AWS Access Key, AWS Secret Access Key, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Amazon Titan, AWS Access Key=123, AWS Secret Access Key=Test@123, Region=Asia, Max Completion Tokens=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Amazon Titan",
					"NAME=Amazon Titan, MODEL=amazon.titan-image-generator-v2:0, AWS_REGION=Asia, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"AWS Bedrock",
					"Amazon Titan Text Large",
					"General",
					"Catalog Name, Model ID",
					"Credentials",
					"AWS Access Key, AWS Secret Access Key, Region",
					"Settings",
					"Record Questions and Responses, Keep Conversation History, Max Completion Tokens, Context Window, Init Script",
					"Catalog Name, Model ID, Region, AWS Access Key, AWS Secret Access Key, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Amazon Titan, AWS Access Key=123, AWS Secret Access Key=Test@123, Region=Asia, Max Completion Tokens=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Amazon Titan",
					"NAME=Amazon Titan, MODEL=amazon.titan-tg1-large, AWS_REGION=Asia, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"AWS Bedrock",
					"Other AWS Bedrock Model",
					"General",
					"Catalog Name, Model ID",
					"Credentials",
					"AWS Access Key, AWS Secret Access Key, Region",
					"Settings",
					"Record Questions and Responses, Keep Conversation History, Max Completion Tokens, Context Window, Init Script",
					"Catalog Name, Model ID, Region, AWS Access Key, AWS Secret Access Key, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Other AWS Bedrock, Model ID=Other AWS Bedrock, AWS Access Key=123, AWS Secret Access Key=Test@123, Region=Asia, Max Completion Tokens=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Other AWS Bedrock",
					"NAME=Other AWS Bedrock, MODEL=Other AWS Bedrock, AWS_REGION=Asia, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"Anthropic",
					"Claude Haiku 4.5",
					"General",
					"Catalog Name, Model ID, Provider",
					"Credentials",
					"API Key",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model ID, Provider, API Key, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History",
					"Catalog Name=Claude Haiku Model, API Key=Test123, Max Tokens (Max Completion Tokens)=10, Context Window=5000, Record Questions and Responses=false, Keep Conversation History=false",
					"Claude Haiku Model",
					"NAME=Claude Haiku Model, MODEL=claude-haiku-4-5-20251001, PROVIDER=anthropic, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=5000, MAX_TOKENS=10"),
			new ModelCase(
					"Anthropic",
					"Claude Opus 4.6",
					"General",
					"Catalog Name, Model ID, Provider",
					"Credentials",
					"API Key",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model ID, Provider, API Key, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History",
					"Catalog Name=Claude Opus Model, API Key=Test123, Max Tokens (Max Completion Tokens)=10, Context Window=5000, Record Questions and Responses=false, Keep Conversation History=false",
					"Claude Opus Model",
					"NAME=Claude Opus Model, MODEL=claude-opus-4-6, PROVIDER=anthropic, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=5000, MAX_TOKENS=10"),
			new ModelCase(
					"Anthropic",
					"Claude Sonnet 4.6",
					"General",
					"Catalog Name, Model ID, Provider",
					"Credentials",
					"API Key",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model ID, Provider, API Key, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History",
					"Catalog Name=Claude Sonnet Model, API Key=Test123, Max Tokens (Max Completion Tokens)=10, Context Window=5000, Record Questions and Responses=false, Keep Conversation History=false",
					"Claude Sonnet Model",
					"NAME=Claude Sonnet Model, MODEL=claude-sonnet-4-6, PROVIDER=anthropic, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=5000, MAX_TOKENS=10"),
			new ModelCase(
					"Anthropic",
					"Other Anthropic Model",
					"General",
					"Catalog Name, Model ID, Provider",
					"Credentials",
					"API Key",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model ID, Provider, API Key, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History",
					"Catalog Name=Other Anthropic Model, Model ID=Other Anthropic Model, API Key=Test123, Max Tokens (Max Completion Tokens)=10, Context Window=5000, Record Questions and Responses=false, Keep Conversation History=false",
					"Other Anthropic Model",
					"NAME=Other Anthropic Model, MODEL=Other Anthropic Model, PROVIDER=anthropic, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=5000, MAX_TOKENS=10"),
			new ModelCase(
					"NVIDIA NIM",
					"EMBED QA 4",
					"General",
					"Catalog Name, Model Name",
					"Credentials",
					"API Key, Endpoint",
					"Settings",
					"Record Questions and Responses, Keep Conversation History",
					"Catalog Name, Model Name, API Key, Endpoint, Record Questions and Responses, Keep Conversation History",
					"Catalog Name=Embeded QA Model, API Key=Test123, Endpoint=https://www.google.com/, Record Questions and Responses=false, Keep Conversation History=false",
					"Embeded QA Model",
					"NAME=Embeded QA Model, MODEL=embed-qa-4, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=false"),
			new ModelCase(
					"Azure OpenAI",
					"Azure Open AI",
					"General",
					"Catalog Name, Model (Deployment Name), Chat Type",
					"Credentials",
					"Azure Endpoint, Azure Open AI Key, API Version",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model (Deployment Name), Chat Type, Azure Endpoint, Azure Open AI Key, API Version, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History",
					"Catalog Name=Azure OpenAi Model, Model (Deployment Name)=ModelDeploymentName, Chat Type=responses, Azure Endpoint=https://www.google.com/, Azure Open AI Key=Abc123, API Version=v5, Max Tokens (Max Completion Tokens)=10, Context Window=5000, Record Questions and Responses=false, Keep Conversation History=false",
					"Azure OpenAi Model",
					"NAME=Azure OpenAi Model, MODEL=ModelDeploymentName, CHAT_TYPE=responses, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=5000, MAX_TOKENS=10"),
			new ModelCase(
					"Azure OpenAI",
					"Claude (Azure)",
					"General",
					"Catalog Name, Model, Provider",
					"Credentials",
					"Azure Endpoint, API Key",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model, Provider, Azure Endpoint, API Key, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History",
					"Catalog Name=Claude Azure Model, Model=ModelClaudeName, Azure Endpoint=https://www.google.com/, API Key=v125, Max Tokens (Max Completion Tokens)=10, Context Window=5000, Record Questions and Responses=false, Keep Conversation History=false",
					"Claude Azure Model",
					"NAME=Claude Azure Model, MODEL=ModelClaudeName, PROVIDER=azure, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=5000, MAX_TOKENS=10"),
			new ModelCase(
					"Azure OpenAI",
					"Other Azure OpenAI Model",
					"General",
					"Catalog Name, Model, Chat Type",
					"Credentials",
					"Azure Endpoint, Azure Open AI Key, API Version",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model, Chat Type, Azure Endpoint, Azure Open AI Key, API Version, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History",
					"Catalog Name=Other Azure OpenAi Model, Model=OtherModelName, Chat Type=responses, Azure Endpoint=https://www.google.com/, Azure Open AI Key=Abc123, API Version=v5, Max Tokens (Max Completion Tokens)=10, Context Window=5000, Record Questions and Responses=false, Keep Conversation History=false",
					"Other Azure OpenAi Model",
					"NAME=Other Azure OpenAi Model, MODEL=OtherModelName, CHAT_TYPE=responses, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=5000, MAX_TOKENS=10"),
			new ModelCase(
					"Google Gemini",
					"Claude Haiku 4.5 (Vertex)",
					"General",
					"Catalog Name, Model, Provider",
					"Credentials",
					"Project, GCP Region, Service Account Credentials",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model, Provider, Project, GCP Region, Service Account Credentials, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Claude Haiku Model, Project=projectABC, GCP Region=Abc123, Service Account Credentials=PQR, Max Tokens (Max Completion Tokens)=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Claude Haiku Model",
					"NAME=Claude Haiku Model, MODEL=claude-haiku-4-5@20251001, PROVIDER=google, PROJECT=projectABC, GCP_REGION=Abc123, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"Google Gemini",
					"Claude Opus 4.6 (Vertex)",
					"General",
					"Catalog Name, Model, Provider",
					"Credentials",
					"Project, GCP Region, Service Account Credentials",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model, Provider, Project, GCP Region, Service Account Credentials, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Claude Opus Model, Project=projectABC, GCP Region=Abc123, Service Account Credentials=PQR, Max Tokens (Max Completion Tokens)=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Claude Opus Model",
					"NAME=Claude Opus Model, MODEL=claude-opus-4-6, PROVIDER=google, PROJECT=projectABC, GCP_REGION=Abc123, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"Google Gemini",
					"Claude Sonnet 4.6 (Vertex)",
					"General",
					"Catalog Name, Model, Provider",
					"Credentials",
					"Project, GCP Region, Service Account Credentials",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model, Provider, Project, GCP Region, Service Account Credentials, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Claude Sonnet Model, Project=projectABC, GCP Region=Abc123, Service Account Credentials=PQR, Max Tokens (Max Completion Tokens)=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Claude Sonnet Model",
					"NAME=Claude Sonnet Model, MODEL=claude-sonnet-4-6, PROVIDER=google, PROJECT=projectABC, GCP_REGION=Abc123, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"Google Gemini",
					"Gemini 3.1 Pro Preview",
					"General",
					"Catalog Name, Model",
					"Credentials",
					"Project, GCP Region, Service Account Credentials",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model, Project, GCP Region, Service Account Credentials, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Gemini pro Model, Project=projectABC, GCP Region=Abc123, Service Account Credentials=PQR, Max Tokens (Max Completion Tokens)=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Gemini pro Model",
					"NAME=Gemini pro Model, MODEL=gemini-3.1-pro-preview, PROJECT=projectABC, GCP_REGION=Abc123, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"Google Gemini",
					"Gemini 3 Flash Preview",
					"General",
					"Catalog Name, Model",
					"Credentials",
					"Project, GCP Region, Service Account Credentials",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model, Project, GCP Region, Service Account Credentials, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Gemini flash Model, Project=projectABC, GCP Region=Abc123, Service Account Credentials=PQR, Max Tokens (Max Completion Tokens)=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Gemini flash Model",
					"NAME=Gemini flash Model, MODEL=gemini-3-flash-preview, PROJECT=projectABC, GCP_REGION=Abc123, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"Google Gemini",
					"Gemini 3.1 Flash Lite Preview",
					"General",
					"Catalog Name, Model",
					"Credentials",
					"Project, GCP Region, Service Account Credentials",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model, Project, GCP Region, Service Account Credentials, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Gemini flash lite Model, Project=projectABC, GCP Region=Abc123, Service Account Credentials=PQR, Max Tokens (Max Completion Tokens)=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Gemini flash lite Model",
					"NAME=Gemini flash lite Model, MODEL=gemini-3.1-flash-lite-preview, PROJECT=projectABC, GCP_REGION=Abc123, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"Google Gemini",
					"Nano Banana Pro",
					"General",
					"Catalog Name, Model",
					"Credentials",
					"Project, GCP Region, Service Account Credentials",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model, Project, GCP Region, Service Account Credentials, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Gemini pro image Model, Project=projectABC, GCP Region=Abc123, Service Account Credentials=PQR, Max Tokens (Max Completion Tokens)=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Gemini pro image Model",
					"NAME=Gemini pro image Model, MODEL=gemini-3-pro-image, PROJECT=projectABC, GCP_REGION=Abc123, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"Google Gemini",
					"Nano Banana 2",
					"General",
					"Catalog Name, Model",
					"Credentials",
					"Project, GCP Region, Service Account Credentials",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model, Project, GCP Region, Service Account Credentials, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Gemini flash image Model, Project=projectABC, GCP Region=Abc123, Service Account Credentials=PQR, Max Tokens (Max Completion Tokens)=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Gemini flash image Model",
					"NAME=Gemini flash image Model, MODEL=gemini-3.1-flash-image, PROJECT=projectABC, GCP_REGION=Abc123, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"Google Gemini",
					"Gemini 2.5 Pro",
					"General",
					"Catalog Name, Model",
					"Credentials",
					"Project, GCP Region, Service Account Credentials",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model, Project, GCP Region, Service Account Credentials, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Gemini pro Model, Project=projectABC, GCP Region=Abc123, Service Account Credentials=PQR, Max Tokens (Max Completion Tokens)=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Gemini pro Model",
					"NAME=Gemini pro Model, MODEL=gemini-2.5-pro, PROJECT=projectABC, GCP_REGION=Abc123, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"Google Gemini",
					"Gemini 2.5 Flash",
					"General",
					"Catalog Name, Model",
					"Credentials",
					"Project, GCP Region, Service Account Credentials",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model, Project, GCP Region, Service Account Credentials, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Gemini flash Model, Project=projectABC, GCP Region=Abc123, Service Account Credentials=PQR, Max Tokens (Max Completion Tokens)=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Gemini flash Model",
					"NAME=Gemini flash Model, MODEL=gemini-2.5-flash, PROJECT=projectABC, GCP_REGION=Abc123, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"Google Gemini",
					"Gemini 2.5 Flash-Lite",
					"General",
					"Catalog Name, Model",
					"Credentials",
					"Project, GCP Region, Service Account Credentials",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model, Project, GCP Region, Service Account Credentials, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Gemini flash Model, Project=projectABC, GCP Region=Abc123, Service Account Credentials=PQR, Max Tokens (Max Completion Tokens)=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Gemini flash Model",
					"NAME=Gemini flash Model, MODEL=gemini-2.5-flash-lite, PROJECT=projectABC, GCP_REGION=Abc123, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"Google Gemini",
					"Gemini 2.0 Flash 001",
					"General",
					"Catalog Name, Model",
					"Credentials",
					"Project, GCP Region, Service Account Credentials",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model, Project, GCP Region, Service Account Credentials, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Gemini flash Model, Project=projectABC, GCP Region=Abc123, Service Account Credentials=PQR, Max Tokens (Max Completion Tokens)=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Gemini flash Model",
					"NAME=Gemini flash Model, MODEL=gemini-2.0-flash-001, PROJECT=projectABC, GCP_REGION=Abc123, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"Google Gemini",
					"Nano Banana",
					"General",
					"Catalog Name, Model",
					"Credentials",
					"Project, GCP Region, Service Account Credentials",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model, Project, GCP Region, Service Account Credentials, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Gemini flash Model, Project=projectABC, GCP Region=Abc123, Service Account Credentials=PQR, Max Tokens (Max Completion Tokens)=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Gemini flash Model",
					"NAME=Gemini flash Model, MODEL=gemini-2.5-flash-image, PROJECT=projectABC, GCP_REGION=Abc123, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"Google Gemini",
					"Other Google Gemini Model",
					"General",
					"Catalog Name, Model",
					"Credentials",
					"Project, GCP Region, Service Account Credentials",
					"Settings",
					"Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model, Project, GCP Region, Service Account Credentials, Max Tokens (Max Completion Tokens), Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Other Google Gemini Model, Model=Other Google Gemini Model, Project=projectABC, GCP Region=Abc123, Service Account Credentials=PQR, Max Tokens (Max Completion Tokens)=22, Context Window=2200, Record Questions and Responses=false, Keep Conversation History=true",
					"Other Google Gemini Model",
					"NAME=Other Google Gemini Model, MODEL=Other Google Gemini Model, PROJECT=projectABC, GCP_REGION=Abc123, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=true, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=2200, MAX_TOKENS=22"),
			new ModelCase(
					"Perplexity",
					"Sonar",
					"General",
					"Catalog Name, Model ID",
					"Credentials",
					"Perplexity API Key, Endpoint",
					"Settings",
					"Max Completion Tokens, Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model ID, Perplexity API Key, Endpoint, Max Completion Tokens, Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Sonar Model, Perplexity API Key=ABC123, Max Completion Tokens=10, Context Window=5000, Record Questions and Responses=false, Keep Conversation History=false",
					"Sonar Model",
					"NAME=Sonar Model, MODEL=sonar, ENDPOINT=https://api.perplexity.ai, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=5000, MAX_TOKENS=10"),
			new ModelCase(
					"Perplexity",
					"Sonar Pro",
					"General",
					"Catalog Name, Model ID",
					"Credentials",
					"Perplexity API Key, Endpoint",
					"Settings",
					"Max Completion Tokens, Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model ID, Perplexity API Key, Endpoint, Max Completion Tokens, Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Sonar Pro Model, Perplexity API Key=ABC123, Max Completion Tokens=10, Context Window=5000, Record Questions and Responses=false, Keep Conversation History=false",
					"Sonar Pro Model",
					"NAME=Sonar Pro Model, MODEL=sonar-pro, ENDPOINT=https://api.perplexity.ai, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=5000, MAX_TOKENS=10"),
			new ModelCase(
					"Perplexity",
					"Sonar Reasoning Pro",
					"General",
					"Catalog Name, Model ID",
					"Credentials",
					"Perplexity API Key, Endpoint",
					"Settings",
					"Max Completion Tokens, Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model ID, Perplexity API Key, Endpoint, Max Completion Tokens, Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Sonar Reasoning Pro Model, Perplexity API Key=ABC123, Max Completion Tokens=10, Context Window=5000, Record Questions and Responses=false, Keep Conversation History=false",
					"Sonar Reasoning Pro Model",
					"NAME=Sonar Reasoning Pro Model, MODEL=sonar-reasoning-pro, ENDPOINT=https://api.perplexity.ai, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=5000, MAX_TOKENS=10"),
			new ModelCase(
					"Perplexity",
					"Sonar Deep Research",
					"General",
					"Catalog Name, Model ID",
					"Credentials",
					"Perplexity API Key, Endpoint",
					"Settings",
					"Max Completion Tokens, Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model ID, Perplexity API Key, Endpoint, Max Completion Tokens, Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Sonar Deep Research Model, Perplexity API Key=ABC123, Max Completion Tokens=10, Context Window=5000, Record Questions and Responses=false, Keep Conversation History=false",
					"Sonar Deep Research Model",
					"NAME=Sonar Deep Research Model, MODEL=sonar-deep-research, ENDPOINT=https://api.perplexity.ai, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=5000, MAX_TOKENS=10"),
			new ModelCase(
					"Perplexity",
					"Other Perplexity Model",
					"General",
					"Catalog Name, Model ID",
					"Credentials",
					"Perplexity API Key, Endpoint",
					"Settings",
					"Max Completion Tokens, Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model ID, Perplexity API Key, Endpoint, Max Completion Tokens, Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Other Perplexity Model, Model ID=other-perplexity, Perplexity API Key=ABC123, Max Completion Tokens=10, Context Window=5000, Record Questions and Responses=false, Keep Conversation History=false",
					"Other Perplexity Model",
					"NAME=Other Perplexity Model, MODEL=other-perplexity, ENDPOINT=https://api.perplexity.ai, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=5000, MAX_TOKENS=10"),
			new ModelCase(
					"Self Hosted",
					"Falcon",
					"General",
					"Catalog Name, Model Name",
					"Credentials",
					"Endpoint, Open AI Key",
					"Settings",
					"Max Completion Tokens, Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model Name, Endpoint, Open AI Key, Max Completion Tokens, Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Falcon Model, Model Name=falcon, Open AI Key=Test123, Endpoint=https://www.google.com/, Max Completion Tokens=10, Context Window=5000, Record Questions and Responses=false, Keep Conversation History=false",
					"Falcon Model",
					"NAME=Falcon Model, MODEL=falcon, ENDPOINT=https://www.google.com/, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=5000, MAX_TOKENS=10"),
			new ModelCase(
					"Self Hosted",
					"Flan T5 Large",
					"General",
					"Catalog Name, Model Name",
					"Credentials",
					"Endpoint, Open AI Key",
					"Settings",
					"Max Completion Tokens, Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model Name, Endpoint, Open AI Key, Max Completion Tokens, Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Flan T5 Large Model, Model Name=flan t5, Open AI Key=Test123, Endpoint=https://www.google.com/, Max Completion Tokens=10, Context Window=5000, Record Questions and Responses=false, Keep Conversation History=false",
					"Flan T5 Large Model",
					"NAME=Flan T5 Large Model, MODEL=flan t5, ENDPOINT=https://www.google.com/, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=5000, MAX_TOKENS=10"),
			new ModelCase(
					"Self Hosted",
					"Flan T5 XXL",
					"General",
					"Catalog Name, Model Name",
					"Credentials",
					"Endpoint, Open AI Key",
					"Settings",
					"Max Completion Tokens, Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model Name, Endpoint, Open AI Key, Max Completion Tokens, Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Flan T5 XXL Model, Model Name=flan t5, Open AI Key=Test123, Endpoint=https://www.google.com/, Max Completion Tokens=10, Context Window=5000, Record Questions and Responses=false, Keep Conversation History=false",
					"Flan T5 XXL Model",
					"NAME=Flan T5 XXL Model, MODEL=flan t5, ENDPOINT=https://www.google.com/, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=5000, MAX_TOKENS=10"),
			new ModelCase(
					"Self Hosted",
					"Llama3 405B",
					"General",
					"Catalog Name, Model Name",
					"Credentials",
					"Endpoint, Open AI Key",
					"Settings",
					"Max Completion Tokens, Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model Name, Endpoint, Open AI Key, Max Completion Tokens, Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Llama3 405B Model, Model Name=llama3, Open AI Key=Test123, Endpoint=https://www.google.com/, Max Completion Tokens=10, Context Window=5000, Record Questions and Responses=false, Keep Conversation History=false",
					"Llama3 405B Model",
					"NAME=Llama3 405B Model, MODEL=llama3, ENDPOINT=https://www.google.com/, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=5000, MAX_TOKENS=10"),
			new ModelCase(
					"Self Hosted",
					"Llama3 70B",
					"General",
					"Catalog Name, Model Name",
					"Credentials",
					"Endpoint, Open AI Key",
					"Settings",
					"Max Completion Tokens, Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model Name, Endpoint, Open AI Key, Max Completion Tokens, Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Llama3 70B Model, Model Name=llama3, Open AI Key=Test123, Endpoint=https://www.google.com/, Max Completion Tokens=10, Context Window=5000, Record Questions and Responses=false, Keep Conversation History=false",
					"Llama3 70B Model",
					"NAME=Llama3 70B Model, MODEL=llama3, ENDPOINT=https://www.google.com/, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=5000, MAX_TOKENS=10"),
			new ModelCase(
					"Self Hosted",
					"Llama3 8B",
					"General",
					"Catalog Name, Model Name",
					"Credentials",
					"Endpoint, Open AI Key",
					"Settings",
					"Max Completion Tokens, Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model Name, Endpoint, Open AI Key, Max Completion Tokens, Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Llama3 8B Model, Model Name=llama3, Open AI Key=Test123, Endpoint=https://www.google.com/, Max Completion Tokens=10, Context Window=5000, Record Questions and Responses=false, Keep Conversation History=false",
					"Llama3 8B Model",
					"NAME=Llama3 8B Model, MODEL=llama3, ENDPOINT=https://www.google.com/, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=5000, MAX_TOKENS=10"),
			new ModelCase(
					"Self Hosted",
					"Mosaic ML",
					"General",
					"Catalog Name, Model Name",
					"Credentials",
					"Endpoint, Open AI Key",
					"Settings",
					"Max Completion Tokens, Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model Name, Endpoint, Open AI Key, Max Completion Tokens, Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Mosaic ML Model, Model Name=mosaicml, Open AI Key=Test123, Endpoint=https://www.google.com/, Max Completion Tokens=10, Context Window=5000, Record Questions and Responses=false, Keep Conversation History=false",
					"Mosaic ML Model",
					"NAME=Mosaic ML Model, MODEL=mosaicml, ENDPOINT=https://www.google.com/, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=5000, MAX_TOKENS=10"),
			new ModelCase(
					"Self Hosted",
					"Replit code model – 3b",
					"General",
					"Catalog Name, Model Name",
					"Credentials",
					"Endpoint, Open AI Key",
					"Settings",
					"Max Completion Tokens, Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model Name, Endpoint, Open AI Key, Max Completion Tokens, Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Replit code Model, Model Name=replitcode, Open AI Key=Test123, Endpoint=https://www.google.com/, Max Completion Tokens=10, Context Window=5000, Record Questions and Responses=false, Keep Conversation History=false",
					"Replit code Model",
					"NAME=Replit code Model, MODEL=replitcode, ENDPOINT=https://www.google.com/, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=5000, MAX_TOKENS=10"),
			new ModelCase(
					"Self Hosted",
					"Other Self Hosted Model",
					"General",
					"Catalog Name, Model Name",
					"Credentials",
					"Endpoint, Open AI Key",
					"Settings",
					"Max Completion Tokens, Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name, Model Name, Endpoint, Open AI Key, Max Completion Tokens, Context Window, Record Questions and Responses, Keep Conversation History, Init Script",
					"Catalog Name=Other Self Hosted Model, Model Name=otherselfhosted, Open AI Key=Test123, Endpoint=https://www.google.com/, Max Completion Tokens=10, Context Window=5000, Record Questions and Responses=false, Keep Conversation History=false",
					"Other Self Hosted Model",
					"NAME=Other Self Hosted Model, MODEL=otherselfhosted, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}, KEEP_CONVERSATION_HISTORY=false, KEEP_INPUT_OUTPUT=false, CONTEXT_WINDOW=5000, MAX_TOKENS=10"),
			new ModelCase(
					"Self Hosted",
					"Other Self Hosted Embedding Model",
					"General",
					"Catalog Name, Deployment Type, Model Name",
					"Credentials",
					"Endpoint",
					"Settings",
					"Record Questions and Responses, Init Script",
					"Catalog Name, Deployment Type, Model Name, Endpoint, Record Questions and Responses, Init Script",
					"Catalog Name=Other Self Hosted Embedding Model, Model Name=otherselfhostedembedding, Endpoint=https://www.google.com/, Record Questions and Responses=true",
					"Other Self Hosted Embedding Model",
					"NAME=Other Self Hosted Embedding Model, MODEL=otherselfhostedembedding, DEPLOYMENT_TYPE=TGI, ENDPOINT=https://www.google.com/, INIT_MODEL_ENGINE=import genai_client;${VAR_NAME}"));

	static Stream<ModelCase> createdModelCases() {
		List<ModelCase> created = MODEL_CASES.stream().filter(c -> CREATED_MODEL_TYPES.contains(c.toString())).toList();
		if (created.size() != CREATED_MODEL_TYPES.size()) {
			throw new IllegalStateException("CREATED_MODEL_TYPES names a model type that is not in MODEL_CASES");
		}
		return created.stream();
	}

	@ParameterizedTest(name = "[{index}] {0}")
	@MethodSource("createdModelCases")
	public void testAddModelType(ModelCase modelCase, @PWPage Page page) {
		String timestamp = CommonUtils.getTimeStampName();
		createdCatalogName = null;

		openAddModelForm(page, modelCase.group(), modelCase.model());
		verifyFormLayout(page, modelCase);
		ModelTestUtils.fillModelCreationForm(page, modelCase.formFields(), timestamp);
		Assertions.assertTrue(AddModelFormUtils.validateConnectButtonEnabled(page), "'Create Model' button is not enabled");

		AddModelFormUtils.clickOnCreateModelButton(page, "Create Model");
		Assertions.assertEquals("Successfully added LLM to catalog",
				ModelPageUtils.modelCreationToastMessage(page, "Successfully added LLM to catalog"));

		String catalogName = modelCase.catalogName() + timestamp;
		createdCatalogName = catalogName;
		CatalogAccessPageUtility.getCatalogAndCopyId(page);
		Assertions.assertEquals(catalogName, ModelPageUtils.verifyModelTitle(page, catalogName));
		ModelPageUtils.clickOnSMSSTab(page);
		ModelTestUtils.verifySmssFields(page, modelCase.smssFields());
	}

	/**
	 * The model types not created by testAddModelType, in one session: each one's form has the sections and mandatory
	 * fields of its layout and fills in the model id its SMSS would get. The types are checked in order; the first
	 * failure ends the test.
	 */
	@Test
	@DisplayName("Add model form of every other model type: sections, mandatory fields and model id")
	public void testAddModelFormOfOtherModelTypes(@PWPage Page page) {
		createdCatalogName = null;
		List<ModelCase> cases = MODEL_CASES.stream()
				.filter(c -> !CREATED_MODEL_TYPES.contains(c.toString()))
				.toList();
		Steps.forEachCase(cases, ModelCase::toString, c -> verifyAddModelFormOf(page, c));
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		// delete the model even when the case failed, and log out so the next case can log in
		if (createdCatalogName != null) {
			CommonUtils.deleteCatalogForCleanup(page, createdCatalogName);
		}
		logout(page);
	}

	private void verifyAddModelFormOf(Page page, ModelCase modelCase) {
		openAddModelForm(page, modelCase.group(), modelCase.model());
		verifyFormLayout(page, modelCase);
		String expectedModelId = modelCase.prefilledModelId();
		if (expectedModelId != null) {
			Assertions.assertEquals(expectedModelId, AddModelFormUtils.getPrefilledModelId(page, expectedModelId),
					"Model id the form fills in");
		}
	}

	private void verifyFormLayout(Page page, ModelCase modelCase) {
		ModelTestUtils.verifyFormSections(page, ModelTestUtils.buildSections(modelCase.s1Name(), modelCase.s1Fields(),
				modelCase.s2Name(), modelCase.s2Fields(), modelCase.s3Name(), modelCase.s3Fields()));
		ModelTestUtils.verifyMandatoryFields(page, modelCase.mandatoryFields());
	}

	private void openAddModelForm(Page page, String group, String model) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenModel(page);
		ModelPageUtils.clickAddModelButton(page);
		AddModelFormUtils.clickOnGroupTab(page, group);
		AddModelFormUtils.selectModel(page, model);
	}
}
