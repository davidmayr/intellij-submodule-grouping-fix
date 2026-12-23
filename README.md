# intellij-submodule-grouping-fix

Minimal IntelliJ Remote Development / Split Mode frontend plugin that fixes submodule gitlink changes being grouped under each submodule's own repository node instead of the parent repository when **Group by → Repository** is enabled in the Commit tool window.

- **Fixes:** [IJPL-265864 — Regression of IJPL-101294 in Remote Development](https://youtrack.jetbrains.com/issue/IJPL-265864/Regression-of-IJPL-101294-in-Remote-Development)
- **Original issue:** [IJPL-101294](https://youtrack.jetbrains.com/issue/IJPL-101294) (formerly `IDEA-203694`)

## What this fixes

In **local (monolith)** IntelliJ IDEA, `com.intellij.dvcs.ui.RepositoryChangesGroupingPolicy` walks up to `repo.root.parent` when a changed file path equals a nested repository root itself (a Git submodule gitlink tracked in the parent repository). That places the commit-pointer diff under the parent repository node.

In **Remote Development / Split Mode** (verified on IntelliJ IDEA `2026.3.2`, build `IU-263.9005.84`), the frontend uses `com.intellij.vcs.git.frontend.split.changes.GitRepositoryChangesGroupingPolicy`, which directly calls `VcsMappingsHolder.getRepositoryIdFor(nodePath.filePath)` without that parent-repo fallback. As a result, `FilePathMapping.getMappingFor` matches the submodule root itself, grouping parent-repo gitlink diffs under the submodule's own repository entry.

This plugin overrides the `repository` grouping policy (`order="last"`) in the Remote Dev client frontend (`com.intellij.jetbrains.client`) using only public shared modules (`intellij.platform.vcs.impl.shared`, `intellij.platform.vcs.dvcs.impl.shared`, `intellij.vcs.git.shared`), and restores the parent-repository fallback:

1. Look up `repoId` and `root` for `nodePath.filePath` via `VcsMappingsHolder`.
2. If `root.path == filePath.path`, look up `filePath.parentPath` and use the parent repository's `RepositoryId` if present.
3. Render the group node with the same `RepositoryChangesBrowserNodeBase` subclass behavior as the built-in policy.

## Compatibility

- Target IDE: **IntelliJ IDEA 2026.3.2 (`IU-263.9005.84`)**.
- `plugin.xml` is pinned to `since-build="263.9005"` and `until-build="263.*"`.
- Depends only on public modules:
  - `com.intellij.jetbrains.client`
  - `intellij.platform.vcs.impl.shared`
  - `intellij.platform.vcs.dvcs.impl.shared`
  - `intellij.vcs.git.shared`

## Build

Built with Gradle and the [IntelliJ Platform Gradle Plugin](https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin.html).

```bash
./gradlew buildPlugin
```

Output: `build/distributions/intellij-submodule-grouping-fix-<version>.zip`

To build quickly against an already installed IntelliJ IDEA instead of downloading it:

```bash
./gradlew buildPlugin -PlocalIdePath=/path/to/intellij-idea
```

### CI / Releases

GitHub Actions (`.github/workflows/build.yml`) builds the plugin on every push/PR and uploads the `.zip` artifact. Pushing a tag matching `v*` (e.g. `v1.0.0`) automatically publishes a GitHub Release with the built plugin `.zip`.

## Install

1. Download the `.zip` from GitHub Releases or build it locally (`build/distributions/`).
2. In your Remote Development session, open **Settings → Plugins** on the **Client (Frontend)** tab (not Host).
3. Click the gear icon → **Install Plugin from Disk...**
4. Select `intellij-submodule-grouping-fix-<version>.zip`.
5. Restart the client / reconnect.

Uninstall this plugin once [IJPL-265864](https://youtrack.jetbrains.com/issue/IJPL-265864/Regression-of-IJPL-101294-in-Remote-Development) is fixed upstream.
