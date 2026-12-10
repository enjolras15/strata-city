# Strata City 1.3.0-alpha.3

A world-generation mod for Minecraft Java Edition 1.20.1 using Fabric. Nine layers of hollow foundations rise above a coastline and enormous supporting columns. Look through broken floor edges into rooms, walk inside large pipes, and climb through breaches to reach their upper surfaces. The world seed changes coastlines, district outlines, damage, and equipment placement.

## Create a new city

1. Set up a Fabric profile for Minecraft Java Edition **1.20.1**. Development used Fabric Loader **0.16.14**. [Official Fabric installer](https://fabricmc.net/use/installer/)
2. Download the JAR and place it in the `mods` folder of that profile's game directory. If you use an earlier version, replace its Strata City JAR with the new one. [Download Strata City 1.3.0-alpha.3](dist/strata-city-1.3.0-alpha.3.jar?raw=1)
3. Launch Fabric and choose **Singleplayer → Create New World → World → World Type → Strata City / Tower Districts** (**階層都市・連絡塔と旧市街**). Seed **271828** is the example walk below.

Saved cities keep their original generator, including their unexplored chunks. Create a fresh Tower Districts world for the continental plates, vehicle ramps and lifts. The new equipment also works in existing worlds.

## Walk from the snowfield to the transfer tower

The walk starts on the eighth plate, near **(0, 1233, 214)**. Face north, toward decreasing Z. Cross the open apron and follow the avenue through the apartment district to the transfer tower. The supply chest at **(5, 1233, 8)** contains a two-seat Kettenkrad, a Type 38 infantry rifle, twelve cartridges and six field rations. Enable structure generation for the supply chest.

Each plate extends continuously east–west through successive tower districts. From north to south a plate spans about **13,000 blocks at the bottom** and **5,960 at the top**. Weathering shifts the edges. Along the southern approach to each tower, stepped openings admit daylight and snow to lower streets. Housing clusters around the towers. Open decks and industrial works lie farther out. In natural weather, clear spells last 45–105 seconds and precipitation lasts 5½–9 minutes at normal tick speed. Terrain fog appears in falling snow outdoors. On clear days you can see to your render distance.

### Ride to the ninth plate

- **By road** — Use the Kettenkrad item on a clear floor, then use the vehicle to board. Drive with forward and back, and steer by looking in the direction of travel. The first rider drives and the second occupies the rear bench. From the south avenue at **(0, 1233, 22)** turn west onto the ramp. At **(−16, 1233, 22)** turn north. Five turns take you to the ninth street at **Y=1393**. Sneak to dismount. Sneak and use an empty vehicle to pack it up.
- **By lift** — Enter the south door on foot. The two marked controls flank the shaft. Use the up or down arrow to board the moving cage. Each stop opens onto a street or the interior of a foundation. From the eighth street, two upward trips reach the ninth street via its interior landing at **Y=1369**.
- **Supplies** — Use the rifle with cartridges in your inventory. Eating a field ration restores six hunger points. The vehicle and supplies have crafting recipes and appear in their corresponding creative tabs.

Use `/locate structure stratacity:transfer_tower` to find a transfer tower or `/locate structure stratacity:drawer_wall` to find a suitable seventh-layer freight court. The tower's south galleries reach the inside of each plate. On a dedicated server the new level type is `stratacity:tower_districts`.

## Shuumatsu script

Open **Options → Language** and select the row with **（終末文字）** after its name. The seven signs spell **しゅうまつもじ**. Vanilla menus, item and block names, and Strata City labels use Japanese readings. For example, an iron pickaxe reads **てつのつるはし** and bread reads **ぱん**. Small kana use smaller glyphs, and voiced and semi-voiced kana carry separate marks. Long item names use short forms that keep the material and variant distinguishable. Creative inventory search accepts hiragana and katakana. You can switch languages from the same menu in any world.

## Walk the drawer court prototype

Create a **new** world with seed **271828** and choose one of these world types. Each adds a single trial district to the seventh layer at the origin. All other districts use the nine-layer city generator.

| World type | Drawer walls | Old loading deck |
| --- | --- | --- |
| Drawer Court / Fracture | Present on suitable sites | Broken |
| Drawer Court / Intact deck | Present on suitable sites | Intact |
| Loading Court / Fracture | Ordinary loading floor | Broken |

Leave the central ladder at the seventh interior landing (floor Y=1048). Take the south exit and walk east along the gallery to **X=8, Z=20**. Turn south through the opening. At **Z=26** turn east onto the old loading floor. For a quick start facing the opening, use `/tp @s 8.5 1049 20.5 0 0` in a world with commands enabled. Walk east, looking for the old route across the break and the point where the lower drain first comes into view. Continue into the eastern works. The drawer panels face north. Use a panel at arm height from the aisle to try opening it.

Create separate worlds with the same seed to compare the routes. Seeds **314159** and **161803** vary the approach to a suitable court. Seed **3** tests a narrow site where even the drawer world type falls back to the ordinary district. For a dedicated server, the corresponding level types are `stratacity:drawer_court`, `stratacity:drawer_court_intact`, and `stratacity:drawer_court_plain`.

## Reach each layer in the original Strata City preset

The tower at the origin is at **X=0, Z=0**. You may start on its roof. If so, descend the central ladder to reach the lower layers. From the coastline, approach the entrance on the tower's south side, toward increasing Z. The central ladder runs from ground level to the roof, with two exits per layer, one inside the foundation and one on its upper surface. Towers repeat every 256 blocks along both X and Z.

The Y values below identify the **floor blocks of the tower landings**. Your feet coordinate in the F3 display is one block higher. The floor in front of the ground-level entrance is at Y=8, and the uppermost tower roof is at Y=1401.

| Layer, from bottom | Interior floor Y | Upper surface Y | Equipment east of the tower |
| --- | ---: | ---: | --- |
| 1 | 88 | 112 | Open drainage channel and discharge outlets |
| 2 | 248 | 272 | Heat exchangers with rows of cooling fins |
| 3 | 408 | 432 | Cargo-handling frames with hanging chains |
| 4 | 568 | 592 | Cylindrical water tanks of varying heights |
| 5 | 728 | 752 | Ventilation openings and gridded louvers |
| 6 | 888 | 912 | Substation equipment with stacked, insulator-like components |
| 7 | 1048 | 1072 | Pipes crossing at different heights |
| 8 | 1208 | 1232 | Rows of displays and control consoles |
| 9 | 1368 | 1392 | Snow-covered inspection hatches |

In this mod, layer 7 represents the elevation of Chito and Yuuri's location in episode 1 of *Girls' Last Tour*. The number and purposes of the six layers below it are original design choices informed by the series' pipes, water infrastructure, and maintenance passages.

## Walk the pipe and crew-room loop

These **(X, Z)** coordinates refer to the tower at the origin. For another tower, add its center coordinates. Start inside the first layer's foundation, where the floor is at Y=88. Climbing to the surface street takes you to the higher exit of the same layer.

1. Leave the central ladder at the interior landing, pass through the south door, and reach **(0, 20)**. Head east to **(27, 20)**, turn north to **(27, 0)**, then head east again. **(30, 0)** is the maintenance district entrance.
2. Enter the large pipe through its western mouth. The pipe's interior floor is two blocks above the foundation's interior floor, at Y=90 on layer 1. Continue east to **(70, 0)** and climb the ladder at the breach in its shell.
3. From the top of the pipe, cross south and turn west at **Z=11** onto a maintenance walkway that doubles as the crew room's roof. Its floor is at Y=99 on layer 1. Descend the ladder at **(42, 11)** to enter the room with windows and work surfaces.
4. Leave through the western doorway at **(39, 11)** and go around the pipe's western mouth to return to the entrance. Equipment on the north side varies by layer, giving each walkway a different view.

## World height and dedicated servers

The nine-layer city's Overworld spans **Y=−64 to 1535**, a height of 1,600 blocks. Seas, sandy shores, and gravel terrain remain at ground level. Villages and strongholds do not generate. The Nether and the End use their normal generation settings.

For a dedicated server, install the same JAR on a Fabric server for Minecraft 1.20.1. Set `level-type=stratacity:strata` in `server.properties` before creating a new world.

## Build from source

Use JDK 17. Run `gradlew.bat build` on Windows or `sh gradlew build` on macOS and Linux. The output is `build/libs/strata-city-1.3.0-alpha.3.jar`. The editable script translations are UTF-8 hiragana in `src/main/resources/resourcepacks/shuumatsu/assets`. Gradle maps the readings to the bundled bitmap font when it packages the JAR.
