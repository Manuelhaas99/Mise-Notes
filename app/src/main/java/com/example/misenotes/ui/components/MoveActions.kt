package com.example.misenotes.ui.components

import androidx.compose.ui.semantics.CustomAccessibilityAction

/** Screen reader actions that move an item of a list; a null action (no neighbour on that side) is left out. */
internal fun moveActions(vararg actions: Pair<String, (() -> Unit)?>): List<CustomAccessibilityAction> =
  actions.mapNotNull { (label, action) ->
    action?.let {
      CustomAccessibilityAction(label) {
        it()
        true
      }
    }
  }
