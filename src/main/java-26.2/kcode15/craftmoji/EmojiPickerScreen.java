package dev.kcode15.craftmoji;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Objects;

public final class EmojiPickerScreen extends Screen {
    private static final int COLUMNS = 8;
    private static final int ROWS = 5;
    private static final int PAGE_SIZE = COLUMNS * ROWS;
    private static final int BUTTON_WIDTH = 34;
    private static final int BUTTON_HEIGHT = 27;
    private static final int GAP = 3;

    private int page;
    private String displayedStatus;

    public EmojiPickerScreen() {
        super(Component.literal("Craftmoji"));
    }

    @Override
    protected void init() {
        rebuildPickerWidgets();
    }

    @Override
    public void tick() {
        super.tick();
        String status = EmojiCatalog.getStatus();
        if (!Objects.equals(displayedStatus, status)) {
            rebuildWidgets();
        }
    }

    private void rebuildPickerWidgets() {
        clearWidgets();
        displayedStatus = EmojiCatalog.getStatus();
        if ("loading".equals(displayedStatus)) {
            Button loading = addRenderableWidget(Button.builder(Component.literal("Loading emojis..."), button -> {})
                    .pos(width / 2 - 70, height / 2)
                    .size(140, 20)
                    .build());
            loading.active = false;
            return;
        }
        if ("not-loaded".equals(displayedStatus) || "error".equals(displayedStatus)) {
            String label = "error".equals(displayedStatus) ? "Try again" : "Load emojis";
            addRenderableWidget(Button.builder(Component.literal(label), button -> EmojiCatalog.load())
                    .pos(width / 2 - 50, height / 2)
                    .size(100, 20)
                    .build());
            return;
        }

        List<EmojiCatalog.Emoji> emojis = EmojiCatalog.getEmojis();
        int pages = Math.max(1, (emojis.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        page = Math.max(0, Math.min(page, pages - 1));
        int gridWidth = COLUMNS * BUTTON_WIDTH + (COLUMNS - 1) * GAP;
        int startX = (width - gridWidth) / 2;
        int startY = Math.max(45, (height - ROWS * (BUTTON_HEIGHT + GAP)) / 2 - 10);
        int first = page * PAGE_SIZE;
        int last = Math.min(first + PAGE_SIZE, emojis.size());

        for (int index = first; index < last; index++) {
            EmojiCatalog.Emoji emoji = emojis.get(index);
            int local = index - first;
            addRenderableWidget(Button.builder(Component.literal(emoji.glyph()), button ->
                            Minecraft.getInstance().gui.setScreen(new ChatScreen(emoji.glyph(), false)))
                    .pos(startX + local % COLUMNS * (BUTTON_WIDTH + GAP),
                            startY + local / COLUMNS * (BUTTON_HEIGHT + GAP))
                    .size(BUTTON_WIDTH, BUTTON_HEIGHT)
                    .tooltip(Tooltip.create(Component.literal(emoji.name())))
                    .build());
        }

        int controlsY = startY + ROWS * (BUTTON_HEIGHT + GAP) + 8;
        Button previous = addRenderableWidget(Button.builder(Component.literal("<"), button -> {
                    page--;
                    rebuildPickerWidgets();
                })
                .pos(width / 2 - 110, controlsY).size(40, 20).build());
        previous.active = page > 0;
        addRenderableWidget(Button.builder(Component.literal("Close"), button -> onClose())
                .pos(width / 2 - 45, controlsY).size(90, 20).build());
        Button next = addRenderableWidget(Button.builder(Component.literal(">"), button -> {
                    page++;
                    rebuildPickerWidgets();
                })
                .pos(width / 2 + 70, controlsY).size(40, 20).build());
        next.active = page < pages - 1;
    }
}
