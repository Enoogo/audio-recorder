package com.dimowner.audiorecorder.v2.app

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.dimowner.audiorecorder.v2.app.home.*
import com.dimowner.audiorecorder.v2.app.records.RecordListItemPreview
import com.dimowner.audiorecorder.v2.app.settings.SettingsItemCheckBoxPreview
import com.dimowner.audiorecorder.v2.theme.AppTheme
import org.junit.Assert.assertNotEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [37], qualifiers = "w360dp-h840dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RecorderUiTest {
    @Test fun lightControls() = render(false)
    @Test fun darkControls() = render(true)

    private fun render(dark: Boolean) {
        Robolectric.buildActivity(ComponentActivity::class.java).setup().use { controller ->
            val activity = controller.get()
            activity.setContent {
                AppTheme(darkTheme = dark) {
                    Surface(Modifier.fillMaxSize()) {
                        Column {
                            TopAppBarPreview()
                            TimePanelPreview()
                            BottomBarReadyPreview()
                            BottomBarRecordingPreview()
                            BottomBarPausedPreview()
                            RecordListItemPreview()
                            SettingsItemCheckBoxPreview()
                        }
                    }
                }
            }
            shadowOf(Looper.getMainLooper()).idle()
            val view = activity.findViewById<View>(android.R.id.content)
            fun exact(px: Int) = View.MeasureSpec.makeMeasureSpec(px, View.MeasureSpec.EXACTLY)
            view.measure(exact(360), exact(840))
            view.layout(0, 0, 360, 840)
            val bitmap = Bitmap.createBitmap(360, 840, Bitmap.Config.ARGB_8888)
            view.draw(Canvas(bitmap))
            val background = bitmap.getPixel(0, 0)
            assertNotEquals(0, background)
            check((0 until 840).any { bitmap.getPixel(180, it) != background })
            System.getenv("RECORDER_PREVIEW_DIR")?.let { dir ->
                File(dir, if (dark) "dark.png" else "light.png").outputStream().use {
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
                }
            }
        }
    }
}
