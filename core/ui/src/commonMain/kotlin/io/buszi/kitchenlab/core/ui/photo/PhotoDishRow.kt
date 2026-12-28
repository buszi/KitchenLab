package io.buszi.kitchenlab.core.ui.photo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.model.photo.CroppedPhoto
import io.buszi.kitchenlab.core.model.photo.PhotoDish
import io.buszi.kitchenlab.core.ui.component.RatingStars
import io.buszi.kitchenlab.core.ui.format.rememberDateFormat
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.tabular
import kotlin.time.Instant

/** When the dish on a photo was made and how it turned out, or the photo's caption. White, since it lies on black in both themes. */
@Composable
internal fun PhotoDishRow(photo: ViewedPhoto, modifier: Modifier = Modifier, arrangement: Arrangement.Horizontal = Arrangement.Start) {
    val dish = photo.dish
    FlowRow(modifier, arrangement, itemVerticalAlignment = Alignment.CenterVertically) {
        Text(
            text = if (dish != null) rememberDateFormat().dayAndYear(dish.cookedAt) else photo.caption.orEmpty(),
            modifier = Modifier.testTag(if (dish != null) "photo_date" else "photo_caption"),
            color = Color.White,
            style = MaterialTheme.typography.titleMedium.tabular(),
        )
        dish?.rating?.let { RatingStars(it, Modifier.padding(start = 12.dp).testTag("photo_rating"), color = Color.White, emptyColor = Color.White) }
    }
}

@PreviewLightDark
@Composable
private fun PhotoDishRowPreview() {
    val dish = PhotoDish("1", Instant.parse("2026-12-26T18:00:00Z"), 4)
    PreviewSurface {
        Column(Modifier.background(Color.Black).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PhotoDishRow(ViewedPhoto("1", CroppedPhoto(""), dish))
            PhotoDishRow(ViewedPhoto("2", CroppedPhoto(""), dish.copy(rating = null)))
            PhotoDishRow(ViewedPhoto("3", CroppedPhoto(""), caption = "Added to the recipe"))
        }
    }
}
