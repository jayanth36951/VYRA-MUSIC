package vyra.music.nikk21.utils

import android.content.ComponentName
import android.content.pm.PackageManager
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], manifest = Config.NONE)
class IconUtilsTest {
  @Test
  fun appIconTypesHave36UniqueEntries() {
    val values = AppIconType.entries.map { it.value }
    val aliases = AppIconType.entries.map { it.aliasClassName }
    assertEquals(36, AppIconType.entries.size)
    assertEquals(values.size, values.toSet().size)
    assertEquals(aliases.size, aliases.toSet().size)
  }

  @Test
  fun setIconEnablesOnlySelectedVyraAlias() {
    val context = RuntimeEnvironment.getApplication()
    val pm = context.packageManager

    IconUtils.setIcon(context, AppIconType.CHROME)

    val chromeComponent = ComponentName(context, AppIconType.CHROME.aliasClassName)
    assertEquals(
      PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
      pm.getComponentEnabledSetting(chromeComponent),
    )
    AppIconType.entries
      .filter { it != AppIconType.CHROME }
      .forEach { other ->
        assertEquals(
          PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
          pm.getComponentEnabledSetting(ComponentName(context, other.aliasClassName)),
        )
      }

    IconUtils.setIcon(context, AppIconType.DEFAULT)
    assertEquals(
      PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
      pm.getComponentEnabledSetting(ComponentName(context, AppIconType.DEFAULT.aliasClassName)),
    )
    assertEquals(
      PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
      pm.getComponentEnabledSetting(chromeComponent),
    )
  }
}
