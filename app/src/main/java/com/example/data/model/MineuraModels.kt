package com.example.data.model

enum class BackdropTheme(val key: String, val label: String, val subtitle: String) {
  MUSTARD("mustard", "Senfgelb", "Original Mineura"),
  WHITE("white", "Weiß", "Light Paper"),
  BLACK("black", "Schwarz", "Midnight");

  companion object {
    fun fromKey(key: String?): BackdropTheme =
      entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: MUSTARD
  }
}

enum class StationFilter(val label: String) {
  ALL("All"),
  NEEDS_REVIEW("Review"),
  MASTERED("Mastered")
}

enum class ArtVariant(val key: String, val label: String) {
  PALACE("palace", "Golden Citadel"),
  WALK("walk", "Archway Path"),
  CARDS("cards", "Memory Deck");

  companion object {
    fun fromKey(key: String?): ArtVariant =
      entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: PALACE
  }
}

enum class SensoryAnchor(val key: String, val label: String, val hint: String) {
  VISUAL("visual", "Vivid Visual", "Bright color, glow, or contrast"),
  MOTION("motion", "Action & Motion", "Spinning, leaping, or morphing"),
  SCALE("scale", "Exaggerated Scale", "Towering giant or tiny miniature"),
  SOUND("sound", "Sound & Rhythm", "Chime, echo, or spoken rhyme"),
  EMOTION("emotion", "Story & Emotion", "Funny, surprising, or dramatic");

  companion object {
    fun fromKey(key: String?): SensoryAnchor =
      entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: VISUAL
  }
}

enum class AppTab(val route: String) {
  STUDIO("studio"),
  WALK("walk"),
  EXAMPLES("examples"),
  METHOD("method")
}

enum class WalkMode(val label: String, val description: String) {
  SEQUENTIAL("Ordered Walk", "Step forward station by station along your route"),
  REVERSE("Reverse Walk", "Walk backwards from the exit to break rote order"),
  SHUFFLED("Random Spot Jump", "Teleport to random stations to test pure locus recall"),
  TIMED("Timed Sprint", "15-second mental visualization challenge per station")
}

enum class RecallGrade(val label: String, val delta: Int) {
  NAILED("Nailed It", 2),
  FUZZY("A Bit Fuzzy", 1),
  FORGOT("Need Review", -1)
}

data class TemplateStation(
  val place: String,
  val cue: String,
  val content: String,
  val sensoryAnchor: SensoryAnchor = SensoryAnchor.VISUAL
)

data class ExamplePalaceTemplate(
  val id: String,
  val badge: String,
  val title: String,
  val summary: String,
  val artVariant: ArtVariant,
  val palaceName: String,
  val palaceDesc: String,
  val stations: List<TemplateStation>
)

data class MiloTourStep(
  val index: Int,
  val badge: String,
  val title: String,
  val message: String,
  val targetTab: AppTab,
  val targetSectionId: String
)

data class EncodingCoachTip(
  val id: String,
  val title: String,
  val subtitle: String,
  val detail: String
)

object MineuraCatalog {

  val exampleTemplates: List<ExamplePalaceTemplate> = listOf(
    ExamplePalaceTemplate(
      id = "ex-study",
      badge = "Study & Formulas",
      title = "Exam & Concept Route",
      summary = "Turn key definitions and formulas into rooms you can walk through before a test.",
      artVariant = ArtVariant.WALK,
      palaceName = "Study Room Walk",
      palaceDesc = "Example palace built for fast exam recall.",
      stations = listOf(
        TemplateStation(
          place = "1. Doorway Threshold",
          cue = "A giant glowing balance scale hangs right above the door handle.",
          content = "Core principle: Every equation or rule balances two sides—identify what stays equal first.",
          sensoryAnchor = SensoryAnchor.SCALE
        ),
        TemplateStation(
          place = "2. Desk Lamp",
          cue = "A bright beam highlights a step-by-step staircase drawn on your notebook.",
          content = "Problem workflow: Read what is given, write the standard form, substitute carefully, check units.",
          sensoryAnchor = SensoryAnchor.VISUAL
        ),
        TemplateStation(
          place = "3. Bookshelf Corner",
          cue = "Three color-coded spines pop out and summarize the whole chapter aloud.",
          content = "Summary check: Explain the main idea out loud in two short sentences without looking.",
          sensoryAnchor = SensoryAnchor.SOUND
        )
      )
    ),
    ExamplePalaceTemplate(
      id = "ex-talk",
      badge = "Speeches & Pitches",
      title = "Presentation & Story Arc",
      summary = "Keep your talking points in order without reading off bullet-heavy slides.",
      artVariant = ArtVariant.CARDS,
      palaceName = "Stage & Hallway",
      palaceDesc = "Example palace for talks, pitches, or projects.",
      stations = listOf(
        TemplateStation(
          place = "1. Stage Entrance",
          cue = "A spotlight shines on a single bold question written in gold letters.",
          content = "Hook: Start with the real problem or curiosity—never a slow throat-clearing intro.",
          sensoryAnchor = SensoryAnchor.VISUAL
        ),
        TemplateStation(
          place = "2. Center Podium",
          cue = "A clean blueprint unfolds in mid-air showing three connected pillars.",
          content = "Core structure: State how it works, show one concrete example, and explain why it matters.",
          sensoryAnchor = SensoryAnchor.MOTION
        ),
        TemplateStation(
          place = "3. Final Curtain",
          cue = "A clear coral signpost points to one simple action step.",
          content = "Closing: End with a crisp takeaway and a clear next step.",
          sensoryAnchor = SensoryAnchor.EMOTION
        )
      )
    ),
    ExamplePalaceTemplate(
      id = "ex-vocab",
      badge = "Languages & Terms",
      title = "Vocabulary & Etymology",
      summary = "Anchor tricky words or technical terms to memorable scenes so they stick.",
      artVariant = ArtVariant.PALACE,
      palaceName = "Tower of Words",
      palaceDesc = "Example palace for vocabulary and specialist terms.",
      stations = listOf(
        TemplateStation(
          place = "1. Courtyard Fountain",
          cue = "Water ripples in concentric rings every time a new root word drops in.",
          content = "Root & meaning: Break unfamiliar words into root parts and connect them to a familiar word.",
          sensoryAnchor = SensoryAnchor.MOTION
        ),
        TemplateStation(
          place = "2. Stone Arch",
          cue = "A short vivid sentence is carved into the keystone in glowing ink.",
          content = "Context in use: Memorize a word inside a real phrase, not as an isolated label.",
          sensoryAnchor = SensoryAnchor.VISUAL
        ),
        TemplateStation(
          place = "3. Watchtower",
          cue = "Looking out over the horizon, you spot the exact contrast or nuance.",
          content = "Nuance check: Notice subtle differences in tone or usage between similar terms.",
          sensoryAnchor = SensoryAnchor.SCALE
        )
      )
    ),
    ExamplePalaceTemplate(
      id = "ex-science",
      badge = "STEM & Systems",
      title = "Biology & Process Chain",
      summary = "Walk through multi-step cycles, anatomy pathways, or software pipelines in sequence.",
      artVariant = ArtVariant.WALK,
      palaceName = "Greenhouse Conservatory",
      palaceDesc = "Sequential loci chain for scientific cycles and pipelines.",
      stations = listOf(
        TemplateStation(
          place = "1. Glass Vestibule",
          cue = "Sunbeams strike an emerald solar panel humming like a choir.",
          content = "Input trigger: Capture energy or initial signal before any transformation starts.",
          sensoryAnchor = SensoryAnchor.SOUND
        ),
        TemplateStation(
          place = "2. Spiral Trellis",
          cue = "Glowing green marbles race up a twisting vine conveyor belt.",
          content = "Conversion stage: Track intermediate carriers, enzymes, or state transitions.",
          sensoryAnchor = SensoryAnchor.MOTION
        ),
        TemplateStation(
          place = "3. Central Terrarium",
          cue = "A crystal vault opens and releases golden fuel cubes.",
          content = "Final output: Verify products, byproducts, and where feedback loops return.",
          sensoryAnchor = SensoryAnchor.VISUAL
        )
      )
    ),
    ExamplePalaceTemplate(
      id = "ex-errands",
      badge = "Everyday Focus",
      title = "Morning Routine & Errands",
      summary = "Leave phone checklists in your pocket by placing daily tasks along your own hallway.",
      artVariant = ArtVariant.CARDS,
      palaceName = "Home Hallway",
      palaceDesc = "Fast practical palace using familiar rooms at home.",
      stations = listOf(
        TemplateStation(
          place = "1. Coat Rack",
          cue = "An oversized umbrella wearing sunglasses blocks the mirror.",
          content = "Check weather, grab keys, badge, and water bottle before stepping out.",
          sensoryAnchor = SensoryAnchor.EMOTION
        ),
        TemplateStation(
          place = "2. Kitchen Counter",
          cue = "A tiny brass kettle whistles Mozart beside a stack of green apples.",
          content = "Stop by grocery market on the way back for produce and oats.",
          sensoryAnchor = SensoryAnchor.SOUND
        ),
        TemplateStation(
          place = "3. Mailbox Post",
          cue = "A paper airplane folded from a golden envelope perches on top.",
          content = "Send project follow-up note and archive receipts before 5 PM.",
          sensoryAnchor = SensoryAnchor.SCALE
        )
      )
    )
  )

  val tourSteps: List<MiloTourStep> = listOf(
    MiloTourStep(
      index = 0,
      badge = "1 / 5 • Big Picture",
      title = "What is Mineura all about?",
      message = "Your brain remembers places way better than raw lists. Here you map rooms, place vivid visual scenes at specific spots, and walk through them anytime.",
      targetTab = AppTab.STUDIO,
      targetSectionId = "hero"
    ),
    MiloTourStep(
      index = 1,
      badge = "2 / 5 • Palaces",
      title = "Build multiple palaces",
      message = "Use the palace switcher to jump between spaces—like your bedroom, commute route, or an imaginary tower—or tap '+ New' to start a fresh palace.",
      targetTab = AppTab.STUDIO,
      targetSectionId = "palace_bar"
    ),
    MiloTourStep(
      index = 2,
      badge = "3 / 5 • Create Stations",
      title = "Spot + Vivid Scene + Memory",
      message = "Pick a clear physical spot, imagine something unforgettable happening there with sensory cues, and store the exact note or formula you want to recall.",
      targetTab = AppTab.STUDIO,
      targetSectionId = "stations"
    ),
    MiloTourStep(
      index = 3,
      badge = "4 / 5 • Active Recall",
      title = "Test yourself with Palace Walk",
      message = "Switch to the Walk tab to step station by station. Picture the visual scene first, reveal the stored memory, and grade your recall to level up mastery!",
      targetTab = AppTab.WALK,
      targetSectionId = "walk_card"
    ),
    MiloTourStep(
      index = 4,
      badge = "5 / 5 • Examples & Local Save",
      title = "Ready-made templates & local privacy",
      message = "Need inspiration? Load study, pitch, or vocabulary palaces in one tap. Everything saves automatically in local on-device storage with JSON backup!",
      targetTab = AppTab.EXAMPLES,
      targetSectionId = "examples_header"
    )
  )

  val encodingCoachTips: List<EncodingCoachTip> = listOf(
    EncodingCoachTip(
      id = "tip-room",
      title = "Choose a Real Route You Already Know",
      subtitle = "Your childhood home, daily walk, or favorite cafe",
      detail = "Pick a path with 5 to 12 distinct landmarks moving clockwise or from front door to balcony. Because you never have to memorize the room itself, 100% of your effort goes to the scenes."
    ),
    EncodingCoachTip(
      id = "tip-exaggerate",
      title = "Make Scenes Absurd, Moving, and Multi-Sensory",
      subtitle = "Boring images fade; kinetic surprises stick",
      detail = "Instead of imagining 'a book on a table', picture a towering neon textbook bouncing on a trampoline while shouting the main formula. Size, motion, and humor trigger strong hippocampal encoding."
    ),
    EncodingCoachTip(
      id = "tip-one",
      title = "One Station, One Core Idea",
      subtitle = "Prevent mental crowding and interference",
      detail = "Keep each locus focused on one clear fact, definition, or talking point. If a topic has three sub-parts, split it across three adjacent spots like Doorstep, Coat Hook, and Hall Mirror."
    ),
    EncodingCoachTip(
      id = "tip-walk",
      title = "Walk Backwards & Shuffled to Lock It In",
      subtitle = "Active recall beats passive rereading",
      detail = "Once you can walk forward smoothly, try Reverse Walk or Random Spot Jump in the Walk tab. Retrieving a station out of sequence proves the spatial anchor itself is rock solid."
    )
  )

  val vividScenePrompts: List<String> = listOf(
    "Picture the object glowing bright coral and spinning slowly above the spot like a floating trophy.",
    "Shrink the concept down to teacup size—or blow it up until it barely fits through the doorway!",
    "Give your station a sound effect: imagine a brass bell ringing or a whisper echoing when you step close.",
    "Make two ideas collide right on that spot—one splashes paint or hands a golden key to the other."
  )
}
