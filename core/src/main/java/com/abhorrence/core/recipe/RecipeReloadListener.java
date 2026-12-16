
package com.abhorrence.core.recipe;

import net.minecraft.item.crafting.RecipeManager;
import net.minecraft.profiler.IProfiler;
import net.minecraft.resources.IFutureReloadListener;
import net.minecraft.resources.IResourceManager;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public final class RecipeReloadListener
        implements IFutureReloadListener {

    private static final org.apache.logging.log4j.Logger LOGGER =
            org.apache.logging.log4j.LogManager.getLogger();

    private final RecipeManager recipeManager;
    private final RecipeIndex index;

    public RecipeReloadListener(
            RecipeManager recipeManager,
            RecipeIndex index
    ) {
        this.recipeManager = recipeManager;
        this.index = index;
    }

    @Override
    public CompletableFuture<Void> reload(
            IStage stage,
            IResourceManager resourceManager,
            IProfiler preparationsProfiler,
            IProfiler reloadProfiler,
            Executor backgroundExecutor,
            Executor gameExecutor
    ) {
        return stage.markCompleteAwaitingOthers(null)
                .thenRunAsync(() -> {
                    index.rebuild(recipeManager);

                    LOGGER.info(
                            "[Abhorrence] Recipe index rebuilt: {} recipes",
                            index.getRecipeCount()
                    );
                }, gameExecutor);
    }
}
