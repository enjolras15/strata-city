# Strata City 1.3.0-alpha.1

A world-generation mod for Minecraft Java Edition 1.20.1 using Fabric. Nine layers of hollow foundations rise above a coastline and enormous supporting columns. Look through broken floor edges into rooms, walk inside large pipes, and climb through breaches to reach their upper surfaces. The world seed changes coastlines, district outlines, damage, and equipment placement.

## Create a new city

1. Set up a Fabric profile for Minecraft Java Edition **1.20.1**. Development used Fabric Loader **0.16.14**. [Official Fabric installer](https://fabricmc.net/use/installer/)
2. Place **`strata-city-1.3.0-alpha.1.jar`** in the `mods` folder of that profile's game directory. If you use an earlier version, replace its Strata City JAR with the new one.
3. Launch Fabric and select **Singleplayer → Create New World → World → World Type: Strata City**. In Japanese, the world type is **階層都市**. Create a world with any seed.

Cities created with versions 1.0 and 1.1 load with their original generation rules and world heights. Unexplored chunks also use that version's terrain. The Strata City world type continues to use the 1.2.0 nine-layer generator.

## Walk the drawer court prototype

Create a **new** world with seed **271828** and choose one of these world types. Each adds a single trial district to the seventh layer at the origin. All other districts use the nine-layer city generator.

| World type | Drawer walls | Old loading deck |
| --- | --- | --- |
| Drawer Court / Fracture | Present on suitable sites | Broken |
| Drawer Court / Intact deck | Present on suitable sites | Intact |
| Loading Court / Fracture | Ordinary loading floor | Broken |

Leave the central ladder at the seventh interior landing (floor Y=1048). Take the south exit and walk east along the gallery to **X=8, Z=20**. Turn south through the opening. At **Z=26** turn east onto the old loading floor. For a quick start facing the opening, use `/tp @s 8.5 1049 20.5 0 0` in a world with commands enabled. Walk east, looking for the old route across the break and the point where the lower drain first comes into view. Continue into the eastern works. The drawer panels face north. Use a panel at arm height from the aisle to try opening it.

Create separate worlds with the same seed to compare the routes. Seeds **314159** and **161803** vary the approach to a suitable court. Seed **3** tests a narrow site where even the drawer world type falls back to the ordinary district. For a dedicated server, the corresponding level types are `stratacity:drawer_court`, `stratacity:drawer_court_intact`, and `stratacity:drawer_court_plain`.

## Reach each layer from the access tower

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

Use JDK 17. Run `gradlew.bat build` on Windows or `sh gradlew build` on macOS and Linux. The output is `build/libs/strata-city-1.3.0-alpha.1.jar`.
