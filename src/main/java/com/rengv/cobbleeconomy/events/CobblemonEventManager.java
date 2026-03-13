package com.rengv.cobbleeconomy.events;

import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.battles.actor.PlayerBattleActor;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.rengv.cobbleeconomy.CobbleEconomy;
import com.rengv.cobbleeconomy.Utils;
import com.rengv.cobbleeconomy.utils.PlayerUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static com.rengv.cobbleeconomy.CobbleEconomy.getEconomy;

public class CobblemonEventManager {
    private final CobbleEconomy plugin;

    public CobblemonEventManager(CobbleEconomy plugin) {
        this.plugin = plugin;
    }

    public void registerBattleEvents() {
        CobblemonEvents.BATTLE_VICTORY.subscribe(event -> {
            Bukkit.getScheduler().runTask(plugin, () -> {
                event.getWinners().forEach(battleActor -> {
                    if (battleActor instanceof PlayerBattleActor playerActor) {
                        try {
                            Object serverPlayer = PlayerUtil.getEntityFromActor(playerActor);
                            Player bukkitPlayer = PlayerUtil.toBukkitPlayer(serverPlayer);
                            if(bukkitPlayer != null) {
                                event.getLosers().forEach(losserActor -> {
                                    try {
                                        List<BattlePokemon> pokeTeam = losserActor.getPokemonList();
                                        AtomicInteger sumLevels = new AtomicInteger();
                                        pokeTeam.forEach(p -> sumLevels.addAndGet(p.getEffectedPokemon().getLevel()));

                                        double multiplier;

                                        if(losserActor instanceof PlayerBattleActor losserPlayerActor) {
                                            Object serverLoserPlayer = PlayerUtil.getEntityFromActor(losserPlayerActor);
                                            Player bukkitLoserPlayer = PlayerUtil.toBukkitPlayer(serverLoserPlayer);

                                            String pvpMessage = plugin.getConfig().getString("Config.PVPMessage");

                                            if(!pvpMessage.isEmpty()){
                                                pvpMessage = pvpMessage.replace("{winner}", bukkitPlayer.getDisplayName()).replace("{loser}", bukkitLoserPlayer.getDisplayName());

                                                Bukkit.broadcastMessage(Utils.format(pvpMessage));
                                            }

                                            multiplier = plugin.getConfig().getDouble("Config.Battle.Player");
                                        } else {
                                            multiplier = plugin.getConfig().getDouble("Config.Battle.Multiplier");
                                        }

                                        double reward = ((float) sumLevels.get() / pokeTeam.size()) * multiplier;

                                        getEconomy().depositPlayer(bukkitPlayer, reward);
                                        bukkitPlayer.sendMessage(Utils.format("&a+" + reward + " PokeDolares"));
                                    } catch (Exception e){
                                        throw new RuntimeException(e);
                                    }
                                });
                            }
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    }
                });
            });
        });

        plugin.getLogger().info("Cobblemon battle events successfully registered");
    }

    public void registerCaptureEvents() {
        CobblemonEvents.POKEMON_CAPTURED.subscribe(event -> {
            try {
                Pokemon pokemon = event.getPokemon();
                Method method = event.getClass().getMethod("getPlayer");

                Bukkit.getScheduler().runTask(plugin, () -> {
                    try {
                        Player bukkitPlayer = PlayerUtil.toBukkitPlayer(method.invoke(event));
                        double multiplier;

                        if(pokemon.isLegendary()){
                            multiplier = plugin.getConfig().getDouble("Config.Capture.Legendary");
                        } else if(pokemon.getShiny()) {
                            multiplier = plugin.getConfig().getDouble("Config.Capture.Shiny");
                        } else {
                            multiplier = plugin.getConfig().getDouble("Config.Capture.Multiplier");
                        }

                        double reward = (float) pokemon.getLevel() * multiplier;

                        getEconomy().depositPlayer(bukkitPlayer, reward);
                        bukkitPlayer.sendMessage(Utils.format("&a+" + " PokeDolares"));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            } catch (NoSuchMethodException e) {
                throw new RuntimeException(e);
            }
        });

        plugin.getLogger().info("Cobblemon capture events successfully registered");
    }
}
