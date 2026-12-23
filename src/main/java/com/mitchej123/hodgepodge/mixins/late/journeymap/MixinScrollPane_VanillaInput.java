package com.mitchej123.hodgepodge.mixins.late.journeymap;

import org.spongepowered.asm.mixin.Mixin;

import com.mitchej123.hodgepodge.client.scrolllist.IVanillaScrollInput;

import journeymap.client.ui.component.ScrollPane;

/**
 * ScrollPane is moved into place with a GL translation, let it use vanilla input instead.
 */
@Mixin(ScrollPane.class)
public class MixinScrollPane_VanillaInput implements IVanillaScrollInput {
}
