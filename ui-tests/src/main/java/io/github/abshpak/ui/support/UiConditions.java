package io.github.abshpak.ui.support;

import com.codeborne.selenide.WebElementCondition;

import static com.codeborne.selenide.Condition.matchText;

/**
 * Shared Selenide conditions for Toolshop pages.
 */
public final class UiConditions {

    /**
     * Text with at least one non-whitespace character: the element is rendered
     * with real data, not an empty placeholder.
     */
    public static final WebElementCondition NON_BLANK_TEXT = matchText("\\S");

    private UiConditions() {
    }
}
