package com.example.myfavoritequotes.base.extensions

import android.view.View
import android.view.animation.AnimationUtils
import androidx.core.view.doOnPreDraw
import androidx.recyclerview.widget.RecyclerView
import com.example.myfavoritequotes.R
import android.view.MotionEvent
import android.view.animation.AccelerateDecelerateInterpolator
import android.annotation.SuppressLint
import android.animation.ValueAnimator
import kotlin.math.abs
fun View.animateHeart() {

    clearAnimation()

    val animation = AnimationUtils.loadAnimation(
        context,
        R.anim.heart_bounce
    )

    startAnimation(animation)

}

fun RecyclerView.animateQuoteEntrance() {

    doOnPreDraw {

        for (index in 0 until childCount) {

            val item = getChildAt(index)

            val animation = AnimationUtils.loadAnimation(
                context,
                R.anim.quote_item_enter
            )

            animation.startOffset =
                index.coerceAtMost(6) * 45L

            item.clearAnimation()

            item.startAnimation(animation)

        }
    }
}
fun View.animateFavoriteQuote(
    delay: Long = 0L
) {

    clearAnimation()

    val animation = AnimationUtils.loadAnimation(
        context,
        R.anim.favorite_quote_enter
    )

    animation.startOffset = delay

    startAnimation(animation)

}
@SuppressLint("ClickableViewAccessibility")
fun View.animateButtonPress(
    pressedScale: Float = 0.96f
) {

    val interpolator = AccelerateDecelerateInterpolator()

    var isPressing = false

    setOnTouchListener { view, event ->

        when (event.actionMasked) {

            MotionEvent.ACTION_DOWN -> {

                isPressing = true

                view.animate()
                    .scaleX(pressedScale)
                    .scaleY(pressedScale)
                    .setDuration(100L)
                    .setInterpolator(interpolator)
                    .start()

            }

            MotionEvent.ACTION_MOVE -> {

                val isOutside =
                    event.x < 0 ||
                            event.x >= view.width ||
                            event.y < 0 ||
                            event.y >= view.height

                if (isOutside && isPressing) {

                    isPressing = false

                    view.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(150L)
                        .setInterpolator(interpolator)
                        .start()

                }
            }

            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_CANCEL -> {

                isPressing = false

                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(150L)
                    .setInterpolator(interpolator)
                    .start()

            }
        }

        false
    }
}
fun View.animateRandomQuote(
    authorView: View,
    onChange: () -> Unit
): ValueAnimator {

    var hasChanged = false

    val animation = ValueAnimator.ofFloat(0f, 1f)

    animation.duration = 400L

    animation.interpolator =
        AccelerateDecelerateInterpolator()

    animation.addUpdateListener { animator ->

        val progress = animator.animatedFraction

        val opacity = abs(1f - (progress * 2f))

        alpha = opacity

        authorView.alpha = opacity

        if (progress >= 0.5f && !hasChanged) {

            hasChanged = true

            onChange()

        }
    }

    return animation

}
