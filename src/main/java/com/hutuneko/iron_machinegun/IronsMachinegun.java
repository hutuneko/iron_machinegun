package com.hutuneko.iron_machinegun;

import net.minecraft.client.gui.screens.MenuScreens;
import com.hutuneko.iron_machinegun.gui.ScrollstockScreen;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
@Mod(IronsMachinegun.MODID)
public class IronsMachinegun {
    public static final String MODID = "iron_machinegun";

    public IronsMachinegun() {
        // 1) モッド専用イベントバスを取得
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        // 2) DeferredRegister（アイテム／メニュー）の登録
        ModItems.register(modBus);
        ModMenus.register(modBus);

        // 3) セットアップ用リスナーを登録
        modBus.addListener(this::onCommonSetup);
        modBus.addListener(this::onClientSetup);

        // 4) （必要なら）グローバルイベントリスナーを登録
        // MinecraftForge.EVENT_BUS.register(new CommonEventHandler());
    }

    /** サーバー・共通セットアップ時に走る処理 */
    private void onCommonSetup(final FMLCommonSetupEvent event) {
        // ネットワークチャンネル初期化や
        // カスタムタブ登録など共通処理をここに書く
    }

    /** クライアントセットアップ時に走る処理 */
    private void onClientSetup(final FMLClientSetupEvent event) {
        // MenuType と Screen の紐付け
        MenuScreens.register(
                ModMenus.SCROLLSTOCK_MENU.get(),
                ScrollstockScreen::new
        );
    }
}
