# BOTTCLIENTV5 Patch Bundle

Drop these files into your `BOTT CLIENT` repository root and wire the two hooks below:

## Included Files
- `src/main/java/com/bottmc/client/payment/PaymentAlerts.java` — toggleable payment alert parser, session tracker, sound/particle FX, HUD banner, and `MOD_USERS` registry for the Bot badge.
- `src/main/java/com/bottmc/client/mixin/NametagMixin.java` — appends `🤖` next to a player's nametag when `PaymentAlerts.hasMod(uuid)` returns `true`.
- `src/main/resources/bott.mixins.json` — registers `NametagMixin` alongside your existing mixins.
- `MENU_TOGGLE_SNIPPET.txt` — button code to paste into `Menu.java`.

## Manual Hooks
1. **Chat listener (`Bott.java` or chat mixin):** Call `PaymentAlerts.onChatMessage(message.getString());` on incoming chat/system messages.
2. **HUD render:** Call `PaymentAlerts.renderHud(graphics, width);` during your HUD render pass.
3. **Menu (`Menu.java`):** Add the button from `MENU_TOGGLE_SNIPPET.txt`.
