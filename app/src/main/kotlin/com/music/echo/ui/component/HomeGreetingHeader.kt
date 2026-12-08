package echo.music.iad1tya.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import echo.music.iad1tya.R

/**
 * Home header used by the Loopify design: a two-line greeting with the account name, a bell for
 * notifications and a pill-shaped search field underneath.
 *
 * The greeting is time-aware so it reads naturally as the app is opened through the day.
 */
@Composable
fun HomeGreetingHeader(
  accountName: String?,
  onSearchClick: () -> Unit,
  onBellClick: () -> Unit,
  modifier: Modifier = Modifier,
  greeting: String = currentGreeting(),
) {
  val name = accountName?.takeIf { it.isNotBlank() }

  Column(modifier = modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column {
        Text(
          text = greeting,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(2.dp))
        Text(
          text = if (name != null) "$name \uD83D\uDC4B" else "Welcome back \uD83D\uDC4B",
          style =
            MaterialTheme.typography.headlineSmall.copy(
              fontWeight = FontWeight.Bold,
              fontSize = 24.sp,
            ),
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      IconButton(onClick = onBellClick) {
        Icon(
          painter = painterResource(R.drawable.notification),
          contentDescription = "Notifications",
          tint = MaterialTheme.colorScheme.onSurface,
        )
      }
    }

    Spacer(Modifier.height(14.dp))

    Surface(
      onClick = onSearchClick,
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.surfaceContainerHigh,
      modifier = Modifier.fillMaxWidth().height(48.dp),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          painter = painterResource(R.drawable.search),
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(20.dp).clip(CircleShape),
        )
        Spacer(Modifier.width(10.dp))
        Text(
          text = "Search songs, artists...",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

/** "Good morning" / "Good afternoon" / "Good evening" based on the device clock. */
fun currentGreeting(hour: Int = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)) =
  when (hour) {
    in 5..11 -> "Good morning"
    in 12..16 -> "Good afternoon"
    in 17..21 -> "Good evening"
    else -> "Good night"
  }
