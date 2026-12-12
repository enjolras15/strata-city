# Strata City 1.4.0 · Snowmelt

A Fabric world for Minecraft Java Edition **1.20.1**. Nine hollow city plates rise above a coastline. Every transfer tower connects two neighboring levels. In the eighth plate's light well, snow melts through the roof of an abandoned shelter. An aqueduct leads to two places where the machinery still works. By the end of the walk you can have two meals, and a reason to give one away.

## Create a new city

1. Set up a Fabric profile for Minecraft Java Edition **1.20.1**. Development used Fabric Loader **0.16.14** and Java 17. [Official Fabric installer](https://fabricmc.net/use/installer/)
2. Replace the previous Strata City JAR in that profile's `mods` folder with [Strata City 1.4.0](dist/strata-city-1.4.0.jar?raw=1).
3. Launch Fabric and select **Singleplayer → Create New World → World → World Type → Strata City / Tower Districts** (**階層都市・連絡塔と旧市街**). Keep structure generation enabled for the depot chests and memorial drawers. Use seed **271828** for the route below.

Existing worlds retain their saved generator, including when exploring new chunks. Create a new **Tower Districts** world for Snowmelt. The revised Kettenkrad model also appears in older cities.

## A day at the waterworks

Head **south** from the starting terrace toward the tilted roof. Use a block with the right mouse button. The first trip works on foot. There is also a two-seat Kettenkrad in the parking bay. At the crossing, warm lights lead west and cool lights lead east. Try listening before you turn the corner.

<details>
<summary>Walking directions and working equipment</summary>

1. **Listen.** At **(0, 1233, 248)**, look east under the roof. Tap the tin, wood and stone receivers to change each pitch through five notes. Sit on either chair. Snow speeds up the rhythm. The parked vehicle appears once.
2. **Cross the pipe.** Continue south to **Z=343** and turn west. Stop before the barrier at **X=−68**. The road has fallen away. At **X=−64** walk south to **Z=353**, follow the pipe west to **X=−102**, then turn north to rejoin the road at **Z=343**. Watch your footing.
3. **Bake.** The three machines on the north side have one, two and three light bars. Use the hopper at **X=−114**, then the kneading bench at **X=−122**. Use the bench again to alternate between a slab and a ring. Start the oven at **X=−130**, wait four seconds for the bell and use it again to take two rations. Anyone can finish the batch.
4. **Follow the water.** Retrace the pipe and continue east across the junction. The main doors are sealed. At **X=80**, turn south to **Z=352**, pass through the low hatch and turn north at **X=93**.
5. **Share.** The small tank at **(113, 1233, 343)** contains a single living fish. Hold a ration and use the fish symbol on its west wall. Feeding is optional. The nursery is unique to the starting district. Other inland wells can have a shelter and a mill on different plates.

</details>

The falling drops, pipe crossing, food preparation and surviving fish draw on [episode 5](https://girls-last-tour.com/story/?ep=5), [episode 7](https://girls-last-tour.com/story/?ep=7) and [episode 9](https://girls-last-tour.com/story/?ep=9) of *Girls' Last Tour*. Their shared water supply, location and feeding interaction are original game design. The vehicle's sand paint, side markings and ribbed lamp take cues from the animation.

## From the snowfield to the ninth plate

The numbers below are **player coordinates**. In any seed, use an illuminated arrow set into the pavement to read the next tower's type and horizontal coordinates. Arrows point toward the next ascent. Follow them in reverse for the tower back down.

1. **Find water.** From the starting terrace near **(0, 1233, 214)** walk north, toward decreasing Z. At **Z=66**, turn east. A weathered pipe still feeds the basin at **(19, 1233, 66)**. Fill a bucket at the rim. Behind the basin, use one of the armchairs to sit by the window and sneak to stand.
2. **Visit the arrival tower.** Continue north to **X=0, Z=0**. This tower ends on plate eight. Its original doors are sealed. The depot chest at **(5, 1233, 8)** supplies a two-seat Kettenkrad, equipment and rations. Place the vehicle on clear pavement, board it and steer by looking. Use forward and back to drive.
3. **Take the freight cage down and back.** On the east side of the hall use the down control at **(16, 1233, 3)**, on foot or from the driver's seat. Stop inside the eighth foundation at **Y=1209** and continue down to plate seven at **Y=1073**. The up controls are at **X=12, Z=3**. Both riders and the vehicle travel together.
4. **Cross the eighth plate.** Back at **Y=1233**, pass the corner of the hall and turn west at **Z=20** to join the avenue at **X=0**. Go south to **Z=128**, east to **X=256**, then north to **Z=−234**. The illuminated chevron on the tower points west to the spiral.
5. **Climb the spiral.** Enter at **(240, 1233, −234)** and turn north. On the third turn, the western straight is broken. Near **(196, 1313, −273)** take the narrow lane out to the west, then rejoin the original road. Five turns lead to the ninth street at **Y=1393**. The north exit just below it enters the foundation at **Y=1369**.

## The old quarters

Homes and workshops cluster near both tower terminals. Their open courtyards, snowfields and former service areas vary with the seed. Enter the seventh foundation at **Y=1049** to explore the drawer walls. Use `/locate structure stratacity:drawer_wall` to find a suitable site and approach the rows from their north aisles. Most panels are seized. An opening drawer can hold a chipped cup. [Episode 8](https://girls-last-tour.com/story/?ep=8) · [Author interview and manga artwork](https://nlab.itmedia.co.jp/cont/articles/3246024/)

The lift, damaged spiral and surviving domestic utilities draw on three separate places in *Girls' Last Tour*. The route markings, precise tower sites, chipped cup and adjacent loading gallery are original designs for this world. [Episode 3](https://girls-last-tour.com/story/?ep=3) · [Episode 5](https://girls-last-tour.com/story/?ep=5) · [Episode 8](https://girls-last-tour.com/story/?ep=8)

Each plate runs continuously east–west. Across the ribbon, the lowest plate spans about **13,000 blocks** and the top spans about **5,960**. Stepped openings admit daylight and snow. In natural weather, clear spells last 45–105 seconds and precipitation lasts 5½–9 minutes at normal tick speed. Terrain fog appears in falling snow outdoors. On clear days you can see to your render distance.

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

The prototype uses the seventh layer as the setting for an interior journey. The number of layers, their heights and the uses assigned to the lower six are original choices. Episode 1 follows a journey from an enclosed building into the open air. Its absolute elevation is unknown.

## Walk the pipe and crew-room loop

These **(X, Z)** coordinates refer to the tower at the origin. For another tower, add its center coordinates. Start inside the first layer's foundation, where the floor is at Y=88. Climbing to the surface street takes you to the higher exit of the same layer.

1. Leave the central ladder at the interior landing, pass through the south door, and reach **(0, 20)**. Head east to **(27, 20)**, turn north to **(27, 0)**, then head east again. **(30, 0)** is the maintenance district entrance.
2. Enter the large pipe through its western mouth. The pipe's interior floor is two blocks above the foundation's interior floor, at Y=90 on layer 1. Continue east to **(70, 0)** and climb the ladder at the breach in its shell.
3. From the top of the pipe, cross south and turn west at **Z=11** onto a maintenance walkway that doubles as the crew room's roof. Its floor is at Y=99 on layer 1. Descend the ladder at **(42, 11)** to enter the room with windows and work surfaces.
4. Leave through the western doorway at **(39, 11)** and go around the pipe's western mouth to return to the entrance. Equipment on the north side varies by layer, giving each walkway a different view.

## World height and dedicated servers

The nine-layer city's Overworld spans **Y=−64 to 1535**, a height of 1,600 blocks. Seas, sandy shores, and gravel terrain remain at ground level. Villages and strongholds do not generate. The Nether and the End use their normal generation settings.

For a dedicated server, install the same JAR on a Fabric server for Minecraft 1.20.1. Set `level-type=stratacity:tower_districts` in `server.properties` before creating the new city. The original nine-layer preset is still available as `stratacity:strata`.

## Build from source

Use JDK 17. Run `gradlew.bat build` on Windows or `sh gradlew build` on macOS and Linux. The output is `build/libs/strata-city-1.4.0.jar`. The editable script translations are UTF-8 hiragana in `src/main/resources/resourcepacks/shuumatsu/assets`. Gradle maps the readings to the bundled bitmap font when it packages the JAR.
