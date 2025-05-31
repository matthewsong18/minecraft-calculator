# Minecraft Crafting Dependency Calculator

## What's This All About?

So, you're in Minecraft, planning a massive build. Maybe it's an EPIC castle or
a super-efficient redstone farm. You've got your list of final items, but then
reality hits: each of those items needs *other* items to be crafted, and those
need *even more* items. Before you know it, your simple list of 20-30 unique
components explodes into a tree of hundreds, if not thousands, of
raw materials you actually need to go out and gather.

It's easy to get lost, miscalculate, and spend way more time running back and
forth than necessary. I've been there, and that's why I'm building this
project.

**The goal is to create a tool that takes your desired final Minecraft items
and clearly shows you the entire crafting dependency tree, calculating exactly
what raw materials you need and how many.** It's designed to help you plan
efficiently and understand the true cost of your ambitious builds.

## Why Build This?

This project was born out of a couple of key things:

1. **Personal Need:** Honestly, I got tired of underestimating what I needed
   for my own large-scale Minecraft projects. I wanted a straightforward way to
see the entire resource chain.
2. **Inspiration & Improvement:** I've seen similar features in some Minecraft
   mods (like EMI by EmilyPloszaj), and they're incredibly helpful. However, I
felt there was room for a more focused tool, perhaps with a more intuitive way
to manage and visualize these dependency trees, and one that could be
accessible outside the game as well.
3. **A Useful Contribution:** Beyond my own use, I think a tool like this could
   be genuinely helpful for a lot of Minecraft players who enjoy complex
builds.

## Project Goals

* **Clear Visualization:** Provide an easy-to-understand hierarchical tree view
of all crafting dependencies.
* **Accurate Calculations:** Precisely calculate the total quantity of each raw
material required.
* **"Already Owned" Tracking:** Allow users to input quantities of items they
already possess (whether intermediate components or raw materials) and see the
remaining needs update dynamically.
* **Dual Access:** Offer functionality through both a user-friendly web
interface and an in-game Minecraft mod.
* **Data Accuracy & Mod Support:** Obtain accurate recipe data, with a
mechanism for the in-game mod to contribute recipe information (including from
other installed mods) back to the system.

## Core Features

The project has a central calculation engine, with specific features tailored
for the web tool and the Minecraft mod.

### Common Functionality

This is the heart of the project, a shared library of logic that ensures
consistency:

* **Full Dependency Tree Generation:** For any craftable item, it can map out
every single sub-component down to the base raw materials.
* **Total Raw Material Calculation:** Aggregates all the base items needed.
* **Dynamic "Owned Item" Adjustment:** Users can specify "I have X of this
item" at any point in the tree, and the system will recalculate the remaining
requirements for all affected parent and child components.
* **Dual View Output:**
  * **Tree View:** An interactive, expandable tree showing the hierarchy of
  crafts. Useful for planning and understanding the crafting stages.
  * **Flat List View:** A simple list of all unique *base materials* needed
  (e.g., Cobblestone, Iron Ore, Redstone Dust), ideal for when you're out
  gathering resources.

### Web Tool Specifics

* An intuitive web interface for inputting target items and desired quantities.
* Interactive exploration of the generated dependency tree.
* User accounts for saving and managing personal build lists (Future Idea).
* An admin interface for managing the central recipe database (Future Idea).

### Minecraft Mod Specifics

* **In-Game Tree Viewing:** Display dependency trees directly within the
Minecraft client, using live recipe data from the game itself (including other
installed mods) via Minecraft's `RecipeManager`.
* **Owned Item Tracking (Enhanced):** Potential to integrate with player
inventory or designated chests to automatically update "owned" item counts
(Future Idea).
* **Recipe Uploader:** A key feature allowing the mod to send recipe data
(vanilla and from other mods) from the user's game instance to the central
server. This helps keep the web tool's database comprehensive and up-to-date.

## Architecture Overview

The system is designed with a few key components to ensure flexibility and
maintainability:

1. **Shared Core Library (`MinecraftCraftingCalculator-Core`)**
    * **What it is:** A pure Java library containing all the data models (for
    items, recipes, etc.) and the core algorithms for dependency calculation,
    "owned item" adjustments, and tree/list generation.
    * **Why it's designed this way:**
        * **DRY (Don't Repeat Yourself):** The complex calculation logic is
        written once and used by both the server and the mod. This is crucial
        for consistency and easier maintenance.
        * **Mod Performance & Accuracy:** Allows the Minecraft mod to perform
        calculations *locally* using live game data from `RecipeManager`. This
        means it's fast (no network lag for basic calculations) and perfectly
        accurate for the user's specific modded game environment.

2. **Web Backend (Spring Boot Server)**
    * **What it is:** A Java server application built using the Spring Boot
    framework.
    * **Its role:**
        * Includes and uses the `MinecraftCraftingCalculator-Core` library for
        all calculations.
        * Exposes a RESTful API for the web frontend (and potentially other
        clients) to interact with.
        * Manages its own recipe database (using SQLite).
        * Handles recipe uploads from the Minecraft mod, updating its database.

3. **Web Frontend (Technology TBD)**
    * **What it is:** The user interface a person will interact with in their
    web browser.
    * **Its role:** Communicates with the Web Backend's API to send requests
    and display the calculated dependency trees and lists.

4. **Minecraft Mod (e.g., Fabric or Forge)**
    * **What it is:** An in-game modification for Minecraft.
    * **Its role:**
        * Includes and uses the `MinecraftCraftingCalculator-Core` library for
        local calculations.
        * Reads recipe data directly from the live game environment
        (`RecipeManager`).
        * Provides an in-game UI to display crafting trees.
        * Communicates with the Web Backend API to upload new/updated recipe
        information.

## Technology Choices & Reasoning

I've put a good bit of thought into the "why" behind these tech choices,
considering alternatives and aiming for a balance of functionality,
maintainability, and learning opportunities.

* **Primary Language: Java (with Spring Boot for the backend)**
  * **Why Java?**
    * **Minecraft Modding:** Minecraft (Java Edition) mods are written in Java.
    Using Java for the core logic and backend allows for seamless integration
    and code reuse with the companion mod via the shared `Core` library. This
    was a major factor.
    * **Robust Backend:** Java and Spring Boot provide a mature, powerful
    ecosystem for building reliable and scalable web APIs.
    * **Ecosystem & Tooling:** Strong community support, extensive libraries,
    and good development tools.

* **Database: SQLite**
  * **Why SQLite?**
    * **Simplicity & Portability:** It's a file-based database, meaning no
    separate server process to manage. This makes setup and deployment much
    simpler for a project of this scale.
    * **Sufficient for Needs:** For storing recipe data and potentially user
    build lists, SQLite offers enough power and querying capabilities.
    * **Java Integration:** Excellent JDBC support in Java.
    * **Alternatives Considered:** I thought about NoSQL databases (like
    document databases for the tree structures), but for the well-defined
    structure of recipes, SQLite felt like a more straightforward starting
    point. The "admin update" feature for recipes also maps well to SQL's
    strengths.

* **API Design: RESTful & Stateless**
  * **Why RESTful?** It's a widely adopted standard for web APIs, making it
  understandable and relatively easy to implement clients for.
  * **Why Stateless?** Each API request from the client to the server will
  contain all the information the server needs to process it. The server
  doesn't need to remember previous interactions for a given calculation. This
  simplifies the server logic and improves scalability.

* **Calculation Logic Distribution (Server vs. Client vs. Mod)**
  * This was a key design consideration. My thought process went something like
  this:
    * *Initial thought:* Maybe do a lot of calculation on the client-side
    (browser) for the web tool to make it feel snappy.
    * *Problem:* If I also want a CLI tool, or other frontends, I'd have to
    reimplement the complex calculation logic everywhere. That's not efficient.
    * *Decision for Web:* Centralize the calculation logic on the server (using
    the `Core` library). The web frontend sends requests (e.g., "calculate for
    this item, with these owned items") and gets back the fully processed tree.
    This keeps the frontend simpler and the logic consistent.
    * *Addressing Web Performance Concerns:* While sending the whole tree back
    on every change could be a concern, for the typical complexity of Minecraft
    recipes, the data size should be manageable. Techniques like debouncing
    requests can also help.
    * *Decision for Mod:* The mod also uses the `Core` library, but it runs
    the calculations **locally** on the user's machine, using recipe data
    directly from the game via `RecipeManager`. This makes it very fast for
    in-game use and perfectly accurate for whatever mods the user has
    installed.

## Data Flow

1. **Recipe Sourcing & Storage**
    * **Minecraft Mod (`RecipeManager`):** The primary source of recipe data
    for a user's specific game instance, including all installed mods.
    * **Mod Upload Feature:** The mod can convert recipes from `RecipeManager`
    into the `Core` library's common format and upload them to the Web Backend.
    * **Web Backend Database (SQLite):** This database stores recipes. It's
    populated by:
        * Initial manual data entry (for bootstrapping).
        * An admin interface (future).
        * Crucially, recipe data uploaded from instances of the Minecraft mod.
        This allows the web tool's knowledge to grow and include modded items.

2. **Performing a Calculation (Web Tool Example)**
    * User inputs a desired item and quantity on the web frontend.
    * Frontend sends a request (e.g., `POST /api/calculate_tree` with item ID,
    quantity, and any "owned" items) to the Spring Boot Web Backend.
    * Backend retrieves the necessary recipes from its SQLite database.
    * Backend uses the `MinecraftCraftingCalculator-Core` library to perform
    the dependency calculation and generate the tree/flat list.
    * Backend sends the resulting data (e.g., JSON) back to the web frontend.
    * Frontend displays the information.

3. **Performing a Calculation (Minecraft Mod Example)**
    * User interacts with the mod in-game to request a dependency tree for an
    item.
    * Mod accesses Minecraft's `RecipeManager` to get live recipe data for the
    current game.
    * Mod converts this data to the format expected by the
    `MinecraftCraftingCalculator-Core` library.
    * Mod uses the embedded `Core` library **locally** to perform the
    calculation.
    * Mod displays the tree/flat list using Minecraft's UI elements.

## Future Ideas & Potential Enhancements

Some thoughts for the future:

* **User Accounts & Saved Build Lists:** Allow users to create accounts on the
web tool to save their common build lists, potentially syncing these with the
in-game mod.
* **Enhanced Mod Integration:**
  * More sophisticated "owned item" tracking (e.g., scanning designated chests
  or shulker boxes).
  * In-game highlighting of required items in inventories/chests.
* **Advanced Recipe Management (Web):**
  * Better admin tools for handling recipe conflicts or versioning from mod
  uploads.
  * Community suggestions or flagging of incorrect recipes.
* **Broader Minecraft Support:** Explicitly test and support different
Minecraft versions and popular modpacks.
* **Sharing & Collaboration:** Allow users to share their build lists with
others.
* **Cost Analysis:** Maybe even integrate with item "value" data from economy
mods to estimate the "cost" of a build.

---

This document is a snapshot of the project's design and intent. As the
project evolves, this README will be updated to reflect those changes.
