package com.hippo.ehviewer.ui.scene.gallery.list

import android.content.ClipData
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import android.content.ClipboardManager
import android.content.Context
import android.content.DialogInterface
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import com.hippo.ehviewer.EhApplication
import com.hippo.ehviewer.R
import com.hippo.ehviewer.Settings
import com.hippo.ehviewer.UrlOpener
import com.hippo.ehviewer.client.EhClient
import com.hippo.ehviewer.client.EhFilter
import com.hippo.ehviewer.client.EhRequest
import com.hippo.ehviewer.client.EhTagDatabase
import com.hippo.ehviewer.client.EhUrl
import com.hippo.ehviewer.client.data.userTag.TagPushParam
import com.hippo.ehviewer.client.data.userTag.UserTagList
import com.hippo.ehviewer.dao.Filter
import com.hippo.ehviewer.ui.MainActivity
import com.hippo.ehviewer.ui.petal.PetalTheme
import com.hippo.ehviewer.ui.scene.BaseScene
import com.hippo.ehviewer.ui.scene.EhCallback
import com.hippo.ehviewer.util.TagTranslationUtil
import com.hippo.scene.SceneFragment

class GalleryListSceneDialog(val baseScene: BaseScene) {
    val context: Context? = baseScene.context
    private var tagName: String? = null

    fun setTagName(tagName: String?) {
        this.tagName = tagName
    }

    private var activeTagSheet: BottomSheetDialog? = null

    fun showTagLongPressDialog(ehTags: EhTagDatabase?) {
        val ctx = context ?: return
        val currentTag = tagName ?: return
        val separator = currentTag.indexOf(':')
        val definitionTag = if (separator >= 0) currentTag.substring(separator + 1) else currentTag
        val title = if (Settings.getShowTagTranslations()) {
            TagTranslationUtil.getTagCN(currentTag, ehTags) + " (" + currentTag + ")"
        } else {
            currentTag
        }
        val entries = ctx.resources.getStringArray(R.array.tag_menu_entries)
        val loggedIn = Settings.isLogin()

        activeTagSheet?.dismiss()
        val dialog = BottomSheetDialog(ctx)
        activeTagSheet = dialog
        val composeView = ComposeView(ctx).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                PetalTheme(
                    dark = Settings.getTheme() != Settings.THEME_LIGHT,
                    black = Settings.getTheme() == Settings.THEME_BLACK
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MaterialTheme.colorScheme.surface,
                                RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
                            )
                            .navigationBarsPadding()
                            .padding(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .padding(bottom = 2.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f))
                                .width(36.dp)
                                .height(4.dp)
                        )
                        Text(
                            text = title.orEmpty(),
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        PetalTagActionRow(
                            firstLabel = entries[0],
                            firstPrimary = false,
                            firstAction = {
                                dialog.dismiss()
                                UrlOpener.openUrl(ctx, EhUrl.getTagDefinitionUrl(definitionTag), false)
                            },
                            secondLabel = entries[1],
                            secondPrimary = true,
                            secondAction = {
                                dialog.dismiss()
                                showFilterTagDialog()
                            }
                        )
                        PetalTagActionRow(
                            firstLabel = ctx.getString(R.string.copy_tag),
                            firstPrimary = false,
                            firstAction = {
                                dialog.dismiss()
                                copyTag(currentTag)
                            },
                            secondLabel = if (loggedIn) ctx.getString(R.string.subscription_watched) else null,
                            secondPrimary = true,
                            secondAction = if (loggedIn) {
                                {
                                    dialog.dismiss()
                                    requestTag(currentTag, true)
                                }
                            } else null
                        )
                        if (loggedIn) {
                            PetalTagActionRow(
                                firstLabel = ctx.getString(R.string.subscription_hidden),
                                firstPrimary = false,
                                firstAction = {
                                    dialog.dismiss()
                                    requestTag(currentTag, false)
                                }
                            )
                        }
                    }
                }
            }
        }
        dialog.setContentView(composeView)
        dialog.setCanceledOnTouchOutside(true)
        dialog.setOnDismissListener {
            if (activeTagSheet === dialog) activeTagSheet = null
        }
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setGravity(Gravity.BOTTOM)
        dialog.setOnShowListener {
            val sheet = dialog.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)
            sheet?.setBackgroundColor(Color.TRANSPARENT)
            if (sheet != null) {
                BottomSheetBehavior.from(sheet).apply {
                    skipCollapsed = true
                    state = BottomSheetBehavior.STATE_EXPANDED
                }
            }
            dialog.window?.setLayout(
                android.view.WindowManager.LayoutParams.MATCH_PARENT,
                android.view.WindowManager.LayoutParams.WRAP_CONTENT
            )
        }
        dialog.show()
    }

    private fun showFilterTagDialog() {
        if (context == null) {
            return
        }

        AlertDialog.Builder(context)
            .setMessage(context.getString(R.string.filter_the_tag, tagName))
            .setPositiveButton(android.R.string.ok) { _: DialogInterface?, which: Int ->
                if (which != DialogInterface.BUTTON_POSITIVE) {
                    return@setPositiveButton
                }
                val filter = Filter()
                filter.mode = EhFilter.MODE_TAG
                filter.text = tagName
                EhFilter.getInstance().addFilter(filter)
                showTip(R.string.filter_added, BaseScene.LENGTH_SHORT)
            }.show()
    }

    private fun showTip(@StringRes id: Int, length: Int) {
        val activity = baseScene.activity
        if (activity is MainActivity) {
            activity.showTip(id, length)
        }
    }

    private fun copyTag(tag: String?) {
        val manager = context!!.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        manager.setPrimaryClip(ClipData.newPlainText(null, tag))
        Toast.makeText(context, R.string.gallery_tag_copy, Toast.LENGTH_LONG).show()
    }

    private fun requestTag(tagName: String?, tagState: Boolean) {
        val url = EhUrl.getMyTag()

        if (null == context) {
            return
        }
        val activity = baseScene.activity2 ?: return

        val callback =
            SubscriptionDetailListener(context, activity.stageId, baseScene.tag, tagState)

        val param = TagPushParam()

        param.tagNameNew = tagName
        if (tagState) {
            param.tagWatchNew = "on"
        } else {
            param.tagHiddenNew = "on"
        }


        val mRequest = EhRequest()
            .setMethod(EhClient.METHOD_ADD_TAG)
            .setArgs(url, param).setCallback(callback)

        EhApplication.getEhClient(context).execute(mRequest)
    }

    private inner class SubscriptionDetailListener(
        context: Context,
        stageId: Int,
        sceneTag: String?,
        private val tagState: Boolean
    ) :
        EhCallback<GalleryListScene?, UserTagList?>(context, stageId, sceneTag) {
        override fun isInstance(scene: SceneFragment): Boolean {
            return false
        }

        override fun onSuccess(result: UserTagList?) {
            baseScene.setTagList(result)
            val state =
                if (tagState) context!!.getString(R.string.subscription_watched) else context!!.getString(
                    R.string.subscription_hidden
                )
            val msg = context.getString(R.string.subscription_success, state)
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }

        override fun onFailure(e: Exception) {
            Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
        }

        override fun onCancel() {
        }
    }
}

@Composable
private fun PetalTagActionRow(
    firstLabel: String,
    firstPrimary: Boolean,
    firstAction: () -> Unit,
    secondLabel: String? = null,
    secondPrimary: Boolean = false,
    secondAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PetalTagAction(
            label = firstLabel,
            primary = firstPrimary,
            onClick = firstAction,
            modifier = Modifier.weight(1f)
        )
        if (secondLabel != null && secondAction != null) {
            PetalTagAction(
                label = secondLabel,
                primary = secondPrimary,
                onClick = secondAction,
                modifier = Modifier.weight(1f)
            )
        } else {
            Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun PetalTagAction(
    label: String,
    primary: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val background = if (primary) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.secondaryContainer
    }
    val foreground = if (primary) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSecondaryContainer
    }
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(background)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = foreground,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
