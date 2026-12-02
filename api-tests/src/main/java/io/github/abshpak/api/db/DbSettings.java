package io.github.abshpak.api.db;

import io.github.abshpak.core.config.ProjectConfig;

import static io.github.abshpak.core.json.JsonMasker.MASKED_VALUE;

public record DbSettings(String url, String username, String password) {

    public static DbSettings from(ProjectConfig config) {
        return new DbSettings(config.dbUrl(), config.dbUsername(), config.dbPassword());
    }

    @Override
    public String toString() {
        return "DbSettings[url=" + url + ", username=" + username + ", password=" + MASKED_VALUE + "]";
    }
}
