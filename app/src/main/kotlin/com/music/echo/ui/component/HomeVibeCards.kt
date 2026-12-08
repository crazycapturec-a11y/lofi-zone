package echo.music.iad1tya.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import echo.music.iad1tya.R

/** Size of the "Discover Your Vibe" card. Tall enough for two lines of copy plus the CTA. */
private val VibeCardHeight = 168.dp

/**
 * The Hero card the Loopify design puts directly under the greeting: one recommended song, its
 * artwork, and a single obvious action.
 *
 * The artwork is cross-faded into the card and then covered by the theme's own surface colour, so
 * the card always matches the palette instead of tinting it with whatever colour the cover
 * happens to be. When [artworkUrl] is missing the card still reads: it falls back to a violet
 * gradient, which is what the placeholders in the design use.
 */
@Composable
fun DiscoverVibeCard(
  title: String,
  subtitle: String,
  artworkUrl: String?,
  onPlayClick: () -> Unit,
  onSearchClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val surface = MaterialTheme.colorScheme.surfaceContainer
  Surface(
    modifier = modifier.fillMaxWidth().height(VibeCardHeight),
    shape = RoundedCornerShape(24.dp),
    color = surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    onClick = onPlayClick,
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      if (artworkUrl.isNullOrBlank()) {
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(
                Brush.linearGradient(
                  listOf(
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                    MaterialTheme.colorScheme.surfaceContainerHigh,
                  )
                )
              )
        )
      } else {
        AsyncImage(
          model = artworkUrl,
          contentDescription = null,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(24.dp)),
        )
        // Themed scrim: dark side to read the copy over, the cover still visible on the right.
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(
                Brush.horizontalGradient(
                  0f to surface,
                  0.55f to surface.copy(alpha = 0.92f),
                  1f to surface.copy(alpha = 0.15f),
                )
              )
        )
      }

      Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Column {
          Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(Modifier.height(4.dp))
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
            onClick = onPlayClick,
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                painter = painterResource(R.drawable.play),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "Play",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimary,
              )
            }
          }

          Surface(
            shape = CircleShape,
            color = Color.Transparent,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            onClick = onSearchClick,
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                painter = painterResource(R.drawable.search),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "Explore",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }
    }
  }
}

/**
 * One "Recently Played" tile: square artwork, title underneath.
 *
 * Kept text-first on purpose — the design shows compact covers with a single line of type, which
 * is more scannable in a rail than the fuller YouTube rows used inside the shelves.
 */
@Composable
fun RecentlyPlayedTile(
  title: String,
  subtitle: String,
  artworkUrl: String?,
  isActive: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val artworkShape = RoundedCornerShape(16.dp)
  Column(
    modifier = modifier.width(VibeTileWidth).clip(artworkShape).clickable(onClick = onClick),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Box(
      modifier =
        Modifier.size(VibeTileWidth)
          .clip(artworkShape)
          .background(MaterialTheme.colorScheme.surfaceContainerHigh)
    ) {
      if (!artworkUrl.isNullOrBlank()) {
        AsyncImage(
          model = artworkUrl,
          contentDescription = null,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      }
      if (isActive) {
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
        )
        Icon(
          painter = painterResource(R.drawable.play),
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onPrimary,
          modifier = Modifier.align(Alignment.Center).size(28.dp),
        )
      }
    }
    Text(
      text = title,
      style = MaterialTheme.typography.bodyMedium,
      fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
      color =
        if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Text(
      text = subtitle,
      style = MaterialTheme.typography.labelSmall,
      fontSize = 11.sp,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

private val VibeTileWidth = 132.dp
