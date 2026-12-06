package net.xansidev;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.xansidev.client.FairyWingsModel;

// register the fairy wings model

public class AbberationzClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(FairyWingsModel.LAYER, FairyWingsModel::getLayerDefinition);
    }
}