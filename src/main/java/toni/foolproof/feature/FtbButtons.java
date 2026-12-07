package toni.foolproof.feature;

import java.lang.reflect.Field;
import java.util.List;
import toni.foolproof.Foolproof;

/**
 * FTB Quests: takes the auto-pin button out of the quest screen's top button panel (mixin/ftb). FTB's classes are
 * not compiled against: the panel's widget list is found by reflection and the button by its class name.
 */
public final class FtbButtons {
    private static boolean broken;
    public static int removed;

    private FtbButtons() {
    }

    public static void removeAutoPin(Object panel) {
        if (broken) return;
        try {
            for (Class<?> type = panel.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
                Field field;
                try {
                    field = type.getDeclaredField("widgets");
                } catch (NoSuchFieldException e) {
                    continue;
                }
                field.setAccessible(true);
                if (field.get(panel) instanceof List<?> widgets
                    && widgets.removeIf(widget -> widget != null && widget.getClass().getSimpleName().toLowerCase().contains("autopin"))) removed++;
                return;
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            broken = true;
            Foolproof.LOG.warn("This FTB Quests version changed its button panel; Foolproof leaves the auto-pin button in", e);
        }
    }
}
