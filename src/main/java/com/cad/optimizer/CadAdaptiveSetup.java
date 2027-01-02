package com.cad.optimizer;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Conservative device assessment for Cad Adaptive Setup.
 * This first stage reports measured runtime facts and suggestions only;
 * it never changes graphics settings automatically.
 */
public final class CadAdaptiveSetup {
    private CadAdaptiveSetup() {}

    public static void report(Minecraft client, java.util.function.Consumer<Component> feedback) {
        Runtime runtime = Runtime.getRuntime();
        int processors = runtime.availableProcessors();
        long heapMiB = runtime.maxMemory() / (1024L * 1024L);
        int width = client.getWindow().getWidth();
        int height = client.getWindow().getHeight();

        // A conservative estimate, not a GPU benchmark or a claim about GPU speed.
        String tier = processors <= 4 || heapMiB <= 1536 ? "LOW / ограниченные ресурсы"
                : processors <= 8 || heapMiB <= 4096 ? "BALANCED / средний класс"
                : "HIGH / высокий запас ресурсов";

        List<String> detected = new ArrayList<>();
        for (String id : List.of("sodium", "lithium", "ferritecore", "immediatelyfast",
                "iris", "entityculling", "moreculling", "dynamic_fps")) {
            if (FabricLoader.getInstance().isModLoaded(id)) detected.add(id);
        }

        feedback.accept(Component.literal("§a[Cad Adaptive Setup] §fОценка устройства"));
        feedback.accept(Component.literal("§eПредварительный класс: §f" + tier));
        feedback.accept(Component.literal("§eЛогические CPU-потоки: §f" + processors));
        feedback.accept(Component.literal("§eМаксимальный heap JVM: §f" + heapMiB + " MiB"));
        feedback.accept(Component.literal("§eРазмер окна: §f" + width + " × " + height));
        feedback.accept(Component.literal("§eОбнаруженные графические/оптимизационные моды: §f"
                + (detected.isEmpty() ? "не найдены" : String.join(", ", detected))));
        feedback.accept(Component.literal("§7GPU-модель, частота GPU и реальная пропускная способность не определены этим сканированием."));
        feedback.accept(Component.literal("§7Пока настройки не менялись. Следующий этап — короткие тесты сцен и frametime."));
        feedback.accept(Component.literal("§7Рекомендация: начать с Balanced, не включать Frame Generation/Upscaling автоматически."));
    }
}
