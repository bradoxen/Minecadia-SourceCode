
package org.infusedpvp.commons.menu.mask;

import java.util.Optional;
import org.infusedpvp.commons.menu.Menu;
import org.infusedpvp.commons.menu.button.Button;

public interface Mask {
    Optional<Button> getButton(char var1);

    void apply(Menu var1);
}
