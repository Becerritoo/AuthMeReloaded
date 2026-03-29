package fr.xephi.authme.listener;

import fr.xephi.authme.service.TeleportationService;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import javax.inject.Inject;
import java.lang.reflect.Method;

public class PlayerListener19Spigot {

    private static boolean isPlayerSpawnLocationEventCalled = false;

    @Inject
    private TeleportationService teleportationService;


    public static boolean isPlayerSpawnLocationEventCalled() {
        return isPlayerSpawnLocationEventCalled;
    }

    /**
     * Handles both AsyncPlayerSpawnLocationEvent and PlayerSpawnLocationEvent through reflection
     * to keep compatibility with multiple server API versions.
     *
     * @param event spawn location event instance
     */
    public void onPlayerSpawn(Object event) {
        isPlayerSpawnLocationEventCalled = true;
        final Player player = invokeNoArg(event, "getPlayer", Player.class);
        if (player == null) {
            return;
        }

        Location customSpawnLocation = teleportationService.prepareOnJoinSpawnLocation(player);
        if (customSpawnLocation != null) {
            invokeOneArg(event, "setSpawnLocation", Location.class, customSpawnLocation);
        }
    }

    private static <T> T invokeNoArg(Object target, String methodName, Class<T> returnType) {
        try {
            Method method = target.getClass().getMethod(methodName);
            Object result = method.invoke(target);
            return returnType.cast(result);
        } catch (ReflectiveOperationException ex) {
            return null;
        }
    }

    private static void invokeOneArg(Object target, String methodName, Class<?> argType, Object argValue) {
        try {
            Method method = target.getClass().getMethod(methodName, argType);
            method.invoke(target, argValue);
        } catch (ReflectiveOperationException ex) {
            // Ignore and let default spawn behavior continue.
        }
    }
}
