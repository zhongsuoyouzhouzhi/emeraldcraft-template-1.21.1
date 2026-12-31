package com.zhouzhi.emeraldcraft.init;

import com.zhouzhi.emeraldcraft.network.SpecialSkillMessage;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(Dist.CLIENT)
public class ModKeyMappings {
	public static final KeyMapping SPECIAL_SKILL = new KeyMapping("key.emeraldcraft.special_skill", GLFW.GLFW_KEY_R, "key.categories.emeraldcraft") {
		private boolean isDownOld = false;

		@Override
		public void setDown(boolean isDown) {
			super.setDown(isDown);
			if (isDownOld != isDown && isDown) {
				PacketDistributor.sendToServer(new SpecialSkillMessage(0, 0));
                if (Minecraft.getInstance().player != null) {
                    SpecialSkillMessage.pressAction(Minecraft.getInstance().player, 0, 0);
                }
            }
			isDownOld = isDown;
		}
	};

	public static final KeyMapping SINGULARITY_SHIELD_SKILL = new KeyMapping("key.emeraldcraft.singularity_shield_skill", GLFW.GLFW_KEY_G, "key.categories.emeraldcraft") {
		private boolean isDownOld = false;

		@Override
		public void setDown(boolean isDown) {
			super.setDown(isDown);
			if (isDownOld != isDown && isDown) {
				PacketDistributor.sendToServer(new SpecialSkillMessage(2, 0));
				if (Minecraft.getInstance().player != null) {
					SpecialSkillMessage.pressAction(Minecraft.getInstance().player, 2, 0);
				}
			}
			isDownOld = isDown;
		}
	};

	@SubscribeEvent
	public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
		event.register(SPECIAL_SKILL);
		event.register(SINGULARITY_SHIELD_SKILL);
	}

	@EventBusSubscriber(Dist.CLIENT)
	public static class KeyEventListener {
		@SubscribeEvent
		public static void onClientTick(ClientTickEvent.Post event) {
			if (Minecraft.getInstance().screen == null) {
				SPECIAL_SKILL.consumeClick();
				SINGULARITY_SHIELD_SKILL.consumeClick();
			}
		}
	}
}
