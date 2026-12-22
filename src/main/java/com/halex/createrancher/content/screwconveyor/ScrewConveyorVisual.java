package com.halex.createrancher.content.screwconveyor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import javax.annotation.Nullable;

import com.halex.createrancher.content.screwconveyor.ScrewConveyorBlock.Slope;
import com.halex.createrancher.index.PartialModelRegistry;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.foundation.render.AllInstanceTypes;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

import org.joml.Quaternionf;
import org.joml.Vector3f;

// Draws a screw conveyor's axle and helix with Flywheel. Carried items are drawn by ScrewConveyorRenderer.
public class ScrewConveyorVisual extends KineticBlockEntityVisual<ScrewConveyorBlockEntity> implements SimpleDynamicVisual {

    private BlockState shownState;
    @Nullable
    private volatile RotatingInstance axle;
    @Nullable
    private volatile RotatingInstance helix;
    @Nullable
    private volatile TransformedInstance turningAxle;
    private volatile List<TransformedInstance> panes = List.of();
    private long firstUnit;
    private long lastUnit = -1;

    public ScrewConveyorVisual(VisualizationContext context, ScrewConveyorBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick);
        build();
    }

    // Creates the instances for the screw conveyor's current shape
    private void build() {
        shownState = blockEntity.getBlockState();
        Slope slope = ScrewConveyorBlock.slopeOf(shownState);
        if (slope == Slope.NONE)
            buildStraight();
        else {
            PartialModel model = slope.kind == Slope.Kind.DIAGONAL ? PartialModelRegistry.SCREW_CONVEYOR_DIAGONAL_AXLE
                    : PartialModelRegistry.SCREW_CONVEYOR_JOINT_AXLE;
            TransformedInstance turning = instancerProvider().instancer(InstanceTypes.TRANSFORMED,
                            Models.partial(model))
                    .createInstance();
            relight(turning);
            turningAxle = turning;
        }
    }

    private void buildStraight() {
        Direction.Axis axis = ScrewConveyorBlock.axisOf(shownState);
        RotatingInstance shaft = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(AllPartialModels.SHAFT))
                .createInstance();
        shaft.rotateToFace(Direction.UP, axis)
                .setup(blockEntity)
                .setPosition(getVisualPosition())
                .setChanged();
        RotatingInstance blades = instancerProvider().instancer(AllInstanceTypes.ROTATING,
                        Models.partial(PartialModelRegistry.SCREW_CONVEYOR_HELIX[shownState.getValue(ScrewConveyorBlock.PART)
                                .ordinal()]))
                .createInstance();
        blades.setup(blockEntity)
                .setPosition(getVisualPosition());
        blades.rotation.set(ScrewConveyorRenderer.toAxis(axis));
        blades.setChanged();
        relight(shaft, blades);
        axle = shaft;
        helix = blades;
    }

    // Matches the helix units to the ones a diagonal screw conveyor draws right now
    private void matchPanes() {
        long[] units = ScrewConveyorRenderer.diagonalUnits(blockEntity);
        if (units[0] == firstUnit && units[1] == lastUnit)
            return;
        deletePanes();
        List<TransformedInstance> made = new ArrayList<>();
        for (long unit = units[0]; unit <= units[1]; unit++) {
            TransformedInstance pane = instancerProvider().instancer(InstanceTypes.TRANSFORMED, Models.partial(
                            Math.floorMod(unit, 2) == 0 ? PartialModelRegistry.SCREW_CONVEYOR_HELIX_EVEN
                                    : PartialModelRegistry.SCREW_CONVEYOR_HELIX_ODD))
                    .createInstance();
            relight(pane);
            made.add(pane);
        }
        firstUnit = units[0];
        lastUnit = units[1];
        panes = List.copyOf(made);
    }

    // Spins a diagonal screw conveyor's axle and helix units
    private void placeDiagonal(TransformedInstance turning, Direction towards) {
        matchPanes();
        Quaternionf tilt = ScrewConveyorRenderer.toDiagonal(towards);
        Vector3f line = ScrewConveyorRenderer.diagonalLine(towards);
        float angle = ScrewConveyorRenderer.diagonalAngle(blockEntity);
        double middle = ScrewConveyorRenderer.diagonalMiddle(blockEntity);
        turning.setIdentityTransform()
                .translate(getVisualPosition())
                .translate(line)
                .rotateCentered(tilt)
                .rotateCentered(angle, Direction.UP)
                .setChanged();
        List<TransformedInstance> shown = panes;
        for (int i = 0; i < shown.size(); i++)
            shown.get(i)
                    .setIdentityTransform()
                    .translate(getVisualPosition())
                    .translate(line)
                    .rotateCentered(tilt)
                    .rotateCentered(angle, Direction.UP)
                    .translate(0, (float) (((firstUnit + i) * 4 - middle + 8) / 16), 0)
                    .setChanged();
    }

    // Spins the axle where the column turns
    private void placeJoint(TransformedInstance turning, Slope slope) {
        turning.setIdentityTransform()
                .translate(getVisualPosition())
                .rotateCentered(ScrewConveyorRenderer.jointAngle(blockEntity), Direction.UP);
        if (slope.kind == Slope.Kind.END)
            turning.rotateCentered(Mth.PI, Direction.EAST);
        turning.setChanged();
    }

    private void deletePanes() {
        List<TransformedInstance> old = panes;
        panes = List.of();
        for (TransformedInstance pane : old)
            pane.delete();
        firstUnit = 0;
        lastUnit = -1;
    }

    private void clear() {
        RotatingInstance shaft = axle;
        RotatingInstance blades = helix;
        TransformedInstance turning = turningAxle;
        if (shaft != null)
            shaft.delete();
        if (blades != null)
            blades.delete();
        if (turning != null)
            turning.delete();
        deletePanes();
        axle = null;
        helix = null;
        turningAxle = null;
    }

    @Override
    public void beginFrame(DynamicVisual.Context context) {
        if (blockEntity.getBlockState() != shownState) {
            clear();
            build();
        }
        TransformedInstance turning = turningAxle;
        if (turning == null)
            return;
        Slope slope = ScrewConveyorBlock.slopeOf(shownState);
        if (slope.kind == Slope.Kind.DIAGONAL)
            placeDiagonal(turning, slope.leaning());
        else
            placeJoint(turning, slope);
    }

    @Override
    public void update(float partialTick) {
        RotatingInstance shaft = axle;
        RotatingInstance blades = helix;
        if (shaft != null)
            shaft.setup(blockEntity)
                    .setChanged();
        if (blades != null)
            blades.setup(blockEntity)
                    .setChanged();
    }

    @Override
    public void updateLight(float partialTick) {
        RotatingInstance shaft = axle;
        RotatingInstance blades = helix;
        TransformedInstance turning = turningAxle;
        if (shaft != null)
            relight(shaft);
        if (blades != null)
            relight(blades);
        if (turning != null)
            relight(turning);
        for (TransformedInstance pane : panes)
            relight(pane);
    }

    @Override
    protected void _delete() {
        clear();
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        if (axle != null)
            consumer.accept(axle);
        if (helix != null)
            consumer.accept(helix);
        if (turningAxle != null)
            consumer.accept(turningAxle);
        panes.forEach(consumer);
    }
}
