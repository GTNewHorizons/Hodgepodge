package com.mitchej123.hodgepodge.client.scrolllist;

/**
 * Implemented by screens that can cover their scrolling lists, like with a popup. While it returns true,
 * {@link ScrollListInput} leaves the wheel and presses to the screen instead of scrolling the lists behind it.
 */
public interface IScrollListBlocker {

    boolean hodgepodge$blocksScrollLists();
}
