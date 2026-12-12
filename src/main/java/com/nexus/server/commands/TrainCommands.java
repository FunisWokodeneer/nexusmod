package com.nexus.server.commands;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import com.nexus.server.trains.*;

/**
 * Train system commands
 * Usage: /train <subcommand> [args]
 */
public class TrainCommands {
    private static final TrainSystem trainSystem = TrainSystem.getInstance();
    
    /**
     * Main train command handler
     */
    public static void handleTrainCommand(ServerPlayer player, String[] args) {
        if (args.length == 0) {
            showHelp(player);
            return;
        }
        
        String subcommand = args[0].toLowerCase();
        String[] subArgs = Arrays.copyOfRange(args, 1, args.length);
        
        switch (subcommand) {
            case "spawn":
                spawnTrain(player, subArgs);
                break;
            case "list":
                listTrains(player);
                break;
            case "info":
                trainInfo(player, subArgs);
                break;
            case "station":
                stationCommand(player, subArgs);
                break;
            case "line":
                lineCommand(player, subArgs);
                break;
            case "track":
                trackCommand(player, subArgs);
                break;
            case "ride":
                rideTrain(player, subArgs);
                break;
            default:
                player.sendSystemMessage(Component.literal("§cUnknown subcommand: " + subcommand));
                showHelp(player);
        }
    }
    
    /**
     * Spawn a train
     * /train spawn <type> [route_name]
     */
    private static void spawnTrain(ServerPlayer player, String[] args) {
        if (args.length < 1) {
            player.sendSystemMessage(Component.literal("§cUsage: /train spawn <metro|passenger|cargo|gov>"));
            return;
        }
        
        TrainType type;
        try {
            type = TrainType.valueOf(args[0].toUpperCase().replace("-", "_"));
        } catch (IllegalArgumentException e) {
            player.sendSystemMessage(Component.literal("§cInvalid train type!"));
            return;
        }
        
        ServerLevel world = (ServerLevel) player.level();
        Train train = trainSystem.createTrain(
            type,
            world,
            player.getX(),
            player.getY(),
            player.getZ()
        );
        
        if (train != null) {
            player.sendSystemMessage(
                Component.literal("§aSpawned " + train.getTrainType().getDisplayName() + 
                           " at your location! UUID: §f" + train.getUUID()));
        } else {
            player.sendSystemMessage(Component.literal("§cFailed to spawn train"));
        }
    }
    
    /**
     * List all active trains
     * /train list
     */
    private static void listTrains(ServerPlayer player) {
        Collection<Train> trains = trainSystem.getActiveTroys();
        
        if (trains.isEmpty()) {
            player.sendSystemMessage(Component.literal("§eNo active trains"));
            return;
        }
        
        player.sendSystemMessage(Component.literal("§b=== Active Trains ==="));
        for (Train train : trains) {
            String info = String.format(
                "§f%s §7(Speed: §f%.1f§7/§f%.1f m/s)",
                train.getTrainType().getDisplayName(),
                train.getCurrentSpeed(),
                train.getMaxSpeed()
            );
            player.sendSystemMessage(Component.literal(info));
        }
    }
    
    /**
     * Get train info
     * /train info <uuid>
     */
    private static void trainInfo(ServerPlayer player, String[] args) {
        if (args.length < 1) {
            player.sendSystemMessage(Component.literal("§cUsage: /train info <uuid>"));
            return;
        }
        
        try {
            UUID uuid = UUID.fromString(args[0]);
            Train train = trainSystem.getTrain(uuid);
            
            if (train == null) {
                player.sendSystemMessage(Component.literal("§cTrain not found!"));
                return;
            }
            
            player.sendSystemMessage(Component.literal("§b=== Train Info ==="));
            player.sendSystemMessage(Component.literal("§7Type: §f" + train.getTrainType().getDisplayName()));
            player.sendSystemMessage(Component.literal("§7Speed: §f" + (int)train.getCurrentSpeed() + 
                                           "§7/§f" + (int)train.getMaxSpeed() + " m/s"));
            player.sendSystemMessage(Component.literal("§7Weight: §f" + (int)train.getWeight() + " kg"));
            player.sendSystemMessage(Component.literal("§7Status: §f" + (train.isMoving() ? "Moving" : "Stopped")));
            player.sendSystemMessage(Component.literal("§7Cars: §f" + train.getCars().size()));
        } catch (IllegalArgumentException e) {
            player.sendSystemMessage(Component.literal("§cInvalid UUID format!"));
        }
    }
    
    /**
     * Station management
     * /train station <create|list|info> [args]
     */
    private static void stationCommand(ServerPlayer player, String[] args) {
        if (args.length == 0) {
            player.sendSystemMessage(Component.literal("§cUsage: /train station <create|list|info>"));
            return;
        }
        
        String subcommand = args[0].toLowerCase();
        
        switch (subcommand) {
            case "create":
                if (args.length < 3) {
                    player.sendSystemMessage(Component.literal("§cUsage: /train station create <n> <public|private>"));
                    return;
                }
                
                String stationType = args[2].toLowerCase();
                if (stationType.equals("public")) {
                    PublicStation station = new PublicStation(args[1], player.getX(), player.getY(), player.getZ());
                    player.sendSystemMessage(Component.literal("§aCreated public station: §f" + args[1]));
                } else if (stationType.equals("private")) {
                    PrivateStation station = new PrivateStation(args[1], player.getX(), player.getY(), player.getZ(), player);
                    player.sendSystemMessage(Component.literal("§aCreated private station: §f" + args[1]));
                } else {
                    player.sendSystemMessage(Component.literal("§cStation type must be 'public' or 'private'"));
                }
                break;
            default:
                player.sendSystemMessage(Component.literal("§cUnknown station subcommand!"));
        }
    }
    
    /**
     * Train line management
     * /train line <create|list|info> [args]
     */
    private static void lineCommand(ServerPlayer player, String[] args) {
        if (args.length == 0) {
            player.sendSystemMessage(Component.literal("§cUsage: /train line <create|list>"));
            return;
        }
        
        String subcommand = args[0].toLowerCase();
        
        if (subcommand.equals("list")) {
            Collection<TrainLine> lines = trainSystem.getAllTrainLines();
            player.sendSystemMessage(Component.literal("§b=== Train Lines ==="));
            for (TrainLine line : lines) {
                player.sendSystemMessage(Component.literal("§f" + line.toString()));
            }
        } else {
            player.sendSystemMessage(Component.literal("§cUnknown line subcommand!"));
        }
    }
    
    /**
     * Track management
     * /train track <create|list> [args]
     */
    private static void trackCommand(ServerPlayer player, String[] args) {
        player.sendSystemMessage(Component.literal("§eTrack system coming soon!"));
    }
    
    /**
     * Ride a train (for testing)
     * /train ride <uuid>
     */
    private static void rideTrain(ServerPlayer player, String[] args) {
        if (args.length < 1) {
            player.sendSystemMessage(Component.literal("§cUsage: /train ride <uuid>"));
            return;
        }
        
        try {
            UUID uuid = UUID.fromString(args[0]);
            Train train = trainSystem.getTrain(uuid);
            
            if (train == null) {
                player.sendSystemMessage(Component.literal("§cTrain not found!"));
                return;
            }
            
            if (train instanceof PassengerTrain) {
                trainSystem.boardTrain(player, train);
            } else {
                player.sendSystemMessage(Component.literal("§cCannot board cargo trains!"));
            }
        } catch (IllegalArgumentException e) {
            player.sendSystemMessage(Component.literal("§cInvalid UUID format!"));
        }
    }
    
    /**
     * Show help
     */
    private static void showHelp(ServerPlayer player) {
        player.sendSystemMessage(Component.literal("§b=== Train System Commands ==="));
        player.sendSystemMessage(Component.literal("§f/train spawn <type>§7 - Spawn a train"));
        player.sendSystemMessage(Component.literal("§f/train list§7 - List all trains"));
        player.sendSystemMessage(Component.literal("§f/train info <uuid>§7 - Get train info"));
        player.sendSystemMessage(Component.literal("§f/train station <create|list>§7 - Manage stations"));
        player.sendSystemMessage(Component.literal("§f/train line <create|list>§7 - Manage routes"));
        player.sendSystemMessage(Component.literal("§f/train ride <uuid>§7 - Board a train"));
    }
}
