package dev.davidmayr.vcs;

import com.intellij.dvcs.ui.VcsRepositoryIconsProvider;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vcs.FilePath;
import com.intellij.openapi.vcs.changes.ui.ChangesBrowserNode;
import com.intellij.openapi.vcs.changes.ui.ChangesGroupingPolicy;
import com.intellij.openapi.vcs.changes.ui.ChangesGroupingPolicyFactory;
import com.intellij.openapi.vcs.changes.ui.RepositoryChangesBrowserNodeBase;
import com.intellij.openapi.vcs.changes.ui.SimpleChangesGroupingPolicy;
import com.intellij.openapi.vcs.changes.ui.StaticFilePath;
import com.intellij.platform.vcs.impl.shared.RepositoryId;
import com.intellij.platform.vcs.impl.shared.VcsMappingsHolder;
import com.intellij.vcs.git.repo.GitRepositoriesHolder;
import com.intellij.vcs.git.repo.GitRepositoryModel;
import git4idea.GitStandardLocalBranch;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.Icon;
import javax.swing.tree.DefaultTreeModel;

public final class SubmoduleAwareGitRepositoryChangesGroupingPolicy extends SimpleChangesGroupingPolicy<GitRepositoryModel> {
    private final Project project;
    private final GitRepositoriesHolder repositoriesHolder;
    private final VcsMappingsHolder mappingsHolder;

    public SubmoduleAwareGitRepositoryChangesGroupingPolicy(@NotNull Project project, @NotNull DefaultTreeModel model) {
        super(model);
        this.project = project;
        this.repositoriesHolder = GitRepositoriesHolder.Companion.getInstance(project);
        this.mappingsHolder = VcsMappingsHolder.Companion.getInstance(project);
    }

    @Override
    protected @Nullable GitRepositoryModel getGroupRootValueFor(
            @NotNull StaticFilePath nodePath,
            @NotNull ChangesBrowserNode<?> node
    ) {
        if (repositoriesHolder.getAll().size() <= 1) {
            return null;
        }

        FilePath filePath = nodePath.getFilePath();
        RepositoryId repoId = mappingsHolder.getRepositoryIdFor(filePath);
        if (repoId == null) {
            return null;
        }

        FilePath root = mappingsHolder.getRootFor(filePath);
        if (root != null && root.getPath().equals(filePath.getPath())) {
            FilePath parent = filePath.getParentPath();
            if (parent != null) {
                RepositoryId parentRepoId = mappingsHolder.getRepositoryIdFor(parent);
                if (parentRepoId != null) {
                    repoId = parentRepoId;
                }
            }
        }

        return repositoriesHolder.get(repoId);
    }

    @Override
    protected @NotNull ChangesBrowserNode<?> createGroupRootNode(@NotNull GitRepositoryModel value) {
        RepoNode node = new RepoNode(project, value);
        node.markAsHelperNode();
        return node;
    }

    private static final class RepoNode extends RepositoryChangesBrowserNodeBase<GitRepositoryModel, GitStandardLocalBranch> {
        private final Project project;

        RepoNode(@NotNull Project project, @NotNull GitRepositoryModel repository) {
            super(repository);
            this.project = project;
        }

        @Override
        protected @NotNull Icon getIcon() {
            return VcsRepositoryIconsProvider.Companion.getInstance(project).getIcon(getUserObject().getRepositoryId());
        }

        @Override
        protected @Nullable GitStandardLocalBranch getCurrentBranch(@NotNull GitRepositoryModel repository) {
            return repository.getState().getCurrentBranch();
        }

        @Override
        protected @NotNull String getBranchText(@NotNull GitStandardLocalBranch branch) {
            return branch.getName();
        }

        @Override
        public int compareUserObjects(@NotNull GitRepositoryModel o2) {
            return getUserObject().compareTo(o2);
        }

        @Override
        public @NotNull String getTextPresentation() {
            return getUserObject().getShortName();
        }

        @Override
        public @NotNull FilePath getNodeFilePath() {
            return getUserObject().getRoot();
        }
    }

    public static final class Factory extends ChangesGroupingPolicyFactory {
        @Override
        public @NotNull ChangesGroupingPolicy createGroupingPolicy(
                @NotNull Project project,
                @NotNull DefaultTreeModel model
        ) {
            return new SubmoduleAwareGitRepositoryChangesGroupingPolicy(project, model);
        }
    }
}
