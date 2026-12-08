package io.github.abshpak.ui.pages;

import io.github.abshpak.ui.pages.components.HeaderComponent;

/**
 * Parts shared by every Toolshop page.
 */
public abstract class BasePage {

    public HeaderComponent header() {
        return new HeaderComponent();
    }
}
