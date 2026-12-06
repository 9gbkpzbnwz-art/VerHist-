package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.VerHistCourseContent
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.VerHistGold
import com.example.ui.theme.VerHistNavy
import com.example.ui.theme.VerHistNavyLight

@Composable
fun VerHistTopHeader(
  selectedAvatarName: String,
  points: Int,
  onAvatarClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val avatar =
    VerHistCourseContent.avatars.firstOrNull { it.name == selectedAvatarName }
      ?: VerHistCourseContent.avatars.first()

  Surface(
    color = VerHistNavy,
    contentColor = Color.White,
    shadowElevation = 4.dp,
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .statusBarsPadding()
          .padding(horizontal = 20.dp, vertical = 14.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column {
        Text(
          text =
            buildAnnotatedString {
              append("Ver")
              withStyle(SpanStyle(color = VerHistGold)) { append("Hist") }
            },
          fontFamily = PlayfairDisplayFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 24.sp,
          color = Color.White,
        )
        Text(
          text = "ІСТОРІЯ ЩОДНЯ · НМТ",
          style = MaterialTheme.typography.labelSmall,
          color = Color(0xFFC5CBD5),
        )
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier =
          Modifier.clip(RoundedCornerShape(24.dp))
            .background(Color(0x1FFFFFFF))
            .clickable(onClick = onAvatarClick)
            .padding(start = 12.dp, end = 6.dp, top = 5.dp, bottom = 5.dp)
            .testTag("header_avatar_chip"),
      ) {
        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = "$points балів",
            style = MaterialTheme.typography.labelMedium,
            color = VerHistGold,
          )
          Text(
            text = avatar.name,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFE2E8F0),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Image(
          painter = painterResource(id = avatar.drawableRes),
          contentDescription = "Обраний аватар: ${avatar.name}",
          contentScale = ContentScale.Crop,
          modifier =
            Modifier.size(38.dp)
              .clip(CircleShape)
              .border(1.5.dp, VerHistGold, CircleShape),
        )
      }
    }
  }
}

@Composable
fun EditorialCard(
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null,
  containerColor: Color = MaterialTheme.colorScheme.surface,
  contentPadding: PaddingValues = PaddingValues(18.dp),
  content: @Composable ColumnScope.() -> Unit,
) {
  val cardModifier =
    if (onClick != null) modifier.clickable(onClick = onClick) else modifier
  Card(
    modifier = cardModifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = containerColor),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Column(modifier = Modifier.padding(contentPadding), content = content)
  }
}

@Composable
fun VerHistPill(
  text: String,
  modifier: Modifier = Modifier,
  containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
  contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
) {
  Surface(
    color = containerColor,
    contentColor = contentColor,
    shape = RoundedCornerShape(20.dp),
    modifier = modifier,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelMedium,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun VerHistProgressMeter(
  progress: Float,
  modifier: Modifier = Modifier,
  barColor: Color = VerHistGold,
  trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
) {
  val animated by
    animateFloatAsState(
      targetValue = progress.coerceIn(0f, 1f),
      animationSpec = tween(durationMillis = 350),
      label = "progress_meter",
    )
  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .height(9.dp)
        .clip(RoundedCornerShape(99.dp))
        .background(trackColor)
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth(animated)
          .height(9.dp)
          .clip(RoundedCornerShape(99.dp))
          .background(
            Brush.horizontalGradient(
              colors = listOf(barColor.copy(alpha = 0.85f), barColor)
            )
          )
    )
  }
}

@Composable
fun VerHistGoldButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
) {
  Button(
    onClick = onClick,
    enabled = enabled,
    shape = RoundedCornerShape(12.dp),
    colors =
      ButtonDefaults.buttonColors(
        containerColor = VerHistGold,
        contentColor = VerHistNavy,
        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
      ),
    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 13.dp),
    modifier = modifier.height(48.dp),
  ) {
    Text(text = text, fontWeight = FontWeight.Bold)
  }
}

@Composable
fun VerHistNavyButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
) {
  Button(
    onClick = onClick,
    enabled = enabled,
    shape = RoundedCornerShape(12.dp),
    colors =
      ButtonDefaults.buttonColors(
        containerColor = VerHistNavy,
        contentColor = Color.White,
        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
      ),
    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 13.dp),
    modifier = modifier.height(48.dp),
  ) {
    Text(text = text, fontWeight = FontWeight.SemiBold)
  }
}

@Composable
fun VerHistOutlineButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  contentColor: Color = MaterialTheme.colorScheme.onSurface,
) {
  OutlinedButton(
    onClick = onClick,
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    modifier = modifier.height(48.dp),
  ) {
    Text(text = text, fontWeight = FontWeight.SemiBold)
  }
}

@Composable
fun <T> VerHistSubTabBar(
  items: List<T>,
  selectedItem: T,
  labelProvider: (T) -> String,
  onSelect: (T) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 10.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    items.forEach { item ->
      val selected = item == selectedItem
      Surface(
        shape = RoundedCornerShape(22.dp),
        color =
          if (selected) VerHistNavyLight else MaterialTheme.colorScheme.surface,
        contentColor =
          if (selected) VerHistGold else MaterialTheme.colorScheme.onSurface,
        border =
          if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier =
          Modifier.height(40.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable { onSelect(item) }
            .testTag("subtab_${labelProvider(item)}"),
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier.padding(horizontal = 16.dp),
        ) {
          Text(
            text = labelProvider(item),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
          )
        }
      }
    }
  }
}

@Composable
fun SectionHeading(
  eyebrow: String,
  title: String,
  modifier: Modifier = Modifier,
  trailing: String? = null,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.Bottom,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = eyebrow.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.secondary,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )
    }
    if (!trailing.isNullOrBlank()) {
      Text(
        text = trailing,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
