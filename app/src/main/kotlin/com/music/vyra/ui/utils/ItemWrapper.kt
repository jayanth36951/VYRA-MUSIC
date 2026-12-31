package vyra.music.nikk21.ui.utils

import androidx.compose.runtime.mutableStateOf

class ItemWrapper<T>(
  val item: T,
) {
  private val _isSelected = mutableStateOf(true)

  var isSelected: Boolean
    get() = _isSelected.value
    set(value) {
      _isSelected.value = value
    }
}
