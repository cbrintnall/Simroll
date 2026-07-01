A small mod that adds a command. This command simulates loot table rolls based on the provided regex to help rapidly debug loot table additions.

Mod can [be found here](https://www.curseforge.com/minecraft/mc-mods/simroll).

## Instructions

Provides the command **__/simroll__**. Running the command will simulate the rewards and output the results to a file under the folder in your instance directory `rolls/` with a timestamp.

## Examples

*   `/simroll sim "minecraft:chests/.*" 500` Simulates every chest loot table 500 times

### Commands
All commands should start with `/simroll`

1. `sim <regex> <amount>` the base command, runs a simulation. Regex is what tables should be matched, amount if how many rolls should be performed
2. `iterations <amount>` how many iterations are ran per tick, increase this to speed up simulations at the cost of performance (if iterations == rolls, the simulation runs in a single tick... SLOW)
3. `finish` finishes the current simulation no matter how many rolls and outputs the results
4. `cancel` like finish, but doesn't output anything

### FAQ

Q. When running against certain entities, nothing is output

A. Some mods require certain context to generate loot, we cannot create sensible defaults for these so we skip them in the simulation. There will be logs notifying you of this. Feel free to create an issue / comment with these log lines so we can reduce these occurrences.

## Credits

*   `Cycle icon by Lorc under CC BY 3.0` (in the logo)