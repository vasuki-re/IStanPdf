package vasuki.istanpdf.presentation

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.ViewCompat
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.card.MaterialCardView
import vasuki.istanpdf.AppFont
import vasuki.istanpdf.R
import vasuki.istanpdf.ThemePrefs
import vasuki.istanpdf.util.QrCodeGenerator

class UpiQrSheet(
    private val activity: Activity,
    private val onShown: Runnable? = null
) {
    fun show() {
        val dialog = BottomSheetStyle.dialog(activity)
        val handler = Handler(Looper.getMainLooper())
        var resetRunnable: Runnable? = null

        val scroll = ScrollView(activity).apply {
            isFillViewport = true
            isVerticalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
        }

        val root = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(16), dp(24), dp(24))
        }
        scroll.addView(
            root,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        val headerRow = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val title = text(activity.getString(R.string.upi_qr_title), 20, R.color.istan_text, true)
        ViewCompat.setAccessibilityHeading(title, true)
        headerRow.addView(title, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))

        val closeBtn = ImageView(activity).apply {
            setImageResource(R.drawable.close_24px)
            setColorFilter(color(R.color.istan_text_muted))
            contentDescription = activity.getString(R.string.action_close)
            scaleType = ImageView.ScaleType.FIT_CENTER
            setPadding(dp(12), dp(12), dp(12), dp(12))
            isFocusable = true
            isClickable = true
            val ripple = TypedValue()
            if (activity.theme.resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, ripple, true)) {
                setBackgroundResource(ripple.resourceId)
            }
            setOnClickListener { dialog.dismiss() }
        }
        headerRow.addView(closeBtn, LinearLayout.LayoutParams(dp(48), dp(48)))
        root.addView(
            headerRow,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        val subtitle = text(activity.getString(R.string.upi_qr_subtitle), 14, R.color.istan_text_muted, false)
        val subtitleLp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = dp(4)
            bottomMargin = dp(20)
        }
        root.addView(subtitle, subtitleLp)

        val qrSizePx = dp(220)
        val qrBitmap = QrCodeGenerator.createQrBitmap(
            QrCodeGenerator.buildUpiUri(UPI_ID, PAYEE_NAME),
            qrSizePx
        )

        val qrCard = MaterialCardView(activity).apply {
            setCardBackgroundColor(Color.WHITE)
            radius = dp(ShadcnDrawables.CARD_RADIUS).toFloat()
            strokeWidth = dp(1)
            strokeColor = color(R.color.istan_outline)
            cardElevation = 0f
            useCompatPadding = false
        }

        val qrImage = ImageView(activity).apply {
            setImageBitmap(qrBitmap)
            scaleType = ImageView.ScaleType.FIT_CENTER
            setPadding(dp(16), dp(16), dp(16), dp(16))
            contentDescription = activity.getString(R.string.upi_qr_content_desc, UPI_ID)
        }
        qrCard.addView(qrImage, ViewGroup.LayoutParams(qrSizePx, qrSizePx))
        root.addView(
            qrCard,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        val vpaPill = text(UPI_ID, 15, R.color.istan_text, true).apply {
            setTextIsSelectable(true)
            background = ShadcnDrawables.badge(activity, ShadcnDrawables.PILL_RADIUS)
            setPadding(dp(16), dp(8), dp(16), dp(8))
        }
        val vpaLp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = dp(16)
        }
        root.addView(vpaPill, vpaLp)

        val copyButton = MaterialCardView(activity).apply {
            ShadcnDrawables.applyButton(this, ShadcnDrawables.ButtonVariant.DEFAULT, ShadcnDrawables.BUTTON_RADIUS)
            minimumHeight = dp(48)
            isClickable = true
            isFocusable = true
        }
        val copyContent = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }
        val fgColor = ShadcnDrawables.primaryForeground(activity)
        val copyIcon = ImageView(activity).apply {
            setImageResource(R.drawable.content_copy_24px)
            setColorFilter(fgColor)
            scaleType = ImageView.ScaleType.FIT_CENTER
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        copyContent.addView(copyIcon, LinearLayout.LayoutParams(dp(18), dp(18)))

        val copyLabel = TextView(activity).apply {
            text = activity.getString(R.string.upi_copy_id)
            textSize = 15f
            setTextColor(fgColor)
            typeface = AppFont.semiBold
            includeFontPadding = false
        }
        val copyLabelLp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            marginStart = dp(8)
        }
        copyContent.addView(copyLabel, copyLabelLp)
        copyButton.addView(
            copyContent,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )
        copyButton.contentDescription = activity.getString(R.string.upi_copy_id)

        copyButton.setOnClickListener {
            val clipboard = activity.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("UPI ID", UPI_ID))

            copyIcon.setImageResource(R.drawable.check_24px)
            copyLabel.text = activity.getString(R.string.upi_copied_short)
            copyButton.contentDescription = activity.getString(R.string.upi_copied_short)

            resetRunnable?.let { handler.removeCallbacks(it) }
            val nextReset = Runnable {
                copyIcon.setImageResource(R.drawable.content_copy_24px)
                copyLabel.text = activity.getString(R.string.upi_copy_id)
                copyButton.contentDescription = activity.getString(R.string.upi_copy_id)
            }
            resetRunnable = nextReset
            handler.postDelayed(nextReset, 1600L)

            if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
                Toast.makeText(activity, activity.getString(R.string.upi_copied, UPI_ID), Toast.LENGTH_SHORT).show()
            }
        }

        val copyBtnLp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = dp(16)
        }
        root.addView(copyButton, copyBtnLp)

        dialog.setOnDismissListener {
            resetRunnable?.let { handler.removeCallbacks(it) }
            resetRunnable = null
            qrImage.setImageDrawable(null)
            if (!qrBitmap.isRecycled) {
                qrBitmap.recycle()
            }
        }

        dialog.setContentView(scroll)
        dialog.show()
        onShown?.run()

        val sheet = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet) ?: return
        BottomSheetStyle.apply(activity, dialog, sheet)
        BottomSheetBehavior.from(sheet).state = BottomSheetBehavior.STATE_EXPANDED
    }

    private fun text(value: String, sp: Int, colorRes: Int, bold: Boolean): TextView =
        TextView(activity).apply {
            text = value
            textSize = sp.toFloat()
            setTextColor(color(colorRes))
            typeface = if (bold) AppFont.semiBold else AppFont.regular
            includeFontPadding = false
        }

    private fun color(colorRes: Int): Int = ThemePrefs.resolveColor(activity, colorRes)

    private fun dp(value: Int): Int = Math.round(value * activity.resources.displayMetrics.density)

    companion object {
        const val UPI_ID = "ramakanthacharya@slc"
        const val PAYEE_NAME = "Ramakanth Acharya"
    }
}
