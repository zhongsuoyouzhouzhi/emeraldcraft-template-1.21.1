package com.zhouzhi.emeraldcraft.client;

import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.network.SpecialSkillMessage;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = EmeraldCraft.MOD_ID, value = Dist.CLIENT)
public class ClientTrustEvents {
    public static final KeyMapping TRUST_VIEW = new KeyMapping("key.emeraldcraft.trust", GLFW.GLFW_KEY_V, "key.categories.emeraldcraft") {
        private boolean wasDown = false;

        @Override
        public void setDown(boolean isDown) {
            super.setDown(isDown);
            if (!wasDown && isDown) {
                PacketDistributor.sendToServer(new SpecialSkillMessage(1, 0));
            }
            wasDown = isDown;
        }
    };

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(TRUST_VIEW);
    }
}
