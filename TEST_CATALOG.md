# E2E test catalog (`major-overhaul-2`)

Every JUnit 5 + Playwright test under `src/test/java/aicore/unit`, with its tags, what it needs to pass, a plain-English summary and its steps. This branch has no Cucumber features.

Written by reading the code; the tests were not run. **227 entries.** A `@ParameterizedTest` is one entry, with its parameter values listed in it.

## Contents

- [Legend](#legend)
- [Quick index](#quick-index)
- [Tag mismatches](#tag-mismatches)
- [Section 1: src/test/java/aicore/unit/app/\*\* (excluding app/template/\*\*) — 32 tests in 26 files](#section-1)
- [Section 2: src/test/java/aicore/unit/app/template (app template tests) — 64 tests in 14 files](#section-2)
- [Section 3: SourceHygieneTests + unit/automation + unit/database + unit/documentation — 50 tests in 40 files](#section-3)
- [Section 4: function / guardrail / home / model / notifications unit tests — 40 tests in 36 files](#section-4)
- [Section 5: playground/\*\*, settings/\*\*, storage/\*\*, vector/\*\* (src/test/java/aicore/unit) — 41 tests in 30 files](#section-5)

## Legend

| Field | Meaning |
|---|---|
| **Tags** | The literal JUnit `@Tag` values; class-level tags are merged into every method. |
| `needsLlm` | Needs a working LLM behind the model catalog (chat and playground answers). |
| `needsBiApp` | Needs the legacy BI system app deployed on the server. |
| `changesServerConfig` | Changes a server-wide setting; run only with the server owner's OK. |
| `smoke`, `regression`, `documentation`, `broken`, `beBug`, `feBug` | Suite and status tags from `TestTags.java`. |
| **Locks** | `@ResourceUploadLock`: shared test zips the test uploads. Tests holding the same lock never run at the same time. |
| **Needs** | What the test really requires, read from the code: LLM, BI app, Terminal app, Python, a non-admin user, real external services, internet, test data. *Native admin* is the built-in admin account; *admin* is the second admin test user. |
| **Tag mismatch** | The code suggests a tag is wrong or missing. |

Classes tagged `documentation` are skipped when the server version equals `current_version` (`DocumentationVersionCondition`); they capture screenshots for the docs.

## Quick index

### Tagged `needsLlm` (14)

- [`NLPQueryToGridTemplate#NLPQueryToGridTemplate_test`](#t-nlpquerytogridtemplate-nlpquerytogridtemplate-test): NLP Query To Grid template: ask natural-language questions about the diabetes data
- [`ModelChatFunctionalityTests#testModelChat`](#t-modelchatfunctionalitytests-testmodelchat): Model chat
- [`PlaygroundChatManageTests#testManageAgentChats`](#t-playgroundchatmanagetests-testmanageagentchats): Manage agent chats
- [`PlaygroundChatManageTests#testManageChatWithFilesChats`](#t-playgroundchatmanagetests-testmanagechatwithfileschats): Manage chat-with-files chats
- [`PlaygroundChatNegativeTests#testInvalidInputIsHandledSafely`](#t-playgroundchatnegativetests-testinvalidinputishandledsafely): Invalid input in a {kind} chat is handled safely   (parameterized: ChatKind = MODEL, AGENT, FILES)
- [`PlaygroundChatNegativeTests#testDeniedMicrophoneShowsMessage`](#t-playgroundchatnegativetests-testdeniedmicrophoneshowsmessage): Denied microphone in a {kind} chat shows a message   (parameterized: ChatKind = MODEL, AGENT, FILES)
- [`PlaygroundChatNegativeTests#testInvalidAttachmentsAreRejected`](#t-playgroundchatnegativetests-testinvalidattachmentsarerejected): Invalid attachments are rejected
- [`PlaygroundChatNegativeTests#testProviderFailureAndCancelledDelete`](#t-playgroundchatnegativetests-testproviderfailureandcancelleddelete): Provider failure and cancelled delete in a {kind} chat   (parameterized: ChatKind = MODEL, AGENT, FILES)
- [`PlaygroundChatSmokeTests#testModelChatLifecycle`](#t-playgroundchatsmoketests-testmodelchatlifecycle): Model chat lifecycle
- [`PlaygroundChatSmokeTests#testAgentChatLifecycle`](#t-playgroundchatsmoketests-testagentchatlifecycle): Agent chat lifecycle
- [`PlaygroundChatSmokeTests#testChatWithFilesLifecycle`](#t-playgroundchatsmoketests-testchatwithfileslifecycle): Chat with files lifecycle
- [`PlaygroundChatTests#validatePlaygroundChatPrompt`](#t-playgroundchattests-validateplaygroundchatprompt): Validate Playground chat validations - add/remove history prompt
- [`PlaygroundChatUpdateTests#testUpdateModelChat`](#t-playgroundchatupdatetests-testupdatemodelchat): Update model chat
- [`PlaygroundChatUpdateTests#testUpdateAgentChat`](#t-playgroundchatupdatetests-testupdateagentchat): Update agent chat

### Tagged `needsBiApp` (4)

- [`BICSVAppTests#createDatabaseAndInsightFromCSV_test`](#t-bicsvapptests-createdatabaseandinsightfromcsv-test): Create database and insight from CSV (BI app)
- [`BIExcelAppTests#createDatabaseAndInsightFromExcel_test`](#t-biexcelapptests-createdatabaseandinsightfromexcel-test): Create database and insight from Excel (BI app)
- [`BISystemAppDocumentationTests#biSystemAppDocumentation`](#t-bisystemappdocumentationtests-bisystemappdocumentation): Capture screenshots of the BI app: projects, insights, import, visuals, panels, presenting and export
- [`SystemAppsDocumentationTests#captureBISystemAppScreenshots`](#t-systemappsdocumentationtests-capturebisystemappscreenshots): Capture screenshots of BI system app for Platform Navigation documentation

### Tagged `changesServerConfig` (1)

- [`UserManagementTests#updateConfigurationAccessKeysAllowedAdfs`](#t-usermanagementtests-updateconfigurationaccesskeysallowedadfs): Update Configuration Settings - access_keys_allowed - true - Adfs

### Tagged `smoke` (8)

- [`AskCSVTemplateTests#askCSVtemplateCrud_smoke`](#t-askcsvtemplatetests-askcsvtemplatecrud-smoke): SMK-APP-TPL-01_[Smoke] Create, edit and delete Ask CSV App - CRUD smoke
- [`AskLLMTemplateTests#askLLMtemplateCrud_smoke`](#t-askllmtemplatetests-askllmtemplatecrud-smoke): SMK-APP-TPL-02_[Smoke] Create, edit and delete Ask LLM App - CRUD smoke
- [`DatabaseSpecificPageTests#testDatabasePage`](#t-databasespecificpagetests-testdatabasepage): Database page: overview, usage, query tab (run query, columns, search, reset, refresh, collapse), metadata tab, export, tools after MCP generation, and tags edit
- [`PlaygroundChatSmokeTests#testModelChatLifecycle`](#t-playgroundchatsmoketests-testmodelchatlifecycle): Model chat lifecycle
- [`PlaygroundChatSmokeTests#testAgentChatLifecycle`](#t-playgroundchatsmoketests-testagentchatlifecycle): Agent chat lifecycle
- [`PlaygroundChatSmokeTests#testChatWithFilesLifecycle`](#t-playgroundchatsmoketests-testchatwithfileslifecycle): Chat with files lifecycle
- [`VectorSettingTests#validateSearchFunctionality`](#t-vectorsettingtests-validatesearchfunctionality): Validate Search Functionality
- [`VerifyAllVectorDatabaseTests#verifyAddVectorOptionsFormsAndZipUpload`](#t-verifyallvectordatabasetests-verifyaddvectoroptionsformsandzipupload): Add vector page options, the form of every vector database type, and create a vector database using a ZIP file

### Tagged `broken`, `beBug` or `feBug` (2)

- [`PlaygroundChatNegativeTests#testDeniedMicrophoneShowsMessage`](#t-playgroundchatnegativetests-testdeniedmicrophoneshowsmessage): Denied microphone in a {kind} chat shows a message   (parameterized: ChatKind = MODEL, AGENT, FILES)
- [`PlaygroundChatNegativeTests#testInvalidAttachmentsAreRejected`](#t-playgroundchatnegativetests-testinvalidattachmentsarerejected): Invalid attachments are rejected

For needs that have no tag (Terminal app, Python, non-admin users, internet access, real credentials), search the **Needs** lines below, for example for `Terminal` or `reader`.

## Tag mismatches

- [`AppTemplatesTests#appTemplatesDocumentation`](#t-apptemplatestests-apptemplatesdocumentation): section 5 runs the "ask-llm" notebook against the uploaded Llama3-70B-Instruct model and screenshots the response ("llmthree"), but the class is not tagged needsLlm. Nothing asserts on the response, so it passes without a working LLM, but the documentation screenshot would be wrong.
- [`VectorCatalogDocumentationTests#createAVector`](#t-vectorcatalogdocumentationtests-createavector): (possible) embedding the PDF needs a working embedding model behind the uploaded "TextEmbeddings BAAI-Large-En-V1.5" catalog entry; the class carries only the documentation tag (no needsLlm).
- [`HomePageTests#testBuildPageAndMainMenu`](#t-homepagetests-testbuildpageandmainmenu): asserts the "BI" and "Terminal" system app cards are displayed on the Build page, which most likely depends on the legacy BI app (and Terminal app) being deployed, but the test is not tagged needsBiApp. (Uncertain: the card may be rendered from a static list; not verified against a server.)
- [`PlaygroundChatNegativeTests#testInvalidInputIsHandledSafely`](#t-playgroundchatnegativetests-testinvalidinputishandledsafely): tagged needsLlm by inheritance but the test never waits for an LLM answer (it only checks that bad input is rejected/handled); a working model is probably only needed for the XSS prompt to be submitted.
- [`PlaygroundChatNegativeTests#testDeniedMicrophoneShowsMessage`](#t-playgroundchatnegativetests-testdeniedmicrophoneshowsmessage): tagged needsLlm by inheritance but never sends a prompt, so no LLM response is needed.
- [`PlaygroundChatNegativeTests#testInvalidAttachmentsAreRejected`](#t-playgroundchatnegativetests-testinvalidattachmentsarerejected): tagged needsLlm by inheritance but never sends a prompt, so no LLM response is needed.

<a id="section-1"></a>

## Section 1: src/test/java/aicore/unit/app/\*\* (excluding app/template/\*\*) — 32 tests in 26 files

### `CreateAppUsingAgentBuilderTests.java`

`src/test/java/aicore/unit/app/agentBuilder/CreateAppUsingAgentBuilderTests.java`

Class setup: @BeforeEach logs in as the native admin, opens Main menu > Model, clicks Add Model, picks model type "OpenAI" and model "GPT-4.1", enters a timestamped catalog name ("Model `<timestamp>`") and the dummy OpenAI key "Test@1234", clicks Create, copies the catalog id, and verifies the "Successfully added LLM to catalog" toast and the model title. @AfterEach deletes both apps and the model catalog, then logs out. (The model is only registered in the catalog; no LLM call is made.)

<a id="t-createappusingagentbuildertests-testcreateagentbuilderapps"></a>

#### Agent builder: create an app with a set input, then one with inputs picked from a global prompt

- **Location:** `CreateAppUsingAgentBuilderTests#testCreateAgentBuilderApps`
- **Tags:** none
- **Needs:** none beyond a running AI Core instance + native admin login (dummy OpenAI key; the model is never called)
- **Summary:** Verifies the "Construct an agent" app creation wizard works in two flavours: an app whose prompt has one named input, and an app whose inputs are text fragments selected inside a long prompt. Both must finish creation and show an app name.

**Steps**

1. (setup) Create the GPT-4.1 model catalog entry described above.
2. Open Main menu > App Library, click Create New App, choose the "Construct an agent" card.
3. Enter the app name "Demo App `<timestamp>`" and select the freshly created LLM from the LLM picker.
4. Fill the prompt "Create Test cases for the Userstory" and click Next.
5. Define the input "Userstory", click Next twice, click Preview, then click Create App.
6. Verify the created app's name can be fetched and is not empty.
7. Navigate home, open App Library > Create New App > "Construct an agent" again.
8. Enter a second app name, select the same LLM, and fill a long prompt about a 90-day Federal Health project (software development, team training, stakeholder presentations).
9. Click Next, then mark the text fragments "90 day", "Federal Health.", "software development,", "team training," and "stakeholder presentations." as inputs inside the prompt.
10. Click Next twice, click Preview, click Create App.
11. Verify the second app's name can be fetched and is not blank.

### `BookmarkCodeAppTests.java`

`src/test/java/aicore/unit/app/codeApp/BookmarkCodeAppTests.java`

Class setup: @BeforeEach logs in as native admin and creates a code app "Code app `<timestamp>`" (App Library > Create New App > "Develop in code", description "Created by automation script", tag "MCP", Create) and verifies the app name is shown. @AfterEach deletes the app and logs out.

<a id="t-bookmarkcodeapptests-testbookmarkcodeapp"></a>

#### Code app bookmark: bookmark / unbookmark from the App Library (Bookmarked tab), then bookmark from the app's page with its toast

- **Location:** `BookmarkCodeAppTests#testBookmarkCodeApp`
- **Tags:** none
- **Needs:** none beyond a running AI Core instance + native admin login
- **Summary:** Verifies a code app can be bookmarked and unbookmarked from the App Library card (and shows up under / disappears from the Bookmarked tab), and that bookmarking from the app's own page shows the "Project bookmarked" toast.

**Steps**

1. (setup) Create the code app.
2. Verify the Files tab is open by default on the app page.
3. Open Main menu > App Library, search for the app, click its bookmark icon.
4. Verify the app card now reports as bookmarked.
5. Open the "Bookmarked" tab and verify the app is listed there.
6. Click Unbookmark on the app; verify it is no longer bookmarked and no longer in the Bookmarked section.
7. Return to the "My Apps" tab, search the app again and open its card.
8. Click the bookmark icon on the app's own page.
9. Verify the toast reads "Project bookmarked".

### `CodeAppFilesTests.java`

`src/test/java/aicore/unit/app/codeApp/CodeAppFilesTests.java`

Class setup: @BeforeEach logs in as native admin and creates a code app via TemplateCreationUtils.createCodeApp (App Library > Create New App > "Develop in code", name "Code app `<timestamp>`", tag "MCP"). @AfterEach deletes the app and logs out.

<a id="t-codeappfilestests-testcodeappfilessection"></a>

#### Code app Files section: refresh option, new file, upload and publish (shared URL opens the app), unzip and edit the portal (shared URL shows the change), directory with sub-folder and sub-file

- **Location:** `CodeAppFilesTests#testCodeAppFilesSection`
- **Tags:** none
- **Locks:** Playground/mcp.zip (TestResources.MCP_ZIP)
- **Needs:** uploaded test data file src/test/resources/data/Playground/mcp.zip, native admin login, a second browser tab for the shared-URL check
- **Summary:** One code app is taken through every Files-section feature: Refresh, New File with content, uploading mcp.zip, publishing and opening the app via its share link, unzipping and editing portals/index.html then re-publishing and checking the change on the shared URL, and creating a directory with a sub-folder and sub-file.

**Steps**

1. (setup) Create the code app.
2. Click the Files upload icon; verify the "Refresh files" option is visible and clickable.
3. Click Create (+) > New File, enter name "TestFile", Create; verify the file is listed.
4. Select TestFile, type "dummydata" in the editor and save.
5. Create (+) > Upload Files, select mcp.zip, verify it is selected, click Upload; verify the "mcp.zip" entry appears in Files.
6. Click Publish; verify toast "Successfully published".
7. Click the share-app link, click Copy; verify toast "Copied the link".
8. Open a new tab, paste the URL; verify the app is visible there; return to the main tab.
9. Delete the app's default portals asset through the SEMOSS pixel API (DeleteAsset on version/assets/ portals) so the zip's portals folder does not clash.
10. Click Refresh, open the three-dot menu on mcp.zip, choose Unzip; verify a "py" folder appears.
11. Open folder "portals", open index.html, change its title to "Get New Stock Updated", save.
12. Publish again (toast "Successfully published"), copy the share link (toast "Copied the link"), open it in a new tab and verify the title "Get New Stock Updated" is visible; return to the main tab.
13. Create (+) > New Directory, name "TestFolder", Create; verify the folder is listed and select it.
14. From TestFolder's three-dot menu choose New Folder, name "SubFolder", Create; verify it is under TestFolder.
15. From TestFolder's three-dot menu choose New File, name "SubFile", Create; verify it is under TestFolder.

### `CodeAppSettingsTests.java`

`src/test/java/aicore/unit/app/codeApp/CodeAppSettingsTests.java`

Class setup: @BeforeEach logs in as the second admin user (loginAdmin, not the native admin) and creates a code app via TemplateCreationUtils.createCodeApp. @AfterEach deletes the app (if still present) and logs out.

<a id="t-codeappsettingstests-testcodeappsettings"></a>

#### Code app settings: MCP tab sections and copy buttons, Access Control members and visibility toggles, publish portal / compile reactors / update app, then delete the app

- **Location:** `CodeAppSettingsTests#testCodeAppSettings`
- **Tags:** none
- **Needs:** admin login (the "ADMIN" user, not the native one), uploaded file dummy-pdf.pdf for the Update App picker (resolved by the app settings util), clipboard access for the copy buttons
- **Summary:** One code app is taken through its project Settings: the MCP usage tab (all 8 snippet sections and their copy buttons), Access Control (Editor and Read members, private/public and discoverable/undiscoverable toggles with toasts), Portal publish, Reactors compile+deploy, the Update App file picker, and finally app deletion from the Dangerous section.

**Steps**

1. (setup) Log in as admin and create the code app.
2. Open Settings, then the MCP tab; verify the "Available Tools" section is visible.
3. For each of the 8 sections (VS Code (MCP Integration); Claude Desktop (MCP Server Connection); Claude with custom backend and MCP (Best for AI Tooling); OpenAI Codex / CLI Tools (MCP Connection); Terminal Command (npx mcp-remote); cURL Command (Manual MCP JSON-RPC Request); JavaScript (Node.js — fetch / axios); Python (requests)): verify it is visible, click its copy button and verify it shows "Copied".
4. Open the Access Control tab; verify "Access Settings" and "Pending Requests" sections are visible.
5. Add a member with role Editor then remove it; add a member with role Read then remove it.
6. Toggle Private: verify toast matches "Successfully made .\* public"; toggle again: ".\* private".
7. Toggle Discoverable: verify toast ".\* discoverable"; toggle again: ".\* undiscoverable".
8. Open Settings > Portal section; verify the Portal card, click Publish Portal (must be enabled); verify toast "Published the portal".
9. Open the Reactors section; verify the card; click Compile and Deploy; verify toast "Compiled and deployed the reactors to every server".
10. Open the Import/Export section; verify the "Update App" card; select file dummy-pdf.pdf; verify the Update button becomes enabled.
11. Open the Dangerous section; verify the "Delete App" card; delete the app; verify deletion succeeded without a permission error.

### `AppLandingPage.java`

`src/test/java/aicore/unit/app/DragAndDrop/AppLandingPage/AppLandingPage.java`

Class setup: @BeforeEach logs in as native admin, creates a Drag-and-Drop app ("Test app `<timestamp>`", description "Created by automation script", tags "Test1, Test2"), verifies its name shows, opens Main menu > App Library and switches the card view to "Grid view". @AfterEach deletes the app and the clone (if a failure left one) and logs out.

<a id="t-applandingpage-applandingpage-test"></a>

#### App Library landing page: app card details, copy app id and search by it, clone the app, discoverable app listed for another user

- **Location:** `AppLandingPage#AppLandingPage_test`
- **Tags:** none
- **Needs:** native admin login AND an editor-role second user (loginEditor), clipboard access for Copy ID
- **Summary:** Verifies the App Library page for one Drag-and-Drop app: card contents, search by name and by copied app id, cloning, and that making the app discoverable lets another user find it under "Discoverable Apps".

**Steps**

1. (setup) Create the Drag and Drop app, open App Library in Grid view.
2. Search for the app by name; verify it is displayed and listed under All Apps.
3. Verify its card shows App Name (+timestamp), description "Created by automation script", an Open button, an Info button, a More (vertical dots) icon and a Bookmark icon.
4. Reopen App Library, search the app, switch to "List view", click Copy ID; verify the toast "Copied to clipboard".
5. Reopen App Library, search by the copied id; verify the app is displayed.
6. Reopen App Library in Grid view, search the app, open its More menu > Clone, enter a cloned name and description "cloned app", click Clone.
7. Reopen App Library, search for the clone; verify it is displayed; delete the clone.
8. Reopen App Library, search the original app, click Info > Access Control, toggle the app to discoverable.
9. Log out, log in as the editor user, open App Library > Discoverable Apps, search the app; verify it is listed there.
10. Log out and log back in as the native admin, open App Library.

### `BlocksPageContentValidation.java`

`src/test/java/aicore/unit/app/DragAndDrop/blocks/BlocksPageContentValidation.java`

Class setup: @BeforeEach logs in as native admin. @AfterEach deletes the app and logs out. (The app is created inside the test.)

<a id="t-blockspagecontentvalidation-blockspagecontentvalidation-test"></a>

#### Blocks panel: title, search bar, sections and Layout blocks, then the block filter for each section

- **Location:** `BlocksPageContentValidation#BlocksPageContentValidation_test`
- **Tags:** none
- **Needs:** none beyond a running AI Core instance + native admin login
- **Summary:** Verifies the Blocks panel of the UI Builder: panel title, search bar, System/Community Blocks sections, the Layout block list, and that each block filter option shows matching blocks.

**Steps**

1. Create a Drag and Drop app (App Library > Create New App > "Drag and Drop"); verify its name.
2. Verify the page-1 canvas, welcome text box and text "Welcome to the UI Builder! Drag and drop blocks to use in your app."
3. Click Blocks, then Block Settings; verify the panel title is "Blocks" and the search bar is present.
4. Verify "System Blocks" and "Community Blocks" sections are visible.
5. Verify the Layout section lists Accordion, Container, Flip Card, Form, Iterator, Modal, Popover, Sidebar-Menu and Tab.
6. Reopen Blocks > Block Settings. For each filter in Data Charts, Element, Input, Layout, Text, Miscellaneous: open the Filter, pick the option, Apply, verify blocks for that filter are visible, then open the filter and Clear All.

### `BlocksTests.java`

`src/test/java/aicore/unit/app/DragAndDrop/BlocksTests.java`

Class setup: @BeforeEach logs in as the second admin user (loginAdmin). @AfterEach deletes every app created during the test and logs out. Each block check creates its own new Drag and Drop app and opens it in edit mode with the Blocks panel showing (verifies the welcome text first).

<a id="t-blockstests-testdraganddropblocks"></a>

#### TC01-TC03_Drag and Drop blocks: Text section blocks (h1-h6, Text, Markdown, Link) with styling and destination, a Heading 1 block, a Logs block

- **Location:** `BlocksTests#testDragAndDropBlocks`
- **Tags:** none
- **Needs:** admin login (second admin user), internet access for the Link block's destination https://playwright.dev/, Python runtime in the notebook (Logs block runs print("Hello word"))
- **Summary:** Drags a series of text blocks onto the canvas, each in a brand-new app, sets their text and appearance and verifies the rendered result. Also checks a Heading 1 default text, a Logs block fed by a notebook query, and that a Link block navigates to its destination. Checks run in sequence through Steps.run; the first failure ends the test.

**Steps**

Per check: create a new Drag and Drop app, verify welcome text, open App Library > the app > Edit, open Block Settings and the Blocks panel, then:

1. Text-section blocks, one app each (block / text / styles / font / colour / alignment): Text (h1) "Heading 1 block", Italic+Underlined, Times New Roman, #ff6666, Center; Text (h2) "Heading 2 block", Italic+Underlined, Arial, #ff9900, Left; Text (h3) "Heading 3 block", Italic+Underlined, Roboto, #ffcc00, Right; Text (h4) "Heading 4 block", Italic+Underlined, Times New Roman, #ff5733, Justify; Text (h5) "Heading 5 block", Italic+Underlined, Helvetica, #ff007f, Center; Text (h6) "Heading 6 block", Italic+Underlined, Georgia, #ff5733, Center; Text "Text block", Bold+Italic+Underlined, Arial, #ffcc00, Right; Markdown "\*\*Markdown\*\* block", Bold+Italic, Times New Roman, #ffcc00, Left. For each: hover the block and drop it on the canvas, click it, open Block Settings, enter the text (Markdown field for Markdown), open the Appearance tab, choose styles, font, text colour, text alignment, Save App. Verify the rendered text (markdown asterisks stripped), applied styles list, computed font, colour rgb(...) and text-align.
2. Heading 1 check: drop "Text (h1)" and verify default text "Hello world".
3. Logs block check: open Notebooks, create a new notebook, query name "Test query", submit, enter code print("Hello word"), run the cell and verify output "Hello word"; go to Blocks, select page-1, drop the "Logs" block, open its settings, choose query "Test query", Save App, verify the Logs block shows "Hello word".
4. Link block (last): drop "Link", destination https://playwright.dev/, text "Test App Link", Bold+ Italic, Times New Roman, #ff5733, Center; Save; verify text/style/font/colour/alignment; click the link, verify the destination URL is https://playwright.dev/, navigate back.

### `CreateAppUsingDragAndDropCharts.java`

`src/test/java/aicore/unit/app/DragAndDrop/charts/CreateAppUsingDragAndDropCharts.java`

Class setup: @BeforeEach logs in as native admin, creates a Drag-and-Drop app and verifies its name. @AfterEach deletes the app, deletes the uploaded TestDatabase catalog (if any) and logs out.

<a id="t-createappusingdraganddropcharts-draganddropdatacharts-test"></a>

#### DragAndDropDataCharts_test (parameterized over 8 chart types)

- **Location:** `CreateAppUsingDragAndDropCharts#DragAndDropDataCharts_test`
- **Tags:** none
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** uploaded test data file src/test/resources/data/Database/TestDatabase.zip (used as the data source), native admin login
- **Summary:** For each chart block, uploads the test database, imports its table into a notebook frame, drags columns onto the chart's fields and verifies the chart renders the expected ECharts option, then duplicates and deletes a copy of the chart. Parameters (block / columns dragged / fields): Scatter Plot: Age, BloodPressure, BMI, Glucose -> Select Label, X Axis, Y Axis, Tooltip Line Chart: Age, BloodPressure, BMI -> Select X Axis, Y Axis, Tooltip Bar Chart: Age, BloodPressure -> Select X Axis, Y Axis Bar Chart - Stacked: Age, BMI, Glucose, Insulin -> X Axis, Y Axis, Category, Tooltip Pie Chart: Age, BloodPressure -> Select Label, Select Value Gantt Chart: Task_Name, Start_Date, End_Date, Task_Group, Milestone, Tooltip -> Task, Start Date, End Date, Task Group, MileStone, Tooltip Dendrogram Chart: Age, BloodPressure -> Select Dimensions, Select Facet World Map Chart: DIABETES_UNIQUE_ROW_ID, Age, BMI, SkinThickness, Tooltip -> Label, Latitude, Longitude, Size, Tooltip

**Steps**

1. (setup) Create the Drag and Drop app.
2. Upload TestDatabase.zip as a database (via API) and open its catalog page; verify the title "TestDatabase"; open its Metadata tab.
3. Go home, Main menu > App Library, search and open the app, click Edit, open Blocks.
4. Open Notebooks > create new notebook, query name "Test", Submit.
5. Hover the notebook hidden options > Import Data > Query Builder, pick database "TestDatabase"; verify the field list shows all 16 columns (Age ... Tooltip).
6. Select all columns, click Import, delete the first cell, set data limit 20, run the cell, read the frame id (must be non-blank).
7. Open Blocks, select page-1, hover and drop the chart block, open Block Settings > Data tab, choose the frame.
8. Drag each listed column onto its field; verify each lands in the right field.
9. Close Blocks and verify the chart's rendered ECharts option (series type e.g. scatter/line/bar/pie/ custom/tree, axis names, geo map "world" for World Map, etc.).
10. Click the chart, click Duplicate; verify an extra chart appears; click Delete; verify it is removed.
11. Save the app.

<a id="t-createappusingdraganddropcharts-draganddropdatamermaidchart-test"></a>

#### Mermaid chart renders the graph definition

- **Location:** `CreateAppUsingDragAndDropCharts#DragAndDropDataMermaidChart_test`
- **Tags:** none
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP) (declared but no database is uploaded)
- **Needs:** none beyond a running AI Core instance + native admin login
- **Summary:** Verifies the Mermaid Chart block draws an SVG diagram containing the nodes of the graph text entered in its settings.

**Steps**

1. (setup) Create the Drag and Drop app.
2. Go home, App Library, search and open the app, click Edit, open Blocks.
3. Hover and drop the "Mermaid Chart" block, click it, open Block Settings.
4. Enter the graph definition "A-->D" and Save App.
5. Close the Blocks panel; verify the rendered SVG diagram contains the text "A" and "D".

### `CreateDragAndDropAreaChart.java`

`src/test/java/aicore/unit/app/DragAndDrop/charts/CreateDragAndDropAreaChart.java`

Class setup: @BeforeEach logs in as native admin, creates a Drag-and-Drop app, verifies the app name and the welcome text ("Welcome to the UI Builder! ..."), opens the Blocks panel. @AfterEach deletes the app, logs out.

<a id="t-createdraganddropareachart-draganddropdataareachartdeleteicon-test"></a>

#### Area chart delete icon

- **Location:** `CreateDragAndDropAreaChart#DragAndDropDataAreaChartDeleteIcon_test`
- **Tags:** none
- **Needs:** none beyond a running AI Core instance + native admin login
- **Summary:** Verifies an Area Chart dropped on the canvas shows a delete icon and that clicking it removes the chart.

**Steps**

1. (setup) Create the Drag and Drop app and open Blocks.
2. Hover and drop the "Area Chart" block and click it.
3. Verify the Delete icon is visible.
4. Record the current chart count, click Delete.
5. Verify the chart count dropped (Area Chart removed).

### `CreateDragAndDropBarChart.java`

`src/test/java/aicore/unit/app/DragAndDrop/charts/CreateDragAndDropBarChart.java`

Class setup: @BeforeEach logs in as native admin, creates a Drag-and-Drop app, verifies welcome text, uploads TestDatabase.zip as a database (via API) and verifies its catalog title, goes to App Library, opens the app in Edit, opens Notebooks > new notebook "Test", Import Data > Query Builder > database "TestDatabase", verifies all 16 columns are listed, selects all columns, imports, deletes the first cell, limits data to 20 rows, runs the cell, grabs the frame id, selects page-1 and opens Blocks. @AfterEach deletes the app and the uploaded database and logs out.

<a id="t-createdraganddropbarchart-draganddropdatabarchart-test"></a>

#### Bar chart data binding and every chart tool setting

- **Location:** `CreateDragAndDropBarChart#DragAndDropDataBarChart_test`
- **Tags:** none
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** uploaded test data file src/test/resources/data/Database/TestDatabase.zip, native admin login
- **Summary:** Drops a Bar Chart, binds it to the imported frame, and verifies the chart's rendered ECharts option after each Tools-tab setting: conditional, colour palette, X/Y axis editing, value labels, bar style, chart title, resizing and legend.

**Steps**

1. (setup) Described above; Blocks panel open.
2. Drop the "Bar Chart" block, open Block Settings > Data tab, select the frame.
3. Drag column Age to "Select X Axis" and Glucose to "Select Y Axis"; verify the chart is a bar series named Glucose with a category x-axis.
4. Tool tab > Conditional: apply false then true; verify the chart is hidden then visible.
5. Tool tab > Color Palette: add a colour and change a colour; verify colours #d30d11 and #0d14d3.
6. Click the chart; Tool tab > Edit X Axis: show title "Bar chart", title font 12, gap 25, labels on, label font 12, rotate 36, ticks on, zoom on; verify the xAxis option and zoom is shown for the x axis.
7. Same for Y Axis (Edit Y Axis); verify yAxis option and y-axis zoom.
8. Tool > Value Label: turn on, position top, rotate 90, align center, font serif, size 8, weight bold, colour black; verify series label option.
9. Tool > Bar Style: width 13, colour blue; verify barWidth and colour.
10. Tool > Chart Title: show, "Bar Graph", left, size 14, bold, Calibri, black; verify title option.
11. Tool > Resizing: height 250, width 350; verify chart size 350x250.
12. Turn on the Legend toggle; verify legend.show is true.

### `DragAndDropDataGrid.java`

`src/test/java/aicore/unit/app/DragAndDrop/charts/DragAndDropDataGrid.java`

Class setup: @BeforeEach logs in as native admin, uploads TestDatabase.zip as a database (via API) and verifies its catalog title, opens its Metadata tab, creates a Drag-and-Drop app, verifies welcome text, opens Blocks > Notebooks > new notebook "Test" > Import Data > Query Builder > database "TestDatabase", verifies the 16 columns are listed, selects all, imports, deletes the first cell, runs the cell and reads the frame id. @AfterEach deletes the app and the uploaded database and logs out.

<a id="t-draganddropdatagrid-validatedatagridpagination-test"></a>

#### Data Grid on a notebook frame: columns, pagination and removing a column

- **Location:** `DragAndDropDataGrid#validateDataGridPagination_test`
- **Tags:** none
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** uploaded test data file src/test/resources/data/Database/TestDatabase.zip, native admin login
- **Summary:** Verifies a Data Grid block bound to the imported notebook frame lists all of the table's columns, paginates correctly for each rows-per-page option, and lets a column be removed.

**Steps**

1. (setup) Described above (database imported into a notebook frame).
2. Select page-1, open Blocks, drop the "Data Grid" block, click it, open Block Settings > Data tab, select the frame and click Sync Changes to load columns.
3. Verify the grid's columns are Age, BloodPressure, BMI, DIABETES_UNIQUE_ROW_ID, DiabetesPedigreeFunction, End_Date, Glucose, Insulin, Milestone, Outcome, Pregnancies, SkinThickness, Start_Date, Task_Group, Task_Name, Tooltip.
4. Validate pagination for rows-per-page options 10, 50 and 100.
5. Go back to the Data tab, remove the "Age" column from the grid.
6. Verify "Age" is no longer among the grid's columns.

### `DragAndDropAppSettingsTests.java`

`src/test/java/aicore/unit/app/DragAndDrop/DragAndDropAppSettingsTests.java`

Class setup: @BeforeEach logs in as the second admin user (loginAdmin), creates a Drag-and-Drop app, verifies the welcome text, and clicks the Block Settings option. @AfterEach deletes the app and logs out.

<a id="t-draganddropappsettingstests-testdraganddropappsettings"></a>

#### TC01-TC04_Drag and drop app settings: MCP tab sections and copy buttons, Access Control members and visibility toggles, publish portal / compile reactors / update app, Delete App section

- **Location:** `DragAndDropAppSettingsTests#testDragAndDropAppSettings`
- **Tags:** none
- **Needs:** admin login (second admin user), uploaded file dummy-pdf.pdf (test data dir) for the Update App picker, clipboard access for the copy buttons
- **Summary:** One Drag-and-Drop app is taken through its project Settings: MCP usage tab with all 8 snippet sections and copy buttons, Access Control members and visibility toggles, publishing the portal, compiling reactors, the Update App picker, and the visibility of the Delete App section (the app is not deleted by the test; teardown does it).

**Steps**

1. (setup) Create the app and open Block Settings.
2. Open Settings > MCP tab; verify "Available Tools" is visible.
3. For each of the 8 sections (VS Code; Claude Desktop; Claude with custom backend and MCP; OpenAI Codex / CLI Tools; Terminal Command (npx mcp-remote); cURL Command; JavaScript (Node.js — fetch / axios); Python (requests)): verify visible, click copy, verify "Copied".
4. Open Access Control; verify "Access Settings" and "Pending Requests"; add then remove an Editor member and a Read member.
5. Toggle Private twice (toasts ".\* public" then ".\* private") and Discoverable twice (".\* discoverable" then ".\* undiscoverable").
6. Open Settings > Portal section; click Publish Portal; verify toast "Published the portal".
7. Open Reactors section; click Compile and Deploy; verify toast "Compiled and deployed the reactors to every server".
8. Open Import/Export section; verify "Update App" card; select dummy-pdf.pdf; verify the Update button is enabled.
9. Open the Dangerous section; verify the "Delete App" card is visible.

### `CreateAndValidateLayers.java`

`src/test/java/aicore/unit/app/DragAndDrop/layers/CreateAndValidateLayers.java`

Class setup: @BeforeEach logs in as native admin, creates a Drag-and-Drop app and verifies its name. @AfterEach deletes both apps and logs out.

<a id="t-createandvalidatelayers-layers-test"></a>

#### Layers: reorder layers (above / inside / outside), create and switch between pages, then duplicate and delete layers in a second app

- **Location:** `CreateAndValidateLayers#Layers_test`
- **Tags:** none
- **Needs:** none beyond a running AI Core instance + native admin login
- **Summary:** Verifies the UI Builder's Layers panel: reordering layers by drag, adding and switching between pages, and duplicating and deleting a layer.

**Steps**

1. Open Blocks; drop "Scatter Plot", "Logs" and "Link" blocks on the canvas.
2. Open the Layers tab in the left panel.
3. Move layer "E-chart" above "Link"; verify. Move "Link" inside "Container"; verify. Move "Text" outside "Container"; verify. Save App.
4. Open Layers; verify page "/page-1" exists; click Add New Page and verify "/page-2"; again for "/page-3".
5. Select page-1, page-2, page-3 in turn and verify the user is on each page.
6. Create a second Drag and Drop app; open Blocks, drop "Scatter Plot", open Layers, count layers.
7. Duplicate layer "E-chart"; verify the layer count rose by 1.
8. Delete the "Container" layer; verify it is gone; Save App.

### `NotebookDataFiltersTests.java`

`src/test/java/aicore/unit/app/DragAndDrop/notebook/NotebookDataFiltersTests.java`

Class setup: @BeforeEach logs in as the second admin user (loginAdmin), goes home, uploads TestDatabase.zip as a database (via API), opens its Metadata tab, creates a Drag-and-Drop app, soft-checks the welcome text, closes Block Settings, opens Notebooks > new notebook "Test" > Import Data > Query Builder > database "TestDatabase", checks the 16 columns, selects all, imports, deletes the first cell, sets the cell type to Python, data limit 20, runs, records the frame id, and checks: header names, 20 rows, DIABETES_UNIQUE_ROW_ID unique, JSON output frame id and "PY"; saves the app. @AfterEach deletes the app, deletes the TestDatabase catalog, logs out, then reports soft-assertion failures. Shared helper for all 6 tests: open notebook "Test", hover the Query Builder cell's hidden options, click Data Filters, pick the filter type from the dropdown and select the frame.

<a id="t-notebookdatafilterstests-testverifyunfilterdataintheapp"></a>

#### TC01_Verify Unfilter Data in the app

- **Location:** `NotebookDataFiltersTests#testVerifyUnfilterDataInTheApp`
- **Tags:** none
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** uploaded TestDatabase.zip, Python runtime (frame is a Python/PY frame), admin login (second admin)
- **Summary:** Verifies the "Unfilter Data" operation returns the full 20-row, 16-column frame.

**Steps**

1. (setup) Import TestDatabase into a notebook frame (see class setup).
2. Open notebook "Test", Data Filters > "Unfilter Data", select the frame.
3. Delete the first cell, run the cell.
4. Verify the output headers are the 16 TestDatabase columns, 20 rows, and DIABETES_UNIQUE_ROW_ID is unique.

<a id="t-notebookdatafilterstests-testverifyfilterdataintheapp"></a>

#### TC02_Verify filter Data in the app

- **Location:** `NotebookDataFiltersTests#testVerifyFilterDataInTheApp`
- **Tags:** none
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** uploaded TestDatabase.zip, Python runtime, admin login (second admin)
- **Summary:** Verifies a single "Filter Data" rule (Age equals 30) filters the notebook output.

**Steps**

1. (setup) Import TestDatabase into a notebook frame.
2. Open notebook "Test", Data Filters > "Filter Data", select the frame.
3. Click Add Rule, choose column Age, enter value 30.
4. Delete the first cell and run the cell.
5. Verify every output row has Age = 30.

<a id="t-notebookdatafilterstests-testverifyfilterdatawithandoperator"></a>

#### TC03_Verify filter Data in the app with AND operator

- **Location:** `NotebookDataFiltersTests#testVerifyFilterDataWithAndOperator`
- **Tags:** none
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** uploaded TestDatabase.zip, Python runtime, admin login (second admin)
- **Summary:** Verifies two rules combined with the default AND operator.

**Steps**

1. (setup) Import TestDatabase into a notebook frame.
2. Open Data Filters > "Filter Data", select the frame.
3. Add rule Age = 30.
4. Add a second rule (Add Rule; default operator AND): BloodPressure = 92.
5. Delete the first cell, run the cell.
6. Verify the output matches Age=30 AND BloodPressure=92.

<a id="t-notebookdatafilterstests-testverifyfilterdatawithoroperator"></a>

#### TC04_Verify filter data with OR operator

- **Location:** `NotebookDataFiltersTests#testVerifyFilterDataWithOrOperator`
- **Tags:** none
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** uploaded TestDatabase.zip, Python runtime, admin login (second admin)
- **Summary:** Verifies two rules combined with the OR operator.

**Steps**

1. (setup) Import TestDatabase into a notebook frame.
2. Open Data Filters > "Filter Data", select the frame.
3. Add rule Age = 30.
4. Add a second rule, confirm the default operator is AND, change it to OR, BloodPressure = 92.
5. Delete the first cell, run the cell.
6. Verify the output matches Age=30 OR BloodPressure=92.

<a id="t-notebookdatafilterstests-testverifynestedrulefilterdatawithandoperator"></a>

#### TC05_Verify Nested Rule filter data with AND operator

- **Location:** `NotebookDataFiltersTests#testVerifyNestedRuleFilterDataWithAndOperator`
- **Tags:** none
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** uploaded TestDatabase.zip, Python runtime, admin login (second admin)
- **Summary:** Verifies a nested rule group combined with AND.

**Steps**

1. (setup) Import TestDatabase into a notebook frame.
2. Open Data Filters > "Filter Data", select the frame.
3. Add rule Age = 30.
4. Click Add Nested Rule: BloodPressure = 92 (default AND, operator Equals).
5. Click Add Rule (inside the group): BMI = 37.6.
6. Delete the first cell, run the cell.
7. Verify output rows match Age=30, BloodPressure=92, BMI=37.6 with AND.

<a id="t-notebookdatafilterstests-testverifynestedrulewithinnestedrulefilterdata"></a>

#### TC06_Verify Nested Rule within Nested rule filter data

- **Location:** `NotebookDataFiltersTests#testVerifyNestedRuleWithinNestedRuleFilterData`
- **Tags:** none
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** uploaded TestDatabase.zip, Python runtime, admin login (second admin)
- **Summary:** Verifies a nested group inside another nested group.

**Steps**

1. (setup) Import TestDatabase into a notebook frame.
2. Open Data Filters > "Filter Data", select the frame.
3. Add rule Age = 30.
4. Add Nested Rule: BloodPressure = 92; Add Nested Rule again: BMI = 37.6.
5. Add Rule: Glucose = 110.
6. Delete the first cell, run the cell.
7. Verify output rows match Age=30, BloodPressure=92, BMI=37.6, Glucose=110 with AND.

### `NotebookDBOperationsTests.java`

`src/test/java/aicore/unit/app/DragAndDrop/notebook/NotebookDBOperationsTests.java`

Class setup: @BeforeEach logs in as the second admin user (loginAdmin), goes home, uploads TestDatabase.zip as a database (via API), opens its Metadata tab, creates a Drag-and-Drop app, soft-checks the welcome text and closes Block Settings. @AfterEach deletes both apps and the TestDatabase catalog, logs out, then reports soft-assertion failures.

<a id="t-notebookdboperationstests-testnotebookdboperations"></a>

#### TC01_Validate import db query functionality, TC03_Import Data - Edit button

- **Location:** `NotebookDBOperationsTests#testNotebookDbOperations`
- **Tags:** none
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** uploaded TestDatabase.zip, Python runtime (frame type PY), admin login (second admin)
- **Summary:** Two notebook database operations: (TC01) a Custom Query import returns the expected filtered row, and (TC03) after importing a table via Query Builder, editing the imported cell to drop the Age column removes it from the output.

**Steps**

1. (setup) Upload TestDatabase and create the first app.
2. TC01: open App Library, search and open the app, Edit > Blocks > Notebooks.
3. Create new notebook "Test", Submit; hover hidden options > Import Data > "Custom Query"; pick database TestDatabase; delete the first cell.
4. Write the query "SELECT \* FROM DIABETES where Age = 50 AND BloodPressure = 90" and run the cell.
5. Verify output shows AGE = 50 and BLOODPRESSURE = 90.
6. TC03: create a second Drag and Drop app; open it in App Library > Edit > Blocks > Notebooks.
7. Create notebook "Test", Import Data > Query Builder > TestDatabase, select all columns, Import, delete first cell, set type Python, limit 20, run; soft-verify 16 headers, 20 rows, unique DIABETES_UNIQUE_ROW_ID, frame id in JSON output and "PY"; Save App.
8. Click the Edit button on the imported-data cell, uncheck column Age, click Update Cell, run the cell.
9. Verify the output headers are the 15 columns without Age.

### `NotebookScriptingTests.java`

`src/test/java/aicore/unit/app/DragAndDrop/notebook/NotebookScriptingTests.java`

Class setup: @BeforeEach logs in as the second admin user (loginAdmin) and creates a Drag-and-Drop app. @AfterEach deletes that app and any extra apps created by the test, then logs out. Helper "open editor": Home > Main menu > App Library, search and open the app, click Edit, close Block Settings, verify page-1, welcome text box and welcome text.

<a id="t-notebookscriptingtests-testnotebookscriptingandoperations"></a>

#### TC01_Pixel Output in Notebook, TC02_Python Output in Notebook, Verify creation, duplication, search and deletion of new Notebook

- **Location:** `NotebookScriptingTests#testNotebookScriptingAndOperations`
- **Tags:** none
- **Needs:** Python runtime (notebook default language and the "1+1" cell), admin login (second admin)
- **Summary:** Three notebook checks run in sequence (first failure ends the test): a Pixel-language cell executes HelloWorld();, a Python cell evaluates 1+1 to 2, and a notebook can be created, duplicated, searched for and deleted. The Python and notebook-operation checks each use a new app.

**Steps**

1. TC01 Pixel output (in the app from setup): open editor, Notebooks > create new notebook "Test query", Submit; verify Python is the default language; change the language to Pixel; hover hidden options, click the cell, delete the first cell; enter code HelloWorld(); and click Run All; verify the Pixel output shows "HelloWorld();".
2. TC02 Python output: create another Drag and Drop app, open the editor, Notebooks > new notebook "Test query"; verify Python is default; delete the first cell, enter 1+1, Run All; verify Python output "2".
3. Notebook operations: create a third Drag and Drop app, open the editor, Notebooks > new notebook "Test query"; verify it is listed; duplicate it and verify "Test query copy" is listed; search for "Test query copy" and verify; search for "Test query" and delete that notebook.

### `NotebookTransformationTests.java`

`src/test/java/aicore/unit/app/DragAndDrop/notebook/NotebookTransformationTests.java`

Class setup: @BeforeEach logs in as the second admin user (loginAdmin), goes home, uploads TestDatabase.zip as a database (via API) and opens its Metadata tab. @AfterEach deletes all apps created and the TestDatabase catalog, logs out. Helper per transformation: create a new Drag-and-Drop app (soft-check welcome text), close Block Settings, Notebooks > new notebook "Test" > Import Data > "Custom Query", delete first cell, pick database TestDatabase.

<a id="t-notebooktransformationtests-testvalidatenotebooktransformations"></a>

#### TC01-TC03_Validate notebook transformations: Timestamp, Date Difference using UI fields, Uppercase

- **Location:** `NotebookTransformationTests#testValidateNotebookTransformations`
- **Tags:** none
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** uploaded TestDatabase.zip, admin login (second admin)
- **Summary:** Runs three notebook Transformation cells on custom-query frames (Timestamp, Date Difference, Uppercase), each in a new app, and verifies the resulting columns and values.

**Steps**

1. Timestamp: new app + Custom Query notebook; query "SELECT BMI FROM DIABETES LIMIT 20", run, read the frame id; hover hidden options > Transformation > "Timestamp"; select the frame; column name "BMI_IncludeTime", tick Include Time, Run All; untick Include Time, column name "BMI_ExcludeTime", Run All; verify headers are BMI, BMI_ExcludeTime and all BMI_ExcludeTime values are today's date at 00:00:00.
2. Date Difference: new app; query "SELECT START_DATE, END_DATE FROM DIABETES LIMIT 20", run; Transformation > "Date Difference"; select frame; choose Start Date Column START_DATE and End Date Column END_DATE; column name "DATE_DIFF_DAYS"; Run All; verify headers DATE_DIFF_DAYS, END_DATE, START_DATE and all DATE_DIFF_DAYS values are >= 0.
3. Uppercase: new app; query "SELECT TASK_GROUP FROM DIABETES LIMIT 20", run; Transformation > "Uppercase"; select frame; choose column TASK_GROUP; Run All; verify header TASK_GROUP and every value is upper case.

### `Appfilter.java`

`src/test/java/aicore/unit/app/DragAndDrop/permissions/Appfilter.java`

Class setup: @BeforeEach logs in as native admin. @AfterEach deletes every app created by the test and logs out.

<a id="t-appfilter-validatesortandviewfilters-test"></a>

#### App Library sorting and views: ascending / descending, date last edited, list / grid view

- **Location:** `Appfilter#validateSortAndViewFilters_test`
- **Tags:** none
- **Needs:** none beyond a running AI Core instance + native admin login
- **Summary:** Verifies the App Library's sort (ascending / descending name, Date Last Edited) and view (List / Grid) controls using three freshly created apps.

**Steps**

1. Create one Drag and Drop app named "Descending filter test App `<timestamp>`" (description "Pagination Test Description", tags "Pagination, Test"); open App Library; create a second such app; open App Library; create a third app ("Test app `<timestamp>`") and verify its name.
2. Open App Library, click the "Ascending" sort; verify names are sorted ascending. Click "Descending"; verify descending.
3. Reopen App Library, choose Sort by "Date Last Edited"; verify apps are ordered by date last edited.
4. Reopen App Library, click "List view" and verify the list view shows apps; click "Grid View" and verify the grid view shows apps.
5. Delete the third app from the library.

### `CreateAppMemberPermissions.java`

`src/test/java/aicore/unit/app/DragAndDrop/permissions/CreateAppMemberPermissions.java`

Class setup: @BeforeEach logs in as native admin, creates a Drag-and-Drop app and verifies its name and welcome text. @AfterEach logs out whatever user is signed in, logs back in as native admin, deletes the app and logs out.

<a id="t-createappmemberpermissions-memberpermissionsondraganddropapp-test"></a>

#### Members of a drag and drop app: an Editor adds and removes a member but cannot change visibility or delete the app; a Read member sees no settings, visibility toggles or delete option

- **Location:** `CreateAppMemberPermissions#MemberPermissionsOnDragAndDropApp_test`
- **Tags:** none
- **Needs:** native admin plus THREE other users: editor (loginEditor), read-only (loginReadOnly) and author (loginAuthor); the member-picker roles "Editor" and "Read" must exist in the test users config
- **Summary:** Verifies role-based permissions on a Drag-and-Drop app: an Editor can manage members but cannot see owner-only toggles or Delete App; a Read member cannot see Settings, visibility toggles or Delete.

**Steps**

1. (setup) Create the app as native admin.
2. As owner open Settings > Access Control, Add Members, add the Editor member; log out.
3. Log in as editor, open App Library, search and open the app, click Edit, open Settings > Access Control.
4. Verify the Private toggle and the Non-Discoverable toggle are not available to the editor.
5. Click Add Members and add the Read user; search the member list for "Viewer" and delete that member.
6. Verify the editor cannot see the Delete App option (Settings > Dangerous); log out.
7. Log in as native admin, open the app in the editor; add the Read member via Access Control; log out.
8. Log in as the read-only user, open the app from App Library; verify the welcome page is visible.
9. Verify the read-only user cannot see the Settings option, the Private toggle, the Non-Discoverable toggle or the Delete Catalog option; log out.
10. Log in as author then log out (no checks), log in as native admin.

### `VerifyAppFilterByTests.java`

`src/test/java/aicore/unit/app/DragAndDrop/VerifyAppFilterByTests.java`

Class setup: @BeforeEach logs in as the second admin user (loginAdmin), creates a Drag-and-Drop app, verifies the welcome text, opens Settings > Edit and sets: name/description "Test app", tags embeddings, Test1, Test2, Test3; domains SAP, AI, Finance; data classifications IP, PHI, PII, Public; data restrictions IP Allowed, PHI Allowed, FOUO Allowed; clicks Submit. @AfterEach deletes the app and logs out.

<a id="t-verifyappfilterbytests-testappvisiblewhileapplyingfiltersinapplibrary"></a>

#### TC01-TC03_Verify the app is visible while applying filters in the app library: all apps, bookmarked apps, and as another user discoverable apps

- **Location:** `VerifyAppFilterByTests#testAppVisibleWhileApplyingFiltersInAppLibrary`
- **Tags:** none
- **Needs:** admin login (second admin) and an editor user (loginEditor) for the discoverable-apps check
- **Summary:** Verifies that an app whose metadata (tags, domains, classifications, restrictions) was set is found when each library filter value is applied, in All Apps, Bookmarked and (as another user) Discoverable Apps views.

**Steps**

1. (setup) Create and describe the app as above.
2. Open Access Control and click Make Discoverable.
3. Open App Library; for each filter category and value (Tag: embeddings, Test1; Domain: SAP, AI; Data Classification: IP, PHI, PII, Public; Data Restrictions: IP Allowed, PHI Allowed, FOUO Allowed): search the filter value, tick it, verify the app is still listed, untick it.
4. Open App Library, search the app, click its bookmark icon, open the Bookmarked tab; repeat the filter loop and verify the app is listed.
5. Log out; log in as editor; open App Library > Discoverable Apps; repeat the filter loop and verify the app is listed. Finally log out and log in as admin again.

### `VerifyCreatedByMeFilterTests.java`

`src/test/java/aicore/unit/app/DragAndDrop/VerifyCreatedByMeFilterTests.java`

Class setup: none besides @AfterEach, which deletes the admin's app, logs out, logs in as editor, deletes the editor's app and logs out.

<a id="t-verifycreatedbymefiltertests-testcreatedbymefilteronapplandingpage"></a>

#### TC01_Validate Created by me filter on app landing page

- **Location:** `VerifyCreatedByMeFilterTests#testCreatedByMeFilterOnAppLandingPage`
- **Tags:** none
- **Needs:** admin login (second admin) and an editor user (loginEditor)
- **Summary:** Verifies the "Created by me" toggle hides apps created by another user that are merely visible (public) to the admin.

**Steps**

1. Log in as admin, create a Drag and Drop app; log out.
2. Log in as editor, create a Drag and Drop app, open Settings > Access Control and make it public; log out.
3. Log in as admin, open Main menu > App Library, search for the editor's app.
4. Verify the editor's app is displayed.
5. Turn on the "Created by me" toggle.
6. Verify the editor's app is no longer displayed.

### `CreateAppUsingUploadZip.java`

`src/test/java/aicore/unit/app/DragAndDropApp/CreateAppUsingUploadZip.java`

Class setup: @BeforeEach logs in as native admin. @AfterEach logs out.

<a id="t-createappusinguploadzip-testexportdatafunctionality"></a>

#### Create App Using Upload Zip

- **Location:** `CreateAppUsingUploadZip#testExportDataFunctionality`
- **Tags:** none
- **Needs:** uploaded test data file src/test/resources/data/App/CreateDiabetesRecordapp.zip, native admin login (note: the method is misnamed "testExportDataFunctionality"; it tests app creation from a ZIP)
- **Summary:** Verifies a Drag-and-Drop app can be created by uploading an exported app ZIP through the Create New App dialog, and that the imported app opens on page-1.

**Steps**

1. Open Main menu > App Library, click Create New App.
2. Click the Upload button in the create dialog and upload App/CreateDiabetesRecordapp.zip.
3. Verify the app editor opens showing page-1 (otherwise "App creation failed").
4. Fetch the app name.
5. Navigate to the app in the library and delete the app "CreateDiabetesRecord".

### `DragAndDropExportTests.java`

`src/test/java/aicore/unit/app/DragAndDropApp/DragAndDropExportTests.java`

Class setup: @BeforeEach logs in as native admin, uploads TestDatabase.zip as a database (via API), opens its Metadata tab, clicks Refresh, Apply, verifies the metadata and Saves (this rebuilds metadata so column names become upper case). Then creates a Drag and Drop app "Test app`<timestamp>`" (App Library > Create New App > "Drag and Drop" > name > Create), fetches the name and verifies page-1. @AfterEach deletes the app and the TestDatabase catalog and logs out.

<a id="t-draganddropexporttests-testexportdatafunctionality"></a>

#### Validate Export Data and Direct Export Data functionality

- **Location:** `DragAndDropExportTests#testExportDataFunctionality`
- **Tags:** none
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** uploaded TestDatabase.zip, Python runtime (frame type Python), browser downloads enabled, native admin login
- **Summary:** Imports the database into a notebook frame, then exports that frame two ways: as a csv export file created in the app, and as a direct tsv download.

**Steps**

1. (setup) Upload TestDatabase, refresh its metadata, create the app.
2. Open Block Settings, Blocks, Notebooks; create notebook "Test", Submit.
3. Hover hidden options > Import Data > Query Builder > database TestDatabase; verify the upper-cased column names (AGE ... TOOLTIP) are listed.
4. Select all columns, Import, delete first cell, set type Python, data limit 20, run; read frame id.
5. Open the Export option; verify the Export Data section is visible.
6. Select the frame, file type "csv", click Create Export; verify the exported csv file is listed in the Notebook section for the frame.
7. Open Export again, select the frame, file type "tsv", turn Direct Export ON, click Export Data.
8. Verify the toast "Exporting data from `<frameId>`...".
9. Verify a tsv file was downloaded and that an exported tsv file is listed in the Notebook section.

### `BICSVAppTests.java`

`src/test/java/aicore/unit/app/system/BICSVAppTests.java`

Class setup: @BeforeEach logs in as native admin, goes home and creates a Drag-and-Drop app "Test app `<timestamp>`" (description "Created by automation script", tags "Test1, Test2"). @AfterEach deletes the app and the CSV-created database and logs out.

<a id="t-bicsvapptests-createdatabaseandinsightfromcsv-test"></a>

#### Create database and insight from CSV (BI app)

- **Location:** `BICSVAppTests#createDatabaseAndInsightFromCSV_test`
- **Tags:** `needsBiApp`
- **Needs:** legacy BI system app deployed, CSV file configured under config key BI_IMPORT_CSV_FILE, native admin login
- **Summary:** In the legacy BI app, imports a database from a CSV file and builds and saves an insight from it into the new project (app). The toast messages are not asserted (commented out as too quick), so the test only passes if no UI step fails.

**Steps**

1. (setup) Create a Drag and Drop app.
2. Open the BI app (Home > Main menu > App Library > system app "BI", close the welcome popup).
3. Click Catalog > Add Database; enter database name "DB created from CSV `<timestamp>`"; upload the CSV file.
4. Click Next, then Import.
5. Read the new database's id (for cleanup).
6. Reopen the BI app, click the App option, search for the database name, click Add All, click Import of selected columns.
7. Hover the database frame, click Visualize Data, click Save in the workspace.
8. Enter insight name "Test Automation `<timestamp>`" and select the project (app) just created.

### `BIExcelAppTests.java`

`src/test/java/aicore/unit/app/system/BIExcelAppTests.java`

Class setup: @BeforeEach logs in as native admin, goes home and creates a Drag-and-Drop app "Test app `<timestamp>`" (tags "Test1, Test2"). @AfterEach deletes the app and the Excel-created database and logs out.

<a id="t-biexcelapptests-createdatabaseandinsightfromexcel-test"></a>

#### Create database and insight from Excel (BI app)

- **Location:** `BIExcelAppTests#createDatabaseAndInsightFromExcel_test`
- **Tags:** `needsBiApp`
- **Needs:** legacy BI system app deployed, Excel file configured under config key BI_IMPORT_EXCEL_FILE, native admin login
- **Summary:** In the legacy BI app, imports a database from an Excel file and builds and saves an insight from it into the new project (app). Toast messages are not asserted.

**Steps**

1. (setup) Create a Drag and Drop app.
2. Open the BI app (system app "BI", close the welcome popup).
3. Click Catalog > Add Database > Excel option; enter database name "DB created from Excel`<timestamp>`"; upload the Excel file.
4. Click Next, then Import.
5. Read the new database's id (for cleanup).
6. Reopen the BI app, click the App option, search for the database, click Add All, Import selected columns.
7. Hover the database frame, click Visualize Data, click Save in the workspace.
8. Enter insight name "Test Automation `<timestamp>`" and select the project (app).

### `TerminalTests.java`

`src/test/java/aicore/unit/app/system/TerminalTests.java`

Class setup: @BeforeEach logs in as native admin, goes home, opens Main menu > App Library, opens the system app "Terminal" and verifies the Terminal page is shown. @AfterEach goes back to the platform home page (the Terminal has no platform sidebar) and logs out.

<a id="t-terminaltests-testpixelandpython"></a>

#### Terminal: run a Pixel command, then switch to Python and run a Python command

- **Location:** `TerminalTests#testPixelAndPython`
- **Tags:** none
- **Needs:** the Terminal system app deployed, Python runtime, native admin login
- **Summary:** Verifies the Terminal system app executes a Pixel command and, after switching language, a Python expression.

**Steps**

1. (setup) Open the Terminal system app.
2. Run the Pixel command "Hello"; read the Pixel output.
3. Verify the output is "Hello".
4. Switch the language to Python; note the transcript row count.
5. Run the Python command "1+1"; read the output of the next row.
6. Verify the output is "2".

<a id="section-2"></a>

## Section 2: src/test/java/aicore/unit/app/template (app template tests) — 64 tests in 14 files

### `AskCSVTemplateTests.java`

`src/test/java/aicore/unit/app/template/AskCSVTemplateTests.java`

Class setup: @BeforeEach: log in as native admin; skip the test (Assumptions) if the 'Ask CSV' template is not in the Template Catalog; go Home and upload Database/TestDatabase.zip as database 'TestDatabase' (DatabaseTestUtils.uploadDatabaseZip), then open its Metadata tab. @AfterEach: delete the test app and any cloned app (App Library), delete the TestDatabase catalog entry, log out.

<a id="t-askcsvtemplatetests-askcsvtemplatecrud-smoke"></a>

#### SMK-APP-TPL-01_[Smoke] Create, edit and delete Ask CSV App - CRUD smoke

- **Location:** `AskCSVTemplateTests#askCSVtemplateCrud_smoke`
- **Tags:** `smoke`
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** a running AI Core instance + admin login; uploaded test data Database/TestDatabase.zip (only a fixture - the app itself never queries it); 'Ask CSV' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Creates an app from the Ask CSV template, edits its title, adds a notebook, saves and reopens it from the App Library to confirm both edits persisted. The app is deleted in teardown.

**Steps**

1. Setup has logged in as admin and uploaded TestDatabase.
2. Home > Template Catalog > select the 'Ask CSV' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'CSV Query'.
4. Click the 'title' block and change the text 'CSV Query' to 'CSV Query - Edited'; click Save.
5. Open Notebooks > Create New Notebook, name it 'Test query', submit, verify it is listed; click Save.
6. Home > main menu > Open App Library, search for the app, click its card.
7. Verify the page title now reads 'CSV Query - Edited'.
8. Click Edit, open the Notebooks panel if closed, verify notebook 'Test query' is listed.

<a id="t-askcsvtemplatetests-askcsvtemplate-test"></a>

#### Ask CSV template: edit blocks and preview

- **Location:** `AskCSVTemplateTests#askCSVtemplate_test`
- **Tags:** none
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** a running AI Core instance + admin login; uploaded test data Database/TestDatabase.zip (only a fixture - the app itself never queries it); 'Ask CSV' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Creates an app from the Ask CSV template, edits its title, question and description blocks, saves and checks the edited title in Preview.

**Steps**

1. Setup has logged in as admin and uploaded TestDatabase.
2. Create the app from the 'Ask CSV' template (Clone with a timestamped name).
3. Verify the page title 'CSV Query'.
4. Click the 'title' block and change 'CSV Query' to 'CSV Query - Edited'.
5. Click the 'question' block and add the text 'What is the total sales?'.
6. Verify the description 'Upload a csv file and ask a question' is shown.
7. Click the 'description' block and change it to 'Upload a csv file and ask a question - Edited'.
8. Verify the Submit button is present; click Save.
9. Open Preview; verify the title 'CSV Query - Edited'; close the preview.

<a id="t-askcsvtemplatetests-askcsvtemplateinvalidcreation-negative"></a>

#### NEG-APP-TPL-01_Reject invalid Ask CSV App creation

- **Location:** `AskCSVTemplateTests#askCSVtemplateInvalidCreation_negative`
- **Tags:** `regression`
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** a running AI Core instance + admin login; uploaded test data Database/TestDatabase.zip (only a fixture - the app itself never queries it); 'Ask CSV' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Verifies the create-app dialog for the template keeps Create disabled while the app name is empty, and that cancelling creates no app.

**Steps**

1. Setup has logged in as admin and uploaded TestDatabase.
2. Home > Template Catalog > select 'Ask CSV' and open the create-app dialog (do not enter a name).
3. Enter the description 'Created by automation script'; verify the Create button is disabled.
4. Type an app name, then clear it; verify Create is disabled again.
5. Type the app name again and click Cancel.
6. Open the App Library and search for the name; verify the app is not listed ('No apps found').

<a id="t-askcsvtemplatetests-askcsvtemplateendtoend-e2e"></a>

#### E2E-APP-TPL-01_Ask CSV: database fixture, build the App, edit it, run it, then delete both

- **Location:** `AskCSVTemplateTests#askCSVtemplateEndToEnd_e2e`
- **Tags:** none
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** a running AI Core instance + admin login; uploaded test data Database/TestDatabase.zip (only a fixture - the app itself never queries it); 'Ask CSV' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Full lifecycle of an app from the Ask CSV template: create, edit title, save, preview, reopen from the App Library and delete (the CSV variant also removes the TestDatabase fixture in teardown).

**Steps**

1. Setup has logged in as admin and uploaded TestDatabase.
2. Home > Template Catalog > select the 'Ask CSV' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'CSV Query'.
4. Change the title block to 'CSV Query - Edited'; click Save.
5. Open Preview; verify title 'CSV Query - Edited' and the Submit button; close the preview.
6. Open the app again from the App Library; verify the title 'CSV Query - Edited'.
7. Delete the app through the App Library and verify it was deleted.

<a id="t-askcsvtemplatetests-askcsvtemplateeditblockstitle-regression"></a>

#### REG-APP-TPL-01-EDIT-BLK-01_[Blocks] Edit the title block and keep it after save and reopen

- **Location:** `AskCSVTemplateTests#askCSVtemplateEditBlocksTitle_regression`
- **Tags:** `regression`
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** a running AI Core instance + admin login; uploaded test data Database/TestDatabase.zip (only a fixture - the app itself never queries it); 'Ask CSV' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Edits the title block, saves and confirms the new title after reopening the app.

**Steps**

1. Setup has logged in as admin and uploaded TestDatabase.
2. Home > Template Catalog > select the 'Ask CSV' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'CSV Query'.
4. Click the 'Blocks' tab of the left panel; verify it is selected.
5. Change the title 'CSV Query' to 'CSV Query - Edited'; click Save.
6. Open the app from the App Library; verify title 'CSV Query - Edited'.

<a id="t-askcsvtemplatetests-askcsvtemplateeditblocksdescription-regression"></a>

#### REG-APP-TPL-01-EDIT-BLK-02_[Blocks] Edit the description block and keep it after save and reopen

- **Location:** `AskCSVTemplateTests#askCSVtemplateEditBlocksDescription_regression`
- **Tags:** `regression`
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** a running AI Core instance + admin login; uploaded test data Database/TestDatabase.zip (only a fixture - the app itself never queries it); 'Ask CSV' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Edits the description block, saves and confirms the new text after reopening.

**Steps**

1. Setup has logged in as admin and uploaded TestDatabase.
2. Home > Template Catalog > select the 'Ask CSV' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'CSV Query'.
4. Verify description 'Upload a csv file and ask a question'.
5. Click the 'description' block and change the text to 'Upload a csv file and ask a question - Edited'; click Save.
6. Open the app from the App Library; verify description 'Upload a csv file and ask a question - Edited'.

<a id="t-askcsvtemplatetests-askcsvtemplateeditblocksquestionpreview-regression"></a>

#### REG-APP-TPL-01-EDIT-BLK-03_[Blocks] Edit the question block and see all blocks in preview

- **Location:** `AskCSVTemplateTests#askCSVtemplateEditBlocksQuestionPreview_regression`
- **Tags:** `regression`
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** a running AI Core instance + admin login; uploaded test data Database/TestDatabase.zip (only a fixture - the app itself never queries it); 'Ask CSV' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Edits the title and question blocks and confirms the title and Submit button show up in Preview.

**Steps**

1. Setup has logged in as admin and uploaded TestDatabase.
2. Home > Template Catalog > select the 'Ask CSV' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'CSV Query'.
4. Change the title to 'CSV Query - Edited'.
5. Click the 'question' block and add the text 'What is the total sales?'.
6. Verify the Submit button; click Save.
7. Open Preview; verify title 'CSV Query - Edited' and the Submit button; close the preview.

<a id="t-askcsvtemplatetests-askcsvtemplateeditlayersaddpage-regression"></a>

#### REG-APP-TPL-01-EDIT-LYR-01_[Layers] Add a page and keep it after save and reopen

- **Location:** `AskCSVTemplateTests#askCSVtemplateEditLayersAddPage_regression`
- **Tags:** `regression`
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** a running AI Core instance + admin login; uploaded test data Database/TestDatabase.zip (only a fixture - the app itself never queries it); 'Ask CSV' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Adds a page in the Layers panel and confirms it persists after save and reopen.

**Steps**

1. Setup has logged in as admin and uploaded TestDatabase.
2. Home > Template Catalog > select the 'Ask CSV' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'CSV Query'.
4. Open the 'Layers' tab and click the Add New Page icon.
5. Verify '/page-2' is listed.
6. Click Save, reopen the app from the App Library and click Edit.
7. Open Layers; verify '/page-2' is still listed.

<a id="t-askcsvtemplatetests-askcsvtemplateeditlayersswitchpage-regression"></a>

#### REG-APP-TPL-01-EDIT-LYR-02_[Layers] Add several pages and switch back to the first page

- **Location:** `AskCSVTemplateTests#askCSVtemplateEditLayersSwitchPage_regression`
- **Tags:** `regression`
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** a running AI Core instance + admin login; uploaded test data Database/TestDatabase.zip (only a fixture - the app itself never queries it); 'Ask CSV' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Adds two pages and switches back to page-1.

**Steps**

1. Setup has logged in as admin and uploaded TestDatabase.
2. Home > Template Catalog > select the 'Ask CSV' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'CSV Query'.
4. Open 'Layers' and click Add New Page twice.
5. Verify '/page-2' and '/page-3' are listed.
6. Click page-1 in the left pane; verify the user is on page-1 and the title block 'CSV Query' shows.

<a id="t-askcsvtemplatetests-askcsvtemplateeditlayersduplicate-regression"></a>

#### REG-APP-TPL-01-EDIT-LYR-03_[Layers] Duplicate a layer

- **Location:** `AskCSVTemplateTests#askCSVtemplateEditLayersDuplicate_regression`
- **Tags:** `regression`
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** a running AI Core instance + admin login; uploaded test data Database/TestDatabase.zip (only a fixture - the app itself never queries it); 'Ask CSV' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Duplicates the 'description' layer and checks the layer count grows by one.

**Steps**

1. Setup has logged in as admin and uploaded TestDatabase.
2. Home > Template Catalog > select the 'Ask CSV' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'CSV Query'.
4. Open 'Layers' and record the layer count.
5. Duplicate the layer 'description'.
6. Verify the count is one higher.

<a id="t-askcsvtemplatetests-askcsvtemplateeditlayersdelete-regression"></a>

#### REG-APP-TPL-01-EDIT-LYR-04_[Layers] Delete a duplicated layer and keep the original

- **Location:** `AskCSVTemplateTests#askCSVtemplateEditLayersDelete_regression`
- **Tags:** `regression`
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** a running AI Core instance + admin login; uploaded test data Database/TestDatabase.zip (only a fixture - the app itself never queries it); 'Ask CSV' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Duplicates a layer then deletes the duplicate 'text--1', checking the count each time.

**Steps**

1. Setup has logged in as admin and uploaded TestDatabase.
2. Home > Template Catalog > select the 'Ask CSV' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'CSV Query'.
4. Open 'Layers' and record the layer count.
5. Duplicate 'description'; verify count +1.
6. Delete the duplicated layer 'text--1'.
7. Verify the count is back to the original.

<a id="t-askcsvtemplatetests-askcsvtemplateeditvariablescreate-regression"></a>

#### REG-APP-TPL-01-EDIT-VAR-01_[Variables] Create a variable and keep it after save and reopen

- **Location:** `AskCSVTemplateTests#askCSVtemplateEditVariablesCreate_regression`
- **Tags:** `regression`
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** a running AI Core instance + admin login; uploaded test data Database/TestDatabase.zip (only a fixture - the app itself never queries it); 'Ask CSV' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Creates a block variable, saves, reopens in edit mode and confirms it is still listed.

**Steps**

1. Setup has logged in as admin and uploaded TestDatabase.
2. Home > Template Catalog > select the 'Ask CSV' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'CSV Query'.
4. Open the Variables panel > Add Variable; enter name 'csvQuestion', type 'block', value 'question'; click Create.
5. Verify the success toast for 'csvQuestion' and that the variable is listed.
6. Click Save, reopen the app from the App Library, click Edit.
7. Open Variables; verify 'csvQuestion' is listed.

<a id="t-askcsvtemplatetests-askcsvtemplateeditvariablesupdate-regression"></a>

#### REG-APP-TPL-01-EDIT-VAR-02_[Variables] Edit a variable value and save it

- **Location:** `AskCSVTemplateTests#askCSVtemplateEditVariablesUpdate_regression`
- **Tags:** `regression`
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** a running AI Core instance + admin login; uploaded test data Database/TestDatabase.zip (only a fixture - the app itself never queries it); 'Ask CSV' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Creates a variable, edits its value and saves, confirming it is still listed.

**Steps**

1. Setup has logged in as admin and uploaded TestDatabase.
2. Home > Template Catalog > select the 'Ask CSV' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'CSV Query'.
4. Open the Variables panel > Add Variable; enter name 'csvQuestion', type 'block', value 'question'; click Create.
5. Verify the success toast for 'csvQuestion' and that the variable is listed.
6. Click edit on 'csvQuestion'.
7. Enter the value 'file'.
8. Click Save on the variable.
9. Verify 'csvQuestion' is still listed.

<a id="t-askcsvtemplatetests-askcsvtemplateeditvariablesdelete-regression"></a>

#### REG-APP-TPL-01-EDIT-VAR-03_[Variables] Delete a variable

- **Location:** `AskCSVTemplateTests#askCSVtemplateEditVariablesDelete_regression`
- **Tags:** `regression`
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** a running AI Core instance + admin login; uploaded test data Database/TestDatabase.zip (only a fixture - the app itself never queries it); 'Ask CSV' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Creates a variable then deletes it.

**Steps**

1. Setup has logged in as admin and uploaded TestDatabase.
2. Home > Template Catalog > select the 'Ask CSV' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'CSV Query'.
4. Open the Variables panel > Add Variable; enter name 'csvQuestion', type 'block', value 'question'; click Create.
5. Verify the success toast for 'csvQuestion' and that the variable is listed.
6. Click delete on 'csvQuestion'.
7. Verify the variable is no longer listed.

<a id="t-askcsvtemplatetests-askcsvtemplateeditvariablesemptyname-negative"></a>

#### REG-APP-TPL-01-EDIT-VAR-04_[Variables][Negative] Reject a variable without a name

- **Location:** `AskCSVTemplateTests#askCSVtemplateEditVariablesEmptyName_negative`
- **Tags:** `regression`
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** a running AI Core instance + admin login; uploaded test data Database/TestDatabase.zip (only a fixture - the app itself never queries it); 'Ask CSV' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Verifies the variable form will not accept an empty name.

**Steps**

1. Setup has logged in as admin and uploaded TestDatabase.
2. Home > Template Catalog > select the 'Ask CSV' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'CSV Query'.
4. Open Variables > Add Variable.
5. Enter an empty name and pick type 'block'.
6. Verify the Create button is disabled.

<a id="t-askcsvtemplatetests-askcsvtemplateeditvariablesduplicatename-negative"></a>

#### REG-APP-TPL-01-EDIT-VAR-05_[Variables][Negative] Do not create a second variable with the same name

- **Location:** `AskCSVTemplateTests#askCSVtemplateEditVariablesDuplicateName_negative`
- **Tags:** `regression`
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** a running AI Core instance + admin login; uploaded test data Database/TestDatabase.zip (only a fixture - the app itself never queries it); 'Ask CSV' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Creates a variable, then tries to create another with the same name and verifies only one exists.

**Steps**

1. Setup has logged in as admin and uploaded TestDatabase.
2. Home > Template Catalog > select the 'Ask CSV' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'CSV Query'.
4. Open the Variables panel > Add Variable; enter name 'csvQuestion', type 'block', value 'question'; click Create.
5. Verify the success toast for 'csvQuestion' and that the variable is listed.
6. Click Add Variable; enter the same name 'csvQuestion', type 'block', value 'file'.
7. If Create is enabled, click it.
8. Verify exactly one variable named 'csvQuestion' is listed.

<a id="t-askcsvtemplatetests-askcsvtemplateeditnotebookscreate-regression"></a>

#### REG-APP-TPL-01-EDIT-NBK-01_[Notebooks] Create a notebook and keep it after save and reopen

- **Location:** `AskCSVTemplateTests#askCSVtemplateEditNotebooksCreate_regression`
- **Tags:** `regression`
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** a running AI Core instance + admin login; uploaded test data Database/TestDatabase.zip (only a fixture - the app itself never queries it); 'Ask CSV' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Creates a notebook, saves, reopens in edit mode and confirms it is still listed.

**Steps**

1. Setup has logged in as admin and uploaded TestDatabase.
2. Home > Template Catalog > select the 'Ask CSV' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'CSV Query'.
4. Open Notebooks > Create New Notebook, name it 'Test query', submit; verify it is listed.
5. Click Save, reopen the app from the App Library, click Edit.
6. Open the Notebooks panel; verify 'Test query' is listed.

<a id="t-askcsvtemplatetests-askcsvtemplateeditnotebookssearch-regression"></a>

#### REG-APP-TPL-01-EDIT-NBK-02_[Notebooks] Find a notebook with the search box

- **Location:** `AskCSVTemplateTests#askCSVtemplateEditNotebooksSearch_regression`
- **Tags:** `regression`
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** a running AI Core instance + admin login; uploaded test data Database/TestDatabase.zip (only a fixture - the app itself never queries it); 'Ask CSV' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Creates a notebook and finds it with the notebook search box.

**Steps**

1. Setup has logged in as admin and uploaded TestDatabase.
2. Home > Template Catalog > select the 'Ask CSV' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'CSV Query'.
4. Open Notebooks > Create New Notebook, name it 'Test query', submit; verify it is listed.
5. Open the Notebooks panel if closed.
6. Search for 'Test query' in the notebook search box and verify it is found.

<a id="t-askcsvtemplatetests-askcsvtemplateeditnotebooksduplicate-regression"></a>

#### REG-APP-TPL-01-EDIT-NBK-03_[Notebooks] Duplicate a notebook

- **Location:** `AskCSVTemplateTests#askCSVtemplateEditNotebooksDuplicate_regression`
- **Tags:** `regression`
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** a running AI Core instance + admin login; uploaded test data Database/TestDatabase.zip (only a fixture - the app itself never queries it); 'Ask CSV' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Creates a notebook, duplicates it and verifies at least two notebooks contain the name.

**Steps**

1. Setup has logged in as admin and uploaded TestDatabase.
2. Home > Template Catalog > select the 'Ask CSV' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'CSV Query'.
4. Open Notebooks > Create New Notebook, name it 'Test query', submit; verify it is listed.
5. Open the Notebooks panel; duplicate 'Test query'.
6. Verify at least 2 notebooks contain 'Test query'.

<a id="t-askcsvtemplatetests-askcsvtemplateeditnotebooksdelete-regression"></a>

#### REG-APP-TPL-01-EDIT-NBK-04_[Notebooks] Delete a notebook

- **Location:** `AskCSVTemplateTests#askCSVtemplateEditNotebooksDelete_regression`
- **Tags:** `regression`
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** a running AI Core instance + admin login; uploaded test data Database/TestDatabase.zip (only a fixture - the app itself never queries it); 'Ask CSV' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Creates a notebook then deletes it.

**Steps**

1. Setup has logged in as admin and uploaded TestDatabase.
2. Home > Template Catalog > select the 'Ask CSV' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'CSV Query'.
4. Open Notebooks > Create New Notebook, name it 'Test query', submit; verify it is listed.
5. Open the Notebooks panel; delete 'Test query'.
6. Verify it is no longer listed.

<a id="t-askcsvtemplatetests-askcsvtemplateeditnotebooksemptyname-negative"></a>

#### REG-APP-TPL-01-EDIT-NBK-05_[Notebooks][Negative] Reject a notebook without a name

- **Location:** `AskCSVTemplateTests#askCSVtemplateEditNotebooksEmptyName_negative`
- **Tags:** `regression`
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** a running AI Core instance + admin login; uploaded test data Database/TestDatabase.zip (only a fixture - the app itself never queries it); 'Ask CSV' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Verifies the new-notebook dialog does not accept an empty name.

**Steps**

1. Setup has logged in as admin and uploaded TestDatabase.
2. Home > Template Catalog > select the 'Ask CSV' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'CSV Query'.
4. Open Notebooks > Create New Notebook, leave the name empty.
5. Verify the submit button is disabled.

<a id="t-askcsvtemplatetests-askcsvtemplateeditfilespanel-regression"></a>

#### REG-APP-TPL-01-EDIT-FIL-01_[Files] Open the Files panel

- **Location:** `AskCSVTemplateTests#askCSVtemplateEditFilesPanel_regression`
- **Tags:** `regression`
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** a running AI Core instance + admin login; uploaded test data Database/TestDatabase.zip (only a fixture - the app itself never queries it); 'Ask CSV' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Verifies the Files tab of the left panel opens.

**Steps**

1. Setup has logged in as admin and uploaded TestDatabase.
2. Home > Template Catalog > select the 'Ask CSV' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'CSV Query'.
4. Click the 'Files' tab in the left panel.
5. Verify it is selected.

<a id="t-askcsvtemplatetests-askcsvtemplateeditsettingspanel-regression"></a>

#### REG-APP-TPL-01-EDIT-SET-01_[Settings] Open the Settings panel

- **Location:** `AskCSVTemplateTests#askCSVtemplateEditSettingsPanel_regression`
- **Tags:** `regression`
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** a running AI Core instance + admin login; uploaded test data Database/TestDatabase.zip (only a fixture - the app itself never queries it); 'Ask CSV' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Verifies the Settings tab of the left panel opens and shows 'AppSettings'.

**Steps**

1. Setup has logged in as admin and uploaded TestDatabase.
2. Home > Template Catalog > select the 'Ask CSV' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'CSV Query'.
4. Click the 'Settings' tab in the left panel.
5. Verify the text 'AppSettings' is visible.

<a id="t-askcsvtemplatetests-askcsvtemplatemanage-regression"></a>

#### REG-APP-TPL-01-MANAGE_[Positive] Manage Ask CSV App - settings page, access, search, filter, clone, delete

- **Location:** `AskCSVTemplateTests#askCSVtemplateManage_regression`
- **Tags:** `regression`
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** a running AI Core instance + admin login; uploaded test data Database/TestDatabase.zip (only a fixture - the app itself never queries it); 'Ask CSV' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Checks the app's settings page sections, finds it in the App Library by search and by tag filter, clones it and deletes the original.

**Steps**

1. Setup has logged in as admin and uploaded TestDatabase.
2. Home > Template Catalog > select the 'Ask CSV' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'CSV Query'.
4. Open the app's Settings page > Access Control; verify sections 'Access Settings' and 'Pending Requests'.
5. Click tab 'Settings'; verify sections 'Portals' and 'Reactors'.
6. Click tab 'MCP Usage'; verify section 'Available Tools'.
7. Open the App Library, search for the app; verify it is displayed.
8. Search filter values for 'Test1', select Tag = 'Test1'; verify the app is still displayed; deselect the tag.
9. Open the app's more menu > Clone App; name 'Clone app `<timestamp>`', description 'cloned app'; Next; Clone.
10. Open the App Library, search for the clone; verify it is listed.
11. Open the original app from the library and click Edit.
12. Delete the original app via the App Library and verify it was deleted (clone is deleted in teardown).

<a id="t-askcsvtemplatetests-askcsvtemplateinvalidedit-negative"></a>

#### NEG-APP-TPL-01-EDIT_[Negative] Invalid or cancelled edit, unauthorised change and cancelled delete of Ask CSV App

- **Location:** `AskCSVTemplateTests#askCSVtemplateInvalidEdit_negative`
- **Tags:** `regression`
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** second user: a read-only (reader) account; a running AI Core instance + admin login; uploaded test data Database/TestDatabase.zip (only a fixture - the app itself never queries it); 'Ask CSV' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Verifies an unsaved title edit is not kept, an empty-name variable is rejected, a cancelled delete keeps the app, and a read-only user cannot see the private app.

**Steps**

1. Setup has logged in as admin and uploaded TestDatabase.
2. Home > Template Catalog > select the 'Ask CSV' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'CSV Query'.
4. Change the title to 'CSV Query - Edited' but do not save.
5. Open the app from the App Library; verify the title is still 'CSV Query'.
6. Click Edit > Variables > Add Variable; enter an empty name, type 'block'; verify Create is disabled.
7. Open the App Library, search for the app, open its more menu > Delete App > click Cancel; verify the app is still listed.
8. Log out and log in as the read-only (reader) user.
9. Open the App Library, search for the app name; verify it is not displayed.
10. Log out and log back in as admin (finally block).

### `AskLLMTemplateTests.java`

`src/test/java/aicore/unit/app/template/AskLLMTemplateTests.java`

Class setup: @BeforeEach: log in as native admin; skip the test (Assumptions) if the 'Ask LLM' template is not in the Template Catalog. @AfterEach: delete the test app and any cloned app (App Library), log out.

<a id="t-askllmtemplatetests-askllmtemplatecrud-smoke"></a>

#### SMK-APP-TPL-02_[Smoke] Create, edit and delete Ask LLM App - CRUD smoke

- **Location:** `AskLLMTemplateTests#askLLMtemplateCrud_smoke`
- **Tags:** `smoke`
- **Needs:** a running AI Core instance + admin login; 'Ask LLM' app template present in the Template Catalog (test is skipped otherwise). No LLM is actually called: the Submit button is never pressed
- **Summary:** Creates an app from the Ask LLM template, edits its title, adds a notebook, saves and reopens it from the App Library to confirm both edits persisted. The app is deleted in teardown.

**Steps**

1. Setup has logged in as admin.
2. Home > Template Catalog > select the 'Ask LLM' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'Ask LLM'.
4. Click the 'title' block and change the text 'Ask LLM' to 'Ask LLM - Edited'; click Save.
5. Open Notebooks > Create New Notebook, name it 'Test query', submit, verify it is listed; click Save.
6. Home > main menu > Open App Library, search for the app, click its card.
7. Verify the page title now reads 'Ask LLM - Edited'.
8. Click Edit, open the Notebooks panel if closed, verify notebook 'Test query' is listed.

<a id="t-askllmtemplatetests-askllmtemplate-test"></a>

#### Ask LLM template: content check

- **Location:** `AskLLMTemplateTests#askLLMtemplate_test`
- **Tags:** none
- **Needs:** a running AI Core instance + admin login; 'Ask LLM' app template present in the Template Catalog (test is skipped otherwise). No LLM is actually called: the Submit button is never pressed
- **Summary:** Creates an app from the Ask LLM template and verifies its title, description, question input and Submit button, in the editor and again in Preview. Nothing is submitted.

**Steps**

1. Setup has logged in as admin.
2. Home > Template Catalog > select the 'Ask LLM' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'Ask LLM'.
4. Verify the description 'Ask an LLM a question', an input field labelled 'question' and a Submit button in the editor.
5. Open Preview; verify title 'Ask LLM', description, input labelled 'Question' and the Submit button.
6. Close the preview.
7. Home > main menu > Open App Library, search for the app and open its card (no assertion afterwards).

<a id="t-askllmtemplatetests-askllmtemplateinvalidcreation-negative"></a>

#### NEG-APP-TPL-02_Reject invalid Ask LLM App creation

- **Location:** `AskLLMTemplateTests#askLLMtemplateInvalidCreation_negative`
- **Tags:** `regression`
- **Needs:** a running AI Core instance + admin login; 'Ask LLM' app template present in the Template Catalog (test is skipped otherwise). No LLM is actually called: the Submit button is never pressed
- **Summary:** Verifies the create-app dialog for the template keeps Create disabled while the app name is empty, and that cancelling creates no app.

**Steps**

1. Setup has logged in as admin.
2. Home > Template Catalog > select 'Ask LLM' and open the create-app dialog (do not enter a name).
3. Enter the description 'Created by automation script'; verify the Create button is disabled.
4. Type an app name, then clear it; verify Create is disabled again.
5. Type the app name again and click Cancel.
6. Open the App Library and search for the name; verify the app is not listed ('No apps found').

<a id="t-askllmtemplatetests-askllmtemplateendtoend-e2e"></a>

#### E2E-APP-TPL-02_Ask LLM: build the App, edit it, preview it, then delete it

- **Location:** `AskLLMTemplateTests#askLLMtemplateEndToEnd_e2e`
- **Tags:** none
- **Needs:** a running AI Core instance + admin login; 'Ask LLM' app template present in the Template Catalog (test is skipped otherwise). No LLM is actually called: the Submit button is never pressed
- **Summary:** Full lifecycle of an app from the Ask LLM template: create, edit title, save, preview, reopen from the App Library and delete (the CSV variant also removes the TestDatabase fixture in teardown).

**Steps**

1. Setup has logged in as admin.
2. Home > Template Catalog > select the 'Ask LLM' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'Ask LLM'.
4. Change the title block to 'Ask LLM - Edited'; click Save.
5. Open Preview; verify title 'Ask LLM - Edited' and the Submit button; close the preview.
6. Open the app again from the App Library; verify the title 'Ask LLM - Edited'.
7. Delete the app through the App Library and verify it was deleted.

<a id="t-askllmtemplatetests-askllmtemplateeditblockstitle-regression"></a>

#### REG-APP-TPL-02-EDIT-BLK-01_[Blocks] Edit the title block and keep it after save and reopen

- **Location:** `AskLLMTemplateTests#askLLMtemplateEditBlocksTitle_regression`
- **Tags:** `regression`
- **Needs:** a running AI Core instance + admin login; 'Ask LLM' app template present in the Template Catalog (test is skipped otherwise). No LLM is actually called: the Submit button is never pressed
- **Summary:** Edits the title block, saves and confirms the new title after reopening the app.

**Steps**

1. Setup has logged in as admin.
2. Home > Template Catalog > select the 'Ask LLM' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'Ask LLM'.
4. Click the 'Blocks' tab of the left panel; verify it is selected.
5. Change the title 'Ask LLM' to 'Ask LLM - Edited'; click Save.
6. Open the app from the App Library; verify title 'Ask LLM - Edited'.

<a id="t-askllmtemplatetests-askllmtemplateeditblocksdescription-regression"></a>

#### REG-APP-TPL-02-EDIT-BLK-02_[Blocks] Edit the description block and keep it after save and reopen

- **Location:** `AskLLMTemplateTests#askLLMtemplateEditBlocksDescription_regression`
- **Tags:** `regression`
- **Needs:** a running AI Core instance + admin login; 'Ask LLM' app template present in the Template Catalog (test is skipped otherwise). No LLM is actually called: the Submit button is never pressed
- **Summary:** Edits the description block, saves and confirms the new text after reopening.

**Steps**

1. Setup has logged in as admin.
2. Home > Template Catalog > select the 'Ask LLM' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'Ask LLM'.
4. Verify description 'Ask an LLM a question'.
5. Click the 'description' block and change the text to 'Ask an LLM a question - Edited'; click Save.
6. Open the app from the App Library; verify description 'Ask an LLM a question - Edited'.

<a id="t-askllmtemplatetests-askllmtemplateeditblocksquestionpreview-regression"></a>

#### REG-APP-TPL-02-EDIT-BLK-03_[Blocks] Edit the question block and see all blocks in preview

- **Location:** `AskLLMTemplateTests#askLLMtemplateEditBlocksQuestionPreview_regression`
- **Tags:** `regression`
- **Needs:** a running AI Core instance + admin login; 'Ask LLM' app template present in the Template Catalog (test is skipped otherwise). No LLM is actually called: the Submit button is never pressed
- **Summary:** Edits the title and question blocks and confirms the title and Submit button show up in Preview.

**Steps**

1. Setup has logged in as admin.
2. Home > Template Catalog > select the 'Ask LLM' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'Ask LLM'.
4. Change the title to 'Ask LLM - Edited'.
5. Click the 'question' block and add the text 'What is the capital of France?'.
6. Verify the Submit button; click Save.
7. Open Preview; verify title 'Ask LLM - Edited' and the Submit button; close the preview.

<a id="t-askllmtemplatetests-askllmtemplateeditlayersaddpage-regression"></a>

#### REG-APP-TPL-02-EDIT-LYR-01_[Layers] Add a page and keep it after save and reopen

- **Location:** `AskLLMTemplateTests#askLLMtemplateEditLayersAddPage_regression`
- **Tags:** `regression`
- **Needs:** a running AI Core instance + admin login; 'Ask LLM' app template present in the Template Catalog (test is skipped otherwise). No LLM is actually called: the Submit button is never pressed
- **Summary:** Adds a page in the Layers panel and confirms it persists after save and reopen.

**Steps**

1. Setup has logged in as admin.
2. Home > Template Catalog > select the 'Ask LLM' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'Ask LLM'.
4. Open the 'Layers' tab and click the Add New Page icon.
5. Verify '/page-2' is listed.
6. Click Save, reopen the app from the App Library and click Edit.
7. Open Layers; verify '/page-2' is still listed.

<a id="t-askllmtemplatetests-askllmtemplateeditlayersswitchpage-regression"></a>

#### REG-APP-TPL-02-EDIT-LYR-02_[Layers] Add several pages and switch back to the first page

- **Location:** `AskLLMTemplateTests#askLLMtemplateEditLayersSwitchPage_regression`
- **Tags:** `regression`
- **Needs:** a running AI Core instance + admin login; 'Ask LLM' app template present in the Template Catalog (test is skipped otherwise). No LLM is actually called: the Submit button is never pressed
- **Summary:** Adds two pages and switches back to page-1.

**Steps**

1. Setup has logged in as admin.
2. Home > Template Catalog > select the 'Ask LLM' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'Ask LLM'.
4. Open 'Layers' and click Add New Page twice.
5. Verify '/page-2' and '/page-3' are listed.
6. Click page-1 in the left pane; verify the user is on page-1 and the title block 'Ask LLM' shows.

<a id="t-askllmtemplatetests-askllmtemplateeditlayersduplicate-regression"></a>

#### REG-APP-TPL-02-EDIT-LYR-03_[Layers] Duplicate a layer

- **Location:** `AskLLMTemplateTests#askLLMtemplateEditLayersDuplicate_regression`
- **Tags:** `regression`
- **Needs:** a running AI Core instance + admin login; 'Ask LLM' app template present in the Template Catalog (test is skipped otherwise). No LLM is actually called: the Submit button is never pressed
- **Summary:** Duplicates the 'description' layer and checks the layer count grows by one.

**Steps**

1. Setup has logged in as admin.
2. Home > Template Catalog > select the 'Ask LLM' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'Ask LLM'.
4. Open 'Layers' and record the layer count.
5. Duplicate the layer 'description'.
6. Verify the count is one higher.

<a id="t-askllmtemplatetests-askllmtemplateeditlayersdelete-regression"></a>

#### REG-APP-TPL-02-EDIT-LYR-04_[Layers] Delete a duplicated layer and keep the original

- **Location:** `AskLLMTemplateTests#askLLMtemplateEditLayersDelete_regression`
- **Tags:** `regression`
- **Needs:** a running AI Core instance + admin login; 'Ask LLM' app template present in the Template Catalog (test is skipped otherwise). No LLM is actually called: the Submit button is never pressed
- **Summary:** Duplicates a layer then deletes the duplicate 'text--1', checking the count each time.

**Steps**

1. Setup has logged in as admin.
2. Home > Template Catalog > select the 'Ask LLM' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'Ask LLM'.
4. Open 'Layers' and record the layer count.
5. Duplicate 'description'; verify count +1.
6. Delete the duplicated layer 'text--1'.
7. Verify the count is back to the original.

<a id="t-askllmtemplatetests-askllmtemplateeditvariablescreate-regression"></a>

#### REG-APP-TPL-02-EDIT-VAR-01_[Variables] Create a variable and keep it after save and reopen

- **Location:** `AskLLMTemplateTests#askLLMtemplateEditVariablesCreate_regression`
- **Tags:** `regression`
- **Needs:** a running AI Core instance + admin login; 'Ask LLM' app template present in the Template Catalog (test is skipped otherwise). No LLM is actually called: the Submit button is never pressed
- **Summary:** Creates a block variable, saves, reopens in edit mode and confirms it is still listed.

**Steps**

1. Setup has logged in as admin.
2. Home > Template Catalog > select the 'Ask LLM' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'Ask LLM'.
4. Open the Variables panel > Add Variable; enter name 'llmQuestion', type 'block', value 'question'; click Create.
5. Verify the success toast for 'llmQuestion' and that the variable is listed.
6. Click Save, reopen the app from the App Library, click Edit.
7. Open Variables; verify 'llmQuestion' is listed.

<a id="t-askllmtemplatetests-askllmtemplateeditvariablesupdate-regression"></a>

#### REG-APP-TPL-02-EDIT-VAR-02_[Variables] Edit a variable and save it

- **Location:** `AskLLMTemplateTests#askLLMtemplateEditVariablesUpdate_regression`
- **Tags:** `regression`
- **Needs:** a running AI Core instance + admin login; 'Ask LLM' app template present in the Template Catalog (test is skipped otherwise). No LLM is actually called: the Submit button is never pressed
- **Summary:** Creates a variable, edits its value and saves, confirming it is still listed.

**Steps**

1. Setup has logged in as admin.
2. Home > Template Catalog > select the 'Ask LLM' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'Ask LLM'.
4. Open the Variables panel > Add Variable; enter name 'llmQuestion', type 'block', value 'question'; click Create.
5. Verify the success toast for 'llmQuestion' and that the variable is listed.
6. Click edit on 'llmQuestion'.
7. Enter the value 'question'.
8. Click Save on the variable.
9. Verify 'llmQuestion' is still listed.

<a id="t-askllmtemplatetests-askllmtemplateeditvariablesdelete-regression"></a>

#### REG-APP-TPL-02-EDIT-VAR-03_[Variables] Delete a variable

- **Location:** `AskLLMTemplateTests#askLLMtemplateEditVariablesDelete_regression`
- **Tags:** `regression`
- **Needs:** a running AI Core instance + admin login; 'Ask LLM' app template present in the Template Catalog (test is skipped otherwise). No LLM is actually called: the Submit button is never pressed
- **Summary:** Creates a variable then deletes it.

**Steps**

1. Setup has logged in as admin.
2. Home > Template Catalog > select the 'Ask LLM' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'Ask LLM'.
4. Open the Variables panel > Add Variable; enter name 'llmQuestion', type 'block', value 'question'; click Create.
5. Verify the success toast for 'llmQuestion' and that the variable is listed.
6. Click delete on 'llmQuestion'.
7. Verify the variable is no longer listed.

<a id="t-askllmtemplatetests-askllmtemplateeditvariablesemptyname-negative"></a>

#### REG-APP-TPL-02-EDIT-VAR-04_[Variables][Negative] Reject a variable without a name

- **Location:** `AskLLMTemplateTests#askLLMtemplateEditVariablesEmptyName_negative`
- **Tags:** `regression`
- **Needs:** a running AI Core instance + admin login; 'Ask LLM' app template present in the Template Catalog (test is skipped otherwise). No LLM is actually called: the Submit button is never pressed
- **Summary:** Verifies the variable form will not accept an empty name.

**Steps**

1. Setup has logged in as admin.
2. Home > Template Catalog > select the 'Ask LLM' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'Ask LLM'.
4. Open Variables > Add Variable.
5. Enter an empty name and pick type 'block'.
6. Verify the Create button is disabled.

<a id="t-askllmtemplatetests-askllmtemplateeditvariablesduplicatename-negative"></a>

#### REG-APP-TPL-02-EDIT-VAR-05_[Variables][Negative] Do not create a second variable with the same name

- **Location:** `AskLLMTemplateTests#askLLMtemplateEditVariablesDuplicateName_negative`
- **Tags:** `regression`
- **Needs:** a running AI Core instance + admin login; 'Ask LLM' app template present in the Template Catalog (test is skipped otherwise). No LLM is actually called: the Submit button is never pressed
- **Summary:** Creates a variable, then tries to create another with the same name and verifies only one exists.

**Steps**

1. Setup has logged in as admin.
2. Home > Template Catalog > select the 'Ask LLM' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'Ask LLM'.
4. Open the Variables panel > Add Variable; enter name 'llmQuestion', type 'block', value 'question'; click Create.
5. Verify the success toast for 'llmQuestion' and that the variable is listed.
6. Click Add Variable; enter the same name 'llmQuestion', type 'block', value 'question'.
7. If Create is enabled, click it.
8. Verify exactly one variable named 'llmQuestion' is listed.

<a id="t-askllmtemplatetests-askllmtemplateeditnotebookscreate-regression"></a>

#### REG-APP-TPL-02-EDIT-NBK-01_[Notebooks] Create a notebook and keep it after save and reopen

- **Location:** `AskLLMTemplateTests#askLLMtemplateEditNotebooksCreate_regression`
- **Tags:** `regression`
- **Needs:** a running AI Core instance + admin login; 'Ask LLM' app template present in the Template Catalog (test is skipped otherwise). No LLM is actually called: the Submit button is never pressed
- **Summary:** Creates a notebook, saves, reopens in edit mode and confirms it is still listed.

**Steps**

1. Setup has logged in as admin.
2. Home > Template Catalog > select the 'Ask LLM' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'Ask LLM'.
4. Open Notebooks > Create New Notebook, name it 'Test query', submit; verify it is listed.
5. Click Save, reopen the app from the App Library, click Edit.
6. Open the Notebooks panel; verify 'Test query' is listed.

<a id="t-askllmtemplatetests-askllmtemplateeditnotebookssearch-regression"></a>

#### REG-APP-TPL-02-EDIT-NBK-02_[Notebooks] Find a notebook with the search box

- **Location:** `AskLLMTemplateTests#askLLMtemplateEditNotebooksSearch_regression`
- **Tags:** `regression`
- **Needs:** a running AI Core instance + admin login; 'Ask LLM' app template present in the Template Catalog (test is skipped otherwise). No LLM is actually called: the Submit button is never pressed
- **Summary:** Creates a notebook and finds it with the notebook search box.

**Steps**

1. Setup has logged in as admin.
2. Home > Template Catalog > select the 'Ask LLM' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'Ask LLM'.
4. Open Notebooks > Create New Notebook, name it 'Test query', submit; verify it is listed.
5. Open the Notebooks panel if closed.
6. Search for 'Test query' in the notebook search box and verify it is found.

<a id="t-askllmtemplatetests-askllmtemplateeditnotebooksduplicate-regression"></a>

#### REG-APP-TPL-02-EDIT-NBK-03_[Notebooks] Duplicate a notebook

- **Location:** `AskLLMTemplateTests#askLLMtemplateEditNotebooksDuplicate_regression`
- **Tags:** `regression`
- **Needs:** a running AI Core instance + admin login; 'Ask LLM' app template present in the Template Catalog (test is skipped otherwise). No LLM is actually called: the Submit button is never pressed
- **Summary:** Creates a notebook, duplicates it and verifies at least two notebooks contain the name.

**Steps**

1. Setup has logged in as admin.
2. Home > Template Catalog > select the 'Ask LLM' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'Ask LLM'.
4. Open Notebooks > Create New Notebook, name it 'Test query', submit; verify it is listed.
5. Open the Notebooks panel; duplicate 'Test query'.
6. Verify at least 2 notebooks contain 'Test query'.

<a id="t-askllmtemplatetests-askllmtemplateeditnotebooksdelete-regression"></a>

#### REG-APP-TPL-02-EDIT-NBK-04_[Notebooks] Delete a notebook

- **Location:** `AskLLMTemplateTests#askLLMtemplateEditNotebooksDelete_regression`
- **Tags:** `regression`
- **Needs:** a running AI Core instance + admin login; 'Ask LLM' app template present in the Template Catalog (test is skipped otherwise). No LLM is actually called: the Submit button is never pressed
- **Summary:** Creates a notebook then deletes it.

**Steps**

1. Setup has logged in as admin.
2. Home > Template Catalog > select the 'Ask LLM' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'Ask LLM'.
4. Open Notebooks > Create New Notebook, name it 'Test query', submit; verify it is listed.
5. Open the Notebooks panel; delete 'Test query'.
6. Verify it is no longer listed.

<a id="t-askllmtemplatetests-askllmtemplateeditnotebooksemptyname-negative"></a>

#### REG-APP-TPL-02-EDIT-NBK-05_[Notebooks][Negative] Reject a notebook without a name

- **Location:** `AskLLMTemplateTests#askLLMtemplateEditNotebooksEmptyName_negative`
- **Tags:** `regression`
- **Needs:** a running AI Core instance + admin login; 'Ask LLM' app template present in the Template Catalog (test is skipped otherwise). No LLM is actually called: the Submit button is never pressed
- **Summary:** Verifies the new-notebook dialog does not accept an empty name.

**Steps**

1. Setup has logged in as admin.
2. Home > Template Catalog > select the 'Ask LLM' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'Ask LLM'.
4. Open Notebooks > Create New Notebook, leave the name empty.
5. Verify the submit button is disabled.

<a id="t-askllmtemplatetests-askllmtemplateeditfilespanel-regression"></a>

#### REG-APP-TPL-02-EDIT-FIL-01_[Files] Open the Files panel

- **Location:** `AskLLMTemplateTests#askLLMtemplateEditFilesPanel_regression`
- **Tags:** `regression`
- **Needs:** a running AI Core instance + admin login; 'Ask LLM' app template present in the Template Catalog (test is skipped otherwise). No LLM is actually called: the Submit button is never pressed
- **Summary:** Verifies the Files tab of the left panel opens.

**Steps**

1. Setup has logged in as admin.
2. Home > Template Catalog > select the 'Ask LLM' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'Ask LLM'.
4. Click the 'Files' tab in the left panel.
5. Verify it is selected.

<a id="t-askllmtemplatetests-askllmtemplateeditsettingspanel-regression"></a>

#### REG-APP-TPL-02-EDIT-SET-01_[Settings] Open the Settings panel

- **Location:** `AskLLMTemplateTests#askLLMtemplateEditSettingsPanel_regression`
- **Tags:** `regression`
- **Needs:** a running AI Core instance + admin login; 'Ask LLM' app template present in the Template Catalog (test is skipped otherwise). No LLM is actually called: the Submit button is never pressed
- **Summary:** Verifies the Settings tab of the left panel opens and shows 'AppSettings'.

**Steps**

1. Setup has logged in as admin.
2. Home > Template Catalog > select the 'Ask LLM' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'Ask LLM'.
4. Click the 'Settings' tab in the left panel.
5. Verify the text 'AppSettings' is visible.

<a id="t-askllmtemplatetests-askllmtemplatemanage-regression"></a>

#### REG-APP-TPL-02-MANAGE_[Positive] Manage Ask LLM App - settings page, access, search, filter, clone, delete

- **Location:** `AskLLMTemplateTests#askLLMtemplateManage_regression`
- **Tags:** `regression`
- **Needs:** a running AI Core instance + admin login; 'Ask LLM' app template present in the Template Catalog (test is skipped otherwise). No LLM is actually called: the Submit button is never pressed
- **Summary:** Checks the app's settings page sections, finds it in the App Library by search and by tag filter, clones it and deletes the original.

**Steps**

1. Setup has logged in as admin.
2. Home > Template Catalog > select the 'Ask LLM' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'Ask LLM'.
4. Open the app's Settings page > Access Control; verify sections 'Access Settings' and 'Pending Requests'.
5. Click tab 'Settings'; verify sections 'Portals' and 'Reactors'.
6. Click tab 'MCP Usage'; verify section 'Available Tools'.
7. Open the App Library, search for the app; verify it is displayed.
8. Search filter values for 'Test1', select Tag = 'Test1'; verify the app is still displayed; deselect the tag.
9. Open the app's more menu > Clone App; name 'Clone app `<timestamp>`', description 'cloned app'; Next; Clone.
10. Open the App Library, search for the clone; verify it is listed.
11. Open the original app from the library and click Edit.
12. Delete the original app via the App Library and verify it was deleted (clone is deleted in teardown).

<a id="t-askllmtemplatetests-askllmtemplateinvalidedit-negative"></a>

#### NEG-APP-TPL-02-EDIT_[Negative] Invalid or cancelled edit, unauthorised change and cancelled delete of Ask LLM App

- **Location:** `AskLLMTemplateTests#askLLMtemplateInvalidEdit_negative`
- **Tags:** `regression`
- **Needs:** second user: a read-only (reader) account; a running AI Core instance + admin login; 'Ask LLM' app template present in the Template Catalog (test is skipped otherwise). No LLM is actually called: the Submit button is never pressed
- **Summary:** Verifies an unsaved title edit is not kept, an empty-name variable is rejected, a cancelled delete keeps the app, and a read-only user cannot see the private app.

**Steps**

1. Setup has logged in as admin.
2. Home > Template Catalog > select the 'Ask LLM' template > enter app name 'Test app `<timestamp>`' and description 'Created by automation script' > click Clone.
3. Verify the editor shows the entered app name and the page title block 'Ask LLM'.
4. Change the title to 'Ask LLM - Edited' but do not save.
5. Open the app from the App Library; verify the title is still 'Ask LLM'.
6. Click Edit > Variables > Add Variable; enter an empty name, type 'block'; verify Create is disabled.
7. Open the App Library, search for the app, open its more menu > Delete App > click Cancel; verify the app is still listed.
8. Log out and log in as the read-only (reader) user.
9. Open the App Library, search for the app name; verify it is not displayed.
10. Log out and log back in as admin (finally block).

### `CreateDiabetesRecordTemplate.java`

`src/test/java/aicore/unit/app/template/CreateDiabetesRecordTemplate.java`

Class setup: @BeforeEach: log in as native admin, upload Database/TestDatabase.zip as 'TestDatabase' and assert a database id was returned. @AfterEach: delete every app created by the test, delete the TestDatabase catalog entry, log out.

<a id="t-creatediabetesrecordtemplate-creatediabetesrecordtemplate-test"></a>

#### Create Diabetes Record template: its notebook's query returns the DIABETES columns, and a record added from the preview is found by a query

- **Location:** `CreateDiabetesRecordTemplate#CreateDiabetesRecordTemplate_test`
- **Tags:** none
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** uploaded test data Database/TestDatabase.zip (diabetes table); a running AI Core instance + admin login; 'Create Diabetes Record' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Two checks on one TestDatabase upload, each in a fresh app from the template: (1) running the template's 'insert-diabetes-record' notebook returns the 16 DIABETES columns; (2) adding a record from the preview then finds it by a SQL query.

**Steps**

1. Setup: log in, upload TestDatabase.zip.
2. Skip if the 'Create Diabetes Record' template is missing.
3. Part 1: create app from the 'Create Diabetes Record' template (Clone, timestamped name); verify the created app name.
4. Close block settings; open Notebooks and the query 'insert-diabetes-record'; select database 'TestDatabase' in the dropdown; click Run cell.
5. Verify the output table headers are exactly AGE, BLOODPRESSURE, BMI, DIABETES_UNIQUE_ROW_ID, DIABETESPEDIGREEFUNCTION, END_DATE, GLUCOSE, INSULIN, MILESTONE, OUTCOME, PREGNANCIES, SKINTHICKNESS, START_DATE, TASK_GROUP, TASK_NAME, TOOLTIP.
6. Part 2: create a second app from the same template and verify its name.
7. Open Preview; fill ID=16767, AGE=35, GENDER=Male, LOCATION=Pune; click 'Add record'; verify the success message 'true'; close the preview.
8. Open Notebooks > 'insert-diabetes-record'; select database TestDatabase; run the cell and verify output is shown.
9. Replace the SQL with "SELECT \* from diabetes WHERE ID=16767 AND AGE=35 AND LOCATION='Pune' AND GENDER='Male'" and run it.
10. Verify the result shows AGE=35, LOCATION=Pune, GENDER=Male.
11. Teardown deletes both apps and the TestDatabase catalog.

### `CustomeFrameToVisualizationTemplateTests.java`

`src/test/java/aicore/unit/app/template/CustomeFrameToVisualizationTemplateTests.java`

Class setup: @BeforeEach: log in as native admin. @AfterEach: delete the created app, log out.

<a id="t-customeframetovisualizationtemplatetests-customframetovisualizationtemplate-test"></a>

#### Custom Frame to Visualization template: content and drag a chart onto the page

- **Location:** `CustomeFrameToVisualizationTemplateTests#customFrameToVisualizationTemplate_test`
- **Tags:** none
- **Needs:** a running AI Core instance + admin login; 'Custom Frame to Visualization' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Creates an app from the template, verifies page name, title block and description text, drags an Area Chart onto the page and saves.

**Steps**

1. Skip if the 'Custom Frame to Visualization' template is missing.
2. Create the app from the template (Clone, timestamped name); verify the app name is non- empty.
3. Verify the page tab reads 'page-1'.
4. Verify the title block is 'Create Pandas Frame Help Guide'.
5. Verify the description below it: 'This is simply an app that shows you how to create a custom pandas frame in notebook. Use this as inspiration for the cool visualizations ... (use imagination on how to interact that pulled data with the LLM).'
6. Open the Blocks panel and hover the 'Area Chart' block.
7. Drag the Area Chart onto the page; verify the chart is visible there.
8. Click Save.

### `DeleteDiabetesRecordTemplate.java`

`src/test/java/aicore/unit/app/template/DeleteDiabetesRecordTemplate.java`

Class setup: @BeforeEach: log in as native admin, upload Database/TestDatabase.zip as 'TestDatabase', open the database's Metadata tab, skip if the 'Delete Diabetes Record' template is missing, create an app from that template and verify the name. @AfterEach: delete the app and the TestDatabase catalog, log out.

<a id="t-deletediabetesrecordtemplate-deletediabetesrecordtemplateexist-test"></a>

#### Delete Diabetes Record template: delete a record from the preview

- **Location:** `DeleteDiabetesRecordTemplate#DeleteDiabetesRecordTemplateExist_test`
- **Tags:** none
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** uploaded test data Database/TestDatabase.zip (diabetes table); a running AI Core instance + admin login; 'Delete Diabetes Record' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Uses the template's preview to delete the diabetes record with unique id 4, then runs a query in the app's notebook to confirm the record is gone.

**Steps**

1. Setup creates the app from 'Delete Diabetes Record' (see class setup).
2. Open Preview; open the 'Select Unique ID' dropdown and select 4.
3. Click 'Delete Record'; verify the success message 'true'; close the preview.
4. Open Notebooks > query 'on-page-load'; select database TestDatabase; run the cell; verify output is shown.
5. Replace the SQL with 'SELECT \* from diabetes WHERE DIABETES_UNIQUE_ROW_ID = 4' and run it.
6. Verify the query output shows no matching row.

### `GmailTemplateTests.java`

`src/test/java/aicore/unit/app/template/GmailTemplateTests.java`

Class setup: @BeforeEach: log in as native admin. @AfterEach: delete the created app, log out.

<a id="t-gmailtemplatetests-gmailtemplate-test"></a>

#### Gmail template: content check in editor and preview

- **Location:** `GmailTemplateTests#GmailTemplate_test`
- **Tags:** none
- **Needs:** a running AI Core instance + admin login; 'Gmail' app template present in the Template Catalog (test is skipped otherwise). Only the static layout is checked - no real Gmail account/credentials are used
- **Summary:** Creates an app from the Gmail template and verifies its title, 'Logged in by :' text, buttons and mail tabs, both in the editor and in Preview.

**Steps**

1. Skip if the 'Gmail' template is missing.
2. Create the app from the 'Gmail' template (Clone, timestamped name); verify the name is non- empty.
3. Verify title 'Gmail' and the dialog text 'Logged in by :'.
4. Verify buttons Refresh and Compose Mail are enabled.
5. Verify tab 'All Mails' is visible with Read and Delete buttons enabled; tab 'Unread Mails' visible with Read enabled; tab 'Sent Mails' visible.
6. Click Preview and repeat the same checks inside the preview.
7. Close the preview.

### `LandingPageTemplate.java`

`src/test/java/aicore/unit/app/template/LandingPageTemplate.java`

Class setup: @BeforeEach: log in as native admin. @AfterEach: log out (the created app is not deleted).

<a id="t-landingpagetemplate-landingpagetemplate-test"></a>

#### Landing Page template: content, resource links and editing the Explore link

- **Location:** `LandingPageTemplate#LandingPageTemplate_test`
- **Tags:** none
- **Needs:** a running AI Core instance + admin login; 'Landing Page' app template present in the Template Catalog (test is skipped otherwise); the browser must be able to reach the hard-coded URL https://workshop.cfg.deloitte.com/cfg-ai-demo/... (the test navigates there)
- **Summary:** Creates an app from the Landing Page template, verifies title, description, 'Explore' link and six Resource sections with 'Navigate' links, then edits the Explore link's destination URL and verifies navigation goes there.

**Steps**

1. Skip if the 'Landing Page' template is missing.
2. Create the app from the template (Clone, timestamped name); verify the name is non-empty.
3. Verify title 'Landing Page Title' and its description ('Drag and drop your content below ... Make your vision come to life!').
4. Verify the 'Explore' hyperlink points to SemossWeb/packages/client/dist; go back.
5. Verify the 'Resources' title and its Lorem ipsum description.
6. For Resource 1 through Resource 6: verify the title, the description 'Lorem ipsum ... tristique.', and that the 'Navigate' link points to SemossWeb/packages/client/dist; go back.
7. Click the 'Explore' link text, open Block Settings, fill the destination URL with https://workshop.cfg.deloitte.com/cfg-ai-demo/SemossWeb/packages/client/dist/#/login, click Save.
8. Reopen Block Settings and click 'Explore'.
9. Verify the current browser URL equals that login URL; then navigate back.

### `MultiPageTemplate.java`

`src/test/java/aicore/unit/app/template/MultiPageTemplate.java`

Class setup: @BeforeEach: log in as native admin. @AfterEach: delete the created app, log out.

<a id="t-multipagetemplate-multipagetemplate-test"></a>

#### Multi Page template: page links, navigation and dropping a chart

- **Location:** `MultiPageTemplate#MultiPageTemplate_test`
- **Tags:** none
- **Needs:** a running AI Core instance + admin login; 'Multi Page' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Creates an app from the Multi Page template, verifies the landing page and its two links, follows each link to the Resources and About pages, then drags an Area Chart onto the landing page and saves.

**Steps**

1. Skip if the 'Multi Page' template is missing.
2. Create the app from 'Multi Page' (Clone, timestamped name); verify the name is non-empty.
3. Verify the page tab 'page-1' and title block 'Landing Page'.
4. Verify hyperlinks 'Go to resources' and 'Go to About' are visible.
5. Click 'Go to resources'; verify the URL matches .../#/app/`<id>`/view/resources and the page title 'Resources'; go back.
6. Click 'Go to About'; verify the URL matches .../#/app/`<id>`/view/about and the page title 'About'; go back.
7. Open the Blocks panel, hover 'Area Chart', drag it onto the 'Landing Page'; verify the chart is visible.
8. Click Save.

### `NLPQueryToGridTemplate.java`

`src/test/java/aicore/unit/app/template/NLPQueryToGridTemplate.java`

Class setup: Class-level @Tag(needsLlm): the template turns a natural-language question into a query through the Llama model. @BeforeEach: log in as native admin. @AfterEach: delete the created app, log out.

<a id="t-nlpquerytogridtemplate-nlpquerytogridtemplate-test"></a>

#### NLP Query To Grid template: ask natural-language questions about the diabetes data

- **Location:** `NLPQueryToGridTemplate#NLPQueryToGridTemplate_test`
- **Tags:** `needsLlm (class-level)`
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP); Model/Llama3-70B-Instruct.zip (TestResources.LLAMA3_70B_INSTRUCT_ZIP) - ModelZIP.zip shares that engine id
- **Needs:** a running AI Core instance + admin login; uploaded test data Database/TestDatabase.zip and Model/ModelZIP.zip (registers the model 'Llama3-70B-Instruct', which must really answer prompts); LLM backing the model; 'NLP Query To Grid' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Uploads TestDatabase and the Llama3-70B-Instruct model, builds an app from the template, wires the model into its notebook, then asks 'people over the age 50' and 'people below the age 50' in the preview and checks every returned row's age satisfies the condition. Cleans up model, database and app.

**Steps**

1. Upload TestDatabase.zip as database 'TestDatabase' and verify an id is returned.
2. Home > main menu > Open Database; Home > main menu > Open Model.
3. If 'Llama3-70B-Instruct' is already listed in the model catalog, delete it; also remove any engine left over from the zip via the admin API (SemossApi.deleteEngineLeftFromZip).
4. Click Add Model > file upload icon > upload Model/ModelZIP.zip > Upload; verify the title 'Llama3-70B-Instruct' is shown.
5. Skip if the 'NLP Query To Grid' template is missing.
6. Create the app from the template (Clone, timestamped name); verify the name is non-empty.
7. Verify tab 'page-1' and title block 'Natural Language Query to Grid'; verify description 'Ask your query on the diabetes dataset'.
8. Open Notebooks, select notebook 'nlp-query', select model 'Llama3-70B-Instruct' for cell 'nlp-query-1'.
9. Click Run All cells; select page-1.
10. Open Preview; type 'people over the age 50' and click Fetch Data; verify all returned ages are above 50 (needs the LLM response).
11. Type 'people below the age 50', Fetch Data; verify all returned ages are below 50.
12. Click outside the preview popup to close it; click Save.
13. Delete the model 'Llama3-70B-Instruct' and the TestDatabase catalog (teardown deletes the app).

### `ReadDiabetesRecordTemplate.java`

`src/test/java/aicore/unit/app/template/ReadDiabetesRecordTemplate.java`

Class setup: @BeforeEach: log in as native admin, upload Database/TestDatabase.zip as 'TestDatabase', assert an id was returned. @AfterEach: delete both apps created by the test, delete the TestDatabase catalog, log out.

<a id="t-readdiabetesrecordtemplate-createappusingreaddiabetesrecordtemplate-test"></a>

#### Read Diabetes Record template: its on-page-load notebook reads TestDatabase, and the preview shows the record picked by its unique id

- **Location:** `ReadDiabetesRecordTemplate#CreateAppUsingReadDiabetesRecordTemplate_test`
- **Tags:** none
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** uploaded test data Database/TestDatabase.zip (diabetes table); a running AI Core instance + admin login; 'Read Diabetes Record' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Two checks on one TestDatabase upload using the Steps helper (first failure ends the test): the template's on-page-load notebook runs against TestDatabase, and the preview shows the record chosen by unique id 4.

**Steps**

1. Skip if the 'Read Diabetes Record' template is missing.
2. Step 1 'On-page-load notebook reads TestDatabase': create an app from the template, verify the name is non-empty.
3. Open Notebooks > query 'on-page-load'; select database TestDatabase; click Run cell; verify output is shown.
4. Step 2 'Preview shows the record picked by its unique id': create a second app from the template; verify the name.
5. Open Preview; select 4 in the 'Select Unique ID' dropdown.
6. Verify the shown record has unique id 4.

### `TemplateCrudSmokeTests.java`

`src/test/java/aicore/unit/app/template/TemplateCrudSmokeTests.java`

Class setup: @BeforeEach: log in as native admin. @AfterEach: if the app still exists, delete it; log out. Helpers: skip if the template is not in the Template Catalog; create an app from the template and verify the entered name; edit a title and Save; reopen the app from the App Library.

<a id="t-templatecrudsmoketests-testaskllmappcrud"></a>

#### TC02_Verify create, edit and delete of Ask LLM App

- **Location:** `TemplateCrudSmokeTests#testAskLlmAppCrud`
- **Tags:** none
- **Needs:** a running AI Core instance + admin login; 'Ask LLM' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Create an app from the Ask LLM template, rename its title, save and reopen it, then delete it.

**Steps**

1. Create the app from the 'Ask LLM' template; verify the entered name.
2. Verify page title 'Ask LLM'; click the title block and change it to 'Ask LLM - Edited'; click Save.
3. Home > main menu > Open App Library, search for the app and open it; verify the title 'Ask LLM - Edited'.
4. Delete the app via the App Library; verify it was deleted.

<a id="t-templatecrudsmoketests-testcustomframetovisualizationappcrud"></a>

#### TC04_Verify create, edit and delete of Custom Frame to Visualization App

- **Location:** `TemplateCrudSmokeTests#testCustomFrameToVisualizationAppCrud`
- **Tags:** none
- **Needs:** a running AI Core instance + admin login; 'Custom Frame to Visualization' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Create an app from the Custom Frame to Visualization template, rename its heading, save and reopen it, then delete it.

**Steps**

1. Create the app from the 'Custom Frame to Visualization' template; verify the entered name.
2. Verify heading 'Create Pandas Frame Help Guide'; click it, open Block Settings and change the title to 'Create Pandas Frame Help Guide - Edited'; click Save.
3. Reopen the app from the App Library; verify the heading 'Create Pandas Frame Help Guide - Edited'.
4. Delete the app; verify it was deleted.

<a id="t-templatecrudsmoketests-testgmailappcrud"></a>

#### TC06_Verify create, edit and delete of Gmail App

- **Location:** `TemplateCrudSmokeTests#testGmailAppCrud`
- **Tags:** none
- **Needs:** a running AI Core instance + admin login; 'Gmail' app template present in the Template Catalog (test is skipped otherwise). No real Gmail account used
- **Summary:** Create an app from the Gmail template, rename its heading, save and reopen it, then delete it.

**Steps**

1. Create the app from the 'Gmail' template; verify the entered name.
2. Verify heading 'Gmail'; click it, open Block Settings and change it to 'Gmail - Edited'; click Save.
3. Reopen the app from the App Library; verify heading 'Gmail - Edited'.
4. Delete the app; verify it was deleted.

### `UpdateDiabetesRecordTemplate.java`

`src/test/java/aicore/unit/app/template/UpdateDiabetesRecordTemplate.java`

Class setup: @BeforeEach: log in as native admin, upload Database/TestDatabase.zip as 'TestDatabase', assert an id was returned, open the database's Metadata tab. @AfterEach: delete the app and the TestDatabase catalog, log out.

<a id="t-updatediabetesrecordtemplate-updatediabetesrecordtemplateexisting-test"></a>

#### Update Diabetes Record template: update a record from the preview and find it by query

- **Location:** `UpdateDiabetesRecordTemplate#UpdateDiabetesRecordTemplateExisting_test`
- **Tags:** none
- **Locks:** Database/TestDatabase.zip (TestResources.TEST_DATABASE_ZIP)
- **Needs:** uploaded test data Database/TestDatabase.zip (diabetes table); a running AI Core instance + admin login; 'Update Diabetes Record' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Creates an app from the template, updates a record through the preview form, then runs a SQL query in the notebook to confirm the updated values.

**Steps**

1. Skip if the 'Update Diabetes Record' template is missing.
2. Create the app from the template (Clone, timestamped name); verify the name is non-empty.
3. Open Preview; select 4 in the unique-row-id dropdown.
4. Fill ID=16767, AGE=35, GENDER=Male, LOCATION=Pune; click 'Update'; verify the success message 'true'; close the preview.
5. Open Notebooks > query 'update-diabetes-record'; select database TestDatabase; run the cell; verify output.
6. Replace the SQL with "SELECT \* from diabetes WHERE ID=16767 AND AGE=35 AND LOCATION='Pune' AND GENDER='Male'" and run it.
7. Verify the result shows AGE=35, LOCATION=Pune, GENDER=Male.

### `VariableGuideTemplate.java`

`src/test/java/aicore/unit/app/template/VariableGuideTemplate.java`

Class setup: @BeforeEach: log in as native admin. @AfterEach: delete the created app, log out.

<a id="t-variableguidetemplate-variableguidetemplate-test"></a>

#### Variables Guide template: block fonts and sizes, then drop a chart

- **Location:** `VariableGuideTemplate#VariableGuideTemplate_test`
- **Tags:** none
- **Needs:** a running AI Core instance + admin login; 'Variables Guide' app template present in the Template Catalog (test is skipped otherwise)
- **Summary:** Creates an app from the Variables Guide template, checks its page/title/description, changes font style and size on four variable blocks and verifies each, then drags an Area Chart onto the page and saves.

**Steps**

1. Skip if the 'Variables Guide' template is missing.
2. Create the app from the template (Clone, timestamped name); verify the name is non-empty.
3. Verify tab 'page-1' and title block 'Variables Example'; verify the description 'This is an app used to help you understand the usage of our variables within our drag and drop app builder'.
4. Click block 'Engine Variables' (verify its Font Style and Size options appear); set font Arial, size 48; verify.
5. Click block 'Data Structure Variables'; set font Roboto, size 38; verify.
6. Click block 'Block Variables'; set font Times New Roman, size 28; verify.
7. Click block 'Notebook Variables'; set font Georgia, size 18; verify.
8. Open the Blocks panel, hover 'Area Chart', drag it onto 'Variables Example'; verify the chart is visible.
9. Click Save.

### `VisualizeCSVTemplate.java`

`src/test/java/aicore/unit/app/template/VisualizeCSVTemplate.java`

Class setup: @BeforeEach: log in as native admin. @AfterEach: delete the created app, log out.

<a id="t-visualizecsvtemplate-visualizecsvtemplate-test"></a>

#### Visualize CSV template: content check and rename title

- **Location:** `VisualizeCSVTemplate#VisualizeCSVTemplate_test`
- **Tags:** none
- **Needs:** a running AI Core instance + admin login; 'Visualize CSV' app template present in the Template Catalog (test is skipped otherwise). No CSV is uploaded
- **Summary:** Creates an app from the Visualize CSV template, verifies its title and subtitle, saves, reopens from the App Library, edits the title in Block Settings and verifies the new title.

**Steps**

1. Skip if the 'Visualize CSV' template is missing.
2. Create the app from the template (Clone, timestamped name).
3. Verify heading 'Visualize data from upload' and subtitle 'This app allows you to upload a CSV file shows data from it in our dynamic data grid'.
4. Click Save; Home > main menu > Open App Library, search for the app and open it.
5. Verify heading 'Visualize data from upload'; click Edit.
6. Click the heading, open Block Settings, change the title to 'Visualize data from upload - Edited'; click Save.
7. Verify the heading now reads 'Visualize data from upload - Edited'.

<a id="section-3"></a>

## Section 3: SourceHygieneTests + unit/automation + unit/database + unit/documentation — 50 tests in 40 files

Notes for this section \* All browser tests extend AbstractPlaywrightTestBase (Playwright extension + resource-upload-lock extension, one browser Page per test, PER_CLASS lifecycle). loginNativeAdmin = native admin user, loginAdmin = the configured admin user, loginAuthor / loginEditor / loginReadOnly = the author, editor and read-only test users (must exist on the server). \* Documentation tests (everything under unit/documentation, tagged "documentation") take screenshots for the product docs. Every documentation class is annotated @ExtendWith(DocumentationVersionCondition): the whole class is DISABLED (skipped) when the server version read from api/config equals the configured current_version (docs are only captured for a new version); each test's @BeforeEach also does an Assumptions check on the version shown in the user-account menu. Screenshots are written to a baseline folder (img/...) and completeAndCompare(...) compares them with the previous version's baseline; they do not assert on pixels, so these tests pass as long as the UI walk-through works. \* unit/documentation/DocumentationScreenshots.java is a helper class (screenshot capture + highlight + compare wrapper); it contains no tests and is not listed below. \* "Steps.run(...)" tests run several former separate tests as ordered sections; the first failing section ends the test.

### `SourceHygieneTests.java`

`src/test/java/aicore/unit/SourceHygieneTests.java`

Class setup: none. Plain JUnit class, no browser, no server and no login; it scans the Java sources of the repository (run from the repo root) for mistakes that only show up as hung or flaky runs.

<a id="t-sourcehygienetests-nopagepauseleftinsources"></a>

#### noPagePauseLeftInSources

- **Location:** `SourceHygieneTests#noPagePauseLeftInSources`
- **Tags:** none
- **Needs:** none beyond the repository sources (no AI Core instance, no login)
- **Summary:** Fails if any Java source still calls Playwright's page.pause(), which opens the inspector and hangs a headed run until someone resumes it.

**Steps**

1. Walk every .java file under src/main/java and src/test/java.
2. Search each file for a line containing ".pause()" that is not a comment line.
3. Verify the list of offending files is empty.

<a id="t-sourcehygienetests-nopatternquoteinplaywrightpatterns"></a>

#### noPatternQuoteInPlaywrightPatterns

- **Location:** `SourceHygieneTests#noPatternQuoteInPlaywrightPatterns`
- **Tags:** none
- **Needs:** none beyond the repository sources (no AI Core instance, no login)
- **Summary:** Fails if Pattern.quote(...) is passed to a Playwright text matcher (hasText, containsText, hasValue, hasURL, setName, ...), because Playwright runs it as a JavaScript regex that has no \Q...\E and would never match.

**Steps**

1. Walk every .java file under src/main/java and src/test/java.
2. Strip block and line comments, then split the code into statements at ';'.
3. Flag a file if any statement contains "Pattern.quote(" and also a Playwright matcher call (hasText, containsText, hasValue, hasAttribute, hasURL, hasTitle, hasAccessibleName, setHasText, setHasNotText, setName).
4. Verify no file is flagged (message tells to use CommonUtils.escapeForJsRegex).

<a id="t-sourcehygienetests-everyfixedsleepisexplained"></a>

#### everyFixedSleepIsExplained

- **Location:** `SourceHygieneTests#everyFixedSleepIsExplained`
- **Tags:** none
- **Needs:** none beyond the repository sources (no AI Core instance, no login)
- **Summary:** Fails if a fixed sleep (waitForTimeout or Thread.sleep) is not justified by a comment on the same line or the line above.

**Steps**

1. Walk every .java file under src/main/java and src/test/java.
2. For each line (ignoring text after //, and javadoc '\*' lines) that contains ".waitForTimeout(" or "Thread.sleep(", check the line itself contains "//" or the previous line starts with "//".
3. Collect file:line of unexplained sleeps.
4. Verify the list is empty.

<a id="t-sourcehygienetests-sharedzipuploadsarelocked"></a>

#### sharedZipUploadsAreLocked

- **Location:** `SourceHygieneTests#sharedZipUploadsAreLocked`
- **Tags:** none
- **Needs:** none beyond the repository sources (no AI Core instance, no login)
- **Summary:** Checks that every test in a class which uploads a shared test zip (fixed engine id) holds the matching @ResourceUploadLock, so parallel test classes cannot delete each other's engine.

**Steps**

1. Walk every .java file under src/test/java/aicore/unit.
2. In each file find calls to uploadDatabaseZip / uploadModelZip / uploadCatalogZip / uploadEngineZip and collect the TestResources.\*_ZIP constants they use.
3. Find every method annotated @Test, @ParameterizedTest or @RepeatedTest in that file.
4. For each such test and each zip constant, require "@ResourceUploadLock(`<constant>`)" among the method's annotations.
5. Verify no test is missing a lock.

<a id="t-sourcehygienetests-noinstancepageclasses"></a>

#### noInstancePageClasses

- **Location:** `SourceHygieneTests#noInstancePageClasses`
- **Tags:** none
- **Needs:** none beyond the repository sources (no AI Core instance, no login)
- **Summary:** Enforces the single page-object layer: everything under src/main/java/aicore/pages must be a static ...Utils class (only CommonSelectors and AbstractBasePage are exempt).

**Steps**

1. List all .java files under src/main/java/aicore/pages.
2. Drop files whose name ends with "Utils.java" and the allowed CommonSelectors.java and AbstractBasePage.java.
3. Verify nothing remains.

<a id="t-sourcehygienetests-everytestpackagerunsinagroupsuite"></a>

#### everyTestPackageRunsInAGroupSuite

- **Location:** `SourceHygieneTests#everyTestPackageRunsInAGroupSuite`
- **Tags:** none
- **Needs:** none beyond the repository sources (no AI Core instance, no login)
- **Summary:** `mvn test` only runs the \*GroupSuite classes, so this verifies every package/class directly under aicore.unit is selected by a suite and each suite will pick up all class names.

**Steps**

1. Read the annotations of CatalogGroupSuite, AppGroupSuite, PlatformGroupSuite and DocumentationGroupSuite.
2. Verify each suite has @IncludeClassNamePatterns containing ".\*".
3. Collect all @SelectPackages and @SelectClasses entries of the four suites.
4. List the entries of src/test/java/aicore/unit (directories -> package name, files -> class name).
5. Verify every entry is selected by some suite.

### `AutomationDatabaseRowDeleteTests.java`

`src/test/java/aicore/unit/automation/AutomationDatabaseRowDeleteTests.java`

Class setup: @BeforeEach logs in as the native admin and creates an H2 database (named "Automation CSV db`<timestamp>`") with a DIABETES table from Database/diabetes.csv through the SEMOSS API (not the UI). @AfterEach deletes the automation if the test stopped before deleting it, deletes the database, and logs out.

<a id="t-automationdatabaserowdeletetests-querydeleteandqueryagain"></a>

#### Automation queries a row, deletes it, and the row is gone on the next query

- **Location:** `AutomationDatabaseRowDeleteTests#queryDeleteAndQueryAgain`
- **Tags:** none
- **Needs:** Native admin login; src/test/resources/data/Database/diabetes.csv (imported through the API); the Automation feature of the platform. No LLM, no BI app.
- **Summary:** Builds an automation (Start -> Query database -> Delete database rows -> Query database) against the diabetes CSV database, runs it, and checks the first query returns exactly the targeted row, the second query returns nothing, and that the automation can be deleted from its settings.

**Steps**

1. Open the main menu and click Open Automation.
2. Create a new automation named "Automation delete row `<timestamp>`" (id is remembered).
3. After the Start node add a "Query database" step and configure it with the test database and the SQL SELECT \* FROM DIABETES WHERE GLUCOSE = 148 AND BLOODPRESSURE = 72 AND AGE = 50.
4. After it add a "Delete database rows" step configured with the same database and DELETE FROM DIABETES WHERE GLUCOSE = 148 AND BLOODPRESSURE = 72 AND AGE = 50.
5. After that add a second "Query database" step with the same SELECT.
6. Save the automation and run it.
7. In the run details read the output rows of step 2 (the first query; steps are numbered from Start = 1). Verify exactly 1 row came back with GLUCOSE=148, BLOODPRESSURE=72, AGE=50.
8. Read the output rows of step 4 (the second query) and verify it is empty.
9. Delete the automation from its settings and verify no app with that name remains.

### `AllDatabasePageTests.java`

`src/test/java/aicore/unit/database/AllDatabasePageTests.java`

Class setup: @BeforeEach logs in as native admin, uploads Database/TestDatabase.zip through the API (name "TestDatabase"), then on the database page edits the metadata: adds tags "embeddings" and "Test1", domains "SAP" and "AI", data classifications "IP" and "PHI", data restrictions "IP Allowed" and "PII Allowed", and submits. @AfterEach logs in again, deletes the database, logs out.

<a id="t-alldatabasepagetests-testcatalogcardandfilters"></a>

#### testCatalogCardAndFilters

- **Location:** `AllDatabasePageTests#testCatalogCardAndFilters`
- **Tags:** none
- **Locks:** @ResourceUploadLock(Database/TestDatabase.zip)
- **Needs:** Native admin login; src/test/resources/data/Database/TestDatabase.zip. No LLM, no BI app.
- **Summary:** On the Database catalog, verifies the TestDatabase card (id, tags, created date, lock/bookmark/delete icons) and that each catalog filter value set in setup (tag, domain, classification, restriction) filters the list to the database.

**Steps**

1. Open the main menu, click Open Database, search the catalog for "TestDatabase" and verify the name shows in the catalog.
2. Verify the catalog id is displayed on the card.
3. Verify the card's tags equal [embeddings, Test1].
4. Verify the created date is visible on the card.
5. Verify the icons "lock", "bookmark" and "delete" are visible on the card.
6. For each filter row - Tag: "embeddings, Test1"; Domain: "SAP, AI"; Data Classification: "IP, PHI"; Data Restrictions: "IP Allowed, PII Allowed" - apply each value alone in the catalog filter, verify TestDatabase is listed, then de-select it before the next value.

### `AllDatabaseSortTests.java`

`src/test/java/aicore/unit/database/AllDatabaseSortTests.java`

Class setup: @BeforeEach logs in as native admin, opens Database catalog and uploads two databases through the API: TestDatabase.zip and diabetes.zip, then returns to the Database catalog. @AfterEach logs in, deletes both databases, logs out.

<a id="t-alldatabasesorttests-testnameanddatecreatedsort"></a>

#### testNameAndDateCreatedSort

- **Location:** `AllDatabaseSortTests#testNameAndDateCreatedSort`
- **Tags:** none
- **Locks:** @ResourceUploadLock(Database/TestDatabase.zip), @ResourceUploadLock(Database/diabetes.zip)
- **Needs:** Native admin login; TestDatabase.zip and diabetes.zip test data. No LLM, no BI app.
- **Summary:** Verifies the Database catalog sort order: by name (default) ascending/descending, then by Date Created ascending/descending.

**Steps**

1. Click sort order "Ascending"; read the catalog item names and verify they are in case-insensitive ascending order.
2. Click "Descending"; verify the names are in descending order.
3. Select Sort By "Date Created".
4. Click "Ascending"; read the created dates and verify ascending order.
5. Click "Descending"; verify descending order.

### `DatabaseAccessControlPageTests.java`

`src/test/java/aicore/unit/database/DatabaseAccessControlPageTests.java`

Class setup: @BeforeEach logs in as native admin, uploads TestDatabase.zip through the API, opens the Database catalog, searches "TestDatabase" and opens its page. @AfterEach deletes the database and logs out.

<a id="t-databaseaccesscontrolpagetests-testlockdatabase"></a>

#### testLockDatabase

- **Location:** `DatabaseAccessControlPageTests#testLockDatabase`
- **Tags:** none
- **Locks:** @ResourceUploadLock(Database/TestDatabase.zip)
- **Needs:** Native admin login; TestDatabase.zip test data. No LLM, no BI app.
- **Summary:** Verifies a new database shows access status "Private" in the catalog and, after the owner makes it public in Access Control, shows "Global".

**Steps**

1. Open the main menu > Open Database, search "TestDatabase", verify it is listed.
2. Hover the engine access-status icon and verify its tooltip is "Private".
3. Open the database, go to Access Control and click the "make catalog public" switch.
4. Go back to Database catalog, search "TestDatabase", verify it is listed.
5. Hover the access-status icon and verify the tooltip is "Global".

### `DatabaseSpecificPageTests.java`

`src/test/java/aicore/unit/database/DatabaseSpecificPageTests.java`

Class setup: @BeforeEach logs in as native admin, creates an H2 database "CSV db`<timestamp>`" from diabetes.csv through the API, opens it from the Database catalog (search + click) and verifies its title. @AfterEach deletes the database and logs out.

<a id="t-databasespecificpagetests-testdatabasepage"></a>

#### Database page: overview, usage, query tab (run query, columns, search, reset, refresh, collapse), metadata tab, export, tools after MCP generation, and tags edit

- **Location:** `DatabaseSpecificPageTests#testDatabasePage`
- **Tags:** `smoke`
- **Needs:** Native admin login; diabetes.csv test data. No LLM (MCP generation just lists tools), no BI app. Export needs the browser download to work.
- **Summary:** One database, twelve ordered checks of its own page. Each section reopens the database page first; the first failing section ends the test.

**Steps**

1. Overview: open Overview tab; verify the description shows "None".
2. Usage: open Usage tab; verify examples "How to use in REST via Pixel", "How to use in Python", "How to use with LangChain API" and "How to use in Java" are present.
3. Run query: open Query tab, enter SELECT AGE, BMI from DIABETES , click Run; verify result headers are [AGE, BMI].
4. View all columns: Overview then Query tab; verify the column browser lists Age, BMI, BloodPressure, DIABETES_UNIQUE_ROW_ID, DiabetesPedigreeFunction, Glucose, Insulin, Outcome, Pregnancies, SkinThickness in that order.
5. Search columns: in Query tab search for "BMI"; verify the column is visible.
6. Reset query: enter the query, click Reset; verify the query field is empty.
7. Refresh database structure: click the refresh button for data columns; verify the structure is shown again.
8. Collapse and expand: click "Collapse all", verify all columns collapsed and button reads "Expand all"; expand the DIABETES table arrow, verify the button reads "Collapse all"; collapse all again and verify.
9. Metadata tab: click Refresh, select table DIABETES in the Sync dropdown, Apply, verify metadata, click Save.
10. Export: click Export; verify the downloaded file exists and its name contains the database id.
11. Tools after MCP generation: open the MCP tab, click Generate MCP, verify toast "MCP generated"; verify tool "Get Database Table Structure" with parameter [database] and tool "Sql Query" with parameters [database, limit, query, commit].
12. Edit metadata tags: click the edit icon, enter tag "embeddings", submit; verify the tag is listed.

### `AddDatabaseFormValidationTests.java`

`src/test/java/aicore/unit/database/add/AddDatabaseFormValidationTests.java`

Class setup: @BeforeEach logs in as native admin; @AfterEach logs out. Nothing is created.

<a id="t-adddatabaseformvalidationtests-testadddatabasepageandforms"></a>

#### Add database page: option grid with icons, option search, and the sections and mandatory fields of every connection and file upload form

- **Location:** `AddDatabaseFormValidationTests#testAddDatabasePageAndForms`
- **Tags:** none
- **Needs:** Native admin login. No LLM, no BI app, no external database (forms are only inspected).
- **Summary:** Validates the Add Database page: the option grid (with icons) and the option search for both groups, then for every connection type and the CSV/TSV/Excel file upload types the sections shown and which fields are mandatory.

**Steps**

1. Section "Option grid and search": open main menu > Open Database > Add Database; verify the search bar is visible.
2. Verify group "File Uploads" shows options CSV, Excel, TSV, SQLite, H2, Neo4J, Tinker and group "Connections" shows Aster, Athena, BigQuery, Cassandra, Clickhouse, Databricks, DataStax, DB2, Derby, Elastic Search, H2, Hive, Impala, MariaDB, MySQL, Open Search, Oracle, Phoenix, Postgres, Redshift, SAP Hana, SEMOSS, Snowflake, SQL Server, SQLITE, Teradata, Tibco, Trino - each with its icon.
3. Search for each option name and verify it appears.
4. Section "Connection and file upload forms": for every form case below, reopen the Add Database page (file uploads: switch to the "file uploads" tab), select the type, then verify each listed field is visible under its section and each mandatory field is marked mandatory. Cases (parameter values): connection types Aster, Athena, BigQuery, Cassandra, Clickhouse, Databricks, DataStax, DB2, Derby, Elastic Search, H2, Hive, Impala, MariaDB, MySQL, Open Search, Oracle, Phoenix, Postgres, Redshift, SAP Hana, SEMOSS, Snowflake, SQL Server, SQLITE, Teradata, Tibco, Trino (sections General / Settings / Credentials / Advanced Settings as applicable; e.g. Catalog Name + Host Name mandatory for most, Athena: Catalog Name, Output, Access Key, Secret Key; BigQuery: Catalog Name, Project, OAuth Type; H2: Catalog Name, Host Name, Schema, JDBC Url; SEMOSS: also Project Id, Insight Id, Endpoint, Protocol), and file upload types CSV, TSV, Excel (sections General: database name/description/tag; Database: database type, metamodel type; mandatory: name, database type, metamodel type).

### `AddDatabaseTests.java`

`src/test/java/aicore/unit/database/add/AddDatabaseTests.java`

Class setup: @BeforeEach logs in as native admin, opens main menu > Open Database > Add Database and verifies the search bar. @AfterEach deletes any database the test created (by id) and logs out.

<a id="t-adddatabasetests-testaddh2andsqlite"></a>

#### Add H2 and SQLite Databases

- **Location:** `AddDatabaseTests#testAddH2AndSQLite`
- **Tags:** none
- **Needs:** Native admin login; local sample database files src/test/resources/data/Database/H2 (H2.mv.db with a DIABETES table) and Database/sqlite.db, reachable by the server process (JDBC url points into the repo's test resources, so the server must run on the same machine / see that path). No LLM, no BI app.
- **Summary:** Creates an H2 and a SQLite database through the Connections form, imports them, verifies they appear in the catalog, then deletes them.

**Steps**

1. H2: select connection type "H2"; enter catalog name "h2 test`<timestamp>`", host "localhost", clear the port, schema "PUBLIC", user "sa"; build the JDBC URL (verify it starts with jdbc:h2 and ends with /src/test/resources/data/Database/H2) and enter it.
2. Click Connect, then Apply (tables) and Import Database.
3. Open main menu > Open Database, search the name, open it, verify the database title, copy the id.
4. Delete the database via navigate-and-delete.
5. SQLite: go to the home page, open Add Database again and verify the search bar.
6. Select "SQLITE"; catalog name "SqliteDB test`<timestamp>`", host "localhost", clear port; build JDBC URL (starts jdbc:sqlite, ends /src/test/resources/data/Database/sqlite.db) and enter it.
7. Click Connect, Apply, Import Database; reopen from the catalog, verify the title, copy the id and delete the database.

<a id="t-adddatabasetests-testaddzip"></a>

#### Add Shared Zip Database

- **Location:** `AddDatabaseTests#testAddZip`
- **Tags:** none
- **Locks:** @ResourceUploadLock(Database/TestDatabase.zip)
- **Needs:** Native admin login; TestDatabase.zip test data. No LLM, no BI app.
- **Summary:** Uploads TestDatabase.zip through the Add Database page UI and verifies it is created, then deletes it.

**Steps**

1. Open Database catalog and delete an existing "TestDatabase" if there is one.
2. Click Add Database, click the file upload icon, choose Database/TestDatabase.zip and click Upload.
3. Navigate to the database via the catalog and copy its id (verifies it was created).
4. Delete the database via navigate-and-delete.

### `AddFileUploadDatabaseTests.java`

`src/test/java/aicore/unit/database/add/AddFileUploadDatabaseTests.java`

Class setup: @BeforeEach logs in as native admin, opens main menu > Open Database > Add Database and switches to the "file uploads" tab. @AfterEach deletes by name any database the test created and logs out.

<a id="t-addfileuploaddatabasetests-testaddexcelflattable"></a>

#### testAddExcelFlatTable

- **Location:** `AddFileUploadDatabaseTests#testAddExcelFlatTable`
- **Tags:** none
- **Needs:** Native admin login; src/test/resources/data/Database/Database.xlsx. No LLM, no BI app.
- **Summary:** Uploads an Excel file as an H2 database using the flat-table metamodel and verifies the database is created.

**Steps**

1. Select file type "Excel"; enter database name "Excel db`<timestamp>`".
2. Select database type "h2" and metamodel type "asFlatTable".
3. Upload Database/Database.xlsx and click Connect.
4. Verify the columns are editable, click Import.
5. Verify the database title is shown; copy the database id.
6. Delete the database.

<a id="t-addfileuploaddatabasetests-testaddcsvflattable"></a>

#### testAddCSVFlatTable

- **Location:** `AddFileUploadDatabaseTests#testAddCSVFlatTable`
- **Tags:** none
- **Needs:** Native admin login; src/test/resources/data/Database/diabetes.csv. No LLM, no BI app.
- **Summary:** Uploads diabetes.csv as an H2 database with the flat-table metamodel and verifies the database is created.

**Steps**

1. In file uploads select file type CSV (derived from the file extension); enter name "CSV db`<timestamp>`"; select database type "h2" and metamodel "asFlatTable".
2. Upload Database/diabetes.csv, click Connect.
3. Verify the columns are editable, click Import.
4. Verify the database title; copy the database id.
5. Delete the database.

<a id="t-addfileuploaddatabasetests-testaddtsvflattable"></a>

#### testAddTSVFlatTable

- **Location:** `AddFileUploadDatabaseTests#testAddTSVFlatTable`
- **Tags:** none
- **Needs:** Native admin login; src/test/resources/data/Database/Employee.tsv. No LLM, no BI app.
- **Summary:** Uploads a TSV file as an H2 database with the flat-table metamodel (RDF no longer offers flat table) and verifies the database is created.

**Steps**

1. Select file type "TSV"; name "TSV db`<timestamp>`"; database type "h2"; metamodel "asFlatTable".
2. Upload Database/Employee.tsv, click Connect.
3. Verify the columns are editable, click Import.
4. Verify the database title; copy the database id.
5. Delete the database.

<a id="t-addfileuploaddatabasetests-testaddcsvsuggestedmetamodel"></a>

#### testAddCSVSuggestedMetamodel

- **Location:** `AddFileUploadDatabaseTests#testAddCSVSuggestedMetamodel`
- **Tags:** none
- **Needs:** Native admin login; src/test/resources/data/Database/diabetes.csv. No LLM, no BI app.
- **Summary:** Uploads a CSV as an RDF database with the suggested metamodel and saves it.

**Steps**

1. Select file type "CSV"; name "CSV db`<timestamp>`"; database type "rdf"; metamodel "asSuggestedMetaModel".
2. Upload Database/diabetes.csv, click Connect.
3. Verify the columns are editable (no deeper column/type validation, noted as TODO).
4. Click Save.
5. Verify the database title; copy the database id.
6. Delete the database.

<a id="t-addfileuploaddatabasetests-testaddtsvsuggestedmetamodeleditrelationship"></a>

#### testAddTSVSuggestedMetamodelEditRelationship

- **Location:** `AddFileUploadDatabaseTests#testAddTSVSuggestedMetamodelEditRelationship`
- **Tags:** none
- **Needs:** Native admin login; src/test/resources/data/Database/Employee.tsv. No LLM, no BI app.
- **Summary:** Uploads a TSV as an RDF database with the suggested metamodel and exercises the metamodel editor controls (relationship creation) before saving.

**Steps**

1. Select file type "TSV"; name "TSV db`<timestamp>`"; database type "rdf"; metamodel "asSuggestedMetaModel".
2. Upload Database/Employee.tsv, click Connect.
3. Verify the table name "Employee" is shown and the columns are editable.
4. Verify the full-screen, select-table and reset buttons are present.
5. Verify creating a relationship with parent "JOB ID" and child "EMPLOYEE ID" works, and the Add button, relationship Save button, Cancel button and main Save button are present.
6. Click Save.
7. Verify the database title; copy the database id.
8. Delete the database.

### `DatabaseCatalogAuthorPermissionTests.java`

`src/test/java/aicore/unit/database/permissions/DatabaseCatalogAuthorPermissionTests.java`

Class setup: Class-level tag regression. @BeforeEach clears tracked catalogs, logs in as the AUTHOR user and uploads TestDatabase.zip through the API. @AfterEach deletes tracked catalogs (unless the test itself deleted the database) and logs out.

<a id="t-databasecatalogauthorpermissiontests-permissions"></a>

#### Database Catalog - Author - View tabs, Edit SMSS, Member setting, Export; Add and Delete editor and read Member; Delete Database

- **Location:** `DatabaseCatalogAuthorPermissionTests#permissions`
- **Tags:** `regression`
- **Locks:** @ResourceUploadLock(Database/TestDatabase.zip)
- **Needs:** Author test user; TestDatabase.zip. No LLM, no BI app.
- **Summary:** As an author (owner) of a database verifies the tabs and controls available, adding and removing editor and read members, and that the author can delete the database. Three ordered sections, each re-logging in as author and opening the database page.

**Steps**

1. Section 1: verify author can view the Overview, Metadata, Usage, Settings (access control) and SMSS tabs and the Export option (header Actions menu opened then closed with Escape).
2. Open the SMSS tab and verify the "Edit SMSS" button is visible.
3. Open Access Control and verify the "Add Member" button is visible.
4. Section 2: open Access Control; for roles "Editor" then "Read": click Add Members, add a member with that role, search the member list for that role, delete the added member.
5. Section 3: open Access Control, click Delete on the catalog and verify the delete succeeds (no permission error).

### `DatabaseCatalogEditorPermissionTests.java`

`src/test/java/aicore/unit/database/permissions/DatabaseCatalogEditorPermissionTests.java`

Class setup: Class-level tag regression. @BeforeEach clears tracked catalogs, logs in as AUTHOR, uploads TestDatabase.zip through the API, opens Access Control > Add Members and adds the Editor user as "Editor", logs out, logs in as EDITOR, opens Database catalog and searches "TestDatabase". @AfterEach deletes tracked catalogs and logs out.

<a id="t-databasecatalogeditorpermissiontests-permissions"></a>

#### Database Catalog - Editor - View Overview,Usage,Metadata,Access Control; not SMSS,Edit SMSS,Delete; Add and Delete read Member

- **Location:** `DatabaseCatalogEditorPermissionTests#permissions`
- **Tags:** `regression`
- **Locks:** @ResourceUploadLock(Database/TestDatabase.zip)
- **Needs:** Author test user and Editor test user; TestDatabase.zip. No LLM, no BI app.
- **Summary:** As an editor verifies which tabs are visible/hidden, that Delete is not offered, and that the editor can add and remove a read member. Two ordered sections.

**Steps**

1. Section 1 (as editor, Database catalog searched for TestDatabase): open the database; verify the Overview, Usage, Metadata and Settings (access control) tabs are visible and the SMSS tab and Edit SMSS button are not.
2. Verify the Settings > "Dangerous" section (delete) is not available to the editor.
3. Return to the Database catalog, search TestDatabase and verify it is still listed.
4. Log out and log in as author.
5. Section 2 (as editor again): open the database, open Access Control, click Add Members and add a member with role "Read", search the member list for "Read" and delete the member.
6. Log out and log in as author.

### `DatabaseCatalogReadOnlyPermissionTests.java`

`src/test/java/aicore/unit/database/permissions/DatabaseCatalogReadOnlyPermissionTests.java`

Class setup: Class-level tag regression. @BeforeEach clears tracked catalogs, logs in as AUTHOR, uploads TestDatabase.zip through the API, opens Access Control > Add Members and adds the read-only user as "Read", logs out, logs in as READ-ONLY user, opens Database catalog and searches "TestDatabase". @AfterEach deletes tracked catalogs and logs out.

<a id="t-databasecatalogreadonlypermissiontests-readonlypermissions"></a>

#### Database Catalog - Read - View Overview,Usage,Metadata; not SMSS,Edit SMSS,Access Control,Member setting,Delete

- **Location:** `DatabaseCatalogReadOnlyPermissionTests#readOnlyPermissions`
- **Tags:** `regression`
- **Locks:** @ResourceUploadLock(Database/TestDatabase.zip)
- **Needs:** Author test user and Read-only test user; TestDatabase.zip. No LLM, no BI app.
- **Summary:** As a read-only member verifies only Overview, Usage and Metadata are available, with no SMSS, Edit SMSS, Settings/Access Control, Add Member or Delete.

**Steps**

1. Open TestDatabase from the search results.
2. Verify Overview, Usage and Metadata tabs are visible.
3. Verify the SMSS tab and Edit SMSS button are not visible.
4. Verify the Settings tab (Access Control, member setting, delete) is not visible.
5. Verify the Add Member button is not visible.
6. Log out and log in as author.

### `ConstructAnAgentAppDocumentationTests.java`

`src/test/java/aicore/unit/documentation/ConstructAnAgentAppDocumentationTests.java`

Class setup: Tag documentation; disabled when the server is at current_version. @BeforeEach logs in as admin and skips when the version matches. @AfterEach goes home, deletes a tracked app if any and logs out.

<a id="t-constructanagentappdocumentationtests-constructanagentappdocumentation"></a>

#### Construct an Agent App Documentation

- **Location:** `ConstructAnAgentAppDocumentationTests#constructAnAgentAppDocumentation`
- **Tags:** `documentation`
- **Locks:** none (conditionally disabled by DocumentationVersionCondition)
- **Needs:** Admin login. No LLM, no BI app.
- **Summary:** Captures the "Construct an agent" tile of the Create New App page (baseline folder RAG).

**Steps**

1. Open main menu > App Library, click Create New App.
2. Screenshot "ConstructAnAgent" highlighting the "Construct an agent" app-type tile (including its Get Started button); compare as "ConstructAnAgent Overview".

### `HomePageDocumentationTests.java`

`src/test/java/aicore/unit/documentation/HomePageDocumentationTests.java`

Class setup: Tag documentation; disabled at current_version. @BeforeEach logs in as admin and skips on version match; @AfterEach goes home and logs out.

<a id="t-homepagedocumentationtests-homepagedocumentation"></a>

#### Home Page Documentation

- **Location:** `HomePageDocumentationTests#homePageDocumentation`
- **Tags:** `documentation`
- **Needs:** Admin login. No LLM, no BI app.
- **Summary:** Captures the open main menu (sidebar) with the Vector button highlighted.

**Steps**

1. Open the main menu.
2. Screenshot "HomeMenu" highlighting the sidebar and the "Vector" button; compare as "Home Page".

### `AgentBuilderAppDocumentationTests.java`

`src/test/java/aicore/unit/documentation/buildingapps/AgentBuilderAppDocumentationTests.java`

Class setup: Tag documentation; disabled at current_version. @BeforeEach logs in as native admin, skips on version match and creates a model through the UI: Open Model > Add Model > type OpenAI > model GPT-4.1 > catalog name "Model`<timestamp>`" > OpenAI key "Test@1234" (a dummy key) > Create; verifies toast "Successfully added LLM to catalog" and the title. @AfterEach goes home, deletes the created app and the model catalog, logs out.

<a id="t-agentbuilderappdocumentationtests-agentbuilderdocumentation"></a>

#### Agent builder app options, Prompt context, Setting Prompt and Create App screenshots

- **Location:** `AgentBuilderAppDocumentationTests#agentBuilderDocumentation`
- **Tags:** `documentation`
- **Needs:** Native admin login. The model uses a dummy OpenAI key, never called, so no working LLM is required. No BI app.
- **Summary:** Captures the agent-builder documentation screens: app building options, the prompt context highlight, the settings-prompt step and the full create-agent flow (AB16-AB20).

**Steps**

1. Section "options": open App Library > Create New App; screenshot "AppBuildingOptionsNew".
2. Section "prompt context": home > App Library > Create New App > Get Started on "Construct an agent"; screenshot highlighting "Prompt Context" as "AB3".
3. Section "setting prompt": open the agent builder; enter name "Demo app1"+timestamp; select the created LLM; fill prompt "Prompt"; click Next; click the "Prompt" element; screenshot "SettingPrompt".
4. Section "create app flow": open the agent builder; name "new demo"+timestamp; select the LLM; fill the travel-agent prompt; Next; mark "destination", "number Of days" and "Travel place" as inputs; screenshot "AB16"; Next; set each input type to "User Text"; screenshot "AB17"; Next; screenshot "AB18"; click Preview; screenshot "AB19"; click Create App; screenshot "AB20".

### `AppTemplatesTests.java`

`src/test/java/aicore/unit/documentation/buildingapps/AppTemplatesTests.java`

Class setup: Tag documentation; disabled at current_version. @BeforeEach logs in as admin, skips on version match. @AfterEach deletes every app created and the uploaded model catalog, logs out.

<a id="t-apptemplatestests-apptemplatesdocumentation"></a>

#### Documentation for the Visualize CSV, Landing Page, Variables Guide, Ask CSV and Ask LLM templates

- **Location:** `AppTemplatesTests#appTemplatesDocumentation`
- **Tags:** `documentation`
- **Locks:** @ResourceUploadLock(Model/Llama3-70B-Instruct.zip)
- **Needs:** Admin login; Llama3-70B-Instruct.zip model (uploaded by the test); app templates "Ask CSV" and "Ask LLM" in the server's Template Catalog (those sections are skipped with a warning if absent); a working Llama3-70B-Instruct model behind the catalog for the final run.
- **Summary:** Captures the Create New App template tiles and the apps created from the Visualize CSV, Landing Page, Ask CSV and Ask LLM templates, including running the Ask LLM notebook.

> **Tag mismatch:** section 5 runs the "ask-llm" notebook against the uploaded Llama3-70B-Instruct model and screenshots the response ("llmthree"), but the class is not tagged needsLlm. Nothing asserts on the response, so it passes without a working LLM, but the documentation screenshot would be wrong.

**Steps**

1. Section 1: open Create New App; screenshots of the Variables Guide and Landing Page tiles, the Visualize CSV button; pick template "Visualize CSV", enter name, screenshot, Create, fetch app name, screenshot the upload block.
2. Section 2: select template "Landing Page", name "Demo landing page `<ts>`", screenshot, Create.
3. Section 3 (only if "Ask CSV" template exists): create app from it; open the Question block > block settings; enter "Give me list of people over the age of 50"; screenshot; submit; add On Click action > Query > "ask-model" > Save; screenshot "AskCSV5".
4. Section 4 (only if "Ask LLM" template exists): create app; open Variables; screenshot the model variable.
5. Section 5: Open Model catalog, delete an existing Llama3-70B-Instruct, Add Model > upload Model/Llama3-70B-Instruct.zip > Upload; note catalog name/id. Create New App > template "Ask LLM"; enter name; Create; Question block settings "When did covid start"; submit; Variables > edit "model" variable to the uploaded model's catalog name > Save; open Notebooks > "ask-llm" > Run All cells; select page-1; open the Response block; screenshot "llmthree".

### `DragAndDropAppDocumentationTests.java`

`src/test/java/aicore/unit/documentation/buildingapps/lowcode/DragAndDropAppDocumentationTests.java`

Class setup: Tag documentation; disabled at current_version. @BeforeEach creates a timestamp and screenshots helper (no login). @AfterEach goes home, deletes the created app, logs out.

<a id="t-draganddropappdocumentationtests-draganddropappscreenshots"></a>

#### Drag and Drop app - Create New App, Landing, New Page Icon and Create App screenshots

- **Location:** `DragAndDropAppDocumentationTests#dragAndDropAppScreenshots`
- **Tags:** `documentation`
- **Needs:** Native admin login and admin login. No LLM, no BI app.
- **Summary:** Captures App Library, the Create New App page, the "Add page" icon of a new Drag and Drop app, and the Drag and Drop create-app form.

**Steps**

1. Log in as native admin; skip on version match.
2. Section 1: home > App Library; screenshot "CreateNewApp" highlighting the Create New App button (baseline folder DragAndDrop).
3. Section 2: App Library > Create New App; screenshot "DragAndDropLanding".
4. Section 3: log out, log in as admin; App Library > Create New App > Get Started "Drag and Drop"; name "Accordion Settings Test App `<ts>`"; Create; fetch app name (non-empty); open Block Settings; Layers tab; screenshot "NewPage" highlighting "Add page".
5. Section 4: home > App Library > Create New App > Drag and Drop; enter name, description "Test app", tags "test"; screenshot "CreateApp".

### `DragAndDropAppSharingDocumentationTests.java`

`src/test/java/aicore/unit/documentation/buildingapps/lowcode/DragAndDropAppSharingDocumentationTests.java`

Class setup: Tag documentation; disabled at current_version. @BeforeEach logs in as admin, skips on version match, and creates a Drag and Drop app "Share App `<ts>`" (App Library > Create New App > Drag and Drop > name > Create; fetches name). @AfterEach deletes the app and logs out.

<a id="t-draganddropappsharingdocumentationtests-urlandiframesharingscreenshots"></a>

#### Capture screenshots of URL and IFrame sharing for documentation

- **Location:** `DragAndDropAppSharingDocumentationTests#urlAndIframeSharingScreenshots`
- **Tags:** `documentation`
- **Needs:** Admin login. No LLM, no BI app.
- **Summary:** Captures the app share dialog in its URL and IFrame variants.

**Steps**

1. Open App Library, search for the app, open its card, click the Share App link.
2. Screenshot "UrlSharing" highlighting the Copy button; compare as "AppSharing".
3. Click the Iframe button; screenshot "IframeSharing" highlighting Copy; compare.

### `DragAndDropBlocksDocumentationTests.java`

`src/test/java/aicore/unit/documentation/buildingapps/lowcode/DragAndDropBlocksDocumentationTests.java`

Class setup: Tag documentation; disabled at current_version. @BeforeEach logs in as admin and skips on version match. @AfterEach goes home, deletes all created apps, logs out.

<a id="t-draganddropblocksdocumentationtests-blocksdocumentation"></a>

#### DragAndDrop - Documentation for Accordion, Divider, Input, Layout, Theme, Layer and Text blocks

- **Location:** `DragAndDropBlocksDocumentationTests#blocksDocumentation`
- **Tags:** `documentation`
- **Needs:** Admin login. No LLM, no BI app.
- **Summary:** Creates a fresh Drag and Drop app per section and captures the Accordion block (appearance settings, search, settings, content), Divider, Input, Container/HTML layout, Theme, Layers and Text/Markdown blocks.

**Steps**

1. Accordion appearance: new app "Accordion Settings Test App"; Blocks panel; drag the "Accordion" block, select it, Block Settings > Appearance tab; screenshots Dimensions, Color, Spacing, Border.
2. Accordion block: new app; Blocks panel; search "Accordion"; screenshot "Accordion".
3. Accordion settings and content: new app; search and drag Accordion, select it; screenshot "AccordionBlockSettings"; open Block Settings; screenshot "AccordionContent".
4. Divider: new app; search "Divider"; screenshot highlighting the Divider.
5. Input: new app; search "Input" in blocks; drag it; screenshot "DNDinput".
6. Layout: new app; drag Container, Input and HTML blocks; click "Add Content"; screenshot "DNDlayout".
7. Theme: new app; drag "Theme Block", Input, HTML; click "Add Content"; screenshot "DNDtheme".
8. Layers: new app; drag Text, Container, Input, HTML; highlight "page-1"; screenshot "DNDlayers".
9. Text: new app; close block settings; drag Markdown, Input, HTML; select Markdown; open block settings; screenshot "DNDtext".

(every app creation asserts the fetched app name is non-empty)


### `DragAndDropEditAppTests.java`

`src/test/java/aicore/unit/documentation/buildingapps/lowcode/DragAndDropEditAppTests.java`

Class setup: Tag documentation; disabled at current_version. @BeforeEach logs in as admin and skips on version match. @AfterEach goes home, deletes the app, logs out.

<a id="t-draganddropeditapptests-editappscreenshot"></a>

#### DragAndDrop - Documentation for Edit App and Block Settings

- **Location:** `DragAndDropEditAppTests#editAppScreenshot`
- **Tags:** `documentation`
- **Needs:** Admin login. No LLM, no BI app.
- **Summary:** Captures a new Drag and Drop app's editor and its Blocks / Block Settings panels.

**Steps**

1. Create a Drag and Drop app "Drag and Drop Test `<ts>`" (App Library > Create New App > Drag and Drop > Create).
2. Screenshot "EditApp" (baseline DragAndDrop).
3. Click Blocks, click Block Settings; screenshot "BlockSettings" highlighting the Blocks and Block Settings titles.

### `DragAndDropLayersDocumentationTests.java`

`src/test/java/aicore/unit/documentation/buildingapps/lowcode/DragAndDropLayersDocumentationTests.java`

Class setup: Tag documentation; disabled at current_version. @BeforeEach logs in as admin and skips on version match. @AfterEach goes home, deletes all created apps, logs out.

<a id="t-draganddroplayersdocumentationtests-layersdocumentation"></a>

#### DragAndDrop - Documentation for the Layers panel

- **Location:** `DragAndDropLayersDocumentationTests#layersDocumentation`
- **Tags:** `documentation`
- **Needs:** Admin login. No LLM, no BI app. Uses mouse drag and drop in the Layers panel.
- **Summary:** Captures the Layers panel: app landing, one and two containers, nesting, unnesting and reordering blocks, each in a new Drag and Drop app.

**Steps**

1. Landing: new app; screenshot "AppLanding" highlighting the Layers workbench tab. Then open Blocks panel, drag a Markdown block, open the Layers tab, delete the welcome text block; screenshot "OneContainer".
2. Two containers: new app; drag Container, Markdown, Markdown; delete welcome text; Layers tab; screenshot "TwoContainer".
3. Nest: new app; drag two Markdown blocks; Layers tab; delete welcome text; screenshot the Layers section "NestBlock".
4. Unnest: new app; two Markdown blocks; delete welcome text; Layers tab; drag layer "markdown--2" outside "container--1"; screenshot "UnnestBlock".
5. Reorder 1: new app; two Markdown blocks; Layers tab; drag "markdown--1" inside "container--1"; delete welcome text; screenshot "ReOrderBlocks".
6. Reorder 2: new app; two Markdown blocks; delete welcome text; Layers tab; screenshot "ReorderBlock2".

### `DragAndDropModelCatalogDocumentationTests.java`

`src/test/java/aicore/unit/documentation/buildingapps/lowcode/DragAndDropModelCatalogDocumentationTests.java`

Class setup: Tag documentation; disabled at current_version. @BeforeEach logs in as admin, skips on version match, then through the UI: Open Database, delete an existing "TestDatabase", Add Database > upload Database/TestDatabase.zip > Upload; verifies toast "Successfully Created Database" and the title; opens Metadata tab, Refresh, selects table DIABETES, Apply, Save. @AfterEach goes home, deletes the created app, logs out (the TestDatabase catalog is intentionally left in place).

<a id="t-draganddropmodelcatalogdocumentationtests-notebookimportdatafromcatalogscreenshot"></a>

#### Capture a screenshot of the notebook query entry for documentation

- **Location:** `DragAndDropModelCatalogDocumentationTests#notebookImportDataFromCatalogScreenshot`
- **Tags:** `documentation`
- **Locks:** @ResourceUploadLock(Database/TestDatabase.zip)
- **Needs:** Admin login; TestDatabase.zip test data. No LLM, no BI app.
- **Summary:** Captures the notebook "Import Data" > Query Builder step with TestDatabase selected (screenshot NB4).

**Steps**

1. App Library > Create New App > Drag and Drop > name "Test App `<ts>`" > Create; fetch name.
2. Close block settings; open Notebooks; delete notebook "mcp_driver".
3. Create notebooks "prompt output" and "adding nums"; open "prompt output".
4. Hover its hidden options, click Import Data, choose "Query Builder", select database "TestDatabase", open the Import dropdown.
5. Screenshot "NB4" (app screens); compare as "Notebook".

### `DragAndDropNotebookDocumentationTests.java`

`src/test/java/aicore/unit/documentation/buildingapps/lowcode/DragAndDropNotebookDocumentationTests.java`

Class setup: Tag documentation; disabled at current_version. @BeforeEach logs in as admin and skips on version match. @AfterEach goes home, deletes the app, logs out.

<a id="t-draganddropnotebookdocumentationtests-notebookqueryentryscreenshot"></a>

#### Capture a screenshot of the notebook query entry for documentation

- **Location:** `DragAndDropNotebookDocumentationTests#notebookQueryEntryScreenshot`
- **Tags:** `documentation`
- **Needs:** Admin login. No LLM (the ModelEngine code is typed, not executed), no BI app.
- **Summary:** Captures notebook screens NB1 and NB2: code entered in a notebook query and the Import Data menu.

**Steps**

1. Create a Drag and Drop app "Test App `<ts>`"; close block settings; open Notebooks; delete notebook "mcp_driver".
2. Create notebooks "prompt output" and "adding nums"; select page-1 and highlight it.
3. Open notebook "prompt output"; enter the ModelEngine python snippet; open block settings; open the notebook again; screenshot "NB1".
4. Hover hidden notebook options, click Import Data; screenshot "NB2"; compare as "Notebook".

### `DragAndDropSwitchPageTests.java`

`src/test/java/aicore/unit/documentation/buildingapps/lowcode/DragAndDropSwitchPageTests.java`

Class setup: Tag documentation; disabled at current_version. @BeforeEach logs in as admin and skips on version match. @AfterEach goes home, deletes the app, logs out.

<a id="t-draganddropswitchpagetests-layerswitchpage"></a>

#### DragAndDrop - Documentation for layer switch page

- **Location:** `DragAndDropSwitchPageTests#layerSwitchPage`
- **Tags:** `documentation`
- **Needs:** Admin login. No LLM, no BI app.
- **Summary:** Captures the Layers panel after adding a new page (switch-page documentation).

**Steps**

1. Create a Drag and Drop app "Drag and Drop Test `<ts>`"; fetch app name.
2. Open Block Settings, Layers tab, click the "add new page" icon.
3. Screenshot "SwitchPage" highlighting "page-1" and "/page-1"; compare as "SwitchPage".

### `DragAndDropSystemComponentsDocumentationTests.java`

`src/test/java/aicore/unit/documentation/buildingapps/lowcode/DragAndDropSystemComponentsDocumentationTests.java`

Class setup: Tag documentation; disabled at current_version. @BeforeEach logs in as admin and skips on version match. @AfterEach goes home, deletes all created apps, logs out.

<a id="t-draganddropsystemcomponentsdocumentationtests-systemcomponentsdocumentation"></a>

#### Documentation - DND Chip, Iframe, Image, Progress and Icon blocks

- **Location:** `DragAndDropSystemComponentsDocumentationTests#systemComponentsDocumentation`
- **Tags:** `documentation`
- **Needs:** Admin login. No LLM, no BI app. Uses mouse drag and drop.
- **Summary:** Captures the Chip, Iframe, Image, Progress and Icon blocks, each in a new Drag and Drop app (baseline folder Systemcomponents).

**Steps**

1. Chip: new app "DND Text Test App", Blocks panel; drag HTML, "Text (h1)", Chip; select Chip; screenshot "Chip2"; click option "Type"; screenshot "Chip1".
2. Chip pre-process: new app; Notebooks: create "default", "notebook 2", "options"; Blocks, page-1; drag HTML, Text (h1), Chip; select Chip; New Action "Pre Process" > Query; screenshot "Chip3".
3. Iframe: new app; drag Iframe and HTML; select Iframe; screenshot "Iframe".
4. Image: drag Image and HTML; select Image; screenshot "Image".
5. Progress: drag Progress and HTML; select Progress; screenshot "Progress".
6. Icon 1: new "Icon Test App"; Block Settings, Blocks; drag HTML; delete welcome text and "Add Content"; hover and drag Icon; screenshot "Icon1".
7. Icon 2/3: new Icon app; drag HTML and Icon; delete welcome text and Add Content; select Icon; General setting "Icon"; screenshot "Icon2"; set "Face" for Icon; Appearance tab; text color #7c2222; screenshot "Icon3".

### `DragAndDropVariableDocumentationTests.java`

`src/test/java/aicore/unit/documentation/buildingapps/lowcode/DragAndDropVariableDocumentationTests.java`

Class setup: Tag documentation; disabled at current_version. @BeforeEach logs in as admin and skips on version match. @AfterEach goes home, deletes all created apps, logs out.

<a id="t-draganddropvariabledocumentationtests-variablesdocumentation"></a>

#### Validate Variables, query actions and Access Control in Drag and Drop App for documentation

- **Location:** `DragAndDropVariableDocumentationTests#variablesDocumentation`
- **Tags:** `documentation`
- **Needs:** Admin login. No LLM (notebooks are created, not run), no BI app.
- **Summary:** Captures app Variables, query variables, a text block using a variable, On Click and On Page Load query actions, and the app's Access Control, each in a new Drag and Drop app.

**Steps**

1. Block variables: new app "Test app `<ts>`"; verify page-1 and the welcome text; drag an Input block on page-1; Save app; Variables > add block variable "prompt" = "input--1"; verify toast; Add Variable, name "demo variable", open type dropdown; screenshot "VAR1".
2. Query variables: new app; drag Input; Save; Notebooks > create "adding nums"; delete first cell; enter code x={{num one}}+{{num two}}+{{num three}}; Variables: create block variables "num one", "num three", "num two"; switch Block/Query tabs; screenshot "VAR2".
3. Text block variable: new app; drag Text and Input; Save; select Text; enter {{text-generation}}; screenshot "VAR3".
4. On Click: new app; create notebook "text generation"; drag Button; New Action "On Click" > Query; screenshot "VAR4".
5. On Page Load: new app; notebook "text generation"; page-1 New Action "on Page Load" > Query; screenshot "VAR5".
6. Access Control: new app; verify page-1; Settings > Access Control; screenshot "VAR6".

### `CodeAppDocumentationTests.java`

`src/test/java/aicore/unit/documentation/buildingapps/procode/CodeAppDocumentationTests.java`

Class setup: Tag documentation; disabled at current_version. @BeforeEach logs in as admin and skips on version match. @AfterEach goes home, deletes all created apps, logs out.

<a id="t-codeappdocumentationtests-codeappdocumentation"></a>

#### Code App - Documentation for the code editor, its settings, publishing and app directory

- **Location:** `CodeAppDocumentationTests#codeAppDocumentation`
- **Tags:** `documentation`
- **Needs:** Admin login. No LLM, no BI app.
- **Summary:** Creates a "Develop in code" app and captures the code editor, its settings, reactors, member permissions, Update App card, and (in a second app) publish button and app directory.

**Steps**

1. Create code app "Pro Code App `<ts>`" (App Library > Create New App > "Develop in code", name, description "Created by automation script", Create); Settings tab > Access Control; screenshot the project-settings toggle "Settings".
2. Reopen the app from App Library; click Edit; Settings tab; open Reactors section; screenshot "AppSettings".
3. Reopen the app; screenshot the Edit button "OpenCodeEditor".
4. Reopen; click Edit; screenshot "CodeEditorHomeScreen".
5. Reopen; Edit; Settings > Access Control; screenshot "MemberPermissions".
6. Reopen; Edit; Settings > Import and Export section; screenshot "Update App" card "UploadFiles".
7. Create a second code app; open folder "portals" and select file index.html; screenshot "PublishFiles" highlighting "Compile and publish the app"; screenshot "AppDirectory".

### `AppLibraryDocumentationTests.java`

`src/test/java/aicore/unit/documentation/platformnavigation/AppLibraryDocumentationTests.java`

Class setup: Tag documentation; disabled at current_version. @BeforeEach logs in as admin, clears tracked resources, skips on version match. @AfterEach goes home, deletes created apps and tracked catalogs, logs out.

<a id="t-applibrarydocumentationtests-applibrarydocumentation"></a>

#### App Library, Creating a new app and notebook (NB5-NB7) documentation

- **Location:** `AppLibraryDocumentationTests#appLibraryDocumentation`
- **Tags:** `documentation`
- **Locks:** none (but it uploads Database/diabetes.zip through the UI without a @ResourceUploadLock)
- **Needs:** Admin login; diabetes.zip test data; Python runtime for the notebook cells (import data and Python cell runs). No BI app.
- **Summary:** Captures the App Library and Create New App pages, notebooks NB5-NB7 (data import, python cell, transformations), and the whole creating/sharing/settings flow of a new app.

**Steps**

1. App Library: open; screenshot "AppHomepage" highlighting Create New App; click Create New App; screenshots "AB14", "app_building_options"; Get Started "Construct an agent"; screenshot "AB15".
2. NB5: upload diabetes.zip through Add Database (deleting any existing "diabetes"), open Metadata; create Drag and Drop app "Test app `<ts>`" (description, tags "Test1, Test2"); verify page-1 and welcome text; Block Settings; Notebooks > create "adding_numbs"; Import Data > Query Builder > "diabetes" > select all columns > Import; delete first cell; set type Python, data limit 20; Run cell; screenshot "NB5".
3. NB6: new app; notebook "adding_numbs"; enter the ModelEngine python snippet; Import Data from "diabetes"; Python, limit 20; run cell; open Transformation on current cell; screenshot "NB6".
4. NB7: new app; notebook "prompt_output"; import "diabetes"; Python, limit 20; run; transformation "Uppercase"; delete first cell; screenshot "NB7".
5. Creating a new app: capture Apps button, Discoverable, Create New App, Search bar; Create New App > screenshot of "Drag and drop blocks" tile; Get Started Drag and Drop; name "Travel Itinerary `<ts>`", description, tags; screenshot "New App Popup"; Create; capture Preview, Save, Share; open Share; Copy; Iframe tab; CopyURL; close.
6. Open App Library, search the app and verify it is displayed; open its card; capture Actions/Export and Edit; click Edit; Settings; Access Control; Pending Requests; edit icon form screenshot "App Edit Options"; close; App Library > Create New App; capture Upload; click Upload; screenshot "Uploading App".
7. Home > Settings; capture App Settings card; open "App, Agent, & Skill Settings"; enable admin mode; screenshot "App Settings Page"; select app "Travel Itinerary"; capture Delete; compare as "Settings Overview".

### `BISystemAppDocumentationTests.java`

`src/test/java/aicore/unit/documentation/platformnavigation/BISystemAppDocumentationTests.java`

Class setup: Tags needsBiApp, documentation; disabled at current_version. @BeforeEach logs in as admin, clears tracked catalogs, skips on version match; then Open Database, deletes existing "TestDatabase", Add Database > upload Database/TestDatabase.zip > Upload; Metadata tab (verifies toast "Successfully saved changes."); main menu > App Library > System Apps. @AfterEach goes home, deletes tracked catalogs, logs out.

<a id="t-bisystemappdocumentationtests-bisystemappdocumentation"></a>

#### Capture screenshots of the BI app: projects, insights, import, visuals, panels, presenting and export

- **Location:** `BISystemAppDocumentationTests#biSystemAppDocumentation`
- **Tags:** `needsBiApp`, `documentation`
- **Locks:** @ResourceUploadLock(Database/TestDatabase.zip)
- **Needs:** Admin login; legacy BI system app deployed; TestDatabase.zip. No LLM.
- **Summary:** Walks the legacy BI app capturing the BI tile, new project, create insight, import data, selected columns, visualize, add panel, presenting and export screens.

**Steps**

1. BI card: open System Apps; screenshot BI tile "AppLibrary_BI"; open BI; close welcome popup; click New project; screenshot "CreateProject"; Cancel; screenshot "CreateInsight".
2. Import: open BI; close popup; open App (add data); screenshot "ImportData"; search "TestDatabase", Add All; screenshot "Insight2"; Import selected columns, hover the database frame; screenshot "Insight3"; hover frame and Visualize this data; screenshot "Insight5".
3. Insight 4: open BI, add all TestDatabase columns, import, click workspace Save; screenshot "Insight4".
4. Panel/export: open BI, add all columns, import, visualize, choose "Bar", drag Age to X-Axis and BloodPressure to Y-Axis, Add Panel > Add Chart; screenshot "panel"; side menu > Export File; screenshot "exporting".
5. Presenting: repeat bar-chart creation; presentation mode; screenshot "Presentation".

### `DatabaseCatalogDocumentationTests.java`

`src/test/java/aicore/unit/documentation/platformnavigation/DatabaseCatalogDocumentationTests.java`

Class setup: Tag documentation; disabled at current_version. @BeforeEach logs in as admin, clears tracked catalogs, skips on version match. @AfterEach goes home, deletes tracked catalogs, logs out.

<a id="t-databasecatalogdocumentationtests-databasecatalogdocumentation"></a>

#### Database Catalog Connection and Database Catalog Documentation

- **Location:** `DatabaseCatalogDocumentationTests#databaseCatalogDocumentation`
- **Tags:** `documentation`
- **Locks:** @ResourceUploadLock(Database/TestDatabase.zip)
- **Needs:** Admin login; Editor test user (requests access); TestDatabase.zip. No LLM, no BI app.
- **Summary:** Captures the Add Database connection form, then creating a database from zip, its header/settings/usage screens, making it discoverable, and the editor requesting access.

**Steps**

1. Open Database catalog > Add Database; form screenshot "SelectingDBConnection" (baseline RAG).
2. Home > Database; delete existing "TestDatabase"; capture Add Database; click it; screenshot "Database Options"; capture "Postgres"; select Postgres; screenshot "Postgres Database".
3. Back to Database catalog > Add Database > upload Database/TestDatabase.zip > Upload; verify toast "Successfully Created Database" and the title; copy id.
4. Capture Actions/Export, Settings/Edit, Access Control; open Access Control; capture Pending Requests; Usage tab; edit icon form screenshot "Database Edit Options"; close; Access Control; Make Discoverable.
5. Log out, log in as editor; Database catalog; capture "Discoverable Databases"; Discoverable tab; open "TestDatabase"; screenshots; Request Access, access type "author", screenshot "Access Request", click Request.
6. Log out, log in as admin; open Database catalog; compare screenshots.

### `FunctionCatalogDocumentationTests.java`

`src/test/java/aicore/unit/documentation/platformnavigation/FunctionCatalogDocumentationTests.java`

Class setup: Tag documentation; disabled at current_version. @BeforeEach logs in as admin, clears tracked catalogs, skips on version match. @AfterEach goes home, deletes tracked catalogs, logs out.

<a id="t-functioncatalogdocumentationtests-functioncatalogdocumentation"></a>

#### Function catalog: Add Function forms, create, edit, share and discover functions

- **Location:** `FunctionCatalogDocumentationTests#functionCatalogDocumentation`
- **Tags:** `documentation`
- **Locks:** none (uploads Function/weatherFunctionTest.zip through the UI without a @ResourceUploadLock)
- **Needs:** Admin login; Editor test user; Function/weatherFunctionTest.zip test data. The REST function uses dummy values (URL https://api.api-ninjas.com/v1/weather, never called); the Azure Document Intelligence form is only opened, not filled. No LLM, no BI app.
- **Summary:** Captures the Add Function forms and the create/edit/share/discover flows for a REST function and a function uploaded from zip.

**Steps**

1. Open Function catalog > Add Function; screenshot the Azure Document Intelligence tab; select "Azure Document Intelligence"; screenshot the form box and Connect button.
2. New section: reopen the form, select Azure Document Intelligence; screenshot "create_func".
3. New section: Add Function > file upload icon > choose Function/weatherFunctionTest.zip; screenshot "add_zip".
4. New section: Add Function > REST: catalog name "TestFunction"+ts, URL, method GET, body json, parameters lat and lon (String), required lat/lon, function name "WeatherFunction", description; Connect; copy id; Access Control; screenshot "functionAccessControl"; Make Discoverable; log in as editor; Discoverable Functions; verify "TestFunction" listed; open it; click Request Access; screenshot "functionRequestAccess"; Cancel; log in as admin.
5. New section: Function > Add Function; fill the same REST form; Connect; verify toast "Successfully added function database to catalog"; capture Export/Edit/Access Control/Pending Requests/Usage; edit icon form screenshot; Access Control > Make Discoverable; editor: discoverable functions, open, Request Access type "author", Request; admin: Add Function > upload the zip, screenshot "Function ZIP", Close.
6. New section: delete existing "WeatherFunctionTest"; upload weatherFunctionTest.zip > Upload; verify toast "Successfully Created Function Database"; edit icon; resize to 1200x1100; screenshot "EditInterface"; resize 1280x720; close; Access Control; screenshot "functionAccessControl"; Make Discoverable; editor: discoverable functions; verify "WeatherFunctionTest" listed; screenshot "discoverableFunction".

### `ModelCatalogDocumentationTests.java`

`src/test/java/aicore/unit/documentation/platformnavigation/ModelCatalogDocumentationTests.java`

Class setup: Tag documentation; disabled at current_version. @BeforeEach logs in as admin, clears tracked catalogs, skips on version match. @AfterEach goes home, deletes tracked catalogs and any created models, logs out.

<a id="t-modelcatalogdocumentationtests-modelcatalogdocumentation"></a>

#### Model catalog, Create a Model and Model Usage (NB3) screenshots

- **Location:** `ModelCatalogDocumentationTests#modelCatalogDocumentation`
- **Tags:** `documentation`
- **Needs:** Admin login; Editor test user. Models are created with dummy OpenAI keys ("Test123", "Test@1234") and never called, so no working LLM is required. No BI app.
- **Summary:** Captures the model catalog with new models, creating/sharing/requesting access to a model, and the Usage tab for an editor whose read-only access request was approved.

**Steps**

1. Create 2 OpenAI models via the UI helper: GPT-4.1 "Model 1`<ms>`" and GPT-5 "Model 2`<ms>`" (key Test123); open Model catalog; screenshots "Model Catalog"; open the created model; Usage section; capture Usage tab and Copy Model ID; delete created models.
2. Create a model: Model catalog > Add Model > OpenAI > GPT-4.1 > catalog "Model`<ts>`" > key Test@1234 > Create; verify toast "Successfully added LLM to catalog" and title; capture Export/Settings/Access Control/Pending Requests/Usage; edit icon form screenshot; Access Control > Make Discoverable; editor: Discoverable Models; search and open the model; verify title; Request Access "author"; screenshot; Request; back to admin.
3. NB3: Add Model GPT-4.1 "ModelGPT4o`<ts>`"; verify toast/title; Access Control; make discoverable (toast "Successfully made Model discoverable"); editor requests "read-only" access; admin Access Control > Pending Requests > Approve; editor opens the model > Usage tab; screenshot "NB3"; back to admin.

### `StorageCatalogDocumentationTests.java`

`src/test/java/aicore/unit/documentation/platformnavigation/StorageCatalogDocumentationTests.java`

Class setup: Tag documentation; disabled at current_version. @BeforeEach logs in as admin, clears tracked catalogs, skips on version match. @AfterEach goes home, deletes the storage if the test failed before deleting it, logs out.

<a id="t-storagecatalogdocumentationtests-storagecatalogdocumentation"></a>

#### Storage Catalog Documentation

- **Location:** `StorageCatalogDocumentationTests#storageCatalogDocumentation`
- **Tags:** `documentation`
- **Needs:** Admin login; Editor test user. Amazon S3 storage form is filled with dummy values (Region "India", Bucket "BucketTest", keys "Test123"); no real AWS used. No LLM, no BI app.
- **Summary:** Creates a dummy Amazon S3 storage, captures its screens, makes it discoverable, has the editor request access, then deletes it as admin.

**Steps**

1. Main menu > Storage > Add Storage > capture "Amazon S3"; select it; enter name "Test Storage`<ts>`", region "India", bucket "BucketTest", access key and secret "Test123"; capture submit; Connect; verify toast "Successfully added new storage to catalog" and catalog name.
2. Capture Actions/Export, Settings/Edit, Access Control; open Access Control; Pending Requests; Usage tab; edit icon screenshot "Edit Storage Options"; close; Access Control > Make Discoverable "Storage"; open Storage catalog; screenshot "Storage Catalog".
3. Log out, log in as editor; Storage; "Discoverable Storages"; search and open the storage; Request Access type "author"; screenshot "Access Request"; Request.
4. Log out, log in as admin; open the storage; Settings > Dangerous section > Delete > confirm; verify toast "Successfully deleted engine".

### `SystemAppsDocumentationTests.java`

`src/test/java/aicore/unit/documentation/platformnavigation/SystemAppsDocumentationTests.java`

Class setup: Tags needsBiApp, documentation; disabled at current_version. @BeforeEach logs in as admin, clears tracked catalogs, skips on version match. @AfterEach goes home, deletes tracked catalogs, logs out.

<a id="t-systemappsdocumentationtests-capturebisystemappscreenshots"></a>

#### Capture screenshots of BI system app for Platform Navigation documentation

- **Location:** `SystemAppsDocumentationTests#captureBISystemAppScreenshots`
- **Tags:** `needsBiApp`, `documentation`
- **Locks:** @ResourceUploadLock(Database/TestDatabase.zip)
- **Needs:** Admin login; legacy BI system app deployed; TestDatabase.zip. No LLM.
- **Summary:** One walk through the legacy BI app capturing tile, new project form, add data, selected columns, visualize, save insight, visualization types, data selection, tools, panels, presentation mode and export options.

**Steps**

1. Open Database, delete existing "TestDatabase", Add Database > upload TestDatabase.zip > Upload; copy id; Metadata tab.
2. Home > App Library > System Apps; capture BI tile; open BI; close welcome popup; New project; screenshots "New Project form"; Cancel; capture "Create the first insight".
3. Add data option; screenshot "Add Data form"; search "TestDatabase", Add All; screenshot "Selected Columns section"; Import; hover frame and Visualize; capture "VISUAL"; Save; screenshot "Save Insight form"; Cancel.
4. Choose "Bar"; screenshot "Visualization type options"; drag Age to X-Axis; screenshot "Data selection tab"; BloodPressure to Y-Axis; Tools > Color; screenshot "Color option selected".
5. Add Panel > Add Chart; capture Add Panel; presentation mode; capture Presenting; leave presentation; side menu > Export File; screenshot "Export Insight options".

### `VectorCatalogDocumentationTests.java`

`src/test/java/aicore/unit/documentation/platformnavigation/VectorCatalogDocumentationTests.java`

Class setup: Tag documentation; disabled at current_version. @BeforeEach logs in as admin, clears tracked catalogs, skips on version match. @AfterEach goes home, deletes tracked catalogs, logs out.

<a id="t-vectorcatalogdocumentationtests-createavector"></a>

#### Add Vector button and Create a Vector

- **Location:** `VectorCatalogDocumentationTests#createAVector`
- **Tags:** `documentation`
- **Needs:** Admin login; Editor test user; test files VectorDatabase/Text_Embedding_model.zip and VectorDatabase/Vector_Embed_file.pdf; an embedding model that actually works (the PDF is embedded and the test asserts "Successfully embedded 1 document(s)"). No BI app.
- **Summary:** Captures the Add Vector button, then creates an embedding model from zip and a FAISS vector database, makes it discoverable, requests access as editor, and embeds a PDF.

> **Tag mismatch:** (possible) embedding the PDF needs a working embedding model behind the uploaded "TextEmbeddings BAAI-Large-En-V1.5" catalog entry; the class carries only the documentation tag (no needsLlm).

**Steps**

1. Home > Vector; capture Add Vector button (AddVectorDB.png).
2. Open Model catalog > Add Model > upload VectorDatabase/Text_Embedding_model.zip > Upload; verify toast "Model uploaded successfully!" and title "TextEmbeddings BAAI-Large-En-V1.5".
3. Vector > Add Vector; capture FAISS; select FAISS; name "FAISS Vector DB01`<ts>`"; embedder "TextEmbeddings BAAI-Large-En-V1.5"; chunking strategy "Token"; content length 510, overlap 17; capture submit; Create; verify toast "Successfully added vector database to catalog".
4. Capture Export/Settings/Usage; edit form screenshot "Edit Options"; Access Control; capture Pending Requests; Make Discoverable "Vector".
5. Log out, log in as editor; Vector > Discoverable Vectors; search and open it; capture Request Access; Request Access type "author"; screenshot "Access Request"; Request.
6. Log out, log in as admin; open the vector; Documents tab > Add Embed Document; screenshot; upload VectorDatabase/Vector_Embed_file.pdf; click Embed; verify toast "Successfully embedded 1 document(s)"; screenshot "File List".

### `AdminQueryDocumentationTests.java`

`src/test/java/aicore/unit/documentation/platformnavigation/adminsettings/AdminQueryDocumentationTests.java`

Class setup: Tag documentation; disabled at current_version. @BeforeEach logs in as admin and skips on version match. @AfterEach goes home and logs out.

<a id="t-adminquerydocumentationtests-validateadminquery"></a>

#### Validate '`<DATABASE_NAME>`' Admin query

- **Location:** `AdminQueryDocumentationTests#validateAdminQuery (@ParameterizedTest, @MethodSource)`
- **Tags:** `documentation`
- **Parameters:** (databaseName, query, expected columns) - "Local Master Database" / select \* from ENGINECONCEPT / 14 columns (ENGINE ... ADDITIONAL_TYPE); "security" / select \* from ENGINEMETA / 4 (ENGINEID, METAKEY, METAVALUE, METAORDER); "scheduler" / select \* from SMSS_JOB_RECIPES / 11 columns; "themes" / select \* from ADMIN_THEME / 4 (ID, THEME_NAME, THEME_MAP, IS_ACTIVE).
- **Needs:** Admin login with access to Settings > Admin Query (admin mode). No LLM, no BI app.
- **Summary:** For each of four system databases runs a fixed SELECT in Settings > Admin Query, verifies the result's column count and column names, and captures screenshots.

**Steps**

1. Open main menu; capture Settings button; click Settings.
2. If the Admin toggle is off, click it; capture "Admin On" and "Admin Query".
3. Open the "Admin Query" card; open the database dropdown; capture the list item; select the database.
4. Enter the query and click Execute.
5. Verify the number of result header columns equals the expected count and the header names equal the expected list.
6. Screenshot "`<database>` Query Results".

### `ConfigurationDocumentationTests.java`

`src/test/java/aicore/unit/documentation/platformnavigation/adminsettings/ConfigurationDocumentationTests.java`

Class setup: Tag documentation; disabled at current_version. @BeforeEach logs in as admin and skips on version match. @AfterEach goes home and logs out.

<a id="t-configurationdocumentationtests-settingsconfigurationdocumentation"></a>

#### Settings - Configuration documentation

- **Location:** `ConfigurationDocumentationTests#settingsConfigurationDocumentation`
- **Tags:** `documentation`
- **Needs:** Admin login. No LLM, no BI app. Read-only: nothing is changed in the configuration.
- **Summary:** Captures the Settings > Configuration admin page.

**Steps**

1. Open main menu; capture Settings button; click Settings.
2. Enable admin mode if its button is visible; capture "Admin On" and the "Configuration" card.
3. Open the "Configuration" card; screenshot "ConfigurationPage"; compare.

### `MemberSettingDocumentationTests.java`

`src/test/java/aicore/unit/documentation/platformnavigation/adminsettings/MemberSettingDocumentationTests.java`

Class setup: Tag documentation; disabled at current_version. @BeforeEach logs in as admin and skips on version match. @AfterEach goes home and logs out.

<a id="t-membersettingdocumentationtests-settingsmembersettings"></a>

#### Settings - Member Settings page and Add Member form

- **Location:** `MemberSettingDocumentationTests#settingsMemberSettings`
- **Tags:** `documentation`
- **Needs:** Admin login. No LLM, no BI app. No member is actually added (form only opened).
- **Summary:** Captures the Member Settings page and the Add Member form (twice, for two docs).

**Steps**

1. Open main menu > Settings; enable admin mode; capture "Admin On" and "Member Settings".
2. Open the "Member Settings" card; capture "Add Member"; screenshot "MemberSettingsPage".
3. Click Add User; form screenshot "AddMemberform"; compare as "Member Settings".
4. Reset viewport; form screenshot "AddAdminDetails"; compare as "AdminSettings".

### `JobsDocumentationTests.java`

`src/test/java/aicore/unit/documentation/platformnavigation/settings/JobsDocumentationTests.java`

Class setup: Tag documentation; disabled at current_version. Class-level @ResourceLock("jobs") (JUnit lock so the jobs-page tests, which expect no jobs, do not run at the same time). @BeforeEach logs in as admin and skips on version match. @AfterEach goes home and logs out.

<a id="t-jobsdocumentationtests-settingsjobspage"></a>

#### Settings - Jobs page, Add Job form and added job

- **Location:** `JobsDocumentationTests#settingsJobsPage`
- **Tags:** `documentation`
- **Locks:** JUnit @ResourceLock("jobs") (class level)
- **Needs:** Admin login. No LLM, no BI app. Creates and deletes a scheduled job (pixel "2+2").
- **Summary:** Captures the Settings page, the Jobs page, the Add Job form and the page after adding a job; deletes the job afterwards.

**Steps**

1. Open main menu > Settings; enable admin mode; form screenshot "Settings Page"; capture the Jobs card; open "Jobs"; screenshot "Jobs Page".
2. Click Add Job; form screenshot "AddJobForm"; compare as "Jobs Management".
3. Reset viewport; fill name "Test Job `<ts>`" and pixel "2+2"; click Add; screenshot "Settings11"; compare as "SettingsJobPage".
4. Finally (even on failure) click the delete icon of the job.

### `SettingsOverviewDocumentationTests.java`

`src/test/java/aicore/unit/documentation/platformnavigation/settings/SettingsOverviewDocumentationTests.java`

Class setup: Tag documentation; disabled at current_version. @BeforeEach logs in as admin and skips on version match. @AfterEach goes home, deletes the created app, logs out.

<a id="t-settingsoverviewdocumentationtests-viewsettingsoverview"></a>

#### View Settings Overview

- **Location:** `SettingsOverviewDocumentationTests#viewSettingsOverview`
- **Tags:** `documentation`
- **Needs:** Admin login. No LLM, no BI app.
- **Summary:** Creates a Drag and Drop app and captures the Settings "App, Agent, & Skill Settings" overview with app details and tabs.

**Steps**

1. App Library > Create New App > Drag and Drop; name "Test app `<ts>`", description "Created by automation script", tags "Test1, Test2"; Create; fetch app name (non-empty).
2. Open main menu; capture Settings; click Settings; capture the App Settings card; open "App, Agent, & Skill Settings".
3. Enable admin mode if visible; screenshot "App Settings Page"; select the app "Test app".
4. Capture Delete; screenshot "App Details"; open tab "Pending Requests"; screenshot; open tab "Data Apps"; screenshot; capture heading "Update Project"; compare as "Settings Overview".

<a id="section-4"></a>

## Section 4: function / guardrail / home / model / notifications unit tests — 40 tests in 36 files

### `AddAllFunctionTypesTests.java`

`src/test/java/aicore/unit/function/AddAllFunctionTypesTests.java`

Class setup: BeforeEach logs in as the native admin. AfterEach deletes any function whose id was recorded during the test (safety net), then logs out. Extends AbstractPlaywrightTestBase (Playwright page injected via @PWPage).

<a id="t-addallfunctiontypestests-testaddfunctionpageformsandcreate"></a>

#### Add function page options, the form of every function type, and create a REST function

- **Location:** `AddAllFunctionTypesTests#testAddFunctionPageFormsAndCreate`
- **Tags:** none
- **Needs:** none beyond a running AI Core instance + admin login (all form values are dummy; no external service is contacted; the REST URL api.api-ninjas.com is only stored, not called)
- **Summary:** One merged test that walks the Add Function page: the list of function types, the form layout of every type (sections, fields, mandatory asterisks, Connect-button state), and finally creates a REST function and deletes it again. Sections run in order and the first failing section ends the test (failure message starts with the section name).

**Steps**

1. Section "Options on add function page": Main menu > Function > "Add Function"; verify the search bar is present; verify the page lists these types with icons: AWS Image Text Extraction, AWS Polly, AWS Transcribe, AWS Comprehend, Azure Document Intelligence, Azure Speech To Text, Google Speech To Text, Google OCR, REST.
2. Section "Form of each function type" - for each of 6 types (AWS Image Text Extraction, AWS Polly, AWS Transcribe, AWS Comprehend, Azure Document Intelligence, Azure Speech To Text): open Function > Add Function, select the type, verify the form shows the General / Credentials / Settings sections with the expected fields (e.g. AWS: Catalog Name; Access Key, Secret Key; Region [, S3 Bucket Engine Id]; Azure Doc Intel: Catalog Name; API Key, URL; Azure Speech: Catalog Name; Speech Key; Speech region), verify the mandatory fields carry the required marker, fill every field with dummy values (e.g. Access Key=Test123, Secret Key=Test@123, Region=Asia, catalog name + timestamp), and verify the "Connect" button becomes enabled. Nothing is created.
3. Section "Form requiring parameter selection" - for REST and Local Python Function: open Add Function, select the type, verify sections General / Credentials / Settings / Function Metadata (Local Python has no Credentials section) and their fields (URL, Http Method, POST Message Body Type, Http Headers, Python File Name, Function Name, Function Description, Function Parameters, Function Required Parameters), verify mandatory fields, fill the form (REST: URL https://api.api-ninjas.com/v1/weather, GET, json body type, header {"X-Api-Key": "myKey"}; Python: file name python_file.py; both: function parameters lat/lon (String) with descriptions, required parameters lat+lon, function name "WeatherFunction", a description), and verify the Connect button is enabled.
4. Section "Form requiring upload" - for Google Speech To Text and Google OCR: open Add Function, select the type, verify sections and fields (Catalog Name; Google Bucket Engine Id / Project Id; Upload Service Account File, Processor Id, Region ...), verify mandatory fields, fill the text fields (dummy values), upload Function/weatherFunctionTest.zip as the service-account file, verify Connect is enabled.
5. Section "REST function with missing fields": open Add Function, select REST, verify the required asterisks on Catalog Name, URL, Http Method, POST Message Body Type, Function Name, Function Description; fill everything EXCEPT the URL; verify the Connect button is NOT enabled.
6. Section "Create REST function with all required fields": open Add Function, select REST, verify the asterisks, fill every field including the URL, check the create-function button and click Connect, record the new catalog id, verify the toast "Successfully added function database to catalog", then navigate to the function catalog and delete the function.

### `AddFunctionFromZipTests.java`

`src/test/java/aicore/unit/function/AddFunctionFromZipTests.java`

Class setup: BeforeEach uploads the weather function zip through the UI (see test); AfterEach deletes it and logs out.

<a id="t-addfunctionfromziptests-testchangeaccesspopupandrequest"></a>

#### Change Access pop-up and access request on a function uploaded from a zip

- **Location:** `AddFunctionFromZipTests#testChangeAccessPopupAndRequest`
- **Tags:** none
- **Locks:** Function/weatherFunctionTest.zip (TestResources.WEATHER_FUNC_ZIP)
- **Needs:** second user (Editor); uploaded test data file Function/weatherFunctionTest.zip
- **Summary:** Uploads the WeatherFunctionTest function from its zip as admin and adds the Editor as a member; then, as the Editor, checks the "Change Access" pop-up contents, cancels it, and submits an Author access request.

**Steps**

(Class setup: BeforeEach logs in as native admin, opens Function catalog, deletes any existing WeatherFunctionTest, clicks Add Function, clicks the file-upload icon, uploads Function/weatherFunctionTest.zip, clicks "Upload", copies the catalog id, verifies the toast "Successfully Created Function Database" and the catalog title WeatherFunctionTest. AfterEach deletes the function and logs out.)

1. Open Function catalog, search WeatherFunctionTest, open it.
2. Open Access Control (settings), click Add Members, search/add member "Editor".
3. Log out; log in as the Editor.
4. Open Function catalog, search and select WeatherFunctionTest.
5. Click the "Change Access" tab; verify the pop-up "Change Access" offers Author, Editor, Read-Only, Comment Box, Cancel Button, Request Button; click Cancel.
6. Click Change Access again, choose access type "author", enter comment "Access Request", click Request.
7. Verify the toast "Successfully requested access to engine".
8. Log out and log back in as native admin (for cleanup).

### `FunctionPageFiltersTests.java`

`src/test/java/aicore/unit/function/FunctionPageFiltersTests.java`

Class setup: BeforeEach creates two functions (see test); AfterEach deletes both and logs out.

<a id="t-functionpagefilterstests-testvalidatefunctionfilter"></a>

#### Function catalog sort by name and by date created

- **Location:** `FunctionPageFiltersTests#testValidateFunctionFilter`
- **Tags:** none
- **Locks:** Function/weatherFunctionTest.zip (TestResources.WEATHER_FUNC_ZIP)
- **Needs:** uploaded test data file Function/weatherFunctionTest.zip (two functions must exist so ordering is meaningful)
- **Summary:** Verifies the Function catalog's sort order buttons: names ascending/descending, then "Date Created" ascending/descending.

**Steps**

(Class setup: BeforeEach logs in as native admin, deletes any leftover "TestFunction `<ts>`" and WeatherFunctionTest functions, creates a REST function "TestFunction `<timestamp>`" through the form (URL https://api.api-ninjas.com/v1/weather, GET, json, lat/lon parameters, function name "Weatherfunction"), then uploads weatherFunctionTest.zip through the API. AfterEach deletes both functions and logs out.)

1. Main menu > Function; click the "Ascending" sort button; verify names sorted A-Z.
2. Click "Descending"; verify names sorted Z-A.
3. Reopen Main menu > Function; choose sort-by "Date Created"; click Ascending; verify cards are sorted by date created ascending.
4. Click Descending; verify sorted by date created descending.

### `ViewExistingFunctionsOnCatalogPageTests.java`

`src/test/java/aicore/unit/function/ViewExistingFunctionsOnCatalogPageTests.java`

Class setup: BeforeEach uploads the weather function zip and edits its metadata (see the first test below).

<a id="t-viewexistingfunctionsoncatalogpagetests-testcardcontentfiltersanddeletefromdashboard"></a>

#### Function catalog card content, "My Functions" filters, access status, and delete pop-up

- **Location:** `ViewExistingFunctionsOnCatalogPageTests#testCardContentFiltersAndDeleteFromDashboard`
- **Tags:** none
- **Locks:** Function/weatherFunctionTest.zip (TestResources.WEATHER_FUNC_ZIP)
- **Needs:** uploaded test data file Function/weatherFunctionTest.zip
- **Summary:** On one uploaded function with edited metadata, verifies the catalog card content, each My Functions filter category, the Private -> Global access tooltip after making it public, and finally the delete confirmation pop-up and deletion.

**Steps**

(Class setup: BeforeEach logs in as native admin, uploads weatherFunctionTest.zip through the API, opens its page, edits metadata: tags embeddings + Test1, domains SAP + AI, data classification IP + PHI, data restrictions "IP Allowed" + "PHI Allowed"; submits and verifies the metadata-saved toast.)

1. Get the catalog id from the function page.
2. Main menu > Function; search WeatherFunctionTest; verify the card is shown, its id is shown, tags "embeddings, Test1", a created date, and icons lock, bookmark, delete.
3. Filters: for each of Tag (embeddings, Test1), Domain (SAP, AI), Data Classification (IP), Data Restrictions (IP Allowed): apply each value alone, verify the function stays listed, de-select.
4. Reopen the Function catalog, search, hover the access-status icon, verify tooltip "Private".
5. Open the function > Access Control > "Make Function Public".
6. Reopen the catalog, search, hover the icon, verify tooltip "Global".
7. Reopen the catalog, search, choose card option "Delete"; verify the message "Are you sure you want to delete this function? This action cannot be undone.", the function name and engine id are in the pop-up, and Cancel and Delete buttons exist.
8. Click Delete; verify toast "Successfully deleted WeatherFunctionTest"; log out.

<a id="t-viewexistingfunctionsoncatalogpagetests-testfilterfunctionalitydiscoverablefunctionstab"></a>

#### Discoverable Functions tab filters (as Editor)

- **Location:** `ViewExistingFunctionsOnCatalogPageTests#testFilterFunctionalityDiscoverableFunctionsTab`
- **Tags:** none
- **Locks:** Function/weatherFunctionTest.zip (TestResources.WEATHER_FUNC_ZIP)
- **Needs:** second user (Editor); uploaded test data file Function/weatherFunctionTest.zip
- **Summary:** Makes the function discoverable as admin, then as the Editor opens the "Discoverable Functions" list and verifies the function appears and the Data Classification / Data Restrictions filters work.

**Steps**

(Class setup: same upload + metadata edit as the previous test.)

1. Main menu > Function; verify the function is listed; open it.
2. Open Access Control and click "Make Discoverable".
3. Log out; log in as the Editor.
4. Main menu > Function; click "Discoverable Functions".
5. Verify WeatherFunctionTest is listed.
6. Apply each filter alone and de-select: Data Classification "IP", Data Restrictions "IP Allowed"; verify the function stays listed.
7. Log out; log in as native admin; navigate and delete the function; log out.

### `ViewFunctionDetailsTests.java`

`src/test/java/aicore/unit/function/ViewFunctionDetailsTests.java`

Class setup: BeforeEach uploads the weather function zip through the API; AfterEach deletes it.

<a id="t-viewfunctiondetailstests-testfunctionpage"></a>

#### Function page: usage, tools after MCP generation, and the Change Access button of a read-only member

- **Location:** `ViewFunctionDetailsTests#testFunctionPage`
- **Tags:** none
- **Locks:** Function/weatherFunctionTest.zip (TestResources.WEATHER_FUNC_ZIP)
- **Needs:** second user (Read-only/reader); uploaded test data file Function/weatherFunctionTest.zip; the server's MCP generation feature
- **Summary:** One upload of the weather function for three checks: usage examples tab, MCP tool generation (tool and input parameters), and what a read-only member sees on the function.

**Steps**

(Class setup: BeforeEach logs in as native admin and uploads weatherFunctionTest.zip through the API. AfterEach logs in as admin again, deletes the function, logs out. Each section first reopens the function's page as admin.)

1. Section "Usage": verify the catalog title WeatherFunctionTest; open the "Usage" tab; verify the examples "How to use in REST via Pixel", "How to use in Python", "How to use in Java".
2. Section "Validate the available tool ... after MCP Generation": open the "MCP" tab, click Generate MCP, verify the toast "MCP generated", verify a tool "Weather Function" is listed with input parameters lat and lon.
3. Section "Overview with a read-only member": verify the title; open Access Control, click Add Members, add the "read" user; log out; log in as the read-only user; Main menu > Function; open the function; verify a "Change Access" button is shown; log out; log in as admin; reopen the Function catalog and verify/open the function.

### `AWSComprehend_TestCases.java`

`src/test/java/aicore/unit/function/addNewFunction/AWSComprehend_TestCases.java`

Class setup: BeforeEach logs in as the native admin; AfterEach logs out.

<a id="t-awscomprehend-testcases-testconnectawscomprehendfunction"></a>

#### TC01_Verify connection of AWS Comprehend function

- **Location:** `AWSComprehend_TestCases#testConnectAWSComprehendFunction`
- **Tags:** none
- **Needs:** none beyond a running AI Core instance + admin login (dummy form values only, no real external service is contacted)
- **Summary:** Verifies that a "AWS Comprehend" function can be added: the form accepts the dummy values, the Connect button enables, the function is created in the catalog, and it is then deleted.

**Steps**

1. Main menu > Function > "Add Function"; select the type "AWS Comprehend".
2. Fill the form: Catalog Name=AWS-Comprehend + timestamp, Access Key=Test123, Secret Key=Test@123, Region=Asia.
3. Verify the "Connect" button is enabled (assert message: "'Connect' button is not enabled after filling all required fields").
4. Click Connect; copy the new catalog id.
5. Verify the toast "Successfully added function database to catalog".
6. Navigate to the function catalog and delete "AWS-Comprehend`<timestamp>`".

### `AWSImageTextExtraction_TestCases.java`

`src/test/java/aicore/unit/function/addNewFunction/AWSImageTextExtraction_TestCases.java`

Class setup: BeforeEach logs in as the native admin; AfterEach logs out.

<a id="t-awsimagetextextraction-testcases-testconnectawsimagetextextractionfunction"></a>

#### TC01_Verify connection of AWS Image Text Extraction function

- **Location:** `AWSImageTextExtraction_TestCases#testConnectAWSImageTextExtractionFunction`
- **Tags:** none
- **Needs:** none beyond a running AI Core instance + admin login (dummy form values only, no real external service is contacted)
- **Summary:** Verifies that a "AWS Image Text Extraction" function can be added: the form accepts the dummy values, the Connect button enables, the function is created in the catalog, and it is then deleted.

**Steps**

1. Main menu > Function > "Add Function"; select the type "AWS Image Text Extraction".
2. Fill the form: Catalog Name=AWS-Image-Text-Extraction + timestamp, Access Key=a123456789, Secret Key=test22, Region=us-east-1, S3 Bucket Engine Id=a123456789.
3. Verify the "Connect" button is enabled (assert message: "'Connect' button is not enabled after filling all required fields").
4. Click Connect; copy the new catalog id.
5. Verify the toast "Successfully added function database to catalog".
6. Navigate to the function catalog and delete "AWS-Image-Text-Extraction`<timestamp>`".

### `AWSPolly_TestCases.java`

`src/test/java/aicore/unit/function/addNewFunction/AWSPolly_TestCases.java`

Class setup: BeforeEach logs in as the native admin; AfterEach logs out.

<a id="t-awspolly-testcases-testconnectawspollyfunction"></a>

#### TC01_Verify connection of AWS Polly function

- **Location:** `AWSPolly_TestCases#testConnectAWSPollyFunction`
- **Tags:** none
- **Needs:** none beyond a running AI Core instance + admin login (dummy form values only, no real external service is contacted)
- **Summary:** Verifies that a "AWS Polly" function can be added: the form accepts the dummy values, the Connect button enables, the function is created in the catalog, and it is then deleted.

**Steps**

1. Main menu > Function > "Add Function"; select the type "AWS Polly".
2. Fill the form: Catalog Name=AWS-Polly + timestamp, Access Key=Test123, Secret Key=Test@123, Region=Asia.
3. Verify the "Connect" button is enabled (assert message: "'Connect' button is not enabled after filling all required fields").
4. Click Connect; copy the new catalog id.
5. Verify the toast "Successfully added function database to catalog".
6. Navigate to the function catalog and delete "AWS-Polly`<timestamp>`".

### `AWSTranscribe_TestCases.java`

`src/test/java/aicore/unit/function/addNewFunction/AWSTranscribe_TestCases.java`

Class setup: BeforeEach logs in as the native admin; AfterEach logs out.

<a id="t-awstranscribe-testcases-testconnectawstranscribefunction"></a>

#### TC01_Verify connection of AWS Transcribe function

- **Location:** `AWSTranscribe_TestCases#testConnectAWSTranscribeFunction`
- **Tags:** none
- **Needs:** none beyond a running AI Core instance + admin login (dummy form values only, no real external service is contacted)
- **Summary:** Verifies that a "AWS Transcribe" function can be added: the form accepts the dummy values, the Connect button enables, the function is created in the catalog, and it is then deleted.

**Steps**

1. Main menu > Function > "Add Function"; select the type "AWS Transcribe".
2. Fill the form: Catalog Name=AWS-Transcribe + timestamp, Access Key=a123456789, Secret Key=test22, Region=us-east-1, S3 Bucket Engine Id=a123456789.
3. Verify the "Connect" button is enabled (assert message: "'Connect' button is not enabled after filling all required fields").
4. Click Connect; copy the new catalog id.
5. Verify the toast "Successfully added function database to catalog".
6. Navigate to the function catalog and delete "AWS-Transcribe`<timestamp>`".

### `AzureDocumentIntelligence_TestCases.java`

`src/test/java/aicore/unit/function/addNewFunction/AzureDocumentIntelligence_TestCases.java`

Class setup: BeforeEach logs in as the native admin; AfterEach logs out.

<a id="t-azuredocumentintelligence-testcases-testconnectazuredocumentintelligencefunction"></a>

#### TC01_Verify connection of Azure Document Intelligence function

- **Location:** `AzureDocumentIntelligence_TestCases#testConnectAzureDocumentIntelligenceFunction`
- **Tags:** none
- **Needs:** none beyond a running AI Core instance + admin login (dummy form values only, no real external service is contacted)
- **Summary:** Verifies that a "Azure Document Intelligence" function can be added: the form accepts the dummy values, the Connect button enables, the function is created in the catalog, and it is then deleted.

**Steps**

1. Main menu > Function > "Add Function"; select the type "Azure Document Intelligence".
2. Fill the form: Catalog Name=Azure-Document-Intelligence + timestamp, URL=https://test.cognitiveservices.azure.com, API Key=Test123.
3. Verify the "Connect" button is enabled (assert message: "'Connect' button is not enabled after filling all required fields").
4. Click Connect; copy the new catalog id.
5. Verify the toast "Successfully added function database to catalog".
6. Navigate to the function catalog and delete "Azure-Document-Intelligence`<timestamp>`".

### `AzureSpeechToText_TestCases.java`

`src/test/java/aicore/unit/function/addNewFunction/AzureSpeechToText_TestCases.java`

Class setup: BeforeEach logs in as the native admin; AfterEach logs out.

<a id="t-azurespeechtotext-testcases-testconnectazurespeechtotextfunction"></a>

#### TC01_Verify connection of Azure Speech To Text function

- **Location:** `AzureSpeechToText_TestCases#testConnectAzureSpeechToTextFunction`
- **Tags:** none
- **Needs:** none beyond a running AI Core instance + admin login (dummy form values only, no real external service is contacted)
- **Summary:** Verifies that a "Azure Speech To Text" function can be added: the form accepts the dummy values, the Connect button enables, the function is created in the catalog, and it is then deleted.

**Steps**

1. Main menu > Function > "Add Function"; select the type "Azure Speech To Text".
2. Fill the form: Catalog Name=Azure-Speech-To-Text + timestamp, Speech Key=Test123, Speech region=Asia.
3. Verify the "Connect" button is enabled (assert message: "'Connect' button is not enabled after filling all required fields").
4. Click Connect; copy the new catalog id.
5. Verify the toast "Successfully added function database to catalog".
6. Navigate to the function catalog and delete "Azure-Speech-To-Text`<timestamp>`".

### `GoogleOCR_TestCases.java`

`src/test/java/aicore/unit/function/addNewFunction/GoogleOCR_TestCases.java`

Class setup: BeforeEach logs in as the native admin; AfterEach logs out.

<a id="t-googleocr-testcases-testconnectgoogleocrfunction"></a>

#### TC01_Verify connection of Google OCR function

- **Location:** `GoogleOCR_TestCases#testConnectGoogleOCRFunction`
- **Tags:** none
- **Needs:** none beyond a running AI Core instance + admin login (dummy form values only, no real external service is contacted; uploads Playground/dummy.pdf as a stand-in service account file)
- **Summary:** Verifies that a "Google OCR" function can be added: the form accepts the dummy values, the Connect button enables, the function is created in the catalog, and it is then deleted.

**Steps**

1. Main menu > Function > "Add Function"; select the type "Google OCR".
2. Fill the form: Catalog Name=Google-OCR + timestamp, Project Id=test-project-123, Processor Id=abc123, Region=us-east-1, Google Bucket Engine Id=a123456789.
3. Upload Playground/dummy.pdf through the file-upload field.
4. Verify the "Connect" button is enabled (assert message: "'Connect' button is not enabled after filling all required fields").
5. Click Connect; copy the new catalog id.
6. Verify the toast "Successfully added function database to catalog".
7. Navigate to the function catalog and delete "Google-OCR`<timestamp>`".

### `GoogleSpeechToText_TestCases.java`

`src/test/java/aicore/unit/function/addNewFunction/GoogleSpeechToText_TestCases.java`

Class setup: BeforeEach logs in as the native admin; AfterEach logs out.

<a id="t-googlespeechtotext-testcases-testconnectgooglespeechtotextfunction"></a>

#### TC01_Verify connection of Google Speech To Text function

- **Location:** `GoogleSpeechToText_TestCases#testConnectGoogleSpeechToTextFunction`
- **Tags:** none
- **Needs:** none beyond a running AI Core instance + admin login (dummy form values only, no real external service is contacted; uploads Playground/dummy.pdf as a stand-in service account file)
- **Summary:** Verifies that a "Google Speech To Text" function can be added: the form accepts the dummy values, the Connect button enables, the function is created in the catalog, and it is then deleted.

**Steps**

1. Main menu > Function > "Add Function"; select the type "Google Speech To Text".
2. Fill the form: Catalog Name=Google-Speech-To-Text + timestamp, Google Bucket Engine Id=a123456789.
3. Upload Playground/dummy.pdf through the file-upload field.
4. Verify the "Connect" button is enabled (assert message: "'Connect' button is not enabled after filling all required fields").
5. Click Connect; copy the new catalog id.
6. Verify the toast "Successfully added function database to catalog".
7. Navigate to the function catalog and delete "Google-Speech-To-Text`<timestamp>`".

### `LocalPythonFunction_TestCases.java`

`src/test/java/aicore/unit/function/addNewFunction/LocalPythonFunction_TestCases.java`

Class setup: BeforeEach logs in as the native admin; AfterEach logs out.

<a id="t-localpythonfunction-testcases-testconnectlocalpythonfunction"></a>

#### TC01_Verify connection of Local Python Function function

- **Location:** `LocalPythonFunction_TestCases#testConnectLocalPythonFunction`
- **Tags:** none
- **Needs:** none beyond a running AI Core instance + admin login (dummy form values only, no real external service is contacted)
- **Summary:** Verifies that a "Local Python Function" function can be added: the form accepts the dummy values, the Connect button enables, the function is created in the catalog, and it is then deleted.

**Steps**

1. Main menu > Function > "Add Function"; select the type "Local Python Function".
2. Fill the form: Catalog Name=Local-Python-Function + timestamp, Python File Name=test_function.py, Function Name (metadata)=TestFunction, Function Description (metadata)=Test Description.
3. Verify the "Connect" button is enabled (assert message: "'Connect' button is not enabled after filling all required fields").
4. Click Connect; copy the new catalog id.
5. Verify the toast "Successfully added function database to catalog".
6. Navigate to the function catalog and delete "Local-Python-Function`<timestamp>`".

### `REST_TestCases.java`

`src/test/java/aicore/unit/function/addNewFunction/REST_TestCases.java`

Class setup: BeforeEach logs in as the native admin; AfterEach logs out.

<a id="t-rest-testcases-testconnectrestfunction"></a>

#### TC01_Verify connection of REST function

- **Location:** `REST_TestCases#testConnectRESTFunction`
- **Tags:** none
- **Needs:** none beyond a running AI Core instance + admin login (dummy form values only, no real external service is contacted)
- **Summary:** Verifies that a "REST" function can be added: the form accepts the dummy values, the Connect button enables, the function is created in the catalog, and it is then deleted.

**Steps**

1. Main menu > Function > "Add Function"; select the type "REST".
2. Fill the form: Catalog Name=REST-Function + timestamp, URL=https://example.com/api, Http Method=POST, POST Message Body Type=json, Function Name (metadata)=TestFunction, Function Description (metadata)=Test Description.
3. Verify the "Connect" button is enabled (assert message: "'Connect' button is not enabled after filling all required fields").
4. Click Connect; copy the new catalog id.
5. Verify the toast "Successfully added function database to catalog".
6. Navigate to the function catalog and delete "REST-Function`<timestamp>`".

### `AllGuardrailPageTests.java`

`src/test/java/aicore/unit/guardrail/AllGuardrailPageTests.java`

Class setup: BeforeEach logs in as native admin, creates a Gliner guardrail "guardrail`<timestamp>`" through the form (model type Gliner, NER label "label", default threshold 1), then edits its metadata: details "Gliner guardrail", description "Test Gliner guardrail catalog", tags embeddings, Test1, Test2; domains SAP, AI, Finance; data classification IP, PHI, PII, Public; data restrictions IP Allowed, PHI Allowed, FOUO Allowed; submits and reads the saved toast. AfterEach logs in as admin, deletes the guardrail, logs out. (Created through the form, so no zip upload lock.)

<a id="t-allguardrailpagetests-testeditedmetadatacatalogcardfiltersandstatus"></a>

#### Guardrail catalog: edited metadata on the overview, catalog card, filters, and private to global access status

- **Location:** `AllGuardrailPageTests#testEditedMetadataCatalogCardFiltersAndStatus`
- **Tags:** none
- **Needs:** none beyond a running AI Core instance + admin login (Gliner guardrail type must be available in the add-guardrail form)
- **Summary:** Verifies that metadata edited on a guardrail shows on its Overview, on its catalog card, works with every catalog filter, and that the card's access tooltip goes from Private to Global after making it public.

**Steps**

1. Verify the "metadata saved" toast from setup, and on the guardrail page the description, tags, details, domains, data classifications and data restrictions match what was entered.
2. Main menu > Guardrail; search the guardrail name; verify its card appears.
3. Verify the catalog id, tags (embeddings, Test1, Test2), a created date, and icons lock, bookmark, delete on the card.
4. Apply each filter alone and de-select (Tag: embeddings, Test1; Domain: SAP, AI; Data Classification: IP, PHI, PII, Public; Data Restrictions: IP/PHI/FOUO Allowed); verify the guardrail stays listed.
5. Reopen the Guardrail catalog, search, hover the access-status icon, verify tooltip "Private".
6. Open the guardrail > Access Control > make the guardrail public.
7. Reopen the catalog, search, hover the icon, verify tooltip "Global".

### `AllGuardrailSortTests.java`

`src/test/java/aicore/unit/guardrail/AllGuardrailSortTests.java`

Class setup: BeforeEach logs in as native admin, creates two Gliner guardrails through the form ("abc guardrail`<ts>`" and "xyz guardrail`<ts>`"), then opens Main menu > Guardrail. AfterEach deletes both guardrails (no explicit logout).

<a id="t-allguardrailsorttests-testnameanddatecreatedsort"></a>

#### Name and Date Created sort of guardrails

- **Location:** `AllGuardrailSortTests#testNameAndDateCreatedSort`
- **Tags:** none
- **Needs:** none beyond a running AI Core instance + admin login
- **Summary:** Verifies the Guardrail catalog sort buttons: name ascending/descending (the default sort key), then "Date Created" ascending/descending.

**Steps**

1. Click the "Ascending" sort button; verify guardrail names are sorted A-Z.
2. Click "Descending"; verify names are sorted Z-A.
3. Choose sort-by "Date Created"; click Ascending; verify sorted by date created ascending.
4. Click Descending; verify sorted by date created descending.

### `GuardrailSpecificPageTests.java`

`src/test/java/aicore/unit/guardrail/GuardrailSpecificPageTests.java`

Class setup: BeforeEach logs in as native admin, creates a Gliner guardrail "guardrail`<ts>`" through the form, opens Main menu > Guardrail, searches for it and opens it. AfterEach deletes the guardrail.

<a id="t-guardrailspecificpagetests-testguardrailpage"></a>

#### Guardrail page: overview, usage, export, and tags edit

- **Location:** `GuardrailSpecificPageTests#testGuardrailPage`
- **Tags:** none
- **Needs:** none beyond a running AI Core instance + admin login (the export check downloads a file)
- **Summary:** One guardrail for four checks on its page: Overview description, Usage examples, export (download) of the catalog, and adding a tag via the metadata edit. Each section first navigates to the home page and reopens the guardrail from the catalog; first failure ends the test.

**Steps**

1. Section "Overview": click the Overview tab; verify the description reads "None" (empty).
2. Section "Usage": click the Usage tab; verify the examples "How to use in REST via Pixel" and "How to configure the guardrail pipeline JSON".
3. Section "Export": download the guardrail catalog (export); verify the downloaded file exists and its file name contains the guardrail id.
4. Section "Edit metadata tags": click the edit icon, enter tag "embeddings", submit; verify the page's tag list contains "embeddings".

### `AddGuardrailTests.java`

`src/test/java/aicore/unit/guardrail/add/AddGuardrailTests.java`

Class setup: BeforeEach logs in as native admin. AfterEach deletes any guardrail whose id was recorded (safety net).

<a id="t-addguardrailtests-testaddguardrails"></a>

#### Add Gliner and Detoxify guardrails through the form, and a Gliner guardrail from a zip

- **Location:** `AddGuardrailTests#testAddGuardrails`
- **Tags:** none
- **Locks:** Guardrail/Gliner.zip (TestResources.GLINER_ZIP)
- **Needs:** uploaded test data file Guardrail/Gliner.zip
- **Summary:** Creates a guardrail of each kind: Gliner through the form, Detoxify through the form, and Gliner from an uploaded zip; checks title (and creation toast for the first). Sections run in order; first failure ends the test.

**Steps**

1. Section "Gliner guardrail": Main menu > Guardrail > Add Guardrail; select model Gliner; enter catalog name "Gliner guardrail`<ts>`", NER labels "label", default threshold 1; click Connect; copy the guardrail id; verify the toast "Successfully added new guardrail to catalog" and the page title equals the catalog name; navigate and delete the guardrail.
2. Section "Detoxify guardrail": same flow with model Detoxify, catalog name "detoxify guardrail`<ts>`", threshold 1 (no NER labels); verify page title; delete the guardrail.
3. Section "Gliner guardrail from a zip": Main menu > Guardrail; delete any existing guardrail named "Gliner" (the zip has a fixed engine id); Add Guardrail; click the file-upload icon; upload Guardrail/Gliner.zip and verify the uploaded file name is Gliner.zip; click "Upload"; copy the guardrail id; verify the page title is "Gliner" (the guardrail is deleted in teardown).

### `HomePageSearchTests.java`

`src/test/java/aicore/unit/home/HomePageSearchTests.java`

Class setup: BeforeEach logs in as native admin; AfterEach logs out.

<a id="t-homepagesearchtests-testsearcheverycatalogtype"></a>

#### Home page search finds a new app, model, function and database

- **Location:** `HomePageSearchTests#testSearchEveryCatalogType`
- **Tags:** none
- **Needs:** uploaded test data file Database/diabetes.csv (created through the API); no real external service (the model uses a dummy OpenAI key, the function is a REST function with dummy values)
- **Summary:** Creates one app, model, function and database and verifies each can be found through the Home page search box and opened from the result. Each section deletes what it created in a finally block.

**Steps**

1. Search app: create a drag-and-drop app "Test app `<ts>`" (App Library > Create New App > Drag and Drop, name, description "Created by automation script", tags "Test1, Test2", Create); verify the app name; Main menu > Home; search the app name in the home search, verify the result is visible, select the result. Delete the app.
2. Search model: add an OpenAI GPT-4.1 model "Test model `<ts>`" with key Test@1234; copy its id; Home; search the name; verify the result; select it. Delete the model.
3. Search function: add a REST function "Test function `<ts>`" (api-ninjas weather URL, GET, json, header, lat/lon parameters) and get its id; Home; search by the function id; verify and select the result. Delete the function.
4. Search database: upload Database/diabetes.csv as a database "CSV db`<ts>`" through the API; Home; search by the database id; verify and select the result. Delete the database.

### `HomePageTests.java`

`src/test/java/aicore/unit/home/HomePageTests.java`

Class setup: BeforeEach logs in as native admin; AfterEach logs out.

<a id="t-homepagetests-testbuildpageandmainmenu"></a>

#### Build page titles, Get Started buttons, system apps and templates; each main menu entry opens its page

- **Location:** `HomePageTests#testBuildPageAndMainMenu`
- **Tags:** none
- **Needs:** legacy BI app and Terminal app deployed (the BI and Terminal system app cards must be displayed in the "Try these fan favorites" section)
- **Summary:** Verifies the Home > Build page (section titles, Get Started buttons, system app cards, Browse Templates) and that every main menu entry navigates to its page.

> **Tag mismatch:** asserts the "BI" and "Terminal" system app cards are displayed on the Build page, which most likely depends on the legacy BI app (and Terminal app) being deployed, but the test is not tagged needsBiApp. (Uncertain: the card may be rendered from a static list; not verified against a server.)

**Steps**

1. Main menu > Home; click the Build button.
2. Verify the titles are visible: "Experiment with AI in the Playground", "Get started with our tool", "Drag and drop blocks", "Develop in code", "Construct an agent", "Try these fan favorites".
3. Verify a "Get Started" button for each of "Drag and drop blocks", "Develop in code", "Construct an agent".
4. Verify system app cards "BI" and "Terminal" are displayed.
5. Verify the "Browse Templates" button (opens the templates page and returns).
6. For each main menu entry, open the main menu, click it and verify the URL: App Library -> #/app, Model -> #/model, Database -> #/database, Vector -> #/vector, Function -> #/function, Storage -> #/storage, Guardrail -> #/guardrail, Settings -> #/settings.

### `UserRegistrationTests.java`

`src/test/java/aicore/unit/home/UserRegistrationTests.java`

Class setup: AfterEach deletes the registered user (see test).

<a id="t-userregistrationtests-testregisteruser"></a>

#### Register a new user

- **Location:** `UserRegistrationTests#testRegisterUser`
- **Tags:** none
- **Needs:** server with self-registration ("Register Now") enabled on the login page; admin login for cleanup
- **Summary:** Registers a new user through the login page's "Register Now" form, verifies the success message, and logs in as that new user. The user is deleted by an admin afterwards.

**Steps**

(Teardown: if a user was registered, clears cookies, logs in as native admin, Settings > Admin > Member Settings, searches the user, deletes it, logs out.)

1. Navigate to the login page and click "Register Now".
2. Fill First Name "John", Last Name "Smith", Username "user`<ts>`", Email "user`<ts>`@gmail.com", Phone Number (10 digits), Phone Extention "123", Country Code "+91", Password "Pass@`<ts>`", Confirm Password (same).
3. Click Register.
4. Verify the login page shows "Account registration successful. Log in below."
5. Enter the new username and password and click Login.
6. Navigate to the home page.

### `AddAllModelsTests.java`

`src/test/java/aicore/unit/model/AddAllModelsTests.java`

Class setup: BeforeEach logs in as native admin. AfterEach deletes the model created by the test (if any) and logs out. All form values are dummy (e.g. Open AI Key=Test123); no real model provider is called.

<a id="t-addallmodelstests-testaddmodeltype"></a>

#### Add model type (parameterized, 14 cases) - create end to end and verify SMSS

- **Location:** `AddAllModelsTests#testAddModelType`
- **Tags:** none
- **Needs:** none beyond a running AI Core instance + admin login (dummy keys / endpoints only) Parameters (display name "[index] `<group>` -> `<model>`"), one case per form layout: OpenAI -> GPT-4.1; OpenAI -> text-embedding-3-large; AWS Bedrock -> Claude Opus 4.6 (Bedrock); AWS Bedrock -> Nova 2 Lite; Anthropic -> Claude Haiku 4.5; NVIDIA NIM -> EMBED QA 4; Azure OpenAI -> Azure Open AI; Azure OpenAI -> Claude (Azure); Azure OpenAI -> Other Azure OpenAI Model; Google Gemini -> Claude Haiku 4.5 (Vertex); Google Gemini -> Gemini 3.1 Pro Preview; Perplexity -> Sonar; Self Hosted -> Falcon; Self Hosted -> Other Self Hosted Embedding Model
- **Summary:** For each model type, opens the add-model form, checks its sections and mandatory fields, fills it with dummy values, creates the model, and verifies the resulting model title and its SMSS properties (name, model id, chat type, endpoint, init script, history, record flag, plus context window / max tokens on the Overview).

**Steps**

1. Main menu > Model > "Add Model"; click the group tab (e.g. OpenAI) and select the model.
2. Verify the form's General / Credentials / Settings sections list the expected fields for that layout (e.g. OpenAI: Catalog Name, Model, Chat Type; Open AI Key; Max Tokens, Context Window, Record Questions and Responses, Keep Conversation History, Init Script) and that the mandatory fields are marked required.
3. Fill every field of the case (e.g. Catalog Name=GPT-4-Model + timestamp, Chat Type=chat-completion, Open AI Key=Test123, Max Tokens=30, Context Window=2048, Record=true, Keep History=true).
4. Verify the "Create Model" button is enabled; click it.
5. Verify the toast "Successfully added LLM to catalog".
6. Copy the catalog id; verify the model page title equals the catalog name.
7. Open the SMSS tab and verify each expected SMSS property (e.g. ENGINE_DISPLAY_NAME, MODEL, CHAT_TYPE, INIT_MODEL_ENGINE, KEEP_CONVERSATION_HISTORY, KEEP_INPUT_OUTPUT, ENDPOINT / DEPLOYMENT_TYPE where applicable); verify Context window / Max output on Overview.
8. (Teardown) delete the created model.

<a id="t-addallmodelstests-testaddmodelformofothermodeltypes"></a>

#### Add model form of every other model type: sections, mandatory fields and model id

- **Location:** `AddAllModelsTests#testAddModelFormOfOtherModelTypes`
- **Tags:** none
- **Needs:** none beyond a running AI Core instance + admin login (nothing is created)
- **Summary:** Checks, without creating anything, the add-model form of the 65 model types that are not covered by the parameterized test above: correct sections, mandatory fields and (where the type prefills it) the model id the form fills in. Runs the types in order; first failure ends the test and names the type.

**Steps**

1. For each remaining type (group -> model): Main menu > Model > Add Model; click the group tab; select the model.
2. Verify the sections/fields and mandatory fields of its layout.
3. If the model id is prefilled by the type (not typed in by the user), verify the form's model field shows the expected id (e.g. gpt-5, gpt-image-1.5, text-embedding-3-small, ...).

Types covered: OpenAI: chatgpt-image-latest, GPT Image 1.5, GPT Image 1, gpt-image-1-mini, GPT-5, GPT-5 Mini, GPT-5 Nano, GPT-5.1, GPT-5.4, GPT-5.4 mini, GPT-5.4 nano, GPT-5.4 Pro, text-embedding-3-small, Other OpenAI Model, Other OpenAI Embedding Model. AWS Bedrock: Claude Sonnet 4.6 (Bedrock), Claude Sonnet 4.5 (Bedrock), Claude Haiku 4.5 (Bedrock), Claude Opus 4.5, Claude Sonnet 4 (Bedrock), Claude Opus 4.1, Amazon Nova 2 Sonic, Amazon Nova Canvas, Nova Lite, Nova Micro, Amazon Nova Premier, Nova Pro, Amazon Nova Reel, Amazon Nova Reel v1.1, Amazon Nova Sonic, Amazon Rerank 1.0, Amazon Titan Image Generator G1 v2, Amazon Titan Text Large, Other AWS Bedrock Model. Anthropic: Claude Opus 4.6, Claude Sonnet 4.6, Other Anthropic Model. Google Gemini: Claude Opus 4.6 (Vertex), Claude Sonnet 4.6 (Vertex), Gemini 3 Flash Preview, Gemini 3.1 Flash Lite Preview, Nano Banana Pro, Nano Banana 2, Gemini 2.5 Pro, Gemini 2.5 Flash, Gemini 2.5 Flash-Lite, Gemini 2.0 Flash 001, Nano Banana, Other Google Gemini Model. Perplexity: Sonar Pro, Sonar Reasoning Pro, Sonar Deep Research, Other Perplexity Model. Self Hosted: Flan T5 Large, Flan T5 XXL, Llama3 405B, Llama3 70B, Llama3 8B, Mosaic ML, Replit code model - 3b, Other Self Hosted Model.


### `AddModelPageTests.java`

`src/test/java/aicore/unit/model/AddModelPageTests.java`

Class setup: BeforeEach logs in as native admin, adds an OpenAI GPT-4.1 model "Model`<ts>`" (dummy key Test@1234) through the form, then opens it from the model catalog. AfterEach logs in as admin, deletes the model, logs out.

<a id="t-addmodelpagetests-testmodelpage"></a>

#### Model page: view SMSS, catalog id in usage examples, edit metadata, tools after MCP generation, and edit SMSS

- **Location:** `AddModelPageTests#testModelPage`
- **Tags:** none
- **Needs:** none beyond a running AI Core instance + admin login (no LLM response needed; dummy key)
- **Summary:** One model for five checks on its page; each section reopens the model from the catalog (after navigating to Home). First failing section ends the test. MCP generation comes after the metadata edit and the SMSS edit comes last because they change state.

**Steps**

1. Section "View SMSS": verify the model title; open the SMSS tab; verify ENGINE_DISPLAY_NAME equals the catalog name and VAR_NAME equals "myModel".
2. Section "Catalog id in usage examples": copy the model id; open the Usage tab; for each section count the occurrences of the model id: "How to use in REST via Pixel" 8, "How to use in Python" 1, "How to use with LangChain API" 1, "How to use with the OpenAI API" 13, "How to use in Java" 1.
3. Section "Edit model metadata": click the edit icon; enter details "GPT-4.1 model", description "This is GPT-4.1 test model", tags embeddings + Test1, domains SAP, AI, Finance, data classifications IP, PHI, PII, Public, data restrictions IP/PHI/FOUO Allowed; submit; verify description, details, tags, domains, classifications and restrictions on the Overview.
4. Section "Validate the available tool ... after MCP Generation for Model": copy the model id; open the "MCP" tab; click Generate MCP; verify the toast "MCP generated"; verify a tool "LLM" exists with input parameters useHistory, paramValues, media, engine, context, command, roomId, url.
5. Section "Edit SMSS": open the SMSS tab; click Edit SMSS; set KEEP_CONVERSATION_HISTORY=True and VAR_NAME=New_Name; click Update; reload the page; verify VAR_NAME is New_Name and KEEP_CONVERSATION_HISTORY is True.

### `ModelCatalogAccessControlTest.java`

`src/test/java/aicore/unit/model/ModelCatalogAccessControlTest.java`

Class setup: BeforeEach (shared by all three tests): logs in as native admin; Main menu > Model > Add Model; OpenAI > GPT-4.1; catalog name "GPT Model`<ts>`"; key Test@1234; creates; copies the id; verifies the title; Access Control > "Make Discoverable"; logs out; logs in as the Editor; Model > "Discoverable Models"; searches and opens the model; clicks request access; chooses "author", comment "Access Request", Request; logs out; logs in as native admin; opens the model > Access Control and reads the pending-requests text. AfterEach deletes the model and logs out. Needs the Editor user.

<a id="t-modelcatalogaccesscontroltest-acceptandvalidateuserinmemberlist-test"></a>

#### Accept access request and validate user in member list

- **Location:** `ModelCatalogAccessControlTest#AcceptAndValidateUserInMemberList_test`
- **Tags:** none
- **Needs:** second user (Editor)
- **Summary:** As owner, approves the Editor's pending Author access request and verifies the Editor is listed as an author member.

**Steps**

1. Expand "Pending Requests" in Access Control.
2. Perform "Approve" on the pending request.
3. Verify toast "Successfully approved user permissions".
4. Reload the page.
5. Verify the Editor appears in the members list with permission "author".

<a id="t-modelcatalogaccesscontroltest-rejectandvalidateusernotinmemberlist-test"></a>

#### Reject access request and validate user not in member list

- **Location:** `ModelCatalogAccessControlTest#RejectAndValidateUserNotInMemberList_test`
- **Tags:** none
- **Needs:** second user (Editor)
- **Summary:** As owner, rejects the Editor's pending access request and verifies the Editor is NOT listed as an author member.

**Steps**

1. Expand "Pending Requests" in Access Control.
2. Perform "Reject" on the pending request.
3. Verify toast "Successfully denied user permissions".
4. Reload the page.
5. Verify the Editor is not in the members list with permission "author".

<a id="t-modelcatalogaccesscontroltest-changerequestacessandaccept-test"></a>

#### Change requested access and accept

- **Location:** `ModelCatalogAccessControlTest#ChangeRequestAcessAndAccept_test`
- **Tags:** none
- **Needs:** second user (Editor)
- **Summary:** As owner, downgrades the requested role from author to read before approving, and verifies the Editor is listed with "read" permission.

**Steps**

1. Expand "Pending Requests" in Access Control.
2. Change the requested access role to "read".
3. Perform "Approve".
4. Verify toast "Successfully approved user permissions".
5. Reload the page.
6. Verify the Editor appears in the members list with permission "read".

### `ModelChatFunctionalityTests.java`

`src/test/java/aicore/unit/model/ModelChatFunctionalityTests.java`

Class setup: BeforeEach logs in as native admin, deletes any previous model and uploads Model/Llama3-70B-Instruct.zip through the API, then opens Main menu > Model. AfterEach logs in as admin, deletes the model, logs out.

<a id="t-modelchatfunctionalitytests-testmodelchat"></a>

#### Model chat

- **Location:** `ModelChatFunctionalityTests#testModelChat`
- **Tags:** `needsLlm (class-level @Tag)`
- **Locks:** Model/Llama3-70B-Instruct.zip (TestResources.LLAMA3_70B_INSTRUCT_ZIP)
- **Needs:** working LLM behind the uploaded Llama3-70B-Instruct model; uploaded test data file Model/Llama3-70B-Instruct.zip; user token limit not exhausted (a TODO notes it fails with "Token limit exceeded for user level")
- **Summary:** Opens the uploaded model's Chat tab, verifies the chat widget defaults, sends "Tell me a joke", verifies a response appears, then clears the chat.

**Steps**

1. Search the model catalog for Llama3-70B-Instruct and open it.
2. Click the Chat tab; verify the section "Chat with the Model" is displayed.
3. Verify the model id and name are displayed; Temperature = 0.1; Max Tokens = 2000; the input placeholder is "Ask a question... (Enter to send, Shift+Enter for new line)".
4. Type "Tell me a joke" and verify the Send button becomes active; click Send.
5. Verify a loader is displayed; verify a response is generated in the chat window.
6. Click "Clear All"; verify the chat window is cleared.

### `ModelPageFiltersTests.java`

`src/test/java/aicore/unit/model/ModelPageFiltersTests.java`

Class setup: BeforeEach logs in as native admin, adds two OpenAI GPT-5 models ("Ascending Model`<ts>`" then "Descending Model`<ts>`", dummy key), opens Main menu > Model. AfterEach logs in as admin, deletes both, logs out.

<a id="t-modelpagefilterstests-testsort"></a>

#### Model catalog sorted by name and by date created, ascending and descending

- **Location:** `ModelPageFiltersTests#testSort`
- **Tags:** none
- **Needs:** none beyond a running AI Core instance + admin login
- **Summary:** Verifies the Model catalog sort order by name, and by date created using the two models created in setup (the relative dates on cards are not usable).

**Steps**

1. Section "Sort by name": click sort order Ascending; verify all catalog names are sorted A-Z (case-insensitive); click Descending; verify Z-A.
2. Section "Sort by date created": navigate Home > Main menu > Model; search the shared timestamp so only the two test models show; select sort-by "Date Created"; click Ascending; verify the order is [Ascending Model, Descending Model] (creation order); click Descending; verify the order is reversed.

### `ModelSettingsTests.java`

`src/test/java/aicore/unit/model/ModelSettingsTests.java`

Class setup: BeforeEach logs in as native admin, adds an OpenAI GPT-4.1 model "Model`<ts>`" (dummy key), searches the catalog and opens it. AfterEach logs in as admin, deletes the model, logs out.

<a id="t-modelsettingstests-testmodelsettings"></a>

#### Model settings tab

- **Location:** `ModelSettingsTests#testModelSettings`
- **Tags:** none
- **Needs:** none beyond a running AI Core instance + admin login
- **Summary:** Verifies the Settings tab of a model shows the Private, Non Discoverable, Pending Requests, Members and Delete Model sections with the expected text and controls.

**Steps**

1. Click the Settings tab.
2. Verify the "Private" section, its text "No one outside of the specified member group can access", and the make-public toggle.
3. Verify the "Non Discoverable" section, its text "Users cannot discover Model, view its details, or request access when it is non-discoverable.", and the discoverable toggle.
4. Verify the Pending Requests section is visible and reads "N pending request(s)".
5. Verify the Members section, the search-members box and the Add Members button.
6. Verify the "Delete Model" section text "Permanently delete `<model>` for everyone who has access to it. This cannot be undone." and the Delete button.

### `ModelViewLogsTests.java`

`src/test/java/aicore/unit/model/ModelViewLogsTests.java`

Class setup: BeforeEach logs in as native admin, deletes any previous model and uploads Model/Perplexity.zip (model "Perplexity 1") through the API, opens Main menu > Model. AfterEach logs in as admin, deletes the model, logs out.

<a id="t-modelviewlogstests-testlogs"></a>

#### Model logs dashboard

- **Location:** `ModelViewLogsTests#testLogs`
- **Tags:** none
- **Needs:** uploaded test data file Model/Perplexity.zip (no resource lock is declared on it); no LLM response is needed because the chat steps are commented out (TODO: token limit)
- **Summary:** Opens the model's Insight / logs dashboard and verifies its heading, refresh button and sections, and either the log table with its columns or the "no logs" message.

**Steps**

1. Search the model catalog for "Perplexity 1" and open the model.
2. Navigate to the Model Insight (View Logs) dashboard.
3. Verify the dashboard heading, the Refresh button, the Event History section and the Prompt/ Response Timeline section.
4. If logs exist: verify the table exists with columns User, Session Id, Request, Response, Engine Type, Engine Name, Latency, Total Tokens, Timestamp, Status. Otherwise verify the no-logs message is shown (the expected case for a fresh model).

### `ViewAddModelOptionsTests.java`

`src/test/java/aicore/unit/model/ViewAddModelOptionsTests.java`

Class setup: BeforeEach logs in as native admin; AfterEach logs out.

<a id="t-viewaddmodeloptionstests-testverifymodeloptionsundereachgroup"></a>

#### Model options listed under every group tab of the add model page

- **Location:** `ViewAddModelOptionsTests#testVerifyModelOptionsUnderEachGroup`
- **Tags:** none
- **Needs:** none beyond a running AI Core instance + admin login
- **Summary:** Opens the Add Model page once and verifies that every group tab lists the expected model options. First failing group ends the test.

**Steps**

1. Main menu > Model > "Add Model".
2. For each group tab, click it and verify each expected model option is visible: All Providers (the union of all lists below plus bedrock/azure embedding options); Anthropic (Claude Haiku 4.5, Claude Opus 4.6, Claude Sonnet 4.6, Other Anthropic Model); AWS Bedrock (Claude/Nova/Titan/Rerank models and Other AWS Bedrock Model / Embedding Model); Azure OpenAI (Azure Open AI, Azure OpenAI Embeddings, Claude (Azure), Other Azure OpenAI Model/Embedding Model); Google Gemini (Claude ... (Vertex), Gemini 3.x / 2.x, Nano Banana ..., Other Google Gemini Model); NVIDIA NIM (EMBED QA 4, Rerank QA Mistral 4B, Other NVIDIA NIM Model); OpenAI (chatgpt-image-latest, GPT Image 1.5/1, gpt-image-1-mini, GPT-4.1, GPT-5 family, GPT-5.1, GPT-5.4 family, gpt-audio, text-embedding-3-large/small, Other OpenAI Model/Embedding Model); Perplexity (Sonar, Sonar Pro, Sonar Reasoning Pro, Sonar Deep Research, Other Perplexity Model); Self Hosted (Falcon, Flan T5 Large/XXL, Llama3 405B/70B/8B, Mosaic ML, Replit code model, Other Self Hosted Model/Embedding Model); Embedded (NeMo, Orca, Replit Code Model, Stablity AI, Other Embedded Model).

### `ViewExistingModelOnCatalogPage.java`

`src/test/java/aicore/unit/model/ViewExistingModelOnCatalogPage.java`

Class setup: BeforeEach logs in as native admin, creates an OpenAI GPT-4.1 model "GPT Model`<ts>`" (dummy key Test@1234) through the form, copies its id and verifies the title. AfterEach deletes the model (if still present) and logs out.

<a id="t-viewexistingmodeloncatalogpage-viewexistingmodeloncatalogpage-test"></a>

#### Model catalog page: card content, filters and bookmark, private to global access status, and delete from the card

- **Location:** `ViewExistingModelOnCatalogPage#viewExistingModelOnCatalogPage_test`
- **Tags:** none
- **Needs:** none beyond a running AI Core instance + admin login
- **Summary:** One model checked on the Model catalog: metadata edit, card content, filters plus bookmark/unbookmark, access status Private -> Global, and the delete pop-up (last, since it deletes the model). First failing section ends the test.

**Steps**

1. Section "Edit metadata": get the catalog id; click edit; tags "embeddings, Test1"; domains "SAP, AI"; data classification IP, PHI; data restrictions "IP Allowed", "PHI Allowed"; submit.
2. Section "Content of catalog card": Main menu > Model; search; verify the model is displayed, its id on the card, tags "embeddings, Test1", icons lock, bookmark, delete.
3. Section "Filters and bookmark": reopen the catalog, search; apply filter values SAP, AI, embeddings, Test1, IP, IP Allowed; click bookmark on the model card and verify it is listed in the Bookmarked section; click unbookmark.
4. Section "Access status": reopen the catalog, search; hover the access icon, verify "Private"; open the model > Access Control > make the model public; reopen the catalog, search; hover, verify "Global".
5. Section "Delete from the catalog card": reopen the catalog, search; choose card option "Delete"; verify the message "Are you sure you want to delete this model? This action cannot be undone.", the model name and engine id are shown, and Cancel and Delete buttons exist; click Delete; verify toast "Successfully deleted `<model name>`".

### `ModelCatalogAuthorPermissions.java`

`src/test/java/aicore/unit/model/permissions/ModelCatalogAuthorPermissions.java`

Class setup: BeforeEach clears tracked catalog resources, logs in as the Author user, creates an OpenAI GPT-4.1 model "Model`<ts>`" (dummy key) through the form, copies its id and verifies the title. AfterEach deletes tracked catalogs (unless the test already deleted the model) and logs out.

<a id="t-modelcatalogauthorpermissions-permissions"></a>

#### Model Catalog - Author - View tabs and member setting, add and delete editor and read members, delete model

- **Location:** `ModelCatalogAuthorPermissions#permissions`
- **Tags:** `regression (class-level @Tag)`
- **Needs:** non-admin Author user (creates the model); Editor and Read users to add as members
- **Summary:** One model for the Author's permissions: can see all tabs and the Add Member button, can add and delete Editor and Read members, and can delete the model. Each section logs in as Author and reopens the model page; first failure ends the test.

**Steps**

1. Section "View Overview, Usage, SMSS Details, Edit SMSS, Access Control, Member setting": verify the Author can view Overview, Usage, SMSS and Settings tabs; open the SMSS tab and verify the Edit SMSS button is visible; open Access Control and verify the Add Member button is visible.
2. Section "Add and Delete editor Member": Access Control > Add Members > add "Editor"; search the user list for Editor; delete the added member.
3. Section "Add and Delete read Member": same flow with "Read".
4. Section "Delete Model": Access Control > click the Delete button; verify the delete succeeded (no permission error).

### `ModelCatalogEditorPermissions.java`

`src/test/java/aicore/unit/model/permissions/ModelCatalogEditorPermissions.java`

Class setup: BeforeEach logs in as the Author, creates an OpenAI GPT-4.1 model "Catalog`<ts>`" (dummy key), copies its id, adds the Editor user as member (Access Control > Add Members > Editor), logs out, logs in as the Editor, opens the model from the catalog and verifies the title. AfterEach logs in as the Author, deletes the model, logs out.

<a id="t-modelcatalogeditorpermissions-permissions"></a>

#### Model Catalog - Editor - View Overview,Usage,Access Control,Member setting; Not View SMSS,Edit SMSS; Add and Delete read Member

- **Location:** `ModelCatalogEditorPermissions#permissions`
- **Tags:** none
- **Needs:** non-admin Author and Editor users, plus a Read user to add as a member
- **Summary:** Verifies an Editor member of a model sees Overview, Usage and Access Control (with Add Member) but not the SMSS or Edit SMSS, and can add and remove Read members. Each section logs in as Editor and reopens the model; first failure ends the test.

**Steps**

1. Section "View ... Not View SMSS,Edit SMSS": verify the Editor can view Overview, Usage and Access Control; cannot view SMSS or the Edit SMSS button; open Access Control and verify the Add Member button is visible.
2. Section "Add and Delete read Member": Access Control > Add Members > add "Read"; search the members by role Read; delete the added member.

### `ModelCatalogReadOnlyPermission.java`

`src/test/java/aicore/unit/model/permissions/ModelCatalogReadOnlyPermission.java`

Class setup: BeforeEach logs in as native admin, creates an OpenAI GPT-4.1 model "Catalog`<ts>`" (dummy key), copies its id, adds the Read user as a member, logs out, logs in as the read-only user, opens the model from the catalog and verifies the title. AfterEach logs in as native admin, deletes the model, logs out.

<a id="t-modelcatalogreadonlypermission-readmemberseesoverviewandusageonly"></a>

#### Model Catalog - Read - View Overview,Usage; Not View SMSS,Edit SMSS,Access Control,Member setting

- **Location:** `ModelCatalogReadOnlyPermission#readMemberSeesOverviewAndUsageOnly`
- **Tags:** none
- **Needs:** second user (Read-only)
- **Summary:** Verifies a Read member of a model sees only Overview and Usage, and no SMSS, Edit SMSS, Access Control or Add Member button.

**Steps**

1. Verify the Read user can view Overview.
2. Verify the Read user can view Usage.
3. Verify the Read user cannot view SMSS.
4. Verify the Read user cannot see the Edit SMSS button.
5. Verify the Read user cannot view Access Control.
6. Verify the Add Member button is not visible.

### `AppNotificationTests.java`

`src/test/java/aicore/unit/notifications/app/AppNotificationTests.java`

Class setup: BeforeEach logs in as native admin and creates a Drag and Drop app "Testapp`<ts>`" (App Library > Create New App > Drag and Drop > name > Create). AfterEach logs out, logs in as admin, deletes the app, logs out.

<a id="t-appnotificationtests-verifyappmemberandaccessrequestnotifications"></a>

#### App notifications: a newly added member is notified, then (after removing the member) an access request approved by the owner notifies the requester

- **Location:** `AppNotificationTests#verifyAppMemberAndAccessRequestNotifications`
- **Tags:** none
- **Needs:** second user (Editor); no LLM
- **Summary:** Two notification flows on one app: (a) an Editor added by the owner gets an "added as" notification; (b) after removal, the Editor requests Author access to the discoverable app and, once the owner approves, receives an "approved" notification.

**Steps**

1. Open the app's Settings > Access Control > Add Members > add "Editor".
2. Log out; log in as Editor; App Library; click the notification bell; verify the message "You are added as Editor to `<app>` by `<admin username>`."; close the notification pane; log out.
3. Log in as admin; open the app (App Library, search, card, Edit) > Settings > Access Control; search Editor and delete the member; click "Make Discoverable"; log out.
4. Log in as Editor; App Library > Discoverable apps; search the app; open its card; click request access; choose "author", comment "Access Request", Request; log out.
5. Log in as admin; open the app's Access Control; verify the pending text "1 pending request"; expand pending requests; Approve; verify toast "Successfully approved user permissions"; log out.
6. Log in as Editor; open the notification bell; verify "Your request for Author permission on `<app>` has been approved by `<admin username>`."; close the pane; log out; log back in as admin.

### `NotificationsTests.java`

`src/test/java/aicore/unit/notifications/model/NotificationsTests.java`

Class setup: BeforeEach logs in as native admin and creates an OpenAI GPT-4.1 model "Model`<ts>`" (dummy key Test@1234) through the form. AfterEach logs in as admin and deletes the three models (main, denied, approved), then logs out.

<a id="t-notificationstests-verifymodelnotifications"></a>

#### Validate model notifications: newly added member and all owners receive a notification, read, unread and clear all notifications, notification message for a denied and an accepted access request

- **Location:** `NotificationsTests#verifyModelNotifications`
- **Tags:** none
- **Needs:** native admin (owner) plus Author and Editor users; no LLM
- **Summary:** One long scenario with three models: owner is notified of an added Author and uses the Unread/Read/Clear All notification controls; Editor is notified of being added; Editor requests Author access to two discoverable models, one rejected and one approved, and receives the matching notifications; the other owner (Author) is notified that the Editor was added. Steps run in order; first failure ends the test.

**Steps**

1. As native admin (owner): model page > Access Control > Add Members > add "Author"; open the notification bell and verify "`<Author display name>` has been added as Author to `<model>` by you."; open Unread tab, click the notification and verify it leaves Unread; open Read tab and verify it is there; click "Clear All" and verify the Read section is blank; close the pane.
2. Open the model's Access Control (via Model catalog search) and add "Editor".
3. Create a second model "ModelDenied`<ts>`" and make it discoverable.
4. Create a third model "ModelApproved`<ts>`" and make it discoverable.
5. Log out; log in as Editor; open Model; bell: verify "You are added as Editor to `<model>` by `<admin>`."; close the pane.
6. As Editor: Model > Discoverable Models; search the denied model; request access: "author", comment "Access Request"; repeat for the approved model.
7. Log out; log in as native admin; open the denied model's Access Control; verify "1 pending request"; expand; Reject; verify toast "Successfully denied user permissions".
8. Same for the approved model: verify "1 pending request"; Approve; verify toast "Successfully approved user permissions".
9. Log out; log in as Editor; bell: verify "Your request for Author permission on `<denied model>` has been denied by `<admin>`."; close; bell: verify "... `<approved model>` has been approved by `<admin>`."
10. Log out; log in as Author; Model page; bell: verify "`<Editor display name>` has been added as Editor to `<model>` by `<admin>`."; close; log out; log in as admin for cleanup.

<a id="section-5"></a>

## Section 5: playground/\*\*, settings/\*\*, storage/\*\*, vector/\*\* (src/test/java/aicore/unit) — 41 tests in 30 files

Notes that apply to the whole section - "admin login" below means the native/admin accounts of the AbstractPlaywrightTestBase helpers: loginNativeAdmin / loginAdmin (admin), loginAuthor, loginEditor, loginReadOnly (the Read-Only user). Author / Editor / Read-Only users are accounts the test environment must already have configured. - "dummy OpenAI model" = a catalog model of type OpenAI / GPT-4.1 created through Add Model with the fake key "Test@1234"; it is only a catalog entry and is never called. - Many tests here are "consolidated": one login and one test method run several former scenarios in order (Steps.run / Steps.forEachCase); the first failing section ends the test. - Three classes in this slice contain no @Test of their own and are described only by a header: AbstractPlaygroundChatTests (base class), AbstractTeamPermissionsTest (helper base class) and VectorTestUtils (helper class).

### `AbstractPlaygroundChatTests.java`

`src/test/java/aicore/unit/playground/AbstractPlaygroundChatTests.java`

Abstract base class (no tests of its own). Tag: needsLlm (inherited by every subclass). Concrete subclasses that run with it: PlaygroundChatManageTests, PlaygroundChatNegativeTests, PlaygroundChatSmokeTests, PlaygroundChatUpdateTests. Class setup (@BeforeEach): log in as the native admin, then upload the model zip Model/Llama3-70B-Instruct.zip as model "Llama3-70B-Instruct". Class teardown (@AfterEach): log in as native admin; for each chat the test registered, open Playground and delete that chat (failures only logged); delete the agent/workspace the test created (if any); delete any extra models the test uploaded or created; delete the Llama3-70B-Instruct model catalog entry; log out. Provides helpers: newChat() (unique chat id = timestamp), createAgent() (creates a Playground workspace named "PlaygroundChatAgent`<timestamp>`", description "Agent created by automation script"), openNewChat(kind) (MODEL = plain model chat; AGENT = chat inside that workspace; FILES = chat with Playground/Hello.txt attached), signInAsAuthor / signInAsNativeAdmin (switch user).

### `PlaygroundAttachmentTests.java`

`src/test/java/aicore/unit/playground/PlaygroundAttachmentTests.java`

Class setup: none before. @AfterEach goes to the home page and logs out.

<a id="t-playgroundattachmenttests-testuploadattachments"></a>

#### Playground upload attachments: xlsx, png, zip, txt, html and pdf

- **Location:** `PlaygroundAttachmentTests#testUploadAttachments`
- **Tags:** none
- **Needs:** none beyond a running AI Core instance + admin login; test files Playground/Employee.xlsx, Image.png, mcp.zip, Test.txt, cucumberreport.html, dummy.pdf (src/test/resources/data/Playground)
- **Summary:** Verifies the Playground chat box accepts file attachments of six different types and shows each uploaded file by name. Attachments are only attached, no prompt is sent.

**Steps**

1. Log in as native admin; register a dialog handler that accepts the "leave page" prompt a pending attachment triggers.
2. Home page > Build > open the Playground app and close the welcome tour.
3. For each file in order (Employee.xlsx, Image.png, mcp.zip, Test.txt, cucumberreport.html, dummy.pdf): a. Click the "Add files, agents, and more" button. b. Verify the menu option "Attach Files" is shown, and select it. c. Upload the file through the file chooser. d. Verify an attachment tile for that file extension appears and its name contains the file name.

### `PlaygroundChatManageTests.java`

`src/test/java/aicore/unit/playground/PlaygroundChatManageTests.java`

Class setup: inherited from AbstractPlaygroundChatTests (login as native admin, upload Llama3-70B-Instruct model; teardown deletes chats, agent and model).

<a id="t-playgroundchatmanagetests-testmanageagentchats"></a>

#### Manage agent chats

- **Location:** `PlaygroundChatManageTests#testManageAgentChats`
- **Tags:** `needsLlm (inherited)`, `regression`
- **Locks:** Model/Llama3-70B-Instruct.zip
- **Needs:** LLM (Llama3-70B-Instruct answering prompts), a second user (Author) to check chat privacy
- **Summary:** For an agent (workspace) chat, creates two answered chats and verifies the All chats list, search, reopening a chat, sidebar toggle, Home, tour, user menu, that another user cannot see the chats, and chat deletion. Runs the shared "manage chats" flow with ChatKind.AGENT.

**Steps**

1. Create an agent/workspace "PlaygroundChatAgent`<ts>`"; open Playground, select the workspace in a new chat, select model Llama3-70B-Instruct.
2. Send prompt "`<chatId1>` Reply with the word OK" and wait for the answer (kept as the older answer).
3. Open a second new agent chat the same way and send "`<chatId2>` Reply with the word OK".
4. Open "All chats"; verify both chats are listed and that the newer chat is listed above the older.
5. Search All chats by the older chat id: verify the older is listed and the newer is not; search for "zzz_none": verify "no chats found".
6. Search the older chat id again and open it from All chats; verify there is exactly 1 answer and its text equals the earlier answer.
7. Open the sidebar; verify expanded; toggle -> verify collapsed; toggle -> verify expanded.
8. Click "Go home"; verify the prompt placeholder "How can I help you today?".
9. Launch the tour from the user menu; verify it has steps; skip it.
10. Open the user menu and verify it.
11. Switch to the Author user; open Playground > All chats; verify neither chat is listed; switch back to the native admin.
12. Open Playground; delete the older chat and verify it is gone; delete the newer chat and verify it is gone.

<a id="t-playgroundchatmanagetests-testmanagechatwithfileschats"></a>

#### Manage chat-with-files chats

- **Location:** `PlaygroundChatManageTests#testManageChatWithFilesChats`
- **Tags:** `needsLlm (inherited)`, `regression`
- **Locks:** Model/Llama3-70B-Instruct.zip
- **Needs:** LLM (Llama3-70B-Instruct answering prompts), a second user (Author), test file Playground/Hello.txt
- **Summary:** Same "manage chats" flow as test [2], but for chats created with an attached file.

**Steps**

1. Open Playground, attach Playground/Hello.txt ("Add files, agents, and more" > "Add Documents"), select model Llama3-70B-Instruct.
2. Send "`<chatId1>` Which fruit is mentioned in Hello.txt?" and wait for the answer.
3. Open another new chat with Hello.txt attached and send "`<chatId2>` Which fruit is mentioned in Hello.txt?".

4-12. Same as steps 4-12 of test [2] (All chats listing/order, search incl. "zzz_none", reopen and compare the first answer, sidebar collapse/expand, Go home, tour, user menu, check the Author cannot see the chats, delete both chats and verify).


### `PlaygroundChatNegativeTests.java`

`src/test/java/aicore/unit/playground/PlaygroundChatNegativeTests.java`

Class setup: inherited from AbstractPlaygroundChatTests (login native admin, upload Llama3-70B-Instruct; teardown also deletes the extra "RevokedModel..." model the failure test creates).

<a id="t-playgroundchatnegativetests-testinvalidinputishandledsafely"></a>

#### Invalid input in a {kind} chat is handled safely   (parameterized: ChatKind = MODEL, AGENT, FILES)

- **Location:** `PlaygroundChatNegativeTests#testInvalidInputIsHandledSafely`
- **Tags:** `needsLlm (inherited)`, `regression`
- **Locks:** Model/Llama3-70B-Instruct.zip
- **Needs:** Llama3-70B-Instruct model uploaded; Hello.txt (FILES); workspace is created for AGENT
- **Summary:** Verifies the Playground rejects or safely handles bad input: blank prompts are not sent, HTML/script text in a prompt is not executed, an oversize prompt shows an error and the chat stays usable, and a logged-out session is redirected to login.

> **Tag mismatch:** tagged needsLlm by inheritance but the test never waits for an LLM answer (it only checks that bad input is rejected/handled); a working model is probably only needed for the XSS prompt to be submitted.

**Steps**

1. Open a new chat of the given kind (MODEL / AGENT / FILES) with model Llama3-70B-Instruct.
2. Verify the "Ask the AI" button is disabled when empty; type three spaces; verify the prompt is not sent and no application error is shown; clear the prompt.
3. Send the prompt "`<chatId>` `<img src=x onerror=...><script>`window.__pwXss=1&lt;/script>"; wait for the URL to become #/room/...; verify the window.__pwXss flag was NOT set and no application error is shown.
4. Paste a 200,000-character prompt and click "Ask the AI"; verify an error message is shown, no application error occurs, and the prompt box is still usable.
5. Go to the home page and log out; navigate back to the Playground URL; verify redirect to login.

<a id="t-playgroundchatnegativetests-testdeniedmicrophoneshowsmessage"></a>

#### Denied microphone in a {kind} chat shows a message   (parameterized: ChatKind = MODEL, AGENT, FILES)

- **Location:** `PlaygroundChatNegativeTests#testDeniedMicrophoneShowsMessage`
- **Tags:** `needsLlm (inherited)`, `regression`, `feBug`
- **Locks:** Model/Llama3-70B-Instruct.zip
- **Needs:** Llama3-70B-Instruct model uploaded; browser without microphone permission (default test browser); workspace for AGENT; Hello.txt for FILES
- **Summary:** Verifies that clicking the record (microphone) button when microphone permission is denied shows a message and does not break the prompt box.

> **Tag mismatch:** tagged needsLlm by inheritance but never sends a prompt, so no LLM response is needed.

**Steps**

1. Open a new chat of the given kind with model Llama3-70B-Instruct.
2. Click the "Record the Model" button.
3. Verify a microphone-permission message is shown.
4. Verify the prompt box is still usable.

<a id="t-playgroundchatnegativetests-testinvalidattachmentsarerejected"></a>

#### Invalid attachments are rejected

- **Location:** `PlaygroundChatNegativeTests#testInvalidAttachmentsAreRejected`
- **Tags:** `needsLlm (inherited)`, `regression`, `feBug`
- **Locks:** Model/Llama3-70B-Instruct.zip
- **Needs:** Llama3-70B-Instruct model uploaded; Playground/Hello.txt; creates temp files on disk
- **Summary:** Verifies the Playground refuses an unsupported file type and an empty file when attached to a files chat, while the valid fixture attachment stays.

> **Tag mismatch:** tagged needsLlm by inheritance but never sends a prompt, so no LLM response is needed.

**Steps**

1. Open a new FILES chat (Hello.txt attached) with model Llama3-70B-Instruct.
2. Create a temp "auto\*.exe" file with text content and an empty "empty\*.txt" file.
3. For each: click the add-files button, upload the file, verify an "attachment rejected" message.
4. Verify 0 ".exe" tiles and exactly 1 ".txt" tile (Hello.txt) remain, and the prompt box is usable.
5. Delete the temp files.

<a id="t-playgroundchatnegativetests-testproviderfailureandcancelleddelete"></a>

#### Provider failure and cancelled delete in a {kind} chat   (parameterized: ChatKind = MODEL, AGENT, FILES)

- **Location:** `PlaygroundChatNegativeTests#testProviderFailureAndCancelledDelete`
- **Tags:** `needsLlm (inherited)`, `regression`
- **Locks:** Model/Llama3-70B-Instruct.zip
- **Needs:** LLM (Llama3-70B-Instruct) for the answered chat and the recovery prompt; internet is NOT needed for the failing model (fake OpenAI key "Test@1234"); Hello.txt for FILES
- **Summary:** Verifies that cancelling the chat-delete confirmation keeps the chat, that a model with an invalid (revoked) key fails safely without leaking the key, and that switching back to the good model works.

**Steps**

1. Open a new chat of the given kind and send the first prompt ("Reply with the word OK", or the Hello.txt fruit question for FILES); wait for the answer.
2. Open All chats, search the chat id, click delete on the chat, cancel the confirmation; verify the chat is still listed.
3. Add an OpenAI GPT-4.1 model "RevokedModel`<ts>`" with key "Test@1234" through Add Model.
4. Open a new chat of the same kind using the revoked model; send "Reply with the word OK".
5. Verify an error message is shown and the key "Test@1234" is not displayed anywhere.
6. Switch the chat model to Llama3-70B-Instruct, send "Reply with the word OK", and verify the answer contains "OK".

### `PlaygroundChatSmokeTests.java`

`src/test/java/aicore/unit/playground/PlaygroundChatSmokeTests.java`

Class setup: inherited from AbstractPlaygroundChatTests (login native admin, upload Llama3-70B-Instruct; teardown deletes chats, agent, model). All three tests share one flow: "verify chat lifecycle".

<a id="t-playgroundchatsmoketests-testmodelchatlifecycle"></a>

#### Model chat lifecycle

- **Location:** `PlaygroundChatSmokeTests#testModelChatLifecycle`
- **Tags:** `needsLlm (inherited)`, `smoke`
- **Locks:** Model/Llama3-70B-Instruct.zip
- **Needs:** LLM (Llama3-70B-Instruct)
- **Summary:** Smoke test of a plain model chat: ask a question, get an answer, find the chat in All chats, delete it.

**Steps**

1. Open Playground, start a new MODEL chat with model Llama3-70B-Instruct.
2. Send "`<chatId>` Reply with the word OK"; wait for the answer; verify it contains "OK".
3. Open All chats, search the chat id, verify the chat is listed.
4. Delete the chat; verify it is deleted.

<a id="t-playgroundchatsmoketests-testagentchatlifecycle"></a>

#### Agent chat lifecycle

- **Location:** `PlaygroundChatSmokeTests#testAgentChatLifecycle`
- **Tags:** `needsLlm (inherited)`, `smoke`
- **Locks:** Model/Llama3-70B-Instruct.zip
- **Needs:** LLM (Llama3-70B-Instruct)
- **Summary:** Same lifecycle as [8], but the chat belongs to a newly created agent (workspace).

**Steps**

1. Create workspace "PlaygroundChatAgent`<ts>`"; open a new AGENT chat (workspace selected) with model Llama3-70B-Instruct.

2-4. As steps 2-4 of [8] (ask, verify answer contains "OK", list in All chats, delete and verify).


<a id="t-playgroundchatsmoketests-testchatwithfileslifecycle"></a>

#### Chat with files lifecycle

- **Location:** `PlaygroundChatSmokeTests#testChatWithFilesLifecycle`
- **Tags:** `needsLlm (inherited)`, `smoke`
- **Locks:** Model/Llama3-70B-Instruct.zip
- **Needs:** LLM (Llama3-70B-Instruct) able to read the attached text; Playground/Hello.txt
- **Summary:** Same lifecycle as [8] for a chat with an attached file, checking the answer uses the file.

**Steps**

1. Open Playground, attach Playground/Hello.txt, select model Llama3-70B-Instruct.
2. Send "`<chatId>` Which fruit is mentioned in Hello.txt?"; wait for the answer; verify it contains "pineapple".

3-4. As steps 3-4 of [8] (list in All chats, delete and verify).


### `PlaygroundChatTests.java`

`src/test/java/aicore/unit/playground/PlaygroundChatTests.java`

Class tags: regression, needsLlm. (Converted from the PlaygroundChat Cucumber feature.) Class setup: clear tracked catalogs; log in as admin; upload Llama3-70B-Instruct.zip via the API-based catalog setup; Home > Build > open the Playground app; close the welcome tour. Teardown: delete the tracked catalogs (the model), go home, log out.

<a id="t-playgroundchattests-validateplaygroundchatprompt"></a>

#### Validate Playground chat validations - add/remove history prompt

- **Location:** `PlaygroundChatTests#validatePlaygroundChatPrompt`
- **Tags:** `regression`, `needsLlm`
- **Locks:** Model/Llama3-70B-Instruct.zip
- **Needs:** LLM (the uploaded Llama3-70B-Instruct must answer)
- **Summary:** Verifies the Playground home prompt box (placeholder, Ask button disabled/enabled), that a prompt returns a model response, and that the sidebar can be toggled. (The history verify/hover/delete steps of the source feature are commented out, so only the response is checked.)

**Steps**

1. Verify the prompt placeholder "How can I help you today?".
2. Verify the "Ask the AI" button is disabled.
3. Type "tell me a joke"; verify "Ask the AI" is enabled.
4. Click "Ask the AI"; wait for the model response; verify the response is displayed.
5. Click the sidebar toggle button.

### `PlaygroundChatUpdateTests.java`

`src/test/java/aicore/unit/playground/PlaygroundChatUpdateTests.java`

Class setup: inherited from AbstractPlaygroundChatTests (login native admin, upload Llama3-70B-Instruct). Both tests also upload the extra model "Perplexity 1" (Model/Perplexity.zip); teardown deletes it. Both tests share one flow: "verify chat can be updated".

<a id="t-playgroundchatupdatetests-testupdatemodelchat"></a>

#### Update model chat

- **Location:** `PlaygroundChatUpdateTests#testUpdateModelChat`
- **Tags:** `needsLlm (inherited)`, `regression`
- **Locks:** Model/Llama3-70B-Instruct.zip, Model/Perplexity.zip
- **Needs:** LLM — both Llama3-70B-Instruct and the "Perplexity 1" model must really answer (Perplexity needs its own API credentials/internet); prompt-optimizer LLM; Playground/Hello.txt
- **Summary:** Verifies an existing model chat can be continued after changing the model, rewriting a rough prompt with "optimize", adding a file mid-chat, starting/stopping a recording, and that the whole history persists after a reload.

**Steps**

1. Upload Model/Perplexity.zip as "Perplexity 1".
2. Open a new MODEL chat with Llama3-70B-Instruct; send "`<chatId>` Reply with the word OK"; keep the first answer.
3. Select model "Perplexity 1"; send "Repeat your last answer in capital letters"; verify the answer is entirely upper case, there are 2 answers, and answer 1 is unchanged.
4. Type "tell me abt cats", use the optimize-prompt action; verify the prompt text was rewritten; clear the prompt; verify "Ask the AI" is disabled.
5. Attach Playground/Hello.txt to the running chat; send "Which fruit is mentioned in Hello.txt?"; verify the answer contains "pineapple".
6. Click the record button twice (start/stop); verify the prompt box is usable.
7. Click New chat; verify 0 answers are shown (history not shared).
8. Reload; open All chats; search the chat id; open the chat; verify 3 answers, in the original order (first answer, follow-up, file answer).

<a id="t-playgroundchatupdatetests-testupdateagentchat"></a>

#### Update agent chat

- **Location:** `PlaygroundChatUpdateTests#testUpdateAgentChat`
- **Tags:** `needsLlm (inherited)`, `regression`
- **Locks:** Model/Llama3-70B-Instruct.zip, Model/Perplexity.zip
- **Needs:** Same as [12] (two working LLMs, Perplexity credentials, Hello.txt)
- **Summary:** Same flow as [12] but the chat is created inside a newly created agent (workspace).

**Steps**

1. Upload Perplexity.zip as "Perplexity 1"; create workspace "PlaygroundChatAgent`<ts>`".

2-8. As steps 2-8 of [12], starting from a new AGENT chat (workspace selected).


### `PlaygroundConfigurationMCPTests.java`

`src/test/java/aicore/unit/playground/PlaygroundConfigurationMCPTests.java`

Class setup: log in as native admin; create 2 Drag and Drop apps named "PlaygroundMCP app`<i>` `<ts>`" (description "Created for Playground", tag "MCP") through App Library. Teardown: delete both apps (assert deleted), log out.

<a id="t-playgroundconfigurationmcptests-testconfigurationtabaddandsearchmcpapp"></a>

#### Configuration tab: add and search MCP app

- **Location:** `PlaygroundConfigurationMCPTests#testConfigurationTabAddAndSearchMcpApp`
- **Tags:** `regression`
- **Needs:** none beyond a running AI Core instance + admin login (the MCP apps are created by the test; no real MCP server is contacted). Note: source comments mention a UI bug of a missing "Open settings" button in some environments.
- **Summary:** Verifies that in the Playground configuration (settings) panel an MCP-tagged app can be added to the tools via the Toolbox dropdown, shown in the MCP section, removed, and also found by searching.

**Steps**

1. Home page > open Playground; click "Open settings".
2. Open the Toolbox dropdown; verify the second app is visible in available tools; verify it is in the selected list; save; verify it appears in the model's MCP section.
3. Delete it from the MCP section; verify it is removed from the Toolbox section.
4. Open the Toolbox dropdown again; search for the first app and select it; verify it is selected; save; verify it appears in the MCP section.

### `PlaygroundConfigurationMenuTests.java`

`src/test/java/aicore/unit/playground/PlaygroundConfigurationMenuTests.java`

Class setup: log in as native admin; create dummy OpenAI model "PlaygroundEmbedModel" (key "Test@1234") with tag "embeddings"; create a FAISS vector "PlaygroundVector" (tag "MCP", embedder PlaygroundEmbedModel). Teardown: delete the vector, then the model; log out.

<a id="t-playgroundconfigurationmenutests-testconfigurationtabknowledgemaxtokentemperatureandinstructions"></a>

#### Configuration tab: knowledge, max token, temperature and instructions

- **Location:** `PlaygroundConfigurationMenuTests#testConfigurationTabKnowledgeMaxTokenTemperatureAndInstructions`
- **Tags:** `regression`
- **Needs:** none beyond a running AI Core instance + admin login (dummy model key, FAISS vector created locally). Note: the test asserts a ".30" temperature section; the sibling PlaygroundConfigurationTests says Temperature is only shown behind a feature flag that is off by default, so this check may fail on default servers.
- **Summary:** Verifies the Playground settings panel shows the Instructions, Max Token and Temperature sections and lets the user add a vector as Knowledge, remove it, and search for it.

**Steps**

1. Home page > open Playground; click "Open settings".
2. Verify the Instructions, Max Token and Temperature (".30") sections are displayed.
3. Open the Knowledge dropdown; verify "PlaygroundVector" is available; verify it is checked; save; verify it appears in the Knowledge section.
4. Delete it from the Knowledge section; verify it is removed.
5. Open the Knowledge dropdown and search "PlaygroundVector".

### `PlaygroundConfigurationTests.java`

`src/test/java/aicore/unit/playground/PlaygroundConfigurationTests.java`

Class tags: regression. (Consolidates the former Configuration, ConfigurationMenu and ConfigurationMCP scenarios.) Class setup: reset the resource tracker, make a timestamp, log in as admin. Teardown: delete created vectors first, then models, then any other tracked catalogs, then created apps; go home; log out.

<a id="t-playgroundconfigurationtests-playgroundconfigurationtab"></a>

#### Validate Playground Configuration tab - add/search Model; add/search/delete knowledge and Instructions section; add/search MCP App

- **Location:** `PlaygroundConfigurationTests#playgroundConfigurationTab`
- **Tags:** `regression`
- **Needs:** none beyond a running AI Core instance + admin login (dummy OpenAI key "Test@1234"; local FAISS vector). Temperature section is not checked (feature flag).
- **Summary:** One test with three sections that each create their prerequisites, then check the Playground settings panel: choosing a model, adding/removing/searching Knowledge (vector), and adding/removing/searching an MCP app.

**Steps**

Section 1 - Add/search Model

1. Main menu > Models > Add Model; create two OpenAI GPT-4.1 models "Model1`<ts>`" and "Model2`<ts>`" (key "Test@1234", tag "text-generation").
2. Home > Build > Playground; close the tour; open the settings panel.
3. Verify the Model catalog dropdown shows "Model"; open it; verify "default" is checked.
4. Search "Model2`<ts>`"; verify it is listed; select it; verify it is checked.

Section 2 - Knowledge and Instructions

5. Add a dummy OpenAI model "ModelCatalog`<ts>`" and tag it "embeddings"; Main menu > Vectors > Add; create two FAISS vectors "FAISSVector01`<ts>`", "FAISSVector11`<ts>`" (tag "MCP", embedder ModelCatalog`<ts>`) and set their tags through the API.
6. Open Playground settings; verify the Instructions section is displayed.
7. Open the Knowledge dropdown; verify "FAISSVector11`<ts>`" is available and checked; save; verify it appears in Knowledge; delete it; verify removed; open the dropdown and search for it.

Section 3 - MCP app

8. App Library > create new app > Drag and Drop; create two apps "PlaygroundMCP app0 `<ts>`" and "PlaygroundMCP app1 `<ts>`" (description "Created for Playground", tag "MCP"); verify the app name is shown.
9. Open Playground settings; open Toolbox dropdown; select app1; verify selected; save; verify it is in the MCP section; delete it; verify removed.
10. Open the Toolbox dropdown again; search and select app0; verify selected; save; verify it is in the MCP section.

### `PlaygroundHomeTests.java`

`src/test/java/aicore/unit/playground/PlaygroundHomeTests.java`

Class setup: @BeforeEach log in as native admin. @AfterEach go home, log out.

<a id="t-playgroundhometests-testplaygroundhometitlesandbuttons"></a>

#### Playground home titles and buttons

- **Location:** `PlaygroundHomeTests#testPlaygroundHomeTitlesAndButtons`
- **Tags:** `regression`
- **Needs:** none beyond a running AI Core instance + admin login
- **Summary:** Verifies the static content of the Playground home screen and the Ask button's enabled state.

**Steps**

1. Open Playground.
2. Verify the "Welcome" title is visible.
3. Verify the "Add files, agents, and more" and "Record the Model" buttons are visible.
4. Verify the prompt placeholder "How can I help you today?".
5. Verify "Ask the AI" is disabled with an empty prompt.
6. Type "What is SEMOSS?"; verify "Ask the AI" is enabled (the prompt is not sent).

<a id="t-playgroundhometests-testconfigurationmenuopensfromhome"></a>

#### Configuration menu opens from home

- **Location:** `PlaygroundHomeTests#testConfigurationMenuOpensFromHome`
- **Tags:** `regression`
- **Needs:** none beyond a running AI Core instance + admin login (source comment notes a settings-button bug in some environments)
- **Summary:** Verifies the configuration (settings) menu can be opened from the Playground home.

**Steps**

1. Open Playground.
2. Click the "Open settings" button.
3. Verify the configuration menu is opened.

### `PlaygroundTourTests.java`

`src/test/java/aicore/unit/playground/PlaygroundTourTests.java`

Class setup: @AfterEach go home, log out.

<a id="t-playgroundtourtests-testplaygroundtour"></a>

#### Playground tour

- **Location:** `PlaygroundTourTests#testPlaygroundTour`
- **Tags:** none
- **Needs:** none beyond a running AI Core instance + admin login
- **Summary:** Verifies the Playground welcome tour: stepping through every step with Next, then relaunching the tour from the sidebar and skipping it.

**Steps**

1. Log in as native admin; go to the home page; click the Playground app (tour opens).
2. Read the total step count; verify it is greater than 0.
3. For steps 1..total-1: verify the tour card shows "i / total", then click Next.
4. Go home; open Playground again; open the sidebar; launch the tour from the user menu.
5. Verify the step count is greater than 0; click Skip.

### `PlaygroundWorkspaceTests.java`

`src/test/java/aicore/unit/playground/PlaygroundWorkspaceTests.java`

Class tags: regression. (Converted from the PlaygroundWorkspace feature.) Class setup: log in as admin, go to the home page. Teardown: delete created workspaces via the DeleteWorkspace pixel, go home, log out.

<a id="t-playgroundworkspacetests-workspacescenarios"></a>

#### Validate Playground workspace validations - add, switch, search, edit and delete workspace

- **Location:** `PlaygroundWorkspaceTests#workspaceScenarios`
- **Tags:** `regression`
- **Needs:** none beyond a running AI Core instance + admin login (no model is used)
- **Summary:** Verifies the Playground workspace (agent) lifecycle: create, switch to, search, edit and delete a workspace.

**Steps**

1. Add: Home > Build > Playground; close the tour; verify placeholder "How can I help you today?"; click Workspace > Create new workspace; enter name "PlaygroundWorkspace`<ts>`" and description "Workspace created by automation script"; click Create; verify it is listed with that description; open Workspace list, select it, verify it is selected (its id is saved for cleanup).
2. Switch: reopen Playground; open Workspace; select the workspace to chat with; verify it shows in the menu as "Add to your chat".
3. Search: reopen Playground; open Workspace; search the workspace name; verify it is in the results.
4. Edit: reopen Playground; open Workspace; select the workspace; click Edit; change the name to "... Updated" and description to "Workspace updated by automation script"; save; verify the updated workspace is listed and can be selected.
5. Delete: create a second workspace "`<name>` Delete" through the API (AddWorkspace pixel); reopen Playground; Workspace > select it; click Delete; verify it is deleted.

### `AdminQueryPageTests.java`

`src/test/java/aicore/unit/settings/admin/AdminQueryPageTests.java`

Class tags: regression Class setup: log in as native admin. Teardown: log out.

<a id="t-adminquerypagetests-testqueries"></a>

#### Admin Query page queries (5 databases)

- **Location:** `AdminQueryPageTests#testQueries`
- **Tags:** `regression`
- **Needs:** native admin login (admin mode); the built-in SEMOSS system databases (Local Master Database, security, scheduler, themes, User Tracking Database), H2 upper-case column names
- **Summary:** Verifies the Admin Query page can run a SELECT against each system database and returns the expected table columns (count and names).

**Steps**

For each of the five rows, in order (first failure ends the test); each row starts afresh from Main menu > Settings > Admin > Admin Query card:

1. Select the database, enter the query, click Execute. a. "Local Master Database": select \* from ENGINECONCEPT -> 14 columns (ENGINE ... ADDITIONAL_TYPE). b. "security": select \* from ENGINEMETA -> 4 columns (ENGINEID, METAKEY, METAVALUE, METAORDER). c. "scheduler": select \* from SMSS_JOB_RECIPES -> 11 columns (USER_ID ... UI_STATE). d. "themes": select \* from ADMIN_THEME -> 4 columns (ID, THEME_NAME, THEME_MAP, IS_ACTIVE). e. "User Tracking Database": select \* from INSIGHT_OPENS -> 4 columns (INSIGHTID, USERID, OPENED_ON, ORIGIN).
2. For each: verify the result table header count and the ordered header names match.

### `AdminSettingsPageTests.java`

`src/test/java/aicore/unit/settings/admin/AdminSettingsPageTests.java`

Class setup: log in as native admin; Main menu > Settings > Admin. Teardown: log out.

<a id="t-adminsettingspagetests-testadminsettingspages"></a>

#### Admin settings: tiles and search, Resource Governance types, Admin Theme page load, create and delete an admin theme

- **Location:** `AdminSettingsPageTests#testAdminSettingsPages`
- **Tags:** none
- **Needs:** native admin login (admin mode)
- **Summary:** Verifies the admin Settings landing page (tiles and tile search), the Resource Governance type list, the Admin Theme page layout, and creating then deleting a theme.

**Steps**

1. Tiles and search: verify tiles are visible: Resource Governance, Jobs, Member Settings, Team Permissions, Configuration, Admin Query, My Profile. Search "resource"; verify the Resource Governance tile stays and the Jobs tile is hidden.
2. Resource Governance types: reopen Settings > Admin; open Resource Governance; for each type (Code, Blocks, Agent, Skill, Database, Function, Model, Storage, Vector, Guardrail) select it, verify the type selector shows it and its search box is visible.
3. Admin Theme page load: open the Admin Theme card; verify page title and breadcrumb "Admin Theme", option "Admin On", subtitle "Update theming for the instance", the dropdown, and the Activate, Delete and New Theme buttons; click New Theme; verify the Name field, JSON editor section and the Create button; click Cancel.
4. Create/delete theme: open Admin Theme; click New Theme; enter name "Test Theme `<ts>`"; click Create; verify toast "Theme created successfully"; click Delete; verify toast "Theme deleted".

### `JobPageTests.java`

`src/test/java/aicore/unit/settings/admin/JobPageTests.java`

Class locks (JUnit @ResourceLock): "jobs" (serialises with other Jobs tests). Class setup: log in as native admin; Main menu > Settings > Admin > Jobs tile. Teardown: if the test added a job, reopen Jobs, delete it and verify toast "Successfully deleted all selected jobs"; log out.

<a id="t-jobpagetests-testjobpage"></a>

#### Jobs page: empty page loads (title, tiles, tabs, buttons, job and history tables), then add, edit, pause and resume a job

- **Location:** `JobPageTests#testJobPage`
- **Tags:** none
- **Locks:** JUnit @ResourceLock("jobs") (not an upload lock)
- **Needs:** native admin login; an instance with NO existing jobs/history (the empty-page checks expect "No jobs found" and "No job history."); the scheduler enabled
- **Summary:** Verifies the Jobs admin page on an empty system, then that a cron job can be added, edited (tags + pixel), paused and resumed.

**Steps**

1. Empty page: verify title "Jobs", subtitle "Manage and schedule cron jobs for the platform", the text "No jobs found"; tiles (Active jobs, Runs (24h), Success rate (24h), Failures (24h)); tabs (All, Active, Inactive); buttons (Pause, Resume, Delete, Add New) with Pause/Resume/Delete disabled; jobs-table columns (Name, Frequency, Time Zone, Tags, Last Run, Modified By, Actions); the History tab search box, "No job history.", and history columns (Name, Run Date, Duration).
2. Add job: reopen Jobs; click Add New; name "test job `<ts>`"; pixel "1+2;"; click Add; verify the job is shown in the "All" section.
3. Edit job: click the job's edit icon; add 2 tags; change the pixel to "2+3;"; Save; verify the added tag count "2" for the job.
4. Pause/resume: go home, reopen Jobs; tick the job's checkbox; click Pause; verify the job is stopped, the checkbox is cleared and the Pause button reverted; tick the job again; click Resume; verify the job is active, checkbox cleared and the Resume button reverted.
5. (Teardown deletes the job.)

### `UserManagementTests.java`

`src/test/java/aicore/unit/settings/members/UserManagementTests.java`

Class tags: regression Class setup: make unique user id/name prefixes; log in as admin. Teardown: go home, log out.

<a id="t-usermanagementtests-managenativeusers"></a>

#### Member settings: view the member list, add a native user and search it, add 11 native users, edit a user's model limit, update access_keys_allowed for native, add a user and validate its profile info

- **Location:** `UserManagementTests#manageNativeUsers`
- **Tags:** `regression`
- **Needs:** admin login with admin mode; native login enabled on the server (new users log in with a password); creates and deletes native users
- **Summary:** Exercises Member Settings: adding and searching native users, bulk adding 11, editing a user's model usage limit, toggling the "access_keys_allowed" configuration for Native login, and verifying a newly created user can log in and sees its own profile information.

**Steps**

1. Single user: home > Settings (admin mode) > Member Settings card; verify "Add user" button and the Admin On button; record the member count (> 0); add 1 native user (type Native, id, name, email "`<id>`@testautomation.com", phone); verify the count grew by 1; search for the name; verify the user is listed and the count is 1; delete the listed member.
2. 11 users + model limit: add 11 native users ("UserId`<ts>`_many_1..11"); search the prefix; open edit for user 1; in the profile tab Usage Limit set model limit type "Tokens", max tokens "2", frequency "Per Week"; Save; verify the limit value shows "2". Finally (always) reload, search the prefix and delete all 11 listed members.
3. Access keys: Settings > Configuration card; search "Native"; click the access_keys_allowed value; set it to "true"; Save. (Toast not checked.)
4. Profile: add a native user with password "Test@123" and email domain testautomation.com; log out; log in as that new user; Settings > My Profile; verify section "Edit profile information", and that the displayed user id, name and email equal the created values; log out; log in as admin; Settings > Member Settings; search the user prefix; delete the listed user.

<a id="t-usermanagementtests-updateconfigurationaccesskeysallowedadfs"></a>

#### Update Configuration Settings - access_keys_allowed - true - Adfs

- **Location:** `UserManagementTests#updateConfigurationAccessKeysAllowedAdfs`
- **Tags:** `regression`, `changesServerConfig`
- **Needs:** admin login; changes a server-wide setting (should only be run with the server owner's OK)
- **Summary:** Sets the "access_keys_allowed" configuration value to true for the ADFS login configuration.

**Steps**

1. Main menu > Settings; enable admin mode; open the Configuration card.
2. Click the access_keys_allowed value; set it to "true"; click Save. (No toast assertion.)

Note: the test does not choose the "Adfs" provider explicitly; it edits whichever provider is currently shown in the Configuration page.


### `MyProfilePageTests.java`

`src/test/java/aicore/unit/settings/myprofile/MyProfilePageTests.java`

Class labels: Allure Epic "Settings", Feature "My Profile". Class setup: log in as native admin; Main menu > Settings > My Profile card; take a screenshot of the page. Teardown: delete the model catalog the test created (if any); log out.

<a id="t-myprofilepagetests-testmyprofilepage"></a>

#### My Profile: sections load, generate a personal access key, select default AI model for your requests

- **Location:** `MyProfilePageTests#testMyProfilePage`
- **Tags:** none
- **Needs:** native admin login (no real LLM: a dummy OpenAI model is created only to be selected as the default)
- **Summary:** Verifies the My Profile page sections, that a personal access key can be generated and shows up in the JS and Python examples then deleted, and that default text/code generation models can be chosen.

**Steps**

1. Verify the sections "Edit profile information", "Javascript SDK", "Python SDK" and "Personal Access Tokens" are visible.
2. Generate key: click New Key; take a screenshot; enter name "New Key`<ts>`" and description "New desc`<ts>`"; click Generate; copy the access key and secret key; verify each appears exactly once in the JavaScript example and in the Python example; close the dialog; verify the key name and the description are listed in the table; click the delete icon for the key.
3. Select default model: go home; Main menu > Models > Add Model; create a dummy OpenAI GPT-4.1 model "ProfileModel`<ts>`" (key "Test@1234"); reopen My Profile; choose it in the text generation model dropdown and verify toast "Default text generation model saved"; choose it in the code generation model dropdown and verify toast "Default code generation model saved".

### `SettingsPermissionsTests.java`

`src/test/java/aicore/unit/settings/permissions/SettingsPermissionsTests.java`

Class tags: regression Class setup: clear tracked resources; log in as the Author user. Teardown: log out, log in as Author, delete created app and catalogs, log out.

<a id="t-settingspermissionstests-validateuseraccesspermissions"></a>

#### Validate user access permissions of Model, Database, Function, Storage, Vector, Guardrail and Apps

- **Location:** `SettingsPermissionsTests#validateUserAccessPermissions`
- **Tags:** `regression`
- **Locks:** Model/Llama3-70B-Instruct.zip, Database/TestDatabase.zip, Function/weatherFunctionTest.zip, Storage/Localminio.zip, VectorDatabase/TestVector.zip, Guardrail/Gliner.zip
- **Needs:** three non-admin users: Author, Editor and Read-Only; the zip test data above (no LLM response needed - Llama model is only uploaded); Drag-and-Drop app creation
- **Summary:** For each catalog type and for an app, verifies the member-permission rules: the Author adds Editor and Read users, an Editor can change/remove roles but not the Author, the Read-only user is not offered the Access Control tab, and the Author can change roles afterwards.

**Steps**

Items in order: Model (Llama3-70B-Instruct), Database (TestDatabase), Function (WeatherFunctionTest), Storage (localminio), Vector (TestVector), Guardrail (Gliner), App ("Test App permissions `<ts>`").

1. As Author, for each item: create it (zip upload through the API, or the App Library > Create new app > Drag and Drop with description "Created by automation script" and tags "Test1, Test2" for the app); open its Access Control/members; add a member with role Editor and one with role Read; verify Author/Editor/Read-Only radio roles for each user; verify each user's permission date is within 30 seconds of the current UTC time.
2. Log out; log in as Editor. For each item: search the "Read" user; change role Read-Only -> Editor and verify. Then by item type: - Model/Database/Function/Storage/Vector: change back to Read-Only; delete the Read-Only member and verify removed; search "Author" and verify the Edit and Delete options are disabled for the Author; add a Read member again. - Guardrail: change Editor -> Read-Only and verify; verify Edit/Delete disabled for the Author. - App: delete the Editor-role member and verify removed; verify Edit and Delete icons are disabled for the Author; add a Read member again.
3. Log out; log in as the Read-Only user. For each item: open the catalog item's page and verify the Access Control tab is NOT shown.
4. Log out; log in as Author. For each item: open members; search "Editor"; change the role to Read-Only and verify; (except Guardrail) delete the Read-Only member and verify it is gone.

### `AbstractTeamPermissionsTest.java`

`src/test/java/aicore/unit/settings/teampermissions/AbstractTeamPermissionsTest.java`

Abstract helper base class (no tests). Shared by TeamPermissionsTests and TeamUserPermissionsTests. Provides helpers: enable admin mode, open a Settings card, create a custom team ("`<name>` `<ts>`"), add native users, create dummy OpenAI model / FAISS vector / dummy Amazon S3 storage (region "India", bucket "BucketTest", keys "Test123"), add/verify team access and clean up created teams, catalogs, apps and users.

### `TeamPermissionsTests.java`

`src/test/java/aicore/unit/settings/teampermissions/TeamPermissionsTests.java`

Class tags: regression Class setup: log in as admin; create custom team "Test Team `<ts>`" (description "Test Description `<ts>`") via Settings > Team Permissions; verify its name and description are listed. Teardown: delete created app, catalogs and team; log out.

<a id="t-teampermissionstests-teampermissionsforeverycatalogtypeandapp"></a>

#### Team permissions - add each engine role and app role to one team (Database, Model, Vector, Storage, Function, Guardrail catalogs and an app)

- **Location:** `TeamPermissionsTests#teamPermissionsForEveryCatalogTypeAndApp`
- **Tags:** `regression`
- **Locks:** Database/TestDatabase.zip, Function/weatherFunctionTest.zip
- **Needs:** admin login; Gliner guardrail type available in the Add Guardrail form; dummy OpenAI key, dummy S3 values (no real service); data zips TestDatabase.zip and weatherFunctionTest.zip
- **Summary:** Gives one team access to catalog items of every type (and to an app) with each role, checking the confirmation toast, the listing in the team page and, from the catalog item's own Access Control tab, that the team appears with its role and that the grant time matches.

**Steps**

Sections run in order; each starts from the home page.

1. Database: delete any existing "TestDatabase"; Add Database > upload Database/TestDatabase.zip; verify toast "Successfully Created Database" and title. Open the team; for each role Author, Editor, Read-Only: Add Engine > pick TestDatabase, select role, add; verify toast "Test Team `<ts>` now has `<role>` access to 1 engine" and the access in the list; then remove it. Add it again as Editor. Open the Database catalog, search TestDatabase, open it > Access Control; verify team "Test Team `<ts>`" with Editor access and that the added time matches the catalog time.
2. Model: create dummy OpenAI GPT-4.1 model "ModelTest`<ts>`"; add it to the team as Editor; check toast/list; open the model's Access Control; verify team has Editor and time matches.
3. Vector: create a dummy OpenAI model tagged "embeddings"; create FAISS vector "FAISS Vector`<ts>`" (Token chunking, length 510, overlap 17); verify toast "Successfully added vector database to catalog"; run the three-role add/remove loop; add as Editor; verify in the vector's Access Control.
4. Storage: create dummy Amazon S3 storage "Amazon S3 Storage`<ts>`" (region India, bucket BucketTest, keys Test123); verify toast "Successfully added new storage to catalog"; role loop; add as Author; verify in the storage's Access Control.
5. Function: delete existing "WeatherFunctionTest"; Add Function > upload Function/weatherFunctionTest.zip; verify toast "Successfully Created Function Database"; role loop; add as Author; verify in the function's Access Control.
6. Guardrail: Add Guardrail; select model "Gliner"; catalog name "Gliner guardrail`<ts>`"; NER labels "label"; default threshold "1"; Connect; verify toast "Successfully added new guardrail to catalog"; add to team as Author (no role loop); verify in Access Control.
7. App: create Drag and Drop app "Test for add project `<ts>`" (description "Created by automation script", tags "Test1, Test2"); open the team; for each role Author, Editor, Read-Only: Add Apps > select the app, choose the role, add; verify toast "...access to 1 project" and the app listed with that role; remove the access before the next role.

### `TeamUserPermissionsTests.java`

`src/test/java/aicore/unit/settings/teampermissions/TeamUserPermissionsTests.java`

Class tags: regression Class setup: log in as admin; Settings > Member Settings; add native user "userId<..>" (password "Test@123", email domain testautomation.com); create custom team "Test Team `<ts>`". Teardown: delete the team and leftover members; log out.

<a id="t-teamuserpermissionstests-deleteteammembers"></a>

#### Team members: delete a single member from the team, then search for members by name and delete the selected ones

- **Location:** `TeamUserPermissionsTests#deleteTeamMembers`
- **Tags:** `regression`
- **Needs:** admin login
- **Summary:** Verifies members can be added to a team and removed from it, singly and in bulk through a search + select-all + delete selected.

**Steps**

1. Delete a single member: on the team page click Add members; select the first member; verify its card; click Add selected members; verify toast "Members added" and the member is in the team list; click the member's delete icon and confirm; verify toast "Selected members have been deleted successfully." and that the member is no longer listed.
2. Search and delete selected: go home; Member Settings; add a second native user ("SecondId6..." with password "Test@123465"); open Team Permissions > the team; Add members; select both members; Add selected members; verify toast "Members added"; search "Id"; select all; click Delete selected; confirm; verify toast "Selected members have been deleted successfully."
3. Delete the created users from Member Settings.

### `VectorSettingTests.java`

`src/test/java/aicore/unit/settings/vector/VectorSettingTests.java`

Class tags: regression, smoke Class setup: clear tracked resources; log in as admin; create dummy OpenAI GPT-4.1 model "Catalog`<ts>`" (key "Test@1234"), verify toast "Successfully added LLM to catalog", tag it "embeddings". Teardown: delete tracked catalogs; log out.

<a id="t-vectorsettingtests-validatesearchfunctionality"></a>

#### Validate Search Functionality

- **Location:** `VectorSettingTests#validateSearchFunctionality`
- **Tags:** `regression`, `smoke`
- **Needs:** admin login (no real LLM; dummy model key)
- **Summary:** Verifies a newly created FAISS vector is found in the Vector type of Resource Governance (admin settings) and in the Vector catalog search.

**Steps**

1. Main menu > Vectors; Add vector: connection FAISS, catalog name "FAISS Vector DB01`<ts>`", embedder "Catalog`<ts>`", chunking Token, content length 510, overlap 17; create; verify the vector title.
2. Main menu > Settings; enable admin mode; open Resource Governance; select type Vector; verify the search box; search "FAISS Vector DB01`<ts>`"; verify exactly one matching resource that is visible.
3. Main menu > Vectors; search the catalog name and select it from the options.

### `AddAllStorageTypesTests.java`

`src/test/java/aicore/unit/storage/AddAllStorageTypesTests.java`

Class setup: log in as native admin. Teardown: delete any storages recorded as created; log out.

<a id="t-addallstoragetypestests-addallstoragetypes-test"></a>

#### Add storage page options, the form of every storage type, Amazon S3 form validation and creation, and create a Local File System storage

- **Location:** `AddAllStorageTypesTests#addAllStorageTypes_test`
- **Tags:** none
- **Needs:** native admin login. Form values are dummy (no real S3/Google/etc. connection is made); the S3 and Local File System sections actually create catalog storages (dummy values) and delete them
- **Summary:** Verifies the Add Storage page lists all storage options with working icons, that each storage type's form has the expected sections, fields and mandatory fields and enables Connect once filled, that the Amazon S3 form validates required fields, and that an S3 and a Local File System storage can be created.

**Steps**

1. Options: Main menu > Storage > Add Storage; verify the search bar is present; verify each option is visible with an icon (Amazon S3, CEPH, Dreamhost, Dropbox, Google Cloud, Google Drive, Local File System, Microsoft Azure Blob Storage, Microsoft OneDrive, MinIO, Network File System, SFTP); verify each icon image URL is not broken (Local File System and FAISS excluded).
2. Forms (for each of 8 types, from the home page > Storage > Add Storage > select the type): Amazon S3 (Catalog Name; Access Key, Secret Key; Region, Bucket), CEPH (+ Endpoint, Region, Root Bucket Path), Google Cloud (Service Account File; Project ID, Bucket), Local File System (Local Path Prefix), Microsoft Azure Blob Storage (Connection String, SAS URL, Account Name), MinIO (Region, Endpoint, Root Bucket Path, Access/Secret Key), Network File System (Network Domain, Network Path Prefix, Username, Password), SFTP (Host, Port, Username, Password). Verify the fields under each section, verify the mandatory fields carry the required marker, fill the form with the sample values (e.g. Catalog Name=CEPH, Endpoint=https://www.google.com, Region=Asia ...), and verify the Connect button becomes enabled. Connect is not clicked.
3. Amazon S3 validation: open Add Storage > Amazon S3; verify fields Catalog Name, Region, Bucket, Access key, Secret key are visible and Catalog Name/Region/Bucket have an asterisk; with Catalog Name empty, then Region empty, then Bucket empty verify Connect is disabled; with all three filled verify Connect is enabled; fill all fields ("Amazon S3 Storage", India, BucketTest, Test123, Test123), click Connect; verify toast "Successfully added new storage to catalog"; verify catalog name; delete the storage.
4. Local File System: Add Storage > Local File System; catalog name "Local File System Storage`<ts>`"; path prefix "local_storage"; Connect; verify toast "Successfully added new storage to catalog" and the catalog name; delete the storage.

### `AddStorageTests.java`

`src/test/java/aicore/unit/storage/AddStorageTests.java`

Class setup: log in as native admin; create dummy Amazon S3 storage "Amazon S3 Storage`<ts>`" (region India, bucket BucketTest, keys Test123) through Main menu > Storage > Add Storage; grant clipboard permissions for origin https://workshop.cfg.deloitte.com (hard-coded); copy the catalog id. Teardown: log in as native admin, delete the catalog, log out.

<a id="t-addstoragetests-storagepage-test"></a>

#### Storage page: usage, SMSS properties, overview with a read-only member, and the Change Access pop-up and request of an editor

- **Location:** `AddStorageTests#storagePage_test`
- **Tags:** none
- **Needs:** native admin, Read-Only and Editor users; dummy S3 values (no real connection); clipboard permission (granted for a hard-coded Deloitte workshop host, so it may be a no-op elsewhere)
- **Summary:** On one Amazon S3 storage verifies the Usage tab examples, the SMSS properties, the overview (id, metadata tags, members and a read-only member's view) and the Change Access request pop-up as an Editor.

**Steps**

Each section starts from home > Storage > search the catalog > open it, as admin.

1. Usage: verify the catalog name; open the Usage tab; verify the examples "How to use in REST via Pixel", "How to use in Python", "How to use with LangChain API", "How to use in Java".
2. SMSS: open the SMSS tab; verify ENGINE_DISPLAY_NAME equals the catalog name, S3_REGION "India", S3_BUCKET "BucketTest".
3. Overview: verify the name; verify the "Copy Storage ID" control and click the copy icon; edit metadata: add tag "embeddings" and Submit; verify the saved toast and that the tag list equals [embeddings]; open Access Control > Add members, add a member with role Read; return to the storage; log out; log in as the Read-Only user; open the storage; verify the Change Access button (check is partial); log out and log in as native admin.
4. Change Access: verify the name; Access Control > Add members > role Editor; log out; log in as Editor; open the storage; click "Change Access"; verify the pop-up and its options (Author, Editor, Read-Only, Comment Box, Cancel Button, Request Button); click Cancel; click "Change Access" again; select "author"; enter comment "Access Request"; click Request; verify toast containing "Successfully requested access to engine"; log out and log in as native admin.

### `StoragePageFiltersTests.java`

`src/test/java/aicore/unit/storage/StoragePageFiltersTests.java`

Class setup: log in as native admin. Teardown: log out.

<a id="t-storagepagefilterstests-storagepagesortbynameanddatecreated-test"></a>

#### Storage page sort by name and date created

- **Location:** `StoragePageFiltersTests#storagePageSortByNameAndDateCreated_test`
- **Tags:** none
- **Needs:** native admin login; dummy S3 values (no real connection)
- **Summary:** Verifies the Storage catalog page can be sorted by name and by date created in both directions.

**Steps**

1. Create an Amazon S3 storage "Ascending Amazon S3 Storage`<millis>`" (region India, bucket BucketTest).
2. Main menu > Storage; click the "Ascending" filter; verify the list is sorted ascending by name; click "Descending"; verify descending.
3. Select sort option "Date Created"; click Ascending; verify sorted by date ascending; click Descending; verify sorted by date descending.
4. Delete the created storage and verify it is deleted.

### `ViewExistingStorageOnCatalogPageTests.java`

`src/test/java/aicore/unit/storage/ViewExistingStorageOnCatalogPageTests.java`

Class setup: log in as native admin; create dummy Amazon S3 storage "Amazon S3 Storage`<ts>`"; copy its id; edit its metadata: tags "embeddings, Test1", domains "SAP, AI", data classification "Public, Restricted", data restrictions "FOUO Allowed, Internal Allowed"; Submit. Teardown: go home; delete the storage unless the test already deleted it; log out.

<a id="t-viewexistingstorageoncatalogpagetests-validatecardfiltersbookmarkanddeletestoragecatalog-test"></a>

#### Validate card, filters, bookmark, access status and delete of the storage catalog

- **Location:** `ViewExistingStorageOnCatalogPageTests#validateCardFiltersBookmarkAndDeleteStorageCatalog_test`
- **Tags:** none
- **Needs:** native admin login; dummy S3 values
- **Summary:** On the Storage catalog page verifies the storage card (id, tags, created date, icons), the My Storage filters, bookmarking, the Private -> Global access status after making it public, and the delete confirmation pop-up with deletion.

**Steps**

1. Verify the catalog id is available. Main menu > Storage; search the catalog name; verify the id and created date are visible on the card and the tags equal [embeddings, Test1]; verify the lock, bookmark and delete icons are visible.
2. Filters: for Tag (embeddings, Test1), Domain (SAP, AI), Data Classification (Public), Data Restrictions (FOUO Allowed): apply each value on its own and de-select it; verify the catalog shows.
3. Bookmark: click bookmark on the card; verify it appears under the Bookmarked section; unbookmark.
4. Access status: Storage page > search; hover the engine access icon; verify the tooltip "Private"; open the storage > Access Control > make catalog public; return to the list; verify tooltip "Global".
5. Delete: search the catalog; choose "Delete" on the card; verify the message "Are you sure you want to delete this storage? This action cannot be undone.", the engine name, the engine id and the Cancel and Delete buttons; click Delete.

<a id="t-viewexistingstorageoncatalogpagetests-viewandvalidatefilterfunctionalitydiscoverablestorage-test"></a>

#### View and validate filter functionality - discoverable storage

- **Location:** `ViewExistingStorageOnCatalogPageTests#viewAndValidateFilterFunctionalityDiscoverableStorage_test`
- **Tags:** none
- **Needs:** native admin and Editor users; dummy S3 values
- **Summary:** Verifies that after an admin makes a storage discoverable, an Editor can find it under "Discoverable Storages" with the classification and restriction filters.

**Steps**

1. As admin: Storage > search the catalog > open > Access Control > click "Make discoverable".
2. Log out; log in as Editor; Storage > search the catalog; click the discoverable-storages button.
3. Apply filter Data Classification = Restricted, then Data Restrictions = Internal Allowed; verify the storage is still listed for each.
4. Log out; log in as native admin.

### `AddVectorDatabaseTests.java`

`src/test/java/aicore/unit/vector/AddVectorDatabaseTests.java`

Class tags: regression Class setup: log in as Author; create dummy OpenAI GPT-4.1 model "Catalog`<ts>`" (key "Test@1234") tagged "embeddings". Teardown: log in as Author; delete created vectors and then the model; log out.

<a id="t-addvectordatabasetests-addandvalidatevectordatabases"></a>

#### Add and validate FAISS Vector databases (Token, Page by page, Markdown), usage of vector, and the Change access popup and request

- **Location:** `AddVectorDatabaseTests#addAndValidateVectorDatabases`
- **Tags:** `regression`
- **Needs:** Author and Editor users; dummy OpenAI embedder model (no real LLM/embedding); FAISS is local
- **Summary:** Verifies FAISS vector creation with three chunking strategies and checks the SMSS values, the Usage tab examples, and the Change Access request pop-up as an Editor.

**Steps**

1. Token: Main menu > Vector > Add; connection FAISS, name "FAISS Vector DB01`<ts>`", embedder "Catalog`<ts>`", chunking Token, length 510, overlap 17; create; verify the vector title; open the SMSS tab; verify ENGINE_DISPLAY_NAME, EMBEDDER_ENGINE_NAME, CONTENT_LENGTH 510, CONTENT_OVERLAP 17 and CHUNKING_STRATEGY "ALL".
2. Page by page: same with "FAISS Vector DB02", chunking "Page by page", length 512, overlap 19; SMSS CHUNKING_STRATEGY "PAGE_BY_PAGE".
3. Markdown: same with "FAISS Vector DB03", chunking Markdown, 512, overlap 15; SMSS "MARKDOWN".
4. Usage: create vector "FAISS Vector DB00`<ts>`" (Token, 510, 17); verify toast "Successfully added vector database to catalog"; open the Usage tab; check the examples "How to use in Javascript", "...in Python", "...with Langchain API", "...in Java" (results are not asserted - source TODO).
5. Change Access: create vector "FAISS Vector DB04`<ts>`"; verify the toast; copy id; Access Control > Add members > Editor; log out; log in as Editor; open Vector, search and open the vector; open the Access Control button; verify the Change Access pop-up and options (Author, Editor, Read-Only, Comment Box, Cancel Button, Request Button); Cancel; open again; select "author"; comment "Access Request"; Request; verify toast containing "Successfully requested access to engine"; log out and log in as Author.

### `VectorOverviewTests.java`

`src/test/java/aicore/unit/vector/VectorOverviewTests.java`

Class tags: regression Class setup: log in as admin; create dummy OpenAI model "Catalog`<ts>`" tagged "embeddings"; create FAISS vector "FAISS Vector DB00`<ts>`" (Token, 510, 17); verify toast and title; record its id. Teardown: delete vector and model; log out.

<a id="t-vectoroverviewtests-validatevectoroverviewpage"></a>

#### Validate vector overview page

- **Location:** `VectorOverviewTests#validateVectorOverviewPage`
- **Tags:** `regression`
- **Needs:** admin and Editor users; dummy OpenAI embedder
- **Summary:** Verifies the vector overview page as seen by an Editor after the admin tags the vector and grants access: the id in the URL, copying the id, the tag and the Change Access button.

**Steps**

1. As admin: verify the vector title; edit metadata, add tag "TestTag", Submit; open Access Control > Add members > Editor.
2. Log out; log in as Editor; Vector > search the catalog name; open the vector card; verify the title.
3. Verify the current URL contains the vector id; click copy id; verify toast "ID copied to clipboard".
4. Verify tag "TestTag" is shown and the Change Access button is visible.
5. Log out; log in as admin.

### `VectorPageFilterTests.java`

`src/test/java/aicore/unit/vector/VectorPageFilterTests.java`

Class tags: regression Class setup: log in as admin. Teardown: delete the created vectors and model; log out.

<a id="t-vectorpagefiltertests-validatevectorfilteronapp"></a>

#### Validate the Vector filter on app

- **Location:** `VectorPageFilterTests#validateVectorFilterOnApp`
- **Tags:** `regression`
- **Needs:** admin login; dummy OpenAI embedder
- **Summary:** Verifies the Vector catalog page sorts by name and by date created, ascending and descending, after creating two vectors.

**Steps**

1. Create dummy OpenAI model "Ascending Model`<ts>`" tagged "embeddings".
2. Create FAISS vectors "Ascending FAISS Vector DB00`<ts>`" and "Descending FAISS Vector DB00`<ts>`" (Token, 510, 17) using that embedder.
3. Open the Vector page; click the "Ascending" filter; verify sorted ascending; click "Descending"; verify sorted descending.
4. Reopen the Vector page; select sort "Date Created"; click Ascending; verify sorted by date ascending; click Descending; verify descending.

### `VectorTestUtils.java`

`src/test/java/aicore/unit/vector/VectorTestUtils.java`

Helper class (no tests): creates the dummy OpenAI GPT-4.1 "embeddings"-tagged model (key "Test@1234"), opens the Vector page, fills and creates a vector, checks toasts, and tracks/deletes created catalogs.

### `VerifyAllVectorDatabaseTests.java`

`src/test/java/aicore/unit/vector/VerifyAllVectorDatabaseTests.java`

Class tags: regression, smoke Class setup: log in as admin. Teardown: go home, delete the zip-created vector, log out.

<a id="t-verifyallvectordatabasetests-verifyaddvectoroptionsformsandzipupload"></a>

#### Add vector page options, the form of every vector database type, and create a vector database using a ZIP file

- **Location:** `VerifyAllVectorDatabaseTests#verifyAddVectorOptionsFormsAndZipUpload`
- **Tags:** `regression`, `smoke`
- **Locks:** VectorDatabase/TestVector.zip
- **Needs:** admin login; test data VectorDatabase/TestVector.zip (no external vector DB is contacted)
- **Summary:** Verifies the Add Vector page lists every supported vector database, that each type's form has the expected sections, fields and mandatory fields, and that a vector database can be created from a ZIP upload.

**Steps**

1. Options: Home > Vector > Add; verify the search bar is present; verify options with icons: Azure AI Search, Chroma, Elastic Search, FAISS, Milvus, Open Search, PGVector, Pinecone, Weaviate.
2. Forms: for each of Azure AI Search, Chroma, Elastic Search, Milvus, Open Search, PGVector, Weaviate, FAISS, Pinecone: open Add Vector, select the type; verify the fields under its sections (General, Settings, Credentials, ADVANCED SETTINGS as applicable) and that each mandatory field is marked mandatory (e.g. Catalog Name, Embedder, Chunking Strategy, Content Length/Overlap, Host Name, API Key ...).
3. ZIP upload: Home > Vector; delete an existing "TestVector"; Add > upload icon; upload VectorDatabase/TestVector.zip; verify file name "TestVector.zip"; click Upload; verify toast "Successfully Created Vector Database", close it; record the id; verify the page title "TestVector".

### `ViewExistingVectorOnCatalogPageTests.java`

`src/test/java/aicore/unit/vector/ViewExistingVectorOnCatalogPageTests.java`

Class tags: regression Class setup: log in as admin; create dummy OpenAI model "ModelCatalog`<ts>`" tagged "embeddings"; create FAISS vector "FAISS Vector`<ts>`" (Token, 510, 17); edit metadata: tags "embeddings, Test1", domains "SAP, AI", data classification "IP, PHI", data restrictions "IP Allowed, PHI Allowed"; Submit. Teardown: delete vector (warn if already deleted) and model; log out.

<a id="t-viewexistingvectoroncatalogpagetests-validatecardfiltersbookmarkanddelete"></a>

#### Validate card content, filters and bookmark (My Vectors), access status of created Vector catalog, then delete from the catalog via the confirmation pop-up

- **Location:** `ViewExistingVectorOnCatalogPageTests#validateCardFiltersBookmarkAndDelete`
- **Tags:** `regression`
- **Needs:** admin login; dummy OpenAI embedder
- **Summary:** On the Vector catalog page verifies the vector card, filters, bookmark, Private -> Global access status and the delete confirmation and deletion.

**Steps**

1. Verify the catalog id exists. Vector page > search the name; verify the id and created date on the card, tags equal [embeddings, Test1], and lock, bookmark, delete icons are visible.
2. Filters: Tag (embeddings, Test1), Domain (SAP, AI), Data Classification (IP), Data Restrictions (IP Allowed): apply each alone and de-select; the vector is still listed.
3. Bookmark: bookmark the card; verify it appears under Bookmarked; unbookmark.
4. Access status: search; verify tooltip "Private"; open the vector > Access Control > make public; return to list; verify tooltip "Global".
5. Delete: search; choose Delete on the card; verify the message "Are you sure you want to delete this vector? This action cannot be undone.", engine name, engine id, Cancel and Delete buttons; click Delete; verify toast "Successfully deleted `<vector name>`".

<a id="t-viewexistingvectoroncatalogpagetests-viewandvalidatefilterfunctionalitydiscoverablevectors"></a>

#### View and validate filter functionality - Discoverable Vectors

- **Location:** `ViewExistingVectorOnCatalogPageTests#viewAndValidateFilterFunctionalityDiscoverableVectors`
- **Tags:** `regression`
- **Needs:** admin and Editor users; dummy OpenAI embedder
- **Summary:** Verifies an Editor can find a vector under "Discoverable Vectors" after the admin makes it discoverable, using the classification and restriction filters.

**Steps**

1. As admin: Vector page > search > open the vector > Access Control > "Make discoverable".
2. Log out; log in as Editor; Vector page > search the name; click the Discoverable Vectors button.
3. Apply Data Classification = IP and Data Restrictions = IP Allowed; verify the vector is listed for each.
4. Log out; log in as admin.
