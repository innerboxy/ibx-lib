package ibx.lib;

import com.mojang.logging.LogUtils;
import ibx.lib.api.ShieldApi;
import ibx.lib.command.ManaCommand;
import ibx.lib.command.SpellCommand;
import ibx.lib.command.SummonCommand;
import ibx.lib.compat.CuriosCompat;
import ibx.lib.compat.DummmmmmyCompat;
import ibx.lib.compat.GeckoLibCompat;
import ibx.lib.compat.curios.CurioTriggerHandler;
import ibx.lib.compat.dummmmmmy.DummyEquipment;
import ibx.lib.compat.geckolib.GeoArmorProxyItem;
import ibx.lib.config.Config;
import ibx.lib.config.StartupConfig;
import ibx.lib.event.DamageHandler;
import ibx.lib.event.HealHandler;
import ibx.lib.event.ManaHandler;
import ibx.lib.event.MountHandler;
import ibx.lib.fx.CustomFire;
import ibx.lib.gearset.GearSetHandler;
import ibx.lib.item.component.ItemStages;
import ibx.lib.item.component.ItemStateAttributes;
import ibx.lib.item.vanilla.VanillaRangedWeapons;
import ibx.lib.item.vanilla.VanillaSpawnEggs;
import ibx.lib.item.vanilla.VanillaStackSizes;
import ibx.lib.network.LibNetwork;
import ibx.lib.registry.AttachmentRegistry;
import ibx.lib.registry.AttributeRegistry;
import ibx.lib.registry.DataComponentRegistry;
import ibx.lib.registry.SoundRegistry;
import ibx.lib.registry.SpellRegistry;
import ibx.lib.spell.PlayerSpells;
import ibx.lib.spell.SpellCasting;
import ibx.lib.spell.SpellItemUse;
import ibx.lib.spell.SpellRegistries;
import ibx.lib.summon.SummonHandler;
import ibx.lib.target.TargetHandler;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(IbxLib.MODID)
public class IbxLib {
    public static final String MODID = "ibx_lib";
    public static final Logger LOGGER = LogUtils.getLogger();

    public IbxLib(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.SERVER, Config.SPEC);
        // 启动配置注册即加载，下面的默认组件事件要读它，必须先注册。
        modContainer.registerConfig(ModConfig.Type.STARTUP, StartupConfig.SPEC);

        // MOD 总线：注册表、属性挂载、网络包。
        AttributeRegistry.register(modEventBus);
        AttachmentRegistry.register(modEventBus);
        DataComponentRegistry.register(modEventBus);
        SpellRegistries.register(modEventBus);
        SpellRegistry.register(modEventBus);
        SoundRegistry.register(modEventBus);
        LibNetwork.register(modEventBus);
        modEventBus.addListener(VanillaRangedWeapons::onModifyDefaultComponents);
        modEventBus.addListener(VanillaStackSizes::onModifyDefaultComponents);
        modEventBus.addListener(VanillaSpawnEggs::onBuildCreativeModeTabContents);
        // 给已有盔甲换 3D 模型用的占位物品（GeckoLib 要一个 GeoItem 挂动画状态）：GeckoLib 是可选依赖，装了才注册
        if (GeckoLibCompat.isLoaded()) {
            GeoArmorProxyItem.register(modEventBus);
        }

        // GAME 总线：统一的伤害、治疗、法力与施法结算，坐骑属性同步，召唤物框架，以及法力、法术、召唤物指令。
        DamageHandler.register();
        HealHandler.register();
        ManaHandler.register();
        MountHandler.register();
        SpellCasting.register();
        PlayerSpells.register();
        SpellItemUse.register();
        TargetHandler.register();
        CustomFire.register();
        ShieldApi.register();
        ItemStages.register();
        ItemStateAttributes.register();
        SummonHandler.register();
        // 饰品的触发钩子（CurioTriggers）：Curios 是可选依赖，装了才注册
        if (CuriosCompat.isLoaded()) {
            CurioTriggerHandler.register();
        }
        // 试验假人（装了才有）：拿装备右键不再直接穿上，空手右键打开装备界面
        if (DummmmmmyCompat.isLoaded()) {
            DummyEquipment.register(modEventBus);
        }
        // 套装：件数统计、效果挂摘和触发钩子。排在饰品钩子后面注册：同一时机先调饰品的、再调套装的
        GearSetHandler.register();
        ManaCommand.register();
        SpellCommand.register();
        SummonCommand.register();
        LOGGER.info("{} loaded", MODID);
    }
}
