package toni.foolproof.config;

import toni.foolproof.Foolproof;
import toni.lib.config.ConfigBase;
import toni.lib.config.ConfigType;

/** config/foolproof-common.toml, read and written by TxniLib's ConfigBase. */
public class AllConfigs {
    private static CCommon common;

    /** null before the mod is set up (a crash report can be written that early). */
    public static CCommon common() {
        return common;
    }

    public static void register() {
        if (common == null) common = ConfigBase.register(Foolproof.MOD_ID, ConfigType.COMMON, CCommon::new);
    }
}
