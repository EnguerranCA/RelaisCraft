A completely server-side implementation of Replay Mod and Flashback, this mod allows you to record multiple players that are online, or chunk areas, on a server at a time. This will produce replay files which can then be used with the replay mod or flashback for rendering.

Why Server-Side?
Compared to the client Replay Mod or Flashback recording server-side has many benefits:

The ability to record static chunks.
You can specify the exact chunk size (not bound by server view distance).
The recorded chunks may be unloaded without affecting the replay.
No chunk flickering (from unloading and loading the chunks).
The chunks will also not be loaded by the recorder (like, for example, PCRC).
Pause and resume the recorders based on whether the chunks are being loaded or whether there are players in the chunks
The ability to record individual players.
Players aren't required to install replay mod or flashback.
You can record all POVs at once.
Recordings can be automated using the configuration.
Recordings can be started at anytime by operators (or anyone with permissions).
However, there are also some downsides and known issues:

Some features are not recorded by chunk recordings, e.g. custom boss bars.
Player recordings may not be 100% consistent with the client Replay Mod or Flashback.
ServerReplay isn't really designed for heavily modded servers. More complex mods that implement their own packets may not be compatible.
If you encounter any compatability issues, please submit an issue.
Usage
This mod requires the fabric launcher, fabric-api, and fabric-kotlin.

There are two ways of recording on the server, you can either configure it to follow and record players from their view. Alternatively, you can record a static area of chunks.

Quick Start
Note: This documentation is for the latest version of the mod, for older versions of the mod please see the other branches

This section of the documentation will briefly guide you through a basic setup. As well as containing some important information.

Players
To record a player on your server you can run /replay start players <player(s)>, for example:

/replay start players senseiwells
/replay start players @a
/replay start players @a[gamemode=survival]
Player recorders are tied to the player and will record at the servers view distance.

If the player leaves or the server stops, the replay will automatically stop and save.

Alternatively if you wish to stop the recording manually you can run /replay stop players <player(s)> <save?>, using this command you can also stop a recording without saving it, for example:

/replay stop players senseiwells
/replay stop players @r
/replay stop players senseiwells false
The replay will then be saved to your "player_recording_path" location specified in a folder with the player's uuid. By default, this will be in ./recordings/players/<uuid>/<date-and-time>.mcpr.

This file can then be put in ./replay_recordings on your client and be opened with replay mod.

Warning: Trying to record carpet bots or other non-real players may lead to unexpected behaviour. If you want to record a large chunk area please use a chunk recorder instead!

Chunks
Note: While the mod will record the chunks you specify, the Minecraft client will not render the outermost chunks. So to record an area of visible chunks, you must add one chunk to your border, e.g. recording a visible area from -5, -5 to 5, 5 you must record between -6, -6 and 6, 6.

To record an area of chunks on your server you can run /replay start chunks from <chunkFromX> <chunkFromZ> to <chunkToX> <chunkToZ> in <dimension?> named <name?>, for example:

/replay start chunks from -5 -5 to 5 5 in minecraft:overworld named MyChunkRecording
/replay start chunks from 54 67 to 109 124
/replay start chunks from 30 30 to 60 60 in minecraft:the_nether 
Alternatively you can specify a chunk and a radius around it to be recorded /replay start chunks around <chunkX> <chunkZ> radius <radius> in <dimension?> named <name?>, for example:

/replay start chunks around 0 0 radius 5
/replay start chunks around 67 12 radius 16 in minecraft:overworld named Perimeter Recorder
Chunk recorders are static and cannot move, they record the specified chunks. An important thing to note is that when the replay starts, the specified chunks will be loaded (and generated if necessary). However, after this, the chunk recorder does not load the chunks.

You can further configure this with the "chunk_recorder_load_radius" setting, which will set a maximum initial radius that the chunk recorder will load, any chunks outside this radius that are recorded will need to be loaded 'naturally' to be recorded.

If the server stops, the replay will automatically stop and save.

Alternatively if you wish to stop the recording manually you can stop a specified recorder using its name with /replay stop chunks named <name> <save?>, for example:

/replay stop chunks named "Perimeter Recorder" false
/replay stop chunks named MyChunkRecording
The replay will then be saved to your "chunk_recording_path" location specified in a folder with the chunk recorders name. By default, this will be in ./recordings/chunks/<name>/<date-and-time>.mcpr.

This file can then be put in ./replay_recordings on your client and be opened with replay mod.

Encoding
ServerReplay supports flashback (for the more recent versions), as well as replay mod replays.

By default, all recordings will be recorded using replay mod's format; however, you can change this by running the following commands in game:

/replay encoding default set flashback
/replay encoding default set replay_mod
Note: You can record a player's perspective using both flashback and replay-mod simultaneously. You can do this by setting the default encoding to flashback, starting a recording, then setting the encoding to replay_mod and starting another recording.

The same can be done for chunk recordings, but each recorder must be given a unique name.

Viewing
After a replay has finished recording, you are able to view the replay completely server-side. The player viewing the replay will be completely removed from the actual server while they view the replay, and will be treated as if they are offline.

Essentially, this just "runs" another server that sends the client packets. This runs asynchronously from the main server, so there is little to no impact on performance.

When a replay has finished recording, you can click on the green text in chat to view the replay that just finished. The command to view chunk replays is: /replay view chunks <name> <date-time>, and for players: /replay view players <uuid> <date-time>, for example:

/replay view player "d4fca8c4-e083-4300-9a73-bf438847861c" "2024-05-11--19-19-55"
/replay view chunks "Chunks (183, 166) to (203, 186)" "2024-05-11--19-19-55"
You will then be teleported to the new "server" where the replay will start playing. You will only have access to a limited set of commands when viewing replays, these include:

/replay view pause Pauses the playback of the current replay.
/replay view unpause Unpauses the playback of the current replay.
/replay view speed <multiplier> Sets the playback speed of the current replay.
/replay view restart Restarts the playback of the current replay.
/replay view close Closes the current replay and brings you back to the server.
/replay view progress <hide|show> Hides or shows the progress bossbar.
If you disconnect while watching a replay, you will be brought back to the server when you log in.

Downloading
You can download any replay from the server if "allow_downloading_replays" is enabled in the config and the server-ip and downloading port is set up correctly.

You can use the /replay download command to retrieve the URL to download the specified replay, for example:

/replay download players d4fca8c4-e083-4300-9a73-bf438847861c "2024-05-11--19-19-55"
/replay download chunks "Chunks (183, 166) to (203, 186)" "2024-05-11--19-19-55"
This will send you a chat message; you can click on the link provided which will download the file.

Commands
A note for all commands; players must either have op (level 4), alternatively if you have a permission mod (for example, LuckPerms) players can have the permission server-replay.commands.replay to access these commands.

/replay start players <player(s)> Manually starts recording the replay for some given player(s).
/replay start chunks from <chunkFromX> <chunkFromZ> to <chunkToX> <chunkToZ> in <dimension?> named <name?> Manually starts recording the replay for the given chunk area, if no dimension is specified the command user's dimension will be used instead, the name determines where the replay file will be saved in the recording path.
/replay start chunks around <chunkX> <chunkZ> radius <radius> in <dimension?> named <name?> This achieves the same as the command above; however, you can specify a radius around a given chunk instead.
/replay stop players <player(s)> <save?> Manually stops recording the replay for some given player(s), you may optionally pass in whether the replay should be saved; by default, this is true.
/replay stop chunks from <chunkFromX> <chunkFromZ> to <chunkToX> <chunkToZ> in <dimension?> <save?> Manually stops recording the replay for the given chunk area, if no dimension is specified the command user's dimension will be used instead, you may optionally pass in whether the replay should be saved; by default, this is true.
/replay stop chunks named <name> <save?> This lets you do the same as the command above; however, you can specify the chunk area by its name.
/replay stop [chunks|players] all <save?> Manually stops all chunks or player replays you may optionally pass in whether the replay should be saved; by default, this is true.
/replay status Sends a status message of whether replay is enabled and a list of all the players and chunks that are currently being recorded, how long they've been recorded for, and their file sizes.
/replay reload Reloads the config file for the replay mod.
/replay encoding default set <encoding-type> Sets what type of replay to record, either flashback or replay_mod
Configuring
After you boot the server a new file will be generated in the path ./config/server-replay/config.json, by default, it should look like:

{
  "default_encoding": "replay_mod",
  "world_name": "World",
  "server_name": "Server",
  "chunk_recording_path": "./recordings/chunks",
  "player_recording_path": "./recordings/players",
  "player_recording_name": "{uuid}",
  "max_file_size": "0 B",
  "restart_after_max_file_size": false,
  "max_duration": "0s",
  "restart_after_max_duration": false,
  "recover_unsaved_replays": true,
  "delete_replays_after_duration": "0s",
  "log_deleted_replays": true,
  "chunk_recorder_load_radius": -1,
  "chunk_recording_strategy": "always",
  "pause_notify_players": true,
  "notify_admins_of_status": true,
  "include_resource_packs": true,
  "ignore_custom_payloads": false,
  "ignore_sound_packets": false,
  "ignore_light_packets": true,
  "ignore_chat_packets": false,
  "ignore_action_bar_packets": false,
  "ignore_scoreboard_packets": false,
  "optimize_explosion_packets": true,
  "optimize_entity_packets": false,
  "record_hotbar": false,
  "record_voice_chat": false,
  "replay_server_ip": null,
  "allow_downloading_replays": false,
  "automatically_record": false,
  "player_predicate": {
    "type": "none"
  },
  "chunks": []
}
Config	Description
"default_encoding"	
The encoding to record your replays in, either "replay_mod" or "flashback". "replay_mod" by default (if not specified).

"world_name"	
The name of the world that will appear on the replay file.

"server_name"	
The name of the server that will appear on the replay file.

"player_recording_path"	
The path where you want player recordings to be saved.

"chunk_recording_path"	
The path where you want chunk recordings to be saved.

"player_recording_name"	
This determines the name of each specific player's recording directory. By default is set to "{uuid}" which uses the player's uuid. You can also insert the player's name with "{username}". You could for example have: "Recordings for: {username} ({uuid})".

"max_file_size"	
This specifies a max_file_size for the replay, if the limit is reached the the recording will be automatically stopped. This file size refers to the raw recording size and not the final compressed replay size, typically the final compressed replay size will be much smaller.

"restart_after_max_file_size"	
If the max_file_size is set and this limit is reached then the replay recording will automatically restart creating a new replay file.

"max_duration"	
Sets the maximum duration for a replay, once the replay has recorded for the specified amount of time it will stop, this is any number followed by units (you may also have multiple units), e.g. "4h 35m 2.1s". Set this to "0s" to not have a max duration limit. Note: if a recorder is paused it's duration does not increase.

"restart_after_max_duration"	
If the max_duration is set and this limit is reached then the replay recording will automatically restart creating a new replay file.

"recover_unsaved_replays"	
This tries to recover any unsaved replays, for example if your server crashes or stops before a replay is stopped or has finished saving, this does not guarantee that the replay will not be corrupt, but it will try to salvage what is available.

"delete_replays_after_duration"	
The duration at which to delete old replay files. This is the duration since the file was last modified. The duration is the same format as the max_duration option, e.g. "5d 10h". Set this to "0s" to disable.

"log_deleted_replays"	
Whether to output a server log when a replay is deleted as a result of it being stale. delete_replays_after_duration must be enabled for this to work.

"fixed_daylight_cycle"	
This fixes the daylight cycle in the replay if you do not want the constant day-night cycle in long timelapses. This should be set to the time of day in ticks, e.g. 6000 (midday). To disable the fixed daylight cycle set the value to -1.

"chunk_recorder_load_radius"	
This sets the default chunk recorder loading radius, this is useful when you want to record a very large area and you don't want all of the recorded chunks to be loaded at once.

For example if you are recording a 13x13 chunk area, you could set the radius to 3, so the center-most 7x7 would be initially loaded, the rest of the chunks will then be recorded whenever they're 'naturally' loaded.

Set this to -1 to load all chunks.

"chunk_recording_strategy"	
This defines how a chunk recorder will record, there are 4 options:

"always" - always records the chunks even when unloaded (as if they were loaded)
"chunk_loaded" - only records when any of the chunks in the area are loaded, if all chunks are unloaded it pauses recording
"chunk_contains_player" - only records the chunks when a player is within the area (flashback only)
"chunk_contains_non_spectator_player" - same as above but only for non-spectator players (flashback only)
"pause_notify_players"	
If chunk_recording_strategy is set to an option that allows for the recorder to automatically pause and this is enabled then whenever the recording for the chunk area is paused or resumed all online players will be notified.

"notify_admins_of_status"	
When enabled this will notify admins of when a replay starts, when a replay ends, and when a replay has finished saving, as well as any errors that occur.

"include_resource_packs"	
If enabled all server-side resource packs will be copied in the replay file to ensure correct playback. Disabling this will decrease file size but instead it'll try to download the pack from the original source whenever viewing the replay, there is no guarantee that this will work correctly. (replay mod only)

"ignore_custom_payloads"	
If enabled all custom payloads (modded packets) will be ignored, this can be enabled if another mod's packets are causing recordings issues

"ignore_sound_packets"	
If you are recording a large area for a timelapse it's unlikely you'll want to record any sounds, these can eat up significant storage space.

"ignore_light_packets"	
Light is calculated on the client as well as on the server so light packets are mostly redundant.

"ignore_chat_packets"	
Stops chat packets (from both the server and other players) from being recorded if they are not necessary for your replay.

"ignore_action_bar_packets"	
Stops action bar packets from being recorded if they are not necessary for your replay.

"ignore_scoreboard_packets"	
Stops scoreboard packets from being recorded (for example, if you have a scoreboard displaying digs then this will not appear, and player's scores will also not be recorded).

"optimize_explosion_packets"	
This reduces the file size greatly by not sending the client explosion packets instead just sending the explosion particles and sounds.

"optimize_entity_packets"	
This reduces the file size by letting the client handle the logic for some entities, e.g. projectiles and tnt. This may cause some inconsistencies however it will likely be negligible.

"record_hotbar"	
This enables recording the hotbar for player recordings for a better first-person experience. (flashback only)

"record_voice_chat"	
This enables support for recording voice-chat if you have the simple-voice-chat mod installed, this will work out of the box when viewing in flashback but when watching back the replay in replay-mod you must have replay-voice-chat installed.

"replay_server_ip"	
This is required if your server uses custom server-side resource packs and you want to be able to view these packs in the server-side replay viewer. This is also required if you want to allow users to download replays.

This should contain the public ip address of your server.

"allow_downloading_replays"	
Determines whether users will be able to download recorded replays.

"automatically_record"	
Whether to automatically record players or chunks based on the "player_predicate" and/or "chunks" configuration. If enabled any players that meet the predicate defined will be recorded automatically, and any chunks defined will be recorded on server startup.

"player_predicate"	
The predicate for recording players automatically, more information in the Predicates section.

"chunks"	
The list of chunks to automatically record when the server starts, more information in the Chunks section.

Chunks Config
You can define chunk areas to be recorded automatically when the server starts or when you enable ServerReplay.

Each chunk definition must include: "name", "dimension", "from_x", "to_x", "from_z", and "to_z". For example:

{
  // ...
  "chunks": [
    {
      "name": "My Chunks",
      "dimension": "minecraft:overworld",
      "from_x": -5,
      "from_z": -5,
      "to_x": 5,
      "to_z": 5
    },
    {
      "name": "My Nether Chunks",
      "dimension": "minecraft:the_nether",
      "from_x": 100,
      "from_z": 50,
      "to_x": 90,
      "to_z": 60
    }
    // ...
  ]
}
Predicates Config
You can define a predicate, which determines which players on your server will be recorded automatically. You can do this by specifying whether players have a specific uuid, name, are on a specific team, or whether they are an operator.

After defining a predicate you must run /replay reload in game then players must re-log if they want to be recorded (and meet the predicate criteria).

Most basic option is just to record all players in which case you can use:

{
  // ...
  "player_predicate": {
    "type": "all"
  }
}
If you wanted to only record players with specific names or uuids you can do the following:

{
  // ...
  "player_predicate": {
    "type": "has_name",
    "names": [
      "senseiwells",
      "foobar"
    ]
  }
}
{
  // ...
  "player_predicate": {
    "type": "has_uuid",
    "uuids": [
      "41048400-886d-497d-9d97-9fe7c9b63afa",
      "71266dbd-db0a-484a-b859-3f135590d7a9",
      "47d072ca-d7a2-467c-9b60-de501907e91d",
      "0e324e7f-e78e-4777-b501-7ae08a65b1eb",
      "7d9e24c2-9d0f-479f-81c7-27389624ebb2"
    ]
  }
}
If you only wanted to record operators:

{
  // ...
  "player_predicate": {
    "type": "has_op",
    "level": 4
  }
}
If you only want to record players on specific teams, this is useful for allowing players to be added and removed in-game, as you can just add players to a team and then have them re-log:

{
  // ...
  "player_predicate": {
    "type": "in_team",
    "teams": [
      "Red",
      "Blue",
      "Spectators"
    ]
  }
}
You are also able to negate predicates, using 'not' and combine them using 'or' and 'and'. For example, if you wanted to record all non-operators that also don't have the name 'senseiwells' or is on the red team:

{
  // ...
  "player_predicate": {
    "type": "and",
    "predicates": [
      {
        "type": "not",
        "predicate": {
          "type": "has_op",
          "level": 4
        }
      },
      {
        "type": "not",
        "predicate": {
          "type": "or",
          "predicates": [
            {
              "type": "has_name",
              "names": [
                "senseiwells"
              ]
            },
            {
              "type": "in_team",
              "teams": [
                "Red"
              ]
            }
          ]
        }
      } 
    ]
  }
}
If you are using carpet mod and have the ability to spawn fake players you may want to exclude them from being recorded. You can do this with the is_fake predicate:

{
  // ...
  "player_predicate": {
    "type": "not",
    "predicate": {
      "type": "is_fake"
    }
  }
}
Acknowledgements
Thank you to ExperimentalIdea for helping test flashback support!