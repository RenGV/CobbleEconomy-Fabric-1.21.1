package com.rengv.cobbleeconomy.utils;

import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.battles.actor.PlayerBattleActor;
import org.bukkit.entity.Player;

import java.lang.reflect.Method;

public class PlayerUtil {
    private static Method getHandleMethod;
    private static Method getBukkitEntityMethod;
    private static boolean initialized = false;
    private static String errorMessage = null;

    static {
        try {
            initializeMethods();
            initialized = true;
        } catch (Exception e) {
            errorMessage = "Error initializing PlayerUtil: " + e.getMessage();
            e.printStackTrace();
        }
    }

    private static void initializeMethods() throws Exception {
        Class<?> craftPlayerClass = getCraftBukkitClass("entity.CraftPlayer");
        getHandleMethod = craftPlayerClass.getMethod("getHandle");

        Class<?> serverPlayerClass = findServerPlayerClass();
        getBukkitEntityMethod = serverPlayerClass.getMethod("getBukkitEntity");
    }

    private static String getServerVersion() {
        String packageName = org.bukkit.Bukkit.getServer().getClass().getPackage().getName();
        String version = packageName.substring(packageName.lastIndexOf('.') + 1);

        if (!version.startsWith("v")) {
            return "";
        }

        return version;
    }

    private static Class<?> getCraftBukkitClass(String className) throws ClassNotFoundException {
        String version = getServerVersion();
        String fullPath = "org.bukkit.craftbukkit." + version + "." + className;

        try {
            return Class.forName(fullPath);
        } catch (ClassNotFoundException e) {
            fullPath = "org.bukkit.craftbukkit." + className;
            return Class.forName(fullPath);
        }
    }

    private static Class<?> findServerPlayerClass() throws ClassNotFoundException {
        String[] possiblePaths = {
                "net.minecraft.server.level.ServerPlayer",
                "net.minecraft.server.level.EntityPlayer",
                "net.minecraft.world.entity.player.EntityPlayer",
                "net.minecraft.server.EntityPlayer"
        };

        ClassNotFoundException lastException = null;

        for (String path : possiblePaths) {
            try {
                return Class.forName(path);
            } catch (ClassNotFoundException e) {
                lastException = e;
            }
        }

        throw lastException;
    }

    public static Player toBukkitPlayer(Object serverPlayer) {
        if (!initialized) {
            throw new RuntimeException("PlayerUtil no se inicializó correctamente: " + errorMessage);
        }

        try {
            return (Player) getBukkitEntityMethod.invoke(serverPlayer);
        } catch (Exception e) {
            throw new RuntimeException("No se pudo convertir ServerPlayer a Player: " + e.getMessage(), e);
        }
    }

    public static Object getEntityFromActor(PlayerBattleActor actor) throws Exception {
        java.lang.reflect.Method getEntityMethod =
                PlayerBattleActor.class.getMethod("getEntity");
        return getEntityMethod.invoke(actor);
    }

    public static Object getEntityFromActor(BattleActor actor) throws Exception {
        java.lang.reflect.Method getEntityMethod =
                BattleActor.class.getMethod("getEntity");
        return getEntityMethod.invoke(actor);
    }
}
