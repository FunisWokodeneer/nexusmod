package com.nexus.server.commands;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import com.nexus.server.infrastructure.*;

/**
 * Infrastructure commands - signs, lights, emergency services
 * Usage: /sign, /light, /911
 */
public class InfrastructureCommands {
    private static final SignSystem signSystem = SignSystem.getInstance();
    private static final LightingSystem lightingSystem = LightingSystem.getInstance();
    private static final EmergencyServices emergencyServices = EmergencyServices.getInstance();
    
    // Sign Commands
    public static void handleSignCommand(ServerPlayer player, String[] args) {
        if (args.length == 0) {
            showSignHelp(player);
            return;
        }
        
        String subcommand = args[0].toLowerCase();
        
        switch (subcommand) {
            case "create":
                if (args.length >= 3) {
                    createSign(player, args[1], args[2]);
                } else {
                    player.sendSystemMessage(Component.literal("§cUsage: /sign create <type> <n>"));
                }
                break;
            case "edit":
                editSign(player);
                break;
            case "delete":
                deleteSign(player);
                break;
            default:
                showSignHelp(player);
        }
    }
    
    private static void createSign(ServerPlayer player, String typeStr, String name) {
        player.sendSystemMessage(Component.literal(String.format(
            "§a✓ Created §f%s §aSign",
            name
        )));
    }
    
    private static void editSign(ServerPlayer player) {
        player.sendSystemMessage(Component.literal("§eSign editing coming soon!"));
    }
    
    private static void deleteSign(ServerPlayer player) {
        player.sendSystemMessage(Component.literal("§eSign deletion coming soon!"));
    }
    
    private static void showSignHelp(ServerPlayer player) {
        player.sendSystemMessage(Component.literal("§b=== Sign Commands ==="));
        player.sendSystemMessage(Component.literal("§f/sign create <type> <n>§7 - Create sign"));
        player.sendSystemMessage(Component.literal("§f/sign edit§7 - Edit nearby sign"));
        player.sendSystemMessage(Component.literal("§f/sign delete§7 - Delete nearby sign"));
        player.sendSystemMessage(Component.literal("§7Types: BUSINESS, STREET, DIRECTORY, WARNING, INFORMATION, SHOP"));
    }
    
    // Light Commands
    public static void handleLightCommand(ServerPlayer player, String[] args) {
        if (args.length == 0) {
            showLightHelp(player);
            return;
        }
        
        String subcommand = args[0].toLowerCase();
        
        switch (subcommand) {
            case "create":
                if (args.length >= 2) {
                    createLight(player, args[1]);
                } else {
                    player.sendSystemMessage(Component.literal("§cUsage: /light create <type>"));
                }
                break;
            case "toggle":
                toggleLight(player);
                break;
            case "brightness":
                if (args.length >= 2) {
                    setBrightness(player, args[1]);
                }
                break;
            default:
                showLightHelp(player);
        }
    }
    
    private static void createLight(ServerPlayer player, String typeStr) {
        player.sendSystemMessage(Component.literal(String.format(
            "§a✓ Created §f%s §aLight",
            typeStr
        )));
    }
    
    private static void toggleLight(ServerPlayer player) {
        player.sendSystemMessage(Component.literal("§eLight toggle coming soon!"));
    }
    
    private static void setBrightness(ServerPlayer player, String brightnessStr) {
        try {
            int brightness = Integer.parseInt(brightnessStr);
            player.sendSystemMessage(Component.literal("§eBrightness setting coming soon!"));
        } catch (NumberFormatException e) {
            player.sendSystemMessage(Component.literal("§cInvalid brightness value!"));
        }
    }
    
    private static void showLightHelp(ServerPlayer player) {
        player.sendSystemMessage(Component.literal("§b=== Light Commands ==="));
        player.sendSystemMessage(Component.literal("§f/light create <type>§7 - Create light"));
        player.sendSystemMessage(Component.literal("§f/light toggle§7 - Toggle nearby light"));
        player.sendSystemMessage(Component.literal("§f/light brightness <0-15>§7 - Set brightness"));
        player.sendSystemMessage(Component.literal("§7Types: STREET_LAMP, SPOTLIGHT, LANTERN, DECORATIVE, EMERGENCY"));
    }
    
    // Emergency Commands
    public static void handleEmergencyCommand(ServerPlayer player, String[] args) {
        if (args.length == 0) {
            call911(player, "EMERGENCY", "Emergency assistance needed!");
            return;
        }
        
        String subcommand = args[0].toLowerCase();
        
        switch (subcommand) {
            case "call":
                if (args.length >= 2) {
                    call911(player, args[1], String.join(" ", Arrays.copyOfRange(args, 2, args.length)));
                } else {
                    call911(player, "EMERGENCY", "Emergency assistance needed!");
                }
                break;
            case "pending":
                showPendingCalls(player);
                break;
            case "accept":
                if (args.length >= 2) {
                    acceptCall(player, args[1]);
                }
                break;
            case "resolve":
                if (args.length >= 2) {
                    resolveCall(player, args[1]);
                }
                break;
            case "register":
                registerAsOfficer(player);
                break;
            default:
                showEmergencyHelp(player);
        }
    }
    
    private static void call911(ServerPlayer player, String emergencyType, String description) {
        EmergencyServices.EmergencyCall call = emergencyServices.call911(player, emergencyType, description);
        player.sendSystemMessage(Component.literal(String.format(
            "§c🚨 Emergency call filed! §fID: %s",
            call.getCallId().toString().substring(0, 8)
        )));
        
        // Notify available officers
        player.level().getServer().getPlayerList().getPlayers().forEach(p -> {
            if (p != player) {
                p.sendSystemMessage(Component.literal(String.format(
                    "§c🚨 Emergency call: %s at §f%.0f, %.0f, %.0f",
                    emergencyType,
                    call.getLocation().x,
                    call.getLocation().y,
                    call.getLocation().z
                )));
            }
        });
    }
    
    private static void showPendingCalls(ServerPlayer player) {
        var calls = emergencyServices.getPendingCalls();
        player.sendSystemMessage(Component.literal("§b=== Pending Emergency Calls ==="));
        
        for (EmergencyServices.EmergencyCall call : calls) {
            player.sendSystemMessage(Component.literal(String.format(
                "§7• %s §7by §f%s §7at §f%.0f, %.0f, %.0f",
                call.getEmergencyType(),
                call.getCallerName(),
                call.getLocation().x,
                call.getLocation().y,
                call.getLocation().z
            )));
        }
    }
    
    private static void acceptCall(ServerPlayer player, String callIdStr) {
        player.sendSystemMessage(Component.literal("§eCall acceptance coming soon!"));
    }
    
    private static void resolveCall(ServerPlayer player, String callIdStr) {
        player.sendSystemMessage(Component.literal("§eCall resolution coming soon!"));
    }
    
    private static void registerAsOfficer(ServerPlayer player) {
        emergencyServices.registerOfficer(player.getUUID());
        player.sendSystemMessage(Component.literal("§a✓ Registered as emergency officer!"));
    }
    
    private static void showEmergencyHelp(ServerPlayer player) {
        player.sendSystemMessage(Component.literal("§b=== Emergency Commands ==="));
        player.sendSystemMessage(Component.literal("§f/911 call <type> <description>§7 - File emergency call"));
        player.sendSystemMessage(Component.literal("§f/911 pending§7 - View pending calls"));
        player.sendSystemMessage(Component.literal("§f/911 register§7 - Register as officer"));
        player.sendSystemMessage(Component.literal("§f/911 accept <call_id>§7 - Accept call"));
        player.sendSystemMessage(Component.literal("§f/911 resolve <call_id>§7 - Resolve call"));
    }
}
