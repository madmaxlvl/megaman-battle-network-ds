# BattleNetworkDS 0.2.0-dev — ROM inspection and adapter evidence

Private inspection only; no commercial ROM, DS ROM, extracted commercial tile graphics or screenshots are included in this repository/archive. Graphics used by the BN6 dashboard are decoded locally from the user's loaded GBA ROM. The existing requested launcher icon remains bundled as before.

## Uploaded ROMs

All ten GBA archives contained an 8 MiB GBA ROM; each has header revision 0 and the following North American game code. SHA-256 fingerprints are identification data, not game content.

| Game code | SHA-256 |
|---|---|
| A6BE | `a161aa80e9ee7e07e85bda5d1c93ad3d1415e35aee88380fe117997ebaf6c1c2` |
| B4BE | `63ea187c792f4bfcd077f92c3a509fa09ed422993aee9480c39dfdf6a561c5c1` |
| BRKE | `d4b7aefc3918c9f801c84cfd1322c2cdbb9d13c2e3271b3c3f8f9927480f2633` |
| BR5E | `572e113eeb53bb29cd9ff8acb9db265cfd48c5e509c8d0e6420b58e71e442cf2` |
| AREE | `87bc7257f2f9ed0acc9f4874177e474e3d339d1e23a0b621d2d8edd73c1a09ed` |
| AE2E | `61a8324c5179f0f8f6b0078aaa1237ea7ac0b3c5a8370c5ba8136c513a22cf2d` |
| A3XE | `8c6767788f99dc9e2af0c9d75513b227c7c42d6d452d6165c8e08850af78e273` |
| B4WE | `b04adfca9cae47fc9241e70c88e49b16ee9e75d796ab4ee90940401a6c1d5514` |
| BRBE | `b35f5890f54784c9d90a896dc5ac4831d43acc9f94e8c42816742fcfa6b41a7b` |
| BR6E | `a37c1028adb72082b51e142321fa437967bc54b6f46730a53f6581ad455ad670` |

## Double Team DS

The provided 7z archive was opened with libarchive. The .nds file is 33,554,432 bytes, header title MEGAMANBN5DS, code A5TE, SHA-256 d214778092226e21107282d75d625a8dfc4c3f3a899a35782040968fe7c3dd2d. Its NitroFS file name and allocation tables were parsed: 19 directory records and 4,478 file allocation records. Relevant entries include `data/rom/a/custom.clt`, `custom.pix`, `custom.srn`, `custom_cur.clt`, `custom_cur.pix`, `chip_panel.bin`, `cursor.clt`, `face00.bin`, and `b_data_d.srn` / `b_data_u.srn`. Names and extensions indicate separate palettes, graphics, screen layouts and cursor data; the formats and exact visual compositions are not fully decoded. The DS ROM is a design reference, not a playable target of this GBA emulator.

## BN6 adapters

US Gregar SHA-1 89fe0bac4fd3d2ab1d2ca35e87ef8b1294a84cd6 matches the publicly documented research revision. US Falzar SHA-1 0676ecd4d58a976af3346caebb44b9b6489ad099. Both exact SHA-256 hashes gate the initial adapter. Verified offline in each ROM: eight 9×2 tile maps contain valid tile indices into the original 90-tile, 4bpp menu label block. The dashboard decodes these bitmaps on the device using an original app palette; the live native menus preserve actual game graphics and sounds. No raw ROM tiles are included in the package.

Public technical sources for address research (not copied game code):
- https://github.com/dism-exe/bn6f/blob/master/ewram.s and include/structs/Toolkit.inc, GameState.inc (Falzar layout)
- https://github.com/saschb2b/Mega-Man-Battle-Network-Cyberworld-Endless/blob/main/src/emu/bn6.h and src/emu/bn6_pet.h; docs/rom/pet-and-second-screen.md (Gregar mode, HP, cursor and label table offsets)
- https://github.com/libretro/mgba/tree/7a12d6d4b9acb14c0ae62c9166b6a2f3d08007f6 (libretro memory maps and pinned core)

The native bridge reads mapped EWRAM/IWRAM on the emulator thread. No game RAM writes are used for the menu adapter. Touch shortcuts issue real GBA key pulses only after checking state; native game rules remain authoritative. Both adapters are experimental until gameplay testing confirms mode detection, cursor selection and live HP. Earlier games use manual routing, no speculative addresses. Not yet implemented: independent battle renderer, direct touch selection for every submenu/Custom Screen, independently paginated native long lists, full ROM asset extraction and remaining enhancement systems. All 32 features remain in SCOPE.md.
