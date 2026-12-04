package me.contaria.seedqueue.interfaces;

public interface SQWorldGenerationProgressTracker {
    /**
     * Calculates a more accurate progress percentage by counting chunks in rings and only including outer layers if inner layers are complete. This tries to address the effect ocean spawns have on inflating the progress percentage in vanilla's {@link net.minecraft.server.WorldGenerationProgressLogger}
     *
     * @return The percent of spawn chunks that are generated, in the range of 0 to 100.
     */
    int seedQueue$getProgressPercentage();
}
