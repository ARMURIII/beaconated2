package com.thatoneaiguy.beaconated;

import com.eightsidedsquare.zine.client.atlas.AtlasEvents;
import com.eightsidedsquare.zine.client.atlas.ConnectedTexturesAtlasSource;
import com.eightsidedsquare.zine.client.item.ItemModelEvents;
import com.eightsidedsquare.zine.client.model.ModelEvents;
import com.eightsidedsquare.zine.client.trim.ArmorTrimRegistry;
import com.thatoneaiguy.beaconated.init.BeaconatedBlocks;
import com.thatoneaiguy.beaconated.init.BeaconatedItems;
import com.thatoneaiguy.beaconated.network.ItemJugglingTargetPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.minecraft.client.data.*;
import net.minecraft.client.render.BlockRenderLayer;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.Identifier;

public class BeaconatedClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        BlockRenderLayerMap.putBlocks(BlockRenderLayer.CUTOUT,
                BeaconatedBlocks.VIBRANIUM_ILLUMINATOR,
                BeaconatedBlocks.VIBRANIUM_CHOMPER
        );
        BlockRenderLayerMap.putBlocks(BlockRenderLayer.TRANSLUCENT,
                BeaconatedBlocks.VIBRANIUM_PHILTER
        );

        AtlasEvents.modifySourcesEvent(Identifier.ofVanilla("blocks")).register(sources ->
            sources.add(new ConnectedTexturesAtlasSource(Beaconated.id("block/vibranium_block")))
        );
        ModelEvents.ADD_UNBAKED.register(modelCollector ->
            Models.CUBE_ALL.upload(BeaconatedBlocks.VIBRANIUM_BLOCK, TextureMap.all(TextureMap.getSubId(BeaconatedBlocks.VIBRANIUM_BLOCK, "_all")), modelCollector)
        );
        ItemModelEvents.ADD_UNBAKED.register(assetCollector ->
            assetCollector.accept(BeaconatedBlocks.VIBRANIUM_BLOCK.asItem(), ItemModels.basic(ModelIds.getBlockModelId(BeaconatedBlocks.VIBRANIUM_BLOCK)))
        );

        ArmorTrimRegistry.registerMaterial(BeaconatedItems.VIBRANIUM_TRIM_MATERIAL);

        ClientPlayNetworking.registerGlobalReceiver(
                ItemJugglingTargetPayload.ID, (payload, context) -> {
                    //noinspection resource
                    var world = context.client().world;
                    if (world != null) {
                        var entity = world.getEntity(payload.id());
                        if (entity == null)
                            return;
                        var distance = Math.floor(entity.getEntityPos().distanceTo(payload.pos()));
                        var count = 5;
                        for (int i = 0; i < distance*count; i++) {
                            var pos = entity.getEntityPos().lerp(payload.pos(),i/distance/count);
                            world.addParticleClient(ParticleTypes.CRIT,pos.x,pos.y,pos.z,0,0.125,0);
                        }
                        entity.refreshPositionAfterTeleport(payload.pos());
                        entity.setVelocity(payload.velocity());
                    }
        });
    }
}
