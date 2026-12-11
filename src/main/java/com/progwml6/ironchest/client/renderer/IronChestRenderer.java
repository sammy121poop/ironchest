package com.progwml6.ironchest.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.progwml6.ironchest.client.IronChestsClientRegistration;
import com.progwml6.ironchest.client.model.ModelItem;
import com.progwml6.ironchest.common.block.IronChestsTypes;
import com.progwml6.ironchest.common.block.entity.ICrystalChest;
import com.progwml6.ironchest.common.block.regular.AbstractIronChestBlock;
import com.progwml6.ironchest.common.block.regular.entity.AbstractIronChestBlockEntity;
import com.progwml6.ironchest.common.block.trapped.entity.AbstractTrappedIronChestBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Vector3f;

import java.util.Arrays;
import java.util.List;

@OnlyIn(Dist.CLIENT)
public class IronChestRenderer<T extends BlockEntity & LidBlockEntity> implements BlockEntityRenderer<T> {

  private final ModelPart lid;
  private final ModelPart bottom;
  private final ModelPart lock;
  private final BlockEntityRenderDispatcher renderer;

  private static final List<ModelItem> MODEL_ITEMS = Arrays.asList(
    new ModelItem(new Vector3f(0.3F, 0.45F, 0.3F), 3.0F),
    new ModelItem(new Vector3f(0.7F, 0.45F, 0.3F), 3.0F),
    new ModelItem(new Vector3f(0.3F, 0.45F, 0.7F), 3.0F),
    new ModelItem(new Vector3f(0.7F, 0.45F, 0.7F), 3.0F),
    new ModelItem(new Vector3f(0.3F, 0.1F, 0.3F), 3.0F),
    new ModelItem(new Vector3f(0.7F, 0.1F, 0.3F), 3.0F),
    new ModelItem(new Vector3f(0.3F, 0.1F, 0.7F), 3.0F),
    new ModelItem(new Vector3f(0.7F, 0.1F, 0.7F), 3.0F),
    new ModelItem(new Vector3f(0.5F, 0.32F, 0.5F), 3.0F)
  );

  public IronChestRenderer(BlockEntityRendererProvider.Context context) {
    ModelPart root = context.bakeLayer(IronChestsClientRegistration.IRON_CHEST);
    this.renderer = context.getBlockEntityRenderDispatcher();
    this.bottom = root.getChild("iron_bottom");
    this.lid = root.getChild("iron_lid");
    this.lock = root.getChild("iron_lock");
  }

  public static LayerDefinition createLayerDefinition() {
    MeshDefinition mesh = new MeshDefinition();
    PartDefinition root = mesh.getRoot();

    root.addOrReplaceChild("iron_bottom", CubeListBuilder.create().texOffs(0, 19).addBox(1.0F, 0.0F, 1.0F, 14.0F, 10.0F, 14.0F), PartPose.ZERO);
    root.addOrReplaceChild("iron_lid", CubeListBuilder.create().texOffs(0, 0).addBox(1.0F, 0.0F, 0.0F, 14.0F, 5.0F, 14.0F), PartPose.offset(0.0F, 9.0F, 1.0F));
    root.addOrReplaceChild("iron_lock", CubeListBuilder.create().texOffs(0, 0).addBox(7.0F, -1.0F, 15.0F, 2.0F, 4.0F, 1.0F), PartPose.offset(0.0F, 8.0F, 0.0F));

    return LayerDefinition.create(mesh, 64, 64);
  }

  @Override
  public void render(T blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
    AbstractIronChestBlockEntity chest = (AbstractIronChestBlockEntity) blockEntity;
    Level level = chest.getLevel();
    boolean hasLevel = level != null;
    BlockState state = hasLevel ? chest.getBlockState() : chest.getBlockToUse().defaultBlockState().setValue(AbstractIronChestBlock.FACING, Direction.SOUTH);
    Block block = state.getBlock();
    IronChestsTypes chestType = AbstractIronChestBlock.getTypeFromBlock(block);
    if (chestType == null) {
      chestType = IronChestsTypes.IRON;
    }

    if (!(block instanceof AbstractIronChestBlock chestBlock)) {
      return;
    }

    poseStack.pushPose();
    poseStack.translate(0.5D, 0.5D, 0.5D);
    poseStack.mulPose(Axis.YP.rotationDegrees(-state.getValue(AbstractIronChestBlock.FACING).toYRot()));
    poseStack.translate(-0.5D, -0.5D, -0.5D);

    float openness = chest.getOpenNess(partialTick);
    openness = 1.0F - openness;
    openness = 1.0F - openness * openness * openness;
    int brightness = packedLight;
    this.lid.xRot = -(openness * ((float) Math.PI / 2F));
    this.lock.xRot = this.lid.xRot;

    boolean trapped = blockEntity instanceof AbstractTrappedIronChestBlockEntity;
    Material material = IronChestsModels.chooseChestMaterial(chestType, trapped);
    VertexConsumer vertices = material.buffer(bufferSource, RenderType::entityCutout);
    this.lid.render(poseStack, vertices, brightness, packedOverlay);
    this.lock.render(poseStack, vertices, brightness, packedOverlay);
    this.bottom.render(poseStack, vertices, brightness, packedOverlay);
    poseStack.popPose();

    if (chestType.isTransparent() && chest instanceof ICrystalChest crystalChest
      && Vec3.atCenterOf(blockEntity.getBlockPos()).closerThan(this.renderer.camera.getPosition(), 128D)) {
      float rotation = (float) (360D * (System.currentTimeMillis() & 0x3FFFL) / 0x3FFFL) - partialTick;
      for (int i = 0; i < MODEL_ITEMS.size() - 1; i++) {
        renderItem(poseStack, bufferSource, crystalChest.getTopItems().get(i), MODEL_ITEMS.get(i), rotation, packedLight);
      }
    }
  }

  public static void renderItem(PoseStack poseStack, MultiBufferSource bufferSource, ItemStack item, ModelItem modelItem, float rotation, int packedLight) {
    if (item.isEmpty()) {
      return;
    }

    poseStack.pushPose();
    Vector3f center = modelItem.getCenter();
    poseStack.translate(center.x(), center.y(), center.z());
    poseStack.mulPose(Axis.YP.rotationDegrees(rotation));
    float scale = modelItem.getSizeScaled();
    poseStack.scale(scale, scale, scale);
    Minecraft.getInstance().getItemRenderer().renderStatic(item, ItemDisplayContext.NONE, packedLight, OverlayTexture.NO_OVERLAY, poseStack, bufferSource, null, 0);
    poseStack.popPose();
  }
}
