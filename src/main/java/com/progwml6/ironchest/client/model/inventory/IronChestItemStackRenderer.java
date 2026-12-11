package com.progwml6.ironchest.client.model.inventory;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.function.Supplier;

public class IronChestItemStackRenderer extends BlockEntityWithoutLevelRenderer {

  private final Supplier<? extends BlockEntity> chest;
  private final BlockEntityRenderDispatcher blockEntityRenderDispatcher;

  public IronChestItemStackRenderer(BlockEntityRenderDispatcher renderDispatcher, EntityModelSet modelSet, Supplier<? extends BlockEntity> chest) {
    super(renderDispatcher, modelSet);
    this.chest = chest;
    this.blockEntityRenderDispatcher = renderDispatcher;
  }

  @Override
  public void renderByItem(ItemStack itemStack, ItemDisplayContext transformType, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
    this.blockEntityRenderDispatcher.renderItem(this.chest.get(), poseStack, bufferSource, packedLight, packedOverlay);
  }
}
