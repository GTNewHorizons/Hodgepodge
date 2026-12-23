package com.mitchej123.hodgepodge.client.scrolllist;

/**
 * GuiSlots with this interface skip {@link ScrollListInput} and keep vanilla mouse handling. Meant for lists drawn with
 * a GL translation, where ScrollListInput can't tell where the list is on screen.
 */
public interface IVanillaScrollInput {
}
