package com.mitchej123.hodgepodge.mixins.interfaces;

public interface EntityPlayerMPExt_CloseWindows {

    /** Closes every window of the player, who takes no damage meanwhile. Never throws. */
    void hodgepodge$closeWindows();

    void hodgepodge$setIgnoreDamage(boolean ignore);

    /** While clicking, the player's death does not close the window, as the click still uses its items. */
    void hodgepodge$setClicking(boolean clicking);
}
