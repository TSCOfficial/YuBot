package ch.frily.yubot.interaction.select;

import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.events.interaction.component.GenericSelectMenuInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.StringSelectInteractionEvent;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class SelectRegistry {

    /**
     * The package name where the select resources are located.<br>
     * ⚠️ Not using this as a package name will result in the selects not being registered and therefore unavailable to use!
     * @since v2.6.0
     */
    public static final String REGISTRY_PACKAGE_LOCATION = "select";

    private static SelectRegistry instance;

    private final Map<String, ISelect> selects = new HashMap<>();

    public static SelectRegistry getInstance(){
        if (instance == null) {
            instance = new SelectRegistry();
        }
        return instance;
    }

    public void register(List<ISelect> selects) {
        selects.forEach(select -> {
            log.info("Loaded select with id '{}'", select.getId());
            this.selects.put(select.getId(), select);
        });
    }

    public void dispatchSelectInteraction(GenericSelectMenuInteractionEvent<?, ?> event) throws SQLException, NullPointerException {
        ISelect select = selects.get(event.getInteraction().getComponentId());
        if (select == null) {
            throw new NullPointerException(String.format("Select '%s' konnte nicht gefunden werden.", event.getId()));
        }

        if (select instanceof IStringSelect stringSelect && event instanceof StringSelectInteractionEvent stringEvent) {
            stringSelect.execute(stringEvent);
        }
    }
}
