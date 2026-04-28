# QuickCommand

QuickCommand is an Eclipse IDE plugin that enables developers to execute shell commands without leaving their editor.

The plugin will expose a floating command input dialog, triggered by a keyboard shortcut, that accepts arbitrary console commands and displays their output inline.

The goal is to reduce context-switching during development by making the system terminal more accessible.

Also to encourage fast development, the plugin will allow users to store shortcodes, that can replace repetetive commands.

# How does it work

So when you're working on eclipse, you press a shortcut key, and a quick dialog box appears. There you can type and run your command without switching to another tab, or even reaching for your mouse. This is meant for ease and quick development. Once you type your command you can press enter and view your output. Then, you can press another key to close it and get back immediately to working.

# What was completed?

- Keyboard shortcut `Ctrl+8` opens a floating command dialog box within the Eclipse IDE
- Dialog detects the working directory from the current project selection
- Shortcode/alias system with command line
- View of list of shortcode registered
- Shortcodes are persisted to Eclipse's preference store and survive IDE restarts

## Deferred

- Short code management: My original idea was to have a graphical interface to add/remove/view shortcode. Currently, add and view are limited to shortcode, while remove command doesn't exist.
- Short code key selection: I planned to allow user to choose their shortcode through Settings/Preferences, however it is currently hardcoded to `Ctrl+8`
- Plugin JAR deployment: The plugin works correctly when launched via *Run As → Eclipse Application* from within the Eclipse PDE environment. However, exporting it as a JAR and dropping it into an Eclipse installation's `plugins/` or `dropins/` folder does not result in the plugin being recognized or loaded.

# Steps to Build the Project

## Build Script
No automated build script is included. The build is performed through the Eclipse PDE export wizard (see steps below)

## Tech Stack
 
| Component | Requirement |
|---|---|
| IDE | Eclipse IDE |
| Eclipse version | 2026-03 M1 (4.39.0 M1) or later |
| Java version | JavaSE-25 |
| Plugin Nature | Eclipse Plugin Project (PDE) |

## Build Steps
 
1. Open Eclipse IDE
2. Import the project: `File → Import → Existing Projects into Workspace`
3. Ensure PDE (Plugin Development Environment) is installed: `Help → Install New Software`, select your Eclipse release site, and install **Eclipse Plugin Development Tools** if not already present
4. To verify it compiles cleanly: right-click the project → `Build Project`. Check the Problems view for errors.
5. To export the JAR: right-click the project → `Export → Deployable plug-ins and fragments`
   - Select the `QuickCommand` plugin
   - Choose a destination directory
   - Click **Finish**

# Steps to Execute the Project
 
## Does the artifact need to be installed?
 
The JAR should theoretically go into the `dropins/` folder of the Eclipse installation, but this is currently a known issue (see below). Direct placement into `plugins/` followed by a `-clean` restart is the alternative to try. However, it isn't getting recognized by the Eclipse IDE.

## How to Launch (that works)
 
**From PDE:**
 
1. Right-click the project in Eclipse
2. Select `Run As → Eclipse Application`
3. A second Eclipse instance will launch with the plugin active

## How to use

1. Press the shortcode key as defined in the `MANIFEST.MF` file. The default key is `Ctrl+8`. A dialog box should appear.
2. You can type any command that you wish to run on console.
3. To register a shortcode type the command `alias <shortcode>=<command>`. For example: `alias hw = echo "Hello World"`.
4. To view a list of shortcode registered, type command `alias` or `aliases`. Either work.
5. Press `Esc` to close the dialog box.

# Known Defects

## Issue #1 - Shortcodes with commas in their names break persistence
**File:** `ShortcodeStore.java`  
**Description:** Shortcode names are serialized into a comma-separated index string (`shortcode.__index`). If a shortcode name contains a comma, the index will misparse on load and that shortcode (and potentially others) will fail to restore after an IDE restart. There is no validation against commas in `CommandShortcodeRegistry.register()`.  

## Issue #2 — Plugin JAR not recognized when dropped into Eclipse `plugins/` or `dropins/`
Exporting the plugin as a JAR and placing it in an Eclipse installation's `plugins/` or `dropins/` folder does not result in it being loaded.

# References

- **Creating your first Eclipse plugin**: https://medium.com/@ravi_theja/creating-your-first-eclipse-plugin-9b1b5ba33b58
- **Eclipse Plugin Development (Vogella)**: https://www.vogella.com/tutorials/EclipsePlugin/article.html
- **Guide to java.lang.ProcessBuilder API (Baeldung)**: https://www.baeldung.com/java-lang-processbuilder-api
