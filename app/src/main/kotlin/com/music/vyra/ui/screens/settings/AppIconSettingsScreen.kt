@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package vyra.music.nikk21.ui.screens.settings

import android.app.Activity
import android.content.Context
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.vyra.music.R
import kotlinx.coroutines.launch
import vyra.music.nikk21.LocalPlayerAwareWindowInsets
import vyra.music.nikk21.constants.AppIconTypeKey
import vyra.music.nikk21.utils.AppIconType
import vyra.music.nikk21.utils.IconUtils
import vyra.music.nikk21.utils.rememberEnumPreference

private const val PREFS_ICON_STUDIO = "vyra_icon_studio"
private const val KEY_FAVOURITES = "favourites"
private const val KEY_RECENT = "recent"

enum class VyraIconCategory(val label: String) {
  ALL("All Icons"),
  FAVOURITES("Favourites"),
  RECENT("Recently Used"),
  NEW_ARRIVALS("New Arrivals"),
  MOVIE_HEROES("Movie Heroes"),
  MOVIE_HEROINES("Movie Heroines"),
  CARTOON("Cartoon"),
  ANIME("Anime"),
  PETS("Puppies & Pets"),
  NATURE("Flowers & Nature"),
  AESTHETIC("Aesthetic"),
  MUSIC("Premium Music"),
  SPECIAL("Special Collections"),
}

data class VyraIconOption(
  val type: AppIconType,
  val title: String,
  val description: String,
  val previewRes: Int,
  val categories: Set<VyraIconCategory>,
  val accentColor: Color,
  val isNew: Boolean = false,
)

private val VyraIconCollection: List<VyraIconOption> =
  listOf(
    // --- New Arrivals (12 original copyright-safe icons) ---
    VyraIconOption(
      type = AppIconType.HERO_SENTINEL,
      title = "Crimson Sentinel",
      description = "Original shield crest & glowing visor",
      previewRes = R.drawable.ic_vyra_hero_sentinel_preview,
      categories = setOf(VyraIconCategory.MOVIE_HEROES, VyraIconCategory.NEW_ARRIVALS, VyraIconCategory.SPECIAL),
      accentColor = Color(0xFFFF2442),
      isNew = true,
    ),
    VyraIconOption(
      type = AppIconType.HERO_VANGUARD,
      title = "Iron Vanguard",
      description = "Armored helmet silhouette with energy core",
      previewRes = R.drawable.ic_vyra_hero_vanguard_preview,
      categories = setOf(VyraIconCategory.MOVIE_HEROES, VyraIconCategory.NEW_ARRIVALS),
      accentColor = Color(0xFF38BDF8),
      isNew = true,
    ),
    VyraIconOption(
      type = AppIconType.HEROINE_STAR,
      title = "Starlight Empress",
      description = "Radiant gold starlight crest & crescent",
      previewRes = R.drawable.ic_vyra_heroine_star_preview,
      categories = setOf(VyraIconCategory.MOVIE_HEROINES, VyraIconCategory.NEW_ARRIVALS, VyraIconCategory.AESTHETIC),
      accentColor = Color(0xFFFBBF24),
      isNew = true,
    ),
    VyraIconOption(
      type = AppIconType.HEROINE_ORACLE,
      title = "Velvet Oracle",
      description = "Lunar halo & diamond crystal emblem",
      previewRes = R.drawable.ic_vyra_heroine_oracle_preview,
      categories = setOf(VyraIconCategory.MOVIE_HEROINES, VyraIconCategory.NEW_ARRIVALS, VyraIconCategory.AESTHETIC),
      accentColor = Color(0xFFC084FC),
      isNew = true,
    ),
    VyraIconOption(
      type = AppIconType.CARTOON_CLOUD,
      title = "Beat Cloud",
      description = "Cheerful sky cloud wearing red headphones",
      previewRes = R.drawable.ic_vyra_cartoon_cloud_preview,
      categories = setOf(VyraIconCategory.CARTOON, VyraIconCategory.NEW_ARRIVALS, VyraIconCategory.MUSIC),
      accentColor = Color(0xFF38BDF8),
      isNew = true,
    ),
    VyraIconOption(
      type = AppIconType.CARTOON_BOT,
      title = "Boogie Bot",
      description = "Friendly retro robot with cyan LED smile",
      previewRes = R.drawable.ic_vyra_cartoon_bot_preview,
      categories = setOf(VyraIconCategory.CARTOON, VyraIconCategory.NEW_ARRIVALS),
      accentColor = Color(0xFF22D3EE),
      isNew = true,
    ),
    VyraIconOption(
      type = AppIconType.ANIME_RONIN,
      title = "Cyber Ronin",
      description = "Neon magenta ring & cyan slash crest",
      previewRes = R.drawable.ic_vyra_anime_ronin_preview,
      categories = setOf(VyraIconCategory.ANIME, VyraIconCategory.NEW_ARRIVALS, VyraIconCategory.SPECIAL),
      accentColor = Color(0xFFEC4899),
      isNew = true,
    ),
    VyraIconOption(
      type = AppIconType.ANIME_KITSUNE,
      title = "Neon Kitsune",
      description = "Stylized fox spirit mask with neon accents",
      previewRes = R.drawable.ic_vyra_anime_kitsune_preview,
      categories = setOf(VyraIconCategory.ANIME, VyraIconCategory.NEW_ARRIVALS, VyraIconCategory.AESTHETIC),
      accentColor = Color(0xFFF43F5E),
      isNew = true,
    ),
    VyraIconOption(
      type = AppIconType.PET_PUPPY,
      title = "Vinyl Pup",
      description = "Cute floppy-ear puppy illustration",
      previewRes = R.drawable.ic_vyra_pet_puppy_preview,
      categories = setOf(VyraIconCategory.PETS, VyraIconCategory.NEW_ARRIVALS, VyraIconCategory.AESTHETIC),
      accentColor = Color(0xFFF59E0B),
      isNew = true,
    ),
    VyraIconOption(
      type = AppIconType.PET_KITTY,
      title = "Lo-fi Kitty",
      description = "Cozy pink cat face with crisp whiskers",
      previewRes = R.drawable.ic_vyra_pet_kitty_preview,
      categories = setOf(VyraIconCategory.PETS, VyraIconCategory.NEW_ARRIVALS, VyraIconCategory.AESTHETIC),
      accentColor = Color(0xFFF472B6),
      isNew = true,
    ),
    VyraIconOption(
      type = AppIconType.NATURE_SUNFLOWER,
      title = "Solar Bloom",
      description = "Golden sunflower petals & vinyl center",
      previewRes = R.drawable.ic_vyra_nature_sunflower_preview,
      categories = setOf(VyraIconCategory.NATURE, VyraIconCategory.NEW_ARRIVALS, VyraIconCategory.MUSIC),
      accentColor = Color(0xFFFBBF24),
      isNew = true,
    ),
    VyraIconOption(
      type = AppIconType.NATURE_BUTTERFLY,
      title = "Aura Butterfly",
      description = "Iridescent teal-violet butterfly wings",
      previewRes = R.drawable.ic_vyra_nature_butterfly_preview,
      categories = setOf(VyraIconCategory.NATURE, VyraIconCategory.NEW_ARRIVALS, VyraIconCategory.AESTHETIC),
      accentColor = Color(0xFF22D3EE),
      isNew = true,
    ),
    // --- Existing 24 VYRA Premium / Aesthetic / Special Collections ---
    VyraIconOption(
      type = AppIconType.DEFAULT,
      title = "VYRA Red Neon",
      description = "Signature red neon play & waveform identity",
      previewRes = R.drawable.ic_vyra_red_neon_preview,
      categories = setOf(VyraIconCategory.MUSIC, VyraIconCategory.SPECIAL),
      accentColor = Color(0xFFFF2442),
    ),
    VyraIconOption(
      type = AppIconType.BLACK_GLASS,
      title = "VYRA Black Glass",
      description = "Smoked dark glass beveled squircle",
      previewRes = R.drawable.ic_vyra_black_glass_preview,
      categories = setOf(VyraIconCategory.MUSIC, VyraIconCategory.SPECIAL, VyraIconCategory.AESTHETIC),
      accentColor = Color(0xFFD5DAE6),
    ),
    VyraIconOption(
      type = AppIconType.CHROME,
      title = "VYRA Chrome",
      description = "Metallic liquid-silver VYRA emblem",
      previewRes = R.drawable.ic_vyra_chrome_preview,
      categories = setOf(VyraIconCategory.MUSIC, VyraIconCategory.SPECIAL),
      accentColor = Color(0xFFD0DAE8),
    ),
    VyraIconOption(
      type = AppIconType.CRIMSON_WAVE,
      title = "VYRA Crimson Wave",
      description = "Flowing harmonic crimson ribbons",
      previewRes = R.drawable.ic_vyra_crimson_wave_preview,
      categories = setOf(VyraIconCategory.MUSIC, VyraIconCategory.SPECIAL),
      accentColor = Color(0xFFFF324E),
    ),
    VyraIconOption(
      type = AppIconType.MINIMAL_WHITE,
      title = "VYRA Minimal White",
      description = "Stark matte-white monogram with red dot",
      previewRes = R.drawable.ic_vyra_minimal_white_preview,
      categories = setOf(VyraIconCategory.AESTHETIC, VyraIconCategory.SPECIAL),
      accentColor = Color(0xFFE52038),
    ),
    VyraIconOption(
      type = AppIconType.AMOLED,
      title = "VYRA AMOLED",
      description = "True pitch-black OLED pulse halo",
      previewRes = R.drawable.ic_vyra_amoled_preview,
      categories = setOf(VyraIconCategory.SPECIAL, VyraIconCategory.MUSIC),
      accentColor = Color(0xFFFF2442),
    ),
    VyraIconOption(
      type = AppIconType.CYBER_RED,
      title = "VYRA Cyber Red",
      description = "Hexagonal neon-red laser spectrum",
      previewRes = R.drawable.ic_vyra_cyber_red_preview,
      categories = setOf(VyraIconCategory.SPECIAL, VyraIconCategory.MUSIC),
      accentColor = Color(0xFFFF2848),
    ),
    VyraIconOption(
      type = AppIconType.HOLOGRAPHIC,
      title = "VYRA Holographic",
      description = "Prismatic iridescent ring & luminous prism",
      previewRes = R.drawable.ic_vyra_holographic_preview,
      categories = setOf(VyraIconCategory.AESTHETIC, VyraIconCategory.SPECIAL),
      accentColor = Color(0xFF9664FF),
    ),
    VyraIconOption(
      type = AppIconType.LIQUID_GLASS,
      title = "VYRA Liquid Glass",
      description = "Refractive frosted lens & floating waveform",
      previewRes = R.drawable.ic_vyra_liquid_glass_preview,
      categories = setOf(VyraIconCategory.SPECIAL, VyraIconCategory.AESTHETIC, VyraIconCategory.MUSIC),
      accentColor = Color(0xFF70B0FF),
    ),
    VyraIconOption(
      type = AppIconType.AURORA,
      title = "VYRA Aurora",
      description = "Northern lights emerald-to-indigo arc",
      previewRes = R.drawable.ic_vyra_aurora_preview,
      categories = setOf(VyraIconCategory.AESTHETIC, VyraIconCategory.NATURE),
      accentColor = Color(0xFF22E6B8),
    ),
    VyraIconOption(
      type = AppIconType.PURPLE_DREAM,
      title = "VYRA Purple Dream",
      description = "Velvet plum concentric vinyl grooves",
      previewRes = R.drawable.ic_vyra_purple_dream_preview,
      categories = setOf(VyraIconCategory.AESTHETIC, VyraIconCategory.MUSIC, VyraIconCategory.SPECIAL),
      accentColor = Color(0xFFB878FF),
    ),
    VyraIconOption(
      type = AppIconType.LAVENDER,
      title = "VYRA Lavender",
      description = "Soft purple pastel aesthetic icon",
      previewRes = R.drawable.ic_vyra_lavender_preview,
      categories = setOf(VyraIconCategory.AESTHETIC, VyraIconCategory.NATURE),
      accentColor = Color(0xFF7B61D9),
    ),
    VyraIconOption(
      type = AppIconType.BLUSH_PINK,
      title = "VYRA Blush Pink",
      description = "Delicate rose-blush aesthetic badge",
      previewRes = R.drawable.ic_vyra_blush_pink_preview,
      categories = setOf(VyraIconCategory.AESTHETIC, VyraIconCategory.SPECIAL),
      accentColor = Color(0xFFF472B6),
    ),
    VyraIconOption(
      type = AppIconType.SAKURA,
      title = "VYRA Sakura",
      description = "Soft cherry-blossom petal harmony",
      previewRes = R.drawable.ic_vyra_sakura_preview,
      categories = setOf(VyraIconCategory.NATURE, VyraIconCategory.AESTHETIC),
      accentColor = Color(0xFFFDA4AF),
    ),
    VyraIconOption(
      type = AppIconType.ROSE_GOLD,
      title = "VYRA Rose Gold",
      description = "Warm brushed rose-gold elegance",
      previewRes = R.drawable.ic_vyra_rose_gold_preview,
      categories = setOf(VyraIconCategory.AESTHETIC, VyraIconCategory.SPECIAL),
      accentColor = Color(0xFFE5A19A),
    ),
    VyraIconOption(
      type = AppIconType.PASTEL_PEACH,
      title = "VYRA Pastel Peach",
      description = "Warm peach pastel minimal glow",
      previewRes = R.drawable.ic_vyra_pastel_peach_preview,
      categories = setOf(VyraIconCategory.AESTHETIC, VyraIconCategory.SPECIAL),
      accentColor = Color(0xFFFDBA74),
    ),
    VyraIconOption(
      type = AppIconType.EMERALD,
      title = "VYRA Emerald",
      description = "Deep jewel-tone emerald radiance",
      previewRes = R.drawable.ic_vyra_emerald_preview,
      categories = setOf(VyraIconCategory.NATURE, VyraIconCategory.SPECIAL),
      accentColor = Color(0xFF34D399),
    ),
    VyraIconOption(
      type = AppIconType.OCEAN_BLUE,
      title = "VYRA Ocean Blue",
      description = "Cool deep-sea wave silhouette",
      previewRes = R.drawable.ic_vyra_ocean_blue_preview,
      categories = setOf(VyraIconCategory.NATURE, VyraIconCategory.AESTHETIC),
      accentColor = Color(0xFF38BDF8),
    ),
    VyraIconOption(
      type = AppIconType.MIDNIGHT,
      title = "VYRA Midnight",
      description = "Deep midnight-blue starlight finish",
      previewRes = R.drawable.ic_vyra_midnight_preview,
      categories = setOf(VyraIconCategory.SPECIAL, VyraIconCategory.AESTHETIC),
      accentColor = Color(0xFF60A5FA),
    ),
    VyraIconOption(
      type = AppIconType.LUXURY_GOLD,
      title = "VYRA Luxury Gold",
      description = "Champagne gold luxury emblem",
      previewRes = R.drawable.ic_vyra_luxury_gold_preview,
      categories = setOf(VyraIconCategory.SPECIAL, VyraIconCategory.MUSIC),
      accentColor = Color(0xFFFBBF24),
    ),
    VyraIconOption(
      type = AppIconType.MONOCHROME,
      title = "VYRA Monochrome",
      description = "Nothing-inspired black & white precision",
      previewRes = R.drawable.ic_vyra_monochrome_preview,
      categories = setOf(VyraIconCategory.SPECIAL, VyraIconCategory.AESTHETIC),
      accentColor = Color(0xFFE2E8F0),
    ),
    VyraIconOption(
      type = AppIconType.GRADIENT,
      title = "VYRA Gradient",
      description = "Dynamic sunset-to-violet blend",
      previewRes = R.drawable.ic_vyra_gradient_preview,
      categories = setOf(VyraIconCategory.AESTHETIC, VyraIconCategory.MUSIC),
      accentColor = Color(0xFFA78BFA),
    ),
    VyraIconOption(
      type = AppIconType.CRYSTAL,
      title = "VYRA Crystal",
      description = "Faceted ice-blue crystal refraction",
      previewRes = R.drawable.ic_vyra_crystal_preview,
      categories = setOf(VyraIconCategory.AESTHETIC, VyraIconCategory.SPECIAL),
      accentColor = Color(0xFF7DD3FC),
    ),
    VyraIconOption(
      type = AppIconType.SUNSET,
      title = "VYRA Sunset",
      description = "Golden-hour amber & magenta horizon",
      previewRes = R.drawable.ic_vyra_sunset_preview,
      categories = setOf(VyraIconCategory.NATURE, VyraIconCategory.AESTHETIC),
      accentColor = Color(0xFFFB923C),
    ),
  )

@Composable
fun AppIconSettingsScreen(
  navController: NavController,
  activity: Activity?,
  snackbarHostState: SnackbarHostState,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val prefs = remember { context.getSharedPreferences(PREFS_ICON_STUDIO, Context.MODE_PRIVATE) }

  var storedIcon by rememberEnumPreference(AppIconTypeKey, AppIconType.DEFAULT)
  var appliedIcon by remember { mutableStateOf(IconUtils.getActiveIconType(context)) }
  var selectedIcon by remember { mutableStateOf(appliedIcon) }
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var activeCategory by rememberSaveable { mutableStateOf(VyraIconCategory.ALL) }
  var favourites by remember {
    mutableStateOf(
      prefs.getStringSet(KEY_FAVOURITES, emptySet()).orEmpty().toSet(),
    )
  }
  var recentNames by remember {
    mutableStateOf(
      prefs.getString(KEY_RECENT, "")
        .orEmpty()
        .split(",")
        .filter { it.isNotBlank() },
    )
  }

  LaunchedEffect(storedIcon) {
    appliedIcon = IconUtils.getActiveIconType(context)
  }

  fun toggleFavourite(type: AppIconType) {
    val updated = if (type.name in favourites) favourites - type.name else favourites + type.name
    favourites = updated
    prefs.edit().putStringSet(KEY_FAVOURITES, updated).apply()
  }

  fun applyIcon(type: AppIconType) {
    IconUtils.setIcon(context, type)
    storedIcon = type
    appliedIcon = type
    val updatedRecent = (listOf(type.name) + recentNames.filterNot { it == type.name }).take(8)
    recentNames = updatedRecent
    prefs.edit().putString(KEY_RECENT, updatedRecent.joinToString(",")).apply()

    val label = VyraIconCollection.firstOrNull { it.type == type }?.title ?: type.name
    scope.launch {
      snackbarHostState.showSnackbar("Applied $label · Home screen updates shortly")
    }
  }

  val filteredIcons =
    remember(activeCategory, searchQuery, favourites, recentNames) {
      val q = searchQuery.trim().lowercase()
      VyraIconCollection.filter { option ->
        val matchesCategory =
          when (activeCategory) {
            VyraIconCategory.ALL -> true
            VyraIconCategory.FAVOURITES -> option.type.name in favourites
            VyraIconCategory.RECENT -> option.type.name in recentNames
            VyraIconCategory.NEW_ARRIVALS -> option.isNew
            else -> activeCategory in option.categories
          }
        val matchesQuery =
          q.isEmpty() ||
            option.title.lowercase().contains(q) ||
            option.description.lowercase().contains(q) ||
            option.categories.any { it.label.lowercase().contains(q) }
        matchesCategory && matchesQuery
      }
    }

  val previewOption =
    VyraIconCollection.firstOrNull { it.type == selectedIcon } ?: VyraIconCollection.first()
  val bg = Color(0xFF070812)
  val cardBg = Color(0xFF121526)
  val bottomPadding =
    LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding() + 28.dp

  Scaffold(
    containerColor = bg,
    topBar = {
      TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(containerColor = bg),
        title = {
          Column {
            Text(
              "VYRA ICON STUDIO",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = Color.White,
              letterSpacing = 1.2.sp,
            )
            Text(
              "Make VYRA yours. · ${VyraIconCollection.size} icons",
              style = MaterialTheme.typography.labelSmall,
              color = Color.White.copy(alpha = 0.65f),
            )
          }
        },
        navigationIcon = {
          IconButton(onClick = { navController.navigateUp() }) {
            Icon(
              painter = painterResource(R.drawable.arrow_back),
              contentDescription = "Back",
              tint = Color.White,
            )
          }
        },
      )
    },
  ) { innerPadding ->
    BoxWithConstraints(
      modifier =
        Modifier.fillMaxSize()
          .padding(top = innerPadding.calculateTopPadding())
          .background(Brush.verticalGradient(listOf(bg, Color(0xFF0C1022), bg))),
    ) {
      val columns = if (maxWidth >= 600.dp) 3 else 2

      LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          SelectedIconHeroPreview(
            option = previewOption,
            isApplied = previewOption.type == appliedIcon,
            isFavourite = previewOption.type.name in favourites,
            onToggleFavourite = { toggleFavourite(previewOption.type) },
            onApply = { applyIcon(previewOption.type) },
          )
        }

        item {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search icons, styles, pets, anime...", color = Color.White.copy(alpha = 0.48f)) },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = Color.White.copy(alpha = 0.7f)) },
            trailingIcon = {
              if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { searchQuery = "" }) {
                  Icon(Icons.Rounded.Clear, null, tint = Color.White.copy(alpha = 0.7f))
                }
              }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedContainerColor = cardBg,
                unfocusedContainerColor = cardBg,
                focusedBorderColor = previewOption.accentColor,
                unfocusedBorderColor = Color.White.copy(alpha = 0.14f),
              ),
            modifier = Modifier.fillMaxWidth(),
          )
        }

        item {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            VyraIconCategory.entries.forEach { cat ->
              val selected = cat == activeCategory
              FilterChip(
                selected = selected,
                onClick = { activeCategory = cat },
                label = { Text(cat.label, style = MaterialTheme.typography.labelMedium) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    containerColor = cardBg,
                    labelColor = Color.White.copy(alpha = 0.75f),
                    selectedContainerColor = previewOption.accentColor.copy(alpha = 0.25f),
                    selectedLabelColor = Color.White,
                  ),
                border =
                  FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = Color.White.copy(alpha = 0.12f),
                    selectedBorderColor = previewOption.accentColor,
                  ),
              )
            }
          }
        }

        if (filteredIcons.isEmpty()) {
          item {
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = cardBg,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Text("No icons match this filter", color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(
                  "Try another category or clear your search.",
                  color = Color.White.copy(alpha = 0.65f),
                  style = MaterialTheme.typography.bodySmall,
                )
              }
            }
          }
        } else {
          items(filteredIcons.chunked(columns)) { rowItems ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              rowItems.forEach { option ->
                IconGalleryCard(
                  option = option,
                  isSelected = option.type == selectedIcon,
                  isApplied = option.type == appliedIcon,
                  isFavourite = option.type.name in favourites,
                  onSelect = { selectedIcon = option.type },
                  onToggleFavourite = { toggleFavourite(option.type) },
                  modifier = Modifier.weight(1f),
                )
              }
              repeat(columns - rowItems.size) { Spacer(Modifier.weight(1f)) }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SelectedIconHeroPreview(
  option: VyraIconOption,
  isApplied: Boolean,
  isFavourite: Boolean,
  onToggleFavourite: () -> Unit,
  onApply: () -> Unit,
) {
  val infinite = rememberInfiniteTransition(label = "iconGlow")
  val glowScale by
    infinite.animateFloat(
      initialValue = 0.96f,
      targetValue = 1.04f,
      animationSpec =
        infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
      label = "glowScale",
    )

  Surface(
    shape = RoundedCornerShape(24.dp),
    color = Color(0xFF121526),
    border = BorderStroke(1.dp, option.accentColor.copy(alpha = 0.45f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier =
            Modifier.size(86.dp)
              .graphicsLayer {
                scaleX = glowScale
                scaleY = glowScale
              }
              .clip(RoundedCornerShape(22.dp))
              .background(option.accentColor.copy(alpha = 0.22f))
              .padding(3.dp),
        ) {
          Image(
            painter = painterResource(option.previewRes),
            contentDescription = option.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(20.dp)),
          )
        }
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              option.title,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = Color.White,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onToggleFavourite, modifier = Modifier.size(34.dp)) {
              Icon(
                imageVector = if (isFavourite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = "Favourite",
                tint = if (isFavourite) Color(0xFFEC4899) else Color.White.copy(alpha = 0.7f),
              )
            }
          }
          Text(
            option.description,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.7f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(Modifier.height(6.dp))
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            option.categories.take(2).forEach { cat ->
              Surface(
                shape = RoundedCornerShape(50),
                color = option.accentColor.copy(alpha = 0.16f),
              ) {
                Text(
                  cat.label,
                  style = MaterialTheme.typography.labelSmall,
                  color = option.accentColor,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                )
              }
            }
          }
        }
      }

      Spacer(Modifier.height(14.dp))

      Button(
        onClick = onApply,
        enabled = !isApplied,
        shape = RoundedCornerShape(14.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = option.accentColor,
            contentColor = Color.Black,
            disabledContainerColor = Color.White.copy(alpha = 0.14f),
            disabledContentColor = Color.White.copy(alpha = 0.75f),
          ),
        modifier = Modifier.fillMaxWidth().height(46.dp),
      ) {
        if (isApplied) {
          Icon(Icons.Rounded.CheckCircle, null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text("Active Launcher Icon", fontWeight = FontWeight.Bold)
        } else {
          Text("Apply Icon", fontWeight = FontWeight.ExtraBold)
        }
      }
    }
  }
}

@Composable
private fun IconGalleryCard(
  option: VyraIconOption,
  isSelected: Boolean,
  isApplied: Boolean,
  isFavourite: Boolean,
  onSelect: () -> Unit,
  onToggleFavourite: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val scale by
    animateFloatAsState(
      targetValue = if (isSelected) 1.02f else 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
      label = "iconCardScale",
    )
  val border by
    animateColorAsState(
      targetValue = if (isSelected) option.accentColor else Color.White.copy(alpha = 0.10f),
      label = "iconCardBorder",
    )

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = Color(0xFF121526),
    border = BorderStroke(if (isSelected) 1.8.dp else 1.dp, border),
    modifier =
      modifier
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .clickable(onClick = onSelect),
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Box(modifier = Modifier.fillMaxWidth()) {
        Image(
          painter = painterResource(option.previewRes),
          contentDescription = option.title,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(16.dp)),
        )
        if (option.isNew) {
          Surface(
            shape = RoundedCornerShape(50),
            color = option.accentColor,
            modifier = Modifier.align(Alignment.TopStart).padding(6.dp),
          ) {
            Text(
              "NEW",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.ExtraBold,
              color = Color.Black,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
            )
          }
        }
        Box(
          modifier =
            Modifier.align(Alignment.TopEnd)
              .padding(6.dp)
              .size(28.dp)
              .clip(CircleShape)
              .background(Color.Black.copy(alpha = 0.45f))
              .clickable(onClick = onToggleFavourite),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = if (isFavourite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
            contentDescription = "Favourite",
            tint = if (isFavourite) Color(0xFFEC4899) else Color.White,
            modifier = Modifier.size(16.dp),
          )
        }
        if (isApplied) {
          Surface(
            shape = CircleShape,
            color = Color(0xFF10B981),
            modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp),
          ) {
            Icon(
              Icons.Rounded.CheckCircle,
              contentDescription = "Active",
              tint = Color.White,
              modifier = Modifier.size(18.dp).padding(2.dp),
            )
          }
        }
      }
      Spacer(Modifier.height(8.dp))
      Text(
        option.title,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        option.categories.firstOrNull()?.label ?: "VYRA",
        style = MaterialTheme.typography.labelSmall,
        color = option.accentColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
