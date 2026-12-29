package com.fox2code.tfcah;

import com.fox2code.tfcah.client.TerraFirmaCraftAnvilHelperClient;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(TerraFirmaCraftAnvilHelper.MODID)
public class TerraFirmaCraftAnvilHelper {
    public static final String MODID = "tfcah";
    private static final Logger LOGGER = LoggerFactory.getLogger(MODID);

    public TerraFirmaCraftAnvilHelper() {
        DistExecutor.safeRunWhenOn(Dist.CLIENT, () -> TerraFirmaCraftAnvilHelperClient::init);
    }

    public static Logger getLogger() {
        return LOGGER;
    }
}
