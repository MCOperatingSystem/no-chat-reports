# No Chat Reports (MC OS)

A Fabric mod that keeps chat from being reported to Mojang. Works on the client, the server, or both.

Minecraft 1.21.11, 26.1, 26.1.1, 26.1.2, 26.2, 26.3 and 26.4. Requires Fabric API.

## Client

- Your chat and commands are sent **unsigned**: no chat session is set up with the server, so
  there's nothing Mojang can tie to your account.
- On a server that only takes signed chat, the message isn't sent and you're asked whether to
  sign on that server from now on (instead of being kicked). Those servers are listed in the
  settings and can be forgotten.
- The "Chat messages can't be verified" popup is hidden.

## Server

- Player chat is passed on as plain system messages, looking the same, so nobody's chat on the
  server can be reported.
- `enforce-secure-profile` is ignored: players who don't sign aren't kicked.

## Settings

Mod Menu's settings button, or `config/no-chat-reports.json`:

| Setting | Default | |
| --- | --- | --- |
| `stripSignatures` | true | Don't sign my chat |
| `hideInsecureToast` | true | Hide the "can't be verified" popup |
| `signOnServers` | [] | Servers where you chose to sign |
| `serverStripsChat` | true | Server side: relay everyone's chat unsigned |

Don't install it together with Aizistral's No Chat Reports.

## Building

`./gradlew build` builds a jar for every Minecraft version into `versions/<mc>/build/libs`
(JDK 25). `./smoketest.sh 26.3 1.21.11` starts the game headless and runs an in-game check.
Every merge to `main` publishes a release with all jars and `builds.json`.

## License

GPL-3.0-or-later
