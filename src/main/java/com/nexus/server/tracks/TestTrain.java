package com.nexus.server.tracks;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * A test train that shuttles back and forth along one track connection so you can
 * judge how smooth the ride looks. Each car is an invisible armor stand wearing a block.
 *
 * Smoothness rules used here (the real trains will follow the same ones):
 *  - position comes from distance travelled along the curve, never from hopping between points
 *  - speed always ramps up and down gradually, with a gentle stop at each end
 *  - every car follows the same curve, so the whole train turns smoothly
 *  - positions update every single tick
 *
 * If the server crashes while a test train is running, its armor stands stay behind.
 * Remove them with: /kill @e[type=armor_stand]  (only if you have no real armor stands nearby)
 */
public class TestTrain {
	private static final Set<UUID> TRAIN_ENTITIES = new HashSet<>();
	private static final List<TestTrain> ACTIVE = new ArrayList<>();

	/** Cruising speed in blocks per second, and how quickly it speeds up / slows down. */
	private static final double CRUISE = 6.0;
	private static final double ACCEL = 2.0;
	/** Distance between car centres in blocks */
	private static final double CAR_SPACING = 2.6;
	/** An armor stand's block sits high above its feet, so lower the stand to put the block on the rails. */
	private static final double Y_OFFSET = -1.45;

	private final TrackNetwork.Connection connection;
	private final List<ArmorStand> cars = new ArrayList<>();
	private double s = 0;
	private double speed = 0;
	private int dir = 1;
	private int waitTicks = 40;

	private TestTrain(TrackNetwork.Connection connection) {
		this.connection = connection;
	}

	/** Players can't punch or take items from the train's armor stands. */
	public static void register() {
		UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) ->
			isTrainPart(entity) ? InteractionResult.FAIL : InteractionResult.PASS);
		AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) ->
			isTrainPart(entity) ? InteractionResult.FAIL : InteractionResult.PASS);
	}

	private static boolean isTrainPart(Entity entity) {
		return TRAIN_ENTITIES.contains(entity.getUUID());
	}

	public static TestTrain start(ServerLevel level, TrackNetwork.Connection connection, int carCount) {
		TestTrain train = new TestTrain(connection);
		for (int i = 0; i < carCount; i++) {
			ArmorStand stand = EntityTypes.ARMOR_STAND.create(level, EntitySpawnReason.COMMAND);
			if (stand == null) {
				continue;
			}
			stand.setInvisible(true);
			stand.setNoGravity(true);
			stand.setSilent(true);
			stand.setItemSlot(EquipmentSlot.HEAD, new ItemStack(i == 0 ? Items.IRON_BLOCK : Items.DIAMOND_BLOCK));
			Vec3 p = connection.path.positionAtExtended(-i * CAR_SPACING);
			stand.snapTo(p.x, p.y + Y_OFFSET, p.z, connection.path.yawAt(0), 0f);
			level.addFreshEntity(stand);
			TRAIN_ENTITIES.add(stand.getUUID());
			train.cars.add(stand);
		}
		ACTIVE.add(train);
		return train;
	}

	public static int count() {
		return ACTIVE.size();
	}

	public static void stopAll() {
		for (TestTrain t : ACTIVE) {
			t.remove();
		}
		ACTIVE.clear();
	}

	/** Called every server tick. */
	public static void tick() {
		if (ACTIVE.isEmpty()) {
			return;
		}
		for (TestTrain t : new ArrayList<>(ACTIVE)) {
			if (!t.step()) {
				t.remove();
				ACTIVE.remove(t);
			}
		}
	}

	private void remove() {
		for (ArmorStand c : cars) {
			TRAIN_ENTITIES.remove(c.getUUID());
			c.discard();
		}
		cars.clear();
	}

	/** Moves the train one tick. Returns false if the train should be removed. */
	private boolean step() {
		TrackPath path = connection.path;
		if (path == null || cars.isEmpty() || cars.get(0).isRemoved()) {
			return false;
		}

		if (waitTicks > 0) {
			waitTicks--;
			placeCars(path);
			return true;
		}

		// Brake early enough to roll to a gentle stop right at the end of the curve
		double remaining = dir > 0 ? path.length - s : s;
		double brakingDistance = speed * speed / (2 * ACCEL);
		boolean braking = remaining <= brakingDistance + 0.3;
		double target = braking ? 0.4 : CRUISE;

		if (speed < target) {
			speed = Math.min(target, speed + ACCEL / 20.0);
		} else if (speed > target) {
			speed = Math.max(target, speed - ACCEL / 20.0);
		}

		s += dir * speed / 20.0;
		if ((dir > 0 && s >= path.length) || (dir < 0 && s <= 0)) {
			s = dir > 0 ? path.length : 0;
			speed = 0;
			dir = -dir;
			waitTicks = 60;
		}

		placeCars(path);
		return true;
	}

	private void placeCars(TrackPath path) {
		for (int i = 0; i < cars.size(); i++) {
			// Cars trail behind the front car along the track
			double cs = s - dir * i * CAR_SPACING;
			Vec3 p = path.positionAtExtended(cs);
			float yaw = path.yawAt(cs);
			cars.get(i).snapTo(p.x, p.y + Y_OFFSET, p.z, yaw, 0f);
		}
	}
}
