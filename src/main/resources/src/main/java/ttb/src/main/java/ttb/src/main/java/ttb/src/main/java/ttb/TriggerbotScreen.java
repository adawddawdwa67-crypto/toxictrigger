// Java 21, settings + friends GUI, opened on Right Shift
package ttb;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class TriggerbotScreen extends Screen {

    private final TriggerbotConfig config;
    private final FriendsStore friends;

    private EditBox minDelayBox, maxDelayBox, reachBox, friendNameBox;
    private final List<Button> friendRows = new ArrayList<>();

    public TriggerbotScreen(TriggerbotConfig config, FriendsStore friends) {
        super(Component.literal("ToxicTrigger"));
        this.config = config;
        this.friends = friends;
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int y = 30;

        addRenderableWidget(CycleButton.onOffBuilder(config.enabled)
                .create(cx - 100, y, 200, 20, Component.literal("Enabled"),
                        (btn, val) -> config.enabled = val));
        y += 24;

        addRenderableWidget(CycleButton.onOffBuilder(config.onlyRealPlayers)
                .create(cx - 100, y, 200, 20, Component.literal("Only real players"),
                        (btn, val) -> config.onlyRealPlayers = val));
        y += 24;

        addRenderableWidget(CycleButton.onOffBuilder(config.requireWeaponInHand)
                .create(cx - 100, y, 200, 20, Component.literal("Require weapon in hand"),
                        (btn, val) -> config.requireWeaponInHand = val));
        y += 28;

        minDelayBox = new EditBox(font, cx - 100, y, 95, 20, Component.literal("min ms"));
        minDelayBox.setValue(Integer.toString(config.minDelayMs));
        addRenderableWidget(minDelayBox);

        maxDelayBox = new EditBox(font, cx + 5, y, 95, 20, Component.literal("max ms"));
        maxDelayBox.setValue(Integer.toString(config.maxDelayMs));
        addRenderableWidget(maxDelayBox);
        y += 26;

        reachBox = new EditBox(font, cx - 100, y, 200, 20, Component.literal("reach"));
        reachBox.setValue(Float.toString(config.reachDistance));
        addRenderableWidget(reachBox);
        y += 26;

        addRenderableWidget(Button.builder(Component.literal("Apply"), b -> applyNumbers())
                .bounds(cx - 100, y, 200, 20).build());
        y += 30;

        friendNameBox = new EditBox(font, cx - 100, y, 150, 20, Component.literal("friend name"));
        addRenderableWidget(friendNameBox);
        addRenderableWidget(Button.builder(Component.literal("Add/Remove"), b -> {
            String name = friendNameBox.getValue().trim();
            if (!name.isEmpty()) {
                friends.toggle(name);
                friendNameBox.setValue("");
                rebuildFriendRows();
            }
        }).bounds(cx + 55, y, 95, 20).build());
        y += 28;

        rebuildFriendRows(y);
    }

    private int friendRowsStartY;

    private void rebuildFriendRows() {
        rebuildFriendRows(friendRowsStartY);
    }

    private void rebuildFriendRows(int startY) {
        friendRowsStartY = startY;
        for (Button b : friendRows) removeWidget(b);
        friendRows.clear();

        int y = startY;
        for (String name : friends.all()) {
            Button row = Button.builder(Component.literal(name + "  [remove]"), b -> {
                friends.toggle(name);
                rebuildFriendRows();
            }).bounds(width / 2 - 100, y, 200, 18).build();
            friendRows.add(row);
            addRenderableWidget(row);
            y += 20;
        }
    }

    // never trust GUI text input as a number without checking it first
    private void applyNumbers() {
        try {
            config.minDelayMs = Integer.parseInt(minDelayBox.getValue().trim());
            config.maxDelayMs = Integer.parseInt(maxDelayBox.getValue().trim());
            config.reachDistance = Float.parseFloat(reachBox.getValue().trim());
        } catch (NumberFormatException ignored) {
            // bad input: keep previous values, config.save() below still clamps via sanitized()
        }
        config.save();
    }

    @Override
    public void onClose() {
        applyNumbers();
        friends.save();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
