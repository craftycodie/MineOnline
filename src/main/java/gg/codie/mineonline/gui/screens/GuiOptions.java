package gg.codie.mineonline.gui.screens;

import gg.codie.minecraft.client.options.EMinecraftGUIScale;
import gg.codie.mineonline.Session;
import gg.codie.mineonline.Settings;
import gg.codie.mineonline.client.LegacyGameManager;
import gg.codie.mineonline.discord.DiscordRPCHandler;
import gg.codie.mineonline.gui.MenuManager;
import gg.codie.mineonline.gui.components.GuiButton;
import gg.codie.mineonline.gui.components.GuiSlider;
import gg.codie.mineonline.gui.components.GuiSmallButton;
import gg.codie.mineonline.gui.rendering.Font;
import gg.codie.mineonline.patches.lwjgl.Supersampling;

public class GuiOptions extends AbstractGuiScreen
{

    public GuiOptions(AbstractGuiScreen guiscreen)
    {
        screenName = "Options";
        parent = guiscreen;
        initGui();
    }

    String getFOVLabel(int fov) {
        String fovLabel = "" + fov;

        switch(fov) {
            case 70:
                fovLabel = "Normal";
                break;
            case 110:
                fovLabel = "Quake Pro";
                break;
        }

        return "FOV: " + fovLabel;
    }

    public void initGui()
    {
        AbstractGuiScreen thisScreen = this;

        controlList.add(new GuiButton(200, getWidth() / 2 - 100, getHeight() / 6 + 168, "Done", new GuiButton.GuiButtonListener() {
            @Override
            public void OnButtonPress() {
                Settings.singleton.saveSettings();
                if (LegacyGameManager.isInGame())
                    LegacyGameManager.setGUIScreen(parent);
                else
                    MenuManager.setMenuScreen(parent);
            }
        }));
        controlList.add(new GuiButton(100, getWidth() / 2 - 100, getHeight() / 6 + 120 + 12, "Controls", new GuiButton.GuiButtonListener() {
            @Override
            public void OnButtonPress() {
                if (LegacyGameManager.isInGame())
                    LegacyGameManager.setGUIScreen(new GuiControls(thisScreen));
                else
                    MenuManager.setMenuScreen(new GuiControls(thisScreen));
            }
        }));

        controlList.add(new GuiSlider(0, getWidth() / 2 - 155, getHeight() / 6, getFOVLabel((int)Settings.singleton.getFOV()), (Settings.singleton.getFOV() - 40) / 70, new GuiSlider.SliderListener() {
            @Override
            public String onValueChange(float sliderValue) {
                int fov = (int)(sliderValue * 70) + 40;
                if (LegacyGameManager.isInGame()) {
                    LegacyGameManager.setFOV(fov);
                } else {
                    Settings.singleton.setFOV(fov);
                }

                return getFOVLabel(fov);
            }
        }));

        if (LegacyGameManager.isInGame())
            ((GuiButton)controlList.get(2)).enabled = LegacyGameManager.getVersion() == null || LegacyGameManager.getVersion().useFOVPatch;

        controlList.add(new GuiSmallButton(0, getWidth() / 2 + 5, getHeight() / 6, "GUI Scale: " + Settings.singleton.getGUIScale().getName().toUpperCase(), new GuiButton.GuiButtonListener() {
            @Override
            public void OnButtonPress() {
                EMinecraftGUIScale newGuiScale;
                if (Settings.singleton.getGUIScale().getIntValue() + 1 == EMinecraftGUIScale.values().length) {
                    newGuiScale = EMinecraftGUIScale.values()[0];
                } else {
                    newGuiScale = EMinecraftGUIScale.values()[Settings.singleton.getGUIScale().getIntValue() + 1];
                }

                if (LegacyGameManager.isInGame()) {
                    LegacyGameManager.setGUIScale(newGuiScale);
//                    new GUIScale(getWidth(), getHeight());
//                    LegacyGameManager.setGUIScreen(new GuiIngameOptions(parent));
                } else {
                    Settings.singleton.setGUIScale(newGuiScale);
                }

                ((GuiSmallButton)controlList.get(3)).displayString = "GUI Scale: " + Settings.singleton.getGUIScale().getName().toUpperCase();
            }
        }));

        if (LegacyGameManager.isInGame())
            ((GuiButton)controlList.get(3)).enabled = LegacyGameManager.getVersion() != null && (LegacyGameManager.getVersion().scaledResolutionClass != null || LegacyGameManager.getVersion().guiScreenClass != null);


        controlList.add(new GuiSmallButton(0, getWidth() / 2 - 155, getHeight() / 6 + 24, "Hide Version Number: " + (Settings.singleton.getHideVersionString() ? "YES" : "NO"), new GuiButton.GuiButtonListener() {
            @Override
            public void OnButtonPress() {
                if (LegacyGameManager.isInGame()) {
                    LegacyGameManager.setHideVersionString(!Settings.singleton.getHideVersionString());
                } else {
                    Settings.singleton.setHideVersionString(!Settings.singleton.getHideVersionString());
                }

                ((GuiSmallButton) controlList.get(4)).displayString = "Hide Version Number: " + (Settings.singleton.getHideVersionString() ? "YES" : "NO");
            }
        }));

        if (LegacyGameManager.isInGame())
            ((GuiButton)controlList.get(4)).enabled = LegacyGameManager.getVersion() != null && LegacyGameManager.getVersion().ingameVersionString != null && LegacyGameManager.getVersion().fontClass != null;

//        controlList.add(new GuiSmallButton(0, getWidth() / 2 + 5, getHeight() / 6 + 24, "Main Hand: " + Settings.singleton.getMainHand().name(), new GuiButton.GuiButtonListener() {
//            @Override
//            public void OnButtonPress() {
//                EMinecraftMainHand newMainHand;
//                if (Settings.singleton.getMainHand().ordinal() + 1 == EMinecraftMainHand.values().length) {
//                    newMainHand = EMinecraftMainHand.values()[0];
//                } else {
//                    newMainHand = EMinecraftMainHand.values()[Settings.singleton.getMainHand().ordinal() + 1];
//                }
//
//                if (LegacyGameManager.isInGame()) {
//                    LegacyGameManager.setMainHand(newMainHand);
//                } else {
//                    Settings.singleton.setMainHand(newMainHand);
//                }
//
//                ((GuiSmallButton) controlList.get(5)).displayString = "Main Hand: " + Settings.singleton.getMainHand().name();
//            }
//        }));

        controlList.add(new GuiButton(101, getWidth() / 2 - 100, getHeight() / 6 + 96 + 12, "About", new GuiButton.GuiButtonListener() {
            @Override
            public void OnButtonPress() {
                if (LegacyGameManager.isInGame())
                    LegacyGameManager.setGUIScreen(new GuiAbout(thisScreen));
                else
                    MenuManager.setMenuScreen(new GuiAbout(thisScreen));
            }
        }));

        if (!LegacyGameManager.isInGame()) {
            controlList.add(new GuiSmallButton(0, getWidth() / 2 + 5, getHeight() / 6 + 24, "Fullscreen: " + (Settings.singleton.getFullscreen() ? "ON" : "OFF"), new GuiButton.GuiButtonListener() {
                @Override
                public void OnButtonPress() {
                    Settings.singleton.setFullscreen(!Settings.singleton.getFullscreen());
                    ((GuiSmallButton) controlList.get(6)).displayString = "Fullscreen: " + (Settings.singleton.getFullscreen() ? "ON" : "OFF");
                }
            }));

            controlList.add(new GuiSmallButton(0, getWidth() / 2 - 155, getHeight() / 6 + 48, "Logout", new GuiButton.GuiButtonListener() {
                @Override
                public void OnButtonPress() {
                    MenuManager.setMenuScreen(new GuiLogin(false));
                    Session.session.logout();
                }
            }));
        }

        discordRichPresenceButton = new GuiSmallButton(0, getWidth() / 2 + 5, getDiscordRichPresenceButtonY(), getDiscordRichPresenceLabel(), new GuiButton.GuiButtonListener() {
            @Override
            public void OnButtonPress() {
                Settings.singleton.setDiscordRichPresence(Settings.singleton.getDiscordRichPresence().next());
                DiscordRPCHandler.settingsChanged();
                discordRichPresenceButton.displayString = getDiscordRichPresenceLabel();
            }
        });
        controlList.add(discordRichPresenceButton);

        supersamplingButton = new GuiSmallButton(0, getWidth() / 2 - 155, getSupersamplingButtonY(), getSupersamplingLabel(), new GuiButton.GuiButtonListener() {
            @Override
            public void OnButtonPress() {
                Settings.singleton.setSupersampling(!Settings.singleton.getSupersampling());
                // In game, Supersampling.bind() applies this at the end of the current frame.
                Supersampling.userEnabled = Settings.singleton.getSupersampling();
                supersamplingButton.displayString = getSupersamplingLabel();
            }
        });
        // In game, grey it out when the GPU or this version can't supersample.
        if (LegacyGameManager.isInGame())
            supersamplingButton.enabled = Supersampling.isSupported();
        controlList.add(supersamplingButton);
    }

    private static String getSupersamplingLabel() {
        return "Anti-aliasing: " + (Settings.singleton.getSupersampling() ? "ON" : "OFF");
    }

    // In-game, the row beside Rich Presence is free. In the menu, use the row below Logout.
    private int getSupersamplingButtonY() {
        return getHeight() / 6 + (LegacyGameManager.isInGame() ? 48 : 72);
    }

    private static String getDiscordRichPresenceLabel() {
        return "Rich Presence: " + Settings.singleton.getDiscordRichPresence().name();
    }

    // In-game there's no Fullscreen button, so take its place beside "Hide Version Number".
    // In the menu, sit beside Logout.
    private int getDiscordRichPresenceButtonY() {
        return getHeight() / 6 + (LegacyGameManager.isInGame() ? 24 : 48);
    }

    public void resize() {
        controlList.get(0).resize(getWidth() / 2 - 100, getHeight() / 6 + 168);
        controlList.get(1).resize(getWidth() / 2 - 100, getHeight() / 6 + 120 + 12);
        controlList.get(2).resize(getWidth() / 2 - 155, getHeight() / 6);
        controlList.get(3).resize(getWidth() / 2 + 5, getHeight() / 6);
        controlList.get(4).resize(getWidth() / 2 - 155, getHeight() / 6 + 24);
//        controlList.get(5).resize(getWidth() / 2 + 5, getHeight() / 6 + 24);
        controlList.get(5).resize(getWidth() / 2 - 100, getHeight() / 6 + 96 + 12);

        if (!LegacyGameManager.isInGame()) {
            controlList.get(6).resize(getWidth() / 2 + 5, getHeight() / 6 + 24);
            controlList.get(7).resize(getWidth() / 2 - 155, getHeight() / 6 + 48);
        }

        discordRichPresenceButton.resize(getWidth() / 2 + 5, getDiscordRichPresenceButtonY());
        supersamplingButton.resize(getWidth() / 2 - 155, getSupersamplingButtonY());
    }

    @Override
    public void drawScreen(int mouseX, int mouseY)
    {
        resize();

        drawDefaultBackground();
        Font.minecraftFont.drawCenteredStringWithShadow(screenName, getWidth() / 2, 20, 0xffffff);
        super.drawScreen(mouseX, mouseY);
    }

    private AbstractGuiScreen parent;
    private String screenName;
    private GuiSmallButton discordRichPresenceButton;
    private GuiSmallButton supersamplingButton;
}
