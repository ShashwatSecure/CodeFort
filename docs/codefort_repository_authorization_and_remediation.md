# CodeFort: Repository Authorization and Remediation Workflow

## 1. Repository Authorization Is a Foundational Requirement

CodeFort should only analyze repositories that the user is authorized to
access. Repository authorization should be implemented from the
beginning because it is a core security requirement, not an optional
GitHub integration feature.

There are two separate permissions to enforce:

1.  **Repository access:** Is the user authorized to let CodeFort read
    and analyze this repository?
2.  **Code modification:** Is CodeFort authorized to modify the
    repository, or should it only propose changes for human review?

**Recommendation:** Start with read-only repository access and introduce
a pull-request-based remediation workflow in a later phase.

------------------------------------------------------------------------

## 2. How Repository Authorization Should Work

Use a **GitHub App** instead of asking users to paste personal access
tokens (PATs).

### Authorization workflow

1.  The user clicks **Connect GitHub** in CodeFort.
2.  GitHub redirects the user to authorize or install the CodeFort
    GitHub App.
3.  The user selects which repositories the app can access.
4.  GitHub grants the app the installation permissions.
5.  CodeFort securely stores the installation ID and manages the app
    credentials.
6.  Before starting an analysis, CodeFort verifies that the requested
    repository belongs to an installation authorized for that
    repository.

> **Important:** A repository URL is not proof of authorization. The
> user must have sufficient GitHub permissions to install the app on the
> selected repository, and CodeFort must verify the installation's
> access before retrieving source code.

------------------------------------------------------------------------

## 3. Should CodeFort Have Write Access?

**Not in the initial release.**

Separate repository capabilities into permission levels:

  -----------------------------------------------------------------------
  Operation               Required GitHub         Initial release
                          permission              
  ----------------------- ----------------------- -----------------------
  Clone or read           Contents: Read          Yes
  repository contents                             

  Read repository         Metadata: Read          Yes
  metadata                                        

  Read pull requests, if  Pull requests: Read     Optional
  required                                        

  Create a remediation    Contents: Read & Write  Later
  branch                                          

  Push commits to a       Contents: Read & Write  Later
  remediation branch                              

  Create a pull request   Pull requests: Read &   Later
                          Write                   

  Merge a pull request    Additional write/merge  Not planned
                          capability              
  -----------------------------------------------------------------------

With read-only access, CodeFort can:

-   Retrieve repository source files.
-   Index the repository for Retrieval-Augmented Generation (RAG).
-   Analyze potentially vulnerable code.
-   Identify affected files and relevant line numbers.
-   Generate proposed patches.
-   Validate proposed patches in an isolated environment.

It cannot push changes to the user's original repository.

### Initial GitHub App permissions

Request only the permissions required for the first release:

-   **Metadata: Read**
-   **Contents: Read**
-   **Pull requests: Read**, if pull-request context is needed

When branch and pull-request creation are introduced, request the
additional write permissions through a clear permission-upgrade flow.
GitHub supports fine-grained app permissions and repository selection
during installation.

------------------------------------------------------------------------

## 4. How Code Changes Should Be Proposed

Introduce remediation in three stages.

### Phase 1: Generate and Review a Patch

CodeFort generates a unified diff and displays it in the dashboard using
a diff editor such as the **Monaco Diff Editor**.

The developer can:

-   Inspect changed files and lines.
-   Compare the original and proposed code side by side.
-   Review the associated security finding and explanation.
-   Download the `.patch` file.
-   Apply the patch manually.

At this stage, CodeFort does not need write access to GitHub.

### Phase 2: Create a Pull Request

After the developer explicitly approves a proposed patch, CodeFort can
create a branch and pull request.

Example branch name:

``` text
codefort/fix/idor-users-api
```

Workflow:

1.  The developer approves the proposed patch in CodeFort.
2.  CodeFort creates a new remediation branch.
3.  CodeFort applies the approved patch to that branch.
4.  CodeFort runs compilation and regression tests in an isolated
    environment.
5.  CodeFort pushes the branch to GitHub.
6.  CodeFort opens a pull request containing:
    -   The vulnerability being addressed.
    -   Evidence and affected code locations.
    -   An explanation of the proposed fix.
    -   Test and validation results.

The original branch remains untouched.

### Phase 3: Developer Reviews and Merges

The developer reviews the pull request through the normal GitHub
workflow. They can approve it, request changes, or reject it.

**CodeFort should not merge pull requests automatically.** The
repository owner or an authorized maintainer retains control over the
final decision.

------------------------------------------------------------------------

## 5. Two Independent Authorization Checks

CodeFort must enforce two distinct authorization layers.

### 5.1 GitHub App Installation Authorization

This verifies that the repository owner or an authorized GitHub
administrator has installed the CodeFort GitHub App and granted it
access to the requested repository.

### 5.2 CodeFort User Authorization

This verifies that the person initiating a scan is permitted to access
that repository within CodeFort.

These checks are independent. A GitHub App installation token represents
the GitHub App installation; it does not automatically prove that every
CodeFort user is authorized to scan every repository accessible to that
installation.

For organizations, CodeFort should additionally maintain project-level
membership and roles.

> **Security rule:** Before every scan or repository operation, verify
> both the GitHub installation's repository access and the requesting
> CodeFort user's application-level authorization.

------------------------------------------------------------------------

## 6. Initial Release vs. Later Enhancements

  Feature                            Initial release   Later phase
  --------------------------------- ----------------- -------------
  GitHub App integration                   Yes             ---
  Repository authorization                 Yes             ---
  Read-only source access                  Yes             ---
  Source indexing and RAG                  Yes             ---
  Vulnerability analysis                   Yes             ---
  Patch generation                         Yes             ---
  Patch download                           Yes             ---
  GitHub branch creation                   ---             Yes
  Automated pull-request creation          ---             Yes
  Automatic pull-request merging           No          Not planned

The initial release should focus on secure repository connection,
read-only analysis, useful findings, and human-reviewed patch proposals.
Write permissions should be introduced only when the pull-request
workflow is ready.

------------------------------------------------------------------------

## 7. Architectural Implications

Introduce a dedicated GitHub integration module in the Spring Boot
backend.

### Suggested package structure

``` text
github/
├── controller/
├── service/
│   ├── GitHubAppService
│   ├── GitHubInstallationService
│   ├── RepositoryAuthorizationService
│   ├── RepositoryService
│   └── PullRequestService
├── client/
├── dto/
├── entity/
└── config/
```

`PullRequestService` can be implemented in the later remediation phase.
Keeping the integration modular makes it easier to add that capability
without mixing GitHub concerns into the security-analysis modules.

### Suggested database entities

  -----------------------------------------------------------------------
  Entity                              Responsibility
  ----------------------------------- -----------------------------------
  `github_installations`              Stores GitHub App installation
                                      information

  `github_repositories`               Stores repository metadata
                                      associated with an installation

  `repository_access_grants`          Maps CodeFort users or projects to
                                      authorized repositories

  `repository_sources`                Tracks source retrieval and
                                      repository snapshots

  `repository_commits`                Tracks analyzed commit references

  `patch_proposals`                   Stores generated remediation
                                      proposals and their review status

  `pull_request_records`              Tracks pull requests created by
                                      CodeFort in a later phase
  -----------------------------------------------------------------------

The exact schema and relationships should be finalized during database
design. Do not store installation credentials or private keys as
ordinary plaintext database fields; use an appropriate
secrets-management mechanism.

### Separation between Spring Boot and the Python AI engine

The Python AI engine should **never receive GitHub credentials or
installation tokens**.

A safer responsibility split is:

**Spring Boot backend** - Handles GitHub App authentication and
installation management. - Verifies repository and user authorization. -
Retrieves authorized repository content. - Manages repository metadata
and scan requests. - Sends only the required source context to the AI
engine.

**Python AI engine** - Receives source files or approved source
context. - Performs AI-assisted analysis and reasoning. - Generates
findings and proposed patches. - Returns structured results to the
backend.

This keeps GitHub credentials inside the trusted backend boundary and
limits the AI engine's access to external systems.

------------------------------------------------------------------------

## 8. Final Recommendation

Build CodeFort as a **read-only security analysis platform first**, with
human-approved patch generation.

Then introduce GitHub branch creation and pull-request creation as a
separate milestone, after the authorization model, patch validation, and
approval workflow are established.

This approach provides a useful security-analysis product without giving
an autonomous AI agent unrestricted write access to a user's source
code.

### Core principles

1.  Analyze only repositories explicitly authorized through a GitHub App
    installation.
2.  Independently verify that the CodeFort user is allowed to access the
    repository.
3.  Keep the initial GitHub integration read-only.
4.  Generate patches for human review before introducing repository
    write operations.
5.  Require explicit approval before creating remediation branches or
    pull requests.
6.  Keep GitHub credentials out of the Python AI engine.
7.  Never merge pull requests automatically.
