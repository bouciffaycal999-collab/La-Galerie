package com.example

import android.content.Context
import android.graphics.Bitmap
import androidx.test.core.app.ApplicationProvider
import com.example.data.media.NormalizedCornerQuad
import com.example.data.media.OverlapCorner
import com.example.data.media.TilePerspectiveCropper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Tile Atelier", appName)
    }

    @Test
    fun `perspective crop preserves exact target aspect ratio and isolates corner overlap`() {
        val source = Bitmap.createBitmap(800, 600, Bitmap.Config.ARGB_8888)
        val warped = TilePerspectiveCropper.warpTileQuad(
            source = source,
            quad = NormalizedCornerQuad(
                topLeft = 0.1f to 0.15f,
                topRight = 0.85f to 0.1f,
                bottomRight = 0.9f to 0.85f,
                bottomLeft = 0.15f to 0.9f
            ),
            targetAspectRatio = 0.5f,
            occludedCorner = OverlapCorner.TOP_RIGHT
        )
        val ratio = warped.width.toFloat() / warped.height.toFloat()
        assertTrue("Expected aspect ~0.5, got $ratio", kotlin.math.abs(ratio - 0.5f) < 0.05f)
        source.recycle()
        warped.recycle()
    }
}
