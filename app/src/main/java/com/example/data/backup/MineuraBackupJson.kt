package com.example.data.backup

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@JsonClass(generateAdapter = true)
data class StationBackupDto(
  val id: String,
  val place: String,
  val cue: String,
  val content: String,
  val imageUrl: String = "",
  val sensoryAnchor: String = "visual",
  val masteryLevel: Int = 0
)

@JsonClass(generateAdapter = true)
data class PalaceBackupDto(
  val id: String,
  val name: String,
  val description: String = "",
  val artVariant: String = "palace",
  val stations: List<StationBackupDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class MineuraBackupDto(
  val activePage: String = "studio",
  val activePalaceId: String? = null,
  val palaces: List<PalaceBackupDto> = emptyList()
)

object MineuraBackupCodec {
  private val moshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  private val adapter = moshi.adapter(MineuraBackupDto::class.java).indent("  ")

  fun encode(backup: MineuraBackupDto): String = adapter.toJson(backup)

  fun decode(rawJson: String): MineuraBackupDto? {
    return runCatching {
      val parsed = adapter.fromJson(rawJson)
      if (parsed != null && parsed.palaces.isNotEmpty()) parsed else null
    }.getOrNull()
  }
}
