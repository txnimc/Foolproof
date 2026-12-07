package toni.foolproof.config;

import toni.lib.config.ConfigBase;

public class CCommon extends ConfigBase {

    public final ConfigString discord_url = s("", "Discord URL", "URL for support, to direct users to.");

    @Override
    public String getName() {
        return "common";
    }
}
