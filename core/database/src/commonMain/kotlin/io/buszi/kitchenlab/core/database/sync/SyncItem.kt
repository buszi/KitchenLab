package io.buszi.kitchenlab.core.database.sync

/**
 * An item as it is on the phone now.
 *
 * @property parentId what a photo belongs to.
 * @property content its document as JSON. The same item always gives the same text.
 * @property formatVersion of this document, so that an older app can still read all others of its kind.
 */
data class SyncItem(val kind: SyncKind, val id: String, val parentId: String?, val content: String, val formatVersion: Int = kind.formatVersion)
