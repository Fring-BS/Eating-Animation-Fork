package ru.tpsd.eatinganimationmod;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.tick.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;

@Mod(value = EatingAnimationNeoForgeMod.MOD_ID, dist = Dist.CLIENT)
public class EatingAnimationNeoForgeMod {

    public static final String MOD_ID = "eatinganimationid";
    private static final String BUNDLED_PACK_PATH = "resourcepacks/supporteatinganimation";
    private static final String PACK_ID = MOD_ID + ":" + BUNDLED_PACK_PATH;
    private static final String FIRST_LAUNCH_FLAG = "eatinganimationid_default_pack_enabled.flag";

    private boolean checkedFirstLaunch = false;

    public EatingAnimationNeoForgeMod(IEventBus modEventBus) {
        modEventBus.addListener(this::onAddPackFinders);
        NeoForge.EVENT_BUS.addListener(this::onClientTickPost);
    }

    private void onAddPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) {
            return;
        }
        event.addPackFinders(
            Identifier.fromNamespaceAndPath(MOD_ID, BUNDLED_PACK_PATH),
            PackType.CLIENT_RESOURCES,
            Component.literal("Eating Animation Fork - mods support"),
            PackSource.DEFAULT,
            false,
            Pack.Position.TOP);
    }

    private void onClientTickPost(ClientTickEvent.Post event) {
        if (checkedFirstLaunch) {
            return;
        }
        checkedFirstLaunch = true;

        Path flagPath = FMLPaths.CONFIGDIR.get().resolve(FIRST_LAUNCH_FLAG);
        if (Files.exists(flagPath)) {
            return;
        }

        try {
            Files.createDirectories(flagPath.getParent());
            Files.createFile(flagPath);
        } catch (IOException ignored) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (!mc.options.resourcePacks.contains(PACK_ID)) {
            mc.options.resourcePacks.add(PACK_ID);
            mc.options.save();
            mc.reloadResourcePacks();
        }
    }
}
